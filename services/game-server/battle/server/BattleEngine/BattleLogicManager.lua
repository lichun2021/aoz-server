require 'battle/server/BattleEngine/BattleGlobal'
local BattleManager = require 'battle/server/BattleEngine/BattleManager'
local class = class()

--self.scores  userId, gid, killCount, deadCount 

local pairs = BattlePairs

function class:ctor()
	self.onTroopArrive = EventHandler.new()	
	self.onTroopFinishEnter = EventHandler.new()		
	self.onUserRetreat = EventHandler.new()	
	
	self.onWarriorAddCount = EventHandler.new()
	self.onWarriorSubCount = EventHandler.new()
	
	local battleManager = BattleManager.new(BattleHelper.RowCount, BattleHelper.ColumnCount)
	self.onStart = battleManager.onStart
	self.onAddWarrior = battleManager.onAddWarrior
	self.onFinished = battleManager.onFinished
	self.battleManager = battleManager
	self.startTime = 0
	
	battleManager.onAddWarrior:Add(function(warrior)
		warrior.onDamageForEachPlayer:Add(function (attackDetail, deadDetail)
			--for client
			--for sourceId, data in pairs(deadDetail) do
				--if not self.userDeads[sourceId] then 
					--self.userDeads[sourceId] = {}
				--end
				
				--if not self.selfUserId or self.selfUserId == sourceId then 
					--local deads = self.userDeads[sourceId]
					--for gid, count in pairs(data) do
						--if not deads[gid] then 
							--deads[gid] = 0
						--end
						--deads[gid] = deads[gid] + count
						--if self.selfUserId then 
							--self.onWarriorSubCount:Handle(self.selfUserId, gid, count)	
						--end
					--end
				--end 
				
			--end 
			--for client end
			
			--for server
			for sourceId, data in pairs(attackDetail) do
			    self:AddKill(sourceId, data)
			end
			for sourceId, data in pairs(deadDetail) do
			    self:AddDead(sourceId, data)
			end 
			if warrior.isTitan or warrior.isWarPlane then
				self:AddSpecialArmyDamageSource(attackDetail, deadDetail)
			end
			--for server end
		end)
		
		--for server
		warrior.onShowDamageAmount:Add(function(damage)
			self.worldDamage = self.worldDamage + damage	
		end)
		--for server end
	end)	

	self.FrameUpdate = function(frame)
		self:UpdateByFrame(frame)
	end
end

function class:Fight(battleData)
	self.battleData = CopyTable(battleData)

	self.specialArmyDamageSource = {}

	self.scores = {}
	self.userDeads = {}
	self.selfUserId = nil
	self.worldDamage = 0
	
	self.battleId = battleData.id 
	self.enteringTroops = self.battleData.enteringTroops or {}
	self.retreatingUsers = self.battleData.retreatingUsers or {}
	
	self.battleManager.attackArmy.sourceId = battleData.a_aid
	self.battleManager.defenceArmy.sourceId = battleData.d_aid

	self.battleManager.attackPowerRate = battleData.a_pr and battleData.a_pr / 1000 or 1
	self.battleManager.defencePowerRate = battleData.d_pr and battleData.d_pr / 1000 or 1

	self.battleManager.pvpRate = battleData.p_r and (1 - battleData.p_r / 1000) or 1
	self.battleManager.attackRangeRate = battleData.ar_r or 1

	self.retreatedUsers = {}
	if self.battleData.retreatedUserSoldiers then 
		for id, _ in pairs(battleData.retreatedUserSoldiers) do 
			self.retreatedUsers[id] = true
		end
	end

	self.battleManager:Clear()
	
	--user tech 
	self.users = {}

	self.marchingTroops = {}
	if 	self.battleData.marchingTroops then
		for _,v in ipairs(self.battleData.marchingTroops) do
			self:AddMarchingTroop(v)
		end
	end
	
	
	self:SortMarchTroops()
	
	self.attackUser = self.users[battleData.att]
	self.defenceUser = self.users[battleData.def]

	if battleData.att and battleData.def and battleData.att > 0 and battleData.def > 0 then
		self.battleManager.isPvp = true
		self.battleManager.isMine = battleData.bt
	else
		self.battleManager.isPvp = false
		self.battleManager.isMine = false
		if battleData.def == -3 then	--������ѵtype
			self.battleManager.isMine = battleData.bt
		end
	end

	self.battleManager.disableTech = battleData.dis_t
	self.battleManager.noSideTech = battleData.nos_t
	self.battleManager.battleRandom:Reset(self.battleData.r_s)
	
	self.battleManager:Prepare()
	
	local skipFrameCount = self.battleData.skipFrame
	if skipFrameCount and skipFrameCount > 0 then
		self:Update(BattleHelper.FixedFrameTime * skipFrameCount)
	end

end

function class:SortMarchTroops()
	local n = #self.marchingTroops
    for j = 1, n - 1 do
        for i = 1, n - j do
            if self.marchingTroops[i].ar_f > self.marchingTroops[i+1].ar_f then
                self.marchingTroops[i], self.marchingTroops[i+1] = self.marchingTroops[i+1], self.marchingTroops[i];
            end
        end
    end
end 

function class:GetFrameCount()
	return self.battleManager.frameCount
end 

function class:GetLeftSecondsByFrame(frame)
	return (frame - self.battleManager.frameCount) * BattleHelper.FixedFrameTime 
end 

--����warrior��units���õ�������� 
function class:GetUserDataByWarrior(warrior)
	local firstPlayerId = warrior.playerIds[1]
	return self.users[firstPlayerId]
end 

--����troop��warriors���õ�������� 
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

