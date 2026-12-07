#!/usr/bin/env bash
# ============================================================
# 演示数据初始化：一条完整链路 + 一条待上课订单
# 前置：后端已启动，基础数据（用户/老师/课程/时段）已就绪
# ============================================================
BASE="http://localhost:8080/api"

login() {
  curl -s -H "Content-Type: application/json" \
    -d "{\"account\":\"$1\",\"password\":\"$2\"}" "$BASE/auth/login" \
    | python -c "import sys,json;d=json.load(sys.stdin);print(d['data']['token'] if d.get('code')==200 else '')"
}
jget() { python -c "import sys,json;d=json.load(sys.stdin);$1"; }

PARENT=$(login parent01 123456)
TEACHER=$(login teacher02 123456)
if [ -z "$PARENT" ] || [ -z "$TEACHER" ]; then
  echo "登录失败，请确认后端与账号"; exit 1
fi

# 取两个可约时段
SLOTS=$(curl -s "$BASE/teachers/2" | python -c "
import sys,json
d=json.load(sys.stdin)['data']
out=[]
for day in d['schedules']:
    for s in day['slots']:
        out.append((s['courseId'], s['id']))
print(' '.join(f'{c}:{s}' for c,s in out[:2]))
")
set -- $SLOTS
S1=${1%%:*}; S1ID=${1##*:}
S2=${2%%:*}; S2ID=${2##*:}
echo "使用时段：$S1ID（完成链路）、$S2ID（待上课）"

create_order() {
  local cid=$1 sid=$2
  local tok=$(curl -s -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/token" | jget "print(d['data'])")
  curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
    -d "{\"token\":\"$tok\",\"studentId\":1,\"courseId\":$cid,\"scheduleId\":$sid,\"contactPhone\":\"13800000001\"}" \
    "$BASE/parent/orders" | jget "print(d.get('data') or 0)"
}
pay_it() {
  local oid=$1
  local pno=$(curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
    -d '{"payType":1}' "$BASE/parent/orders/$oid/pay" | jget "print(d['data']['payNo'])")
  curl -s -X POST -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/pay/callback?payNo=$pno" > /dev/null
}

# ---------- 订单 A：完整链路 ----------
A=$(create_order "$S1" "$S1ID")
pay_it "$A"
curl -s -X POST -H "Authorization: Bearer $TEACHER" "$BASE/teacher/orders/$A/confirm" > /dev/null
curl -s -X POST -H "Authorization: Bearer $TEACHER" "$BASE/teacher/orders/$A/start" > /dev/null
curl -s -X POST -H "Authorization: Bearer $TEACHER" "$BASE/teacher/orders/$A/end" > /dev/null
curl -s -X POST -H "Authorization: Bearer $PARENT" "$BASE/parent/orders/$A/confirm" > /dev/null
curl -s -X POST -H "Content-Type: application/json" -H "Authorization: Bearer $PARENT" \
  -d "{\"orderId\":$A,\"rating\":5,\"attitudeScore\":5,\"qualityScore\":5,\"punctualityScore\":5,\"content\":\"老师讲题很有耐心，先带孩子梳理知识点再做题，课后还留了练习。孩子说比学校讲得清楚，下次继续约。\",\"anonymous\":false}" \
  "$BASE/reviews" > /dev/null

# ---------- 订单 B：已支付待上课 ----------
B=$(create_order "$S2" "$S2ID")
pay_it "$B"

echo "已生成："
curl -s -H "Authorization: Bearer $PARENT" "$BASE/parent/orders?pageSize=10" | python -c "
import sys,json
for r in json.load(sys.stdin)['data']['records']:
    print(f\"  订单 {r['orderNo']}  {r['statusDesc']}  {r['teachDate']} {str(r['startTime'])[:5]}  ¥{r['payAmount']}\")
"
