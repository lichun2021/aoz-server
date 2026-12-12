require 'battle/server/BattleEngine/BattleGlobal'

ArmyMiscSpell = class()

ArmyMiscSpell.GidArray = {
	[50397347] = true,			--己方士兵$0%概率强力打击，打出1.5倍伤害
	[50397348] = true,			--技能使用后$0时间内，战斗开始己方近程士兵获得护盾，可承受士兵生命值*$0%伤害值
	[50462842] = true,			--作为进攻方时 召唤空军攻击全体敌人，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
	[50462844] = true,			--作为进攻方时 向敌方阵地投射3组磁暴炸弹，攻击力为己方存活士兵单位数*$0，并有35%概率使目标哑火2秒，冷却时间$1秒
	[50462843] = true,			--作为进攻方时 火箭弹打击敌方单位数最多的兵种，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
	[50397431] = true,			--单位数最多的2个兵种，普攻后有35%几率再次攻击，对随机目标造成$0%伤害,

	[50397440] = true,			--敌方人口2倍时 减攻击
	[50397448] = true,			--前20秒 增加自己对敌人除了泰坦外伤害
	[50397449] = true,			--士兵数最多的4个兵 受攻击时 有概率减伤
	[50397450] = true,			--前20秒 增加己方攻击力

	[50397451] = true,           --前10秒  战斗开始己方人口最多的2个中远程士兵获得护盾，可承受士兵攻击值*$0%伤害值

	[50397452] = true,			--有概率触发 目标收到持续伤害
	[50397453] = true,			--降低目标伤害
	[50397454] = true,			--受到伤害增加
	[50397455] = true,			--触发概率增加
	[50397456] = true,			--近程存活时，除前排受伤-10%,前排受伤+5%

	[50397457] = true,			--攻击有护盾的单位时，伤害增加$0

	[50462916] = true,			--我方兵种攻击值额外提升
	[50397458] = true,			--中后排兵种攻击时，20%几率造成$0伤害

	[50462920] = true,			--我方血量随战机数量增加

	[50397468] = true,			--战斗开始，泰坦、战机获得能量屏障，可抵挡$0生命的伤害，屏障持续10秒
	[50397469] = true,			--战前对敌军阵地进行轰炸，战斗前20s敌军全兵种攻击降低$0

	[50397493] = true,			--熊猫投射电磁脉冲弹，战斗前20s敌军全兵种生命和防御降低 N%
	[50397494] = true,			--单位数最高的2个兵种，攻击后有25%概率使目标陷入燃烧状态2秒，每秒30%燃烧伤害

	[50397495] = true,			--突破技能伤害+X%，且特效更换为黄金炸弹
	[50397498] = true,			--磁流体护盾效果值+X%

	[50397497] = true,			--造成伤害提高+X%

	[50462929] = true,			--作为进攻方时 向敌方阵地投射2个陷阱，攻击力为己方存活士兵单位数*$0，并有40%概率使目标哑火2秒，冷却时间$1秒
}

local HeroSpellEffect2Gid = {
	[50397347] = 100859975,
	[50397348] = 100859981,
	[50462842] = 100859982,
	[50462844] = 100859984,
	[50462843] = 100859986,
	[50397431] = 100859990,

	[50397449] = 100860000,
	[50397458] = 100860004,

	[50397494] = 100860006,

	[50462929] = 100860007,
}

local HeroSpellFirstCD = {
	[50462929] = 7,
}

local Gid2SubRate = {
	[50397440] = 0.1,
	[50397448] = 0.2,
	[50397450] = 0.1,
	[50397451] = 0.2,
	[50462916] = 0.35,
	[50462920] = 0.35,
	[50397469] = 0.1,
	[50397493] = 0.1
}

local Gid2CD = {
	[50397448] = 20,
	[50397450] = 20,
	[50397451] = 10,
	[50397468] = 10,
	[50397469] = 20,
	[50397493] = 20,
}

