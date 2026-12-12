require 'battle/server/BattleEngine/BattleGlobal'

local pairs = BattlePairs

---@class WarPlaneSpell
---@field levelConfigs table<number, WarPlaneTechLevelConfig>
WarPlaneSpell = class()

function WarPlaneSpell:ctor(gid, warrior)
    self.gid = gid
    self.warrior = warrior
    self.warriorConfig = warrior.config

	self.army = warrior.army
	self.targetArmy = warrior.army.targetArmy
	self.battleManager = warrior.battleManager

    self.battleRandom = self.warrior.battleRandom

    --player id
    --spell level
    self.player2Levels = {}
    self.player2Rates = {}
end

function WarPlaneSpell:AddPlayer(playerID, level, rate)
    self.player2Levels[playerID] = level
    self.player2Rates[playerID] = rate and (1 + rate / 1000) or 1
end

function WarPlaneSpell:RemovePlayer(playerID)
    self.player2Levels[playerID] = nil
end

function WarPlaneSpell:RefreshByCount()

end

function WarPlaneSpell:Update()

end

function WarPlaneSpell:Execute()

end

function WarPlaneSpell:Clear()

end

--buff spell
function WarPlaneSpell:ParseBuffConfig(buffGid)
    self.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid)
    self.buffGid = self.buffConfig.gid
    self.effectGids = self.buffConfig.effectIdArray
    self.buffLastFrame = self.buffConfig.lastFrame
    self.effectValues = {}
end

function WarPlaneSpell:RefreshByPopRate(popRate)
    if self.buffConfig then
        --buff
        for _, gid in ipairs(self.effectGids) do
            self.effectValues[gid] = 0
        end

        for _, gid in ipairs(self.effectGids) do
            local effectValues = self.effectValues[gid]
            local effectValueArray = self.buffConfig.effectValueArray[gid]
            for playerId, level in pairs(self.player2Levels) do
                local rate = popRate[playerId]
                local data = effectValueArray[level + 1] * self.player2Rates[playerId]
                effectValues = effectValues + data * rate
            end
            self.effectValues[gid] = effectValues
        end
    end
end

function WarPlaneSpell:ParseCastData()
    local castData = self.levelConfigs[0].castData
    self.totalCD = castData[1] * BattleHelper.FPS
    self.spellPrepareCD = castData[2] * BattleHelper.FPS
    self.spellTotalTime = castData[3] * BattleHelper.FPS
    self.spellDoTime = castData[4] * BattleHelper.FPS

    self.currentFrame = 0
    self.isSpellLaunch = false
end

function WarPlaneSpell:Update_Cast()
    if not self.isSpellLaunch then
        if self.currentFrame >= self.spellPrepareCD then
            --launch spell
            self.isSpellLaunch = self.warrior.buff_banSkill and true or self:Execute()
        else
            self.currentFrame = self.currentFrame + 1
        end
    else
        self.currentFrame = self.currentFrame + 1
        if self.currentFrame >= self.totalCD then
            self.currentFrame = 0
            self.isSpellLaunch = false
        end
    end
end

--101449730
---@class WarPlaneSpell_Default : WarPlaneSpell
WarPlaneSpell_Default = class(WarPlaneSpell)
function WarPlaneSpell_Default:ctor(gid, army)
    WarPlaneSpell.ctor(self, gid, army)

    self.levelConfigs = BattleConfigManager.GetWarPlaneTechConfigByGid(self.gid).configs
end


---@class WarPlaneSpell_DefaultAttack : WarPlaneSpell_Default
WarPlaneSpell_DefaultAttack = class(WarPlaneSpell_Default)
function WarPlaneSpell_DefaultAttack:ctor(gid, army)
    WarPlaneSpell_Default.ctor(self, gid, army)

    self.damageRate = 0
end


function WarPlaneSpell_DefaultAttack:RefreshByCount()
    self.damageRate = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end
end


--101449731
---@class WarPlaneSpell_AttackTwoMore : WarPlaneSpell_Default
WarPlaneSpell_AttackTwoMore = class(WarPlaneSpell_Default)
function WarPlaneSpell_AttackTwoMore:ctor(gid, army)
    WarPlaneSpell_Default.ctor(self, gid, army)

    self.damageRate = 0
    self.rate = 0.3
    self.fightCount = 2
end


function WarPlaneSpell_AttackTwoMore:RefreshByCount()
    self.damageRate = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end
end

function WarPlaneSpell_AttackTwoMore:Execute()
    self.fightCount = self.fightCount - 1
    if self.fightCount <= 0 then
        self.fightCount = 2
        if self.battleRandom:Random(self.rate) then

            self.targets = self.targetArmy:GetRandomTargetByCount(2)

            for _, target in ipairs(self.targets) do
                target:ReceiveDamage(self.warrior, {damage = self.warrior:GetDamageData(target, true) * self.damageRate, delay = 0.5 * BattleHelper.FPS})
            end
            --for client
            --self.battleManager.onWarPlaneSpell_Launch:Handle(self)
            --for client end
        end
    end
end



---@class WarPlaneSpell_AttackCrit : WarPlaneSpell_Default
WarPlaneSpell_AttackCrit = class(WarPlaneSpell_Default)
function WarPlaneSpell_AttackCrit:ctor(gid, army)
    WarPlaneSpell_Default.ctor(self, gid, army)

    self.randomRate = 0
end


function WarPlaneSpell_AttackCrit:RefreshByCount()
    self.randomRate = 0

    local user2Attack = self.army:GetWarPlaneAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = user2Attack[userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.randomRate = self.randomRate + rate * data
    end
end

