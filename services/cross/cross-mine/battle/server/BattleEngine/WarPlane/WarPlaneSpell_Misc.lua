require 'battle/server/BattleEngine/WarPlane/WarPlaneSpell'


local function GetBanSkillBuffFrame(target)
    return  (target.isTitan or target.isWarPlane) and  3 * BattleHelper.FPS or 8  * BattleHelper.FPS
end

--101449732
---@class WarPlaneSpell_Robot : WarPlaneSpell_Default
WarPlaneSpell_Robot = class(WarPlaneSpell_Default)
function WarPlaneSpell_Robot:ctor(gid, army)
    WarPlaneSpell_Default.ctor(self, gid, army)
    self.isAttackSide = self.army:IsAttackSide()
    self:ParseCastData()

    self.robotConfig = BattleConfigManager.GetWarriorConfig(33620629)

    self.robotGid = self.levelConfigs[1].effects[1]
    self.immeDeadFrame = self.spellTotalTime
end


function WarPlaneSpell_Robot:RefreshByCount()
    self.rotCount = 0

    for userId, level in pairs(self.player2Levels) do
        local count = self.levelConfigs[level].effects[2] * self.player2Rates[userId]
        self.rotCount = self.rotCount + count
    end
end

function WarPlaneSpell_Robot:AddPlayer(playerID, level, rate)
    if not self.initPlayerID then
        self.initPlayerID = playerID
    end

    WarPlaneSpell_Default.AddPlayer(self, playerID, level, rate)
end


function WarPlaneSpell_Robot:Update()
    self:Update_Cast()
    if self.waitFrame then
        self.waitFrame = self.waitFrame - 1

        if self.waitFrame == 0 then
            self:AddRobot()
            self.waitFrame = nil
        end
    end
end

function WarPlaneSpell_Robot:Execute()
    if self.rotCount <= 0 then
        return true
    end
    local battleX = 0
    local battleY = 0
    local hasRobot = false
    local curRow
    local rowCount = {}
    for _, v in ipairs(self.army.warriors) do
        if v.hp > 0 then
            if v.wtype == DWarriorType.WarPlane_Bot then        --robot in
                hasRobot = true
                battleX = v.x
                battleY = v.y
                break
            end
            if not curRow then
                curRow = v.battleRow
            end
            local x, y = v.x, v.y
            if self.isAttackSide then
                if not battleY or battleY == 0 or v.y > battleY then
                    battleY = v.y
                    curRow = v.battleRow
                end
            else
                if not battleY or battleY == 0 or v.y < battleY then
                    battleY = v.y
                    curRow = v.battleRow
                end
            end
            if not rowCount[v.battleRow] then
                rowCount[v.battleRow] = {}
            end
            table.insert(rowCount[v.battleRow], x)
        end
    end

    if not hasRobot then
        local offsetX = 0.5
        if self.isAttackSide then
            battleY = battleY + 0.35
        else
            battleY = battleY - 0.35
            offsetX = -0.5
        end

        local count = #rowCount[curRow]
        for _, x in ipairs(rowCount[curRow]) do
            battleX = battleX + x
        end
        battleX = battleX / count

        if count % 2 == 1 then
            battleX = battleX + offsetX
        end
    end

    self.waitFrame = self.spellDoTime

    self.robotData = {
        config = self.robotConfig,
        soldiers = {
            [self.robotGid] = self.rotCount
        },
        sourceId = self.initPlayerID,
        totalCount = self.rotCount,
        type = DWarriorType.WarPlane_Bot,
        x = battleX,
        y = battleY,
        gid = self.robotGid,
        player2Rates = self.player2Rates,
        immeDeadFrame = self.immeDeadFrame,
    }
    --for client
    --self.battleManager.onWarPlaneSpell_Launch:Handle(self, self.robotData)
    --for client end

    return true
end

function WarPlaneSpell_Robot:AddRobot()
    self.army:AddWarriorData(self.robotData)
    self.robotData = nil
