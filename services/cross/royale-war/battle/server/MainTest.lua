require "battle/server/BattleEngine/BattleManager"
require "battle/server/BattleEngine/BattleHelper"
require "battle/server/BattleEngine/BattleDataHelper"
require "battle/server/BattleEngine/Client/RandomHelper"

local battleManager = BattleManager.new(1, 1, 30, 30, 0, 0, 0, 0)
function AddWarriors(inBattleType, isLeft)
	if battleManager.armies:Count() == 0 then
		battleManager:AddArmy()
		battleManager:AddArmy()
	end
	
	local army = (isLeft and battleManager.armies:Get(1)) or battleManager.armies:Get(2)
	local warriorType = BattleHelper.WarriorType.ElfArcher + RandomHelper.RandomInt(3)
	local warriorData = BattleHelper.CreateWarriorDataByInBattleType(inBattleType, warriorType, battleManager);
	
	army:AddWarriorSnap(warriorData)
end

BattleDataHelper.LoadConfig()
battleManager:PrepareFight()

AddWarriors(BattleHelper.MoveInBattleType.LeftMiddle, true);

AddWarriors(BattleHelper.MoveInBattleType.LeftMiddle, true);

AddWarriors(BattleHelper.MoveInBattleType.LeftMiddle, true);

AddWarriors(BattleHelper.MoveInBattleType.LeftMiddle, true);

AddWarriors(BattleHelper.MoveInBattleType.LeftMiddle, true);

AddWarriors(BattleHelper.MoveInBattleType.LeftMiddle, true);
AddWarriors(BattleHelper.MoveInBattleType.RightMiddle, false);

AddWarriors(BattleHelper.MoveInBattleType.RightMiddle, false);

AddWarriors(BattleHelper.MoveInBattleType.RightMiddle, false);

AddWarriors(BattleHelper.MoveInBattleType.RightMiddle, false);

AddWarriors(BattleHelper.MoveInBattleType.RightMiddle, false);

AddWarriors(BattleHelper.MoveInBattleType.RightMiddle, false);

print (os.clock())

battleManager:Fight();

repeat
	battleManager:Update(0.02)	
until battleManager:IsFinished()

print (os.clock())
print "over!"