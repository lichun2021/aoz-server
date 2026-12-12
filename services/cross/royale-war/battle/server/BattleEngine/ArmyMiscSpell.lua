require 'battle/server/BattleEngine/BattleGlobal'

ArmyMiscSpell = class()

ArmyMiscSpell.GidArray = {
	50397347,			--己方士兵$0%概率强力打击，打出1.5倍伤害
	50397348,			--技能使用后$0时间内，战斗开始己方近程士兵获得护盾，可承受士兵生命值*$0%伤害值
	50462842,			--作为进攻方时 召唤空军攻击全体敌人，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
	50462844,			--作为进攻方时 向敌方阵地投射3组磁暴炸弹，攻击力为己方存活士兵单位数*$0，并有35%概率使目标哑火2秒，冷却时间$1秒
	50462843,			--作为进攻方时 火箭弹打击敌方单位数最多的兵种，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
	50397431,			--单位数最多的2个兵种，普攻后有35%几率再次攻击，对随机目标造成$0%伤害,

	50397440,			--敌方人口2倍时 减攻击
	50397448,			--前20秒 增加自己对敌人除了泰坦外伤害
	50397449,			--士兵数最多的4个兵 受攻击时 有概率减伤
	50397450,			--前20秒 增加己方攻击力

	50397451,           --前10秒  战斗开始己方人口最多的2个中远程士兵获得护盾，可承受士兵攻击值*$0%伤害值
}

local HeroSpellEffect2Gid = {
	[50397347] = 100859975,
	[50397348] = 100859981,
	[50462842] = 100859982,
	[50462844] = 100859984,
	[50462843] = 100859986,
	[50397431] = 100859990,

	[50397449] = 100860000,
}

local Gid2SubRate = {
	[50397440] = 0.1,
	[50397448] = 0.2,
	[50397450] = 0.1,
	[50397451] = 0.2,
}

local Gid2CD = {
	[50397448] = 20,
	[50397450] = 20,
	[50397451] = 10,
}

local Gid2Div = {
	[50462842] = 1,
	[50462844] = 1,
	[50462843] = 1,
}

local Gid2OneTime = {
	[50397348] = true,
	[50397448] = true,
	[50397450] = true,
	[50397451] = true,
}

local Gid2ValidCheck = {
	[50462842] = function(battleManger, army)
		return battleManger.isMine or (battleManger.isPvp and army == battleManger.attackArmy)
	end,
	[50462844] = function(battleManger, army)
		return battleManger.isMine or (battleManger.isPvp and army == battleManger.attackArmy)
	end,
	[50462843] = function(battleManger, army)
		return battleManger.isMine or (battleManger.isPvp and army == battleManger.attackArmy)
	end,

	[50397440] = function(battleManger, army)
		return battleManger.isPvp
	end,

	[50397448] = function(battleManger, army)
		return battleManger.isPvp
	end,
}

function ArmyMiscSpell.CheckSpellValid(gid, army)
	if Gid2ValidCheck[gid] then
		return Gid2ValidCheck[gid](army.battleManager, army)
	else
		return true
	end
end

function ArmyMiscSpell.IsOneTimeSpell(gid)
	return Gid2OneTime[gid]
end

function ArmyMiscSpell:ctor(effectGid, army)
	self.army = army
	self.targetArmy = army.targetArmy
	self.battleManager = army.battleManager
	self.effectGid = effectGid
	self.effectData = 0
	self.battleRandom = army.battleManager.battleRandom

	self.subRate = Gid2SubRate[self.effectGid] or 1

	self.cd = 0
	self.totalCD = 0
	self.div = Gid2Div[self.effectGid] or 1000

	if effectGid == 50397431 then
		army.miscSpell_TwoAttack = self
	elseif effectGid == 50397449 then
		army.miscSpell_4SubDamage = self
	end

	--if is hero spell
	if HeroSpellEffect2Gid[self.effectGid] then
		self.config = BattleConfigManager.GetHeroSpellConfig(HeroSpellEffect2Gid[self.effectGid])
		self.gid = self.config.gid
		self.totalCD = self.config.battleCD * BattleHelper.FPS
		self.cd = 0
	else
		if Gid2CD[self.effectGid] then
			self.totalCD = Gid2CD[self.effectGid] * BattleHelper.FPS
			self.cd = 0
			if Gid2OneTime[self.effectGid] then
				self.cd = self.battleManager.frameCount - BattleHelper.PrepareCount
				if self.cd <= 0 then
					self.cd = 0
				end
			end
		end
	end
