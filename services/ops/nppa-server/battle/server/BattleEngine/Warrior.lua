require 'battle/server/Global'
require 'battle/server/BattleEngine/BattleTechs'
require 'battle/server/BattleEngine/WarriorSpells'

local MathAbs = math.abs
local MathFloor = math.floor
local MathPow = math.pow
local MinNumber = 0.0001

local RateSkill = class()
function RateSkill:ctor(config, warrior)
	self.config = config 
	self.warrior = warrior 
	self.random = warrior.battleManager.battleRandom
	self.data1 = config.v1 / 1000
	
	self.data2 = config.v2
	if self.config.gid == WarriorSpellEffectType.SlowDown or self.config.gid == WarriorSpellEffectType.TrippleAttack or self.config.gid == WarriorSpellEffectType.Critical then 
		self.data2 = self.data2 / 1000
	end	
end 

function RateSkill:Check(isWorldBoss)
	if isWorldBoss then
		return self.random:Random(self.data1 * 0.7)
	else
		return self.random:Random(self.data1)
	end
end 

--buff data 
local BuffData = class()		--buff data 
function BuffData:ctor(effectGid, warrior)
	self.effectGid = effectGid
	self.warrior = warrior
	
	if effectGid == WarriorSpellEffectType.AddAttack then 
		self.warrior.attackBuff = self
	elseif effectGid == WarriorSpellEffectType.AddDefence then 
		self.warrior.defenceBuff = self
	elseif effectGid == WarriorSpellEffectType.SlowDown then 
		self.warrior.slowDownBuff = self
	end 
end 

function BuffData:SetData(data, duration)
	self.data = data
	self.duration = duration
end

function BuffData:Update()
	self.duration = self.duration - 1
	if self.duration == 0 then 
		if self.effectGid == WarriorSpellEffectType.AddAttack then 
			self.warrior.attackBuff = nil
		elseif self.effectGid == WarriorSpellEffectType.AddDefence then 
			self.warrior.defenceBuff = nil
		elseif self.effectGid == WarriorSpellEffectType.SlowDown then 
			self.warrior.slowDownBuff = nil
		end
		self.warrior.onBuffUpdate:Handle(self.effectGid)
		return true
	end
end 

function BuffData:GetSnap()
	return {self.effectGid, self.data * 10000, self.duration}
end

--player tech 
local TechData = class()
function TechData:ctor(wtype, isAttackSide)
	self.wtype = wtype
	self.isAttackSide = isAttackSide
	self.attackScale = 1
	self.defenceScale = 1
	self.hpScale = 1
	
	self.damageToMap = {
        [WarriorType.Footman] = 0,
		[WarriorType.Knight] = 0,
		[WarriorType.Archer] = 0,
		[WarriorType.Mage] = 0,
		[WarriorType.Puppet] = 0, 	
		[WarriorType.Angel] = 0, 
	}
	
    self.damageToMap2 = {
        [WarriorType.Footman] = 0,
		[WarriorType.Knight] = 0,
		[WarriorType.Archer] = 0,
		[WarriorType.Mage] = 0,
		[WarriorType.Puppet] = 0, 	
		[WarriorType.Angel] = 0, 
	}
    
	self.damageFromMap = {
        [WarriorType.Footman] = 0,
		[WarriorType.Knight] = 0,
		[WarriorType.Archer] = 0,
		[WarriorType.Mage] = 0,
		[WarriorType.Puppet] = 0, 
		[WarriorType.Angel] = 0, 	
	}
end

function TechData:Affect(tech, spells)
	if tech then
		for i = 1, #tech, 2 do
			local techGid = tech[i]
			local techData = tech[i+1]
            if BattleEffectGid2[techGid] then --鏁堟灉涓嶆墦鎶�
                BattleTechs.Affect(techGid, techData * 0.001, self)
            else
                BattleTechs.Affect(techGid, techData * 0.0005, self)
            end
		end
	end
	
	if spells then
		for _, v in ipairs(spells) do
			if v.effectGid ~= WarriorSpellEffectType.AngelSpell and v.effectGid ~= WarriorSpellEffectType.WorldBossTrick then
				BattleTechs.Affect(v.effectGid, v.effectDatas[1], self)
			end			
		end
	end
end

function TechData:GetAttackAdd(wtype)
	local reuslt = 1
	if self.damageToMap[wtype] then 
		reuslt = 1 + self.damageToMap[wtype]
	end 
	return reuslt
end 

function TechData:GetAttackAdd2(wtype)
	local reuslt = 0
	if self.damageToMap2[wtype] then 
		reuslt = self.damageToMap2[wtype]
	end 
	return reuslt
end

function TechData:GetDamageSub(wtype)
	local reuslt = 0
	if self.damageFromMap[wtype] then 
		reuslt = self.damageFromMap[wtype]
	end 
	return reuslt
end 

