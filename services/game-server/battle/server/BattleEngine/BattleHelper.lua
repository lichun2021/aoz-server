BattleHelper = {}

BattleHelper.FPS = 50
BattleHelper.FixedFrameTime = 1 / BattleHelper.FPS
BattleHelper.PrepareCount = 3 * BattleHelper.FPS
BattleHelper.DefaultAttackCD = 2 

BattleHelper.RowCount = 32
BattleHelper.ColumnCount = 18
BattleHelper.RowCount_Half = BattleHelper.RowCount / 2
BattleHelper.ColumnCount_Half = BattleHelper.ColumnCount / 2

BattleHelper.CenterRowOffset = 2.5		--12  20
BattleHelper.RowOffset = 1.5	
BattleHelper.ColOffset = 1.5		
BattleHelper.ColOffsetSmall = 1.25

BattleHelper.SpellPosScale = 100

BattleHelper.EvadeCountLimitFactor = 1 / 3000
BattleHelper.AttackCriticalDamageRate = 1.5

--Path issue 
BattleHelper.GridToPathScale = 4

local rawPairs = pairs
local function defaultComp( op1, op2 )
	local type1 = type(op1)

	if type1 == "number" or type1 == "string" then
		return op1 < op2
	else -- 处理剩下的:  function, table, thread, userdata
		return tostring(op1) < tostring(op2)  -- tostring后比较字符串
	end
end

BattlePairs = function(tbl)
	local keys = {}
	for key, _ in rawPairs(tbl) do
		table.insert(keys, key)
	end

	table.sort(keys, defaultComp)

	local i = 0
	local iter = function ()
		i = i + 1
		if i <= #keys then
			local k = keys[i]
			return k, tbl[k]
		else
			return nil
		end
	end
	return iter
end


local pairs = BattlePairs

function BattleHelper.EngineToPath(value)
	local result = math.round(value * BattleHelper.GridToPathScale)
	if result < 1 then 
		result = 1
	end
    return result
end

function BattleHelper.PathToEngine(value)
    return value / BattleHelper.GridToPathScale
end

--[[
[0, 1] = 0
[1,1] = 1
[1, 0] = 2
[1. -1] = 3
[0, -1] = 4
[-1. -1] = 5
[-1, 0] = 6
[-1, 1] = 7
--]]


BattleHelper.WarriorColumnStart = 5

function BattleHelper.SortWarriors(warriors)
	local count = #warriors
	for i = 1, count do
		for j = 1, count - i do
			local data1 = warriors[j].config.battleRow * 1000 + warriors[j].config.wtype
			local data2 = warriors[j+1].config.battleRow * 1000 + warriors[j+1].config.wtype
			if data1 > data2 then
				warriors[j], warriors[j+1] = warriors[j+1], warriors[j]
			end
		end
	end
end 

function BattleHelper.ConvertWarriorListToRowTypes(warriors)
	local rowTypes = {}
	for _, warrior in ipairs(warriors) do
		local row = warrior.config.battleRow
		if row == 0 then
			row = 1
		end
		if not rowTypes[row] then 
			rowTypes[row] = {}
		end
		
		local wtype = warrior.config.wtype
		if not rowTypes[row][wtype] then 
			rowTypes[row][wtype] = {}
		end
		table.insert(rowTypes[row][wtype], warrior)
	end

	return rowTypes
end

local RowOffsetRate = {
	[4] = 0.5,
}
function BattleHelper.GetRowOffsetRate(rowType)
	return rowType and RowOffsetRate[rowType] or 1
end

