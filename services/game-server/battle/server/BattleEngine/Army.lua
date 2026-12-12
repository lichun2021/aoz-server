require 'battle/server/BattleEngine/BattleGlobal'
local Warrior = require 'battle/server/BattleEngine/Warrior'
local TowerSpell = require 'battle/server/BattleEngine/TowerSpell'
require 'battle/server/BattleEngine/GVGSpell'
require 'battle/server/BattleEngine/TKSpell'
require 'battle/server/BattleEngine/SurvivalSpell'
require 'battle/server/BattleEngine/OccupiedWarSpell'
require 'battle/server/BattleEngine/ArmyMiscSpell'
local Sorter = require 'battle/server/BattleEngine/ArmySorter'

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
	self.isAttackSide = isAttackSide
	self.titan2Attacks = {}
	self.warPlane2Attacks = {total = 0, user2Attack = {}}

	self.damageToRate = 0
	self.damageFromRate = 0

	self.subEnemyAttackForNT = 0
	self.subEnemyDefenceForNT = 0
	self.addDamageToForNT = 0

	self.criticalRate = 0
	--
	self.single_refDamageRate = 0			--单对单 反伤
	self.single_addDamageRate = 0				--单对单 加伤害
	self.addAttackRate2Type = WarriorType2Map.new()
	self.single_damageImmunityRate = 0		--单对单 伤害免疫
	self.silenceSpell = false

	self.subDamageRate2Warrior = {}
	self.onWarriorChange = {}

	self.population = 0
	self.power = 0

	self.type2Titan = {}

	self.sorter = Sorter.new(self)
end

function Army:AddTowerSpells(towerTechs, towerSpells)
	if self.towerSpells then	--只处理一次
		return
	end
	local attackBaseScale = 0
	local cdBaseScale = 0

	if towerTechs then
		attackBaseScale = towerTechs[TowerEffectGid.TowerSpell_Attack] or 0
		cdBaseScale = towerTechs[TowerEffectGid.TowerSpell_CD] or 0
	end

	attackBaseScale = attackBaseScale / 1000
	cdBaseScale = cdBaseScale / 1000

	for i = 1, #towerSpells, 2 do
		local gid = towerSpells[i]
		local level = towerSpells[i+1]

		if not self.towerSpells then
			self.towerSpells = {}
		end
		local towerSpell = TowerSpell.new(self, gid, level)
		self.towerSpells[gid] = towerSpell
		self.autoTowerSpell = true

		local attackScale = 0
		local cdScale = 0
		if towerTechs then
			local effectGids = TowerGid2EffectGids[towerSpell.gid]
			attackScale = towerTechs[effectGids[1]] or 0
			cdScale = towerTechs[effectGids[2]] or 0
		end

		attackScale = attackScale / 1000 + attackBaseScale
		cdScale = cdScale / 1000 + cdBaseScale

		towerSpell:SetDamageScale(attackScale)
		towerSpell:SetCDScale(cdScale)
	end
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

function Army:AddMiscSpellByTroop(troop)
	local spell2Values = self.battleManager.user2MiscSpellTechs[troop.u_v.id]

	for gid, _ in pairs(ArmyMiscSpell.GidArray) do
		local v = spell2Values[gid] or 0
		if ArmyMiscSpell.CheckSpellValid(gid, self) then
			self:AddMiscSpell(gid, v, troop.population)
		end
	end
end

function Army:AddMiscSpell(effectGid, effectData, addPop)
	if not self.miscSpells then
		self.miscSpells = {}
		self.miscSpellsDone = {}
		self.miscUpdateSpells = {}
	end

	if self.miscSpellsDone[effectGid] then
		return
	end

	local miscSpell = self.miscSpells[effectGid]

	if not miscSpell and effectData == 0 then
		return
	end

	if not miscSpell then
		miscSpell = ArmyMiscSpell.new(effectGid, self)
		self.miscSpells[effectGid] = miscSpell
		if ArmyMiscSpell.IsUpdateAble(effectGid) then
			self.miscUpdateSpells[effectGid] = miscSpell
		end
	end

	miscSpell:AddEffectData(effectData, addPop / self.population)
end


function Army:AddWarriorData(data)
	local warrior = self:FindWarriorByType(data.type)
	if not warrior then
		warrior = Warrior.new(data, self)
		self:AddWarrior(warrior)
		self:WarriorHandle(warrior)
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

