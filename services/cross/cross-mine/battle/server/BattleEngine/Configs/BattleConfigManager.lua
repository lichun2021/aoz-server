require 'battle/server/BattleEngine/BattleGlobal'

BattleConfigManager = {}

local warriorConfigs
local soldierActiveSkillConfigs
local soldierPassiveSkillConfigs
local soldierUpdateSkillConfigs

local soldierBuffConfigs
local towerSpellConfigs
local heroSpellConfigs
local bioTechSpellConfigs
---@type TitanTechConfigs
local titanTechConfigs

---@type TitanEquipSkillConfigs
local titanEquipSpellConfigs

---@type WarPlaneTechConfigs
local warPlaneTechConfigs

local armorConfigs

local gvgSpellConfigs
local tkSpellConfigs
local battleGlobalConfig
local survivalConfigs
local occupiedWarConfigs

local versionId = 0	


function BattleConfigManager.Initiate(vId, warriorPBConfigs, soldierActiveSkillConfig, soldierPassiveSkillConfig, soldierUpdateSkillConfig,
									  soldierBuffConfig, towerSpellConfig, heroSpellConfig, bioTechSpellConfig,
									  titanTechConfig, armorConfig, gvgSpellConfig, titanEquipSpellConfig, tkItemConfig, warPlaneTechConfig,
									  survivalItemConfig, occupiedWarItemConfig, globalConfig)
	versionId = vId
	
	warriorConfigs = warriorPBConfigs 
	
	soldierActiveSkillConfigs = soldierActiveSkillConfig
	soldierPassiveSkillConfigs = soldierPassiveSkillConfig
	soldierUpdateSkillConfigs = soldierUpdateSkillConfig

	soldierBuffConfigs = soldierBuffConfig
	towerSpellConfigs = towerSpellConfig
	heroSpellConfigs = heroSpellConfig
	bioTechSpellConfigs = bioTechSpellConfig
	titanTechConfigs = titanTechConfig
	titanEquipSpellConfigs = titanEquipSpellConfig

	armorConfigs = armorConfig

	gvgSpellConfigs = gvgSpellConfig
	tkSpellConfigs = tkItemConfig

	warPlaneTechConfigs = warPlaneTechConfig
	survivalConfigs = survivalItemConfig
	occupiedWarConfigs = occupiedWarItemConfig

	battleGlobalConfig = globalConfig
end 

function BattleConfigManager.GetWarriorConfig(warriorGid)
	return warriorConfigs[warriorGid] 
end

function BattleConfigManager.GetSoldierSkillConfig(skillgid)
	return soldierActiveSkillConfigs:GetSkillById(skillgid) or soldierPassiveSkillConfigs:GetSkillById(skillgid)
end

function BattleConfigManager.GetSoldierActiveSkillConfig(skillgid)
	return soldierActiveSkillConfigs:GetSkillById(skillgid)
end

function BattleConfigManager.GetSoldierPassiveSkillConfig(skillgid)
	return soldierPassiveSkillConfigs:GetSkillById(skillgid)
end

function BattleConfigManager.GetSoldierUpdateSkillConfig(skillGid)
	return soldierUpdateSkillConfigs:GetConfig(skillGid)
end

function BattleConfigManager.GetSoldierSkillBuffConfig(buffgid)
	return soldierBuffConfigs:GetBuffById(buffgid)
end

function BattleConfigManager.GetTowerSpellConfig(gid)
	return towerSpellConfigs:GetSpellConfig(gid)
end

function BattleConfigManager.GetHeroSpellConfig(gid)
	return heroSpellConfigs:GetConfig(gid)
end

function BattleConfigManager.GetBioTechSpellConfig(gid)
	return bioTechSpellConfigs:GetConfig(gid)
end

function BattleConfigManager.GetTitanTechConfigByGid(gid)
	return titanTechConfigs:GetConfigByGid(gid)
end

function BattleConfigManager.GetTitanEquipSpellConfigByGid(gid)
	return titanEquipSpellConfigs and titanEquipSpellConfigs:GetConfigByGid(gid)
end

function BattleConfigManager.GetTitanTechConfigByGidAndLevel(gid, level)
    return titanTechConfigs:GetConfigByGidAndLevel(gid, level)
end

function BattleConfigManager.GetWarPlaneTechConfigByGid(gid)
	return warPlaneTechConfigs:GetConfigByGid(gid)
end

function BattleConfigManager.GetArmorConfigs()
	return armorConfigs
end

function BattleConfigManager.GetGVGSpellConfigs()
	return gvgSpellConfigs
end

function BattleConfigManager.GetTKSpellConfigs()
	return tkSpellConfigs
end

function BattleConfigManager.GetSurvivalSpellConfigs()
	return survivalConfigs
end

function BattleConfigManager.GetOccupiedWarSpellConfigs()
	return occupiedWarConfigs
end

function BattleConfigManager.GetGlobalConfig()
	return battleGlobalConfig
end
