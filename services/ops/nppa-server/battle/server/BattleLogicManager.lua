require 'battle/server/Global'
require 'battle/server/BattleEngine/BattleHelper'
local BattleManager = require 'battle/server/BattleEngine/BattleManager'
local class = class()

--self.scores  userId, gid, killCount, deadCount 

function class:ctor(battleManager)
	if not battleManager then
		battleManager = BattleManager.new(BattleHelper.RowCount, BattleHelper.ColumnCount)
	end
	self.onTroopArrive = EventHandler.new()	
	self.onTroopFinishEnter = EventHandler.new()		
	self.onUserRetreat = EventHandler.new()	
	
	self.onWarriorAddCount = EventHandler.new()
	self.onWarriorSubCount = EventHandler.new()
	
	self.onAddWarrior = battleManager.onAddWarrior
	self.onFinished = battleManager.onFinished
	self.battleManager = battleManager
	self.startTime = 0
	
    self.marchingTroops = {}
    self.users = {}
    
	battleManager.onAddWarrior:Add(function(warrior)
		warrior.onDamageForEachPlayer:Add(function (attackDetail, deadDetail)
			for sourceId, data in pairs(attackDetail) do
			    self:AddKill(sourceId, data)
			end
			
			for sourceId, data in pairs(deadDetail) do
			    self:AddDead(sourceId, data)
			end
		end)

		--for server
		warrior.onDamageToWorldBoss:Add(function(damage)
			self.worldBossDamage = self.worldBossDamage + damage	
		end)
		--for server end		
	end)	

	self.FrameUpdate = function(frame)
		self:UpdateByFrame(frame)
	end
end

function class:Fight(battleData)
	self.worldBossDamage = 0
	
	local battleSnap = BattleSnap.new(battleData.snap)
	self.battleData = CopyTable(battleData)
	self.scores = self.battleData.scores or {}
	self.enteringTroops = self.battleData.enteringTroops or {}
	self.retreatingUsers = self.battleData.retreatingUsers or {}
	
	self.retreatedUsers = {}
	if self.battleData.retreatedUserSoldiers then 
		for id, _ in pairs(battleData.retreatedUserSoldiers) do 
			self.retreatedUsers[id] = true
		end
	end 

	self.maxWarriorInBattle = self.battleData.max_w
	self.startTime = self.battleData.snap.start_t
	self.battleId = battleData.id 
	self.users = self.battleData.users
	
	self.battleManager:Clear()
	
	--user tech 
	for _, user in pairs(self.users) do
		self.battleManager:AddUserData(user)
	end	
	
	if self.battleData.marchingTroops then
		for _,v in pairs(self.battleData.marchingTroops) do
			self:AddMarchingTroop(v)
		end
	end
	
	self:SortMarchTroops()

	self.attackUser = self.users[battleData.att]
	self.defenceUser = self.users[battleData.def]
	
	self.battleManager.disableTech = battleData.dis_t
	self.battleManager.noSideTech = battleData.nos_t
	self.battleManager:SetSnap(battleSnap)
	self.battleManager:Fight()
			
	local skipFrameCount = self.battleData.skipFrame
	if skipFrameCount and skipFrameCount > 0 then
		self:Update(BattleHelper.FixedFrameTime * skipFrameCount)
	end
end

function class:SortMarchTroops()
	table.sort(self.marchingTroops, function(a, b) 
		if a.ar_f == b.ar_f then
			if a.is_att == b.is_att then 
				return a.tid < b.tid
			else 
				return not a.is_att
			end
		else
			return a.ar_f < b.ar_f 
		end
	end)
end 

function class:GetFrameCount()
	return self.battleManager.frameCount
end 

function class:GetLeftSecondsByFrame(frame)
	return (frame - self.battleManager.frameCount) * BattleHelper.FixedFrameTime 
end 

--根据warrior的units来拿到玩家数据 
function class:GetUserDataByWarrior(warrior)
	local firstPlayerId = warrior.playerIds[1]
	return self.users[firstPlayerId]
end 

--根据troop的warriors来拿到玩家数据 
function class:GetUserDataByTroop(troop)
	local firstWarrior = troop.warrs[1]
	if firstWarrior then 
		return self.users[firstWarrior.sid]
	end
end 

function class:IsAttackArmy(asid)
	return asid == self.attackUser.asid
end 

function class:GetRetreatUser(uid)
	for _,retreatUser in ipairs(self.retreatingUsers) do
		if retreatUser.uid == uid then 
			return retreatUser
		end 
	end
end

function class:IsUserRetreated(uid)
	return self.retreatedUsers[uid]
end

function class:GetMarchingTroopByUser(uid)
	for _,troop in ipairs(self.marchingTroops) do
		if troop.uid == uid then 
			return troop
		end 
	end