function Army:GetTitanAttackRateData(player2Levels)
	local titan2Attacks = {}
	for titanType, _ in pairs(self.titan2Attacks) do
		local user2Attack = {}
		for userId, _ in pairs(player2Levels) do
			local data = self.titan2Attacks[titanType].user2Attack[userId]
			if data ~= nil then
				user2Attack[userId] = data
			end
		end
		local totalAttack = 0
		for _, v in pairs(user2Attack) do
			totalAttack = totalAttack + v.attack
		end
		for _, v in pairs(user2Attack) do
			v.rate = v.attack / totalAttack
		end
		titan2Attacks[titanType] = user2Attack
	end
	return titan2Attacks
end

function Army:UpdateWarPlaneAttacks(userId, userTechs, warPlaneConfig)
	local userId2Attack = {attack = warPlaneConfig.attack + (userTechs[BattleEffectGid.WarPlane_Attack] or 0), rate = 0}
	self.warPlane2Attacks.user2Attack[userId] = userId2Attack

	self.warPlane2Attacks.total = self.warPlane2Attacks.total + userId2Attack.attack

	local total = self.warPlane2Attacks.total
	local user2Attack = self.warPlane2Attacks.user2Attack
	for _, v in pairs(user2Attack) do
		v.rate = v.attack / total
	end
end

function Army:GetWarPlaneAttackRate(userId)
	return self.warPlane2Attacks.user2Attack[userId].rate
end

function Army:GetWarPlaneAttackRateData(player2Levels)
	local user2Attack = {}
	for userId, _ in pairs(player2Levels) do
		user2Attack[userId] = self.warPlane2Attacks.user2Attack[userId]
	end
	local totalAttack = 0
	for _, v in pairs(user2Attack) do
		totalAttack = totalAttack + v.attack
	end
	for _, v in pairs(user2Attack) do
		v.rate = v.attack / totalAttack
	end
	return user2Attack
end

function Army:Clear()
	self.warriors = {}

	self.towerSpells = nil
	self.userCount = 0
	self.towerRecords = nil
	self.towerExecutes = nil
	self.towerReplays = nil
	self.population = 0
	self.criticalRate = 0
	self.miscSpells = nil
	self.miscSpellsDone = nil
	self.miscUpdateSpells = nil

	self.miscSpell_TwoAttack = nil
	self.miscSpell_4SubDamage = nil
	self.miscSpell_50397452 = nil
	self.miscSpell_50397456 = nil
	self.miscSpell_50397457 = nil
	self.miscSpell_50462916 = nil
	self.miscSpell_50397458 = nil
	self.miscSpell_50462920 = nil
	self.miscSpell_50397494 = nil

	self.gvgSpellGids = nil
	self.gvgSpells = nil
	self.tkSpellGids = nil
	self.tkSpells = nil
	self.survivalSpells = nil
	self.occupiedWarSpells = nil

	self.titan2Attacks = {}
	self.warPlane2Attacks = {total = 0, user2Attack = {}}

	self.damageToRate = 0
	self.damageFromRate = 0

	--sub damage for warrior
	self.subDamageRate2Warrior = {}

	self.subEnemyAttackForNT = 0
	self.subEnemyDefenceForNT = 0
	self.addDamageToForNT = 0

	self.single_refDamageRate = 0			--单对单 反伤
	self.single_addDamageRate = 0				--单对单 加伤害
	self.addAttackRate2Type:Reset()
	self.single_damageImmunityRate = 0		--单对单 伤害免疫
	self.silenceSpell = false

	self.type2Titan = {}

	self.onWarriorChange = {}
end

function Army:StartFight()
	self.state = Army.State.Fighting

	self.sorter:Reset()
	for _, warrior in ipairs(self.warriors) do
		self.power = self.power + warrior.power
		self.sorter:InsertWarrior(warrior)
	end

	self.sorter.needSort = false
end

function Army:InitGVGSpells(specialSpell)
	if specialSpell and specialSpell[1] then
		table.insert(self.gvgSpellGids, specialSpell[1])
	end
	local spells = CreateGVGSpells(self.gvgSpellGids, self.gvgUserId, self, BattleConfigManager.GetGVGSpellConfigs(), specialSpell and specialSpell[2])
	if #spells > 0 then
		self.gvgSpells = spells
	end
