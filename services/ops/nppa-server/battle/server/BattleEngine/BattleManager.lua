require 'battle/server/Global'
require 'battle/server/BattleEngine/Army'

local BattleRandom = require 'battle/server/BattleEngine/BattleRandom'
local PathSimulator = require 'battle/server/BattleEngine/Path/PathSimulator'

local class = class()

class.State = 
{
	NotStart = 1, 
	Prepare = 2,
	Fighting = 3, 
	Finished = 4,
}


function class:ctor(gridRows, gridColumns, techDatas)	
	self.onAddWarrior = EventHandler.new()
	self.onStart = EventHandler.new()
	self.onFinished = EventHandler.new()
	self.state = class.State.NotStart
	self.gridRows = gridRows
	self.gridColumns = gridColumns
		
	self.armies = {}
	
	self.techDatas = techDatas
	
	--time 
	self.previousUpdatedTime = 0
	self.timeNotCounted = 0
	self.frameCount = 0

	self.pathSimuLator = PathSimulator.new(gridRows * BattleHelper.GridToPathScale, gridColumns * BattleHelper.GridToPathScale)
	
	self.users = {}
	self.sideUsersCount = {}
	
	self.techs = {}
	self.pets = {}
	self.warriorSkills = {}
	
	self.battleRandom = BattleRandom.new()
end

function class:FindArmy(armyId)
	for _, army in ipairs(self.armies) do
		if army.id == armyId then 
			return army
		end
	end
end

function class:FindArmyBySourceId(sourceId)
	for _, army in ipairs(self.armies) do
		if army.sourceId == sourceId then 
			return army
		end
	end
end

function class:FindWarriorById(id)
	for _, army in ipairs(self.armies) do
		local target = army:FindWarriorById(id)
		if target then
			return target
		end
	end
end

function class:IsPlayerInBattle(armySourceId, sourceId)
	local army = self:FindArmyBySourceId(armySourceId);
	if army then 
		return army:IsPlayerIn(sourceId)
	end 
end


function class:AddArmyData(marchArmyData)	
	local sourceId = marchArmyData.asid
	local army = self:FindArmyBySourceId(sourceId)
	
	if not army then 
		army = self:AddArmy()
		army.sourceId = sourceId
		army:StartFight()
	end
	
	for key, value in ipairs(marchArmyData.warrs) do
		army:AddWarriorSnap(WarriorSnap.new(value))
	end
end

function class:AddArmy()
	local army = Army.new(self)
	army.id = self:AllocateItemId()
	table.insert(self.armies, army)
	return army, #self.armies == 1
end 

function class:AddUserData(user)
	local userId = user.id 
	local asid = user.asid
	
	if not self.users[userId] then 
		if not self.sideUsersCount[asid] then 
			self.sideUsersCount[asid] = 0
		end
		self.sideUsersCount[asid] = self.sideUsersCount[asid] + 1
	end
	
	self.users[userId] = user
	self.techs[userId] = user.ba_tech
	self.pets[userId] = user.ba_pet		--spellGid1, spellLevel1 ...
	
	--parse warrior skill 
	if user.ba_ws then 
		local skills = {}
		for i = 1, #user.ba_ws, 2 do
			local skillConfig = BattleConfigManager.GetWarriorSpellConfig(user.ba_ws[i], user.ba_ws[i+1])	
			local wtype = skillConfig.wtype
			if not skills[wtype] then 
				skills[wtype] = {}
			end
			table.insert(skills[wtype], skillConfig)
		end
		self.warriorSkills[userId] = skills
	end
end

function class:Fight()
	if self.state == class.State.NotStart then	
		for _, army in ipairs(self.armies) do
			army:StartFight()
		end
		
		self.state = class.State.Prepare	
		self.onStart:Handle()
	end 
end

function class:JumpPrepare()
	while self.state == class.State.Prepare do
		self.frameCount = self.frameCount + 1
		if self.frameCount == BattleHelper.PrepareCount then 
			self.state = class.State.Fighting
			break
		end 
	end
end 


