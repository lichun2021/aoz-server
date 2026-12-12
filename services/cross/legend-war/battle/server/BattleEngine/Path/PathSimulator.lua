require 'battle/server/BattleEngine/BattleGlobal'

require 'battle/server/BattleEngine/Path/PathUtils'
local PathAgent = require 'battle/server/BattleEngine/Path/PathAgent'

local class = class()

local OccupyWeight = 10000
local BookWeight = 5000
local MathAbs = math.abs
local MathFloor = math.floor

function class:ctor(row, column)
	self.rows = row
	self.columns = column
	self.weightMap = {}
	
	self:Clear()
end

function class:Clear()	
	self.openList = {}
	self.nodes = {}
	self.agents = {}
	
	for i = 1, self.rows * self.columns do 
	    self.weightMap[i] = 0
		self.nodes[i] = PathNode.new()
	end
end 

function class:Update()
	for _, agent in ipairs(self.agents) do
	    agent:Update()
	end
end

function class:AddAgent(warrior)
    local agent = PathAgent.new(self, warrior)
	table.insert(self.agents, agent)
	return agent;
end 

function class:RemoveAgent(agent)
	return table.removeItem(self.agents, agent)
end

function class:Paint(leftTop, width, height, add, book)
	for i = 0, height - 1 do 
		local row = i + leftTop.top
		if row >= 0 and row < self.rows then 
			for j = 0, width - 1 do 
				local column = j + leftTop.left
				if column >= 0 and column < self.columns then 
					local index = self:GetIndex(row, column) + 1
					local weight = book and BookWeight or OccupyWeight
					if not add then 
						weight = -weight
					end
					
					self.weightMap[index] = self.weightMap[index] + weight
					
					if self.weightMap[index] > OccupyWeight then 
						self.weightMap[index] = OccupyWeight
					elseif self.weightMap[index] < 0 then 
						self.weightMap[index] = 0
					end 
				end
			end 
		end 

	end
end

function class:GetAvailableSlot(agent, target, leftTop)
	agent:Paint(false)
	
	local left = target:GetLeft() - (agent.attackRange + agent.width)
	local top = target:GetTop() - (agent.attackRange + agent.height)
	local right = target:GetRight() + agent.attackRange
	local bottom = target:GetBottom() + agent.attackRange
	
	local minDistance = 0
	local startLeftTop = agent.leftTop
	
	for column = left, right - 1 do 
		if column >= 0 and column + agent.width < self.columns then 	
			for row = top, bottom - 1 do 
				if row >= 0 and row + agent.height < self.rows then 
					local distance = startLeftTop:GetDistance(column, row);
					if distance > 0 and (not agent.extendRange or distance >= agent.extendRange) and (minDistance == 0 or minDistance > distance) then 
				    	local weight = self:GetWeightFull(column, row, agent.width, agent.height)
						if weight < BookWeight then 
							leftTop:SetLeftTop(column, row)
							minDistance = distance
							agent.targetSlotDistance = minDistance
						end 
					end 
				end 

			end
		end 
	end
	
	agent:Paint(true)
	
	return minDistance > 0	
end 

function class: MoveStraightTo(agent, targetAgent, size)
	agent:Paint(false)

	size = size or 1
	local nextLeft = agent.leftTop.left
	local nextTop = agent.leftTop.top
	local left = agent.leftTop.left
	local top = agent.leftTop.top
    local disX, disY = agent:GetCenterDistance(targetAgent)

	local ws = 1
	local hs = 1

	if disX == 0 and disY == 0 then
		agent:Paint(true)
		return false
	else
        local absDisX = MathAbs(disX)
        local absDisY = MathAbs(disY)

        if absDisX < absDisY then
			nextTop = disY > 0 and top + 1 or top - 1
	        top = disY > 0 and top + size or top - size
			hs = size

        elseif absDisY < absDisX then
			nextLeft = disX > 0 and left + 1 or left - 1
            left = disX > 0 and left + size or left - size
			ws = size
		else
			nextLeft = disX > 0 and left + 1 or left - 1
			nextTop = disY > 0 and top + 1 or top - 1

            left = disX > 0 and left + size or left - size
			top = disY > 0 and top + size or top - size
			ws = size
			hs = size
        end
	end

	local weight = self:GetWeightFull(left, top, ws * agent.width, hs * agent.height)

	agent:Paint(true)

	if weight < OccupyWeight then
		agent:SetNextStep(nextLeft, nextTop)
		return true
	end

	return false
end

