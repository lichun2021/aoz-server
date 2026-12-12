require 'battle/server/Global'
require 'battle/server/BattleEngine/Path/PathUtils'

local class = class()

local MaxWaitCount = 2
local MaxProcess = 1000;
local FrameProcess = math.floor(MaxProcess / BattleHelper.FPS)

function class:ctor(manager, warrior)
	self.manager = manager
	self.warrior = warrior
	
	local isAttackSide = warrior:IsAttackSide()
	self.distanceX = 0
	self.distanceY = isAttackSide and 1 or -1
	
	self.width = 2 * BattleHelper.EngineToPath(self.warrior.halfSize)
	self.height = 2 * BattleHelper.EngineToPath(self.warrior.halfSize)
    self.attackRange = BattleHelper.EngineToPath(self.warrior.attackRange)
	self.speed = BattleHelper.EngineToPath(self.warrior.defaultSpeed)
	
	self.interpolateX = 0	
	self.interpolateY = 0
	self.waitCount = 0
	
	self.leftTop = PathLeftTop.new() 	
	self.nextLeftTop = PathLeftTop.new()
	self.targetLeftTop = PathLeftTop.new()
	self.path = {}
	
	if self.warrior.wtype == WarriorType.Angel then 
		self.isAir = true
	end
	self.moveStateIndex = 0
end

function class:Initiate()
	local left = BattleHelper.EngineToPath(self.warrior.x) - self.width / 2
	local top = BattleHelper.EngineToPath(self.warrior.y) - self.height / 2
    self.leftTop:SetLeftTop(left, top)
    self.waitCount = MaxWaitCount - 1;
	self.process = 0
    self:InterpolateLeftTop(self.leftTop.left, self.leftTop.top)
	self:Paint(true);
end 

function class:InitializeWithSnap(snap)
	self.leftTop.left = snap.left
	self.leftTop.top = snap.top
	self.nextLeftTop.left = snap.nextLeft
	self.nextLeftTop.top = snap.nextTop 
	self.targetLeftTop.left = snap.targetLeft
	self.targetLeftTop.top = snap.targetTop 
	self.interpolateX = snap.x
	self.interpolateY = snap.y
	self.dead = snap.dead
	
	self.waitCount = snap.waitCount
	self.process = snap.process
	self.running =  snap.running 
	self.locked = snap.locked
	
	if snap.path then 
		for _, v in ipairs(snap.path) do 
			table.insert(self.path, v)
		end
	end
end

function class:GetSnap()
	local result = {}
	result.running = self.running
	result.process = self.process
	
	result.left = self.leftTop.left
	result.top = self.leftTop.top
	result.nextLeft = self.nextLeftTop.left
	result.nextTop = self.nextLeftTop.top 
	result.targetLeft = self.targetLeftTop.left
	result.targetTop = self.targetLeftTop.top
	result.x = self.interpolateX
	result.y = self.interpolateY
	result.locked = self.locked
	result.dead = self.dead
	result.waitCount = self.waitCount
	
	result.targetId = self.targetAgent and self.targetAgent.warrior.id
	
	if #self.path > 0 then 
		result.path = {}
		for _, v in ipairs(self.path) do 
			table.insert(result.path, v)
		end
	end 
	
	return result
end

function class:GetX()
	return (self.running and self.nextLeftTop.left or self.leftTop.left) + self.width / 2
end 

function class:GetY()
	return (self.running and self.nextLeftTop.top or self.leftTop.top) + self.height / 2
end

function class:GetLeft()
	return (self.running and self.nextLeftTop.left or self.leftTop.left)
end

function class:GetRight()
	return (self.running and self.nextLeftTop.left or self.leftTop.left) + self.width
end

function class:GetTop()
	return (self.running and self.nextLeftTop.top or self.leftTop.top)
end

function class:GetBottom()
	return (self.running and self.nextLeftTop.top or self.leftTop.top) + self.height
end

function class:Run()
	if self.running then 
		return true
	end
	
	if not self.targetAgent then 
		return true
	end 
	
	if #self.path > 0 then 
	    if self.manager:CanPass(self, self.path[1]) then 
		    self:MoveNextStep()
			return true
		end 
        self:ClearPath()
	end 
	
	if self.manager:MoveStraightTo(self, self.targetAgent) then 
		self:StartNextStep()
		return true
	end 
	
	self.waitCount = self.waitCount + 1
	if self.waitCount > MaxWaitCount then 
		self.waitCount = 0
	    if self.manager:GetAvailableSlot(self, self.targetAgent, self.targetLeftTop) then
		    self.path = self.manager:GetPath(self, self.targetLeftTop)

		    if #self.path > 0 then
			    self:Book(true)
				self:MoveNextStep()
				return true
			end 
		end 
	end
end

function class:HasTarget()
    return self.targetAgent and not self.targetAgent.dead;
end

function class:CheckCleanPath()
	self.isMoveStraight = false
	if self.targetAgent then
		if self.manager:MoveStraightTo(self, self.targetAgent) then
			self:ClearPath()
			self.isMoveStraight = true
		elseif self.moveStateIndex > BattleHelper.FPS then
			self:ClearPath()
		end
	end