end

--磁暴弹攻击
---@class WarPlaneSpell_MSBomb : WarPlaneSpell_Default
WarPlaneSpell_MSBomb = class(WarPlaneSpell_Default)
function WarPlaneSpell_MSBomb:ctor(gid, army)
    WarPlaneSpell_Default.ctor(self, gid, army)
    self:ParseCastData()


    self.msCount = 3
    self.damageRate = 0

    self.buffGids = {50397461}
    self.buffValues = {[50397461] = 1}
    self.banTargets = {}

    self.msRate = 0.25
    self.msRatePlus = 0
end


function WarPlaneSpell_MSBomb:RefreshByCount()
    self.damageRate = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end
end

function WarPlaneSpell_MSBomb:Update()
    self:Update_Cast()
end

function WarPlaneSpell_MSBomb:Execute()
    self.targets = self:GetTargetByCount(self.msCount)
    for _, target in ipairs(self.targets) do
        target:ReceiveDamage(self.warrior, {damage = self.warrior:GetDamageData(target, true) * self.damageRate, delay = 0.5 * BattleHelper.FPS, callBack = function()
            if self.battleRandom:Random(self.msRate + self.msRatePlus) then
                self.banTargets[target.wtype] = true
                self.buffFrames = GetBanSkillBuffFrame(target)
                target.buffManager:AddBuffMix(WarPlaneSpell_MS_BuffGid, self.buffGids, self.buffValues, self.buffFrames)
                if self.warrior.msSubAttackSpell then           --磁暴减攻击
                    self.warrior.msSubAttackSpell:AddBuff(target, self.buffFrames)
                end
            end
        end})

    end
    --for client
    --self.battleManager.onWarPlaneSpell_Launch:Handle(self)
    --for client end

    return true
end

function WarPlaneSpell_MSBomb:GetTargetByCount(count)
    local result = {}
    local warriorCount = #self.targetArmy.warriors

    if warriorCount <= count then
        for _, v in ipairs(self.targetArmy.warriors) do
            table.insert(result, v)
        end
    else
        local norWtypes = {}
        local titanTypes = {}
        local remainPool = {}
        local preBanWtypes = self.banTargets
        self.banTargets = {}
        for _, v in ipairs(self.targetArmy.warriors) do
            if DWarriorType.IsTitan(v.wtype) then
                table.insert(titanTypes, v)
            elseif not DWarriorType.IsWarPlane(v.wtype) then
                table.insert(norWtypes, v)
            end
            table.insert(remainPool, v)
        end

        local targets = self:GetRandomTargets(1, titanTypes, preBanWtypes)
        result = self:MergeTable(result, targets)
        targets = self:GetRandomTargets(1, norWtypes, preBanWtypes)
        result = self:MergeTable(result, targets)

        for _, v in ipairs(result) do
            table.removeItem(remainPool, v)
        end

        count = count - #result
        if count > 0 then
            targets = self:GetRandomTargets(count, remainPool, preBanWtypes)
            result = self:MergeTable(result, targets)
        end
    end
    return result
end

function WarPlaneSpell_MSBomb:MergeTable(tableA, tableB)
    for _, v in ipairs(tableB) do
        table.insert(tableA, v)
    end
    return tableA
end

---@param count number 需随机的目标数量
---@param typePool table<number, warrior> 备选池
---@param banPool table<number, DWarriorType> 被ban的type
---@param allPool table<number, warrior> 总的备选池
function WarPlaneSpell_MSBomb:GetRandomTargets(count, typePool, banPool)
    local noChooseW = {}
    local choosedW = {}
    local result = {}
    for _, warrior in ipairs(typePool) do
        if banPool[warrior.wtype] then
            table.insert(choosedW, warrior)
        else
            table.insert(noChooseW, warrior)
        end
    end
    local noChooseCount = #noChooseW
    if noChooseCount <= count then  --未被沉默全上
        count = count - noChooseCount
        result = noChooseW
    else
        result = self:RandomByCount(count, noChooseW, result)
        count = count - #result
    end

    if count > 0 then   --从被沉默中选人
        result = self:RandomByCount(count, choosedW, result)
    end

    return result
