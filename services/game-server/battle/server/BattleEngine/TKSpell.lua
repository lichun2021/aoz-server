require 'battle/server/BattleEngine/BattleGlobal'

local TKSpellBase = class()
function TKSpellBase:ctor(army, gid, effects)
    self.army = army
    self.targetArmy = army.targetArmy
    self.battleManager = army.battleManager
    self.gid = gid
    self.effects = effects

    self.started = false
end

--buff spell
function TKSpellBase:ParseBuffConfig(buffGid)
    self.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid)
    self.buffGid = self.buffConfig.gid
    self.effectGids = self.buffConfig.effectIdArray
    self.buffLastFrame = self.buffConfig.lastFrame
    self.effectValues = {}

    for _, gid in ipairs(self.effectGids) do
        self.effectValues[gid] = self.buffConfig.effectValueArray[gid][1]
    end
end

function TKSpellBase:Update()

end

function TKSpellBase:Finish()
end

local TK_BraveFight = class(TKSpellBase)
function TK_BraveFight:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self.addAttackCurRate = self.effects[1] / 1000
    self.cdValue = self.effects[2] * BattleHelper.FPS
    self.cd = self.cdValue
    self.rateChange = self.effects[3] / 1000
end

function TK_BraveFight:OnStart()
    --for client
    --self.battleManager.onTKSpellExecute:Handle(self.gid, self.army)
    --for client end
end

function TK_BraveFight:Update()
    if not self.started then
        self.started = true
        self:OnStart()
    end
    self.army.addAttackRate2Type:Update_All(self.addAttackCurRate)

    self.cd = self.cd - 1
    if self.cd <= 0 then
        self.cd = self.cdValue
        self.addAttackCurRate = self.addAttackCurRate + self.rateChange

        --for client
        --self.battleManager.onTKSpellExecute:Handle(self.gid, self.army)
        --for client end
    end
end

local TK_DamageRebound = class(TKSpellBase)
function TK_DamageRebound:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self.cd = self.effects[1] * BattleHelper.FPS
    self.refDamageRate = self.effects[2] / 1000

end

function TK_DamageRebound:Update()
    if not self.executed then
        self.executed = true
    end
    self.army.single_refDamageRate = self.army.single_refDamageRate + self.refDamageRate
    self.cd = self.cd - 1
    if self.cd <= 0 then
        self:Finish()
    end
end

function TK_DamageRebound:Finish()
    self.finished = true
end

local TK_DamageImmunity = class(TKSpellBase)
function TK_DamageImmunity:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self.cd = self.effects[1] * BattleHelper.FPS
end

function TK_DamageImmunity:Update()
    if not self.executed then
        self.battleManager.onTKSpellExecute:Handle(self.gid, self.army)
        self.executed = true
    end
    self.army.single_damageImmunityRate = self.army.single_damageImmunityRate + 1
    self.cd = self.cd - 1
    if self.cd <= 0 then
        self:Finish()
    end
end

function TK_DamageImmunity:Finish()
    self.finished = true
end

local TK_Mine = class(TKSpellBase)
function TK_Mine:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self.killCountRate = self.effects[1] / 1000
end

function TK_Mine:OnStart()
    for _, target in ipairs(self.targetArmy.warriors) do
        table.insert(target.damageData, {damage = target.hp * self.killCountRate, delay = BattleHelper.FPS / 2, spellGid = self.gid, minKillCount = 1 })
    end
    self.battleManager.onTKSpellExecute:Handle(self.gid, self.targetArmy)
    self.finished = true
end

function TK_Mine:Update()
    if not self.started then
        self.started = true
        self:OnStart()
    end
end

local TK_AttBloodReduce = class(TKSpellBase)
function TK_AttBloodReduce:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self.army.isMirrorArmy = true
    self:ParseBuffConfig(self.effects[1])
end

function TK_AttBloodReduce:Update()
    if not self.started then
        self.started = true
        self:OnStart()
    end
