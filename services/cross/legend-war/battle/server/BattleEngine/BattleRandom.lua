require 'battle/server/BattleEngine/BattleGlobal'

local class = class()

function class:ctor()
	self:Reset()
end

function class:Random(rate)
	self.result = math.fmod(self.a * self.result + self.b, self.max)
	return self.result / self.max <= rate
end


function class:RandomInt(count)
	self.result = math.fmod(self.a * self.result + self.b, self.max)
	return math.floor(count * self.result / self.max + 1)
end

function class:Reset(seed)
	self.result = seed or 5000
	
	self.a = 9
	self.b = 7
	self.max = 100000
end

return class 