function class:IsUserAttackSide(userId)
	return self.users[userId].asid == self.battleData.a_aid
end 

function class:IsAllianceAttackSide(aid)
	return aid == self.battleData.a_aid
end 

function class:GetMarchingTroopByUser(uid)
	for _,troop in ipairs(self.marchingTroops) do
		if troop.uid == uid then 
			return troop
		end 
	end
end 

function class:GetMarchingTroopCountBySide(isAttack)
	local sourceId = isAttack and self.battleManager.attackArmy.sourceId or self.battleManager.defenceArmy.sourceId
	local count = 0
	for _,troop in ipairs(self.marchingTroops) do
		if troop.asid == sourceId then 
			count = count + 1
		end 
	end
	return count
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
	
	for gid, countAndPop in pairs(data) do
		if not userScore[gid] then
			userScore[gid]={0, 0, 0}
		end
		local score = userScore[gid]
		score[1] = score[1] + countAndPop[1]	
		score[3] = score[3] + countAndPop[2]	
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
			userScore[gid]={0, 0, 0}
		end
		userScore[gid][2] = userScore[gid][2] + count
	end
	
end

function class:AddSpecialArmyDamageSource(attackDetail, deadDetail)
	local totalDamage = 0
	for _, warriorGidDamageMap in BattlePairs(attackDetail) do
		for _, damage in BattlePairs(warriorGidDamageMap) do
			totalDamage = totalDamage + damage[1]
		end
	end

	if totalDamage <= 0 then
		return
	end

	local specialArmyDamageSource = self.specialArmyDamageSource
	for hurtPlayerId, hurtWarriorGidDamageMap in BattlePairs(deadDetail) do
		if specialArmyDamageSource[hurtPlayerId] == nil then
			specialArmyDamageSource[hurtPlayerId] = {}
		end
		for hurtArmyGid, hurt in BattlePairs(hurtWarriorGidDamageMap) do
			if specialArmyDamageSource[hurtPlayerId][hurtArmyGid] == nil then
				specialArmyDamageSource[hurtPlayerId][hurtArmyGid] = {}
			end
			for attackPlayId, attackWarriorGidDamageMap in BattlePairs(attackDetail) do
				if specialArmyDamageSource[hurtPlayerId][hurtArmyGid][attackPlayId] == nil then
					specialArmyDamageSource[hurtPlayerId][hurtArmyGid][attackPlayId] = 0
				end
				local value = specialArmyDamageSource[hurtPlayerId][hurtArmyGid][attackPlayId]
				for _, damage in BattlePairs(attackWarriorGidDamageMap) do
					value = value + (damage[1] / totalDamage) * hurt
				end
				specialArmyDamageSource[hurtPlayerId][hurtArmyGid][attackPlayId] = value
			end
		end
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
		if addTroop.uid and addTroop.u_v then
			self.users[addTroop.uid] = addTroop.u_v;
			table.insert(self.marchingTroops, addTroop)
		else
			dirty = true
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
	self:Update(self.battleManager:GetPrepareLeftTime())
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
		local attackWarriors = {}
		local defenceWarriors = {}

		local i = 1
		while i <= #self.enteringTroops do
			local enteringTroop = self.enteringTroops[i]
			local army = self.battleManager:FindArmyBySourceId(enteringTroop.asid)
            if army then
				local warriors = army:IsAttackSide() and attackWarriors or defenceWarriors
				--update population
				army.population = army.population + BattleHelper.GetPopulationForTroop(enteringTroop)

				--user data
				self.battleManager:AddUserData(enteringTroop)

				--tech spell
				self.battleManager:AddArmySpellByTroop(enteringTroop)

				for j = #enteringTroop.warrs, 1, -1 do		--each player 
					local wd = enteringTroop.warrs[j]	--same type warrior for one player 
					local warriorData = BattleHelper.GetWarriorData(wd.sid, wd.so)
					table.remove(enteringTroop.warrs, j)
					if warriorData.totalCount > 0 then 
						self.onWarriorAddCount:Handle(warriorData)
						table.insert(warriors, warriorData)
					end
				end
				army.userCount = army.userCount + 1
				army.isDirtyAdd = true
            end 

			if #enteringTroop.warrs == 0 then
				table.remove(self.enteringTroops, i)
				self.onTroopFinishEnter:Handle(enteringTroop)
				len = len - 1
			else 
				i = i + 1
			end 
		end
		
		BattleHelper.GetWarriorsPositions(attackWarriors, self.battleManager.attackArmy)
		BattleHelper.GetWarriorsPositions(defenceWarriors, self.battleManager.defenceArmy)

		self.battleManager.attackArmy:RefreshAfterTroopAdd()
		self.battleManager.defenceArmy:RefreshAfterTroopAdd()
	end


	len = #self.retreatingUsers
	if len > 0 then
		for i = len, 1, -1 do
			local retreatingUser = self.retreatingUsers[i]
			if retreatingUser.frame == currentFrame then 
				local armySourceId = retreatingUser.asid
				local army = self.battleManager:FindArmyBySourceId(armySourceId)
				if army then
					local userId = retreatingUser.uid
					local removeUnits = army:RetreatPlayer(userId)
					self.onUserRetreat:Handle(retreatingUser, removeUnits)
				end
				table.remove(self.retreatingUsers, i)
			end
		end
	end
end

function class:Update(deltaTime)
	self.battleManager:Update(deltaTime, self.FrameUpdate)
end

function class:FightToEnd(battleData)
	self:Fight(battleData)
	self:JumpPrepare()
	while not self.battleManager:IsFinished() do
		self:Update(BattleHelper.FixedFrameTime)	
	end
	return self.battleManager:IsAttackWin()
end

return class
