require "battle/server/BattleEngine/BattleManager"
require "battle/server/BattleEngine/BattleHelper"
require "battle/server/BattleEngine/BattleDataHelper"
require "battle/server/BattleEngine/Client/RandomHelper"
require "battle/server/base64"
local a={1,2,4}
local item
for item in pairs(a) do
print(item)
end

local char = require'string'.char
local floor = require'math'.floor

local expo = 4216715334476528
local mant = 1022
local value2 =  floor(expo / 0x10)

local value = char(0xCB,
                                 0.0 + floor(expo / 0x10),
                                 (expo % 0x10) * 0x10 + floor(mant / 0x1000000000000),
                                 floor(mant / 0x10000000000) % 0x100,
                                 floor(mant / 0x100000000) % 0x100,
                                 floor(mant / 0x1000000) % 0x100,
                                 floor(mant / 0x10000) % 0x100,
                                 floor(mant / 0x100) % 0x100,
                                 mant % 0x100)
function test1(confData)
	print("conf data length " .. string.len(confData))
	local mp = require "battle/server/MessagePack"

	local conf = mp.unpack(confData)
	--BattleDataHelper.LoadPBConfig(conf)
	local data = mp.pack(conf);
	print("data length " .. string.len(data))
	local base64Data = enc(data)
	print("data length " .. string.len(base64Data))
	javaCall(base64Data)
	return base64Data
end


