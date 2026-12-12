require 'battle/server/BattleEngine/BattleGlobal'

---@class WarriorArmorSkill
---@field config ArmorSpellConfig
WarriorArmorSkill = class()

local Timing = {
    DoSkill = 1,
    StartSkill = 2,
    ArmyBuff = 3,
    Dead = 4,
    Update = 5,
}

local SkillType2Timing = {
    [ArmorSkillType.FootMan_AddActive] = Timing.DoSkill,

    [ArmorSkillType.FightCar_AddActive] = Timing.DoSkill,

    [ArmorSkillType.FlameCar_DeathBomb] = Timing.Dead,

    [ArmorSkillType.GunMan_AddActive] = Timing.DoSkill,
    [ArmorSkillType.GunMan_AddOther] = Timing.DoSkill,

    [ArmorSkillType.RocketMan_ExtraHit] = Timing.StartSkill,

    [ArmorSkillType.Moto_LiveBuff] = Timing.ArmyBuff,

    [ArmorSkillType.TeslaMan_AddActive] = Timing.DoSkill,

    [ArmorSkillType.Sniper_AddActive] = Timing.DoSkill,

    [ArmorSkillType.ShieldCar_AddActive] = Timing.DoSkill,

    [ArmorSkillType.Laser_AddActive] = Timing.DoSkill,

    [ArmorSkillType.BioTech_TitanEffect] = Timing.Update,
}

function WarriorArmorSkill:ctor(gid, warrior)
	self.warrior = warrior
    self.army = warrior.army
    self.targetArmy = self.army.targetArmy
    self.battleManager = warrior.battleManager
    self.battleRandom = self.battleManager.battleRandom

    self.gid = gid
    self.config = BattleConfigManager.GetArmorConfigs():GetConfig(self.gid)
    self.levelConfs = self.config.levelConfs

    local levelConfig = self.levelConfs[0]

    if levelConfig.buffGid then
        self:ParseBuffConfig(levelConfig.buffGid)
    else
        self.value = 0
    end

    self.timing = SkillType2Timing[self.gid]

    if self.timing and self.timing == Timing.Update then
        self.waitFrame = levelConfig.spEffects[2] * BattleHelper.FPS
        self.doFrame = levelConfig.spEffects[3] * BattleHelper.FPS
        self.currentFrame = 0
    end

    if self.gid == ArmorSkillType.FightCar_AddActive then
        self.enabled = true
    end

    if self.gid == ArmorSkillType.GunMan_AddOther then
        self.defaultValue = BattleConfigManager.GetSoldierSkillBuffConfig(self.warrior.attackerSkill.effects[1].effectData):GetEffectValue()
    end
end

--buff spell
function WarriorArmorSkill:ParseBuffConfig(buffGid)
    self.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid)
    self.buffGid = self.buffConfig.gid
    self.effectGids = self.buffConfig.effectIdArray
    self.buffLastFrame = self.buffConfig.lastFrame
    self.effectValues = {}
    for _, gid in ipairs(self.effectGids) do
        self.effectValues[gid] = 0
    end
end


function WarriorArmorSkill:MixSkillRate(level, addRate)
    if self.gid == ArmorSkillType.FightCar_AddActive and not self.enabled then
        return
    end
    

    local rate = 1 - addRate

    if self.buffGid then
        for _, gid in ipairs(self.effectGids) do
            local newValue = level == -1 and 0 or self.buffConfig.effectValueArray[gid][level + 1]
            self.effectValues[gid] = self.effectValues[gid] * rate + newValue * addRate
        end
    else
        local newValue = level == -1 and 0 or self.levelConfs[level].spEffects[1]
        self.value = self.value * rate + newValue * addRate
    end

    if self.timing == Timing.ArmyBuff then              --即可生效
        if self.gid == ArmorSkillType.Moto_LiveBuff then
            self.army.damageToRate = self.army.damageToRate + self.value / 1000
        end
    end
end


function WarriorArmorSkill:Is_DoSkill()
    return self.timing == Timing.DoSkill
end

function WarriorArmorSkill:Is_StartSkill()
    return self.timing == Timing.StartSkill
end

function WarriorArmorSkill:Is_ArmyBuff()
    return self.timing == Timing.ArmyBuff
end

function WarriorArmorSkill:Is_Dead()
    return self.timing == Timing.Dead
end

