require 'battle/server/BattleEngine/BattleGlobal'

local OccupiedWarSpellBase = class()
function OccupiedWarSpellBase:ctor(army, gid, effects)
    self.army = army
    self.targetArmy = army.targetArmy
    self.battleManager = army.battleManager
    self.gid = gid
    self.effects = effects
    self.started = false
end

function OccupiedWarSpellBase:Update()

end

function OccupiedWarSpellBase:Finish()

end

function OccupiedWarSpellBase:SetPopulation()
    
end

local intensiveEffects = {
    [1] = 50397335,
    [2] = 50397336,
    [3] = 50397337,
}
local OccupiedWar_NodeIntensive = class(OccupiedWarSpellBase)
function OccupiedWar_NodeIntensive:ctor(army, gid, effects, sourceId, config, multiCount)
    OccupiedWarSpellBase.ctor(self, army,  gid, effects)
    self.cd = config.duration * 60 * BattleHelper.FPS
    self.multiCount = multiCount
    self.userTech = self.battleManager.user2Techs[sourceId]
    local techValue = effects[1] * self.multiCount
    for _, techGid in ipairs(intensiveEffects) do
        if not self.userTech[techGid] then
            self.userTech[techGid] = 0
        end
        self.userTech[techGid] = self.userTech[techGid] + techValue
    end
end

function OccupiedWar_NodeIntensive:Update()
    if not self.executed then
        self.battleManager.onOccupiedWarSpellExecute:Handle(self.gid, self.army)
        self.executed = true
    end
    self.cd = self.cd - 1
    if self.cd <= 0 then
        self:Finish()
    end
end

function OccupiedWar_NodeIntensive:Finish()
    self.finished = true
    local techValue = self.effects[1] * self.multiCount
    for _, techGid in ipairs(intensiveEffects) do
        if self.userTech[techGid] then
            self.userTech[techGid] = self.userTech[techGid] - techValue
        end
    end
    for _, warrior in pairs(self.army.warriors) do
        warrior:UpdateTech(self.userTech, warrior.count, 1)
    end
end

local weakenEffects = {
    [1] = 50397245,
    [2] = 50397246,
    [3] = 50397247,
}
local OccupiedWar_NodeWeaken = class(OccupiedWarSpellBase)
function OccupiedWar_NodeWeaken:ctor(army, gid, effects, sourceId, config, multiCount)
    OccupiedWarSpellBase.ctor(self, army,  gid, effects)
    self.cd = config.duration * 60 * BattleHelper.FPS
    self.multiCount = multiCount
    self.userTech = self.battleManager.user2Techs[sourceId]
    local techValue = effects[1] * self.multiCount
    for _, techGid in ipairs(weakenEffects) do
        if not self.userTech[techGid] then
            self.userTech[techGid] = 0
        end
        self.userTech[techGid] = self.userTech[techGid] - techValue
    end
end

function OccupiedWar_NodeWeaken:Update()
    if not self.executed then
        self.battleManager.onOccupiedWarSpellExecute:Handle(self.gid, self.army)
        self.executed = true
    end
    self.cd = self.cd - 1
    if self.cd <= 0 then
        self:Finish()
    end
end

function OccupiedWar_NodeWeaken:Finish()
    self.finished = true
    local techValue = self.effects[1] * self.multiCount
    for _, techGid in ipairs(weakenEffects) do
        if self.userTech[techGid] then
            self.userTech[techGid] = self.userTech[techGid] + techValue
        end
    end
    for _, warrior in pairs(self.army.warriors) do
        warrior:UpdateTech(self.userTech, warrior.count, 1)
    end
end

local OccupiedWar_IcePiton = class(OccupiedWarSpellBase)
function OccupiedWar_IcePiton:ctor(army, gid, effects)
    OccupiedWarSpellBase.ctor(self, army,  gid, effects)
    self.targetCount = self.effects[1]
    self.dmgPerson = self.effects[2]
    self.addPopulation = 0
end

function OccupiedWar_IcePiton:SetPopulation(battleData_warrs)
    for _, v in ipairs(battleData_warrs) do
        local warriorConfig
        for gid, count in pairs(v.so) do
            if not warriorConfig then
                warriorConfig = BattleConfigManager.GetWarriorConfig(gid)
            end
            self.addPopulation = self.addPopulation + count * warriorConfig.population
        end
    end
