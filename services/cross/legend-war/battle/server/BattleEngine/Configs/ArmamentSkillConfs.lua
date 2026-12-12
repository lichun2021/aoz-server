--for client
--require 'battle/server/TitanBeast/TitanBeastGlobal'
--for client end

--for server
require "battle/server/BattleEngine/BattleGlobal"
--for server end

local soldierBuffConfigs

local ArmamentSkillLevelConf = class()
function ArmamentSkillLevelConf:FromMp(mp, isSp)
    --for client
    --local ViewReward = require "battle/server/Data/ServerGen/Reward"
    --self.costItem = ViewReward.new()
    --self.costItem:FromMp(mp.c_i)
    --for client end

    if isSp then
        if soldierBuffConfigs:GetBuffById(mp.effects[1]) then
            self.buffGid = mp.effects[1]
        end
        self.spEffects = mp.effects         --first value second other
    else
        self.effects = ListToTable(mp.effects)
    end

    self.level = mp.lv
    self.power = mp.power
end

local ArmamentSkillConf = class()
function ArmamentSkillConf:FromMp(mp)
    self.gid = mp.gid
    self.levelConfs = {}

    self.effectType = mp.e_t

    for _, lv_conf in pairs(mp.lv_confs) do
        local skillLevelConf = ArmamentSkillLevelConf.new()
        skillLevelConf:FromMp(lv_conf, self.effectType == 2)
        self.levelConfs[skillLevelConf.level] = skillLevelConf
    end
    self.sort = mp.sort
    self.type = mp.type

end

function ArmamentSkillConf:GetConfigByLevel(level)
    return  self.levelConfs[level]
end

ArmamentSkillConfs = class()
function ArmamentSkillConfs:FromMp(mp, soldierBuffs)
    soldierBuffConfigs = soldierBuffs

    self.configs = {}
    self.gidConfigs = {}
    if mp then
        for _,conf in pairs(mp) do
            local skillConf = ArmamentSkillConf.new()
            skillConf:FromMp(conf)
            table.insert(self.configs, skillConf)
            self.gidConfigs[skillConf.gid] = skillConf
        end
    end
end

function ArmamentSkillConfs:GetConfig(gid)
    return self.gidConfigs[gid]
end