end

function class:MoveNextStep()
	local nextIndex = self.path[1];
	if #self.path == 1 then 
	    self:ClearPath()
	else 
	    table.remove(self.path, 1)
	end
	
	local top = self.manager:GetTop(nextIndex)
	local left = self.manager:GetLeft(nextIndex)
	
	self:SetNextStep(left, top)
	
	self:StartNextStep();
end

function class:SetNextStep(left, top)
	self.nextLeftTop.left = left
	self.nextLeftTop.top = top
	
	local distanceX = left - self.leftTop.left
	local distanceY = top - self.leftTop.top
	if self.distanceX ~= distanceX or self.distanceY ~= distanceY then 
		self.moveAngleChange = true
		self.distanceX = distanceX
		self.distanceY = distanceY
	end
end 

function class:StartNextStep()
	self.process = 0
	self.running = true

	self:Paint(false)
	self:PaintNext(true)	
end

function class:GetCenterDistance(targetAgent)
	return targetAgent:GetX() - self:GetX(), targetAgent:GetY() - self:GetY()
end 


function class:GetDistance(targetAgent)
	local targetLeftTop = targetAgent.running and targetAgent.nextLeftTop or targetAgent.leftTop
	
	local distanceX = targetLeftTop.left - self.leftTop.left
	if distanceX > 0 then 
        distanceX = distanceX - self.width - self.attackRange
		if distanceX < 0 then 
			distanceX = 0
		end	
			
	elseif distanceX < 0 then 
		distanceX = distanceX + targetAgent.width + self.attackRange
		if distanceX > 0 then 
		    distanceX = 0
		end 
	end
	
	local distanceY = targetLeftTop.top - self.leftTop.top
	if distanceY > 0 then 
		distanceY = distanceY - self.height - self.attackRange
		if distanceY < 0 then 
		    distanceY = 0
		end 
	elseif distanceY < 0 then 
		distanceY = distanceY + targetAgent.height + self.attackRange
		if distanceY > 0 then 
            distanceY = 0
        end
	end

	return distanceX, distanceY
end 


function class:Update()
	if self.locked then 
		return 
	end

	if self.running then 	
		if self.process < MaxProcess then
			self.process = self.process + math.floor(self.speed * FrameProcess * self.warrior:GetSpeedScale())
			if self.process >= MaxProcess then 
				self:Finish()
			else 
				local rate = self.process / MaxProcess
				self:InterpolateLeftTop(
					self.leftTop.left + (self.nextLeftTop.left - self.leftTop.left) * rate,
					self.leftTop.top + (self.nextLeftTop.top - self.leftTop.top) * rate);
			end 
		end
		self.moveStateIndex = self.moveStateIndex + 1
	else
		if self.targetAgent and self.targetAgent.dead then 
			self:ChangeTarget()
			self.locked = true
			return
		end
		
		if not self.targetAgent then 
			self.nextLeftTop:SetLeftTop(self.leftTop.left + 1, self.leftTop.top)
			self:StartNextStep()
			return
		end 
	
		if #self.path > 0 then 
            if self.manager:CanPass(self, self.path[1]) then 
		        self:MoveNextStep()
			else
			    self.locked = true
			end 
	    else 
		    if self.manager:MoveStraightTo(self, self.targetAgent) then 
			    self:StartNextStep()
			else 
			    self.locked = true
			end
		end 
	end  
end 

function class:Paint(add)
	if self.isAir then 
		return 
	end
    self.manager:Paint(self.leftTop, self.width, self.height, add)
end

function class:PaintNext(add)
	if self.isAir then 
		return 
	end
    self.manager:Paint(self.nextLeftTop, self.width, self.height, add)
end 

function class:Book(add)
	if self.isAir then 
		return 
	end
    self.manager:Paint(self.targetLeftTop, self.width, self.height, add, true)
end 

function class:Finish()	
    self.running = false
	self.process = 0
	self.leftTop:Set(self.nextLeftTop)
	
	self:InterpolateLeftTop(self.leftTop.left, self.leftTop.top)
end 

function class:InterpolateLeftTop(left, top)
	self.interpolateX = left + 0.5 * self.width
	self.interpolateY = top + 0.5 * self.height
end

function class:SetTarget(toAgent)
	if toAgent and toAgent.dead then 
		toAgent = nil
	end
	
	if self.targetAgent ~= toAgent then 
		self:ChangeTarget(toAgent)
	end  
end

function class:ChangeTarget(targetAgent)
	self.targetAgent = targetAgent
	self.isMoveStraight = false
	self:ClearPath()
end


function class:Remove()
	if self.manager:RemoveAgent(self) then 
		if self.running then 
			self:PaintNext(false)
		else 
		    self:Paint(false)
		end
		
		self:ClearPath()
	end
	self.dead = true
end

function class:StopMove()
	if self.running then 
		self:PaintNext(false)
		self:Paint(true)
	end
	self.process = 0
	self:ClearPath()
	self.running = false
	self.locked = true
end 

function class:ClearPath()
	if #self.path > 0 then 
		self:Book(false)
		self.path = {}
	end
	
	self.moveStateIndex = 0
end


return class
