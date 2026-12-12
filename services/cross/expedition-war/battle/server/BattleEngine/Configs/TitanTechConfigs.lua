--for client
--require 'battle/server/TitanBeast/TitanBeastGlobal'
--for client end

--for server
require "battle/server/BattleEngine/BattleGlobal"
--for server end

---@class TitanTechLevelConfig
---@field gid number
---@field level number
---@field type number
---@field fightPowerInt number
---@field castData number[]
---@field effects number[]
---@field costItem Reward[]
TitanTechLevelConfig = class()

function TitanTechLevelConfig:FromMp(mp)
    self.gid = mp.gid
    self.level = mp.lv
    self.type = mp.t
    self.fightPowerInt = mp.fp
    self.castData = mp.cast_data
    self.effects = mp.att_eff
    --for client
    --self.costItem = ConvertToRewardList(mp.cost_i)
    --for client end
end

---@class TitanTechConfig
---@field gid number
---@field configs table<number, TitanTechLevelConfig>
---@field maxLevel number
---@field sortedLevels number[]
TitanTechConfig = class()

function TitanTechConfig:ctor(gid)
    self.gid = gid
    self.configs = {}
    self.maxLevel = -100
    self.sortedLevels = {}
end

---@param config TitanTechLevelConfig
function TitanTechConfig:AddConfig(config)
    local level = config.level
    self.configs[level] = config
    table.insert(self.sortedLevels, level)
    if self.maxLevel < level then
        self.maxLevel = level
    end
end

function TitanTechConfig:GetConfigByLevel(level)
    return self.configs[level]
end

function TitanTechConfig:GetNextLevel(level)
    for _, lvl in ipairs(self.sortedLevels) do
        if level < lvl then
            return lvl
        end
    end
end

function TitanTechConfig:GetNextLevelConfig(level)
    return self:GetConfigByLevel(self:GetNextLevel(level))
end

---@class TitanTechConfigCategory
---@field type number
---@field configs table<number, TitanTechConfig>
TitanTechConfigCategory = class()

function TitanTechConfigCategory:ctor(titanSkillType)
    self.type = titanSkillType
    self.configs = {}
end

---@class TitanTechConfigs
---@field allConfigs TitanTechConfigCategory
---@field titanActiveSkills TitanTechConfigCategory
---@field titanActiveEnhances TitanTechConfigCategory
---@field titanPassiveOnShows TitanTechConfigCategory
---@field titanTechs TitanTechConfigCategory
---@field categories table<number, TitanTechConfigCategory>
TitanTechConfigs = class()

function TitanTechConfigs:FromMp(mp)
    --for client
    --self.allConfigs = TitanTechConfigCategory.new(TitanSkillType.Invalid)
    --self.titanActiveSkills = TitanTechConfigCategory.new(TitanSkillType.Active)
    --self.titanActiveEnhances = TitanTechConfigCategory.new(TitanSkillType.ActiveEnhance)
    --self.titanPassiveOnShows = TitanTechConfigCategory.new(TitanSkillType.PassiveOnShow)
    --self.titanTechs = TitanTechConfigCategory.new(TitanSkillType.Tech)
    --self.categories = {
        --[TitanSkillType.Active] = self.titanActiveSkills,
        --[TitanSkillType.ActiveEnhance] = self.titanActiveEnhances,
        --[TitanSkillType.PassiveOnShow] = self.titanPassiveOnShows,
        --[TitanSkillType.Tech] = self.titanTechs,
    --}
    --for client end

    --for server
    self.allConfigs = TitanTechConfigCategory.new(1)
    --for server end

    for gid, levels in pairs(mp) do
        local techConfig = self.allConfigs.configs[gid]
        if not techConfig then
            techConfig = TitanTechConfig.new(gid)
            self.allConfigs.configs[gid] = techConfig
        end

        --for client
        --local skillType = GetTitanSKillGidType(gid)
        --local category = self.categories[skillType]
        --if category and not category.configs[gid] then
            --category.configs[gid] = techConfig
        --end
        --for client end

        for _, level in pairs(levels) do
            local techLevel = TitanTechLevelConfig.new()
            techLevel:FromMp(level)
            techConfig:AddConfig(techLevel)
        end
    end

    for _, techConfig in pairs(self.allConfigs.configs) do
        table.sort(techConfig.sortedLevels, function(a, b) return a < b end)
    end
end

---@return TitanTechConfig
function TitanTechConfigs:GetConfigByGid(gid)
    if self.allConfigs then
        return self.allConfigs.configs[gid]
    end
end

---@return TitanTechLevelConfig
function TitanTechConfigs:GetConfigByGidAndLevel(gid, level)
    if self.allConfigs then
        local tech = self.allConfigs.configs[gid]
        return tech and tech:GetConfigByLevel(level)
    end
end

function TitanTechConfigs:GetMaxLevel(gid)
    if self.allConfigs then
        local tech = self.allConfigs.configs[gid]
        return tech and tech.maxLevel
    end
end
