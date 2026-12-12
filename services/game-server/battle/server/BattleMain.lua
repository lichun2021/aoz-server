require "battle/server/BattleEngine/BattleHelper"
require "battle/server/BattleEngine/BattleGlobal"
require "battle/server/base64"
local BattleManager = require "battle/server/BattleEngine/BattleManager"
local BattleLogicManager = require "battle/server/BattleLogicManager"
local MultiBattle = require "battle/server/BattleEngine/MultiBattle"
require "battle/server/BattleEngine/Configs/BattleConfig"
require "battle/server/BattleEngine/Configs/BattleConfigManager"
require 'battle/server/BattleEngine/Configs/SoldierActiveSkillConfig'
require 'battle/server/BattleEngine/Configs/SoldierPassiveSkillConfig'
require 'battle/server/BattleEngine/Configs/SoldierBuffConfig'
require 'battle/server/BattleEngine/Configs/TitanTechConfigs'
require 'battle/server/BattleEngine/Configs/ArmamentSkillConfs'
require 'battle/server/BattleEngine/Configs/WarPlaneTechConfigs'
require 'battle/server/BattleEngine/Configs/SurvivalConfigs'
require 'battle/server/BattleEngine/Configs/OccupiedWarConfigs'

local warriors = WarriorPBConfigs.new()
local soldierActiveSkills = SoldierActiveSkillConfig.new()
local soldierPassiveSkills = SoldierPassiveSkillConfig.new()
local soldierBuffs = SoldierBuffConfig.new()
local towerSpells = TowerSpellConfigs.new()
local heroSuperSpells = HeroSuperSpellConfigs.new()
local bioTechSpells = BioTechSpellConfigs.new()
local titanTechs = TitanTechConfigs.new()
local soldierUpdateSkillConfig = SoldierUpdateSkillConfigs.new()
local armamentSkillConfs = ArmamentSkillConfs.new()
local gvgItemConfigs = GVGItemConfigs.new()
local titanEquipSkillConfigs = TitanEquipSkillConfigs.new()
local tkItemConfigs = TKItemConfigs.new()
local warPlaneTechConfigs = WarPlaneTechConfigs.new()
local globalConfigs = BattleGlobalConfig.new()
local survivalConfigs = SurvivalConfigs.new()
local occupiedWarConfigs = OWItemConfigs.new()

function loadConfig1()
	print("hello world")
end

function loadConfig(confData)
	local mp = require "battle/server/MessagePack"
	local data = mp.unpack(confData)
	
	soldierPassiveSkills:FromMp(data.p_spe)
	warriors:FromMp(data.warrior, soldierPassiveSkills)
	soldierActiveSkills:FromMp(data.a_spe)
	soldierBuffs:FromMp(data.buff)
	towerSpells:FromMp(data.d_tower_spell)
	heroSuperSpells:FromMp(data.hero_active_skills)
	bioTechSpells:FromMp(data.bio_skills)
	titanTechs:FromMp(data.titan_confs.tsc)
	soldierUpdateSkillConfig:FromMp(data.warrior_add_skill)
	armamentSkillConfs:FromMp(data.a_s_c, soldierBuffs)
	gvgItemConfigs:FromMp(data.gvg_item);
	titanEquipSkillConfigs:FromMp(data.titan_equip_sk_cs)
	tkItemConfigs:FromMp(data.tk_item)
	globalConfigs:FromMp(data.global)
	warPlaneTechConfigs:FromMp(data.fighter_confs.sk)
	survivalConfigs:FromMp(data.rw_item)
	occupiedWarConfigs:FromMp(data.sur_w_item_c)

	--BattleConfigManager.Initiate(0, warriors.configs, soldierActiveSkills, soldierPassiveSkills, soldierBuffs, towerSpells, heroSuperSpells,bioTechSpells)
	BattleConfigManager.Initiate(0, warriors.configs, soldierActiveSkills, soldierPassiveSkills, soldierUpdateSkillConfig, soldierBuffs, towerSpells, heroSuperSpells,
			bioTechSpells,titanTechs,armamentSkillConfs, gvgItemConfigs,titanEquipSkillConfigs, tkItemConfigs, warPlaneTechConfigs, survivalConfigs, occupiedWarConfigs, globalConfigs)
end