function TechData.MixTech(tech, addTech, addRate)
	local rate = 1 - addRate
	
	for t, data in pairs(tech.damageToMap) do
		tech.damageToMap[t] = tech.damageToMap[t] * rate + addTech.damageToMap[t] * addRate 
	end
	
    for t, data in pairs(tech.damageToMap2) do
		tech.damageToMap2[t] = tech.damageToMap2[t] * rate + addTech.damageToMap2[t] * addRate 
	end
    
	for t, data in pairs(tech.damageFromMap) do
		tech.damageFromMap[t] = tech.damageFromMap[t] * rate + addTech.damageFromMap[t] * addRate 
	end
end 


-- key : playerid 
-- data {warrior, count}
local GidPlayerData = class()
function GidPlayerData:ctor(gid, level, config)
	self.gid = gid 
	self.level = level
	self.config = config
	
	self.datas = {}
	self.count = 0
	self.attack = 0
end

function GidPlayerData:UpdateWarriorCount(sourceId, count)
	local warriorCount = self.datas[sourceId] or 0
	warriorCount = warriorCount + count
	if warriorCount < MinNumber then 
		warriorCount = 0
	end
	
	self.datas[sourceId] = warriorCount
	self.count = self.count + count
	if self.count < MinNumber then 
		self.count = 0
	end

	self.attack = self.config.attack * self.count
end

function GidPlayerData:RemovePlayer(sourceId)
	if self.datas[sourceId] then 
		local count = self.datas[sourceId]
		self.datas[sourceId] = nil	
		self.count = self.count - count	
		if self.count < MinNumber then 
			self.count = 0
		end
		self.attack = self.config.attack * self.count
	end
end

function GidPlayerData.GetSnap(gidPlayerDatas)
    local result = {}
	
	for _, playerData in ipairs(gidPlayerDatas) do
		local gid = playerData.gid
		for sourceId, count in pairs(playerData.datas) do
			local playerSnap
			for _, data in ipairs(result) do
				if data.sourceId == sourceId then 
					playerSnap = data
				end
			end 
			
			if not playerSnap then 
				playerSnap = {}
				playerSnap.sourceId = sourceId
				playerSnap.typeUnits = {}
				table.insert(result, playerSnap)
			end
					
			local find = false
			for _, typeCount in ipairs(playerSnap.typeUnits) do
				if typeCount.gid == gid then 
					typeCount.count = typeCount.count + count
					find = true
					break
				end
			end
			
			if not find then 
				local typeCount = {}
				typeCount.gid = gid
				typeCount.count = count 
				table.insert(playerSnap.typeUnits, typeCount)
			end
		end
	end
	
	return result
end 


local class = class()

class.State =
{
wait = 1,
move = 2,
attack = 3,
dead = 4,
win = 5,
play = 6,
spell = 7,
faint = 8,
}

--
function class:ctor(snapData, army)
	self.onStateChanged = EventHandler.new()
	self.onCountChange = EventHandler.new() 		--鎴樺姏鍙樺寲鍓嶇鍙樺寲
	self.onDamageForEachPlayer = EventHandler.new()
	
	self.onDamageToWorldBoss = EventHandler.new()
	--瀹㈡埛绔敤鍥炶皟 
	self.onStartWeaponAciton = EventHandler.new()
	self.onSpellLaunch = EventHandler.new()
	self.onBuffUpdate = EventHandler.new()
	self.onDamageFromWarrior = EventHandler.new()
	self.onMoveAngleChange = EventHandler.new()
	
	self.onMiss = EventHandler.new()
	
	self.id = snapData.id or army.battleManager:AllocateItemId()
	
	self.gid = snapData.gid
	self.config = BattleConfigManager.GetWarriorConfig(self.gid)
	self.wtype = self.config.wtype
	self.model = self.config.model
	self.attackRange = self.config.attackRange
	self.defaultSpeed = self.config.battleSpeed / 10
	self.isPet = WarriorModelType.IsPet(self.model)
	self.isWorldBoss = self.wtype == WarriorType.WorldBoss
	
	self.battleManager = army.battleManager
	self.pathSimuLator = self.battleManager.pathSimuLator
	self.army = army
	
    self:InitAttackData(snapData)
	self:AddUnits(snapData.unitSnaps, true)
	
	self.columnCount, self.rowCount, self.size = BattleConfigManager.GetWarriorFormation(self.model, self.count)

	self.halfSize = self.size / 2

	self:SetX(snapData.x)
	self:SetY(snapData.y)	
	self.preX = self.x
	self.preY = self.y
	self.disX = 0 
	self.disY = 0
	
	--init path agent
	self.agent = self.pathSimuLator:AddAgent(self)
	if not snapData.agent then 
		self.agent:Initiate()
	end
	
	--snap data
	self.snapData = snapData
	
	--state 
	self:StartWait()
	self.currentStateIndex = 0
end

function class:SetX(x)
	self.x = x
	self.left = self.x - self.halfSize
	self.right = self.x + self.halfSize
end

function class:SetY(y)
    self.y = y
	self.top = self.y - self.halfSize
	self.bottom = self.y + self.halfSize
end 

function class:IsAttackSide()
	return self.army:IsAttackSide()
end 

function class:GetAttackSideForTech()
    if not self.battleManager.noSideTech then 
        return self:IsAttackSide()   
    end
end 