function BattleHelper.PutTypeWarriorsInRow(typeWarriors, row, army, rowType, hasTailRow)
	local isAttack = army:IsAttackSide()

	local isTitan = rowType == SoldierRow.End
	local changeStartCol = false
	local count = GetKeyCountInTable(typeWarriors)

	if isTitan and count == 1 and hasTailRow then
		if typeWarriors[DWarriorType.Titan_Bison] then
			changeStartCol = true
		end
		count = 2
	end

	local offsetRate = isTitan and 2 or 1

	local startCol = BattleHelper.ColumnCount_Half - offsetRate * (count / 2 + (count - 1) * 0.25 - 0.5)
	local endCol = startCol + (BattleHelper.ColOffset * offsetRate) * (count - 1)
	local offset = BattleHelper.ColOffset * offsetRate
	
	if isAttack then 
		startCol, endCol = endCol, startCol
		offset = -offset
	end

	if rowType and rowType == SoldierRow.Front then		--boitech
		local types = {}
		for wType, _ in pairs(typeWarriors) do
			table.insert(types, wType)
		end

		local index = table.indexOf(types, DWarriorType.BioTech)
		if index ~= -1 then
			local middleIndex = math.floor((#types + 1) / 2)
			types[index], types[middleIndex] = types[middleIndex], types[index]
		end

		for _, wtype in ipairs(types) do
			local warriors = typeWarriors[wtype]
			for _,  warrior in ipairs(warriors) do
				warrior.x = startCol
				warrior.y = row
				army:AddWarriorData(warrior)
			end
			startCol = startCol + offset
		end
	else
		local wTypes, hasBio = BattleHelper.GetBioTechCenter(typeWarriors)

		if hasBio and not army.battleManager.isPvp then
			offsetRate = 0.75
			startCol = BattleHelper.ColumnCount_Half - offsetRate * (count / 2 + (count - 1) * 0.25 - 0.5)
			endCol = startCol + (BattleHelper.ColOffset * offsetRate) * (count - 1)
			offset = BattleHelper.ColOffset * offsetRate

			if isAttack then
				startCol, endCol = endCol, startCol
				offset = -offset
			end
		end

		if changeStartCol then
			startCol = startCol + offset
		end
		for _, wtype in ipairs(wTypes) do
			local warriors = typeWarriors[wtype]
			for _,  warrior in ipairs(warriors) do
				warrior.x = startCol
				warrior.y = row
				army:AddWarriorData(warrior)
			end
			startCol = startCol + offset
		end
	end
end 

function BattleHelper.GetWarriorPositionInternal(warriors, army)
	local rowTypes = BattleHelper.ConvertWarriorListToRowTypes(warriors)
	local hasTailRow = rowTypes[SoldierRow.Tail]
	
	local isAttack = army:IsAttackSide()
	local startRow = isAttack and BattleHelper.RowCount / 2 - BattleHelper.CenterRowOffset or BattleHelper.RowCount / 2 + BattleHelper.CenterRowOffset
	local rowOffset = isAttack and -BattleHelper.RowOffset or BattleHelper.RowOffset
	
	--typeWarriors -- wtype warriors 
	for rowType, typeWarriors in pairs(rowTypes) do
		BattleHelper.PutTypeWarriorsInRow(typeWarriors, startRow, army, rowType, hasTailRow)
		startRow = startRow + rowOffset * BattleHelper.GetRowOffsetRate(rowType)
	end 
end 


function BattleHelper.GetWarriorsPositions(warriors, army)
	--if find in army, add now 
	for i = #warriors , 1, -1 do 
		local warrior = warriors[i]
		if army:FindWarriorByType(warrior.type) then 
			army:AddWarriorData(warrior)
			table.remove(warriors, i)
		end 
	end 
	
	if #warriors <= 0 then 
		return 
	end 
	
	BattleHelper.SortWarriors(warriors)
	
	if #army.warriors == 0 then 
		BattleHelper.GetWarriorPositionInternal(warriors, army)
	else 	
		BattleHelper.GetWarriorPositionForBattleEarly(warriors, army)
--[[		if army.battleManager.frameCount <= BattleHelper.PrepareCount + BattleHelper.FPS * 5 then 
			BattleHelper.GetWarriorPositionForBattleEarly(warriors, army)
		else 
			BattleHelper.GetWarriorPositionForBattleDefault(warriors, army)
		end --]]
	end 
end 

function BattleHelper.GetWarriorPositionForBattleEarly(addWarriors, army)
	local rowTypes = BattleHelper.ConvertWarriorListToRowTypes(addWarriors)
	
	local isAttack = army:IsAttackSide()
	
	local row2LRT = {}
	local frontRow = nil
	local isFrontWarrior = true
	if #army.warriors > 0 then 
		for _, warrior in ipairs(army.warriors) do 
			local row = warrior.config.battleRow
			if not row2LRT[row] then 
				row2LRT[row] = {}
			end

			local data = row2LRT[row]
			
			if not data.left or warrior.x < data.left then 
				data.left = warrior.x 
			end
 
			if not data.right or warrior.x > data.right then 
				data.right = warrior.x 
			end 

			if isAttack then 
				if not data.row or warrior.y > data.row then 
					data.row = warrior.y 
				end
				
				if not frontRow or warrior.y > frontRow then 
					frontRow = warrior.y
					isFrontWarrior = warrior.config.battleRow == 1
				end 
			else 
				if not data.row or warrior.y < data.row then 
					data.row = warrior.y 
				end
				
				if not frontRow or warrior.y < frontRow then 
					frontRow = warrior.y
					isFrontWarrior = warrior.config.battleRow == 1
				end
			end
		end
	end

	if not isFrontWarrior then
		row2LRT[1] = nil
	end

	for row, warriorTypes in pairs(rowTypes) do
		if row2LRT[row] then
			local data = row2LRT[row]
			local isLeft = isAttack
			local left = data.left
			local right = data.right

			local wTypes, hasBio  = BattleHelper.GetBioTechCenter(warriorTypes)

			for _, wType in ipairs(wTypes) do
				local warriors = warriorTypes[wType]
				for _, warrior in ipairs(warriors) do
					warrior.x = isLeft and left - BattleHelper.ColOffset or right + BattleHelper.ColOffset
					warrior.y = data.row
					army:AddWarriorData(warrior)
					table.removeItem(addWarriors, warrior)
				end
				if isLeft then
					left = left - BattleHelper.ColOffset
				else
					right = right + BattleHelper.ColOffset
				end
				isLeft = not isLeft
			end

		else
			if row == 1 then 		--近战特殊处理
				local startRow = frontRow
				if isAttack then
					startRow = startRow + BattleHelper.RowOffset
				else
					startRow = startRow - BattleHelper.RowOffset
				end

				for _, warriors in pairs(warriorTypes) do
					for _, warrior in ipairs(warriors) do
						table.removeItem(addWarriors, warrior)
					end
				end

				BattleHelper.PutTypeWarriorsInRow(warriorTypes, startRow, army)

			end
		end
	end 
	
	if #addWarriors > 0 then 
		BattleHelper.GetWarriorPositionForBattleDefault(addWarriors, army)
	end
end

function BattleHelper.GetBioTechCenter(warriorTypes)
	local result = {}
	local bioType = nil
	for wtype, _ in pairs(warriorTypes) do
		if wtype == DWarriorType.BioTech then
			bioType = wtype
		else
			table.insert(result, wtype)
		end
	end

	if bioType then
		table.insert(result, math.floor(#result / 2) + 1, bioType)
	end

	return result, bioType ~= nil
end

function BattleHelper.GetWarriorPositionForBattleDefault(warriors, army)
	local rowTypes = BattleHelper.ConvertWarriorListToRowTypes(warriors)
	
	local isAttack = army:IsAttackSide()
	
	local startRow, startWarrior, endRow, endWarrior
	local left, right 
	for _, warrior in ipairs(army.warriors) do 
		if isAttack then 
			if not startRow or warrior.y > startRow then 
				startRow = warrior.y 
				startWarrior = warrior
			end
			if not endRow or warrior.y < endRow then 
				endRow = warrior.y 
				endWarrior = warrior
			end
		else 
			if not startRow or warrior.y < startRow then 
				startRow = warrior.y 
				startWarrior = warrior
			end
			if not endRow or warrior.y > endRow then 
				endRow = warrior.y 
				endWarrior = warrior
			end
		end
	
		
		if not left or warrior.x < left then 
			left = warrior.x 
		end
		
		if not right or warrior.x > right then 
			right = warrior.x 
		end
	end
	
	local farWarriorTypes = rowTypes[3]		--远程特殊处理
	if farWarriorTypes then 
		if endWarrior.config.battleRow >= 3 then
			local leftCol, rightCol = BattleHelper.GetLeftRightByRow(endRow, army.warriors)
			leftCol = leftCol - BattleHelper.ColOffsetSmall
			rightCol = rightCol + BattleHelper.ColOffsetSmall

			local isLeft = BattleHelper.CheckAddToLeft(leftCol, rightCol)
			local row = isAttack and endRow + 0.25 or endRow - 0.25
			
			for wType, warriors in pairs(farWarriorTypes) do 		
				for _, warrior in ipairs(warriors) do 
					warrior.x = isLeft and leftCol or rightCol
					warrior.y = row
					army:AddWarriorData(warrior)
				end 
				if isLeft then 
					leftCol = leftCol - BattleHelper.ColOffsetSmall
				else 
					rightCol = rightCol + BattleHelper.ColOffsetSmall
				end
				isLeft = BattleHelper.CheckAddToLeft(leftCol, rightCol)
			end 
		else 
			local row = isAttack and endRow - 1.25 or endRow + 1.25
			BattleHelper.PutTypeWarriorsInRow(farWarriorTypes, row, army)
		end 
	end 
	
	rowTypes[3] = nil

	local endWarriorTypes = rowTypes[4]
	if endWarriorTypes then
		local row = isAttack and endRow - 1.25 or endRow + 1.25
		BattleHelper.PutTypeWarriorsInRow(endWarriorTypes, row, army)
	end
	rowTypes[4] = nil

	local tailWarriorTypes = rowTypes[5]
	if tailWarriorTypes then
		local row = isAttack and endRow - 1.75 or endRow + 1.75
		BattleHelper.PutTypeWarriorsInRow(tailWarriorTypes, row, army)
	end
	rowTypes[5] = nil

	-- 退后一点
	if isAttack then
		startRow = startRow - 0.5 * BattleHelper.RowOffset
	else
		startRow = startRow + 0.5 * BattleHelper.RowOffset
	end

	for row, warriorTypes in pairs(rowTypes) do 
		local leftCol, rightCol = BattleHelper.GetLeftRightByRow(startRow, army.warriors)
		leftCol = leftCol - BattleHelper.ColOffset
		rightCol = rightCol + BattleHelper.ColOffset
		
		local isLeft =  BattleHelper.CheckAddToLeft(leftCol, rightCol)
		for wType, warriors in pairs(warriorTypes) do 		
			for _, warrior in ipairs(warriors) do 
				warrior.x = isLeft and leftCol or rightCol
				warrior.y = startRow
				army:AddWarriorData(warrior)
			end 
			
			if isLeft then 
				leftCol = leftCol - BattleHelper.ColOffsetSmall
			else 
				rightCol = rightCol + BattleHelper.ColOffsetSmall
			end
			isLeft = BattleHelper.CheckAddToLeft(leftCol, rightCol)
		end 
					
		if isAttack then 
			startRow = startRow - BattleHelper.RowOffset
		else 
			startRow = startRow + BattleHelper.RowOffset
		end	
	end 
end 

function BattleHelper.CheckAddToLeft(leftCol, rightCol)
	local leftMargin = BattleHelper.ColumnCount_Half - leftCol 
	local rightMargin = rightCol - BattleHelper.ColumnCount_Half 
	
	if leftMargin - rightMargin > 1 then 
		return false 
	else 
		return true
	end
end 

function BattleHelper.GetLeftRightByRow(row, warriors)
	local minLeft  
	local maxRight  
	local left 
	local right 
	
	for _, warrior in ipairs(warriors) do
		local dis = math.abs(warrior.y - row)
		if dis < 0.5 then 
			if not left or warrior.x < left then 
				left = warrior.x 
			end
			
			if not right or warrior.x > right then 
				right = warrior.x 
			end
		end 
		
		if not minLeft or warrior.x < minLeft then 
			minLeft = warrior.x 
		end
		if not maxRight or warrior.x > maxRight then 
			maxRight = warrior.x 
		end
	end 
	
	return left and left or minLeft, right and right or maxRight 
end 

function BattleHelper.GetWarriorData(sourceId, soldiers)
	local result = {}
	result.sourceId = sourceId
	result.soldiers = soldiers
	
	result.totalCount = 0
	for gid, count in pairs(soldiers) do 
		result.totalCount = result.totalCount + count
	end
	
	result.gid = next(soldiers)
	result.config = BattleConfigManager.GetWarriorConfig(result.gid)
	result.type = result.config.wtype 

	return result
end 

function BattleHelper.GetPopulationForTroop(troop)
	troop.population = 0
	for _, v in ipairs(troop.warrs) do
		for gid, count in pairs(v.so) do
			troop.population = troop.population + count * BattleConfigManager.GetWarriorConfig(gid).population
		end
	end

	return troop.population
end


function BattleHelper.EngineToWorldAngle(x, y)
    return Constrain360(90 - RadToDeg(math.atan2(y, x)))
end

local WarriorDirections = {
	[12] = 0,
	[22] = 1,
	[21] = 2,
	[20] = 3,
	[10] = 4,
	[0] = 5,
	[1] = 6,
	[2] = 7,
}

function BattleHelper.GetWarriorDirection(disX, disY)
	disX = (disX + 1) * 10
	disY = disY + 1
	
	return WarriorDirections[disX + disY]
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