end

function TK_AttBloodReduce:OnStart()
    for _, warrior in ipairs(self.army.warriors) do
        warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame)
    end
end

local TK_FireBomb = class(TKSpellBase)
function TK_FireBomb:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self.exeCD = BattleHelper.FPS
    self.cd = self.effects[1] * BattleHelper.FPS
    self.killCountRate = self.effects[2] / 1000
end

function TK_FireBomb:OnStart()
    self.battleManager.onTKSpellExecute:Handle(self.gid, self.targetArmy, 1)
end

function TK_FireBomb:Update()
    if not self.started then
        self.started = true
        self:OnStart()
    else
        self.exeCD = self.exeCD - 1
        if self.exeCD <= 0 then
            self.exeCD = BattleHelper.FPS
            for _, target in ipairs(self.targetArmy.warriors) do
                table.insert(target.damageData, {damage = target.hp * self.killCountRate, delay = 1, minKillCount = 1})
            end
        end

        self.cd = self.cd - 1
        if self.cd <= 0 then
            self:Finish()
        end
    end
end

function TK_FireBomb:Finish()
    self.finished = true
    self.battleManager.onTKSpellExecute:Handle(self.gid, self.targetArmy, 2)
end

local TK_SuperPower = class(TKSpellBase)
function TK_SuperPower:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self.normalAtkRate = self.effects[1] / 1000
    self.titanAtkRate = self.effects[2] / 1000
    self.mirrorAtkRate = self.effects[3] / 1000
end

function TK_SuperPower:Update()
    if not self.started then
        self.started = true
        self:OnStart()
    end

    local normalRate = self.normalAtkRate
    if self.targetArmy.isMirrorArmy then
        normalRate = normalRate + self.mirrorAtkRate
    end
    self.army.addAttackRate2Type:Update_NoTitan(normalRate)
    self.army.addAttackRate2Type:Update_Titan(self.titanAtkRate)
    self.army.addAttackRate2Type:Update_WarPlane(self.titanAtkRate)
end

function TK_SuperPower:OnStart()
    self.battleManager.onTKSpellExecute:Handle(self.gid, self.army)
end

local TK_AttSpeedUp = class(TKSpellBase)
function TK_AttSpeedUp:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self:ParseBuffConfig(self.effects[1])
end

function TK_AttSpeedUp:Update()
    if not self.started then
        self.started = true
        self:OnStart()
    end
end

function TK_AttSpeedUp:OnStart()
    for _, warrior in ipairs(self.army.warriors) do
        warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame)
    end
end

local TK_PowerStorm = class(TKSpellBase)
function TK_PowerStorm:ctor(army,  gid, effects)
    TKSpellBase.ctor(self, army,  gid, effects)

    self.exeCD = BattleHelper.FPS
    self.killCountRate = self.effects[1] / 1000
    self.cd = self.effects[2] * BattleHelper.FPS
    self.extraCd = self.effects[3] * BattleHelper.FPS * self.army.stormItemCount
    self.extraMax = self.effects[4] * BattleHelper.FPS

    self.cd = self.cd + math.min(self.extraCd, self.extraMax)
    self.targetArmy.silenceSpell = true

    --for client
    --self.effectCd = self.cd - 2 * BattleHelper.FPS
    --for client end
end

function TK_PowerStorm:OnStart()
    self.battleManager.onTKSpellExecute:Handle(self.gid, self.targetArmy, 1)
end

function TK_PowerStorm:Update()
    if not self.started then
        self.started = true
        self:OnStart()
    else
        self.exeCD = self.exeCD - 1
        if self.exeCD <= 0 then
            self.exeCD = BattleHelper.FPS
            for _, target in ipairs(self.targetArmy.warriors) do
                table.insert(target.damageData, {damage = target.hp * self.killCountRate, delay = 1, minKillCount = 1, ignoreImmunityRate = true})
            end
        end

        self.cd = self.cd - 1
        if self.cd <= 0 then
            self:Finish()
        end

        --for client
        --if self.effectCd then
            --self.effectCd = self.effectCd - 1
            --if self.effectCd <= 0 then
                --self.battleManager.onTKSpellExecute:Handle(self.gid, self.targetArmy, 2)
                --self.effectCd = nil
            --end
        --end
        --for client end
    end
