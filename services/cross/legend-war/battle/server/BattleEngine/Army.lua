require 'battle/server/BattleEngine/BattleGlobal'
local Warrior = require 'battle/server/BattleEngine/Warrior'
local TowerSpell = require 'battle/server/BattleEngine/TowerSpell'
require 'battle/server/BattleEngine/HeroSpell'
require 'battle/server/BattleEngine/GVGSpell'
require 'battle/server/BattleEngine/ArmySpell'

local pairs = BattlePairs

Army = class()

Army.State =
{
Fighting = 1,
Win = 2,
}

function Army:ctor(battleManager, isAttackSide)
	self.battleManager = battleManager
	self.warriors = {}
	self.userCount = 0
	self.heroSpells = {}
	self.isAttackSide = isAttackSide
	self.titan2Attacks = {}

	self.damageToRate = 0
	self.damageFromRate = 0
	self.subEnemyAttackForPopGap = 0

	self.population = 0
	self.power = 0

end

function Army:AddTowerSpell(gid, level)
	if not self.towerSpells then 
		self.towerSpells = {}
	end
	local towerSpell = TowerSpell.new(self, gid, level)
	self.towerSpells[gid] = towerSpell
	self.autoTowerSpell = true
	return towerSpell
end 


function Army:SetAutoTowerSpell(auto)
	self.autoTowerSpell = auto
end 

function Army:PostSpellExecute(towerSpell, x, y)
	if not self.towerExecutes then 
		self.towerExecutes = {}
	end
	table.insert(self.towerExecutes, {towerSpell, x, y})
end 

function Army:AddWarriorData(data)
	local warrior = self:FindWarriorByType(data.type)
	if not warrior then 
		warrior = Warrior.new(data, self)
		self:AddWarrior(warrior)
	else 
		warrior:AddUnits(data)
	end

	self:UpdatePopulation()
end

function Army:UpdatePopulation()
	self.population = 0
	for _, warrior in ipairs(self.warriors) do
		self.population = self.population + warrior.population
	end
	return self.population
end

function Army:AddHeroSpell(effectGid, effectData, addPop)
	local heroSpell
	for _, spell in ipairs(self.heroSpells) do
		if spell.effectGid == effectGid then
			heroSpell = spell
			break
		end
	end

	if not heroSpell and effectData ~= 0 then
		heroSpell = HeroSpell.CreateSpell(effectGid, self)
		table.insert(self.heroSpells, heroSpell)
        if effectGid == 50397431 then
            self.heroSpell_TwoAttack = heroSpell
        end
	end

	if heroSpell then
		heroSpell:AddEffectData(effectData, addPop / self.population)
	end
end


function Army:AddArmyTechSpell(effectGid, effectData, addPop)
	if not self.techSpells then
		self.techSpells = {}
	end

	local techSpell = self.techSpells[effectGid]

	if not techSpell then
		techSpell = ArmyTechSpell.new(self, effectGid)
		self.techSpells[effectGid] = techSpell
	end

	if techSpell then
		techSpell:AddEffectData(effectData, addPop / self.population)
	end
end

function Army:AddWarrior(warrior)
	table.insert(self.warriors, warrior)
	self.battleManager:AddWarriorToBattle(warrior)
end

local TitanType2Attack = nil
function Army:UpdateTitanAttacks(userId, userTechs, titanType2Configs)
	if not TitanType2Attack then
		TitanType2Attack = {
			[DWarriorType.Titan_Bison] = {
				BattleEffectGid.Titan_Attack, BattleEffectGid.Titan_Bison_Attack,
			},

			[DWarriorType.Titan_Empress] = {
				BattleEffectGid.Titan_Attack, BattleEffectGid.Titan_Empress_Attack,
			},
		}
	end

	--计算科技 amount
	for wType, config in pairs(titanType2Configs) do
		if not self.titan2Attacks[wType] then
			self.titan2Attacks[wType] = {total = 0, user2Attack = {}}
		end

		local userId2Attack = {attack = config.attack, rate = 0}
		self.titan2Attacks[wType].user2Attack[userId] = userId2Attack

		local checkAttackTech = TitanType2Attack[wType]
		for _, gid in ipairs(checkAttackTech) do
			userId2Attack.attack = userId2Attack.attack + (userTechs[gid] or 0)
		end

		self.titan2Attacks[wType].total = self.titan2Attacks[wType].total + userId2Attack.attack
	end

	for _, v1 in pairs(self.titan2Attacks) do
		local total = v1.total
		local user2Attack = v1.user2Attack
		for _, v2 in pairs(user2Attack) do
			v2.rate = v2.attack / total
		end
	end

