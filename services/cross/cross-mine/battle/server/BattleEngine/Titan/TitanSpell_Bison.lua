require 'battle/server/BattleEngine/Titan/TitanSpell'

local pairs = BattlePairs

---@class TitanSpell_BisonLaser
TitanSpell_BisonLaser = class(TitanSpell_Default)

function TitanSpell_BisonLaser:ctor(gid, army)
    TitanSpell_Default.ctor(self, gid, army)

    self.damageRate = 0
    self.laserLength = self.levelConfigs[0].effects[2] / 10
    self.laserSize = self.levelConfigs[0].effects[3] / 10 + 0.5

    self.laserSize = self.laserSize * self.laserSize

    self:ParseCastData()
end

function TitanSpell_BisonLaser:RefreshByTitanCount()
    self.damageRate = 0
    local titan2Attacks = self.army:GetTitanAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = titan2Attacks[self.warriorConfig.wtype][userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]

        self.damageRate = self.damageRate + rate * data
    end
end

function TitanSpell_BisonLaser:Execute()
    self.laserTarget = nil

    if self.warrior.target then
        self.laserTarget = self.warrior.target

        self.waitFrame = BattleHelper.FPS
        --for client
        --self.battleManager.onTitanSpell_Launch:Handle(self)
        --for client end
        return true
    end
end


function TitanSpell_BisonLaser:Update()
    if self.waitFrame then
        self.waitFrame = self.waitFrame - 1

        if self.waitFrame == 0 then
            self:HitTargets()
            self.waitFrame = nil
        end
    end

    self:Update_Cast()
end

function TitanSpell_BisonLaser:HitTargets()
    if not self.warrior:IsFighting() then
        self.battleManager.onTitanSpell_Cancel:Handle(self)
    else
        local targetWarrior = self.laserTarget
        self.startX, self.startY = self.warrior.x, self.warrior.y
        self.forwardX = targetWarrior.x - self.warrior.x
        self.forwardY = targetWarrior.y - self.warrior.y

        if self.forwardX == 0 then
            self.endX = self.warrior.x
            self.endY = self.warrior.y + (self.warrior.isAttackSide and self.laserLength or -self.laserLength)
        else
            local rate = math.abs(self.forwardY / self.forwardX)

            local disY = (rate * self.laserLength) / (1 + rate)
            local disX = self.laserLength - disY

            self.endX = self.forwardX > 0 and self.startX + disX or self.startX - disX
            self.endY = self.forwardY > 0 and self.startY + disY or self.startY - disY
        end


        --for client
        --self.battleManager.onTitanSpell_Execute:Handle(self)
        --for client end

        for _, target in ipairs(self.targetArmy.warriors) do
            if not target.isWarPlane and self:IsInRange(target) then

                target:ReceiveDamage(self.warrior, {damage = self.warrior:GetDamageData(target) * self.damageRate, delay = 10, type = DamageType.TitanLaser} )
                if self.plusSpell then
                    self.plusSpell:Execute(target)
                end
            end
        end
    end
end

function TitanSpell_BisonLaser:IsInRange(warrior)
    local centerX, centerY = warrior.x, warrior.y
    local fromX, fromY = self.startX, self.startY
    local toX, toY = self.endX, self.endY
    local range = self.laserSize

    local x1 = centerX - fromX
    local y1 = centerY - fromY
    local length = x1 * x1 + y1 * y1;
    if range > length then
        return true
    end

    local x3 = toX - fromX;
    local y3 = toY - fromY;
    if 0 >= x1 * x3 + y1 * y3 then
        return false
    end

    local x2 = centerX - toX;
    local y2 = centerY - toY;
    if range > (x2 * x2 + y2 * y2) then
        return true
    end

    x3 = -x3
    y3 = -y3
    if 0 >= x2 * x3 + y2 * y3 then
        return false
    end

    local m = x1 * x3 + y1 * y3;
    local n = x3 * x3 + y3 * y3;
    if range * n < (length * n - m * m) then
        return false
    end

    return true;
end



