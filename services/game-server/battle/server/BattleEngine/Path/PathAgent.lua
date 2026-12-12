require 'battle/server/BattleEngine/BattleGlobal'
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

	self.width = BattleHelper.EngineToPath(self.warrior.halfSize) * 2
	self.height = BattleHelper.EngineToPath(self.warrior.halfSize) * 2
	self.attackRange = BattleHelper.EngineToPath(self.warrior.attackRange)
	self.speed = BattleHelper.EngineToPath(self.warrior.defaultSpeed)
	self.speedScale = 1

	self.interpolateX = 0
	self.interpolateY = 0

	self.leftTop = PathLeftTop.new()
	self.nextLeftTop = PathLeftTop.new()
	self.targetLeftTop = PathLeftTop.new()
	self.path = {}

	self.moveStateIndex = 0

	self.excludeSlots = {}

	self.isFly = self.warrior.wtype == DWarriorType.WarPlane
end

function class:Initiate()
	local left = BattleHelper.EngineToPath(self.warrior.x) - self.width / 2
	local top = BattleHelper.EngineToPath(self.warrior.y) - self.height / 2
	self.leftTop:SetLeftTop(left, top)
	self.process = 0
	self:InterpolateLeftTop(self.leftTop.left, self.leftTop.top)
	self:Paint(true);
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

	if self.isMoveStraight or self.manager:MoveStraightTo(self, self.targetAgent) then
		self:StartNextStep()
		self.isMoveStraight = false
		return true
	end

	-- 所有可能到达的点
	local slotArray = self.manager:GetAvailableSlot(self, self.targetAgent, self.excludeSlots)
	for _, slotIndex in ipairs(slotArray) do
		self.targetLeftTop:SetLeftTop(self.manager:GetLeftTop(slotIndex))
		self.path = self.manager:GetPath(self, self.targetLeftTop)
		if #self.path > 0 then				-- 找到一条路径
			self.excludeSlots = {}
			self:Book(true)
			self:MoveNextStep()
			if self.extendRange then
				self.extendRange = self.extendRange - 4
				if self.extendRange <= 4 then
					self.extendRange = nil
				end
			end
			if self.warrior.onlyOneTarget then
				self.checkNextMargin = 40
			else
				self.checkNextMargin = nil
			end
			return true
		else
			self.excludeSlots[slotIndex] = true			--没找到路径 暂时放入不可达的列表中
			if self.warrior.onlyOneTarget then
				if not self.extendRange then
					self.extendRange = self.targetSlotDistance + 2
				else
					self.extendRange = self.extendRange + 4
				end
			end
		end
	end
end

function class:CheckCleanPath()
	if self.targetAgent and self.manager:MoveStraightTo(self, self.targetAgent, true) then		--在按路径行走过程种 如果能直接到达目标 则清除路径
		self.isMoveStraight = true
		self:ClearPath()
	else
		if #self.path < 1 or not self.manager:CanPass(self, self.path[1])then
			self.isMoveStraight = false
			self:ClearPath()
			if self.targetAgent then
				if self.manager:MoveStraightTo(self, self.targetAgent) then
					self.isMoveStraight = true
				end
			end
		end
	end

end

function class:HasTarget()
	return self.targetAgent and not self.targetAgent.dead;
end

function class:MoveNextStep()
	local nextIndex = self.path[1];
	if #self.path == 1 then
		self:ClearPath()
	else
		table.remove(self.path, 1)
	end

	local left, top = self.manager:GetLeftTop(nextIndex)

	self:SetNextStep(left, top)

	self:StartNextStep();
end

function class:SetNextStep(left, top)
	self.nextLeftTop.left = left
	self.nextLeftTop.top = top
end

function class:StartNextStep()
	self.process = 0
	self.running = true

	self:Paint(false)
	self:PaintNext(true)

	local disX = self.nextLeftTop.left - self.leftTop.left
	local disY = self.nextLeftTop.top - self.leftTop.top

	self.warrior.onDirectionUpdate:Handle(disX, disY)
	self.speedScale = (disX ~= 0 and disY ~= 0) and 0.75 or 1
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
			self.process = self.process + self.speed * FrameProcess * self.speedScale * self.warrior.buff_speed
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
	if self.isFly then
		return
	end
	self.manager:Paint(self.leftTop, self.width, self.height, add)
end

function class:PaintNext(add)
	if self.isFly then
		return
	end
	self.manager:Paint(self.nextLeftTop, self.width, self.height, add)
end

function class:Book(add)
	if self.isFly then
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
