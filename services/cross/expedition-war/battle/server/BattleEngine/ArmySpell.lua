require 'battle/server/BattleEngine/BattleGlobal'

ArmyTechSpell = class()
function ArmyTechSpell:ctor(army, effectGid)
	self.army = army
	self.targetArmy = army.targetArmy
	self.battleManager = army.battleManager
	self.effectGid = effectGid
	self.effectData = 0
end

function ArmyTechSpell:AddEffectData(addEffectData, addRate)
	self.effectData = self.effectData * (1 - addRate) + (0.1 * addEffectData / 1000) * addRate
end


local function CheckSubAttackForPopRate(army, value)
	local pop = army.population
	local targetPop = army.targetArmy.population

	if targetPop > 2 * pop then
		army.subEnemyAttackForPopGap = value
	else
		army.subEnemyAttackForPopGap = 0
	end

end
local EffectGid2Execute = {
	[50397440] = CheckSubAttackForPopRate,
}

function ArmyTechSpell:Update()
	if self.effectData > 0 then
		EffectGid2Execute[self.effectGid](self.army, self.effectData)
	end
end




