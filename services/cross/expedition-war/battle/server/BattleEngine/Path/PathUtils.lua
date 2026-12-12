require 'battle/server/BattleEngine/BattleGlobal'

PathNode = class()
PathNode.State = {
	Normal = 1,
	Close = 2,
	Open = 3,
}

function PathNode:ctor()
	self:Clear()
end 

function PathNode:Initiate(parentIndex, h, g)
	self.parentIndex = parentIndex
	self.h = h
	self.g = g
	self.f = self.h + self.g
end

function PathNode:Change(parentIndex, g)
	self.parentIndex = parentIndex
	self.g = g
	self.f = self.g + self.h
end

function PathNode:Clear()
	self.state = PathNode.State.Normal
	self.parentIndex = 0
	self.f = 0
	self.h = 0
	self.g = 0
end

function PathNode:ToString()
	return "Parent :" .. self.parentIndex  .. ", F :" .. self.f .. ", G :" .. self.g .. ", H :" .. self.h
end 

PathLeftTop = class()
function PathLeftTop:ctor()
	self.left = 0
	self.top = 0
end

function PathLeftTop:SetLeftTop(left, top)
	self.left = left
	self.top = top
end 

function PathLeftTop:Set(other)
	self.left = other.left
	self.top = other.top
end 

function PathLeftTop:GetDistance(left, top)
	return math.abs(self.left - left) + math.abs(self.top - top)
end
