--for client
--require 'battle/server/BattleEngine/BattleGlobal'
--for client end

---@class OWItemConfig
---@field addPoints number ���ӻ���
---@field effects number[] �ٷֱ� ����
---@field effects1 number[]
---@field gid number
---@field isGold boolean �Ƿ���Իƽ���
---@field goldList number[] �ƽ���۸�(������仯)
---@field duration number ����ʱ��
---@field price number[] �̵�۸�
---@field quality number
---@field sort number ����
---@field isSold boolean �̵����
---@field type number ����
---@field useLimit number ������������
---@field buffMaxCount number ���buff����
local OWItemConfig = class()
function OWItemConfig:ctor(mp)
    self.addPoints = mp.add_p
    self.effects = mp.e
    self.effects1 = mp.e1
    self.gid = mp.g
    self.isGold = mp.g_sold
    self.goldList = mp.gold
    self.duration = mp.m
    self.price = mp.p
    self.quality = mp.q
    self.sort = mp.s
    self.isSold = mp.sold
    self.type = mp.t
    self.useLimit = mp.ul
    self.buffMaxCount = self.effects and self.effects[2] or 0
end

function OWItemConfig:GetItemCostGidNumber(buyTimes)
    buyTimes = buyTimes + 1
    if self.isGold then
        local gold = self.goldList[buyTimes]
        if gold ~= nil then
            return 67174411, gold
        end

        buyTimes = buyTimes - #self.goldList
    end

    return 67240408, self.price[buyTimes] or self.price[#self.price]
end

function OWItemConfig:GetItemName()
    return MultiLanguage:GetGIDName(self.gid)
end

function OWItemConfig:IsSold()
    return self.isSold
end

function OWItemConfig:GetItemDescription(count)
    if self.gid == PropertyType.OccupiedInstantRecall then
        return MultiLanguage:GetGIDDescription(self.gid, self.addPoints)
    elseif self.gid == PropertyType.OccupiedNodeIntensive or self.gid == PropertyType.OccupiedNodeWeaken then
        if count then
            return MultiLanguage:GetTextById(self.gid == PropertyType.OccupiedNodeIntensive and "civilization_text7" or "civilization_text8", self.effects[1] * 0.1 * count)
        else
            return MultiLanguage:GetGIDDescription(self.gid, self.effects[1] * 0.1, self.duration ,self.effects[2], self.addPoints)
        end
    elseif self.gid == PropertyType.OccupiedIcePiton then
        return MultiLanguage:GetGIDDescription(self.gid, self.effects[1], self.effects[2], self.addPoints)
    elseif self.gid == PropertyType.OccupiedFullArmy then
        return MultiLanguage:GetGIDDescription(self.gid, self.effects1[1]/10, self.effects[2]/10, self.addPoints)
    else
        return MultiLanguage:GetGIDDescription(self.gid, self.effects[1], self.addPoints)
    end
end

OWItemConfigs = class()

function OWItemConfigs:ctor()
    self.itemConfigMap = {}
end

function OWItemConfigs:FromMp(mp)
    if not mp then
        return
    end
    for _, data in ipairs(mp) do
        local config = OWItemConfig.new(data)
        self.itemConfigMap[config.gid] = config
    end
end

function OWItemConfigs:GetItemConfig(gid)
    return self.itemConfigMap[gid]
end

---@return OWItemConfig[]
function OWItemConfigs:GetSortItemConfigList()
    local list = {}
    for _, v in pairs(self.itemConfigMap) do
        if v.gid ~= PropertyType.OccupiedExpansionAttack2 then -- ����2���߷�������
            table.insert(list, v)
        end
    end
    table.sort(list, function(a, b)
        return a.sort < b.sort
    end)
    return list
end
