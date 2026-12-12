require 'battle/server/Global'
require 'battle/server/BattleEngine/Client/WarriorClient'

local class = class()
WarriorAdapter = class

WarriorAdapter.MaxCount = 64
WarriorAdapter.LineCount = 8
WarriorAdapter.Top = 0
WarriorAdapter.Bottom = 1
WarriorAdapter.Left = 2
WarriorAdapter.Right = 3

local function CreateFlagSprite(parentGo)
	local flagSprite = SpriteManager.Instance:CreateSprite()
	flagSprite:SetRes("fight")
	AddToParentTrans(flagSprite.transform, parentGo.transform)
	SetObjectLayer(flagSprite.gameObject, parentGo.layer)
	flagSprite.QueueOffset = 10000
	
	local facingCamera = BattleController:FacingCamera()
	if facingCamera then
		flagSprite:EnableBillboard(facingCamera)
	end
	
	return flagSprite
end

function class:Initiate(warrior, scale)
	self.flagSprite = CreateFlagSprite(self.gameObject)
	local size
	if warrior:IsAttackSide() then 
		size = scale
	else
		size = scale * 0.75
	end
	self.flagSprite:SetWidthConstrain(size)
	
	
	self.warriors = {}
	self.aliveWarriors = {}
	self.warriorsDeadWithActions = {}

	self.warrior = warrior
	self.army = warrior.army
	self.battleManager = warrior.battleManager

	for i = 0, WarriorAdapter.MaxCount - 1 do 
		local n = i / WarriorAdapter.LineCount - WarriorAdapter.LineCount / 2
		local m = Remainder(i, WarriorAdapter.LineCount) - WarriorAdapter.LineCount / 2

		local newWarrior = WarriorClient.new(self, n * 180, m * 180, scale)
		table.insert(self.warriors, newWarrior)
		table.insert(self.aliveWarriors, newWarrior)
	end

	self.preLeftCount = 0

	self.killPerCount = warrior:Count() / WarriorAdapter.MaxCount
	
	--state change callback  
	local handler = warrior.onStateChanged:Add(function(oldState, newState)
		if newState == Warrior.State.move then 
			self:StartMove()
		elseif newState == Warrior.State.attacking then 
			self:StartAttack()
		elseif newState == Warrior.State.win then 
			self:Win()
		elseif newState == Warrior.State.dead then
			GameObject.Destroy(self.gameObject)
		end
	end)
	self:AddHandler(handler)
	
	--kill warrior call back 
	warrior.killWarriorByCount_callback = function (count)
		if warrior.currentHp == 0 then 
			count = #self.aliveWarriors
		else
			local temp = Int((count + self.preLeftCount) / self.killPerCount)
			self.preLeftCount = (count + self.preLeftCount) - temp * self.killPerCount
			count = temp
		end
			
		for i = 1, count do 
			local target, index = self:GetRandomWarrior()
			if target then
				table.remove(self.aliveWarriors, index)
				target:StartDie()
			end
		end
	end
end

function class:OnDestroy()
	for _, warrior in ipairs(self.warriors) do
		warrior:ClearWeapons()
	end

	for _, warrior in ipairs(self.warriorsDeadWithActions) do
		warrior:ClearWeapons()
	end
	
	self:UnregisterHandlers()
end


function class:StartMove()
	for _, warrior in ipairs(self.warriors) do
		warrior:StartMove()
	end
end

function class:StartAttack()
	for _, warrior in ipairs(self.warriors) do
		warrior:StartAttack()
	end
end

function class:Win()
	for _, warrior in ipairs(self.warriors) do
		warrior:Win()
	end
end 

function class:Update()
	if not IsNotNull(self.gameObject) then
		return true
	end
	
	--update warriors
	local index = 1
	while true do 
		local warriorSingle = self.warriors[index]
		if warriorSingle then 
			warriorSingle:Update()
			if warriorSingle:Update() then
				table.remove(self.warriors, index)
				if warriorSingle:HasRunningWeapon() then
					table.insert(self.warriorsDeadWithActions, warriorSingle)
				end
			end
			index = index + 1 
		else
			break
		end 
	end
	
	for _, warrior in ipairs(self.warriors) do
		warrior:UpdateWeapons()
	end
	
	--update dead warriors 
	index = 1
	while true do 
		local warriorDead = self.warriorsDeadWithActions[index]
		if warriorDead then 
			if warriorDead:UpdateWeapons() then
				table.remove(self.warriorsDeadWithActions, index)
			end
			index = index + 1 
		else
			break
		end 
	end
	
	self.transform.position = BattleController:GetWarriorPosition(self.warrior, true)

	return #self.warriors == 0 and #self.warriorsDeadWithActions == 0
end

function class:GetRandomWarrior()
	local count = #self.aliveWarriors
	if count > 0 then 
		local index = RandomInt(count) + 1
		return self.aliveWarriors[index], index
	end
end

return class
