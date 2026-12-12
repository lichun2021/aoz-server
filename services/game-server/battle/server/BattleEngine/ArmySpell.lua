require 'battle/server/BattleEngine/BattleGlobal'


--50397440  敌方人口2倍时 减攻击
--50397448  前20秒 增加自己对敌人除了泰坦外伤害
--50397450  前20秒 增加己方攻击力

local Gid2SubRate = {
	[50397440] = 0.1,
	[50397448] = 0.2,
}


ArmyTechSpell = class()
function ArmyTechSpell:ctor(army, effectGid)
	self.army = army
	self.targetArmy = army.targetArmy
	self.battleManager = army.battleManager
	self.effectGid = effectGid
	self.effectData = 0

	if self.effectGid == 50397448 or self.effectGid == 50397450 then
		self.cd = 20 * BattleHelper.FPS
	end

	self.subRate = Gid2SubRate[self.effectGid] or 1
end

function ArmyTechSpell:AddEffectData(addEffectData, addRate)
	self.effectData = self.effectData * (1 - addRate) + (self.subRate * addEffectData / 1000) * addRate
end


--敌方人口2倍时 减攻击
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

--前20秒 增加自己对敌人除了泰坦外伤害
local function Update_50397448(spell)
	local army = spell.army
	local effectData = spell.effectData

	spell.cd = spell.cd - 1
	if spell.cd <= 0 then
		return true
	else
		army.addDamageToForNT = army.addDamageToForNT + effectData
	end
end


--前20秒 增加己方攻击力
local function Update_50397450(spell)
	local army = spell.army
	local effectData = spell.effectData

	spell.cd = spell.cd - 1
	if spell.cd <= 0 then
		return true
	else
		army.single_addAttackRate = army.single_addAttackRate + effectData
	end
end

local UpdateFunctions =
{
	[50397440] = Update_50397440,
	[50397448] = Update_50397448,
	[50397450] = Update_50397450,
}

function ArmyTechSpell:Update()
	return UpdateFunctions[self.effectGid](self)
end




