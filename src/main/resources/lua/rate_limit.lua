-- 固定窗口限流：INCR + 首次设置过期
-- KEYS[1] 计数 key，ARGV[1] 上限，ARGV[2] 窗口秒数
local key = KEYS[1]
local limit = tonumber(ARGV[1])
local expire = tonumber(ARGV[2])

local current = redis.call('INCR', key)
if current == 1 then
    redis.call('EXPIRE', key, expire)
end

if current > limit then
    return 0
end
return 1