end

function TK_PowerStorm:Finish()
    self.finished = true
    self.targetArmy.silenceSpell = false
    self.battleManager.onTKSpellExecute:Handle(self.gid, self.targetArmy, 3)
end

local TK_DarkBuff = class(TKSpellBase)
function TK_DarkBuff:ctor(army,  gid, effects, spcialValue)
    TKSpellBase.ctor(self, army,  gid, effects)

    self:ParseBuffConfig(self.effects[1])
    for gid, _ in pairs(self.effectValues) do
        self.effectValues[gid] = spcialValue / 1000
    end
end

function TK_DarkBuff:Update()
    if not self.started then
        self.started = true
        self:OnStart()
    end
end

function TK_DarkBuff:OnStart()
    for _, warrior in ipairs(self.army.warriors) do
        warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame)
    end
end


local TKTechSpells = {
    [TKSpellType.Attack_ForDef] = true,
    [TKSpellType.FullUp_ForDef] = true,
    [TKSpellType.Inherit_ForDef] = true,
    [TKSpellType.GroupAdd_ForDef] = true,
    [TKSpellType.Attack_ForAtt] = true,
    [TKSpellType.FullUp_ForAtt] = true,
}

local Gid2TKSpell = {
    [TKSpellType.AttackAllTime] = TK_BraveFight,
    [TKSpellType.DamageRebound] = TK_DamageRebound,
    [TKSpellType.DamageImmunity] = TK_DamageImmunity,
    [TKSpellType.Mine] = TK_Mine,
    [TKSpellType.FireBomb] = TK_FireBomb,
    [TKSpellType.SuperPower] = TK_SuperPower,
    [TKSpellType.AttBloodReduce] = TK_AttBloodReduce,
    [TKSpellType.AttSpeedUp] = TK_AttSpeedUp,
    [TKSpellType.PowerStorm] = TK_PowerStorm,
    [TKSpellType.DarkBuff] = TK_DarkBuff,
}

local Gid2Extra = {
    [TKSpellType.Inherit_ForDef] = true,
    [TKSpellType.GroupAdd_ForDef] = true,
}

function CreateTKSpells(gidArray, sourceId, army, spellConfigs, spcialValue)
    local result = {}
    local battleManager = army.battleManager
    for _, gid in ipairs(gidArray) do
        local effects = spellConfigs:GetItemConfig(gid).effects
        if TKTechSpells[gid] then
            local userTech = battleManager.user2Techs[sourceId]
            for i = 1, #effects, 2 do
                local techGid = effects[i]
                local techValue = effects[i+1]
                if not userTech[techGid] then
                    userTech[techGid] = 0
                end
                userTech[techGid] = userTech[techGid] + techValue
            end

            if Gid2Extra[gid] then
                local effects1 = spellConfigs:GetItemConfig(gid).effects1

                for i = 1, #effects1, 2 do
                    local techGid = effects1[i]
                    local techValue = effects1[i+1]
                    if not userTech[techGid] then
                        userTech[techGid] = 0
                    end
                    local rate = 1
                    if gid == TKSpellType.Inherit_ForDef then
                        rate = army.inheritCount
                    elseif gid == TKSpellType.GroupAdd_ForDef then
                        rate = army.focusCount
                    end
                    userTech[techGid] = userTech[techGid] + techValue * rate
                end
            end

            battleManager.onTKSpellExecute:Handle(gid, army)
        else
            if Gid2TKSpell[gid] then
                table.insert(result, Gid2TKSpell[gid].new(army, gid, effects, spcialValue))
            end
        end
    end

    return result
end