function class:IsPlayerIn(sourceId)
	for _, id in pairs(self.playerIds) do
		if id == sourceId then 
			return true
		end
	end
end

function class:RetreatPlayer(retreatSid)
	local unit = {}	
	unit.sourceId = retreatSid
	unit.typeUnits = {}
	
	local subCount = 0
	for _, gidPlayerData in ipairs(self.gidPlayerDatas) do
		local gid = gidPlayerData.gid
		local count = gidPlayerData.datas[retreatSid]
		if count then 
			table.insert(unit.typeUnits, {gid = gid, count = count})
			subCount = subCount + count
			gidPlayerData:RemovePlayer(retreatSid)
		end
	end
	
	self:UpdateCount(-subCount)
	if self.hp <= 0 then         --gone with wind 
		self:StartDie()
	end
	return unit 
end 

function class:StartFight()
	if self.snapData.state then 
		local state = self.snapData.state 
		if self.snapData.targetId then
			self.target = self.battleManager:FindWarriorById(self.snapData.targetId)
		end 
		if state == class.State.move then
			if self.snapData.agent then 
				self:SetState(class.State.move)
			else 
				self:StartMove(self.target)
			end
		elseif state == class.State.attack then
			self:StartAttack(self.target)
			self.doAttack = self.snapData.doAttack
		elseif state == class.State.wait then
			self:StartWait()
			
		elseif state == class.State.spell then 
			local spell = self.spells[self.snapData.currentSpellId]
			if spell then 
				self:StartSpell(spell)
			else 
				logRed("can't find current spell : " .. snapData.currentSpellId)
			end
		elseif state == class.State.faint then 
			self:StartFaint(self.snapData.faintFrame or 0)
		end 
		self.currentStateIndex = self.snapData.currentStateIndex or 0
		
		local agentSnap = self.snapData.agent
		if agentSnap then 
			if agentSnap.targetId then 
				local target = self.battleManager:FindWarriorById(agentSnap.targetId)
				if target then 
					self.agent:SetTarget(target.agent)
				end
			end
			self.agent:InitializeWithSnap(agentSnap)
		end
	end 

	--single snap
	if self.snapData.singleData then 
		self.singleHp = self.snapData.singleData[1]
		self.singleAttack = self.snapData.singleData[2]
		self.singleDefence = self.snapData.singleData[3]
		
		self.hp = self.singleHp * self.count
		self.attack = self.singleAttack * self.count
		self.defence = self.singleDefence * self.count
	end 
	
	--damage snap 
	if self.snapData.damageData then 
		for _, v in ipairs(self.snapData.damageData) do
			local source = self.battleManager:FindWarriorById(v[1])
			table.insert(self.damageData, {source, v[2], v[3]})
		end
	end	
	
	--angel cd 
	if self.snapData.angelCD then 
		if self.angelSpell then 
			self.angelSpell.cd = self.snapData.angelCD
		else  
			logRed("no angel spell find")
		end
	end
	
	-- worldBoss Cd
	if self.snapData.worldBossCD then
		if self.worldBossSpell then
			self.worldBossSpell.cd = self.snapData.worldBossCD
		else
			logRed("no worldBoss spell find")
		end
	end
	
	--spell snap 
	if self.snapData.spells then
		for _, v in ipairs(self.snapData.spells) do
			local spell = self.spells[v[1]] 
			if spell then 
				spell:SetSnap(v)
			else
				logRed("no spell find : " .. spellGid)
			end 	
		end
	end
	
	--buff snap 
	if self.snapData.attackBuff then 
		self:SetBuffData(self.snapData.attackBuff[1], self.snapData.attackBuff[2] / 10000, self.snapData.attackBuff[3])
	end
	
	if self.snapData.defenceBuff then 
		self:SetBuffData(self.snapData.defenceBuff[1], self.snapData.defenceBuff[2] / 10000, self.snapData.defenceBuff[3])
	end
	
	if self.snapData.slowDownBuff then 
		self:SetBuffData(self.snapData.slowDownBuff[1], self.snapData.slowDownBuff[2] / 10000, self.snapData.slowDownBuff[3])
	end
	
	self.snapData = nil
end

function class:SetBuffData(effectType, data, duration)
	local buff
	if effectType == WarriorSpellEffectType.AddAttack then 
		if not self.attackBuff then
			self.attackBuff	 = BuffData.new(effectType, self)
		end
		buff = self.attackBuff
	elseif effectType == WarriorSpellEffectType.AddDefence then  
		if not self.defenceBuff then
			self.defenceBuff = BuffData.new(effectType, self)
		end
		buff = self.defenceBuff
	elseif effectType == WarriorSpellEffectType.SlowDown then  
		if not self.slowDownBuff then
			self.slowDownBuff = BuffData.new(effectType, self)
		end
		buff = self.slowDownBuff
	end
	buff:SetData(data, duration)
	self.onBuffUpdate:Handle(effectType, data)
end 


