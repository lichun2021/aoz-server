require 'battle/server/Global'
require 'battle/server/BattleEngine/BattleHelper'

BattleConfigManager = {}

local warriorConfigs 
local petSpellConfigs 
local warriorSpellConfigs

local warriorFormationConfigs 
local versionId = 0	


function BattleConfigManager.Initiate(vId, warriorPBConfigs, petPBSpellConfigs, warriorSpellPBConfigs, formationPBConfigs)	
	versionId = vId
	
	warriorConfigs = warriorPBConfigs
	petSpellConfigs = petPBSpellConfigs
	warriorSpellConfigs = warriorSpellPBConfigs
	
	--formation 
	warriorFormationConfigs = {}
	for _, formationPBConfig in pairs(formationPBConfigs) do 
		warriorFormationConfigs[formationPBConfig.wty] = formationPBConfig.gc
	end
end 

function BattleConfigManager.GetWarriorConfig(warriorGid)
	return warriorConfigs[warriorGid] 
end

function BattleConfigManager.GetPetSpellConfig(gid, level)
	local lv = level or 0
	return petSpellConfigs[gid][lv + 1]
end

function BattleConfigManager.GetWarriorFormation(modelType, count)
	local dataList = warriorFormationConfigs[modelType]
	return dataList[2], dataList[3], dataList[4]
end

function BattleConfigManager.GetWarriorSpellConfig(gid, level)
	local lv = level or 0 
	return warriorSpellConfigs[gid][lv + 1]
end 
