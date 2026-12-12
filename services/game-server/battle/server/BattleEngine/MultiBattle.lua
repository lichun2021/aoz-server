require 'battle/server/BattleEngine/BattleGlobal'
local BattleLogicManager = require 'battle/server/BattleEngine/BattleLogicManager'
local class = class()

-- For PVE 
function class:Initiate(battleLogicManager, battleData)
	self.battleData = battleData
	self.selfTroopData = battleData.marchingTroops[1]
	self.battleLogicManager = battleLogicManager 
	self.battleManager = battleLogicManager.battleManager
	self.battleManager.noPrepare = true
	self.userId = self.battleData.marchingTroops[1].uid
	
	self.enemyTroops = {}
	for i = 2, #battleData.marchingTroops do 
		table.insert(self.enemyTroops, battleData.marchingTroops[i])
	end 
	
	
	self.warriorTypes = {}
	for _, v in ipairs(self.selfTroopData.warrs) do 
		local wtype = BattleConfigManager.GetWarriorConfig(next(v.so)).wtype 
		self.warriorTypes[wtype] = v
	end
	
	self.onAllBattleFinish = EventHandler.new()	
	self.onNextBattleReady = EventHandler.new()		
		
	--event 
	local finishHandler = self.battleManager.onFinished:Add(function()
		if self.battleManager:IsAttackWin() then 
			if #self.enemyTroops > 0 then 
				self:PrepareNextBattleData()
			else 
				self.allFinish = true
				self.onAllBattleFinish:Handle(self.currentWave, true)	
			end
		else 
			self.onAllBattleFinish:Handle(self.currentWave, false)		
		end
		
	end)
	
	self:AddHandler(finishHandler)
	
	--set army ready 
	self.battleData.marchingTroops = {}
	table.insert(self.battleData.marchingTroops, self.enemyTroops[1])
	table.insert(self.battleData.marchingTroops, self.selfTroopData)
	table.remove(self.enemyTroops, 1)
end

function class:PrepareNextBattleData()
	local army = self.battleManager.attackArmy
	
	self.selfTroopData.warrs = {}
	for _, warrior in ipairs(army.warriors) do 
		local gidPlayerDatas = warrior.gidPlayerDatas
		local wtype = warrior.wtype
		local data = self.warriorTypes[wtype]
		if data ~= nil then
			data.so = {}
			for _, gidPlayerData in ipairs(gidPlayerDatas) do
				data.so[gidPlayerData.gid] = gidPlayerData.datas[self.userId]
			end
			table.insert(self.selfTroopData.warrs, data)
		end
	end	
			
	self.battleData.marchingTroops = {}
	
	self.enemyTroops[1].ar_f = 0
	table.insert(self.battleData.marchingTroops, self.enemyTroops[1])
	table.remove(self.enemyTroops, 1)
	
	table.insert(self.battleData.marchingTroops, self.selfTroopData)
	self.onNextBattleReady:Handle()
end


function class:FightToEndForServer()
	local isAttackWin = false
	while true do 
		isAttackWin = self.battleLogicManager:FightToEnd(self.battleData)
		if not isAttackWin or self.allFinish then 
			break	
		end
	end 

	return isAttackWin, self.battleManager.frameCount
end 

function class:ConvertIntArrayToReplays(datas)
	local result = {}
	
	local tempDatas = {}
	for _, data in ipairs(datas) do 
		if data ~= -1 then 
			table.insert(tempDatas, data)
		else 
			local replays = {}
			for i = 1, #tempDatas, 4 do 
				table.insert(replays, {tempDatas[i], tempDatas[i+1], tempDatas[i+2], tempDatas[i+3]})
			end
			table.insert(result, replays)
			tempDatas = {}
		end
	end
	
	return result 
end


function class:ConvertReplaysToIntArray(replays)
	local result = {}
	
	for i = 1, #replays do 
		for _, v in ipairs(replays[i]) do 
			for j = 1, 4 do 
				table.insert(result, v[j])
			end
		end
		table.insert(result, -1)		--  split by -1
	end
	
	return result 
end

return class
