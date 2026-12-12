require 'battle/server/BattleEngine/BattleGlobal'

BattleResult = class()


function BattleResult:Initiate(winArmy)
	self.winArmyId = winArmy.id	
	
end
