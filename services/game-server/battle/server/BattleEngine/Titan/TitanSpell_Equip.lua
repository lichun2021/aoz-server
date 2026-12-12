require 'battle/server/BattleEngine/Titan/TitanSpell'

local pairs = BattlePairs

---@class TitanSpell_EmpressFrontBlood_Equip
TitanSpell_EmpressFrontBlood_Equip = class(TitanSpell_Equip)
function TitanSpell_EmpressFrontBlood_Equip:ctor(gid, warrior)
    TitanSpell_Equip.ctor(self, gid, warrior)

    self:ParseBuffConfig(self.levelConfigs[0].effects[1])

    self:ParseCastData()

end

function TitanSpell_EmpressFrontBlood_Equip:Execute()
    for _, warrior in ipairs(self.army.warriors) do
        if warrior.battleRow == SoldierRow.Front then
            warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
            --for client
            --self.battleManager.onTitanSpell_Launch:Handle(self, warrior)
            --for client end
        end
    end


    return true
end

function TitanSpell_EmpressFrontBlood_Equip:Update()
    self:Update_Cast()
end

function TitanSpell_EmpressFrontBlood_Equip:RemoveBuff(warrior)
    warrior.buffManager:RemoveBuffMix(self.buffGid)
end


---@class TitanSpell_EmpressSubDamage_Equip
TitanSpell_EmpressSubDamage_Equip = class(TitanSpell_Equip)
function TitanSpell_EmpressSubDamage_Equip:ctor(gid, warrior)
    TitanSpell_Equip.ctor(self, gid, warrior)

    self.subDamageRate = 0
    self.onWarriorChangeHandle = self.army:AddWarriorHandles(function(warrior)
        self:SetSubDamageRate()
    end)
end