function class:Update()
	if self.state == class.State.move then
		self:Moving()
	elseif self.state == class.State.attack then
		self:Attacking()
	elseif self.state == class.State.spell then 
		self:Spelling()
	elseif self.state == class.State.faint then 
		self:Fainting()
	elseif self.state == class.State.wait then
		self:Stating()
	end 
	
	if self.angelSpell then 
		self.angelSpell:Update()
	end
	
	if self.worldBossSpell then
		self.worldBossSpell:Update()
	end
	
	if self.spells then 
		for _, spell in pairs(self.spells) do 
			if spell:IsReady() then 
				if self.state ~= class.State.spell then 
					self:StartSpell(spell)
				end
			else 
				spell:Update()
			end
		end
	end 
	
	if self.attackBuff then 
		self.attackBuff:Update()
	end
	
	if self.defenceBuff then 
		self.defenceBuff:Update()
	end
	
	if self.slowDownBuff then 
		self.slowDownBuff:Update()
	end 
	
	if self.state == class.State.attack then 
		self.currentStateIndex = self.currentStateIndex + self:GetSpeedScale()
	else
		self.currentStateIndex = self.currentStateIndex + 1
	end 
end

function class:GetDamageData(target)
	local count = self.count > 1 and self.count or 1
	local damage = self:GetSingleAttack() * self.tech:GetAttackAdd(target.wtype)
	if self.battleManager.disableTech then 
		damage = count * ((damage * damage * 1.12) / (damage + 2.8 * target:GetSingleDefence()))
	else 
		damage = 0.8 * count * (MathPow(damage, 1.975) / (damage + 1.6 * target:GetSingleDefence()))
	end
	
    local rate = self.tech:GetAttackAdd2(target.wtype) - target.tech:GetDamageSub(self.wtype)
    if rate >= 0 then
        damage = damage * (1 + rate)
    else
        damage = damage / (1 - rate)
    end
	
	return damage
end 

function class:GetSingleAttack()
	return self.attackBuff and self.singleAttack * (1 + self.attackBuff.data) or self.singleAttack
end 

function class:GetSingleDefence()
	return self.defenceBuff and self.singleDefence * (1 + self.defenceBuff.data) or self.singleDefence
end 

function class:GetSpeedScale()
	return self.slowDownBuff and 1 - self.slowDownBuff.data or 1
end 

function class:StartAttack(target)
	self.target = target
	self.doAttack = false
	self:SetState(class.State.attack)
end

function class:StartSpell(spell)
	self.currentSpell = spell
	self:SetState(class.State.spell)
	self.agent:StopMove()
	spell:Reset()
end 

function class:StartWait()
	self:SetState(class.State.wait)
end

function class:StartDie()
	if self.state ~= class.State.dead then
		if self.agent then
            self.agent:Remove()
		end
	    self:SetState(class.State.dead) 
	end
end

function class:StartMove(target)
	if target then 
		self.agent:SetTarget(target.agent)
	else
	    self.agent:SetTarget(nil)
	end 
	if self.agent:Run() then 
	    self:SetState(class.State.move)
		self.target = target
	    self.agent.locked = false
		return true
	end
end

function class:StartFaint(faintFrame)
	self:SetState(class.State.faint)
	self.faintFrame = faintFrame
	self.agent:StopMove()
end 

function class:Fainting()
	if self.currentStateIndex == self.faintFrame then 
		self:StartNextState()
	end
end 

function class:StartNextState()
	local target = self.army:GetNearestTarget(self)
    if target then 
		if self:IsAttackTargetValid(target) then
			self:StartAttack(target)
		else
			if not self:StartMove(target) then 
				self:StartWait()
			end
		end
    else 
        self:StartWait()
    end 
end

function class:SetState(state)
	self.agent.locked = true
	if state ~= class.State.spell then 
		self.currentSpell = nil
	end
	local oldState = self.state
	self.state = state
	self.onStateChanged:Handle(oldState, self.state)
	self.currentStateIndex = 0
end

function class:Win()
	self:SetState(class.State.win)
end

function class:Moving()
	self:SetX(BattleHelper.PathToEngine(self.agent.interpolateX))
	self:SetY(BattleHelper.PathToEngine(self.agent.interpolateY))

	self.disX = self.x - self.preX
	self.disY = self.y - self.preY
	
	self.preX = self.x
	self.preY = self.y

	if self.agent.moveAngleChange then 
		self.onMoveAngleChange:Handle()
		self.agent.moveAngleChange = false
	end 
	
	if not self.agent.running then
		if self.agent.locked or self.currentStateIndex > 20 then 
			self.agent:CheckCleanPath()
			self:StartNextState()
		end
	end
end


function class:Attacking()
	if not self.doAttack and self.currentStateIndex >= self.config.doFrame then
		self.doAttack = true
		if self.target then
			if self.trippleAttack and self.trippleAttack:Check() then 
				self:TrippleAttack(self.trippleAttack.data2)
			else 
				local attackDelayTime = 0
				if self.config:IsFarRange() then
					local distance =  MathAbs(self.x - self.target.x) + MathAbs(self.y - self.target.y)
					attackDelayTime = distance / self.config.weaponSpeed
					self.onStartWeaponAciton:Handle(attackDelayTime)
				end
				
				if attackDelayTime > 0 then 
					attackDelayTime = MathFloor(BattleHelper.FPS * attackDelayTime) + 1
				end
				table.insert(self.target.damageData, {self, self:GetDamageData(self.target), attackDelayTime, true})
			end 
		end
	elseif self.currentStateIndex >= self.config.totalFrame then
		if self.target and self:IsAttackTargetValid(self.target) then
			self:StartAttack(self.target)
		else
			self:StartNextState()
		end
	end
