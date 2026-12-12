require "battle/server/BattleMain"
require "battle/server/base64"



-- local file = io.open("testbattle69889600030.1488892766898.request","rb")
-- local content = file:read("*all")
print("hello world!")
local conf_file = io.open("conf.bin","rb")
local conf_data = conf_file:read("*all")
-- loadConfig(dec(conf_data))
loadConfig(conf_data)
print("load config finished!")

local request_file = io.open("replay.data", "rb")
local request_data = request_file:read("*all")
print("load request finished!")
fight(request_data)
print("finished!")

-- fight(dec(content))



--FightTestStart()
 