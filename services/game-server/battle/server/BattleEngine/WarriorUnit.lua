require 'battle/server/Global'


TypeUnit = class()
function TypeUnit:ctor(snap, warrior, tech)
	self.config = BattleConfigManager.GetWarriorConfig(snap.gid)
	self.warrior = warrior
	self.gid = snap.gid
	self.wtype = self.config.wtype
	
	--�Ƽ�
	self.hpScale = 1
	self.attackScale = 1
	self.defenceScale = 1
	if tech then
		for i = 1, #tech, 2 do
			local techGid = tech[i]
			local techData = tech[i+1]
			BattleTechs.AffectWarrior(techGid, techData / 1000, self)
		end
	end 
	

	self.damageToMap = {
        [WarriorType.Footman] = 1,
		[WarriorType.Knight] = 1,
		[WarriorType.Archer] = 1,
		[WarriorType.Mage] = 1,
		[WarriorType.Ghost] = 1, 	
	}
	
	self.damageFromMap = {
        [WarriorType.Footman] = 1,
		[WarriorType.Knight] = 1,
		[WarriorType.Archer] = 1,
		[WarriorType.Mage] = 1,
		[WarriorType.Ghost] = 1, 	
	}
	
	--�Լ��ı������ܼӳ�
	local spellDatas = self.config.spellDatas
	if spellDatas then 
		for i = 1, #spellDatas, 2 do
			local gid = spellDatas[i]
			local data = spellDatas[i+1]
			BattleTechs.AffectWarrior(gid, data, self)
		end
	end 
	
	--print("warrior data : " ..snap.gid .. "," .. self.hpScale .. "," .. self.attackScale .. "," .. self.defenceScale)
	
	self.baseHp = self.config.hp * self.hpScale
	self.baseAttack = self.config.attack * self.attackScale
	self.baseDefence = self.config.defence * self.defenceScale
	self.basePower = self.config.power

	self.gid = snap.gid
	self.count = snap.count
	self.attack = self.count * self.baseAttack
	self.defence = self.count * self.baseDefence
	self.power = self.count * self.basePower

	if snap.hp then
		self.hp = snap.hp
	else 
		self.hp = self.baseHp * self.count
	end 
end

function TypeUnit:IsAttackSide()
	return self.warrior:IsAttackSide()
end 

function TypeUnit:Add(addCount)
	self.hp = self.hp + self.baseHp * addCount
	self.count = math.floor(self.hp / self.baseHp)
	self.attack = self.count * self.baseAttack
	self.defence = self.count * self.baseDefence
	self.power = self.count * self.basePower
end 

function TypeUnit:Damage(damage, sourceType)
	damage = damage * self:GetDamageSub(sourceType) 
	local delta = damage >= self.hp and self.hp or damage
	local leftDamage = damage - delta 
	self.hp = self.hp - delta
	local preCount = self.count
	if self.hp <= 0 then 
		self.hp = 0
		self.count = 0
		self.attack = 0
	else 
		self.count = math.floor(self.hp / self.baseHp)
		if self.count < 1 then         --at least one 
			self.count  = 1
		end
		self.attack = self.count * self.baseAttack
		self.defence = self.count * self.baseDefence
	end 
	
	return leftDamage, preCount - self.count
end

function TypeUnit:GetAttack(targetType)
	if self.damageToMap[targetType] then 
		return self.attack * self.damageToMap[targetType]
	end
	return self.attack
end

function TypeUnit:GetDamageSub(sourceType)
	if not self.damageFromMap[sourceType] then
		return 1
	end
	return self.damageFromMap[sourceType]
end 

function TypeUnit:GetSnap()
	local result = {}
	result.gid = self.gid
	result.hp = self.hp
	result.count = self.count
	return result
end 

WarriorUnit = class()

function WarriorUnit:ctor(warrior, unitSnap, tech)
	self.warrior = warrior
	self.sourceId = unitSnap.sourceId
	self.isDead = false
	self.tech = tech
	self.typeUnits = {}
	self:AddUnitData(unitSnap.typeUnits)
	
	self.deadCount = 0
end

function WarriorUnit:AddUnitData(typeUnits)
	for i = 1, #typeUnits do
		local snap = typeUnits[i]		
		
		local gid = snap.gid
		local find = false
		for j = 1, #self.typeUnits do
			local typeUnit = self.typeUnits[j]
			if typeUnit.gid == gid then 
				typeUnit:Add(snap.count)
				find = true 
				break
			end
		end
		
		if not find then 
			table.insert(self.typeUnits, TypeUnit.new(snap, self.warrior, self.tech))
		end
	end
	
	-- ������ߵ�����
	table.sort(self.typeUnits, 
		function(u1, u2) 
			return u1.config.level > u2.config.level
		end)

	self:UpdateData()
end

function WarriorUnit:UpdateData() 
	self.hp = 0
	self.attack = 0
	self.defence = 0
	self.count = 0
	self.power = 0
	self.attackDetail = {}
	
	for i = 1, #self.typeUnits do
		local unit = self.typeUnits[i]
		self.hp = self.hp + unit.hp
		self.attack = self.attack + unit.attack
		self.defence = self.defence + unit.defence
		self.count = self.count + unit.count
		self.power = self.power + unit.power
		self.attackDetail[unit.gid] = unit.attack
	end 
end


function WarriorUnit:Damage(damage, sourceType)
	local record = {}
	
	--�ɵ͵���
	for i = #self.typeUnits, 1, -1 do
		local unit = self.typeUnits[i]
		local killCount = 0
		damage, killCount = unit:Damage(damage, sourceType)
		
		--damage unit 
		record[unit.gid] = killCount
		
		--unit hp
		if unit.hp == 0 then 
			table.remove(self.typeUnits)			--������ɵ���
		end
		
		if damage == 0 then 
			break
		end
	end
	
	self:UpdateData()
	
	return record
end

function WarriorUnit:GetAttack(wtype)
	local attack = 0
	for _, unit in ipairs(self.typeUnits) do
        attack = attack + unit:GetAttack(wtype)
	end
	return attack
end

function WarriorUnit:IsDead()
	return self.isDead
end

function WarriorUnit:GetSnap()
	local result = UnitSnap.new()
	result.sourceId = self.sourceId
	result.typeUnits = {}
	
	for i = 1, #self.typeUnits do
		table.insert(result.typeUnits, self.typeUnits[i]:GetSnap())
	end
	
	return result
end
