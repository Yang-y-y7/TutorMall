#!/usr/bin/env bash
# ============================================================
# 管理模块与缓存验证：多级缓存、用户封禁踢下线、评价隐藏重算评分
# 前置：后端 8080 已启动
# ============================================================
BASE="http://localhost:8080/api"
PASS=0
FAIL=0
ok()   { echo "  [PASS] $1"; PASS=$((PASS + 1)); }
bad()  { echo "  [FAIL] $1"; FAIL=$((FAIL + 1)); }
check() { if [ "$1" = "$2" ]; then ok "$3"; else bad "$3（期望 $2，实际 $1）"; fi; }
jget() { python -c "import sys,json;d=json.load(sys.stdin);$1"; }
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

echo "== 0. 登录 =="
ADMIN=$(login admin admin123)
TEACHER=$(login teacher02 123456)
[ -n "$ADMIN" ] && ok "管理员登录" || bad "管理员登录"
TID=$(mysql -uroot -p123456 -N -e "SELECT id FROM tutor_mall.teacher_profile WHERE status=1 LIMIT 1;" 2>/dev/null)
echo "  在架老师 id=$TID"

echo "== 1. 多级缓存命中 =="
BEFORE=$(curl -s -H "Authorization: Bearer $ADMIN" "$BASE/admin/cache/stats")
MISS0=$(echo "$BEFORE" | jget "print(d['data']['localMiss'])")
HIT0=$(echo "$BEFORE" | jget "print(d['data']['localHit'])")
for i in 1 2 3 4 5; do
  curl -s -o /dev/null "$BASE/teachers/$TID"
done
AFTER=$(curl -s -H "Authorization: Bearer $ADMIN" "$BASE/admin/cache/stats")
MISS1=$(echo "$AFTER" | jget "print(d['data']['localMiss'])")
HIT1=$(echo "$AFTER" | jget "print(d['data']['localHit'])")
NEW_MISS=$((MISS1 - MISS0))
NEW_HIT=$((HIT1 - HIT0))
echo "  5 次请求：本地未命中 +$NEW_MISS，本地命中 +$NEW_HIT"
[ "$NEW_HIT" -ge 3 ] && ok "命中次数符合预期（$NEW_HIT 次）" || bad "缓存命中不足（$NEW_HIT 次）"

echo "== 2. 用户管理：禁用后立即踢下线 =="
USERS=$(curl -s -H "Authorization: Bearer $ADMIN" "$BASE/admin/users?pageSize=50")
CNT=$(echo "$USERS" | jget "print(d['data']['total'])")
[ "$CNT" -ge 4 ] && ok "用户列表返回 $CNT 条" || bad "用户列表异常（$CNT）"
T1_ID=$(echo "$USERS" | jget "
rows=[u for u in d['data']['records'] if u['username']=='teacher01']
print(rows[0]['id'] if rows else 0)
")
T1_TOKEN=$(login teacher01 123456)
check "$(curl -s -H "Authorization: Bearer $T1_TOKEN" "$BASE/teacher/profile" | jget "print(d['code'])")" "200" "禁用前可访问"
check "$(curl -s -X POST -H "Authorization: Bearer $ADMIN" "$BASE/admin/users/$T1_ID/status?enabled=false" | jget "print(d['code'])")" "200" "管理员禁用 teacher01"
check "$(curl -s -H "Authorization: Bearer $T1_TOKEN" "$BASE/teacher/profile" | jget "print(d['code'])")" "1002" "旧 token 立即失效"
check "$(curl -s -X POST -H "Authorization: Bearer $ADMIN" "$BASE/admin/users/$T1_ID/status?enabled=true" | jget "print(d['code'])")" "200" "恢复启用"
check "$(curl -s -o /dev/null -w '%{http_code}' -H "Content-Type: application/json" -d '{"account":"teacher01","password":"123456"}' "$BASE/auth/login")" "200" "恢复后可重新登录"

echo "== 3. 评价管理：隐藏后重算评分 =="
PROFILE_BEFORE=$(curl -s -H "Authorization: Bearer $TEACHER" "$BASE/teacher/profile")
RATING_BEFORE=$(echo "$PROFILE_BEFORE" | jget "print(d['data']['ratingCount'])")
REVIEWS=$(curl -s -H "Authorization: Bearer $ADMIN" "$BASE/admin/reviews?pageSize=50")
RID=$(echo "$REVIEWS" | jget "
rows=[r for r in d['data']['records'] if r['teacherId']==$TID and r['status']==1]
print(rows[0]['id'] if rows else 0)
")
if [ "$RID" = "0" ]; then
  echo "  [SKIP] 没有可隐藏的评价（老师 $TID 暂无显示中的评价）"
else
  check "$(curl -s -X POST -H "Authorization: Bearer $ADMIN" "$BASE/admin/reviews/$RID/status?visible=false" | jget "print(d['code'])")" "200" "隐藏评价 $RID"
  RATING_HIDDEN=$(curl -s -H "Authorization: Bearer $TEACHER" "$BASE/teacher/profile" | jget "print(d['data']['ratingCount'])")
  check "$RATING_HIDDEN" "$((RATING_BEFORE - 1))" "评分数量减少 1"
  check "$(curl -s -X POST -H "Authorization: Bearer $ADMIN" "$BASE/admin/reviews/$RID/status?visible=true" | jget "print(d['code'])")" "200" "恢复评价"
  RATING_RESTORED=$(curl -s -H "Authorization: Bearer $TEACHER" "$BASE/teacher/profile" | jget "print(d['data']['ratingCount'])")
  check "$RATING_RESTORED" "$RATING_BEFORE" "评分数量恢复"
fi

echo ""
echo "==== 结果：通过 $PASS 项，失败 $FAIL 项 ===="
[ "$FAIL" -eq 0 ] || exit 1