local MaxCloseCount = 2000
function class:GetPath(agent, targetLeftTop)
	local result = {}
	
	local fromLeftTop = agent.leftTop
	local fromIndex = self:GetIndex(fromLeftTop.top, fromLeftTop.left)
	local nodeIndex = fromIndex
	
	if fromIndex < 0 or fromIndex >= #self.nodes then 
	    return result
	end 
	
	local closeCount = 0
	
	agent:Paint(false)
	
	local width = agent.width
	local height = agent.height
	
	self.openList = {}

	table.insert(self.openList, nodeIndex)
	local targetIndex = self:GetIndex(targetLeftTop.top, targetLeftTop.left)

	while #self.openList > 0 do 
	    nodeIndex = self.openList[1]
		if nodeIndex == targetIndex then 
			break
		end
        
		self.nodes[nodeIndex + 1].state = PathNode.State.Close
		table.remove(self.openList, 1)
		
		closeCount = closeCount + 1
		
		if closeCount > MaxCloseCount then 
			self.openList = {}
			break
		end
		
		
		-- 0 1 2
        -- 7 X 3
        -- 6 5 4
		self:Process(nodeIndex - self.rows - 1, 
		            width, height, 14, nodeIndex, targetLeftTop)
					
		self:Process(nodeIndex - 1, 
		            width, height, 10, nodeIndex, targetLeftTop)
					
		self:Process(nodeIndex + self.rows - 1, 
		            width, height, 14, nodeIndex, targetLeftTop)
					
		self:Process(nodeIndex + self.rows, 
		            width, height, 10, nodeIndex, targetLeftTop)
					
		self:Process(nodeIndex + self.rows + 1, 
		            width, height, 14, nodeIndex, targetLeftTop)
					
		self:Process(nodeIndex + 1, 
		            width, height, 10, nodeIndex, targetLeftTop)
					
		self:Process(nodeIndex - self.rows + 1, 
		            width, height, 14, nodeIndex, targetLeftTop)
					
		self:Process(nodeIndex - self.rows, 
		            width, height, 10, nodeIndex, targetLeftTop)
	end 

	if #self.openList > 0 then 
		local pathIndex = targetIndex
		while pathIndex ~= fromIndex do 
		    table.insert(result, 1, pathIndex)
			pathIndex = self.nodes[pathIndex + 1].parentIndex
		end 
	end	
	
	agent:Paint(true)
    
	for _, node in ipairs(self.nodes) do
	    node:Clear()
	end	
	
	return result;
end 

function class:Process(nodeIndex, width, height, littleG, centerNodeIndex, targetLeftTop)
	if nodeIndex < 0 or nodeIndex >= #self.nodes then 
		return 
	end
	
	local centerNode = self.nodes[centerNodeIndex + 1]
	if self.nodes[nodeIndex + 1].state ~= PathNode.State.Close then 
		local left, top = self:GetLeftTop(nodeIndex)

		if (top + height) > self.rows or (left + width) > self.columns then
			return 
		end 

		local weight = self:GetWeightFull(left, top, width, height)
		if weight >= OccupyWeight then
			return
		end
		
		local g = centerNode.g + weight + littleG
		local node = self.nodes[nodeIndex + 1]
		
		local add = false
		if node.state == PathNode.State.Open then 
			if node.g > g then 
				node:Change(centerNodeIndex, g)
				table.removeItem(self.openList, nodeIndex)
				add = true
			end
		else 
		    local h = MathAbs(top - targetLeftTop.top) + 100 * MathAbs(left - targetLeftTop.left)
			node:Initiate(centerNodeIndex, h, g)
			add = true
		end 
		
		if add then 
			node.state = PathNode.State.Open
			self.nodes[nodeIndex + 1] = node

			local count = #self.openList
			for i = 1, count do
				local index = self.openList[i] + 1 
				if self.nodes[index].f >= node.f then
					table.insert(self.openList, i, nodeIndex)
					add = false
					break
				end
			end
			
			if add then 
				table.insert(self.openList, nodeIndex)
			end
		end
	end
	
end

function class:CanPass(agent, nodeIndex)
	agent:Paint(false)
	local weight = self:GetWeight(nodeIndex, agent.width, agent.height)
	agent:Paint(true)
	
	return weight < OccupyWeight
end 

function class:GetLeftTop(index)
    local left = MathFloor(index / self.rows)
    local top = index - self.rows * left
    return left, top
end

function class:GetIndex(row, column)
    return column * self.rows + row
end 


function class:GetWeight(index, width, height)
	local left, top = self:GetLeftTop(index)
	return self:GetWeightFull(left, top, width, height);
end 

function class:GetWeightFull(left, top, width, height)
--[[	local maxWeight = 0
	for  i = 0, height - 1 do 
		local row = top + i 
		if row >= 0 and row < self.rows then 
			for j = 0, width - 1 do 
				local column = left + j 
				if column >= 0 and column < self.columns then 
					local index = self:GetIndex(row, column) + 1
					local weight = self.weightMap[index]
					
					if weight >= OccupyWeight then 
						return OccupyWeight
					end 
					
					if weight > maxWeight then 
						maxWeight = weight
					end
				end 

			end
		end 

	end

	return maxWeight--]]
	local maxWeight = self.weightMap[self:GetIndex(top, left) + 1] or OccupyWeight
    maxWeight = math.max(maxWeight, self.weightMap[self:GetIndex(top + height - 1, left) + 1] or OccupyWeight)
    maxWeight = math.max(maxWeight, self.weightMap[self:GetIndex(top + height - 1, left + width - 1) + 1] or OccupyWeight)
    maxWeight = math.max(maxWeight, self.weightMap[self:GetIndex(top, left + width - 1) + 1]or OccupyWeight)
	return maxWeight
end
		
return class
        	
	