end

function WarPlaneSpell_MSBomb:RandomByCount(count, warriors, result)
    local warriorCount = #warriors
    local index
    local margin = warriorCount / count

    if warriorCount > 0 then
        for i = 1, count do
            if not index then
                index = self.battleManager.battleRandom:RandomInt(warriorCount)
            else
                index = index + margin
                if index >= warriorCount + 1 then
                    index = index - warriorCount
                end
            end
            local target = warriors[MathFloor(index)]
            table.insert(result, target)
        end
    end
    return result
end

--电磁干扰弹触发磁暴的概率提升$0
---@class WarPlaneSpell_MSBomb_MSRate : WarPlaneSpell_Default
WarPlaneSpell_MSBomb_MSRate = class(WarPlaneSpell_Default)
function WarPlaneSpell_MSBomb_MSRate:ctor(gid, army)
    WarPlaneSpell_Default.ctor(self, gid, army)
end


function WarPlaneSpell_MSBomb_MSRate:RefreshByCount()
    local rateValue = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        rateValue = rateValue + rate * data
    end

    self.warrior.warPlaneSpells[WarPlaneSpellType.MSBomb].msRatePlus = rateValue
end


--磁暴状态下  降攻击力
---@class WarPlaneSpell_MS_SubAttack : WarPlaneSpell_Default
WarPlaneSpell_MS_SubAttack = class(WarPlaneSpell_Default)
function WarPlaneSpell_MS_SubAttack:ctor(gid, army)
    WarPlaneSpell_Default.ctor(self, gid, army)

    self.effectValue = 0
    self.buffGid = WarPlaneSpell_MS_SubAttack_BuffGid
    self.effectGids = {BuffEffectGid.AttackUp, BuffEffectGid.AttackUp_Titan}
    self.effectValues = {
        [self.effectGids[1]] = 0,
        [self.effectGids[2]] = 0, }
end


function WarPlaneSpell_MS_SubAttack:RefreshByCount()
    local effectValue = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        effectValue = effectValue + rate * data
    end
    self.effectValues[self.effectGids[1]] = -effectValue
    self.effectValues[self.effectGids[2]] = -effectValue
end

function WarPlaneSpell_MS_SubAttack:AddBuff(target, lastFrame)
    target.buffManager:RemoveBuffMix(self.buffGid)
    target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, lastFrame)
end

--超脉冲技能  锁定高攻
---@class WarPlaneSpell_LockLaser : WarPlaneSpell_Default
WarPlaneSpell_LockLaser = class(WarPlaneSpell_Default)
function WarPlaneSpell_LockLaser:ctor(gid, army)

    WarPlaneSpell_Default.ctor(self, gid, army)
    self:ParseCastData()

    self.damageRate = 0

    self.delay = 0.2
end


function WarPlaneSpell_LockLaser:RefreshByCount()
    self.damageRate = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end
end

function WarPlaneSpell_LockLaser:Update()
    if self.attackCount then
        self.attackMarginFrame = self.attackMarginFrame - 1
        if self.attackMarginFrame <= 0 then
            self.target:ReceiveDamage(self.warrior, {damage = self.warrior:GetDamageData(self.target, true) * self.damageRate, delay = self.delay * BattleHelper.FPS, callBack = (self.warrior.msMasterSpell and self.warrior.msMasterSpell:GetHitEffectCallBack(self.target) or nil), type = DamageType.TitanLaser})

            self.attackCount = self.attackCount - 1
            if self.attackCount <= 0 then
                self.attackCount = nil
            else
                self.attackMarginFrame = BattleHelper.FPS * 0.5
            end

            --for client
            --self.battleManager.onWarPlaneSpell_Launch:Handle(self, self.attackCount)
            --for client end
        end
    end

    self:Update_Cast()
