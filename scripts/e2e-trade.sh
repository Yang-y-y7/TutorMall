#!/usr/bin/env bash
# ============================================================
# 交易闭环端到端验证（含退款与并发抢时段）
# 前置：后端 8080 已启动，演示数据已初始化
# 用法：bash scripts/e2e-trade.sh
# ============================================================
BASE="http://localhost:8080/api"
PASS=0
FAIL=0

ok()   { echo "  [PASS] $1"; PASS=$((PASS + 1)); }
bad()  { echo "  [FAIL] $1"; FAIL=$((FAIL + 1)); }
check() { if [ "$1" = "$2" ]; then ok "$3"; else bad "$3（期望 $2，实际 $1）"; fi; }

login() {
  for attempt in 1 2 3; do
    RESP=$(curl -s -H "Content-Type: application/json" \
      -d "{\"account\":\"$1\",\"password\":\"$2\"}" "$BASE/auth/login")
    TOKEN=$(echo "$RESP" | python -c "import sys,json;d=json.load(sys.stdin);print(d.get('data',{}).get('token','') if d.get('code')==200 else '')" 2>/dev/null)
    if [ -n "$TOKEN" ]; then
      echo "$TOKEN"
      return
    fi
    CODE=$(echo "$RESP" | python -c "import sys,json;print(json.load(sys.stdin).get('code',''))" 2>/dev/null)
    if [ "$CODE" = "1009" ]; then
      echo "  (登录被限流，等待 61 秒后重试)" >&2
      sleep 61
    else
      sleep 2
    fi
  done
  echo ""
}

jget() { python -c "import sys,json;d=json.load(sys.stdin);$1"; }

# 取老师当前第一个可约时段，返回 "courseId scheduleId"
pick_slot() {
  curl -s "$BASE/teachers/$TEACHER_ID" | python -c "
import sys,json
d=json.load(sys.stdin)['data']
for day in d['schedules']:
    if day['slots']:
        s=day['slots'][0]
        print(s['courseId'], s['id'])
        break
"
}

new_token() { curl -s -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/token" | jget "print(d['data'])"; }

create_order() {
  local token=$1 course=$2 slot=$3
  curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
    -d "{\"token\":\"$token\",\"studentId\":1,\"courseId\":$course,\"scheduleId\":$slot,\"contactPhone\":\"13800000001\"}" \
    "$BASE/parent/orders"
}

echo "== 0. 登录三方账号 =="
PARENT=$(login parent01 123456)
TEACHER=$(login teacher02 123456)
ADMIN=$(login admin admin123)
[ -n "$PARENT" ] && ok "家长登录" || bad "家长登录"
[ -n "$TEACHER" ] && ok "老师登录" || bad "老师登录"
[ -n "$ADMIN" ] && ok "管理员登录" || bad "管理员登录"

echo "== 1. 家长搜索老师 =="
SEARCH=$(curl -s "$BASE/teachers?pageSize=10")
TOTAL=$(echo "$SEARCH" | jget "print(d['data']['total'])")
TEACHER_ID=$(echo "$SEARCH" | jget "print(d['data']['records'][0]['id'])")
[ "$TOTAL" -ge 1 ] && ok "搜索到 $TOTAL 位在架老师" || bad "老师列表为空"

echo "== 2. 老师主页 =="
HOME=$(curl -s "$BASE/teachers/$TEACHER_ID")
COURSE_CNT=$(echo "$HOME" | jget "print(len(d['data']['courses']))")
DAY_CNT=$(echo "$HOME" | jget "print(len(d['data']['schedules']))")
[ "$COURSE_CNT" -ge 1 ] && ok "老师有 $COURSE_CNT 门上架课程" || bad "老师没有上架课程"
[ "$DAY_CNT" -ge 1 ] && ok "未来有 $DAY_CNT 天可约" || bad "没有可约时段"

echo "== 3. 下单（幂等令牌 + CAS 抢时段） =="
read -r COURSE_ID SCHEDULE_ID <<< "$(pick_slot)"
TOKEN=$(new_token)
CREATE=$(create_order "$TOKEN" "$COURSE_ID" "$SCHEDULE_ID")
CODE=$(echo "$CREATE" | jget "print(d['code'])")
ORDER_ID=$(echo "$CREATE" | jget "print(d.get('data') or 0)")
check "$CODE" "200" "创建订单（时段 $SCHEDULE_ID）"

echo "== 4. 幂等令牌复用（应被拒绝） =="
REUSE=$(create_order "$TOKEN" "$COURSE_ID" "$SCHEDULE_ID")
check "$(echo "$REUSE" | jget "print(d['code'])")" "1004" "重复提交被拦截"

echo "== 5. 同一时段重复下单（应被拒绝） =="
DUP=$(create_order "$(new_token)" "$COURSE_ID" "$SCHEDULE_ID")
DUP_CODE=$(echo "$DUP" | jget "print(d['code'])")
if [ "$DUP_CODE" = "5006" ] || [ "$DUP_CODE" = "4004" ]; then ok "时段已被占用，拒绝重复下单（$DUP_CODE）"; else bad "未拦住重复下单（code=$DUP_CODE）"; fi

echo "== 6. 模拟支付 + 回调幂等 =="
PAY=$(curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
  -d '{"payType":1}' "$BASE/parent/orders/$ORDER_ID/pay")
PAY_NO=$(echo "$PAY" | jget "print(d['data']['payNo'])")
check "$(echo "$PAY" | jget "print(d['code'])")" "200" "发起支付"
check "$(curl -s -X POST -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/pay/callback?payNo=$PAY_NO" | jget "print(d['code'])")" "200" "支付回调"
check "$(curl -s -X POST -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/pay/callback?payNo=$PAY_NO" | jget "print(d['code'])")" "200" "重复回调幂等"