function fight(battleRequestData)
	local mp = require "battle/server/MessagePack"
	local battleRequest = mp.unpack(battleRequestData)
		
	local battleData = battleRequest.battleData
	local fightTime = battleRequest.fightTime
	
	local joinedTroops = {}
	local quitedSoldiers = {}
	local ret = {}
	
	-- local battleManager = BattleManager.new(BattleHelper.RowCount, BattleHelper.ColumnCount)
	local battleLogicManager = BattleLogicManager.new()
	local battleManager = battleLogicManager.battleManager
	
	battleLogicManager.onTroopArrive:Add(function(troops)
		for _,troop in ipairs(troops) do
				table.insert(joinedTroops, copy(troop))
		end 
	end)
	battleLogicManager.onUserRetreat:Add(function(quitUser, removeUnits)
		local removeData = {}
		local userId = quitUser.uid

		for _, removeUnit in ipairs(removeUnits) do 
			for _, typeUnit in ipairs(removeUnit.typeUnits) do
				if not quitedSoldiers[userId] then
					quitedSoldiers[userId] = {}
				end
				if not quitedSoldiers[userId][typeUnit.gid] then
					quitedSoldiers[userId][typeUnit.gid]= 0
				end
				quitedSoldiers[userId][typeUnit.gid] = quitedSoldiers[userId][typeUnit.gid] + typeUnit.count
			end
		end
	end)
	
	battleLogicManager:Fight(battleData)
	
	ret.battleData =fightWithTime(battleLogicManager, fightTime)
	ret.battleData.scores = copy(battleLogicManager.scores)
	ret.battleData.specialArmyDamageSource = copy(battleLogicManager.specialArmyDamageSource)
	ret.battleData.joinedTroopDataList = copy(joinedTroops)
	ret.battleData.retreatedUserSoldiers = copy(quitedSoldiers)
	ret.finalBattleData = fightWithTime(battleLogicManager, -1)
	ret.finalBattleData.scores = battleLogicManager.scores
	ret.finalBattleData.specialArmyDamageSource = battleLogicManager.specialArmyDamageSource
	ret.finalBattleData.joinedTroopDataList = copy(joinedTroops)
	ret.finalBattleData.retreatedUserSoldiers = copy(quitedSoldiers)
	ret.finalBattleData.a_w = battleManager:IsAttackWin()
	ret.totalTime = battleManager.frameCount * (BattleHelper.FixedFrameTime * 1000)
	
	if battleRequest.debugScore then
		local s = ""
		for userId, personScores in pairs(ret.finalBattleData.scores) do
			s = s .. userId .. ":"
			for gid, scorelist in pairs(personScores) do
				s = s .. gid .. "," .. string.format("%0.12f",scorelist[1]) .. "," .. string.format("%0.12f",scorelist[2]) .. "," .. string.format("%0.12f",scorelist[3]) .. ","
			end
			s = s .. ";"
		end
		ret.scoresStr = s
	end
	
	return enc(mp.pack(ret))
end

function fightPve(battleRequestData) 
	local mp = require "battle/server/MessagePack"
	local battleRequest = mp.unpack(battleRequestData)
	
	local battleData = battleRequest.battleData
	local operations = battleRequest.operations

	local multiBattleManager = MultiBattle.new()
	local battleLogicManager = BattleLogicManager.new()
	
	multiBattleManager:Initiate(battleLogicManager, battleData)
	local ret = {}	
	local pveAttackWin, frameCount = multiBattleManager:FightToEndForServer()
	ret.pveAttackWin = pveAttackWin
	ret.frameCount = frameCount
	return enc(mp.pack(ret))
end

function copy(obj)
  if type(obj) ~= 'table' then return obj end
  local res = setmetatable({}, getmetatable(obj))
  for k, v in pairs(obj) do res[copy(k)] = copy(v) end
  return res
end

function fightWithTime(battleLogicManager, fightTime)
	local iterTime = BattleHelper.FixedFrameTime

	local fightToEnd = (fightTime == -1)
	repeat
		battleLogicManager:Update(iterTime)
		if not fightToEnd then
			if fightTime < 0 then
				break
			end
			fightTime = fightTime - iterTime * 1000
		end		
	until battleLogicManager.battleManager:IsFinished()
	local battleData = {}
	battleData.marchingTroops = copy(battleLogicManager.marchingTroops)
	battleData.enteringTroops = copy(battleLogicManager.enteringTroops)
	battleData.retreatingUsers = copy(battleLogicManager.retreatingUsers)
	battleData.leftBossHp = battleLogicManager.battleManager.defenceArmy:GetLeftBossHp()
	battleData.leftAttackBossHp = battleLogicManager.battleManager.attackArmy:GetLeftBossHp()
	battleData.worldDamage = battleLogicManager.worldDamage
	-- battleData.snap = battleLogicManager.battleManager:GetSnap():ToMp()
	battleData.prepareTime = BattleLogicManager.prepareTime
	for k,v in pairs(battleLogicManager.battleData) do
		if battleData[k] == nil then
			battleData[k] = v
		end
	end	
	for k,v in pairs(battleLogicManager.battleData.snap) do
		if battleData.snap[k] == nil then
			battleData.snap[k] = v
		end
	end	
	battleData.attackTitanHp = {}
	battleData.attackTitanHp[DWarriorType.Titan_Empress] = battleLogicManager.battleManager.attackArmy:GetWarriorLeftHpRate(DWarriorType.Titan_Empress);
	battleData.attackTitanHp[DWarriorType.Titan_Bison] = battleLogicManager.battleManager.attackArmy:GetWarriorLeftHpRate(DWarriorType.Titan_Bison)
	
    return battleData
end

function FightTestStart()
	local battleManager = BattleManager.new(BattleHelper.RowCount, BattleHelper.ColumnCount)
	local battleLogicManager = BattleLogicManager.new(battleManager)

	battleManager:PrepareFight()
	battleManager:AddArmy()
	battleManager:AddArmy()
	
	local warriorData = BattleHelper.CreateWarriorDataByInBattleType(BattleHelper.MoveInBattleType.LeftBottom, 33620011, battleManager);
	battleManager.armies[1]:AddWarriorSnap(warriorData)	
	warriorData = BattleHelper.CreateWarriorDataByInBattleType(BattleHelper.MoveInBattleType.RightMiddle, 33620011, battleManager);
	battleManager.armies[2]:AddWarriorSnap(warriorData)	
	battleLogicManager:Fight(battleData)
	battleData =fightWithTime(battleLogicManager, 0)
end 
