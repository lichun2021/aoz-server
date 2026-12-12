require 'battle/server/Global'
require 'battle/server/BattleEngine/Configs/BattleConfigManager'
require 'battle/server/BattleEngine/BattleHelper'

BattleDataHelper = {}


function BattleDataHelper.LoadFakeConfig()
	local warriorConfigs = {}
	
	--warrior pb config 
	for i = 1, 10 do
		local warriorPBConfig = {}
		
		warriorPBConfig.gid = 1003003 + i
		warriorPBConfig.attackCD = 1
		warriorPBConfig.wtype = WarriorType.Warrior
		warriorPBConfig.weaponSpeed = 12
		warriorPBConfig.attack = 80
		warriorPBConfig.attackRange = 12
		warriorPBConfig.moveSpeed = 5
		warriorPBConfig.hp = 3000
		
		local defaultSpell = {}
		defaultSpell.gid = 1000
		defaultSpell.odd = 0.2
		defaultSpell.data = 0.2
		
		local passiveSpell_1 = {}
		passiveSpell_1.gid = 1000
		passiveSpell_1.effectGid = 50397214
		passiveSpell_1.data = 0.2
		
		local passiveSpell_2 = {}
		passiveSpell_2.gid = 1000
		passiveSpell_2.effectGid = 50397214
		passiveSpell_2.data = 0.2
		
	    --default spell type , passive spell type
	    warriorPBConfig.defaultSpellConfig = defaultSpell
	    warriorPBConfig.passiveSpellConfigs = List.new()
		warriorPBConfig.passiveSpellConfigs:Add(passiveSpell_1)
		warriorPBConfig.passiveSpellConfigs:Add(passiveSpell_2)
		
		warriorConfigs[warriorPBConfig.gid] = warriorPBConfig
	end

	
	BattleDataHelper.LoadPBConfig(warriorConfigs)
end 



function BattleDataHelper.LoadPBConfig(warriorPBConfigs)
	local result = {}

	for _, warriorPBConf in pairs(warriorPBConfigs) do
		local gid = warriorPBConf.gid
		
		--warrior conf
		local warriorConf = WarriorEngineConfig.new()
		warriorConf.gid = warriorPBConf.gid
		warriorConf.wtype = warriorPBConf.wtype

		warriorConf.hp = warriorPBConf.hp		
		warriorConf.weaponSpeed = warriorPBConf.weaponSpeed * 250
		warriorConf.attack = warriorPBConf.attack
		warriorConf.attackRange = (RandomBoolean() and 20 or 8) * 100
		warriorConf.moveSpeed = warriorPBConf.moveSpeed * 100
		
		warriorConf.totalFrame = math.floor(1 / BattleHelper.FixedFrameTime);
		warriorConf.doFrame = math.floor(0.4 / BattleHelper.FixedFrameTime);
		
		warriorConf:SetSpellData(warriorPBConf.passiveSpells)
	
		result[gid] = warriorConf
	end

	BattleConfigManager.Initiate(0, result)
end


function BattleDataHelper.ConvertToBattleSnap(battleData)
	local result = BattleSnap.new()
	
	result.randomCount = battleData.rand_c
	result.randomSeed = battleData.rand_s
	result.randomLastValue = battleData.rand_lval
	result.frameCount = battleData.frame_c
	
	result.itemId = battleData.item_id;
	result.timeNotCounted = battleData.time_nc;
	result.startTime = battleData.start_t
	
	result.armies = List.new()
	
	for key, value in ipairs(battleData.armies) do
		result.armies:Add(BattleDataHelper.ConvertToArmySnap(value))
	end
	
	return result	

end

function BattleDataHelper.ConvertToBattleData(battleSnap)
	local result = {}
	result.rand_c = battleSnap.randomCount
	result.rand_s = battleSnap.randomSeed
	result.rand_lval = battleSnap.randomLastValue
	result.frame_c = battleSnap.frameCount
	
	result.item_id= battleSnap.itemId ;
	result.time_nc = battleSnap.timeNotCounted;
	
	result.armies = {}
	for j = 1, battleSnap.armies:Count() do
		local armySnap = battleSnap.armies:Get(j)
		table.insert(result.armies, BattleDataHelper.ConvertToArmyData(armySnap))
	end
	return result;
