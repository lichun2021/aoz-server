require 'battle/server/Global'
local Warrior = require 'battle/server/BattleEngine/Warrior'

Army = class()

Army.State =
{
Fighting = 1,
Win = 2,
}

function Army:ctor(battleManager)
	self.battleManager = battleManager
	self.warriors = {}
end

function Army:AddWarriorSnap(warriorSnap)
	local warrior = self:FindWarriorByModel(warriorSnap.model)
	if not warrior then 
		warrior = Warrior.new(warriorSnap, self)
		self:AddWarrior(warrior)
	else 
		warrior:AddUnits(warriorSnap.unitSnaps)
	end 
end

function Army:AddWarrior(warrior)
	table.insert(self.warriors, warrior)
	self.battleManager:AddWarriorToBattle(warrior)
end

function Army:Clear()
	self.warriors = {}
end

function Army:StartFight()
	self.state = Army.State.Fighting
	self.power = 0
	
	for _, warrior in pairs(self.warriors) do
		warrior:StartFight()
		self.power = self.power + warrior.power
	end
end

function Army:GetTargetArmy()
	if not self.targetArmy then 
		local armies = self.battleManager.armies
		self.targetArmy = armies[1] == self and armies[2] or armies[1]
	end
	return self.targetArmy
end 

function Army:GetNearestTarget(source, exclude)
	local distance = -1
	local result = nil
	local targetArmy = self:GetTargetArmy()
	
	for _, target in ipairs(targetArmy.warriors) do
		if (not exclude or target ~= source) then 
			local disX, disY = source:GetDistance(target)
			if distance == -1 or disX + disY < distance then 
				result = target
				distance = disX + disY
			end
		end 
	end
			
	return result
end 

function Army:GetTargetNearest(source, exclude)
	local distance = -1
	local result = nil
	
	for _, target in ipairs(self.warriors) do
		if (not exclude or target ~= source) then 
			local disX, disY = source:GetDistance(target)
			if distance == -1 or disX + disY < distance then 
				result = target
				distance = disX + disY
			end
		end 
	end
			
	return result
end

function Army:GetAttackValidTargets(source, count)
	local targetArmy = self:GetTargetArmy()
	local result = {}
	
	for _, target in ipairs(targetArmy.warriors) do
		if source:IsAttackTargetValid(target) then 
			table.insert(result, target)
			count = count - 1
			if count == 0 then 
				return result
			end
		end 
	end
			
	return result
end 

function Army:GetTargetInDistance(source, distance)	
	local target = self:GetTargetNearest(source, true)
	if target then
		local disX, disY = source:GetDistance(target)
		if disX + disY < distance then 
			return target
		end
	end
end 

--far target 
function Army:GetTargetFN(isFar, isEnemy)
	local targetArmy = isEnemy and self:GetTargetArmy() or self
	local result, resultWeight
	for _, warrior in ipairs(targetArmy.warriors) do
		local weight = isFar and warrior:GetFarWeight() or warrior:GetNearWeight()
		if not result or weight > resultWeight then 
			result = warrior
			resultWeight = weight
		end
	end 

	return result
end 

--战力最高的后排兵(除去神兽)
function Army:GetFarTarget(isEnemy)
	local targetArmy = isEnemy and self:GetTargetArmy() or self
	local result, resultWeight
	for _, warrior in ipairs(targetArmy.warriors) do
        if not warrior.isPet and warrior.config:IsFarRange() then 
            local weight = warrior.power
            if not result or weight > resultWeight then 
                result = warrior
                resultWeight = weight
            end
        end
	end 

	return result
end 

function Army:Win()
	self.state = Army.State.Win
	for _, warrior in ipairs(self.warriors) do
		warrior:Win()
	end
end

function Army:Update()
	if self.state == Army.State.Fighting then
		for i = #self.warriors, 1, -1 do
			local warrior = self.warriors[i]
			warrior:Update()
		end
	end
end

function Army:LateUpdate()
	self.power = 0
	if self.state == Army.State.Fighting then
		for i = #self.warriors, 1, -1 do
			local warrior = self.warriors[i]
			warrior:LateUpdate()
				
			if not warrior:IsFighting() then
				table.remove(self.warriors, i)
			else 
				self.power = self.power + warrior.power
			end 
		end
	end
end

function Army:IsAttackSide() 
	return self ~= self.battleManager:GetDefenceArmy() 
end 

function Army:IsWarriorsEmpty()
	return #self.warriors == 0
end

--warrior snap
function Army:GetSnap()
	local result = ArmySnap.new()
	
	result.id = self.id
	result.state = self.state
	result.warriorSnaps = {}
	result.sourceId = self.sourceId
	for _, warrior in ipairs(self.warriors) do
		table.insert(result.warriorSnaps, warrior:GetSnap())
	end
	
	return result
end

function Army:SetSnap(snap)
	self.id = snap.id
	self.sourceId = snap.sourceId
	self.state = snap.state
	
	for _, warriorSnap in ipairs(snap.warriorSnaps) do
		self:AddWarriorSnap(warriorSnap)
	end
end


function Army:FindWarriorByModel(model)
	for _, warrior in ipairs(self.warriors) do
		if model == warrior.model then 
			return warrior
		end
	end
end

function Army:FindWarriorById(id)
	for _, warrior in ipairs(self.warriors) do
		if id == warrior.id then 
			return warrior
		end
	end
end

function Army:IsPlayerIn(sourceId)
	for _, warrior in ipairs(self.warriors) do
		if warrior:IsPlayerIn(sourceId) then 
			return true
		end
	end
end

function Army:RetreatPlayer(sourceId)
	local result = {}
	for _, warrior in ipairs(self.warriors) do
		local retreatItem = warrior:RetreatPlayer(sourceId)
		if retreatItem then 
		    table.insert(result, retreatItem)
		end
	end
	return result
end