end

function class:TrippleAttack(data)
	local otherTargets = self.army:GetAttackValidTargets(self, 3)
	for _, target in ipairs(otherTargets) do 
		local distance =  MathAbs(self.x - target.x) + MathAbs(self.y - target.y)
		local attackDelayTime = distance / self.config.weaponSpeed
		self.onSpellLaunch:Handle(self.trippleAttack, {target = target, delay = attackDelayTime})
		
		attackDelayTime = MathFloor(BattleHelper.FPS * attackDelayTime) + 1
		table.insert(target.damageData, {self, data * self:GetDamageData(target), attackDelayTime})
	end
end  

function class:BounceAttack(data)
	local target = self.target.army:GetTargetInDistance(self.target, self.attackRange)
	if target then 
		local distance =  MathAbs(self.target.x - target.x) + MathAbs(self.target.y - target.y)
		local attackDelayTime = distance / self.config.weaponSpeed
		self.onSpellLaunch:Handle(self.bounceAttack, {target = target, delay = attackDelayTime})
		
		attackDelayTime = MathFloor(BattleHelper.FPS * attackDelayTime) + 1
		table.insert(target.damageData, {self, data * self:GetDamageData(target), attackDelayTime})
	end
end 

function class:Spelling()
	if self.currentStateIndex == self.currentSpell.doFrame then 
		self.currentSpell:Execute()
	elseif self.currentStateIndex >= self.currentSpell.totalFrame then
		self:StartNextState()
	end
end 

function class:LateUpdate()
	if #self.damageData > 0 then
		for i = #self.damageData, 1, -1 do 
			local damageData = self.damageData[i]
			if damageData[3] <= 0 then 
				local attackSource = damageData[1]
				self:Damage(attackSource, damageData[2], damageData[4])
				self.onDamageFromWarrior:Handle(attackSource, damageData[5]) 
				
				if self.hp <= 0 then
					self.damageData = {}
					self:StartDie()
					break
				else 
				    table.remove(self.damageData, i)
				end  
			else 
				damageData[3] = damageData[3] - 1
			end 
		end 
	end
end 


function class:Stating()
	if self.currentStateIndex > 2 then
		self:StartNextState()
	end
end

function class:IsFighting()
	return self.hp > 0
end

function class:IsAttacking()
	return self.state == class.State.attack
end

function class:IsMoving()
	return self.state == class.State.move
end

function class:IsWaiting()
	return self.state == class.State.wait
end

function class:IsSpelling()
	return self.state == class.State.spell
end 

function class:IsAttackTargetValid(target)
	local disX, disY = self:GetDistance(target)
	return target:IsFighting() and disX <= (self.attackRange + target.size * 0.5) and disY <= (self.attackRange + target.size * 0.5)
end

function class:GetDistance(target)
	local disX = MathAbs(target.x - self.x) - self.halfSize - target.halfSize 
	local disY = MathAbs(target.y - self.y) - self.halfSize - target.halfSize
	if disX < 0 then 
		disX = 0
	end
	
	if disY < 0 then 
		disY = 0
	end
	return disX, disY
end

--snap data
function class:GetSnap()
	local result = WarriorSnap.new()
	result.id = self.id
	result.gid = self.gid
	result.sourceId = self.sourceId
	result.x = self.x
	result.y = self.y
	
	result.state = self.state
	result.currentStateIndex = self.currentStateIndex
	result.faintFrame = self.faintFrame
	result.doAttack = self.doAttack

	if self.target then
		result.targetId = self.target.id
	end

	result.unitSnaps = GidPlayerData.GetSnap(self.gidPlayerDatas)
	
	--angel spell 
	if self.angelSpell then 
		result.angelCD = self.angelSpell.cd
	end 
	
	if self.worldBossSpell then
		result.worldBossCD = self.worldBossSpell.cd
	end
	
	--other spells 
	result.currentSpellId = self.currentSpell and self.currentSpell.gid 
	if self.spells then 
		result.spells = {}
		for _, v in pairs(self.spells) do
			table.insert(result.spells, v:GetSnap())
		end
	end
	
	--buff data 
	if self.defenceBuff then 
		result.defenceBuff = self.defenceBuff:GetSnap()
	end
	
	if self.attackBuff then 
		result.attackBuff = self.attackBuff:GetSnap()
	end
	
	if self.slowDownBuff then 
		result.slowDownBuff = self.slowDownBuff:GetSnap()
	end
	
	result.originalCount = self.originalCount

	return result
end