function TitanSpell_EmpressSubDamage_Equip:RefreshByTitanCount()
    self.subDamageRate = 0
    local titan2Attacks = self.army:GetTitanAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = titan2Attacks[self.warriorConfig.wtype][userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.subDamageRate = self.subDamageRate + rate * data
    end
end

function TitanSpell_EmpressSubDamage_Equip:SetSubDamageRate(clear)
    if self:HasFrontSoldier(self.army.warriors) and not clear then
        self:SetSubDamageRateNoFront(self.army, self.subDamageRate)
    else
        self:SetSubDamageRateNoFront(self.army, 0)
    end
    return 0
end

function TitanSpell_EmpressSubDamage_Equip:SetSubDamageRateNoFront(army, value)
    for _, warrior in ipairs(army.warriors) do
        if warrior.battleRow == SoldierRow.Front then
            army.subDamageRate2Warrior[warrior.wtype] = 0
        else
            army.subDamageRate2Warrior[warrior.wtype] = value
        end
    end
end

function TitanSpell_EmpressSubDamage_Equip:Clear()
    self:SetSubDamageRate(true)
    if self.onWarriorChangeHandle then
        self.army:RemoveWarriorHandles(self.onWarriorChangeHandle)
    end
end

---@class TitanSpell_EmpressAddTail_Equip
TitanSpell_EmpressAddTail_Equip = class(TitanSpell_Equip)
function TitanSpell_EmpressAddTail_Equip:ctor(gid, warrior)
    TitanSpell_Equip.ctor(self, gid, warrior)

    self.damageRate = 0

    self.targetSpell = self.warrior.titanSpells[TitanSpellType.Empress_Tail]
    if self.targetSpell then
        self.targetSpell.equipSpell = self
    end
end

function TitanSpell_EmpressAddTail_Equip:RefreshByTitanCount()
    self.damageRate = 0
    local titan2Attacks = self.army:GetTitanAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = titan2Attacks[self.warriorConfig.wtype][userId].rate
        local data = (self.levelConfigs[level].effects[2] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end
end

function TitanSpell_EmpressAddTail_Equip:GetPlusRate()
    if self:HasFrontSoldier(self.army.warriors) then
        return self.damageRate
    end
    return 0
end


---@class TitanSpell_BisonRuinLightingEquip
TitanSpell_BisonRuinLightingEquip = class(TitanSpell_Equip)
function TitanSpell_BisonRuinLightingEquip:ctor(gid, warrior)
    TitanSpell_Equip.ctor(self, gid, warrior)

    self.damageRate = 0
    self.targetCount = 0

    self:ParseCastData()
end

function TitanSpell_BisonRuinLightingEquip:RefreshByTitanCount()
    self.damageRate = 0
    self.targetCount = 0
    local titan2Attacks = self.army:GetTitanAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = titan2Attacks[self.warriorConfig.wtype][userId].rate
        local data = (self.levelConfigs[level].effects[1] * self.levelConfigs[level].effects[2] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
        if self.targetCount < self.levelConfigs[level].effects[2] then
            self.targetCount = self.levelConfigs[level].effects[2]
        end
    end
end

function TitanSpell_BisonRuinLightingEquip:Execute()
    if self.damageRate <= 0 or self.targetCount <= 0 then
        return
    end

    local sortTargets = self.targetArmy.sorter.hpArray
    local maxTargetCount = math.min(self.targetCount, #sortTargets)
    local realRate = maxTargetCount > 0 and self.damageRate / maxTargetCount or self.damageRate

    self.waitFrame = 1
    self.executeFunc = {}
    self.targetCount = maxTargetCount   --攻击目标数量
    self.hasFightedCount = 0    --已经产生伤害的数量
    self.killedCount = 0    --已经击杀数量

    for i = 1, maxTargetCount do
        self.executeFunc[i] = function()
            local target = sortTargets[i]
            if target.hp <= 0 then
                self:CountDieWarrior()
            else
                target:ReceiveDamage(self.warrior, {damage = self.warrior:GetDamageData(target) * realRate, delay = 1, killExecute = function (dieWarrior)
                    if dieWarrior then
                        if self and self.damageRate > 0 and self.equipSpell then
                            self.equipSpell:AddBuffExtra()
                        end
                    end
                    self:CountDieWarrior(dieWarrior)
                end, type = DamageType.TitanLaser} )
            end
            if self.equipSpell2 then
                self.equipSpell2:AddBuff(target)
            end

            --for client
            --self.battleManager.onTitanSpell_Launch:Handle(self, {source = i ==1 and self.warrior or sortTargets[i-1], target = target})
            --for client end
        end
    end

    if self.equipSpell then
        self.equipSpell:AddBuff()
    end

    return true
end

function TitanSpell_BisonRuinLightingEquip:Update()
    if self.waitFrame then
        self.waitFrame = self.waitFrame - 1
        if self.waitFrame == 0 then
            local func = self.executeFunc[1]
            table.remove(self.executeFunc, 1)
            if func then
                func()
            end
            if #self.executeFunc == 0 then
                self.waitFrame = nil
            else
                self.waitFrame = 10
            end
        end
    end

    self:Update_Cast()
end

function TitanSpell_BisonRuinLightingEquip:CountDieWarrior(isDie)
    if self.equipSpell then
        if isDie then
            self.killedCount = self.killedCount + 1
        end
        self.hasFightedCount = self.hasFightedCount + 1
        if self.killedCount > 0 and self.hasFightedCount >= self.targetCount then
            --for client
            --self.battleManager.onTitanSpell_Launch:Handle(self.equipSpell)
            --for client end
        end
    end
end

function TitanSpell_BisonRuinLightingEquip:Clear()
    --self:CountDieWarrior()
end


---@class TitanSpell_BisonThorEquip
TitanSpell_BisonThorEquip = class(TitanSpell_Equip)
function TitanSpell_BisonThorEquip:ctor(gid, warrior)
    TitanSpell_Equip.ctor(self, gid, warrior)

    self:ParseBuffConfig(self.levelConfigs[0].effects[1])
    self:ParseBuffConfig2(self.levelConfigs[0].effects[2])

    self.targetSpell = self.warrior.titanSpells[TitanSpellType.Bison_RuinLighting_Equip]
    if self.targetSpell then
        self.targetSpell.equipSpell = self
    end
end

function TitanSpell_BisonThorEquip:AddBuff()
    for _, warrior in ipairs(self.army.warriors) do
        warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
    end
end

function TitanSpell_BisonThorEquip:AddBuffExtra()
    for _, warrior in ipairs(self.army.warriors) do
        warrior.buffManager:AddBuffMix(self.buffGid2, self.effectGids2, self.effectValues2, self.buffLastFrame2, self.warrior)
    end
end


---@class TitanSpell_BisonPowerReduceEquip
TitanSpell_BisonPowerReduceEquip = class(TitanSpell_Equip)
function TitanSpell_BisonPowerReduceEquip:ctor(gid, warrior)
    TitanSpell_Equip.ctor(self, gid, warrior)

    self:ParseBuffConfig(self.levelConfigs[0].effects[1])

    self.targetSpell = self.warrior.titanSpells[TitanSpellType.Bison_RuinLighting_Equip]
    if self.targetSpell then
        self.targetSpell.equipSpell2 = self
    end
end

function TitanSpell_BisonPowerReduceEquip:AddBuff(warrior)
    warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)

    --for client
    --self.battleManager.onTitanSpell_Launch:Handle(self, warrior)
    --for client end
end