end

function Army:InitTKSpells(inheritCount, focusCount, stormItemCount, specialSpell)
	self.inheritCount = inheritCount or 0	--传承之力次数
	self.focusCount = focusCount or 0		--集群攻击次数
	self.stormItemCount = stormItemCount or 0	--能量风暴次数
	if specialSpell and specialSpell[1] then
		table.insert(self.tkSpellGids, specialSpell[1])
	end
	local spells = CreateTKSpells(self.tkSpellGids, self.tkUserId, self, BattleConfigManager.GetTKSpellConfigs(), specialSpell and specialSpell[2])
	if #spells > 0 then
		self.tkSpells = spells
	end
end

function Army:InitSurvivalSpells(userId, spellGids)
	self.survivalUserId = userId
	local spells = CreateSurvivalSpells(spellGids, self.survivalUserId, self, BattleConfigManager.GetSurvivalSpellConfigs())
	if #spells > 0 then
		self.survivalSpells = spells
	end
end

function Army:AddOccupiedWarSpells(userId, buffGids, spellGids, battleData_warrs)
	if not self.occupiedWarSpells then
		self.occupiedWarSpells = {}
	end
	CreateOccupiedWarSpells(buffGids, spellGids, userId, self, BattleConfigManager.GetOccupiedWarSpellConfigs(), battleData_warrs)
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
		--if self:IsMissFront2WarPlane(source, result) then
		--	result = nil
		--end
		source.onlyOneTarget = true
	else
		if source.onlyOneTarget then 
			source.onlyOneTarget = false
			source.agent.extendRange = nil
		end 
		for _, target in ipairs(targetArmy.warriors) do
			if source.banTarget ~= target then --and not self:IsMissFront2WarPlane(source, target) then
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

function Army:IsMissFront2WarPlane(source, target, cdFrame)
	return (not cdFrame or cdFrame > 0) and DWarriorType.IsMissFrontWarrior(source.wtype) and DWarriorType.IsWarPlane(target.wtype)
end