local Gid2Div = {
	[50462842] = 1,
	[50462844] = 1,
	[50462843] = 1,
	[50462916] = 1,
	[50462920] = 1,
	[50462929] = 1,
}

local Gid2OneTime = {
	[50397348] = true,
	[50397448] = true,
	[50397450] = true,
	[50397451] = true,
	[50397468] = true,
	[50397469] = true,
	[50397493] = true,
}

local Gid2NotUpdate = {
	50397431,			--单位数最多的2个兵种，普攻后有35%几率再次攻击，对随机目标造成$0%伤害,
	50397449,			--士兵数最多的4个兵 受攻击时 有概率减伤

	50397452,			--单位数最多的中后排 有概率触发 目标收到持续伤害
	50397453,			--50397452附加
	50397454,			--50397452附加
	50397455,			--50397452附加
}

local Gid2RegistArmy = {
	[50397452] = true,
	[50397456] = true,
	[50397457] = true,
	[50462916] = true,
	[50397458] = true,
	[50462920] = true,
	[50397494] = true,
}

local Gid2PlusSpell = {
	[50397495] = 50462842,
	[50397498] = 50397348,
}


local Rate_50397449 = 0.25

--50397452	士兵数最多的2个中后排 攻击时有概率
local Duration_50397452 = 4
local Rate_50397452 = 0.25
local Rate_50397456 = 0.3