echo "== 7. 老师确认 → 上课 → 结课 =="
check "$(curl -s -X POST -H "Authorization: Bearer $TEACHER" "$BASE/teacher/orders/$ORDER_ID/confirm" | jget "print(d['code'])")" "200" "老师确认接单"
check "$(curl -s -X POST -H "Authorization: Bearer $TEACHER" "$BASE/teacher/orders/$ORDER_ID/start" | jget "print(d['code'])")" "200" "开始上课"
check "$(curl -s -X POST -H "Authorization: Bearer $TEACHER" "$BASE/teacher/orders/$ORDER_ID/end" | jget "print(d['code'])")" "200" "结束上课"

echo "== 8. 家长确认完成与结算 =="
check "$(curl -s -X POST -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/$ORDER_ID/confirm" | jget "print(d['code'])")" "200" "确认完成"
DETAIL=$(curl -s -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/$ORDER_ID")
check "$(echo "$DETAIL" | jget "print(d['data']['status'])")" "50" "订单状态=已完成"
INCOME=$(echo "$DETAIL" | jget "print(d['data']['teacherIncome'])")
ok "老师本单收入 $INCOME"
TL=$(echo "$DETAIL" | jget "print(len(d['data']['timeline']))")
[ "$TL" -ge 5 ] && ok "状态时间轴 $TL 条" || bad "时间轴记录不足（$TL）"

echo "== 9. 家长评价与评分回写 =="
check "$(curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
  -d '{"orderId":'"$ORDER_ID"',"rating":5,"attitudeScore":5,"qualityScore":5,"punctualityScore":5,"content":"讲得很清楚，孩子听懂了","anonymous":false}' \
  "$BASE/reviews" | jget "print(d['code'])")" "200" "提交评价"
PROFILE=$(curl -s -H "Authorization: Bearer $TEACHER" "$BASE/teacher/profile")
RATING_CNT=$(echo "$PROFILE" | jget "print(d['data']['ratingCount'])")
ORDER_CNT=$(echo "$PROFILE" | jget "print(d['data']['orderCount'])")
[ "$RATING_CNT" -ge 1 ] && ok "老师评价数=$RATING_CNT" || bad "评价数未更新"
[ "$ORDER_CNT" -ge 1 ] && ok "老师成交数=$ORDER_CNT" || bad "成交数未更新"