--For Attack and Damage 
function class:InitAttackData()
    self.gidPlayerDatas = {}         
	self.playerIds = {}
	
	self.damageData = {}
	self.damageSpells = {}

	self.count = 0
	
	self.hp = 0
	self.attack = 0
	self.defence = 0
	self.power = 0
	self.level = 0

	--tech 
	self.tech = TechData.new(self.wtype, self:GetAttackSideForTech())

	--spells 
	for _, v in ipairs(self.config.spells) do		--spell in config angel spell
		if v.effectGid == WarriorSpellEffectType.AngelSpell then
			self.angelSpell = AngelSpell.new(self, v)
			break
		elseif v.effectGid == WarriorSpellEffectType.WorldBossTrick then
			self.worldBossSpell = WorldBossSpell.new(self, v)
			break
		end
	end
end


function class:AddUnits(datas, init)
	local preCount = self.count
	
	for _, data in ipairs(datas) do
		local sourceId = data.sourceId
		local typeUnits = data.typeUnits
		for _, typeCount in ipairs(typeUnits) do
			if typeCount.count > 0 then 
				self:AddWarriorCount(sourceId, typeCount.gid, typeCount.count)
			end
		end

		local findPlayer = self:IsPlayerIn(sourceId)
		if not findPlayer then 
			table.insert(self.playerIds, sourceId)
		end
		
		if not self.asid then 
			self.asid = self.battleManager.users[sourceId].asid
		end
	end
		
	if not init then 
		self.onCountChange:Handle(self.count - preCount)
	else 
	    self.totalHp = self.hp
	end 
	
	if self.isPet then 
		self:RefreshCurrentPetCount()
	end
end 

function class:AddWarriorCount(sourceId, gid, count)
	local warriorConfig = BattleConfigManager.GetWarriorConfig(gid)
	local warriorLevel = warriorConfig.level
	
	if self.isPet then 
		--pet sepll 
		local petSpells = self.battleManager.pets[sourceId]
		if petSpells then 
			if not self.spells then 
				self.spells = {}
			end 
			
			for i = 1, #petSpells, 2 do 
				local spellConfig = BattleConfigManager.GetPetSpellConfig(petSpells[i], petSpells[i+1])
				local spell = self.spells[spellConfig.gid]
				if not spell then 
					spell = self:CreateSpell(spellConfig.gid, spellConfig.effectGid)
					self.spells[spellConfig.gid] = spell
				end
				spell:MixData(spellConfig, count, self.count)
			end 
		end 
	end 
	
	--gid player data 
	local playerData = self:FindGidPlayerData(gid)
	if not playerData then 
		playerData = GidPlayerData.new(gid, warriorLevel, warriorConfig)
		
		--update sorted gid 
		local insert = false
		for i = 1, #self.gidPlayerDatas do
			if warriorLevel < self.gidPlayerDatas[i].level then 
				table.insert(self.gidPlayerDatas, i, playerData)
				insert = true
				break
			end
		end
		
		if not insert then 
			table.insert(self.gidPlayerDatas, playerData)
		end
	end
	playerData:UpdateWarriorCount(sourceId, count)
	
	local addRate = count / (self.count + count)
	
	--tech
	local playerTech = self.battleManager.techs[sourceId]
	local techs
	
	if playerTech then
		techs = {}
		for i = 1, #playerTech, 2 do
			table.insert(techs, playerTech[i])
			table.insert(techs, playerTech[i + 1])
		end
	end
	
	local warriorSkills = self.battleManager.warriorSkills[sourceId]
	local checkRateMap
	if warriorSkills then 
		local configs = warriorSkills[self.wtype]
		if configs then 
			for _, conf in ipairs(configs) do 
				if BattleEffectGidMap[conf.gid] then 
					if not techs then
						techs = {}
					end
					
					table.insert(techs, conf.gid)
					table.insert(techs, conf.v1)
				else 
					if not checkRateMap then
						checkRateMap = {}
					end
					
					checkRateMap[conf.gid] = conf
				end
			end
		end
	end
	
	local addTech = TechData.new(self.wtype, self:GetAttackSideForTech())
	if self.battleManager.disableTech then 	--for pve
		addTech.wtype = nil
	end
	
	addTech:Affect(techs, warriorConfig.spells)
	TechData.MixTech(self.tech, addTech, addRate)
	
	self:CheckRateSkill(checkRateMap, addRate)
	
	--update hp attack defence
	local hp = warriorConfig.hp * count * addTech.hpScale
	local defence = warriorConfig.defence * count * addTech.defenceScale
	local attack = warriorConfig.attack * count * addTech.attackScale
	local power = warriorConfig.power * count
	local level = warriorConfig.level * count

	--total data 
	self.count = self.count + count
	self.hp = self.hp + hp
	self.defence = self.defence + defence
	self.attack = self.attack + attack
	self.power = self.power + power
	self.level = self.level + level 
	
	self.singleHp = self.hp / self.count
	self.singleDefence = self.defence / self.count
	self.singleAttack = self.attack / self.count
	self.singlePower = self.power / self.count	
	self.singleLevel = MathFloor(self.level / self.count)
end

function class:RefreshCurrentPetCount()
	self.currentPetData = nil
	
	for _, v in ipairs(self.gidPlayerDatas) do 
		if v.count > 0 then 
			self.currentPetData = v.datas
			break
		end
	end