end

function Army:GetTitanAttackRate(userId, warriorType)
	return self.titan2Attacks[warriorType].user2Attack[userId].rate
end

function Army:Clear()
	self.warriors = {}
	self.towerSpells = nil
	self.userCount = 0
	self.towerRecords = nil
	self.towerExecutes = nil
	self.towerReplays = nil
	self.population = 0
	self.heroSpells = {}
	self.criticalRate = nil
	self.techSpells = nil

	self.gvgSpellGids = nil
	self.gvgSpells = nil

	self.titan2Attacks = {}

	self.damageToRate = 0
	self.damageFromRate = 0

	--sub attack rate
	self.subEnemyAttackForPopGap = 0
end

function Army:StartFight()
	self.state = Army.State.Fighting

	for _, warrior in pairs(self.warriors) do
		self.power = self.power + warrior.power
	end
end

function Army:InitGVGSpells()
	local spells = CreateGVGSpells(self.gvgSpellGids, self.gvgUserId, self, BattleConfigManager.GetGVGSpellConfigs())
	if #spells > 0 then
		self.gvgSpells = spells
	end
end

function Army:UpdatePower()
	self.power = 0
	
	for _, warrior in pairs(self.warriors) do
		self.power = self.power + warrior.power
	end
	return self.power
end 

function Army:GetNearestTarget(source)
	local distance = -1
	local result = nil
	local targetArmy = self.targetArmy
	
	if #targetArmy.warriors == 1 then 
		result = targetArmy.warriors[1]
		source.onlyOneTarget = true
	else
		if source.onlyOneTarget then 
			source.onlyOneTarget = false
			source.agent.extendRange = nil
		end 
		for _, target in ipairs(targetArmy.warriors) do
			if source.banTarget ~= target then 
				local disX, disY = source:GetDistance(target)
				if distance == -1 or disX + disY < distance then 
					result = target
					distance = disX + disY
				end	
			end 
		end
	end 
	return result
end

