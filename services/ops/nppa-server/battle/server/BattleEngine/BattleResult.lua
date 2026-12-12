require 'battle/server/Global'

BattleResult = class()


function BattleResult:Initiate(winArmy)
	self.winArmyId = winArmy.id	
	
end