end 

function class:FindGidPlayerData(gid)
	for _, data in ipairs(self.gidPlayerDatas) do 
		if data.gid == gid then 
			return data 
		end
	end
end 

--浼ゅ璁＄畻			闂伩 鏆村嚮 鍑忛�� 鐪╂檿 
function class:Damage(source, damage, checkRateSkill)
	if self.miss and self.miss:Check() then 
		self.onMiss:Handle()
	else 
		local isCritial = false
		if checkRateSkill and source.critical and source.critical:Check() then 
			damage = source.critical.data2 * damage
			isCritial = true
		end 
		
		self.hp = self.hp - damage
		
		if self.isWorldBoss then
			self.onDamageToWorldBoss:Handle(damage)
			if self.hp <= 0 then
				self.hp = 1
			end
		else
			if self.hp <= 0 then
				self.hp = 0
			end
		end
		
		--鍑忓皯鐨勪汉鏁�
		local deltaCount =  self.count - self.hp / self.singleHp 
		if source then 
			local attackDetail = source:GetAttackDetail(deltaCount)		--鏀诲嚮鑰呯殑浜烘暟
			local deadDetail = self:UpdateDamage(deltaCount)   			--琚敾鍑昏�呯殑浜烘暟
			self.onDamageForEachPlayer:Handle(attackDetail, deadDetail)
		end
		
		self:UpdateCount(-deltaCount, isCritial)
		
		if checkRateSkill then 
			if self.hp > 0 and not self:IsSpelling() then 
				if source.faint and source.faint:Check(self.isWorldBoss) then
					self:StartFaint(source.faint.data2 * BattleHelper.FPS)
				elseif source.slowDown and source.slowDown:Check() then 
					self:SetBuffData(WarriorSpellEffectType.SlowDown, source.slowDown.data2, BattleHelper.FPS)
				end 
			end 
			
			if source.bounceAttack then 
				source:BounceAttack(source.bounceAttack.data1)
			end
		end  
	end 
	
end

function class:UpdateCount(count, isCritial)
	self.count = self.count + count

	--update hp attack defence 
	self.hp = self.singleHp * self.count
	self.defence = self.singleDefence * self.count
	self.attack = self.singleAttack * self.count
	self.power = self.singlePower * self.count
	self.level = self.singleLevel * self.count
	
	self.onCountChange:Handle(count, isCritial)
end 


function class:UpdateDamage(subCount)
	local deadData = {}        --sourceId1 ---gid1 count  
	                                       ---gid2 count 
	                                       ---gid3 count
	
	for _, playerData in ipairs(self.gidPlayerDatas) do 
		if playerData.count > 0 then 
			subCount = self:UpdateDamageForEachPlayer(playerData, subCount, deadData)
			if subCount <= 0 then 
				break
			end
		end 
	end 

	return deadData
end 

function class:UpdateDamageForEachPlayer(playerData, subCount, deadData)
	local gidCount = playerData.count
	local datas = playerData.datas
	local gid = playerData.gid
	
	local leftCount = 0
	if subCount > gidCount then 
		leftCount = subCount - gidCount
		subCount = gidCount
	end  
	
	local removeSourceIds = {}
	if self.isPet then 		--pet one by one 
		for sourceId, count in pairs(datas) do
			local deltaCount = subCount >= count and count or subCount 
			count = count - deltaCount
			if self.hp == 0 then
				count = 0
			end
			
			if count <= 0 then 
				table.insert(removeSourceIds, sourceId)
			else 
				playerData:UpdateWarriorCount(sourceId, -deltaCount)
			end  
			
			--dead data
			if not deadData[sourceId] then 
				deadData[sourceId] = {}
			end
			
			local deadCount = deadData[sourceId][gid] or 0
			deadCount = deadCount + deltaCount
			deadData[sourceId][gid] = deadCount
			
			subCount = subCount - deltaCount 
			if subCount <= 0 then 
				break
			end
		end
	else 
		for sourceId, count in pairs(datas) do
			local deltaCount = (count / gidCount) * subCount
			count = count - deltaCount
			if self.hp == 0 then
				count = 0
			end
			
			if count <= 0 then 
				table.insert(removeSourceIds, sourceId)
			else 
				playerData:UpdateWarriorCount(sourceId, -deltaCount)
			end  
			
			--dead data
			if not deadData[sourceId] then 
				deadData[sourceId] = {}
			end
			
			local deadCount = deadData[sourceId][gid] or 0
			deadCount = deadCount + deltaCount
			deadData[sourceId][gid] = deadCount
		end
	end  
	
	if #removeSourceIds > 0 then
		for _, sourceId in ipairs(removeSourceIds) do
		    playerData:RemovePlayer(sourceId)
		end
		
		if self.isPet and playerData.count == 0 then 
			self:RefreshCurrentPetCount()
		end
	end
	
	return leftCount
end

