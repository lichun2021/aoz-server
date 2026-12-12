require 'battle/server/BattleEngine/BattleGlobal'

local pairs = BattlePairs

---@class TitanSpell
---@field levelConfigs table<number, TitanTechLevelConfig>
TitanSpell = class()

function TitanSpell:ctor(gid, warrior)
    self.gid = gid
    self.warrior = warrior
    self.warriorConfig = warrior.config

	self.army = warrior.army
	self.targetArmy = warrior.army.targetArmy
	self.battleManager = warrior.battleManager

    self.battleRandom = self.battleManager.battleRandom

    --player id
    --spell level
    self.player2Levels = {}
    self.player2Rates = {}
end

function TitanSpell:AddPlayer(playerID, level, rate)
    self.player2Levels[playerID] = level
    self.player2Rates[playerID] = rate and (1 + rate / 1000) or 1
end

function TitanSpell:RemovePlayer(playerID)
    self.player2Levels[playerID] = nil
end

function TitanSpell:RefreshByTitanCount()

end

function TitanSpell:Update()

end

function TitanSpell:Execute()

end

function TitanSpell:Clear()

end

--buff spell
function TitanSpell:ParseBuffConfig(buffGid)
    self.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid)
    self.buffGid = self.buffConfig.gid
    self.effectGids = self.buffConfig.effectIdArray
    self.buffLastFrame = self.buffConfig.lastFrame
    self.effectValues = {}
end

function TitanSpell:RefreshByPopRate(popRate)
    if self.buffConfig then
        --buff
        for _, gid in ipairs(self.effectGids) do
            self.effectValues[gid] = 0
        end

        for playerId, level in pairs(self.player2Levels) do
            local rate = popRate[playerId]
            for _, gid in ipairs(self.effectGids) do
                local data = self.buffConfig.effectValueArray[gid][level + 1] * self.player2Rates[playerId]
                self.effectValues[gid] = self.effectValues[gid] + data * rate
            end
        end
    end
end


function TitanSpell:ParseCastData()
    local castData = self.levelConfigs[0].castData
    self.totalCD = castData[1] * BattleHelper.FPS
    self.spellPrepareCD = castData[2] * BattleHelper.FPS
    self.spellTotalTime = castData[3] * BattleHelper.FPS
    self.spellDoTime = castData[4] * BattleHelper.FPS

    self.currentFrame = 0
    self.isSpellLaunch = false
end

function TitanSpell:Update_Cast()
    if not self.isSpellLaunch then
        if self.currentFrame >= self.spellPrepareCD then
            --launch spell
            self.isSpellLaunch = self:Execute()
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

---@class TitanSpell_Default : TitanSpell
TitanSpell_Default = class(TitanSpell)
function TitanSpell_Default:ctor(gid, army)
    TitanSpell.ctor(self, gid, army)

    self.levelConfigs = BattleConfigManager.GetTitanTechConfigByGid(self.gid).configs
end


---@class TitanSpell_DefaultAttack : TitanSpell_Default
TitanSpell_DefaultAttack = class(TitanSpell_Default)
function TitanSpell_DefaultAttack:ctor(gid, army)
    TitanSpell_Default.ctor(self, gid, army)

    self.damageRate = 0
end


function TitanSpell_DefaultAttack:RefreshByTitanCount()
    self.damageRate = 0

    for userId, level in pairs(self.player2Levels) do
        local rate = self.army:GetTitanAttackRate(userId, self.warriorConfig.wtype)
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end
end