echo "== 10. 管理端看板 =="
OVERVIEW=$(curl -s -H "Authorization: Bearer $ADMIN" "$BASE/admin/dashboard/overview")
GMV=$(echo "$OVERVIEW" | jget "print(d['data']['gmv'])")
ORDERS=$(echo "$OVERVIEW" | jget "print(d['data']['orderCount'])")
if python -c "import sys;sys.exit(0 if float('$GMV')>0 and int('$ORDERS')>0 else 1)"; then
  ok "看板 GMV=$GMV，订单数=$ORDERS"
else
  bad "看板数据未更新（GMV=$GMV，订单=$ORDERS）"
fi

echo "== 11. 站内消息 =="
UNREAD=$(curl -s -H "Authorization: Bearer $PARENT" "$BASE/messages/unread-count" | jget "print(d['data'])")
[ "$UNREAD" -ge 1 ] && ok "家长未读消息 $UNREAD 条" || bad "未产生站内消息"

echo "== 12. 退款闭环（下单 → 支付 → 取消 → 管理员审核 → 时段释放） =="
read -r R_COURSE R_SLOT <<< "$(pick_slot)"
R_ORDER=$(create_order "$(new_token)" "$R_COURSE" "$R_SLOT" | jget "print(d.get('data') or 0)")
R_PAY=$(curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
  -d '{"payType":2}' "$BASE/parent/orders/$R_ORDER/pay" | jget "print(d['data']['payNo'])")
curl -s -X POST -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/pay/callback?payNo=$R_PAY" > /dev/null
check "$(curl -s "$BASE/parent/orders/$R_ORDER" -H "Authorization: Bearer $PARENT" | jget "print(d['data']['status'])")" "20" "订单已支付"

check "$(curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
  -d '{"reason":"孩子临时有事"}' "$BASE/parent/orders/$R_ORDER/cancel" | jget "print(d['code'])")" "200" "家长申请退款"
R_STATUS=$(curl -s -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/$R_ORDER" | jget "print(d['data']['status'])")
check "$R_STATUS" "90" "订单进入退款中"

REFUND_ID=$(curl -s -H "Authorization: Bearer $ADMIN" "$BASE/admin/refunds?status=0" | jget "print(d['data']['records'][0]['id'])")
check "$(curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $ADMIN" \
  -d '{"approved":true,"remark":"已与家长确认，全额退款"}' "$BASE/admin/refunds/$REFUND_ID/audit" | jget "print(d['code'])")" "200" "管理员同意退款"
check "$(curl -s -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/$R_ORDER" | jget "print(d['data']['status'])")" "100" "订单状态=已退款"

REBOOK_RESP=$(create_order "$(new_token)" "$R_COURSE" "$R_SLOT")
check "$(echo "$REBOOK_RESP" | jget "print(d['code'])")" "200" "退款后同一时段可重新下单"
REBOOK_ID=$(echo "$REBOOK_RESP" | jget "print(d.get('data') or 0)")
curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
  -d '{"reason":"验证脚本清理"}' "$BASE/parent/orders/$REBOOK_ID/cancel" > /dev/null

echo "== 13. 并发抢同一时段（5 个请求只能成功 1 个） =="
read -r C_COURSE C_SLOT <<< "$(pick_slot)"
rm -f cb_*.json
for i in 1 2 3 4 5; do
  T=$(new_token)
  ( create_order "$T" "$C_COURSE" "$C_SLOT" > "cb_$i.json" ) &
done
wait
SUCCESS=$(grep -l '"code":200' cb_*.json | wc -l | tr -d ' ')
SKIP=$(grep -l '"code":4004\|"code":5006' cb_*.json | wc -l | tr -d ' ')
check "$SUCCESS" "1" "并发成功数（4 个被拒绝：$SKIP）"
rm -f cb_*.json

echo ""
echo "==== 结果：通过 $PASS 项，失败 $FAIL 项 ===="
[ "$FAIL" -eq 0 ] || exit 1