end
function BattleDataHelper.ConvertToArmySnap(armyData)
	local result = ArmySnap.new()
	
	result.id = armyData.id
	result.sourceId = armyData.source
	result.state = armyData.stat
	
	result.warriorSnaps = List.new()	
	for key, value in ipairs(armyData.warrs) do
		result.warriorSnaps:Add(BattleDataHelper.ConvertToWarriorSnap(value))
	end
	return result
end 

function BattleDataHelper.ConvertToArmyData(armySnap)
	local result = {}
	result.id = armySnap.id
	result.source = armySnap.sourceId
	result.stat = armySnap.state
	result.warrs = {}
	for j = 1, armySnap.warriorSnaps:Count() do
		local warriorSnap = armySnap.warriorSnaps:Get(j)
		table.insert(result.warrs, BattleDataHelper.ConvertToWarriorData(warriorSnap))
	end
	return result
end


function BattleDataHelper.ConvertToWarriorSnap(warriorPB)
	local result = WarriorSnap.new()
	
	result.id = warriorPB.id
	result.gid = warriorPB.gid
	result.level = warriorPB.lv
    result.count = warriorPB.c
    result.sourceId = warriorPB.source
	result.state = warriorPB.state
    result.currentStateIndex = warriorPB.c_stat
	result.x = warriorPB.x
	result.y = warriorPB.y
    result.hp = warriorPB.hp
	result.attack = warriorPB.att
	result.attackRange = warriorPB.atk_r	
    result.defaultSpeed = warriorPB.def_s
    result.traceSpeed = warriorPB.tra_s    
	result.angleSin = warriorPB.ang_s
	result.angleCos = warriorPB.ang_c
    result.distanceY = warriorPB.dis_y
    result.distanceX = warriorPB.dis_x		
    result.attacked = warriorPB.is_atkd
    result.moveTargetId = warriorPB.mov_t
    result.attackTargetId = warriorPB.atk_t
	return result
end 

function BattleDataHelper.ConvertToWarriorData(warriorSnap)
	local result = {}
	result.id = warriorSnap.id
	result.gid = warriorSnap.gid
	result.lv = warriorSnap.level
	result.c = warriorSnap.count
	result.source = warriorSnap.sourceId
	result.state = warriorSnap.state
	result.c_stat = warriorSnap.currentStateIndex
	result.x = warriorSnap.x
	result.y = warriorSnap.y
	result.hp = warriorSnap.hp
	result.att = warriorSnap.attack
	result.atk_r = warriorSnap.attackRange
	result.def_s = warriorSnap.defaultSpeed
	result.tra_s = warriorSnap.traceSpeed
	result.ang_s = warriorSnap.angleSin
	result.ang_c = warriorSnap.angleCos
	result.dis_y = warriorSnap.distanceY
	result.dis_x = warriorSnap.distanceX
	result.is_atkd = warriorSnap.attacked
	result.mov_t = warriorSnap.moveTargetId
	result.atk_t = warriorSnap.attackTargetId
	return result
end

function BattleDataHelper.AddMarchArmyData(marchArmyData, battleManager)
	local sourceId = marchArmyData.asid
	local army = BattleHelper.FindArmyBySourceId(sourceId, battleManager)
	
	if not army then 
		army = battleManager:AddArmy()
		army.sourceId = sourceId
		army:Fight()
	end
	
	--tech data 	
	for key, value in ipairs(marchArmyData.warrs) do
		local marchData = value
		
		local warriorSnap = WarriorSnap.new()
		warriorSnap.id = army.battleManager:AllocateItemId()
		warriorSnap.gid = marchData.gid
		warriorSnap.level = marchData.lv
		warriorSnap.count = marchData.c
		warriorSnap.x = marchData.x
		warriorSnap.y = marchData.y
		warriorSnap.sourceId = marchData.sid
		warriorSnap.techData = marchArmyData.tech
		
		army:AddWarriorSnap(warriorSnap)
	end
end
   
