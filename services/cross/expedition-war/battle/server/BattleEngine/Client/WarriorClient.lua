require 'battle/server/Global'

local class = class()
WarriorClient = class

WarriorClient.State = {
Move = 1,
Idle = 2,
Attack = 3,
Dead = 4,
Win = 5,
}

local function CreateSprite(parentGo)
	local warriorSprite = SpriteManager.Instance:CreateSequentialSprite()
	local group = warriorSprite.gameObject:AddComponent(CamelHot.SequentialSpriteGroup)
	AddToParentTrans(warriorSprite.transform, parentGo.transform)
	SetObjectLayer(warriorSprite.gameObject, parentGo.layer)
	warriorSprite.Loop = true
	warriorSprite.FrameDuration = 0.1
	warriorSprite.QueueOffset = 10
	local facingCamera = BattleController:FacingCamera()
	if facingCamera then
		warriorSprite:EnableBillboard(facingCamera)
	end
	
	return warriorSprite, group
end

function class:ctor(adapter, offsetX, offsetY, size)
	self.adapter = adapter
	self.warrior = adapter.warrior	
	
	self.offsetX = offsetX;
	self.offsetY = offsetY;
	self.id = self.warrior.id
	self.type = self.warrior.type
	
	self.config = self.warrior.config
	self.battleManager = self.adapter.battleManager
	self.army = adapter.army
	self.moveSpeed = RandomFloat(0.8 * self.config.moveSpeed, 1.2 * self.config.moveSpeed)
	
	self.x = self.warrior.x + self.offsetX
	self.y = self.warrior.y + self.offsetY
	self.tempX = 0
	self.tempY = 0
	
	local sprite, spriteGroup = CreateSprite(adapter.gameObject)
	sprite.gameObject.name = "WC : " .. self.id
	
	self.size = size
	self.spriteGroup = spriteGroup
	self.sprite = sprite
	self.transform = self.spriteGroup.transform
	self.gameObject = self.transform.gameObject
	
	self.attackNames = {}
	self.walkNames = {}
	self.deadNames = {}
	self.idleNames = {}
	
	local fakeConfig = WarriorPBConfigs
	fakeConfig:GetRes(self.idleNames, self.walkNames, self.attackNames, self.deadNames)
	
	--has weapon
	if self.config.weaponSpeed ~= 0 then
		self.runningWeapons = List.new()
	end
	
	self:StartWait()
	
	self.isMoving = false
end

function class:OnDestroy()
	self:UnregisterHandlers()
end

function class:PlaySprite(seqNames)
	self.spriteGroup:Initiate(self.sprite, seqNames, 8)
	self.sprite:SetWidthConstrain(self.size)
	self.sprite:Play()
end

function class:GetTargetPosition()
	local posX = self.warrior.x + self.offsetX * self.warrior.angleCos - self.offsetY * self.warrior.angleSin
	local posY = self.warrior.y + self.offsetX * self.warrior.angleSin + self.offsetY * self.warrior.angleCos
	
	return posX, posY
end

