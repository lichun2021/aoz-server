--for client
--require 'battle/server/WarPlane/WarPlaneGlobal'
--for client end

--for server
require "battle/server/BattleEngine/BattleGlobal"
--for server end

---@class WarPlaneTechLevelConfig
---@field gid number
---@field level number
---@field type number
---@field fightPowerInt number
---@field castData number[]
---@field effects number[]
---@field costItem Reward[]
---@field effectShow number[]
WarPlaneTechLevelConfig = class()

function WarPlaneTechLevelConfig:ctor(type, gid)
    self.gid = gid
    self.type = type
end

function WarPlaneTechLevelConfig:FromMp(mp)
    self.level = mp.lv
    self.fightPowerInt = mp.fp
    self.castData = mp.ca_d
    self.effects = mp.at_e
    --for client
    --self.costItem = ConvertToRewardList(mp.co)
    --self.tip = mp.te
    --self.effectShow = mp.at_e_s or mp.at_e
    --self.preview = mp.pr
    --for client end
end

---@class WarPlaneTechConfig
---@field gid number
---@field configs table<number, WarPlaneTechLevelConfig>
---@field maxLevel number
---@field sortedLevels number[]
WarPlaneTechConfig = class()

function WarPlaneTechConfig:ctor(gid)
    self.gid = gid
    self.configs = {}
    self.maxLevel = -100
    self.sortedLevels = {}
end

---@param config WarPlaneTechLevelConfig
function WarPlaneTechConfig:AddConfig(config)
    local level = config.level
    self.configs[level] = config
    table.insert(self.sortedLevels, level)
    if self.maxLevel < level then
        self.maxLevel = level
    end
end

function WarPlaneTechConfig:GetConfigByLevel(level)
    return self.configs[level]
end

function WarPlaneTechConfig:GetNextLevel(level)
    for _, lvl in ipairs(self.sortedLevels) do
        if level < lvl then
            return lvl
        end
    end
end

function WarPlaneTechConfig:GetNextLevelConfig(level)
    return self:GetConfigByLevel(self:GetNextLevel(level))
end

---@class WarPlaneTechConfigs
---@field configs table<number, WarPlaneTechConfig>
WarPlaneTechConfigs = class()

function WarPlaneTechConfigs:FromMp(mp)
    self.configs = {}

    for gid, data in pairs(mp) do
        local techConfig = self.configs[gid]
        if not techConfig then
            techConfig = WarPlaneTechConfig.new(gid)
            self.configs[gid] = techConfig
        end

--[[        --for client
        local skillType = GetTitanSKillGidType(gid)
        local category = self.categories[skillType]
        if category and not category.configs[gid] then
            category.configs[gid] = techConfig
        end
        --for client end]]

        for _, level in pairs(data.lv_conf) do
            local techLevel = WarPlaneTechLevelConfig.new(data.ty, data.gid)
            techLevel:FromMp(level)
            techConfig:AddConfig(techLevel)
        end
    end

    for _, techConfig in pairs(self.configs) do
        table.sort(techConfig.sortedLevels, function(a, b) return a < b end)
    end
end

---@return WarPlaneTechConfig
function WarPlaneTechConfigs:GetConfigByGid(gid)
    if self.configs then
        return self.configs[gid]
    end
end

---@return WarPlaneTechLevelConfig
function WarPlaneTechConfigs:GetConfigByGidAndLevel(gid, level)
    if self.configs then
        local tech = self.configs[gid]
        return tech and tech:GetConfigByLevel(level)
    end
end

function WarPlaneTechConfigs:GetMaxLevel(gid)
    if self.configs then
        local tech = self.configs[gid]
        return tech and tech.maxLevel
    end
end
