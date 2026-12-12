require 'battle/server/BattleEngine/Titan/TitanSpell'

local pairs = BattlePairs

---@class TitanSpell_EmpressAddBuff
TitanSpell_EmpressAddBuff = class(TitanSpell_Default)

function TitanSpell_EmpressAddBuff:ctor(gid, army)
    TitanSpell_Default.ctor(self, gid, army)

    self:ParseBuffConfig(self.levelConfigs[0].effects[1])

    self:ParseCastData()
end

function TitanSpell_EmpressAddBuff:Execute()
    for _, warrior in ipairs(self.army.warriors) do
        warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
        if self.plusSpell then
            self.plusSpell:AddBuff(warrior)
        end
    end
    --for client
    --self.battleManager.onTitanSpell_Launch:Handle(self)
    --for client end

    return true
end

function TitanSpell_EmpressAddBuff:Update()
    self:Update_Cast()
end


---@class TitanSpell_EmpressBlood
TitanSpell_EmpressBlood = class(TitanSpell_Default)

function TitanSpell_EmpressBlood:ctor(gid, army)
    TitanSpell_Default.ctor(self, gid, army)

    local effectData = self.levelConfigs[0].effects
    self:ParseBuffConfig(effectData[3])

    self.damageTargetData = effectData[2]
    self.buffTargetData = effectData[4]

    self.damageRate = 0

    self:ParseCastData()
end

function TitanSpell_EmpressBlood:RefreshByTitanCount()
    self.damageRate = 0
    local titan2Attacks = self.army:GetTitanAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = titan2Attacks[self.warriorConfig.wtype][userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end

end

function TitanSpell_EmpressBlood:GetTargets(targetData, army)
    local preferType = math.floor(targetData / 100)
    local targetCount = targetData % 100

    local preferTargets = {}
    for _, warrior in ipairs(army.warriors) do
        if warrior.config.battleRow == preferType then
            table.insert(preferTargets, warrior)
            if #preferTargets == targetCount then
                break
            end
        end
    end

    targetCount = targetCount - #preferTargets
    while targetCount > 0 do
        local randomIndex = self.battleRandom:RandomInt(#army.warriors)
        table.insert(preferTargets, army.warriors[randomIndex])
        targetCount = targetCount - 1
    end

    return preferTargets
end

function TitanSpell_EmpressBlood:Execute()
    --get damage targets
    self.damageTargets = self:GetTargets(self.damageTargetData, self.targetArmy)
    for _, target in ipairs(self.damageTargets) do
        target:ReceiveDamage(self.warrior, {damage = self.warrior:GetDamageData(target) * self.damageRate, delay = 20} )
    end

    --get buff targets
    self.buffTargets = self:GetTargets(self.buffTargetData, self.army)
    self.buffDelayFrame = 75

    --for client
    --self.battleManager.onTitanSpell_Launch:Handle(self)
    --for client end
    return true
end

function TitanSpell_EmpressBlood:Update()
    if self.buffDelayFrame then
        self.buffDelayFrame = self.buffDelayFrame - 1

        if self.buffDelayFrame == 0 then
            self.buffDelayFrame = nil

            for _, target in ipairs(self.buffTargets) do
                target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
                if self.plusSpell then
                    self.plusSpell:Execute(target)
                end
            end
        end
    end


    self:Update_Cast()
end

---@class TitanSpell_EmpressTail
TitanSpell_EmpressTail = class(TitanSpell_Default)

function TitanSpell_EmpressTail:ctor(gid, army)
    TitanSpell_Default.ctor(self, gid, army)

    self.damageRate = 0
    self.attackRange = self.warrior.attackRange * 2

    local castData = self.levelConfigs[0].castData

    self.totalFrame =  math.floor(castData[1] * BattleHelper.FPS)
    self.doFrame = math.floor(castData[2] * BattleHelper.FPS)

    self.isSpellDone = false
    self.currentFrame = 0
end

function TitanSpell_EmpressTail:RefreshByTitanCount()
    self.damageRate = 0
    local titan2Attacks = self.army:GetTitanAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = titan2Attacks[self.warriorConfig.wtype][userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end
    if self.equipSpell then
        self.equipSpell:RefreshByTitanCount()
    end
end

function TitanSpell_EmpressTail:Execute()
    local currentTarget = self.warrior:IsAttacking() and self.warrior.target or nil
    local distance = -1
    local result = nil

    for _,target in ipairs(self.targetArmy.warriors) do
        if self.warrior:IsTargetValid(target, self.attackRange) and currentTarget ~= target then
            local disX, disY = self.warrior:GetDistance(target)
            if distance == -1 or disX + disY < distance then
                result = target
                distance = disX + disY
            end
        end
    end

    if not result then
        result = currentTarget
    end

    if result then
        local distance = MathAbs(self.warrior.x - result.x) + MathAbs(self.warrior.y - result.y)
        self.tailDelay = distance / self.warriorConfig.weaponSpeed
        self.tailTarget = result

        self.extraDamageRate = 0
        if self.equipSpell then
            self.extraDamageRate = self.equipSpell:GetPlusRate()
        end
        self.tailTarget:ReceiveDamage(self.warrior, {damage = self.warrior:GetDamageData(result) * self.damageRate * (1 + self.extraDamageRate), delay = math.floor(self.tailDelay * BattleHelper.FPS)})

        --for client
        --self.battleManager.onTitanSpell_Launch:Handle(self)
        --for client end
    end
end

function TitanSpell_EmpressTail:Update()
    self.currentFrame = self.currentFrame + 1

    if not self.isSpellDone then
        if self.currentFrame >= self.doFrame then
            self:Execute()
            self.isSpellDone = true
        end
    else
        if self.currentFrame >= self.totalFrame then
            self.currentFrame = 0
            self.isSpellDone = false
        end
    end
end
