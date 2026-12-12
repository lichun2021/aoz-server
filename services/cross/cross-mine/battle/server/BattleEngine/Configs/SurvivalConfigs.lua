--for client
--require 'battle/server/BattleEngine/BattleGlobal'
--for client end

---@class SurvivalConfig
local SurvivalConfig = class()
function SurvivalConfig:ctor(mp)
    self.gid = mp.g
    self.level = 0
    self.type = mp.t
    self.isGold = mp.g_sold
    self.duration = mp.m
    self.price = mp.p
    self.quality = mp.q
    self.sort = mp.s
    self.isSold = mp.sold
    self.effects = mp.e
    self.effects1 = mp.e1
    self.goldList = mp.gold
    self.useLimit = mp.ul
end

function SurvivalConfig:GetItemCostGidNumber(buyTimes)
    if self.isGold then
        buyTimes = buyTimes + 1
        local gold = self.goldList[buyTimes]
        if gold ~= nil then
            return 67174411, gold
        end
    end
    return 67240392, self.price
end

function SurvivalConfig:GetItemName()
    return MultiLanguage:GetGIDName(self.gid)
end

function SurvivalConfig:IsSold()
    return self.isSold
end

function SurvivalConfig:GetItemDescription()
    local valueTable = {}
    if self.gid == PropertyType.SurvivalProtect or self.gid == PropertyType.SurvivalFog then
        table.insert(valueTable, self.duration .. MultiLanguage:GetTextById("minute"))
    elseif self.gid == PropertyType.SurvivalHacker then
        table.insert(valueTable, self.effects[2] * 0.1)
        table.insert(valueTable, self.effects1[1] * 0.1)
        table.insert(valueTable, self.duration)
    elseif self.gid == PropertyType.SurvivalArmor then
        table.insert(valueTable, self.effects[1] * 0.1)
        table.insert(valueTable, self.effects1[1] * 0.1)
    elseif self.gid == PropertyType.SurvivalAddAttack then
        table.insert(valueTable, self.effects[2] * 0.1)
        table.insert(valueTable, self.effects1[1] * 0.1)
    elseif self.gid == PropertyType.SurvivalBigBomb then
        table.insert(valueTable, self.effects1[1] * 0.1)
        table.insert(valueTable, self.effects1[2])
        table.insert(valueTable, self.duration .. MultiLanguage:GetTextById("minute"))
        table.insert(valueTable, self.effects[2] * 0.1)
        table.insert(valueTable, self.effects1[3])
    end
    return MultiLanguage:GetGIDDescription(self.gid, unpack(valueTable))
end

SurvivalConfigs = class()

function SurvivalConfigs:ctor()
    self.itemConfigMap = {}
end

function SurvivalConfigs:FromMp(mp)
    if not mp then
        return
    end
    for _, data in ipairs(mp) do
        local config = SurvivalConfig.new(data)
        self.itemConfigMap[config.gid] = config
    end
end

function SurvivalConfigs:GetItemConfig(gid)
    return self.itemConfigMap[gid]
end

---@return DG_ItemConfig[]
function SurvivalConfigs:GetSortItemConfigList()
    local list = {}
    for _, v in pairs(self.itemConfigMap) do
        table.insert(list, v)
    end
    table.sort(list, function(a, b)
        return a.sort < b.sort
    end)
    return list
end
