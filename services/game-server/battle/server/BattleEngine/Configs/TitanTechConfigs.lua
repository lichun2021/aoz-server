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
    --self.preview = mp.pr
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

---@class TitanEquipSkillLevelConfig
---@field gid number
---@field level number
---@field titanType number
---@field fightPowerInt number
---@field castData number[]
---@field effects number[]
---@field costItem Reward[]
TitanEquipSkillLevelConfig = class()

function TitanEquipSkillLevelConfig:ctor(mp, gid)
    self.gid = gid
    self.level = mp.lv
    self.titanType = mp.t_type
    self.fightPowerInt = mp.power
    self.effects = mp.att_eff
    self.castData = mp.cast_data
    self.needLevel = mp.need_lv

    --for client
    --self.costItem = ConvertToRewardList(mp.cost_i)
    --self.preview = mp.pr
    --for client end
end

function TitanEquipSkillLevelConfig:GetItemData()
    local data = {}
    for _, v in ipairs(self.costItem) do
        local d = CopyTable(v)
        d.level = d.level - 1
        table.insert(data, d)
    end
    return data
end

---@class TitanEquipSkillConfig
---@field equipGid number
---@field gid number
---@field titanType number
---@field configs table<number, TitanEquipSkillLevelConfig>
TitanEquipSkillConfig = class()

function TitanEquipSkillConfig:ctor(mp)
    self.equipGid = mp.e_gid
    self.gid = mp.gid
    self.configs = {}
    for _, v in ipairs(mp.lv_confs) do
        local config = TitanEquipSkillLevelConfig.new(v, self.gid)
        self.configs[config.level] = config
    end
    self.titanType = self.configs[1].titanType
end

function TitanEquipSkillConfig:GetLevelConfig(level)
    return self.configs[level]
end

function TitanEquipSkillConfig:GetMaxLevel()
    return table.maxn(self.configs)
end

---@class TitanEquipSkillConfigs
---@field equipGidMap table<number, TitanEquipPartConfig>
---@field skillGidMap table<number, number>
TitanEquipSkillConfigs = class()

function TitanEquipSkillConfigs:FromMp(mp)
    self.equipGidMap = {}
    self.skillGidMap = {}
    self.titanTypeMap = {}
    for _, v in ipairs(mp) do
        local config = TitanEquipSkillConfig.new(v)
        self.equipGidMap[config.equipGid] = config
        self.skillGidMap[config.gid] = config.equipGid

        if self.titanTypeMap[config.titanType] == nil then
            self.titanTypeMap[config.titanType] = {}
        end
        self.titanTypeMap[config.titanType][config.equipGid] = config
    end
end

function TitanEquipSkillConfigs:GetConfig(equipGid)
    return self.equipGidMap[equipGid]
end

function TitanEquipSkillConfigs:GetConfigByGid(gid)
    return self.equipGidMap[self.skillGidMap[gid]]
end

function TitanEquipSkillConfigs:GetConfigByType(titanType)
    return self.titanTypeMap[titanType]
end