end

function OccupiedWar_IcePiton:Execute()
    local targetCount = math.min(self.targetCount, #self.army.targetArmy.sorter.popArray)
    local dmg = self.dmgPerson * self.addPopulation
    for i = 1, targetCount do
        local target = self.army.targetArmy.sorter.popArray[i]
        table.insert(target.damageData, {damage = dmg, delay = 0.5 * BattleHelper.FPS})

        --for client
        --self.battleManager.onOccupiedWarSpellExecute:Handle(self.gid, target)
        --for client end
    end
end

function OccupiedWar_IcePiton:Update()
    self.finished = true
    self:Execute()
end

local OccupiedWar_FullArmy = class(OccupiedWarSpellBase)
function OccupiedWar_FullArmy:ctor(army, gid, effects, sourceId, config)
    OccupiedWarSpellBase.ctor(self, army,  gid, effects)
    self.techs = {}
    for i = 1, #config.effects, 2 do
        self.techs[config.effects[i]] = config.effects[i+1]
    end
    self.shieldRate = config.effects1[1] / 1000
    self.sourceId = sourceId
    self.addPopulation = 0
end

function OccupiedWar_FullArmy:SetPopulation(battleData_warrs, sourceId)
    for _, v in ipairs(battleData_warrs) do
        local warriorConfig
        for gid, count in pairs(v.so) do
            if not warriorConfig then
                warriorConfig = BattleConfigManager.GetWarriorConfig(gid)
            end
            self.addPopulation = self.addPopulation + count * warriorConfig.population
        end
    end
    local userTech = self.battleManager.user2Techs[sourceId]
    for techGid, techValue in pairs(self.techs) do
        if not userTech[techGid] then
            userTech[techGid] = 0
        end
        userTech[techGid] = userTech[techGid] + techValue
    end
end

function OccupiedWar_FullArmy:Execute()
    local rate = self.addPopulation / self.army.population
    if rate > 0 then
        for _, warrior in ipairs(self.army.warriors) do
            local addShield = warrior.attack * self.shieldRate * rate
            warrior.overlayShield = warrior.overlayShield + addShield
            warrior.onBuffAdd:Handle(BuffEffectGid.AddShieldOverlay)
        end
    end

    --for client
    --self.battleManager.onOccupiedWarSpellExecute:Handle(self.gid, self.army)
    --for client end
end

function OccupiedWar_FullArmy:Update()
    self.finished = true
    self:Execute()
end

local Gid2OccupiedWarSpell = {
    [OccupiedWarSpellType.NodeIntensive] = OccupiedWar_NodeIntensive,
    [OccupiedWarSpellType.NodeWeaken] = OccupiedWar_NodeWeaken,
}

local Gid2SingleOWSpell = {
    [OccupiedWarSpellType.IcePiton] = OccupiedWar_IcePiton,
    [OccupiedWarSpellType.FullArmy] = OccupiedWar_FullArmy,
}

function CreateOccupiedWarSpells(buffGids, itemGids, sourceId, army, spellConfigs, battleData_warrs)
    if buffGids then
        for i = 1, #buffGids, 2 do
            local gid = buffGids[i]
            local multiCount = buffGids[i+1] or 0
            local config = spellConfigs:GetItemConfig(gid)
            local effects = config.effects
            local spell = Gid2OccupiedWarSpell[gid]
            if spell then
                table.insert(army.occupiedWarSpells, spell.new(army, gid, effects, sourceId, config, multiCount))
            end
        end
    elseif itemGids then
        for i = 1, #itemGids do
            local gid = itemGids[i]
            if gid > 0 then
                local config = spellConfigs:GetItemConfig(gid)
                local effects = config.effects
                local spell = Gid2SingleOWSpell[gid]
                if spell then
                    local tSpell
                    for _, owSpell in ipairs(army.occupiedWarSpells) do
                        if owSpell.gid == gid then
                            tSpell = owSpell
                            break
                        end
                    end
                    if not tSpell then
                        tSpell = spell.new(army, gid, effects, sourceId, config)
                        table.insert(army.occupiedWarSpells, tSpell)
                    end
                    tSpell:SetPopulation(battleData_warrs, sourceId)
                end
            end
        end
    end

end