---@class TitanSpell_BisonShield
TitanSpell_BisonShield = class(TitanSpell_Default)

function TitanSpell_BisonShield:ctor(gid, army)
    TitanSpell_Default.ctor(self, gid, army)

    local levelConfig = self.levelConfigs[0]

    self:ParseBuffConfig(levelConfig.effects[1])
    self:ParseCastData()

    self.range = levelConfig.effects[2] / 10
    self.rangeTotalFrame = levelConfig.effects[3] * BattleHelper.FPS
    self.targets = {}
end

function TitanSpell_BisonShield:Execute()
    self.targetX = 0
    self.targetY = 0
    local targetCount = #self.army.warriors

    for _, warrior in ipairs(self.army.warriors) do
        self.targetX = self.targetX + warrior.x
        self.targetY = self.targetY + warrior.y
    end

    self.targetX = self.targetX / targetCount
    self.targetY = self.targetY / targetCount

    self.rangeFrame = self.plusSpell and self.rangeTotalFrame + self.plusSpell.rangeTotalFrame or self.rangeTotalFrame
    self.rangeCheckFrame = BattleHelper.FPS
    self.targets = {}

    --for client
    --self.battleManager.onTitanSpell_Launch:Handle(self)
    --for client end
    return true
end

function TitanSpell_BisonShield:Update()
    if self.rangeFrame then
        self.rangeFrame = self.rangeFrame - 1
        self.rangeCheckFrame = self.rangeCheckFrame - 1
        if self.rangeCheckFrame == 0 then
            self:CheckTargetInRange()
            self.rangeCheckFrame = 15
        end

        if self.rangeFrame == 0 then
            self:Clear()
        end
    end

    self:Update_Cast()
end

function TitanSpell_BisonShield:CheckTargetInRange()
    for _, target in ipairs(self.army.warriors) do
        local isInRange = target:IsFighting() and self:IsInRange(target.x, target.y)
        if isInRange then
            if not self.targets[target] then
                self.targets[target] = target
                target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, -1)

                if self.plusSpell then
                    self.plusSpell:AddBuff(target)
                end
            end
        else
            if self.targets[target] then
                self.targets[target] = nil
                target.buffManager:RemoveBuffMix(self.buffGid)
                if self.plusSpell then
                    self.plusSpell:RemoveBuff(target)
                end
            end
        end
    end
end

function TitanSpell_BisonShield:IsInRange(x, y)
    local disX = x - self.targetX
    local disY = y - self.targetY
    return disX * disX + disY * disY <= self.range * self.range
end

function TitanSpell_BisonShield:Clear()
    self.rangeFrame = nil
    for _, target in pairs(self.targets) do
        target.buffManager:RemoveBuffMix(self.buffGid)
    end
    self.targets = {}
end


---@class TitanSpell_BisonCharge
TitanSpell_BisonCharge = class(TitanSpell_Default)

function TitanSpell_BisonCharge:ctor(gid, army)
    TitanSpell_Default.ctor(self, gid, army)

    self:ParseBuffConfig(self.levelConfigs[0].effects[1])
    self:ParseCastData()
end


function TitanSpell_BisonCharge:RefreshByTitanCount()
    --buff
    for _, gid in ipairs(self.effectGids) do
        self.effectValues[gid] = 0
    end

    for _, gid in ipairs(self.effectGids) do
        for playerId, level in pairs(self.player2Levels) do
            local data = self.buffConfig.effectValueArray[gid][level + 1] * self.player2Rates[playerId]

            self.effectValues[gid] = self.effectValues[gid] + data
        end
        self.effectValues[gid] = self.effectValues[gid] / #self.warrior.playerIds
    end
end

function TitanSpell_BisonCharge:RefreshByPopRate(popRate)

end

function TitanSpell_BisonCharge:Execute()
    self.warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame)

    --for client
    --self.battleManager.onTitanSpell_Launch:Handle(self)
    --for client end
    return true
end

function TitanSpell_BisonCharge:Update()
    self:Update_Cast()
end