function class:GetAttackDetail(deltaCount)
    local result = {}        --sourceId1 
										-- gid1 count
	                                    -- gid2 count 
	                                    -- gid3 count
	local totalAttack = 0
	for _, playerDatas in ipairs(self.gidPlayerDatas) do
	    totalAttack = totalAttack + playerDatas.attack
	end
	
	if totalAttack > 0 then 
		for _, playerDatas in ipairs(self.gidPlayerDatas) do
			local configAttack = playerDatas.config.attack
			local gid = playerDatas.config.gid
			
			for sourceId, count in pairs(playerDatas.datas) do
				local attack = count * configAttack
				local count = deltaCount * attack / totalAttack 
				self:AddAttackData(sourceId, gid, count, result)
			end
		end
	end

	return result
end

function class:AddAttackData(sourceId, gid, kill, result)
	if not result[sourceId] then 
		result[sourceId] = {}
	end
	
	if not result[sourceId][gid] then 
		result[sourceId][gid] = kill
	else 
	    result[sourceId][gid] = result[sourceId][gid] + kill
	end 
end

function class:GetNearWeight()
	local result = self.power / 1000000000
	if not self.config:IsFarRange() then 
		if self.wtype == WarriorType.Footman then 
			result = result + 2000000000000
		else 
			result = result + 1000000000000
		end
	end
	return result
end

function class:GetFarWeight()
	local result = self.power / 1000000000
	if self.config:IsFarRange() then 
		result = result + 1000000000000
	end
	return result
end

--create spell 
function class:CreateSpell(gid, effectGid)
	local spell
	if effectGid == WarriorSpellEffectType.SingleDamage then 
		spell = SingleDamageSpell.new(self, gid)
		
	elseif effectGid == WarriorSpellEffectType.AllDamage then 
		spell = AllDamageSpell.new(self, gid)
	else
		spell = AddBuffSpell.new(self, gid)
	end
	
	if not self.spells then 
		self.spells = {}
	end
	self.spells[gid] = spell
	
	return spell 
end

--create rate status 
function class:CheckRateSkill(checkRateMap, addRate)
	for _, v in pairs(WarriorRateEffectMap) do
		local skillConfig = checkRateMap and checkRateMap[v] or nil
		self:CreateRateSkill(skillConfig, v, addRate)
	end
end

function class:CreateRateSkill(skillConfig, gid, addRate)
	local check
	local rate = 1 - addRate
	
	if skillConfig then
		local skill = RateSkill.new(skillConfig, self)
		if gid == WarriorSpellEffectType.Faint then
			local oldData = self.faint and self.faint.data1 or 0 
			skill.data1 = skill.data1 * addRate + oldData * rate
			self.faint = skill
			
		elseif gid == WarriorSpellEffectType.Miss then 
			local oldData = self.miss and self.miss.data1 or 0 
			skill.data1 = skill.data1 * addRate + oldData * rate
			self.miss = skill
			
		elseif gid == WarriorSpellEffectType.Critical then
			local oldData = self.critical and self.critical.data1 or 0 
			skill.data1 = skill.data1 * addRate + oldData * rate
			self.critical = skill
			
		elseif gid == WarriorSpellEffectType.SlowDown then 
			local oldData = self.slowDown and self.slowDown.data1 or 0 
			skill.data1 = skill.data1 * addRate + oldData * rate
			self.slowDown = skill
			
		elseif gid == WarriorSpellEffectType.BounceAttack then 
			local oldData = self.bounceAttack and self.bounceAttack.data1 or 0 
			skill.data1 = skill.data1 * addRate + oldData * rate
			self.bounceAttack = skill
			
		elseif gid == WarriorSpellEffectType.TrippleAttack then 
			local oldData = self.trippleAttack and self.trippleAttack.data1 or 0 
			skill.data1 = skill.data1 * addRate + oldData * rate
			self.trippleAttack = skill
			
		elseif gid == WarriorSpellEffectType.AngelSpellBuff then 
			local oldData = self.angelSpellBuff and self.angelSpellBuff.data1 or 0 
			skill.data1 = skill.data1 * addRate + oldData * rate
			self.angelSpellBuff = skill
		end 
	else
		if gid == WarriorSpellEffectType.Faint and self.faint then
			self.faint.data1 = self.faint.data1 * rate			
		elseif gid == WarriorSpellEffectType.Miss and self.miss then 
			self.miss.data1 = self.miss.data1 * rate
		elseif gid == WarriorSpellEffectType.Critical and self.critical then
			self.critical.data1 = self.critical.data1 * rate
		elseif gid == WarriorSpellEffectType.SlowDown and self.slowDown then 
			self.slowDown.data1 = self.slowDown.data1 * rate
		elseif gid == WarriorSpellEffectType.BounceAttack and self.bounceAttack then 
			self.bounceAttack.data1 = self.bounceAttack.data1 * rate
		elseif gid == WarriorSpellEffectType.TrippleAttack and self.trippleAttack then 
			self.trippleAttack.data1 = self.trippleAttack.data1 * rate
		elseif gid == WarriorSpellEffectType.AngelSpellBuff and self.angelSpellBuff then 
			self.angelSpellBuff.data1 = self.angelSpellBuff.data1 * rate
		end
	end
end

return class
