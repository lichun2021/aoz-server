require "battle/server/BattleEngine/BattleHelper"
require "battle/server/Utils/GlobalType"
require "battle/server/base64"
local BattleManager = require "battle/server/BattleEngine/BattleManager"
local BattleLogicManager = require "battle/server/BattleLogicManager"
require "battle/server/BattleEngine/Configs/BattleConfig"
require "battle/server/BattleEngine/Configs/BattleConfigManager"
function loadConfig(confData)
	print("string.len(confData)" .. string.len(confData))
	local mp = require "battle/server/MessagePack"
	local conf = mp.unpack(confData)
	local warriorConfs = {}
	for _, item in ipairs(conf.warrior) do
		local warriorConf = WarriorPBConfig.new()
		warriorConf:FromMp(item)
		warriorConfs[warriorConf.gid] = warriorConf
	end
	
	local spellMp = conf.pet.sps
	local spellConfigs = {}
	for gid, items in pairs(spellMp) do
		local configs = {}
		for _, v in ipairs(items) do 
			local spell = SpellPBConfig.new()
			spell:FromMp(v)
			spell.gid = gid 
			table.insert(configs, spell)
		end
		spellConfigs[gid] = configs
	end
	
	local warriorSkillMp = conf.wmsc
	local warriorSkillConfigs = {}

	for _, item in pairs(warriorSkillMp) do
		local levels = {}
		for _, v in ipairs(item.lvls) do 
			local data = {gid = v.eg, v1 = v.ev1, v2 = v.ev2, wtype = v.st }
			table.insert(levels, data)
		end
		warriorSkillConfigs[item.gid] = levels
	end

	BattleConfigManager.Initiate(0, warriorConfs, spellConfigs, warriorSkillConfigs, conf.warrior_formation)
end

function fight(battleRequestData)
	local mp = require "battle/server/MessagePack"
	local battleRequest = mp.unpack(battleRequestData)
		
	local battleData = battleRequest.battleData
	local fightTime = battleRequest.fightTime
	
	local joinedTroops = {}
	local quitedSoldiers = {}
	local ret = {}
	
	local battleManager = BattleManager.new(BattleHelper.RowCount, BattleHelper.ColumnCount)
	local battleLogicManager = BattleLogicManager.new(battleManager)
	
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
	ret.battleData.joinedTroopDataList = copy(joinedTroops)
	ret.battleData.retreatedUserSoldiers = copy(quitedSoldiers)
	ret.finalBattleData = fightWithTime(battleLogicManager, -1)
	ret.finalBattleData.scores = battleLogicManager.scores
	ret.finalBattleData.worldBossDamage = battleLogicManager.worldBossDamage
	ret.finalBattleData.joinedTroopDataList = copy(joinedTroops)
	ret.finalBattleData.retreatedUserSoldiers = copy(quitedSoldiers)
	ret.totalTime = battleManager.frameCount * BattleHelper.FixedFrameTime * 1000
	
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
	battleData.snap = battleLogicManager.battleManager:GetSnap():ToMp()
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
