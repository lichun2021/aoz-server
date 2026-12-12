require 'battle/server/Global'

BattleSnap = class()
function BattleSnap:ctor(mp)
	if mp then
		self:FromMp(mp)
	end
end

function BattleSnap:FromMp(mp)
	self.itemId = mp.item_id
	
	self.frameCount = mp.frame_c
	self.timeNotCounted = mp.time_nc
	self.startTime = mp.start_t
	self.randomSeed = mp.r_s
	
	self.armies = {}
	for key, value in ipairs(mp.armies) do
		table.insert(self.armies, ArmySnap.new(value))
	end
end

function BattleSnap:ToMp()
	local mp = {}
	
	mp.frame_c = self.frameCount	
	mp.item_id= self.itemId
	mp.time_nc = self.timeNotCounted
	mp.r_s = self.randomSeed
	
	mp.armies = {}
	for _, army in ipairs(self.armies) do
		table.insert(mp.armies, army:ToMp())
	end
	return mp
end

-------------------------------------------
ArmySnap = class()
function ArmySnap:ctor(mp)
	if mp then
		self:FromMp(mp)
	end
end

function ArmySnap:FromMp(mp)
	self.id = mp.id
	self.sourceId = mp.source
	self.state = mp.stat
	
	self.warriorSnaps = {}
	for key, value in ipairs(mp.warrs) do
		table.insert(self.warriorSnaps, WarriorSnap.new(value))
	end
end

function ArmySnap:ToMp()
	local mp = {}
	mp.id = self.id
	mp.source = self.sourceId
	mp.stat = self.state
	mp.warrs = {}
	
	for _, warriorSnap in ipairs(self.warriorSnaps) do
		table.insert(mp.warrs, warriorSnap:ToMp())
	end
	return mp
end

---------------------------------------
-- warrior snap 
WarriorSnap = class()
function WarriorSnap:ctor(mp)
	if mp then
		self:FromMp(mp)
	end
end

function WarriorSnap:Initiate(x, y, unitSnaps)
	self.gid = unitSnaps[1].typeUnits[1].gid
	self.model = BattleConfigManager.GetWarriorConfig(self.gid).model 
	self.x = x
	self.y = y
	self.unitSnaps = unitSnaps
end

function WarriorSnap:FromMp(mp)
	self.id = mp.id
	self.state = mp.state
	self.currentStateIndex = mp.c_stat
	self.x = mp.x
	self.y = mp.y
	self.targetId = mp.tar
	self.faintFrame = mp.ftf
	self.doAttack = mp.doa
	
	local unitSnaps = {}
	
	for sourceId, soldiers in pairs(mp.so) do
		local unitSnap = {}
		unitSnap.sourceId = sourceId
		unitSnap.typeUnits = {}
		for gid, count in pairs(soldiers) do 
			table.insert(unitSnap.typeUnits, {gid = gid, count = count})
		end
		table.insert(unitSnaps, unitSnap)
	end
	
	self.unitSnaps = unitSnaps
	self.gid = unitSnaps[1].typeUnits[1].gid
	self.model = BattleConfigManager.GetWarriorConfig(self.gid).model 
	
	self.angelCD = mp.ang_cd
	self.currentSpellId = mp.cur_spid
	self.spells = mp.spells 
	self.attackBuff = mp.atk_buf
	self.defenceBuff = mp.def_buf
	self.slowDownBuff = mp.sld_buf
	return result
	
end

function WarriorSnap:ToMp()
	local mp = {}
	mp.id = self.id
	mp.gid = self.gid
	mp.state = self.state
	mp.c_stat = self.currentStateIndex
	mp.x = self.x
	mp.y = self.y
	mp.tar = self.targetId
	mp.ftf = self.faintFrame
	mp.doa = self.doAttack

	local soldierData = {}
	for _, unitSnap in ipairs(self.unitSnaps) do
		if #unitSnap.typeUnits > 0 then
			soldierData[unitSnap.sourceId] = {}
			for _, unit in ipairs(unitSnap.typeUnits) do 
				soldierData[unitSnap.sourceId][unit.gid] = unit.count
			end
		end
	end
	mp.so = soldierData
	
	mp.ang_cd = self.angelCD 
	mp.cur_spid = self.currentSpellId
	mp.spells = self.spells
	mp.atk_buf = self.attackBuff
	mp.def_buf = self.defenceBuff
	mp.sld_buf = self.slowDownBuff
	return mp
end


--------------------------------------------------
-- unit snap	
UnitSnap = class()
function UnitSnap:ctor(mp)
	if mp then
		self:FromMp(mp)
	end
end

function UnitSnap:FromMp(mp)
	self.sourceId = mp.sid
	--type count , type cout
	self.typeUnits = mp.tu
end

function UnitSnap:GetModel() 
	return BattleConfigManager.GetWarriorConfig(self.gid).model
end

-----------------------------------------------------
