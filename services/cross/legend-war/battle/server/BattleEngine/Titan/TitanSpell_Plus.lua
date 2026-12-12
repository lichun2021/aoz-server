require 'battle/server/BattleEngine/Titan/TitanSpell'

local pairs = BattlePairs

---@class TitanSpell_Plus
TitanSpell_Plus = class(TitanSpell_Default)

function TitanSpell_Plus:ctor(gid, warrior)
    TitanSpell_Default.ctor(self, gid, warrior)
end


---@class TitanSpell_EmpressAddBuff_Plus
TitanSpell_EmpressAddBuff_Plus = class(TitanSpell_Plus)
function TitanSpell_EmpressAddBuff_Plus:ctor(gid, army)
    TitanSpell_Plus.ctor(self, gid, army)

    self:ParseBuffConfig(self.levelConfigs[0].effects[1])

    self.targetSpell = self.warrior.titanSpells[TitanSpellType.Empress_AddBuff]
    self.targetSpell.plusSpell = self
end

function TitanSpell_EmpressAddBuff_Plus:AddBuff(warrior)
    warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
end

function TitanSpell_EmpressAddBuff_Plus:RemoveBuff(warrior)
    warrior.buffManager:RemoveBuffMix(self.buffGid)
end


---@class TitanSpell_EmpressBlood_Plus
TitanSpell_EmpressBlood_Plus= class(TitanSpell_Plus)
function TitanSpell_EmpressBlood_Plus:ctor(gid, army)
    TitanSpell_Plus.ctor(self, gid, army)

    self:ParseBuffConfig(self.levelConfigs[0].effects[1])

    self.targetSpell = self.warrior.titanSpells[TitanSpellType.Empress_Blood]
    self.targetSpell.plusSpell = self
end

function TitanSpell_EmpressBlood_Plus:Execute(warrior)
    warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
end

---@class TitanSpell_BisonLaser_Plus
TitanSpell_BisonLaser_Plus= class(TitanSpell_Plus)
function TitanSpell_BisonLaser_Plus:ctor(gid, army)
    TitanSpell_Plus.ctor(self, gid, army)

    self:ParseBuffConfig(self.levelConfigs[0].effects[1])

    self.targetSpell = self.warrior.titanSpells[TitanSpellType.Bison_Laser]
    self.targetSpell.plusSpell = self
end


function TitanSpell_BisonLaser_Plus:Execute(target)
    target.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame, self.warrior)
end


---@class TitanSpell_BisonCharge_Plus
TitanSpell_BisonCharge_Plus= class(TitanSpell_Plus)
function TitanSpell_BisonCharge_Plus:ctor(gid, army)
    TitanSpell_Plus.ctor(self, gid, army)

    self.rangeTotalFrame = 0
end

function TitanSpell_BisonCharge_Plus:RefreshByTitanCount()
    self.rangeTotalFrame = 0
    local playerCount = 0
    for _, level in pairs(self.player2Levels) do
        self.rangeTotalFrame = self.rangeTotalFrame + self.levelConfigs[level].effects[2] * BattleHelper.FPS
        playerCount = playerCount + 1
    end

    self.rangeTotalFrame = math.floor(self.rangeTotalFrame / playerCount)
end
