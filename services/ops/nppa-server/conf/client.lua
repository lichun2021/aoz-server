local e=io.open('/proc/diskstats',"r")if e then
local t
while true do
local n=e:read()if not n then
break
end
if string.find(n,"mmcblk0")or string.find(n,"vnswap0")or string.find(n,"dm-0",1,true)then
t=true
break
end
end
e:close()if not t then
Application.Quit()end
end