local MathFloor = math.floor
function class:Update(elapsedTime, frameHandler)
	local totalTime = self.timeNotCounted + elapsedTime
	local interation = MathFloor(totalTime / BattleHelper.FixedFrameTime)
	local currentInteration = interation
	
	if self.state == class.State.Prepare then 
		local addFrameCount = 0
		if self.frameCount + currentInteration >= BattleHelper.PrepareCount then 
			addFrameCount = BattleHelper.PrepareCount - self.frameCount
			currentInteration = currentInteration - addFrameCount
		else 
			addFrameCount = currentInteration
			currentInteration = 0
		end
		
		for i = 1, addFrameCount do 
			if frameHandler then
				frameHandler(self.frameCount)
			end
			self.frameCount = self.frameCount + 1
			if self.frameCount == BattleHelper.PrepareCount then 
				self.state = class.State.Fighting
			end
		end
	end  
	
	if currentInteration > 0 then 
		if self.state == class.State.Fighting then
			for i = 1, currentInteration do
				if frameHandler then
					frameHandler(self.frameCount)
				end
				
				for _, army in ipairs(self.armies) do
					army:Update()
				end
				
				for _, army in ipairs(self.armies) do
					army:LateUpdate()
				end
				
				-- If only one army is not empty, the battle finishes and the army is the winner.
				local winArmy
				local hasLeftCount
				for _, army in ipairs(self.armies) do
					if not army:IsWarriorsEmpty() then
						hasLeftCount = true 
						if not winArmy then 
							winArmy = army
						else 
							winArmy = nil
							break
						end
					end
				end
				
				-- all army is finished
				if not hasLeftCount then 
					winArmy = self.armies[1]
				end 

				if winArmy then 
					self:Finish(winArmy)
				else
					self.frameCount = self.frameCount + 1
					self.pathSimuLator:Update()
				end 
			end
		end
	end 
	
	self.previousUpdatedTime = BattleHelper.FixedFrameTime * interation
	self.timeNotCounted = totalTime - self.previousUpdatedTime
end

function class:Finish(army)
	if self.state == class.State.Fighting then 
		self.state = class.State.Finished
		self.winArmy = army
		self.winArmy:Win()
		
		--battle finish call back
		self.onFinished:Handle()
		
	end
end

function class:GetAttackArmy()
	return self.armies[2]
end 

function class:GetDefenceArmy()
	return self.armies[1]
end 

function class:Clear()
	self.previousUpdatedTime = 0
    self.timeNotCounted = 0
    self.frameCount = 0
    self.itemId = 0
    self.winArmy = nil
	
	for _, army in ipairs(self.armies) do
		army:Clear()
	end
	
	self.armies = {}
	
	self.state = class.State.NotStart
	
	self.techs = {}
	self.pets = {}
	self.users = {}
	self.sideUsersCount = {}
	
	self.pathSimuLator:Clear()
end


function class:IsNotStart()
	return self.state == class.State.NotStart
end

function class:IsPrepare()
	return self.state == class.State.Prepare
end 

function class:IsFighting()
	return self.state == class.State.Fighting
end 

function class:IsFinished()
	return self.state == class.State.Finished
end

function class:GetPrepareDuration()
	if self:IsPrepare() then 
		return BattleHelper.FixedFrameTime * (BattleHelper.PrepareCount - self.frameCount)
	end
	return 0
end 

function class:AllocateItemId()
	self.itemId = self.itemId + 1
	return self.itemId
end

function class:AddWarriorToBattle(warrior)
	self.onAddWarrior:Handle(warrior)
end

--snap 
function class:GetSnap()
	local result = BattleSnap.new()
            
	--battle manager
	result.itemId = self.itemId

    --army
	result.armies = {}
	for _, army in ipairs(self.armies) do
		table.insert(result.armies, army:GetSnap())
	end
	
	result.frameCount = self.frameCount
	
	result.random = self.battleRandom:GetSnap()

	return result
end

function class:SetSnap(snapData)
	self.itemId = snapData.itemId
	self.frameCount = snapData.frameCount
	
	--create army
	for _, armySnap in ipairs(snapData.armies) do
		local army = Army.new(self)
		table.insert(self.armies, army) --order is important
		army:SetSnap(armySnap)		--set snap 
	end
	
	for _, army in ipairs(self.armies) do
		army:StartFight()
	end
	if self.frameCount >= BattleHelper.PrepareCount then 
		self.state = class.State.Fighting
	else 
		self.state = class.State.Prepare
	end 
	
	if snapData.randomSeed then 
		self.battleRandom:SetSnap(snapData.randomSeed)
	end

end

function class:GetElapsedTime()
	return self.frameCount * BattleHelper.FixedFrameTime
end

function class:PrintBattleResult()
	local result = ""
	
	for _, army in ipairs(self.armies) do 
		for _, warrior in ipairs(army.warriors) do 
			result = result .. warrior.id .. " , " .. warrior.count .. "."
		end
		result = result .. '\n'
	end
	
	result = result .. self.battleRandom.callData
	
	print(result)
end

return class