end

function ArmyMiscSpell:AddEffectData(addEffectData, addRate)
	self.effectData = self.effectData * (1 - addRate) + (self.subRate * addEffectData / self.div) * addRate
end


--50397440 敌方人口2倍时 减攻击
local function Update_50397440(spell)
	local army = spell.army
	local effectData = spell.effectData

	if effectData > 0 then
		local pop = army.population
		local targetPop = army.targetArmy.population

		if targetPop > 2 * pop then
			army.subEnemyAttackForNT = army.subEnemyAttackForNT + spell.effectData
		end
	end
end

--50397448 前20秒 增加自己对敌人除了泰坦外伤害
local function Update_50397448(spell)
	local army = spell.army
	local effectData = spell.effectData

	spell.cd = spell.cd + 1
	if spell.cd >= spell.totalCD then
		spell.army.miscSpellsDone[spell.effectGid] = true
		return true
	else
		army.addDamageToForNT = army.addDamageToForNT + effectData
	end
end


--前20秒 前20秒 增加除了泰坦外 攻击力
local function Update_50397450(spell)
	local army = spell.army
	local effectData = spell.effectData

	spell.cd = spell.cd + 1
	if spell.cd >= spell.totalCD then
		spell.army.miscSpellsDone[spell.effectGid] = true
		return true
	else
		--for client
		--if not spell.executed then
			--spell.executed = true
			--spell.battleManager.onHeroSpellExecute:Handle(spell, spell.army)
		--end
		--for client end
		army.addAttackRate2Type:Update_NoTitan(effectData)
	end
end

