require "battle/server/BattleMain"

local file = io.open("testbattle69889600030.1488892766898.request","rb")
local content = file:read("*all")
local conf_file = io.open("conf.bin","rb")
local conf_data = conf_file:read("*all")
loadConfig(dec(conf_data))
fight(dec(content))



--FightTestStart()
 