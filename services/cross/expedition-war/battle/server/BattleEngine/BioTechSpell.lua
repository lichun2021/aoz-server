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

    self.cd =  self.config.effectValues[1] * BattleHelper.FPS
end

function BioTechSpell_Charge:Update()
    if not self.executed then
        self.warrior.bioAttackAdd = self.effectData
        self.warrior.onBioSpellAction:Handle(self.spellGid, true)
        self.executed = true
    else
        if self.cd > 0 then
            self.cd = self.cd - 1
            if self.cd <= 0 then
                self.warrior.onBioSpellAction:Handle(self.spellGid, false)
                self.warrior.bioAttackAdd = 0
            end
        end
    end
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
        self:Execute()
        self.launched = false
    end
end

--���ȹ�������Ŀ��
function BioTechSpell_PowerAttack:Execute()
    local target = nil
    local targetCount = #self.targetArmy.warriors

    for i = 1, targetCount do
        local warrior = self.targetArmy.warriors[i]
        if warrior.config.battleRow == SoldierRow.Back then
            target = warrior
            break
        elseif warrior.config.battleRow == SoldierRow.Middle then
            target = warrior
        else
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

local BioSpellGid2Spell  = {
    [BioSpellGid_Charge] = BioTechSpell_Charge,
    [BioSpellGid_PowerAttack] = BioTechSpell_PowerAttack,
}

function BioTechSpell.CreateSpell(gid, warrior)
    return BioSpellGid2Spell[gid].new(warrior)
end




