require 'battle/server/Global'

local class = class()

function class:ctor()
	self.seed = -1
	self.result = 0
	
	self.a = 9
	self.b = 7
	self.max = 100000
end 

function class:SetSeed(seed)
	self.seed = seed
	self.result = self.seed
end 

function class:Random(rate)
	self.result = math.mod(self.a * self.result + self.b, self.max)
	return self.result / self.max <= rate
end

function class:SetSnap(data)
	self.seed = data[1]
	self.result = data[2]
end 

function class:GetSnap()
	if self.seed ~= -1 then 
		return {self.seed, self.result}
	end
end


return class 
