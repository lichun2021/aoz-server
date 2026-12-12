require 'battle/server/BattleEngine/BattleGlobal'

local SurvivalSpellBase = class()
function SurvivalSpellBase:ctor(army, gid, effects)
    self.army = army
    self.targetArmy = army.targetArmy
    self.battleManager = army.battleManager
    self.gid = gid
    self.effects = effects
    self.started = false
end

function SurvivalSpellBase:Update()

end

function SurvivalSpellBase:Finish()

end

local Survival_ReboundDamage = class(SurvivalSpellBase)
function Survival_ReboundDamage:ctor(army, gid, effects)
    SurvivalSpellBase.ctor(self, army, gid, effects)
    if not army.isAttackSide then
        self.refDamageRate = self.effects[1] / 1000
    end
end

function Survival_ReboundDamage:Update()
    if not self.army.isAttackSide then
        self.army.single_refDamageRate = self.army.single_refDamageRate + self.refDamageRate
    end
end

local Survival_HackerAttack = class(SurvivalSpellBase)
function Survival_HackerAttack:ctor(army, gid, effects, sourceId, config)
    SurvivalSpellBase.ctor(self, army,  gid, effects)
    self.cd = config.duration * 60 * BattleHelper.FPS
    self.userTech = self.battleManager.user2Techs[sourceId]
    for i = 1, #effects, 2 do
        local techGid = effects[i]
        local techValue = effects[i + 1]
        if not self.userTech[techGid] then
            self.userTech[techGid] = 0
        end
        self.userTech[techGid] = self.userTech[techGid] + techValue
    end
    self.battleManager.onSurvivalSpellExecute:Handle(gid, army)
end

function Survival_HackerAttack:Update()
    self.cd = self.cd - 1
    if self.cd <= 0 then
        self:Finish()
    end
end

function Survival_HackerAttack:Finish()
    self.finished = true
    for i = 1, #self.effects, 2 do
        local techGid = self.effects[i]
        local techValue = self.effects[i + 1]
        if self.userTech[techGid] then
            self.userTech[techGid] = self.userTech[techGid] - techValue
        end
    end
    for _, warrior in pairs(self.army.warriors) do
        warrior:UpdateTech(self.userTech, warrior.count, 1)
    end
end

local SurvivalTechSpells = {
    [SurvivalSpellType.Attack_ForDef] = true,
    [SurvivalSpellType.Nucleus_Attack] = true,
}

local Gid2SurvivalSpell = {
    [SurvivalSpellType.Rebound_Damage] = Survival_ReboundDamage,
    [SurvivalSpellType.Hacker_Attack] = Survival_HackerAttack,
}

function CreateSurvivalSpells(gids, sourceId, army, spellConfigs)
    local result = {}
    local battleManager = army.battleManager
    for _, gid in ipairs(gids) do
        gid = math.abs(gid)
        local config = spellConfigs:GetItemConfig(gid)
        local effects = config.effects
        if SurvivalTechSpells[gid] then
            local userTech = battleManager.user2Techs[sourceId]
            for i = 1, #effects, 2 do
                local techGid = effects[i]
                local techValue = effects[i+1]
                if not userTech[techGid] then
                    userTech[techGid] = 0
                end
                userTech[techGid] = userTech[techGid] + techValue
            end

            battleManager.onSurvivalSpellExecute:Handle(gid, army)
        else
            local spell = Gid2SurvivalSpell[gid]
            if spell then
                table.insert(result, spell.new(army, gid, effects, sourceId, config))
            end
        end
    end

    return result
end
