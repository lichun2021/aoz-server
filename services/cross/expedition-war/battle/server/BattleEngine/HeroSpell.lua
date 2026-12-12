require 'battle/server/BattleEngine/BattleGlobal'

local pairs = BattlePairs

---@class HeroSpell
---@field config HeroSuperSpellConfig
HeroSpell = class()

function HeroSpell:ctor(effectGid, army)
	self.army = army
	self.targetArmy = army.targetArmy
	self.battleManager = army.battleManager
	self.effectGid = effectGid
    self.config = BattleConfigManager.GetHeroSpellConfig(HeroSpellEffect2Gid[self.effectGid])
    self.gid = self.config.gid

	self.effectData = 0
    self.cd = 0
    self.totalCD = self.config.battleCD * BattleHelper.FPS
    self.battleRandom = army.battleManager.battleRandom
end

function HeroSpell:AddEffectData(addEffectData, addRate)
	self.effectData = self.effectData * (1 - addRate) + addEffectData * addRate
end


function HeroSpell:Update()
    if self.finish then
        return
    end

    if self.totalCD == 0 then
        self:Execute()
    else
        self.cd = self.cd + 1
        if self.cd >= self.totalCD then
            self:Execute()
            self.cd = 0
        end
    end
end


HeroSpell_ShotOne = class(HeroSpell)		--	���������з���λ�����ı��֣�������Ϊ�������ʿ����λ��*$0����ȴʱ��$1��
function HeroSpell_ShotOne:Execute()
    local target, maxPop
    for _, v in ipairs(self.targetArmy.warriors) do         --find max warrior
        if not target or v.population > maxPop then
            target = v
            maxPop = v.population
        end
    end

    table.insert(target.damageData, {damage = self.army.population * self.effectData, delay = 0.5 * BattleHelper.FPS, heroSpell = self, type = DamageType.HeroSpell})

    self.battleManager.onHeroSpellExecute:Handle(self, target)
end