function Army:GetRandomTarget()
    return self.warriors[self.battleManager.battleRandom:RandomInt(#self.warriors)]
end

function Army:GetRandomTargetByCount(count, titanPrefer)
	local result = {}
	local warriorCount = #self.warriors

	if warriorCount <= count then
		for _, v in ipairs(self.warriors) do
			table.insert(result, v)
		end
	else
		local needReplace = titanPrefer

		local index
		local margin = warriorCount / count

		for i = 1, count do
			if not index then
				index = self.battleManager.battleRandom:RandomInt(warriorCount)
			else
				index = index + margin
				if index >= warriorCount + 1 then
					index = index - warriorCount
				end
			end
			local target = self.warriors[MathFloor(index)]
			if needReplace and DWarriorType.IsTitan(target.wtype) then
				needReplace = false
			end
			table.insert(result, target)
		end
		
		if needReplace then
			if self.battleManager.battleRandom:Random(0.5) then
				local titan = self.type2Titan[DWarriorType.Titan_Bison] or self.type2Titan[DWarriorType.Titan_Empress]
				if titan then
					result[1] = titan
				end
			else
				local titan = self.type2Titan[DWarriorType.Titan_Empress] or self.type2Titan[DWarriorType.Titan_Bison]
				if titan then
					result[1] = titan
				end
			end
		end

	end

	return result
end

function Army:GetAttRangeRandom(source, factor)
	local distance = source.attackRange * factor
	local targetArmy = self.targetArmy
	local result = nil

	if #targetArmy.warriors == 1 then
		result = targetArmy.warriors[1]
		source.onlyOneTarget = true
	else
		local warriors = {}
		if source.onlyOneTarget then
			source.onlyOneTarget = false
			source.agent.extendRange = nil
		end
		for _, target in ipairs(targetArmy.warriors) do
			if source.banTarget ~= target then
				local disX, disY = source:GetDistance(target)
				if disX + disY < distance then
					table.insert(warriors, target)
				end
			end
		end

		if #warriors == 0 then
			local tempWarriors = {}
			for _, target in ipairs(targetArmy.warriors) do
				if target.isTitan then
					table.insert(tempWarriors, target)
				else
					table.insert(warriors, target)
				end
			end
			if #warriors == 0 then
				warriors = tempWarriors
			end
		end

		result = warriors[self.battleManager.battleRandom:RandomInt(#warriors)]
	end

	return result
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

function Army:GetTargetsInRange(centerX, centerY, range, excludeTarget)
	local result = {}
	for _, warrior in ipairs(self.warriors) do
		if warrior ~= excludeTarget then
			local distance = warrior:GetDistanceXY(centerX, centerY)
			if distance < range + 0.5 then
				table.insert(result, warrior)
			end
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

function Army:PreInit()
	if self.state == Army.State.Fighting then
		self.subEnemyAttackForNT = 0
		self.subEnemyDefenceForNT = 0
		self.addDamageToForNT = 0
		self.criticalRate = 0

		self.single_refDamageRate = 0			--单对单 反伤
		self.single_addDamageRate = 0				--单对单 加伤害
		self.addAttackRate2Type:Reset()
		self.single_damageImmunityRate = 0		--单对单 伤害免疫
	end
end

function Army:Pretreat()
	if self.state == Army.State.Fighting then
		--tech spells
		if self.miscUpdateSpells then
			for gid, v in pairs(self.miscUpdateSpells) do
				if v:Update() then
					self.miscUpdateSpells[gid] = nil
					self.miscSpells[gid] = nil
				end
			end
		end
		self:UpdateGVGSpells()
		self:UpdateTKSpells()
		self:UpdateSurvivalSpells()
		self:UpdateOccupiedSpells()
	end
end

function Army:Update()
	if self.state == Army.State.Fighting then
		for i = #self.warriors, 1, -1 do
			local warrior = self.warriors[i]
			warrior:Update()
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

function Army:UpdateTKSpells()
	if self.tkSpells then
		for i = #self.tkSpells, 1, -1 do
			local spell = self.tkSpells[i]
			spell:Update()
			if spell.finished then
				table.remove(self.tkSpells, i)
			end
		end
	end
end

function Army:UpdateSurvivalSpells()
	if self.survivalSpells then
		for i = #self.survivalSpells, 1, -1 do
			local spell = self.survivalSpells[i]
			spell:Update()
			if spell.finished then
				table.remove(self.survivalSpells, i)
			end
		end
	end
end

function Army:UpdateOccupiedSpells()
	if self.occupiedWarSpells then
		for i = #self.occupiedWarSpells, 1, -1 do
			local spell = self.occupiedWarSpells[i]
			spell:Update()
			if spell.finished then
				table.remove(self.occupiedWarSpells, i)
			end
		end
	end
end

function Army:LateUpdate()
	self.power = 0
	self.population = 0

	if self.state == Army.State.Fighting then
		self.sorter:Update()

		local needSort = self.sorter.needSort
		for i = #self.warriors, 1, -1 do
			local warrior = self.warriors[i]

			warrior:LateUpdate()

			if not warrior:IsFighting() then
				table.remove(self.warriors, i)
			else 
				self.power = self.power + warrior.power
				self.population = self.population + warrior.population
				if needSort then
					self.sorter:InsertWarrior(warrior)
				end
			end

			self.sorter.needSort = false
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
		result = result .. string.format("attack=%s,defence=%s,titanPveTotalRate=%s,warPlanePveTotalRate=%s,singleAttack=%s,singleDefence=%s,shieldDamageRatio=%s\n", myFormat(warrior.attack),
				myFormat(warrior.defence), myFormat(warrior.titanPveTotalRate), myFormat(warrior.warPlanePveTotalRate), myFormat(warrior.singleAttack), myFormat(warrior.singleDefence),
				myFormat(warrior.shieldDamageRatio))

		--result = result .. myFormatTable("damageRatioOnRegions", warrior.damageRatioOnRegions)
		result = result .. myFormatTable("damageRatioOnRows", warrior.damageRatioOnRows)

		--result = result .. string.format("single_refDamageRate=%s,single_addDamageRate=%s\n\n", myFormat(warrior.army.single_refDamageRate), myFormat(warrior.army.single_addDamageRate))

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

function Army:AddWarriorHandles(func)
	if func then
		table.insert(self.onWarriorChange, func)
		return func
	end
end

function Army:RemoveWarriorHandles(func)
	if self.onWarriorChange then
		table.removeItem(self.onWarriorChange, func)
	end
end

function Army:WarriorHandle(obj)
	for _, func in ipairs(self.onWarriorChange) do
		func(obj)
	end
end







