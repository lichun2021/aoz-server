require "battle/server/Utils/Class"
require "battle/server/Utils/List"

RandomHelper = class()

local count = 0
local lastValue = 0
local seed = 0

function InitRandom()
	seed = os.clock() * 1000
	count = 0
	lastValue = 0
end

local Temp = 2^31 
local function Random()
	seed = 214013 * seed + 2531011
	
	while seed > Temp do
		seed = seed - Temp
	end 
	
	local value = seed / Temp

	if value < 0 then 
		value = -value
	end

	if 1 - value < 0.0000001 then 
		value = value - RandomFloat(0.1, 0.5)
	end 
	
	count = count + 1
	lastValue = value
	
	return value
end

function RandomFloat(min, max)
	return (Random() * (max - min)) + min
end

function RandomIntMinMax(min, max)
	return math.floor(Random() * (max - min) + min)
end

function RandomInt(max)
	return RandomIntMinMax(0, max)
end

function RandomBoolean(possibility)
	if not possibility then 
		possibility = 0.5
	end
	return Random() < possibility
end
