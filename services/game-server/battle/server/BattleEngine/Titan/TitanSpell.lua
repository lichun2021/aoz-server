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
    self:RefreshByPopRate2(popRate)
end

--buff spell extra
function TitanSpell:ParseBuffConfig2(buffGid)
    self.buffConfig2 = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid)
    self.buffGid2 = self.buffConfig2.gid
    self.effectGids2 = self.buffConfig2.effectIdArray
    self.buffLastFrame2 = self.buffConfig2.lastFrame
    self.effectValues2 = {}
end

function TitanSpell:RefreshByPopRate2(popRate)
    if self.buffConfig2 then
        --buff
        for _, gid in ipairs(self.effectGids2) do
            self.effectValues2[gid] = 0
        end

        for playerId, level in pairs(self.player2Levels) do
            local rate = popRate[playerId]
            for _, gid in ipairs(self.effectGids2) do
                local data = self.buffConfig2.effectValueArray[gid][level + 1] * self.player2Rates[playerId]
                self.effectValues2[gid] = self.effectValues2[gid] + data * rate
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

	local titan2Attacks = self.army:GetTitanAttackRateData(self.player2Levels)
    for userId, level in pairs(self.player2Levels) do
        local rate = titan2Attacks[self.warriorConfig.wtype][userId].rate
        local data = (self.levelConfigs[level].effects[1] / 1000) * self.player2Rates[userId]
        self.damageRate = self.damageRate + rate * data
    end
end


---@class TitanSpell_Equip : TitanSpell
TitanSpell_Equip = class(TitanSpell)
function TitanSpell_Equip:ctor(gid, army)
    TitanSpell.ctor(self, gid, army)

    self.levelConfigs = BattleConfigManager.GetTitanEquipSpellConfigByGid(self.gid).configs
end

function TitanSpell_Equip:HasFrontSoldier(warriors)
    local hasSoldier = false
    if warriors then
        for _, warrior in ipairs(warriors) do
            if warrior.battleRow == SoldierRow.Front and warrior:IsFighting() then
                hasSoldier = true
                break
            end
        end
    end
    return hasSoldier
end