function class:Update()
	if self.state == WarriorClient.State.Attack then
		if self.config:IsFarRange() then
			self.attackIndex = self.attackIndex + 1;
			if not self.attacked and self.attackIndex >= 30 then
				self.attacked = true
				local weaponAction = self.battleManager.weaponPool:Allocate()
				local targetAdapter = BattleController:GetRenderWarrior(self.warrior.attackTarget)
				if targetAdapter then
					local clientTarget = targetAdapter:GetRandomWarrior()
					if clientTarget then
						weaponAction:Start(self, clientTarget)
					end
				end
				
			elseif self.attackIndex >= 60 then
				self.attacked = false
				self.attackIndex = 0;
			end
		end
	elseif self.state == WarriorClient.State.Move then
		local targetX, targetY = self:GetTargetPosition()
		if not self.isMoveOk then
			self.tempX = targetX - self.x
			self.tempY = targetY - self.y
			
			local moveDelta = self.moveSpeed * BattleHelper.FixedFrameTime
			local angle = self.tempX == 0 and math.pi / 2 or math.atan(self.tempY / self.tempX)
			local angleSin = math.sin(angle)
			local angleCos = math.cos(angle)
			
			local moveY = math.abs(moveDelta * angleSin)
			local moveX = math.abs(moveDelta * angleCos)
			
			self.x = self.x + (self.tempX > 0 and moveX or -moveX)
			self.y = self.y + (self.tempY > 0 and moveY or -moveY)
			
			local currentTempX = targetX - self.x
			local currentTempY = targetY - self.y
			if currentTempX * self.tempX <= 0 and currentTempY * self.tempY <= 0 then
				self.isMoveOk = true
			end
		else
			self.x, self.y = targetX, targetY
		end
	elseif self.state == WarriorClient.State.Dead then
		if self.sprite.IsStoped then
			Object.Destroy(self.gameObject)
			return true
		end
	end
	
	--update position
	self.transform.position = BattleController:GetWarriorPosition(self)
	
	local angle = GetAngleVector2(-self.tempY, self.tempX) + 120
	angle = Constrain360(angle)
	
	local index = Int(angle / 45)
	if index > 7 then
		index = 7
	end
	
	self.spriteGroup:SetGroup(index)
end

function class:StartWait()
	self:SetState(WarriorClient.State.Idle);
end

function class:StartAttack()
	self:SetState(WarriorClient.State.Attack);
	self.attackIndex = 0
	self.attacked = false
	
	self.tempX = self.warrior.attackTarget.x - self.warrior.x
	self.tempY = self.warrior.attackTarget.y - self.warrior.y
end

function class:StartMove()
	self:SetState(WarriorClient.State.Move);
	self.tempX = 0
	self.tempY = 0
	self.isMoveOk = false
end

function class:StartDie()
	self:SetState(WarriorClient.State.Dead)
end

function class:SetState(state)
	if self.state ~= state then
		self.state = state
		
		if state == WarriorClient.State.Attack then
			self:PlaySprite(self.attackNames)
		elseif state == WarriorClient.State.Move then
			self:PlaySprite(self.walkNames)
		elseif state == WarriorClient.State.Idle then
			self:PlaySprite(self.idleNames)
		elseif state == WarriorClient.State.Dead then
			self:PlaySprite(self.deadNames)
			self.sprite.Loop = false
		elseif state == WarriorClient.State.Win then
			self:PlaySprite(self.idleNames)
		end
	end
end

function class:Win()
	self:SetState(WarriorClient.State.Win)
end

--actions
function class:AddWeapon(weapon)
	self.runningWeapons:Add(weapon)
	
	--local weaponObject = BattleEffectManager.CreateArrowObject()
	--GetLuaTable(weaponObject):SetWeaponAction(weaponAction)
	--AddToParent(weaponObject, BattleController.gameObject)
	--SetObjectLayer(weaponObject, self.gameObject.layer)
end


function class:UpdateWeapons()
	if self.runningWeapons then
		local index = 1
		while(true) do
			local weapon = self.runningWeapons:Get(index)
			if weapon then
				weapon:Update()
				if weapon.isFinished then
					self.battleManager.weaponPool:Recycle(weapon)
					self.runningWeapons:RemoveAt(index)
				end
				index = index + 1
			else
				break;
			end
		end
		return self.runningWeapons:Count() == 0
	else
		return true
	end
end


function class:ClearWeapons()
	if self.runningWeapons then
		for i = 1, self.runningWeapons:Count() do
			local weapon = self.runningWeapons:Get(i)
			weapon:Finish()
		end
		self.runningWeapons:Clear()
	end
end

function class:HasRunningWeapon()
	if self.runningWeapons then
		return self.runningWeapons:Count() ~= 0
	else
		return false
	end
end

function class:ArmyIndex()
	return self.battleManager.armies:IndexOf(self.warrior.army)
end

function class:WarriorType()
	return self.adapter.warrior.type
end

function class:ScreenX()
	return self.battleManager:EngineToScreenX(self.x)
end

function class:ScreenY()
	return self.battleManager:EngineToScreenY(self.y)
end

function class:HasAction()
	return self.runningActions.count ~= 0
end

return class