--50462842  召唤空军攻击全体敌人，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
local function Update_50462842(spell)
	spell.cd = spell.cd + 1
	if spell.cd >= spell.totalCD then

		local army = spell.army
		local targetArmy = spell.targetArmy
		local effectData = spell.effectData

		local dmg = army.population * effectData
		local count = math.min(6, #targetArmy.warriors)
		for i = 1, count do
			local target = targetArmy.warriors[i]
			table.insert(target.damageData, {damage = dmg, delay = 2 * BattleHelper.FPS, heroSpell = spell, type = DamageType.HeroSpell})
		end

		spell.battleManager.onHeroSpellExecute:Handle(spell)

		spell.cd = 0
	end
end

--50462844  向敌方阵地投射3组磁暴炸弹，攻击力为己方存活士兵单位数*$0，并有35%概率使目标哑火2秒，冷却时间$1秒
local function Update_50462844(spell)
	spell.cd = spell.cd + 1
	if spell.cd >= spell.totalCD then

		local dmg = spell.army.population * spell.effectData
		if #spell.targetArmy.warriors > 3 then
			local randomIndex = spell.battleRandom:RandomInt(#spell.targetArmy.warriors)
			for i = 1, 3 do
				local index = randomIndex + i
				if index > #spell.targetArmy.warriors then
					index = index - #spell.targetArmy.warriors
				end
				local target = spell.targetArmy.warriors[index]
				table.insert(target.damageData, {damage = dmg, delay = 0.5 * BattleHelper.FPS, heroSpell = spell, type = DamageType.HeroSpell})

				--for client
				--spell.battleManager.onHeroSpellExecute:Handle(spell, target)
				--for client end
			end
		else
			for _, v in ipairs(spell.targetArmy.warriors) do
				table.insert(v.damageData, {damage = dmg, delay = 0.5 * BattleHelper.FPS, heroSpell = spell, type = DamageType.HeroSpell})

				spell.battleManager.onHeroSpellExecute:Handle(spell, v)
			end
		end

		spell.cd = 0
	end
end

--50462843  火箭弹打击敌方单位数最多的兵种，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
local function Update_50462843(spell)
	spell.cd = spell.cd + 1
	if spell.cd >= spell.totalCD then
		local target = spell.targetArmy.sorter.popArray[1]

		if target then
			table.insert(target.damageData, {damage = spell.army.population * spell.effectData, delay = 0.5 * BattleHelper.FPS, heroSpell = spell, type = DamageType.HeroSpell})
			spell.battleManager.onHeroSpellExecute:Handle(spell, target)
		end

		spell.cd = 0
	end
end

--50397347  己方士兵$0%概率强力打击，打出1.5倍伤害
local function Update_50397347(spell)
	spell.army.criticalRate = spell.army.criticalRate + spell.effectData
end

--50397451  前10秒  战斗开始己方人口最多的2个中远程士兵获得护盾，可承受士兵攻击值*$0%伤害值
local function Start_50397451(spell)
	spell.target2Shields = {}
	local count = 2
	local popArray = spell.army.sorter.popArray
	for i = 1, #popArray do
		local warrior = popArray[i]
		if warrior.battleRow == SoldierRow.Middle or warrior.battleRow == SoldierRow.Back then
			count = count - 1
			local addShield = warrior.attack * spell.effectData
			warrior.shield = addShield
			warrior.onBuffAdd:Handle(BuffEffectGid.AddShield)
			spell.target2Shields[warrior] = addShield
			if count == 0 then
				return
			end
		end
	end
end

local function End_50397451(spell)
	for v, shield in pairs(spell.target2Shields) do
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
	spell.army.miscSpellsDone[spell.effectGid] = true
end

local function Update_50397451(spell)
	if not spell.executed then
		spell.executed = true
		Start_50397451(spell)
	else
		spell.cd = spell.cd + 1
		if spell.cd >= spell.totalCD then
			End_50397451(spell)
			return true
		end
	end
end

--50397348  技能使用后$0时间内，战斗开始己方近程士兵获得护盾，可承受士兵生命值*$0%伤害值
local function RefreshPopulation(population, rate)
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

local function Start_50397348(spell)
	spell.target2Shields = {}

	local nearWarriors = {}
	local wType2Pop = {}         --兵种护盾值

	local player2TotalPop = {}
	local player2WTypePop = {}      --每个玩家

	for _, warrior in ipairs(spell.army.warriors) do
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
			wType2Pop[wType] = wType2Pop[wType] + RefreshPopulation(pop, rate)       --这里面是人口
		end
	end

	for _, warrior in ipairs(nearWarriors) do
		local addShield = (wType2Pop[warrior.wtype] / warrior.config.population) * warrior.singleHp * spell.effectData
		--logYellow("add shield : " .. warrior.wtype .. " , " .. addShield)
		warrior.shield = addShield
		warrior.onBuffAdd:Handle(BuffEffectGid.AddShield)
		spell.target2Shields[warrior] = addShield
	end
end

local function End_50397348(spell)
	for v, shield in pairs(spell.target2Shields) do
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
	spell.army.miscSpellsDone[spell.effectGid] = true
end

local function Update_50397348(spell)
	if not spell.executed then
		spell.executed = true
		Start_50397348(spell)
	else
		spell.cd = spell.cd + 1
		if spell.cd >= spell.totalCD then
			End_50397348(spell)
			return true
		end
	end
end



local UpdateFunctions =
{
	[50397440] = Update_50397440,
	[50397448] = Update_50397448,
	[50397450] = Update_50397450,

	[50462842] = Update_50462842,
	[50462844] = Update_50462844,
	[50462843] = Update_50462843,

	[50397347] = Update_50397347,
	[50397348] = Update_50397348,

	[50397451] = Update_50397451,
}


function ArmyMiscSpell:Update()
	local update = UpdateFunctions[self.effectGid]
	if update then
		return update(self)
	end
end

--50397431	士兵数最多的两个兵  在普通攻击之后 有概率再攻击一次
function ArmyMiscSpell:Check_AttackOneMore(warrior)
if warrior == self.army.sorter.popArray[1] or warrior == self.army.sorter.popArray[2] then
		local rate = warrior.buff_speed > 1 and 0.25 or 0.35
		if self.battleRandom:Random(rate) then

			local target = warrior.army.targetArmy:GetRandomTarget()
			local damage = warrior:GetDamageData(target) * self.effectData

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

--50397449	士兵数最多的4个兵 受攻击时 有概率减伤
function ArmyMiscSpell:Check_FourSubDamage(warrior)
	local result = 0
	if warrior == self.army.sorter.popArray[1] or warrior == self.army.sorter.popArray[2] or warrior == self.army.sorter.popArray[3] or warrior == self.army.sorter.popArray[4] then
--[[		local rate = 0.25
		if self.battleRandom:Random(rate) then
			result = self.effectData

			self.battleManager.onHeroSpellExecute:Handle(self, warrior)
		end]]

		result = self.effectData

		self.battleManager.onHeroSpellExecute:Handle(self, warrior)
	end
	return result
end