function WarriorArmorSkill:Is_Update()
    return self.timing == Timing.Update
end

function WarriorArmorSkill:On_DoSkill()
    if self.gid == ArmorSkillType.FootMan_AddActive then            --释放给自己
        self.warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)

    elseif self.gid == ArmorSkillType.FightCar_AddActive then       --额外释放给全部前排部队
        if self.enabled then
            for _, warrior in pairs(self.army.warriors) do
                if warrior ~= self.warrior then
                    warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
                end
            end
            self.enabled = false
        end

    elseif self.gid == ArmorSkillType.GunMan_AddActive then     --额外释放给自己
        self.warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)

    elseif self.gid == ArmorSkillType.GunMan_AddOther then      --额外释放给本方单位数最多的
        local maxAttack = -1
        local target
        for _, warrior in pairs(self.army.warriors) do
            if warrior.attack > maxAttack then
                target = warrior
                maxAttack = warrior.attack
            end
        end
        if target then
            local armorSkillExtra = self.warrior.armorSkillExtra
            local effectGid = armorSkillExtra.effectGids[1]
            local extraValue = armorSkillExtra.effectValues[effectGid]
            local newValue =  (extraValue + self.defaultValue ) * self.value / 1000
            target.buffManager:AddBuffMix(armorSkillExtra.buffGid, armorSkillExtra.effectGids, {[effectGid] = newValue}, armorSkillExtra.buffLastFrame, self.warrior)
        end

    elseif self.gid == ArmorSkillType.TeslaMan_AddActive then       --释放给击中的目标
        for _, v in ipairs(self.warrior.effectTargets) do
            for _, target in ipairs(v) do
                target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
            end
        end

    elseif self.gid == ArmorSkillType.Sniper_AddActive then         --释放给击中的目标
        for _, v in ipairs(self.warrior.effectTargets) do
            for _, target in ipairs(v) do
                target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
            end
        end

    elseif self.gid == ArmorSkillType.ShieldCar_AddActive then      --释放给击中的目标
        for _, v in ipairs(self.warrior.effectTargets) do
            for _, target in ipairs(v) do
                target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
            end
        end

    elseif self.gid == ArmorSkillType.Laser_AddActive then          --释放给击中的目标
        for _, v in ipairs(self.warrior.effectTargets) do
            for _, target in ipairs(v) do
                target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
            end
        end
    end
end

function WarriorArmorSkill:On_StartSkill()
    if self.gid == ArmorSkillType.RocketMan_ExtraHit then
        local doFrame = self.warrior.attackerSkill.doFrame + 5
        local targets = self.warrior.skilltargets[1]
        local target = #targets > 1 and targets[2] or targets[1]

        self.warrior:DoDamage(target, {damageRatio = self.value / 1000, direct = true, delay = doFrame, canEvade = true})
        self.warrior.onArmorSkill:Handle({target = target, doFrame = doFrame})
    end
end

function WarriorArmorSkill:On_Dead()
    if self.timing == Timing.ArmyBuff then                   -- remove army buff
        if self.gid == ArmorSkillType.Moto_LiveBuff then
            self.army.damageToRate = self.army.damageToRate - self.value / 1000
        end
    end

    if self.gid == ArmorSkillType.FlameCar_DeathBomb then           --喷火车自爆
        local targets = self.targetArmy:GetTargetsInRange(self.warrior.x, self.warrior.y, self.levelConfs[1].spEffects[2] / 10)
        if #targets > 0 then
            local dmg = self.warrior.totalHp * self.value / 1000
            dmg = dmg / #targets

            for _, v in ipairs(targets) do
                local rate = math.min(1, MathPow(self.warrior.singleAttack, 0.975) * 3.46 / (self.warrior.singleAttack + 1.6 * v.singleDefence))
                v:Damage(self.warrior, {damage = dmg * rate, source = self.warrior})
            end
        end
        self.warrior.onArmorSkill:Handle()
    end
end

function WarriorArmorSkill:On_Update()
    if self.gid == ArmorSkillType.BioTech_TitanEffect then
        self.currentFrame = self.currentFrame + 1
        if self.currentFrame == self.doFrame then
            for _, v in ipairs(self.targetArmy.warriors) do
                if DWarriorType.IsTitan(v.wtype) then
                    v.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame)
                end
            end
        elseif self.currentFrame >= self.waitFrame then
            self.currentFrame = 0
        end
    end
end