end


function WarPlaneSpell_LockLaser:Execute()
    self.target = self.targetArmy.sorter.popArray[1]

    if self.target then
        if not self.oneMoreLaser then
            self.oneMoreLaser = self.warrior.warPlaneSpells[WarPlaneSpellType.LockLaser_OneMore]
        end
        self.attackCount = 3
        if self.oneMoreLaser and self.battleRandom:Random(self.oneMoreLaser.oneMoreRate) then
            self.attackCount = self.attackCount + 1
        end
        self.attackMarginFrame = BattleHelper.FPS * 0.5
        --for client
        --self.battleManager.onWarPlaneSpell_Execute:Handle(self)
        --for client end
    end

    return true
end

--多来一发
---@class WarPlaneSpell_LockLaser_OneMore : WarPlaneSpell_Default
WarPlaneSpell_LockLaser_OneMore = class(WarPlaneSpell_Default)
function WarPlaneSpell_LockLaser_OneMore:ctor(gid, army)
    WarPlaneSpell_Default.ctor(self, gid, army)

    self.oneMoreRate = 0
end


function WarPlaneSpell_LockLaser_OneMore:RefreshByCount()
    self.oneMoreRate = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.oneMoreRate = self.oneMoreRate + rate * data
    end
end



--磁暴大师  激光攻击概率造成磁暴状态
---@class WarPlaneSpell_MS_Master : WarPlaneSpell_Default
WarPlaneSpell_MS_Master = class(WarPlaneSpell_Default)
function WarPlaneSpell_MS_Master:ctor(gid, army)

    WarPlaneSpell_Default.ctor(self, gid, army)

    self.msRateSub = 0.75
    self.msRate = 0
    self.buffGids = {50397461}
    self.buffValues = {[50397461] = 1}
end


function WarPlaneSpell_MS_Master:RefreshByCount()
    self.msRate = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.msRate = self.msRate + rate * data
    end
end

function WarPlaneSpell_MS_Master:GetHitEffectCallBack(target, needSub)
    return function()
        local msRateSub = needSub and self.msRateSub or 1
        if self.battleRandom:Random(self.msRate * msRateSub) then
            target.buffManager:AddBuffMix(WarPlaneSpell_MS_BuffGid, self.buffGids, self.buffValues,  GetBanSkillBuffFrame(target))
            --for client
            --self.battleManager.onWarPlaneSpell_Launch:Handle(self, target)
            --for client end
        end
    end
end

--101449741
--对方每一个磁暴状态下  我方战机攻击力增加
---@class WarPlaneSpell_MSCount_PlaneAttack : WarPlaneSpell_Default
WarPlaneSpell_MSCount_PlaneAttack = class(WarPlaneSpell_Default)
function WarPlaneSpell_MSCount_PlaneAttack:ctor(gid, army)

    WarPlaneSpell_Default.ctor(self, gid, army)

    self.addAttack = 0
    self.countAttack = 0
end


function WarPlaneSpell_MSCount_PlaneAttack:RefreshByCount()
    self.addAttack = 0
    self.countAttack = 0

    for userId, level in pairs(self.player2Levels) do
        local addAttack = self.levelConfigs[level].effects[1] * self.player2Rates[userId]
        self.addAttack = self.addAttack + addAttack

        local countAttack = self.levelConfigs[level].effects[2] * self.player2Rates[userId]
        self.countAttack = self.countAttack + countAttack
    end

    self.addAttack = self.addAttack / 1000
    self.countAttack = self.countAttack / 1000
end

function WarPlaneSpell_MSCount_PlaneAttack:GetAttackAdd()
    return 1 + self.addAttack + self.targetArmy.sorter.buffBanSkillCount * self.countAttack
end


