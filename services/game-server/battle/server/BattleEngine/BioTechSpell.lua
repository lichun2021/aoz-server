require 'battle/server/BattleEngine/BattleGlobal'

local pairs = BattlePairs

---@class BioTechSpell
---@field config HeroSuperSpellConfig
BioTechSpell = class()

function BioTechSpell:ctor(warrior)
	self.warrior = warrior
    self.army = warrior.army
	self.targetArmy = self.army.targetArmy
	self.battleManager = self.army.battleManager
    self.effectData = 0
    self.battleRandom = self.battleManager.battleRandom

end

function BioTechSpell:AddEffectData(addEffectData, addRate)
	self.effectData = self.effectData * (1 - addRate) + addEffectData * addRate
end

BioTechSpell_Charge = class(BioTechSpell)
function BioTechSpell_Charge:ctor(warrior)
    BioTechSpell.ctor(self, warrior)

    self.spellGid = BioSpellGid_Charge


    self.config = BattleConfigManager.GetBioTechSpellConfig(self.spellGid)
    self.buffGid = BioSpellCharge_BuffGid
    self.effectGids = {BuffEffectGid.AttackUp_Bio}
    self.effectValues = {[BuffEffectGid.AttackUp_Bio] = 0}

    self.cd =  self.config.effectValues[1] * BattleHelper.FPS
end

function BioTechSpell_Charge:Update()
    if not self.executed then
        if not self.warrior.buff_banSkill then
            self.warrior.buffManager:AddBuffMix(BioSpellCharge_BuffGid, self.effectGids, self.effectValues, self.cd)
            self.warrior.onBioSpellAction:Handle(self.spellGid, true)
        end
        self.executed = true
    else
        if self.cd > 0 then
            self.cd = self.cd - 1
            if self.cd <= 0 then
                self.warrior.onBioSpellAction:Handle(self.spellGid, false)
            end
        end
    end
end

function BioTechSpell_Charge:AddEffectData(addEffectData, addRate)
    self.effectValues[BuffEffectGid.AttackUp_Bio] = self.effectValues[BuffEffectGid.AttackUp_Bio] * (1 - addRate) + addEffectData * addRate * 0.25
end

--
BioTechSpell_PowerAttack = class(BioTechSpell)

function BioTechSpell_PowerAttack:ctor(warrior)
    BioTechSpell.ctor(self, warrior)

    self.spellGid = BioSpellGid_PowerAttack
    self.config = BattleConfigManager.GetBioTechSpellConfig(self.spellGid)
    self.fireCD = self.config.effectValues[1] * BattleHelper.FPS
    self.cd = self.fireCD

    self.launched = false
end

function BioTechSpell_PowerAttack:Update()
    self.cd = self.cd - 1
    if self.cd <= BattleHelper.FPS then
        if not self.launched then
            self.launched = true
            self.warrior.onBioSpellAction:Handle(self.spellGid, {launched = true})
        end
    end
    if self.cd <= 0 then
        self.cd = self.fireCD
        if not self.warrior.buff_banSkill then
            self:Execute()
        end
        self.launched = false
    end
end

--���ȹ�������Ŀ��
local rowWeight = {
    [SoldierRow.Back] = 3,
    [SoldierRow.End] = 2,
    [SoldierRow.Tail] = 1,
    [SoldierRow.Top] = 0,
    [SoldierRow.Front] = 0,
    [SoldierRow.Middle] = 0,
}
function BioTechSpell_PowerAttack:Execute()
    local target = nil
    local targetCount = #self.targetArmy.warriors
    local curWeight = -1
    for i = 1, targetCount do
        local warrior = self.targetArmy.warriors[i]
        local weight = rowWeight[warrior.config.battleRow]
        if curWeight < weight then
            curWeight = weight
            target = warrior
        end
    end

    if target then
        local distance =  MathAbs(self.warrior.x - target.x) + MathAbs(self.warrior.y - target.y)
        local attackDelayTime = distance / (2 * self.warrior.config.weaponSpeed)

        local armorSkillBuff = self.warrior.armorSkillExtra and self.warrior.armorSkillExtra.value or 0
        local dmg = self.warrior:GetDamageData(target) * (self.effectData + armorSkillBuff / 1000)
        table.insert(target.damageData, {damage = dmg, delay = attackDelayTime * BattleHelper.FPS, source = self.warrior, attackerGidData = self.warrior:GetGidPlayerCopyData()})
        self.warrior.onBioSpellAction:Handle(self.spellGid, {target = target, delay = attackDelayTime})
    end