end 

function class:CheckBattleAlliance(aid)
	return aid == self.attackUser.asid or aid == self.defenceUser.asid
end 

function class:AddKill(userId, data)
	local userScore = self.scores[userId]
	if not userScore then
		self.scores[userId] = {}
		userScore = self.scores[userId]
	end
	
	for gid, count in pairs(data) do
		if not userScore[gid] then
			userScore[gid]={0, 0}
		end
		userScore[gid][1] = userScore[gid][1] + count	
	end
				
end

function class:AddDead(userId, data)
	local userScore = self.scores[userId]
	if not userScore then
		self.scores[userId] = {}
		userScore = self.scores[userId]
	end

	for gid, count in pairs(data) do
		if not userScore[gid] then
			userScore[gid]={0, 0}
		end
		userScore[gid][2] = userScore[gid][2] + count
	    self.onWarriorSubCount:Handle(userId, gid, count)	
	end
	
end

function class:AddMarchingTroop(addTroop)
    local tid = addTroop.tid
    local find = false    
    for i = 1, #self.marchingTroops do
       local troop = self.marchingTroops[i]
		if troop.tid == tid then
            troop.ar_f = addTroop.ar_f
			find = true
			break
		end
    end
    
    local dirty = false
    if not find then
        if addTroop.uid then
            table.insert(self.marchingTroops, addTroop)
            self.users[addTroop.uid] = addTroop.u_v;
            self.battleManager:AddUserData(addTroop.u_v)
        else
            dirty = true
            logRed("error marchingTroop : " .. addTroop.tid)
        end
    end
    
	self:SortMarchTroops()
    
    return dirty
end
	
function class:AddRetreatingUser(retreatingUser)
	table.insert(self.retreatingUsers, retreatingUser)
end

function class:DeleteMarchingTroop(troopId)
	for i = 1, #self.marchingTroops do
		local troop = self.marchingTroops[i]
		if troop.tid == troopId then
			table.remove(self.marchingTroops, i)
			return true
		end
	end
end

function class:JumpPrepare()
	self:Update(self.battleManager:GetPrepareDuration())
end 

function class:UpdateByFrame(currentFrame)
	if #self.marchingTroops > 0 then 
		local marchingTroop = self.marchingTroops[1]
		local arriveTroops = {} 
		while marchingTroop do
			if marchingTroop.ar_f == currentFrame then
				table.insert(self.enteringTroops, marchingTroop)
				table.remove(self.marchingTroops, 1)
				table.insert(arriveTroops, marchingTroop)
			else
				break
			end
			marchingTroop = self.marchingTroops[1]
		end
		if #arriveTroops > 0 then 
			self.onTroopArrive:Handle(arriveTroops)
		end
	end 	

	local len = #self.enteringTroops
	if len > 0 then
		local i = 1
		while i <= #self.enteringTroops do
			local enteringTroop = self.enteringTroops[i]
			local armySourceId = enteringTroop.asid
			local army = self.battleManager:FindArmyBySourceId(armySourceId)

			if not army and #self.battleManager.armies < 2 then        --max 2 army server bug case
				local isDefenceArmy 
				army, isDefenceArmy = self.battleManager:AddArmy()
				army.sourceId = armySourceId
				army:StartFight()
			end
	        
            if army then 
				for j = #enteringTroop.warrs, 1, -1 do
					local warriorData = enteringTroop.warrs[j]
					if enteringTroop.ar_f + warriorData.f_off == currentFrame then 
						local warriorSnap = WarriorSnap.new()
						local so = {}
						so[warriorData.sid] = warriorData.so
						warriorData.so = so
						warriorSnap:FromMp(warriorData)
						army:AddWarriorSnap(warriorSnap)
						table.remove(enteringTroop.warrs, j)
						
						self.onWarriorAddCount:Handle(warriorSnap.unitSnaps)
					end
				end
            end 
			
			if #enteringTroop.warrs == 0 then
				table.remove(self.enteringTroops, i)
				self.onTroopFinishEnter:Handle(enteringTroop)
				len = len - 1
			else 
				i = i + 1
			end 
		end
	end
		
	len = #self.retreatingUsers
	if len > 0 then
		for i = len, 1, -1 do
			local retreatingUser = self.retreatingUsers[i]
			if retreatingUser.frame == currentFrame then 
				local armySourceId = retreatingUser.asid
				local army = self.battleManager:FindArmyBySourceId(armySourceId)
				local userId = retreatingUser.uid
				local removeUnits = army:RetreatPlayer(userId)
				table.remove(self.retreatingUsers, i)
				self.onUserRetreat:Handle(retreatingUser, removeUnits)
			end
		end
	end
end

function class:Update(deltaTime)
	self.battleManager:Update(deltaTime, self.FrameUpdate)
end

return class