HeroSpell_Faint = class(HeroSpell)		--	��з����Ͷ��3��ű�ը����������Ϊ�������ʿ����λ��*$0������35%����ʹĿ���ƻ�2�룬��ȴʱ��$1��
function HeroSpell_Faint:Execute()
    local dmg = self.army.population * self.effectData
    if #self.targetArmy.warriors > 3 then
        local randomIndex = self.battleRandom:RandomInt(#self.targetArmy.warriors)
        for i = 1, 3 do
            local index = randomIndex + i
            if index > #self.targetArmy.warriors then
                index = index - #self.targetArmy.warriors
            end
            local target = self.targetArmy.warriors[index]
            table.insert(target.damageData, {damage = dmg, delay = 0.5 * BattleHelper.FPS, heroSpell = self, type = DamageType.HeroSpell})

            self.battleManager.onHeroSpellExecute:Handle(self, target)
        end
    else
        for _, v in ipairs(self.targetArmy.warriors) do
            table.insert(v.damageData, {damage = dmg, delay = 0.5 * BattleHelper.FPS, heroSpell = self, type = DamageType.HeroSpell})

            self.battleManager.onHeroSpellExecute:Handle(self, v)
        end
    end
end


HeroSpell_DamageAll = class(HeroSpell)		--	�ٻ��վ�����ȫ����ˣ�������Ϊ�������ʿ����λ��*$0����ȴʱ��$1��
function HeroSpell_DamageAll:Execute()
    local dmg = self.army.population * self.effectData
    local count = math.min(6, #self.targetArmy.warriors)
    for i = 1, count do
        local target = self.targetArmy.warriors[i]
        table.insert(target.damageData, {damage = dmg, delay = 2 * BattleHelper.FPS, heroSpell = self, type = DamageType.HeroSpell})
    end

    self.battleManager.onHeroSpellExecute:Handle(self)
end


HeroSpell_Shield = class(HeroSpell)		--	����ʹ�ú�$0ʱ���ڣ�ս����ʼ��������ʿ����û��ܣ��ɳ���ʿ������ֵ*$0%�˺�ֵ


function HeroSpell_Shield:ctor(effectGid, army)
    HeroSpell.ctor(self, effectGid, army)

    self.target2Shields = {}
    self.executed = false
end

function HeroSpell_Shield:Update()
    if self.finish then
        return
    end

    if not self.executed then
        self:Execute()
    else
        self.cd = self.cd + 1
        if self.cd >= self.totalCD then
            self:Clear()
            self.finish = true
        end
    end
end

function HeroSpell_Shield:RefreshPopulation(population, rate)
    if population < 300000 * rate then
        return population

    elseif population < 600000 * rate then
        return 300000 * rate + (population - 300000 * rate) * 0.6

    elseif population < 1000000 * rate then
        return 300000 * rate + (600000  - 300000) * rate * 0.6 + (population - 600000 * rate) * 0.4

    elseif population < 1500000 * rate then
        return 300000 * rate + (600000 - 300000) * rate * 0.6 + (1000000 - 600000) * rate * 0.4 + (population - 1000000 * rate) * 0.2

    else
        return 300000 * rate + (600000 - 300000) * rate * 0.6 + (1000000 - 600000) * rate * 0.4 + (1500000 - 1000000) * rate * 0.2 + (population - 1500000 * rate) * 0.1
    end
end

function HeroSpell_Shield:Execute()
    local nearWarriors = {}
    local wType2Pop = {}         --���ֻ���ֵ

    local player2TotalPop = {}
    local player2WTypePop = {}      --ÿ�����

    --logYellow("HeroSpell Shield Start : " .. tostring(self.army.isAttackSide))

    for _, warrior in ipairs(self.army.warriors) do
        if warrior.config.battleRow == SoldierRow.Front then
            local player2Count = {}
            wType2Pop[warrior.config.wtype] = 0
            for _, playerData in ipairs(warrior.gidPlayerDatas) do
                for sourceId, count in pairs(playerData.datas) do
                    if not player2Count[sourceId] then
                        player2Count[sourceId] = 0
                    end
                    player2Count[sourceId] = player2Count[sourceId] + count
                end
            end

            table.insert(nearWarriors, warrior)

            for sourceId, count in pairs(player2Count) do
                if not player2WTypePop[sourceId] then
                    player2WTypePop[sourceId] = {}
                end
                if not player2TotalPop[sourceId] then
                    player2TotalPop[sourceId] = 0
                end

                local playerPop = count * warrior.config.population
                player2WTypePop[sourceId][warrior.config.wtype] = playerPop
                player2TotalPop[sourceId] = player2TotalPop[sourceId] + playerPop
            end
        end
    end

    for sourceId, v in pairs(player2WTypePop) do
        for wType, pop in pairs(v) do
            local rate = pop / player2TotalPop[sourceId]
            wType2Pop[wType] = wType2Pop[wType] + self:RefreshPopulation(pop, rate)       --���������˿�
        end
    end
    --logYellow("player id --- warrior type --- pop")
    --print_table(player2WTypePop)
    --logYellow("player id --- total pop")
    --print_table(player2TotalPop)
    --logYellow("warrior type --- pop")
    --print_table(wType2Pop)

    for _, warrior in ipairs(nearWarriors) do
        local addShield = (wType2Pop[warrior.wtype] / warrior.config.population) * warrior.singleHp * self.effectData / 1000
        --logYellow("add shield : " .. warrior.wtype .. " , " .. addShield)
        warrior.shield = addShield
        warrior.onBuffAdd:Handle(BuffEffectGid.AddShield)
        self.target2Shields[warrior] = addShield
    end
    self.executed = true


    --logYellow("HeroSpell Shield End")
end

function HeroSpell_Shield:Clear()
    for v, shield in pairs(self.target2Shields) do
        if v:IsFighting() then
            if v.shield > 0 then
                v.shield = v.shield - shield
                if v.shield <= 0 then
                    v.shield = 0
                    v.onBuffRemove:Handle(BuffEffectGid.AddShield)
                end
            end
        end
    end

end


HeroSpell_DamageCritical = class(HeroSpell)		--	����ʿ��$0%����ǿ����������1.5���˺�
function HeroSpell_DamageCritical:AddEffectData(addLevel, addRate)
    HeroSpell.AddEffectData(self, addLevel, addRate)
    self.army.criticalRate = self.effectData / 1000
end


function HeroSpell_DamageCritical:Update()       -- do nothing

end

HeroSpell_AttackOneMore = class(HeroSpell)		--	ʿ��������������  ����ͨ����֮�� �и����ٹ���һ��  
function HeroSpell_AttackOneMore:ctor(effectGid, army)
    HeroSpell.ctor(self, effectGid, army)
    self.effectData = 0
end


function HeroSpell_AttackOneMore:AddEffectData(addEffectData, addRate)
    self.effectData = self.effectData * (1 - addRate) + addEffectData * addRate
end

function HeroSpell_AttackOneMore:Execute()       -- do nothing
    local max1 = 0
    local max2 = 0
    self.warrior_1 = nil
    self.warrior_2 = nil

    local warriorCount = #self.army.warriors
    if warriorCount == 1 then
        self.warrior_1 = self.army.warriors[1]
        self.warrior_2 = self.army.warriors[1]
    elseif warriorCount == 2 then
        self.warrior_1 = self.army.warriors[1]
        self.warrior_2 = self.army.warriors[2]
    else
        for _, v in ipairs(self.army.warriors) do
            if max1 < v.population then
                if self.warrior_1 then
                    if max2 <= self.warrior_1.population then
                        max2 = max1
                        self.warrior_2 = self.warrior_1
                    end
                end

                max1 = v.population
                self.warrior_1 = v
            end

            if v ~= self.warrior_1 and max2 <= v.population and v.population <= max1 then
                max2 = v.population
                self.warrior_2 = v
            end
        end
    end
end

function HeroSpell_AttackOneMore:CheckAttack(warrior)
    if warrior == self.warrior_1 or warrior == self.warrior_2 then
        local rate = warrior.buff_speed > 1 and 0.25 or 0.35
        if self.battleRandom:Random(rate) then

            local target = warrior.army.targetArmy:GetRandomTarget()
            local damage = warrior:GetDamageData(target) * self.effectData / 1000

            --for client
            --table.insert(target.damageData, {source = warrior, damage = damage, delay = BattleHelper.FPS, spellGid = self.gid })
            --for client end

            --for server
            table.insert(target.damageData, {source = warrior, damage = damage, delay = BattleHelper.FPS, spellGid = self.gid, attackerGidData = warrior:GetGidPlayerCopyData()})
            --for server end

            self.battleManager.onHeroSpellExecute:Handle(self, {warrior, target})
        end
    end
end

local EffectGid2HeroSpell  = {
    [50462842] = HeroSpell_DamageAll,
    [50462844] = HeroSpell_Faint,
    [50462843] = HeroSpell_ShotOne,

    [50397347] = HeroSpell_DamageCritical,
    [50397348] = HeroSpell_Shield,

    [50397431] = HeroSpell_AttackOneMore,
}

function HeroSpell.CreateSpell(gid, army)
    return EffectGid2HeroSpell[gid].new(gid, army)
end