local Gid2EffectData = {
	[50397455] = Rate_50397452,
	[50397458] = 1,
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
	[50462929] =function(battleManger, army)
		return battleManger.isMine or (battleManger.isPvp and army == battleManger.attackArmy)
	end,

	[50397440] = function(battleManger, army)
		return battleManger.isPvp
	end,

	[50397448] = function(battleManger, army)
		return battleManger.isPvp
	end,

	[50397493] = function(battleManger, army)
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

function ArmyMiscSpell.IsUpdateAble(gid)
	return not Gid2NotUpdate[gid]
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
	elseif Gid2RegistArmy[effectGid] then
		army["miscSpell_"..effectGid] = self
	elseif Gid2PlusSpell[effectGid] then
		self.targetSpell = army.miscSpells and army.miscSpells[Gid2PlusSpell[effectGid]]
		if self.targetSpell then
			self.targetSpell.plusSpell = self
		end
	end

	--effect data
	self.effectData = Gid2EffectData[self.effectGid] or 0

	--if is hero spell
	if HeroSpellEffect2Gid[self.effectGid] then
		self.config = BattleConfigManager.GetHeroSpellConfig(HeroSpellEffect2Gid[self.effectGid])
		self.gid = self.config.gid
		self.totalCD = self.config.battleCD * BattleHelper.FPS
		self.cd = 0
		self.firstCD = HeroSpellFirstCD[self.effectGid] and HeroSpellFirstCD[self.effectGid] * BattleHelper.FPS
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
	self:ResetRandomData()
end

function ArmyMiscSpell:ResetRandomData()
	self.random_attackCount = 0		--累计攻击次数
	self.random_rateExecuteCount = 0		--理论触发次数
	self.random_totalExecuteCount = 0		--累计触发次数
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
		local plusEffectData = 0
		spell.plusSpell = army.miscSpells and army.miscSpells[50397495]
		if spell.plusSpell then
			spell.plusSpell.targetSpell = spell
			plusEffectData = spell.plusSpell.effectData
		end

		local targetArmy = spell.targetArmy
		local effectData = spell.effectData

		local dmg = army.population * (effectData + plusEffectData)
		local count = math.min(6, #targetArmy.warriors)
		for i = 1, count do
			local target = targetArmy.warriors[i]
			table.insert(target.damageData, {damage = dmg, delay = 2 * BattleHelper.FPS, heroSpell = spell, type = DamageType.HeroSpell})
		end

		spell.battleManager.onHeroSpellExecute:Handle(spell, plusEffectData > 0)

		spell.cd = 0
	end
end

--50462844  向敌方阵地投射3组磁暴炸弹，攻击力为己方存活士兵单位数*$0，并有35%概率使目标哑火2秒，冷却时间$1秒
local function Update_50462844(spell)
	spell.cd = spell.cd + 1
	if spell.cd >= spell.totalCD then
		spell.misfireRate = 0.35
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

--50462929	作为进攻方时 向敌方阵地投射2个陷阱，攻击力为己方存活士兵单位数*$0，并有40%概率使目标哑火2秒，冷却时间$1秒
local function Update_50462929(spell)
	spell.cd = spell.cd + 1
	if spell.cd >= spell.firstCD then
		spell.misfireRate = (16 + spell.effectData / 4) / 100
		local dmg = spell.army.population * spell.effectData
		if #spell.targetArmy.warriors > 2 then
			local randomIndex = spell.battleRandom:RandomInt(#spell.targetArmy.warriors)
			for i = 1, 2 do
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
		if spell.firstCD < spell.totalCD then
			spell.firstCD = spell.totalCD
		end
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

	spell.plusEffectData = 0
	spell.plusSpell = spell.army.miscSpells and spell.army.miscSpells[50397498]
	if spell.plusSpell then
		spell.plusSpell.targetSpell = spell
		spell.plusEffectData = spell.plusSpell.effectData
	end

	for _, warrior in ipairs(nearWarriors) do
		local addShield = (wType2Pop[warrior.wtype] / warrior.config.population) * warrior.singleHp * (spell.effectData + spell.plusEffectData)
		--logYellow("add shield : " .. warrior.wtype .. " , " .. addShield)
		warrior.shield = addShield
		warrior.onBuffAdd:Handle(BuffEffectGid.AddShield, spell.plusEffectData > 0)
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

--50397468 战斗开始，泰坦、战机获得能量屏障，可抵挡$0生命的伤害，屏障持续10秒
local function Start_50397468(spell)
	spell.target2Shields = {}
	for _, warrior in ipairs(spell.army.warriors) do
		if DWarriorType.IsTitanOrWP(warrior.wtype) then
			local addShield = warrior.totalHp * spell.effectData
			warrior.shield = addShield
			warrior.onBuffAdd:Handle(BuffEffectGid.AddShield)
			spell.target2Shields[warrior] = addShield
		end
	end
end

local function End_50397468(spell)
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

local function Update_50397468(spell)
	if not spell.executed then
		spell.executed = true
		Start_50397468(spell)
	else
		spell.cd = spell.cd + 1
		if spell.cd >= spell.totalCD then
			End_50397468(spell)
			return true
		end
	end
end

--50397469  战前对敌军阵地进行轰炸，战斗前20s敌军全兵种攻击降低$0
local function Update_50397469(spell)
	local army = spell.targetArmy
	local effectData = spell.effectData > 0 and -spell.effectData or spell.effectData

	spell.cd = spell.cd + 1
	if spell.cd >= spell.totalCD then
		spell.army.miscSpellsDone[spell.effectGid] = true
		return true
	else
		--for client
		--if not spell.executed then
			--spell.executed = true
			--spell.battleManager.onMiscSpell_Execute:Handle(spell)
		--end
		--for client end
		army.addAttackRate2Type:Update_NoTitan(effectData)
	end
end

--region 50397493 熊猫投射电磁脉冲弹，战斗前20s敌军全兵种生命和防御降低 N%
local function Start_50397493(spell)
	local rate = 1
	if spell.targetArmy.userCount > 1 then
		local n = spell.targetArmy.population / spell.army.population
		if n > 2 and n <= 5 then
			rate = 0.8
		elseif n > 5 and n <= 8 then
			rate = 0.65
		elseif n > 8 then
			rate = 0.5
		else
			rate = 1
		end
	end

	local effectGidArray = {
		BuffEffectGid.HpUp,
		BuffEffectGid.DefenceUp,
	}

	local effectDataArray = {
		[BuffEffectGid.HpUp] = -spell.effectData * rate,
		[BuffEffectGid.DefenceUp] = -spell.effectData * rate,
	}

	for _, warrior in ipairs(spell.targetArmy.warriors) do
		if not DWarriorType.IsTitanOrWP(warrior.wtype) then
			warrior.buffManager:RemoveBuffMix(ArmyMiscSpell_50397493_BuffGid)
			warrior.buffManager:AddBuffMix(ArmyMiscSpell_50397493_BuffGid, effectGidArray, effectDataArray, spell.totalCD - spell.cd, nil, true)
		end
	end

	--for client
	--if not spell.preEffectData then
		--spell.battleManager.onHeroSpellExecute:Handle(spell)
	--end
	--for client end

	spell.prePlayerCount = spell.targetArmy.userCount
	spell.preEffectData = spell.effectData
end

local check_duration_50397493 = 2 * BattleHelper.FPS
local function Update_50397493(spell)
	spell.cd = spell.cd + 1
	if spell.cd < spell.totalCD then
		if not spell.checkCD then
			spell.checkCD = 0
		end
		spell.checkCD = spell.checkCD + 1

		if spell.checkCD >= check_duration_50397493 then
			spell.checkCD = 0
			if not spell.prePlayerCount then
				spell.prePlayerCount = spell.targetArmy.userCount
			end
			if spell.prePlayerCount ~= spell.targetArmy.userCount then
				spell.executed = false
			end
		end

		if not spell.preEffectData or spell.preEffectData ~= spell.effectData then
			spell.executed = false
		end
		if not spell.executed then
			spell.executed = true
			Start_50397493(spell)
		end
	else
		spell.army.miscSpellsDone[spell.effectGid] = true
		return true
	end
end
--endregion

--region 50397497 造成伤害提高+X%
local function Start_50397497(spell)
	spell.army.damageToRate = spell.army.damageToRate + spell.effectData
end

local function Update_50397497(spell)
	if not spell.executed then
		spell.executed = true
		Start_50397497(spell)
	end
end
--endregion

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
	[50397468] = Update_50397468,
	[50397469] = Update_50397469,

	[50397493] = Update_50397493,
	[50397497] = Update_50397497,

	[50462929] = Update_50462929,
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
		if self.battleRandom:SpellRandom(rate, self) then
			local factor = 1.6
			if warrior.battleRow == SoldierRow.Middle then
				factor = 2.3
			end
			local target = warrior.army:GetAttRangeRandom(warrior, factor)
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
		local rate = Rate_50397449

		if warrior.battleRow == SoldierRow.Front then
			local nearPopRate = self.army.sorter.row2Pop[SoldierRow.Front] / self.army.population
			if nearPopRate > 0.5 then
				if nearPopRate <= 0.8 then
					rate = rate * 0.8
				else
					rate = rate * 0.6
				end
			end
		end
		if self.battleRandom:SpellRandom(rate, self) then
			result = self.effectData
			self.battleManager.onHeroSpellExecute:Handle(self, warrior)
		end
	end
	return result
end

--50397452	士兵数最多的2个中后排 攻击时有概率
function ArmyMiscSpell:Check_50397452(warrior, target)
	if warrior.battleRow ~= SoldierRow.Middle and warrior.battleRow ~= SoldierRow.Back then
		return
	end

	local index = table.indexOf(self.army.sorter.popArray, warrior)

	local count = 2
	for i = 1, index-1 do
		local row = self.army.sorter.popArray[i].battleRow
		if row == SoldierRow.Middle or row == SoldierRow.Back then
			count = count - 1
			if count <= 0 then
				break
			end
		end
	end

	if count <= 0 then
		return
	end

	local rate = self.army.miscSpells[50397455] and self.army.miscSpells[50397455].effectData + Rate_50397452 or Rate_50397452

	if warrior.wtype == DWarriorType.Moto or warrior.wtype == DWarriorType.GunMan then
		rate = rate * 0.6
	end

	if self.battleRandom:SpellRandom(rate, self) then
		return function()
			local effectGidArray = {
				BuffEffectGid.Damage,
				BuffEffectGid.DamageReduce,
				BuffEffectGid.DamagedAdd,
			}

			local effectDataArray = {
				[BuffEffectGid.Damage] = self.effectData,
				[BuffEffectGid.DamageReduce] = self.army.miscSpells[50397453] and self.army.miscSpells[50397453].effectData or 0,
				[BuffEffectGid.DamagedAdd] = self.army.miscSpells[50397454] and self.army.miscSpells[50397454].effectData or 0,
			}

			target.buffManager:AddBuffMix(ArmyMiscSpell_50397452_BuffGid, effectGidArray, effectDataArray, Duration_50397452 * BattleHelper.FPS, warrior, true)
		end
	end

end

--50397456	近程外兵种受伤降低，近程受伤增加
function ArmyMiscSpell:Check_50397456(warrior)
	if warrior.army.sorter.row2Pop[SoldierRow.Front] > 0 then
		if warrior.battleRow == SoldierRow.Front then
			return -self.effectData * Rate_50397456
		else
			return self.effectData
		end
	end
	return 0
end

--50397457 有护盾的目标 伤害值增加
function ArmyMiscSpell:Check_50397457(warrior)
	return (warrior.shield > 0 or warrior.overlayShield > 0) and self.effectData or 0
end

--50462916	我方兵种攻击值额外提升
function ArmyMiscSpell:Check_50462916(warrior, config)
	local rate = 1
	if warrior.wtype == DWarriorType.BioTech then
		rate = 1.8
	elseif warrior.battleRow == SoldierRow.Front then
		rate = 0.5
	elseif warrior.battleRow == SoldierRow.Middle then
		rate = 1
	elseif warrior.battleRow == SoldierRow.Back then
		rate = 1.15
	end
	local globalConf = BattleConfigManager.GetGlobalConfig()
	local value = globalConf and globalConf.attackAmountRate or 1

	return MathMin(self.effectData * rate * config.population, config.attack * value)
end

--50397458	中后排兵种攻击时，20%几率造成$0伤害
function ArmyMiscSpell:Check_50397458(warrior)
	if warrior.battleRow == SoldierRow.Middle or warrior.battleRow == SoldierRow.Back then
		return self.battleRandom:SpellRandom(0.18, self)
	end
end

function ArmyMiscSpell:Execute_50397458(warrior)
	return self.effectData
end

function ArmyMiscSpell:Check_50462920(warrior, config)
	local rate = 1
	if warrior.wtype == DWarriorType.BioTech then
		rate = 1.86
	elseif warrior.battleRow == SoldierRow.Front then
		rate = 1.36
	elseif warrior.battleRow == SoldierRow.Middle then
		rate = 1
	elseif warrior.battleRow == SoldierRow.Back then
		rate = 0.74
	end

	local globalConf = BattleConfigManager.GetGlobalConfig()

	local value = globalConf and globalConf.attackAmountRate or 1
	return MathMin(self.effectData * rate * config.population, config.hp * value)
end

--region 50397494	单位数最高的2个兵种，攻击后有25%概率使目标陷入燃烧状态2秒，每秒30%燃烧伤害
local Rate_50397494 = 0.3
local Duration_50397494 = 2
function ArmyMiscSpell:Check_50397494(warrior, target)
	local index = table.indexOf(self.army.sorter.popArray, warrior)

	if index > 2 then	--单位数最多的2个兵种
		return
	end
	local rate = Rate_50397494
	if warrior.wtype == DWarriorType.Moto or warrior.wtype == DWarriorType.GunMan then
		rate = rate * 0.6
	end

	if self.battleRandom:SpellRandom(rate, self) then
		--for client
		--self.battleManager.onHeroSpellExecute:Handle(self, { source = warrior, target = target })
		--for client end

		return function()
			local effectGidArray = {
				BuffEffectGid.Damage,
			}

			local effectDataArray = {
				[BuffEffectGid.Damage] = self.effectData,
			}

			target.buffManager:AddBuffMix(ArmyMiscSpell_50397494_BuffGid, effectGidArray, effectDataArray, Duration_50397494 * BattleHelper.FPS, warrior, true)
		end
	end

end
--endregion