end

BioTechSpell_ReduceTitanAttack = class(BioTechSpell)

function BioTechSpell_ReduceTitanAttack:ctor(warrior)
    BioTechSpell.ctor(self, warrior)

    self.spellGid = BioSpellGid_ReduceTitanAttack
    self.effectGids = {BuffEffectGid.DamageReduce_Titan}
    self.effectValues = {[BuffEffectGid.DamageReduce_Titan] = 0}
    self.config = BattleConfigManager.GetBioTechSpellConfig(self.spellGid)
    self.fireCD = MathFloor(self.config.effectValues[1] * BattleHelper.FPS)
    self.buffGid = BioSpellReduceTitanAttack_BuffGid

    self.state = 1
    self.cd = 5 * BattleHelper.FPS
end

function BioTechSpell_ReduceTitanAttack:Update()
    if self.state == 1 then
        self:Update_Prepare()
    elseif self.state == 2 then
        self:Update_Attack()
    end
end

function BioTechSpell_ReduceTitanAttack:ToPrepare()
    self.state = 1
    self.cd = self.fireCD
end

function BioTechSpell_ReduceTitanAttack:Update_Prepare()
    self.cd = self.cd - 1
    if self.cd <= 0 then
        self.target = self:GetTarget()
        if self.target then
            self:ToAttack()
        else
            self:ToPrepare()
        end
    end
end

function BioTechSpell_ReduceTitanAttack:ToAttack()
    self.state = 2

    local distance = MathAbs(self.warrior.x - self.target.x) + MathAbs(self.warrior.y - self.target.y)
    self.cd = MathFloor(distance / (2 * self.warrior.config.weaponSpeed) * BattleHelper.FPS)
    self.warrior.onBioSpellAction:Handle(self.spellGid, {launched = true, target = self.target})
end

function BioTechSpell_ReduceTitanAttack:Update_Attack()
    self.cd = self.cd - 1
    if self.cd <= 0 then
        self.cd = 0
        if not self.warrior.buff_banSkill then
            self.target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, 6 * BattleHelper.FPS, self.warrior)
            self.warrior.onBioSpellAction:Handle(self.spellGid, {launched = false, target = self.target})
        end
        self:ToPrepare()
    end
end

function BioTechSpell_ReduceTitanAttack:AddEffectData(addEffectData, addRate)
    self.effectValues[BuffEffectGid.DamageReduce_Titan] = self.effectValues[BuffEffectGid.DamageReduce_Titan] * (1 - addRate) + addEffectData * addRate
end

local TitanTypes = {20, 21}
function BioTechSpell_ReduceTitanAttack:GetTarget()
    local randomIndex = self.battleRandom:RandomInt(#TitanTypes)
    local titanType = TitanTypes[randomIndex]
    local titan = self.targetArmy.type2Titan[titanType]
    if not titan then
        randomIndex = #TitanTypes + 1 - randomIndex
        titanType = TitanTypes[randomIndex]
        titan = self.targetArmy.type2Titan[titanType]
    end
    return titan
end


local BioSpellGid2Spell  = {
    [BioSpellGid_Charge] = BioTechSpell_Charge,
    [BioSpellGid_PowerAttack] = BioTechSpell_PowerAttack,
    [BioSpellGid_ReduceTitanAttack] = BioTechSpell_ReduceTitanAttack,
}

function BioTechSpell.CreateSpell(gid, warrior)
    return BioSpellGid2Spell[gid].new(warrior)
end