function Army:GetRandomTarget()
    return self.warriors[self.battleManager.battleRandom:RandomInt(#self.warriors)]
end

---@param source BattleEngineWarrior
function Army:GetTargetsForSkill(source, skillConfig, attackTarget)
	local result = {}
	for targetType,_ in pairs(skillConfig.targetTypes) do
		local targets = self:GetTargetsByType(source, targetType, attackTarget)
		if #targets > 0 then
			result[targetType] = targets
		end
	end
	
	return result
end

local SkillRangeFactor =
{
	default = 2,
	[DWarriorType.TeslaMan] = 3,
}

---@param source BattleEngineWarrior
function Army:GetTargetsByType(source, targetType, attackTarget)

	local warriors = nil
	
	if SkillEffectTargetType.Ally == targetType or SkillEffectTargetType.AllyAll == targetType then
		warriors = self.warriors
	elseif SkillEffectTargetType.Enemy == targetType or SkillEffectTargetType.EnemyAll == targetType then
		warriors = self.targetArmy.warriors

	elseif SkillEffectTargetType.Self == targetType then
		warriors = { source }
	elseif SkillEffectTargetType.Attackee == targetType then
		warriors = { attackTarget }
	end
	
	if SkillEffectTargetType.EnemyAll == targetType or SkillEffectTargetType.AllyAll == targetType then 
		return warriors
	else 
		local result = {}
		local skillRange = SkillRangeFactor[source.wtype] or SkillRangeFactor.default
		
		for _,target in ipairs(warriors) do
			-- 技能范围为攻击距离2倍
			if source:IsTargetValid(target, skillRange) then
				table.insert(result, target)
			end
		end
		return result
	end 
end

function Army:GetTargetsInRange(centerX, centerY, range)
	local result = {}
	for _, warrior in ipairs(self.warriors) do
		local distance = warrior:GetDistanceXY(centerX, centerY)
		if distance < range + 0.5 then 
			table.insert(result, warrior)
		end	
	end 
	
	return result
end

function Army:EndDeath()
	self.endDeath = true
end

function Army:Win()
	self.state = Army.State.Win
	if self.endDeath then
		for _, warrior in ipairs(self.warriors) do warrior:StartDie() end
	else
		for _, warrior in ipairs(self.warriors) do warrior:Win() end
	end
end

function Army:Update()
	if self.state == Army.State.Fighting then
		self:UpdateGVGSpells()

		for i = #self.warriors, 1, -1 do
			local warrior = self.warriors[i]
			warrior:Update()
		end

		--hero spells
		for _, v in ipairs(self.heroSpells) do
			v:Update()
		end

		--tech spells
		if self.techSpells then
			for _, v in pairs(self.techSpells) do
				v:Update()
			end

		end
		
		--tower spells
		if self.towerSpells then 
			for _, v in pairs(self.towerSpells) do 
				v:Update()
			end
		end

	end
end

function Army:UpdateGVGSpells()
	if self.gvgSpells then
		for i = #self.gvgSpells, 1, -1 do
			local spell = self.gvgSpells[i]
			spell:Update()
			if spell.finished then
				table.remove(self.gvgSpells, i)
			end
		end
	end
end

function Army:LateUpdate()
	self.power = 0
	self.population = 0

	if self.state == Army.State.Fighting then
		for i = #self.warriors, 1, -1 do
			local warrior = self.warriors[i]

			warrior:LateUpdate()

			if not warrior:IsFighting() then
				table.remove(self.warriors, i)
			else 
				self.power = self.power + warrior.power
				self.population = self.population + warrior.population
			end 
		end
		
		if self.towerExecutes then 
			local frameCount = self.battleManager.frameCount
			for _, v in ipairs(self.towerExecutes) do 
				v[1]:Execute(v[2], v[3])
				if self.towerRecords then 
					table.insert(self.towerRecords, {frameCount, v[1].gid, v[2], v[3]})		-- frame count , gid, x, y
				end
			end
			self.towerExecutes = {}
		end
	end
end

function Army:IsAttackSide() 
	return self.isAttackSide
end 

function Army:IsWarriorsEmpty()
	return #self.warriors == 0
end


function Army:FindWarriorByType(type)
	for _, warrior in ipairs(self.warriors) do
		if type == warrior.wtype then 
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
	
	if #result > 0 then 
		self.userCount = self.userCount - 1
	end
	return result
end

function Army:RefreshAfterTroopAdd()
	if self.isDirtyAdd then
		self.isDirtyAdd = false

		local popRates = self:RefreshPlayerPopRate()

		for _, warrior in ipairs(self.warriors) do
			if warrior.isTitan then
				for _, spell in pairs(warrior.titanSpells) do
					spell:RefreshByPopRate(popRates)
				end
			end
		end
	end
end

function Army:RefreshPlayerPopRate()
	local player2PopCount = {}
	local totalPop = 0
	for _, warrior in ipairs(self.warriors) do
		for _, v in ipairs(warrior.gidPlayerDatas) do
			for playerId, count in pairs(v.datas) do
				if not player2PopCount[playerId] then
					player2PopCount[playerId] = 0
				end
				local popCount = warrior.config.population * count
				player2PopCount[playerId] = player2PopCount[playerId] + popCount
				totalPop = totalPop + popCount
			end
		end
	end

	local result = {}
	for  id, popCount in pairs(player2PopCount) do
		result[id] = popCount / totalPop
	end
	return result
end

function Army:PrintBattleResult()
	print("Army Data : " .. tostring(self.isAttackSide))
	
	for _, warrior in ipairs(self.warriors) do 
		print("Warrior Data : " .. warrior.wtype .. " , count : " .. warrior.count .. " , x : " .. warrior.x .. " , y : " .. warrior.y)
	end
	
	print("Army Data : End")
end

function myFormat(n)
	if not n then
		return "nil"
	end

	if (n==0) then
		return "0"
	end
	if (n==math.floor(n)) then
		return "" .. n
	end
	return string.format("%14.10e", n)
end

function myFormatTable(name, tableData)
	if (tableData) then
		local result = ""
		for key, value in  pairs(tableData) do
			result = result .. name .. " key:" .. key .. ",value:" .. myFormat(value) .. "\n"
		end
		return result .. "\n"
	else
		return name .. " null\n\n"
	end
end

function Army:BattleResultToString()
	local result = "Army Data : " .. tostring(self.isAttackSide) .. "\n"
	for _, warrior in ipairs(self.warriors) do
		result = result .. ("Warrior Data : " .. warrior.wtype .. " , count : " .. myFormat(warrior.count) .. " , x : " .. myFormat(warrior.x) .. " , y : " .. myFormat(warrior.y) .. " , state : " .. warrior.state .. " , shield : " .. myFormat(warrior.shield) .. " , hp : " .. myFormat(warrior.hp) .. "\n")
		result = result .. string.format("buff_speed=%s,buff_attack=%s,buff_damageResist=%s,buff_defence=%s,buff_hp=%s\n",
				myFormat(warrior.buff_speed), myFormat(warrior.buff_attack), myFormat(warrior.buff_damageResist), myFormat(warrior.buff_defence), myFormat(warrior.buff_hp))
		result = result .. string.format("attack=%s,defence=%s,titanPveTotalRate=%s,singleAttack=%s,singleDefence=%s,shieldDamageRatio=%s\n", myFormat(warrior.attack),
				myFormat(warrior.defence), myFormat(warrior.titanPveTotalRate), myFormat(warrior.singleAttack), myFormat(warrior.singleDefence),
				myFormat(warrior.shieldDamageRatio))

		result = result .. myFormatTable("damageRatioOnRegions", warrior.damageRatioOnRegions)
		result = result .. myFormatTable("damageRatioOnRows", warrior.damageRatioOnRows)

		result = result .. string.format("gvg_refDamageRate=%s,gvg_damageRate=%s,gvg_subDamageRate=%s\n\n", myFormat(warrior.gvg_refDamageRate), myFormat(warrior.gvg_damageRate), myFormat(warrior.gvg_subDamageRate))

		result = result .. myFormatTable("singleAttack2Types", warrior.singleAttack2Types)
		result = result .. myFormatTable("singleDefence2Types", warrior.singleDefence2Types)
		result = result .. myFormatTable("attack2Types", warrior.attack2Types)
		result = result .. myFormatTable("defence2Types", warrior.defence2Types)

		if warrior.gidPlayerDatas then
			for _, data in ipairs(warrior.gidPlayerDatas) do
				result = result .. "gidPlayerDatas gid : " .. data.gid .. " , level : " .. data.level .. " , count : " .. myFormat(data.count) .. " , attack : " .. myFormat(data.attack) .. "\n";
			end
		end
		if warrior.effectTargets then
			result = result .. "effectTargets: "
			for i, targets in pairs(warrior.effectTargets) do
				for _,t in ipairs(targets) do
					result = result .. t.wtype .. ","
				end
				result = result .. ";"
			end
			result = result .. "\n"
		end

		result = result .. "\n"
	end
	if self.heroSpells then
		result = result .. "HeroSpell : "
		for _, spell in ipairs(self.heroSpells) do
			result = result .. spell.effectGid .. ","
		end
		result = result .. "\n"
	end

	if self.towerSpells then
		for _, spell in pairs(self.towerSpells) do
			result = result .. "TowerSpell gid=" .. spell.gid .. ", level=" .. spell.level  .. ", damage=" .. myFormat(spell.damage) .. "\n";
		end
	end
	
	result = result .. "Army Data : End\n"
	result = result .. "battleRandom: " .. myFormat(self.battleManager.battleRandom.result) .. "\n"
	return result
end

function Army:GetLeftBossHp()
	for _, warrior in ipairs(self.warriors) do
		if DWarriorType.IsBoss_Worm(warrior.wtype) or
				warrior.wtype == DWarriorType.Boss_Dragon or
				warrior.wtype == DWarriorType.Boss_Terr or
				warrior.wtype == DWarriorType.Boss_ZombieKing or
				warrior.wtype == DWarriorType.Boss_Alli or
				warrior.wtype == DWarriorType.Boss_Buster or
				DWarriorType.IsBoss_Daily(warrior.wtype) then

			return warrior.count
		end
	end

	return 0
end

function Army:GetWarriorLeftHpRate(type)
	for _, warrior in ipairs(self.warriors) do
		if warrior.wtype == type then
			return warrior.hp / warrior.totalHp
		end
	end

	return 0
end









