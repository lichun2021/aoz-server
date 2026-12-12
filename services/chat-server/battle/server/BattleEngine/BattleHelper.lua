require 'battle/server/Global'
require 'battle/server/BattleEngine/Snap'

BattleHelper = {}

BattleHelper.FPS = 50
BattleHelper.FixedFrameTime = 1 / BattleHelper.FPS
BattleHelper.PrepareCount = 3 * BattleHelper.FPS

BattleHelper.RowCount = 24
BattleHelper.ColumnCount = 20
BattleHelper.MaxWarriorSize = BattleHelper.ColumnCount / 6 - 0.1

--Path issue 
BattleHelper.GridToPathScale = 4
function BattleHelper.EngineToPath(value)
	local speed = math.round(value * BattleHelper.GridToPathScale)
	if speed < 1 then 
		speed = 1
	end
    return speed
end

function BattleHelper.PathToEngine(value)
    return value / BattleHelper.GridToPathScale
end 

function BattleHelper.GetDistance(x1, y1, x2, y2)
	return math.abs(x1 - x2) + math.abs(x2, y2)
end

--TestCode 
local attackIndex = 1
local defenceIndex = 1

local TestGids = 
{
33620010, 33619991,

33619997, 33620024,

33620010, 33620013,

33620014, 33619982,

33685506, 33620006,

33620008, 33620009,

33620025, 33620050,

33620056, 33620068,

33620062, 
}

local WarriorXPosition = 
{
    math.round(BattleHelper.ColumnCount * 0.6), 
	math.round(BattleHelper.ColumnCount * 0.4), 
	math.round(BattleHelper.ColumnCount * 0.2), 
	math.round(BattleHelper.ColumnCount * 0.8),
}

local WarriorYPosition = 
{
    math.round(BattleHelper.ColumnCount * 0.6), 
	math.round(BattleHelper.ColumnCount * 0.4), 
	math.round(BattleHelper.ColumnCount * 0.2), 
	math.round(BattleHelper.ColumnCount * 0.8),
}

function BattleHelper.CreateWarriorDataByInBattleType(isAttack, battleManager, warriorDatas)
    local x = math.random(BattleHelper.ColumnCount / 4 , BattleHelper.ColumnCount * 3 / 4) 
	local y = isAttack and 2 or BattleHelper.RowCount - 1
	
	if isAttack then 
		attackIndex = attackIndex + 1
		if attackIndex > #TestGids then 
			attackIndex = 1
		end
	else  
		defenceIndex = defenceIndex + 1
		if defenceIndex > #TestGids then 
			defenceIndex = 1
		end
	end 
	return BattleHelper.CreateWarriorSnap(x, y, isAttack and attackIndex or defenceIndex, battleManager, warriorDatas)
end


function BattleHelper.CreateWarriorSnap(x, y, index, battleManager, warriorDatas)
	result = WarriorSnap.new()	
	
	local testGid = TestGids[index]
	local unitSnaps = {}
	if warriorDatas then
		for i = 1, warriorDatas[1] do
			local unitSnap = UnitSnap.new()		--同一个用户的 同一个外观的士兵群
			unitSnap.sourceId = 100 + i
			unitSnap.typeUnits = warriorDatas[2]
			table.insert(unitSnaps, unitSnap)
		end
	else
		for i = 1, 5 do 
			local unitSnap = UnitSnap.new()		--同一个用户的 同一个外观的士兵群
			unitSnap.sourceId = 100 + i
			unitSnap.typeUnits = {}
			for j = 1, 4 do 
				table.insert(unitSnap.typeUnits, {gid = testGid, count = 40000})
			end
			table.insert(unitSnaps,unitSnap)
		end
	end
	
	result:Initiate(x, y, unitSnaps)
	
	return result
end

function BattleHelper.LoadBattleData(name)
	local file = io.open(Application.persistentDataPath .. "/" .. name, 'rb')
	local content = file:read("*all")
	file:close()
	local base64 = require 'battle/server/base64'
	content = base64:dec(content)
	
	local MP = require 'battle/server/MessagePack'
	return MP.unpack(content)
end
