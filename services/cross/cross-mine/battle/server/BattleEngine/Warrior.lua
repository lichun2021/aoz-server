require 'battle/server/BattleEngine/BattleGlobal'
require 'battle/server/BattleEngine/Configs/SoldierPassiveSkillConfig'
require 'battle/server/BattleEngine/BioTechSpell'
require 'battle/server/BattleEngine/WarriorSpell'
require 'battle/server/BattleEngine/WarriorArmorSkill'

require 'battle/server/BattleEngine/Titan/TitanSpell'
require 'battle/server/BattleEngine/Titan/TitanSpell_Bison'
require 'battle/server/BattleEngine/Titan/TitanSpell_Empress'
require 'battle/server/BattleEngine/Titan/TitanSpell_Plus'
require 'battle/server/BattleEngine/Titan/TitanSpell_Equip'

require 'battle/server/BattleEngine/WarPlane/WarPlaneSpell'
require 'battle/server/BattleEngine/WarPlane/WarPlaneSpell_Misc'

local BattleRandom = require 'battle/server/BattleEngine/BattleRandom'

local TitanSpellClass = {
	[TitanSpellType.Empress_DefaultAttack] = TitanSpell_DefaultAttack,
	[TitanSpellType.Empress_AddBuff] = TitanSpell_EmpressAddBuff,
	[TitanSpellType.Empress_Blood] = TitanSpell_EmpressBlood,
	[TitanSpellType.Empress_Tail] = TitanSpell_EmpressTail,

	[TitanSpellType.Bison_DefaultAttack] = TitanSpell_DefaultAttack,
	[TitanSpellType.Bison_Laser] = TitanSpell_BisonLaser,
	[TitanSpellType.Bison_Shield] = TitanSpell_BisonShield,
	[TitanSpellType.Bison_Charge] = TitanSpell_BisonCharge,

	[TitanSpellType.Empress_AddBuff_Plus] = TitanSpell_EmpressAddBuff_Plus,
	[TitanSpellType.Empress_Blood_Plus] = TitanSpell_EmpressBlood_Plus,
	[TitanSpellType.Bison_Laser_Plus] = TitanSpell_BisonLaser_Plus,
	--[TitanSpellType.Bison_Charge_Plus] = TitanSpell_BisonCharge_Plus,

	[TitanSpellType.Bison_RuinLighting_Equip] = TitanSpell_BisonRuinLightingEquip,
	[TitanSpellType.Bison_Thor_Equip] = TitanSpell_BisonThorEquip,
	[TitanSpellType.Bison_PowerReduce_Equip] = TitanSpell_BisonPowerReduceEquip,
	[TitanSpellType.Empress_FrontBlood_Equip] = TitanSpell_EmpressFrontBlood_Equip,
	[TitanSpellType.Empress_SubDamage_Equip] = TitanSpell_EmpressSubDamage_Equip,
	[TitanSpellType.Empress_AddTail_Equip] = TitanSpell_EmpressAddTail_Equip,
}

local WarPlaneSpellClass = {
	[WarPlaneSpellType.DefaultAttack] = WarPlaneSpell_DefaultAttack,
	[WarPlaneSpellType.AttackTwoMore] = WarPlaneSpell_AttackTwoMore,
	[WarPlaneSpellType.Robot] = WarPlaneSpell_Robot,

	[WarPlaneSpellType.AttackCrit] = WarPlaneSpell_AttackCrit,

	[WarPlaneSpellType.MSBomb] = WarPlaneSpell_MSBomb,
	[WarPlaneSpellType.MS_Master] = WarPlaneSpell_MS_Master,
	[WarPlaneSpellType.MSBomb_MSRate] = WarPlaneSpell_MSBomb_MSRate,
	[WarPlaneSpellType.MS_SubAttack] = WarPlaneSpell_MS_SubAttack,

	[WarPlaneSpellType.LockLaser] = WarPlaneSpell_LockLaser,
	[WarPlaneSpellType.LockLaser_OneMore] = WarPlaneSpell_LockLaser_OneMore,
	[WarPlaneSpellType.MSCount_AddAttack] = WarPlaneSpell_MSCount_PlaneAttack,

}


local pairs = BattlePairs

---@class BattleEngineBuff
local Buff = class()
function Buff:ctor()
	self.count = 0
	self.leftFrame = 0
end

---@class BattleEngineBuffManager
local BuffManager = class()
function BuffManager:ctor(owner)
	---@type table<number, BattleEngineBuff>
	self.buffs = {}
	---@type table<number, number>
	self.effects = {}
	self.owner = owner

	---@type table<number, BattleEngineBuff>
	self.buffsMix = {}

	self.isPvp = self.owner.battleManager.isPvp
end

function BuffManager:AddBuff(buffgid, caster)
	local buffconfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffgid)
	if BuffEffectGid.AddShield == buffconfig.effectid then
		self.owner.shield = self.owner.shield + (caster.attack * buffconfig.effectValue)
	else
		--logYellow('received: ' .. buffconfig:GetDesc())
		local buff = self.buffs[buffgid]
		if not buff then
			buff = Buff.new()
			buff.config = buffconfig
			self.buffs[buffgid] = buff
		end

		if not self.effects[buffconfig.effectid] then
			self.effects[buffconfig.effectid] = 0
		end

		if (0 == buffconfig.multiCount) or (buff.count < buffconfig.multiCount) then
			buff.count = buff.count + 1
			self.effects[buffconfig.effectid] = self.effects[buffconfig.effectid] + buffconfig:GetEffectValue(self.isPvp)
		end

		if 0 < buffconfig.lastFrame then
			buff.leftFrame = buffconfig:GetLastFrame(self.isPvp)
		else
			buff.leftFrame = 1
		end

		self:UpdateBuffValue(buffconfig.effectid)
	end

	self.owner.onBuffAdd:Handle(buffconfig.effectid)
end

local BuffDamageDelay = {
	[ArmyMiscSpell_50397452_BuffGid] = 20,
}

function BuffManager:AddBuffMix(buffGid, effectGids, effectValues, lastFrame, caster, replace)
	local buff = self.buffsMix[buffGid]
	if not buff or replace then
		buff = Buff.new()
		buff.gid = buffGid
		buff.effectValues = {}
		buff.count = 0
		self.buffsMix[buffGid] = buff
	end

	local buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid)
	if not buffConfig or ((0 == buffConfig.multiCount) or (buff.count < buffConfig.multiCount)) then
		buff.count = buff.count + 1
		for i = 1, #effectGids do
			local effectGid = effectGids[i]
			if effectGid == BuffEffectGid.AddShield then
				self.owner.shield = self.owner.shield + effectValues[effectGid] * caster.attack
				self.owner.onBuffAdd:Handle(effectGid)

			elseif effectGid == BuffEffectGid.Damage then
				buff.checkFrame = 0
				if not buff.damage then
					buff.damage = 0
				end
				buff.damage = buff.damage + effectValues[effectGid] * caster:GetDamageData(self.owner)
				buff.Update = function()
					if buff.checkFrame == 0 then
						buff.checkFrame = BattleHelper.FPS
						self.owner:ReceiveDamage(caster, {damage = buff.damage, delay = BuffDamageDelay[buffGid] or 1})
					else
						buff.checkFrame = buff.checkFrame - 1
					end
				end

				--for client
				--self.owner.onBuffAdd:Handle(effectGid, buffGid)		--damage buff warrior type
				--for client end
			else
				local validEffectGid = BuffEffectGid.ConvertValidBuff(effectGid, self.owner.wtype)
				if validEffectGid then
					if not self.effects[validEffectGid] then
						self.effects[validEffectGid] = 0
					end
					if not buff.effectValues[validEffectGid] then
						buff.effectValues[validEffectGid] = 0
					end

					self.effects[validEffectGid] = self.effects[validEffectGid] + effectValues[effectGid]
					buff.effectValues[validEffectGid] = buff.effectValues[validEffectGid] + effectValues[effectGid]
					self:UpdateBuffValue(validEffectGid)
					self.owner.onBuffAdd:Handle(validEffectGid, effectValues[effectGid])
				end
			end

		end

		buff.leftFrame = lastFrame
	end

end


function BuffManager:RemoveBuffMix(gid)
	local buff = self.buffsMix[gid]
	if buff then
		for effectGid, value in pairs(buff.effectValues) do
			self.effects[effectGid] = self.effects[effectGid] - value
			if self:UpdateBuffValue(effectGid) == 0 then
				self.owner.onBuffRemove:Handle(effectGid)
			end
		end
		self.buffsMix[gid] = nil
	end
end

function BuffManager:UpdateBuffValue(buffEffect)
	local deltaValue = self:GetBuffValue(buffEffect)
	if buffEffect == BuffEffectGid.SpeedUp then
		self.owner.buff_speed = deltaValue + 1

	elseif buffEffect == BuffEffectGid.AttackUp then
		self.owner.buff_attack = deltaValue

	elseif buffEffect == BuffEffectGid.DamageResistUp then
		self.owner.buff_damageResist = deltaValue

	elseif buffEffect == BuffEffectGid.DefenceUp then
		self.owner.buff_defence = deltaValue

	elseif buffEffect == BuffEffectGid.DamageReduce then
		self.owner.buff_damageReduce = deltaValue

	elseif buffEffect == BuffEffectGid.DamagedAdd then
		self.owner.buff_damagedAdd = deltaValue

	elseif buffEffect == BuffEffectGid.BanSkill then
		self.owner.buff_banSkill = deltaValue > 0 and true or false

	elseif buffEffect == BuffEffectGid.HpUp then
		if self.owner.isTitan or self.owner.isWarPlane then
			self.owner.hp = self.owner.hp / self.owner.buff_hp
			self.owner.totalHp = self.owner.totalHp / self.owner.buff_hp
			self.owner.buff_hp = deltaValue + 1
			self.owner.hp = self.owner.hp * self.owner.buff_hp
			self.owner.totalHp = self.owner.totalHp * self.owner.buff_hp
		else
			self.owner.singleHp = self.owner.singleHp / self.owner.buff_hp
			self.owner.totalHp = self.owner.totalHp / self.owner.buff_hp
			self.owner.buff_hp = deltaValue + 1
			self.owner.singleHp = self.owner.singleHp * self.owner.buff_hp
			self.owner.hp = self.owner.singleHp * self.owner.count
		end

	end

	return deltaValue
end

function BuffManager:Update()
	for _,buff in pairs(self.buffs) do
		if 0 < buff.config.lastFrame and 0 < buff.count then
			if 0 >= buff.leftFrame then
				self.effects[buff.config.effectid] = self.effects[buff.config.effectid] - buff.config:GetEffectValue(self.isPvp) * buff.count
				buff.count = 0
				self:UpdateBuffValue(buff.config.effectid)
				self.owner.onBuffRemove:Handle(buff.config.effectid)
			else
				buff.leftFrame = buff.leftFrame - 1
			end
		end
	end

	for _,buff in pairs(self.buffsMix) do
		if buff.leftFrame > 0 then
			buff.leftFrame = buff.leftFrame - 1
			if buff.leftFrame == 0 then
				self:RemoveBuffMix(buff.gid)
			else
				if buff.Update then
					buff.Update()
				end
			end
		end
	end
end

function BuffManager:GetBuffValue(buffeffect)
	return (self.effects[buffeffect] or 0)
end

-- key : playerid 
-- data {warrior, count}
local GidPlayerData = class()
function GidPlayerData:ctor(gid, level, config)
	self.gid = gid 
	self.level = level
	self.config = config

	self.bindGid = {}
	self.datas = {}
	
	self.count = 0
	self.attack = 0
	self.titanWpHp = {}
end

function GidPlayerData:GetCopyData()
	local result = {}
	result.datas = {}
	for k, v in pairs(self.datas) do 
		result.datas[k] = v
	end
	
	result.config = self.config
	result.attack = self.attack
	result.count = self.count
	result.bindGid = self.bindGid
	
	return result
end

function GidPlayerData:UpdateTitanWpHp(sourceId, hp)
	local tHP = self.titanWpHp[sourceId] or 0
	tHP = tHP + hp
	self.titanWpHp[sourceId] = tHP
end

function GidPlayerData:GetTitanWpHp(sourceId, setNull)
	local hp = self.titanWpHp[sourceId]
	if setNull then
		self.titanWpHp[sourceId] = nil
	end
	return hp or 0
end

function GidPlayerData:UpdateWarriorCount(sourceId, count)
	local warriorCount = self.datas[sourceId] or 0
	warriorCount = warriorCount + count
	if warriorCount < 0 then 
		warriorCount = 0
	end
	self.datas[sourceId] = warriorCount 
	
	self.count = self.count + count
	if self.count < 0 then
		self.count = 0
	end
	self.attack = self.config.attack * self.count
end

function GidPlayerData:RemovePlayer(sourceId)
	if self.datas[sourceId] then 
		local count = self.datas[sourceId]
		self.datas[sourceId] = nil
		self.count = self.count - count
		if self.count < 0 then
			self.count = 0
		end
		if #self.datas == 0 and self.count < 1e-5 then --����ĵ�������Ҫ�Ƿ�ֹ�������������µĲ�һ��
			self.count = 0
		end		
		self.attack = self.config.attack * self.count
	end
end


--player tech 
local TechData = class()
function TechData:ctor(rowType, isAttackSide, warriorType, isPvp)
	self.rowType = rowType
	self.isAttackSide = isAttackSide
	self.warriorType = warriorType
	self.isPvp = isPvp
	
	self.attackScale = 0
	self.defenceScale = 0
	self.hpScale = 0

	self.attack = 0		--
	self.defence = 0
	self.hp = 0

	self.accuracy = 0
	self.critical = 0
	
	self.damageToMap = WarriorType2Map.new(true)
	
	self.damageFromMap = WarriorType2Map.new(true)

	self.evadeValueToMap = WarriorType2Map.new(true)
	self.evadeToMap = WarriorType2Map.new(true)

	--�ƶ�ʱ
	self.damageFromRate_Moving = 0
end


function TechData:GetAttackScale2Types()
	if not self.attackScale2Types then
		self.attackScale2Types = DWarriorType.CreateWarriorTypeMap_Normal()
	end
	return self.attackScale2Types
end

function TechData:GetSubAttacker2Types()
	if not self.subAttacker2Types then
		self.subAttacker2Types = DWarriorType.CreateWarriorTypeMap_Normal()
	end
	return self.subAttacker2Types
end

function TechData:GetDefenceScale2Types()
	if not self.defenceScale2Types then
		self.defenceScale2Types = DWarriorType.CreateWarriorTypeMap_Normal()
	end
	return self.defenceScale2Types
end

function TechData:GetSubDefender2Types()
	if not self.subDefender2Types then
		self.subDefender2Types = DWarriorType.CreateWarriorTypeMap_Normal()
	end
	return self.subDefender2Types
end

function TechData:Affect(tech, count)
	if tech then
		for techGid, techData in pairs(tech) do
			BattleTechs.Affect(techGid, techData, self, count)
		end

		if not DWarriorType.IsTitanOrWP(self.warriorType) then
			self.hpScale = BattleTechs.ConvertAHD(self.hpScale, self.isPvp)
			if self.attackScale2Types then
				for t, v in pairs(self.attackScale2Types) do
					self.attackScale2Types[t] = self.attackScale2Types[t] + self.attackScale
				end
			end
			self.attackScale = BattleTechs.ConvertAHD(self.attackScale, self.isPvp)
			if self.attackScale2Types then
				for t, v in pairs(self.attackScale2Types) do
					self.attackScale2Types[t] = BattleTechs.ConvertAHD(v, self.isPvp)
				end
			end

			if self.defenceScale2Types then
				for t, v in pairs(self.defenceScale2Types) do
					self.defenceScale2Types[t] = self.defenceScale2Types[t] + self.defenceScale
				end
			end

			self.defenceScale = BattleTechs.ConvertAHD(self.defenceScale, self.isPvp)

			if self.defenceScale2Types then
				for t, v in pairs(self.defenceScale2Types) do
					self.defenceScale2Types[t] = BattleTechs.ConvertAHD(v, self.isPvp)
				end
			end

			if self.subAttacker2Types then
				for t, v in pairs(self.subAttacker2Types) do
					self.subAttacker2Types[t] = BattleTechs.ConvertSubADRate(v)
				end
			end

			if self.subDefender2Types then
				for t, v in pairs(self.subDefender2Types) do
					self.subDefender2Types[t] = BattleTechs.ConvertSubADRate(v)
				end
			end
		end
	end
end


function TechData.MixTech(tech, addTech, addRate)
	local rate = 1 - addRate

	tech.damageToMap:AddMap(rate, addTech.damageToMap, addRate)

	tech.damageFromMap:AddMap(rate, addTech.damageFromMap, addRate)

	if tech.subAttacker2Types or addTech.subAttacker2Types then
		local subAttacker2Types = tech:GetSubAttacker2Types()
		local add_subAttacker2Types = addTech:GetSubAttacker2Types()

		for t, _ in pairs(subAttacker2Types) do
			subAttacker2Types[t] = subAttacker2Types[t] * rate + add_subAttacker2Types[t] * addRate
		end
	end

	if tech.subDefender2Types or addTech.subDefender2Types then
		local subDefender2Types = tech:GetSubDefender2Types()
		local add_subDefender2Types = addTech:GetSubDefender2Types()

		for t, _ in pairs(subDefender2Types) do
			subDefender2Types[t] = subDefender2Types[t] * rate + add_subDefender2Types[t] * addRate
		end
	end

	tech.evadeToMap:AddMap(rate, addTech.evadeToMap, addRate)
	tech.evadeValueToMap:CoverMap(tech.evadeToMap, function(evadeValue)
		if evadeValue then
			return evadeValue / (1 - evadeValue)
		end
	end)
	tech.accuracy = tech.accuracy * rate + addTech.accuracy * addRate
	tech.critical = tech.critical * rate + addTech.critical * addRate

	tech.damageFromRate_Moving = tech.damageFromRate_Moving * rate + addTech.damageFromRate_Moving * addRate
end 

---@class BattleEngineWarrior
local class = class()

class.State =
{
wait = 1,
move = 2,
attack = 3,
dead = 4,
win = 5,
play = 6,
skill = 7,
faint = 8,		--ԭ�ز���
}

--
function class:ctor(data, army)
	self.onStateChanged = EventHandler.new()
	self.onCountChange = EventHandler.new() 		 
	self.onDamageForEachPlayer = EventHandler.new()
	self.onAttackMiss = EventHandler.new()
	self.onBuffStateChange = EventHandler.new()

	--�ͻ����ûص�
	self.onShowDamageAmount = EventHandler.new()
	self.onStartWeaponAction = EventHandler.new()
    self.onAttackeeSkillCast = EventHandler.new()
	self.onBuffAdd = EventHandler.new()
	self.onBuffRemove = EventHandler.new()
	self.onDamageFromWarrior = EventHandler.new()
	self.onDoAttack = EventHandler.new()
	
	self.onDirectionUpdate = EventHandler.new()		-- direction update
	self.onCastAgentSkill = EventHandler.new()		-- cast agent 
	self.onTotalDamageSkill = EventHandler.new()	-- total damage 
	self.onDoSkill = EventHandler.new()				-- do Skill

	self.onDoUpdateSpell = EventHandler.new()
	self.onTitanSkinUpdate = EventHandler.new()
	self.onWarPlaneSkinUpdate = EventHandler.new()

	self.onArmorSkill = EventHandler.new()
	
	self.gid = data.gid
	self.config = BattleConfigManager.GetWarriorConfig(self.gid)
	self.wtype = self.config.wtype

	if self.wtype == DWarriorType.BioTech then
		self.bioSpells = {}
		self.onBioSpellAction = EventHandler.new()

	elseif DWarriorType.IsTitan(self.wtype) then
		self.isTitan = true
		self.titanSpells = {}
	elseif DWarriorType.IsWarPlane(self.wtype) then
		self.isWarPlane = true
		self.warPlaneSpells = {}
		self.evadeCDFrame = 90 * BattleHelper.FPS
	end

	self.battleManager = army.battleManager
	self.pathSimuLator = self.battleManager.pathSimuLator
	self.army = army
	self.targetArmy = self.army.targetArmy
	self.isAttackSide = army:IsAttackSide()
	self.attackRateToDefault = self.config.attackCD / BattleHelper.DefaultAttackCD

	self.battleRow = self.config.battleRow
	self.attackRange = self.isAttackSide and self.config.attackRange * self.battleManager.attackRangeRate or self.config.attackRange
	self.defaultSpeed = self.config.battleSpeed / 10
	self.checkNextMargin  = self.attackRange < 1 and 10 or 20

	if DWarriorType.IsTitan(self.wtype) then
		self.titanSkinGid = 0
	elseif DWarriorType.IsWarPlane(self.wtype) then
		self.attackRateToDefault = 1
		self.warPlaneAdvLevel = 1
		self.warPlaneSkinGid = 0
	end
	
	if DWarriorType.IsWarPlane(self.wtype) then
		self.battleRandom = BattleRandom.new()
	else
		self.battleRandom = self.battleManager.battleRandom
	end

	self.buff_hp = 1
	
	self:InitAttackData()
	self:AddUnits(data, true)

	self.size = 1
	self.halfSize = self.size / 2
	
	data.x = math.max(1, math.min(BattleHelper.ColumnCount - 1, data.x))
	
	self:SetX(data.x)
	self:SetY(data.y)	

	--init path agent
	self.agent = self.pathSimuLator:AddAgent(self)
	self.agent:Initiate()
	
	--remove this litong  
	self.attackRange = BattleHelper.PathToEngine(self.agent.attackRange)

	--state 
	self:StartWait()
	self.currentStateIndex = 0
	
	self.shield = 0
	self.overlayShield = 0
	self.buff_speed = 1
	self.buff_attack = 0
	self.buff_damageResist = 0
	self.buff_damageReduce = 0
	self.buff_defence = 0
	self.buff_damagedAdd = 0

	self.banTargetCD = 0
	
	self.isWorldBoss = DWarriorType.IsWorldBoss(self.wtype)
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

function class:IsPlayerIn(sourceId)
	for _, id in ipairs(self.playerIds) do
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

	if self.titanSpells then
		for _, spell in pairs(self.titanSpells) do
			spell:RemovePlayer(retreatSid)
		end
	end

	if self.warPlaneSpells then
		for _, spell in pairs(self.warPlaneSpells) do
			spell:RemovePlayer(retreatSid)
		end
	end

	table.removeItem(self.playerIds, retreatSid)

	if DWarriorType.IsTitanOrWP(self.wtype) then
		self:RetreatTitanWp(-subCount, retreatSid)
	else
		self:UpdateCount(-subCount)
	end
	if self.hp <= 0 then
		self:StartDie()
	end
	return unit 
end

function class:Update()
	local isMisfiring = self:Misfiring()

	if self.state == class.State.move then
		self:Moving()
	elseif self.state == class.State.attack then
		if not isMisfiring then
			self:Attacking()
		else
			self:StartFaint(self.misfireFrame - self.curMisfireIndex, self.currentStateIndex)
		end
		--elseif self.state == class.State.skill then
	--	self:Skilling()
	elseif self.state == class.State.wait then
		self:Waiting()
	elseif self.state == class.State.faint then
		self:Fainting()
	end

	if self.currentSkillIndex then
		self:Skilling()
	end

	if not self.army.silenceSpell then
		if self.bioSpells then
			for _, spell in pairs(self.bioSpells) do
				spell:Update()
			end
		end

		if not self.frozenEnemy then
			if self.titanSpells then
				for _, spell in pairs(self.titanSpells) do
					spell:Update()
				end
			elseif self.warPlaneSpells then
				for _, spell in pairs(self.warPlaneSpells) do
					spell:Update()
				end
			end
		end

	end

	if self.updateSpells then
		for i = #self.updateSpells, 1, -1 do
			if self.updateSpells[i]:Update() then
				table.remove(self.updateSpells, i)
			end
		end
	end

	if self.armorSkill and self.armorSkill:Is_Update() then
		self.armorSkill:On_Update()
	end

	self.buffManager:Update()
	self.currentStateIndex = self.currentStateIndex + 1
end


function class:GetDamageData(target, skipBASpell)
	local population = self.population > 1 and self.population or 1
	local damage = self.singleAttack
	if self.singleAttack2Types and self.singleAttack2Types[target.wtype]  then
		damage = self.singleAttack2Types[target.wtype]
	end

	if self.msCountAttackSpell then
		damage = damage * self.msCountAttackSpell:GetAttackAdd()
	end

	damage = damage * self:GetAttackAdd(target)

	local subAttack = not DWarriorType.IsTitanOrWP(self.wtype) and self.targetArmy.subEnemyAttackForNT or 0
	if target.tech.subAttacker2Types and target.tech.subAttacker2Types[self.wtype] then
		subAttack = subAttack + target.tech.subAttacker2Types[self.wtype]
	end
	damage = damage / (1 + subAttack)

	if self.baseAttackSpell and not skipBASpell then
		damage = damage * self.baseAttackSpell.damageRate
	end

	local singleDefence = target.singleDefence2Types and (target.singleDefence2Types[self.wtype] or target.singleDefence) or target.singleDefence
	local subDefence = not DWarriorType.IsTitanOrWP(target.wtype) and self.army.subEnemyDefenceForNT or 0
	if self.tech.subDefender2Types and self.tech.subDefender2Types[target.wtype] then
		subDefence = subDefence + self.tech.subDefender2Types[target.wtype]
	end
	if subDefence then
		singleDefence = singleDefence / (1 + subDefence)
	end

	damage = 0.8 * population * (MathPow(damage, 1.975) / (damage + 1.6 * singleDefence * (1 + target.buff_defence))) * self.attackRateToDefault

	if self.isTitan and self.titanPveRate then
		damage = damage * MathPow(self.titanPveRate, 1.975) * 0.8 / (self.titanPveRate + 1.6 * target.defence ) / self.titanPveRate / 0.54
	end

	if self.isWarPlane and self.warPlanePveRate then
		damage = damage * MathPow(self.warPlanePveRate, 1.975) * 0.8 / (self.warPlanePveRate + 1.6 * target.defence ) / self.warPlanePveRate / 0.54
	end

	--��ĳ��ʿ�� �˺�
	local addDamage = not DWarriorType.IsTitanOrWP(target.wtype) and self.army.addDamageToForNT or 0
	addDamage = addDamage + self.tech.damageToMap:GetValue(target.wtype, target.battleRow)

	-- buff �յ��˺����� 
	addDamage = addDamage + target.buff_damagedAdd

	if self.army.miscSpell_50397457 then
		addDamage = addDamage + self.army.miscSpell_50397457:Check_50397457(target)
	end

	local subDamage = target.tech.damageFromMap:GetValue(self.wtype, self.battleRow) + self.buff_damageReduce
	if target.army.miscSpell_4SubDamage then
		subDamage = subDamage + target.army.miscSpell_4SubDamage:Check_FourSubDamage(target)
	end
	if target.army.miscSpell_50397456 then
		subDamage = subDamage + target.army.miscSpell_50397456:Check_50397456(target)
	end

	local deltaDamage = addDamage - subDamage
	
	if deltaDamage >= 0 then 
		damage = damage * (1 + deltaDamage)
	else 
		damage = damage / (1 - deltaDamage)
	end

	local deltaArmyDamage = self.army.damageToRate - target.army.damageFromRate
	if deltaArmyDamage ~= 0 then
		if deltaArmyDamage > 0 then
			damage = damage * (1 + deltaArmyDamage)
		else
			damage = damage / (1 - deltaArmyDamage)
		end
	end

	if target:IsMoving() then
		damage = damage / (1 + target.tech.damageFromRate_Moving)
	end

	return damage
end 

local minAttackAdd = 0.01
function class:GetAttackAdd(target)
	local attAdd =  1 + self.buff_attack + self.army.addAttackRate2Type:GetValue(self.wtype) + (self.damageRatioOnRows[target.battleRow] or 0)
	return math.max(attAdd, minAttackAdd)
end


function class:StartAttack(target)
	self.target = target
	self.attacked = false
	self:SetState(class.State.attack)
end

function class:StartAttackerSkill(skilltargets, attacktarget)
	self.target = attacktarget
	self:SetSkillTargets(skilltargets)
	self:SetState(class.State.skill)
	self.currentSkillIndex = 0

	if self.armorSkill and self.armorSkill:Is_StartSkill() then
		self.armorSkill:On_StartSkill()
		self.currentSkillIndex = nil
	end
end

function class:CastAttackerSkillSilent(skilltargets, attacktarget)
	self.target = attacktarget
	self:SetSkillTargets(skilltargets)
	-- ֱ�����˺� + ������
	self:DoSkill()
end

function class:StartWait()
	self:SetState(class.State.wait)
end

function class:StartDie()
	if self.state ~= class.State.dead then
		if self.agent then
			self.agent:Remove()
		end

		if self.titanSpells then
			for _, spell in pairs(self.titanSpells) do
				spell:Clear()
			end
			self.titanSpells = nil

		elseif self.warPlaneSpells then
			for _, spell in pairs(self.warPlaneSpells) do
				spell:Clear()
			end
			self.warPlaneSpells = nil
		end

		if self.isTitan then
			self.army.type2Titan[self.wtype] = nil
		elseif self.isWarPlane then
			--
		end

		self:SetState(class.State.dead)

		self.army:WarriorHandle(self)
	end
end

function class:StartMove(target)
	self.agent:SetTarget(target.agent)
	if self.agent:Run() then 
		self.target = target
		self:SetState(class.State.move)
		self.agent.locked = false
		return true
	else 
		self.banTarget = target
		self.banTargetCD = 0
	end
end

function class:TryCastSkill()
	local castskill = false
	local skilltargets = nil
	local attacktarget = nil
	local needmove = false
	
	if self.target and self.target:IsFighting() then
		attacktarget = self.target
	else
		attacktarget = self.army:GetNearestTarget(self)
	end
	
	if attacktarget then
		needmove = not self:IsTargetValid(attacktarget)
	end

	--���ܽ�ֹ
	if self.buff_banSkill then
		return castskill, skilltargets, attacktarget, needmove
	end

	-- ����ʱ��
	if self.attackCount then
		castskill = (0 <= self.attackCount)
		
		if not self.attackerSkill.isByCount then
			castskill = castskill and self.battleRandom:Random(self.attackerSkill.castChance)
		end
	end
	
	-- ������������
	if castskill then
		if not self.skillCastCount[self.attackerSkill.gid] then
			self.skillCastCount[self.attackerSkill.gid] = 0
		end
		
		-- castLimit == 0 ��ʾ������
		if 0 ~= self.attackerSkill.castLimit and self.attackerSkill.castLimit <= self.skillCastCount[self.attackerSkill.gid] then
			castskill = false
		end
	end
	
	-- ������չ��ļ������⴦�� û���չ�Ŀ������չ�Ŀ�겻�ڹ�����Χ�� �����ƶ�
	if castskill and self.attackerSkill.isSilentSkill and ((not attacktarget) or needmove) then
		castskill = false
	end
	
	-- ����
	if castskill then
		skilltargets = self.army:GetTargetsForSkill(self, self.attackerSkill, attacktarget)
		if not next(skilltargets) then
			castskill = false
		end
	end
	
	return castskill, skilltargets, attacktarget, needmove
end

function class:StartFaint(faintFrame, currentStateIndex)
	self:SetState(class.State.faint, currentStateIndex)
	self.faintFrame = faintFrame
	self.agent:StopMove()
end

function class:Fainting()
	if self.currentStateIndex >= self.faintFrame then
		self.startNextState = true
		self.frozenEnemy = false
	end
end

function class:StartMisfire(misfireFrame)
	self.misfireFrame = misfireFrame
	self.curMisfireIndex = 0
	--for client
	--self.onBuffStateChange:Handle("StartMisfire")
	--for client end
end

function class:Misfiring()
	if self.misfireFrame and self.misfireFrame > 0 then
		self.curMisfireIndex = self.curMisfireIndex + 1
		if self.curMisfireIndex >= self.misfireFrame then
			self:FinishMisfire()
			return false
		end
		return true
	end
	return false
end

function class:FinishMisfire()
	self.misfireFrame = 0
	self.attacked = false
	self.startNextState = true
	--for client
	--self.onBuffStateChange:Handle("FinishMisfire")
	--for client end
end

function class:CheckNextState()
	local castskill, skilltargets, attacktarget, needmove = self:TryCastSkill()
	
	if castskill and not self.army.silenceSpell then
		if self.attackerSkill.isSilentSkill then
			self:StartAttack(attacktarget)
			self:CastAttackerSkillSilent(skilltargets, attacktarget)
		else
			self:StartAttackerSkill(skilltargets, attacktarget)
		end
	else
		if attacktarget then
			if needmove then
				if not self:StartMove(attacktarget) then 
					self:StartWait()
				end
			else
				self:StartAttack(attacktarget)
			end
		else
			self:StartWait()
		end
	end
end

function class:SetState(state, currentStateIndex)
	self.agent.locked = true
	local oldState = self.state
	self.state = state
	--for client
	--self.onStateChanged:Handle(oldState, self.state)
	--for client end
	self.currentStateIndex = currentStateIndex or 0
	if state ~= class.State.wait and state ~= class.State.move then
		self.banTarget =  nil
	end
end

function class:Win()
	self:SetState(class.State.win)
end

function class:Moving()
	self:SetX(BattleHelper.PathToEngine(self.agent.interpolateX))
	self:SetY(BattleHelper.PathToEngine(self.agent.interpolateY))

	if not self.agent.running then
		if self.agent.locked or self.currentStateIndex > (self.agent.checkNextMargin and self.agent.checkNextMargin or self.checkNextMargin) then
			self.agent:CheckCleanPath()
			self.target = nil
			self.startNextState = true
		end
	end
end

function class:Attacking()
	if self.currentStateIndex * self.buff_speed >= self.config.doFrame and (not self.attacked) then
		self.attacked = true

		if self.isTitan and not self.target:IsFighting() then
			self.target = self.army:GetNearestTarget(self)
		end

		if self.target and self.target:IsFighting() then
			local criticalType
			local damageScale = 0
			if self.criticalSpell then
				if self.battleRandom:Random(self.criticalSpell.randomRate) then
					criticalType = DamageType.Critical
					damageScale = 1.5
				end
			else
				if self.army.miscSpell_50397458 and self.army.miscSpell_50397458:Check_50397458(self) then
					criticalType = DamageType.Critical
					local dmgScale = self.army.miscSpell_50397458:Execute_50397458(self)
					damageScale = dmgScale > damageScale and dmgScale or damageScale
				end
				if self.army.criticalRate > 0 and self.battleRandom:Random(self.army.criticalRate) then
					criticalType = DamageType.Critical
					local dmgScale = 1.5
					damageScale = dmgScale > damageScale and dmgScale or damageScale
				end
--[[				if 0 < self.tech.critical and self.battleRandom:Random(self.tech.critical) then
					local rate = 1.5
					if rate > criticalRate then
						criticalType = DamageType.AttackCritical
						criticalRate = rate
					end
				end]]
			end
			if criticalType then
				self:DoDamage(self.target, { type = criticalType, canEvade = true, damageScale = damageScale})
			else
				self:DoDamage(self.target, { canEvade = true })
			end

			if self.army.miscSpell_TwoAttack then
				self.army.miscSpell_TwoAttack:Check_AttackOneMore(self)
			end
			if self.attackSpellPlus then
				self.attackSpellPlus:Execute()
			end

			if self.attackCount then
				self.attackCount = self.attackCount + 1
			end
		else
			self.attacked = false
			self.startNextState = true
		end

	elseif self.currentStateIndex * self.buff_speed >= self.config.totalFrame then
		self.attacked = false
		self.startNextState = true
	end
end

function class:Skilling()
	if self.currentSkillIndex then
		if self.currentSkillIndex == self.attackerSkill.doFrame then
			self:DoSkill()
		elseif self.currentSkillIndex >= self.config.totalFrame then
			self.startNextState = true
			self.currentSkillIndex = nil
			return
		end
		self.currentSkillIndex = self.currentSkillIndex + 1
	end
end

function class:DoSkill()
	--logYellow('warrior: ' .. MultiLanguage:GetGIDName(self.gid) .. ' cast active skill')

	self.skillCastCount[self.attackerSkill.gid] = self.skillCastCount[self.attackerSkill.gid] + 1
	
	if self.attackerSkill.isByCount then
		self.attackCount = 1 - self.attackerSkill.castCD
	end

	for i,effect in pairs(self.attackerSkill.effects) do
		self:MakeEffect(effect, self.effectTargets[i])
	end

	self.onDoSkill:Handle()

	if self.armorSkill and self.armorSkill:Is_DoSkill() then
		self.armorSkill:On_DoSkill()
	end

	if self.armorSkillExtra and self.armorSkillExtra:Is_DoSkill() then
		self.armorSkillExtra:On_DoSkill()
	end
end


function class:MakeEffect(skilleffect, targets)
	if 0 < #targets then
		if SkillEffectType.Buff == skilleffect.type then
			for _,t in ipairs(targets) do
				t.buffManager:AddBuff(skilleffect.effectData, self)
			end
		elseif SkillEffectType.DoDamage == skilleffect.type then
			for _,t in ipairs(targets) do
				self:DoDamage(t, {damageRatio = skilleffect.effectData, direct = true})
			end
		elseif SkillEffectType.CastAgent == skilleffect.type then
			--������
			local delayIndex = 0
			for _,t in ipairs(targets) do
				self:DoDamage(t, {damageRatio = skilleffect.effectData, direct = true, delay = BattleHelper.FPS * delayIndex * 0.2})
				t.onCastAgentSkill:Handle()
				delayIndex = delayIndex + 1
			end

		elseif SkillEffectType.TotalDamage == skilleffect.type then
			--���˺�
			local realCount = #targets 
			local readData = skilleffect.effectData * skilleffect.targetCount / realCount 
			for i = 1, #targets do 
				local t = targets[i]
				local delay = i * 0.15
				self:DoDamage(t, {damageRatio = readData, direct = true, delay = BattleHelper.FPS * delay})
				t.onTotalDamageSkill:Handle(delay)
			end 
		end
	end
end

function class:SetSkillTargets(skilltargets)
	self.skilltargets = skilltargets
	self.effectTargets = {}
	for i=1,#self.attackerSkill.effects do
		---@type SoldierActiveSkillEffect
		local effect = self.attackerSkill.effects[i]
		if effect.effectData == 234881031 then 		--shield 
			local allTargets = self.skilltargets[effect.targetType]
			if allTargets then 
				local target = self:GetTargetForShield(allTargets)
				if target then 
					table.insert(self.effectTargets, {target})
				end
			end 
		else 
			table.insert(self.effectTargets, self:GetSkillTargets(effect, self.attackerSkill.gid))
		end
		
	end
end

function class:GetTargetForShield(targets)
	local front, middle, back
	for _, t in ipairs(targets) do 
		if t.shield <= 0 then
			return t
		else
			if not front and not middle and not back then 
				if t.config.battleRow == SoldierRow.Front and not front then 
					front = t 
				elseif t.config.battleRow == SoldierRow.Middle and not middle then 
					middle = t 
				elseif not back then 
					back = t 
				end 
			end 
		end 
	end
	
	if front then 
		return front
	end
	
	if middle then 
		return middle
	end
	
	return back
end 

---@param effect SoldierActiveSkillEffect
function class:GetSkillTargets(effect, skillGid)
	local result = {}
	local candidates = self.skilltargets[effect.targetType]
	local count = effect.targetCount
	if candidates then
		if (0 < count) and (count < #candidates) then
			local preferTargets = {}
			local preferIndexes = {}
			
			for index,c in pairs(candidates) do
				if c.config.battleRow == effect.preferType then
					table.insert(preferTargets, c)
					preferIndexes[index] = true
				end
			end
			
			local indexList = {}
			
			if count > #preferTargets then
				count = count - #preferTargets
				indexList = preferIndexes
			else
				candidates = preferTargets
			end
			
			local totalCount = #candidates
			local singleChance = count / totalCount
			
			local index = 0
			while 0 < count do
				index = index % totalCount
				index = index + 1
				
				if (not indexList[index]) and self.battleRandom:Random(singleChance) then
					indexList[index] = true
					count = count - 1
				end
			end
			
			for i,_ in pairs(indexList) do
				table.insert(result, candidates[i])
			end
		else
			if skillGid and skillGid == 100728843 then		--��ż���
				local index = 1
				for i = 1, count do
					table.insert(result, candidates[index])
					index = index + 1
					if index > #candidates then
						index = 1
					end
				end
			else
				result = candidates
			end
		end
	end
	
	return result
end

function class:DoDamage(target, damageData)
	damageData = damageData or {}

	local ratio = damageData.damageRatio or 1
	local attackDelayTime = damageData.delay or 0

	local hitCallBack

	if not damageData.direct then
		if self.config:IsFarRange() then
			local distance =  MathAbs(self.x - target.x) + MathAbs(self.y - target.y)
			attackDelayTime = distance / self.config.weaponSpeed
			self.onStartWeaponAction:Handle(attackDelayTime)
		end

		if attackDelayTime > 0 then 
			attackDelayTime = MathFloor(BattleHelper.FPS * attackDelayTime) + 1
		end
		
		if attackDelayTime == 0 then 
			self.onDoAttack:Handle()
		end

		hitCallBack = self:GetHitCallBack(target)
	end
	
	if ratio == -1 then 		--world boss skill
		table.insert(target.damageData, {source = self, damage = 1, delay = attackDelayTime, type = DamageType.DeathKill})
	else
		target:ReceiveDamage(self, {damage = self:GetDamageData(target) * ratio, delay = attackDelayTime, type = damageData.type, canEvade = damageData.canEvade, callBack = hitCallBack, damageScale = damageData.damageScale} )
	end
end

function class:GetHitCallBack(target)
	local hitCallBack = {}
	local funcTemp
	if self.army.miscSpell_50397452 then
		funcTemp = self.army.miscSpell_50397452:Check_50397452(self, target)
		table.insert(hitCallBack, funcTemp)
	end

	if self.army.miscSpell_50397494 then
		funcTemp = self.army.miscSpell_50397494:Check_50397494(self, target)
		table.insert(hitCallBack, funcTemp)
	end

	if self.msMasterSpell then
		funcTemp = self.msMasterSpell:GetHitEffectCallBack(target, true)
		table.insert(hitCallBack, funcTemp)
	end

	return function()
		for _, func in ipairs(hitCallBack) do
			func()
		end
		hitCallBack = nil
	end
end

function class:ReceiveDamage(attacker, damageData) --damage, delay)
	local dmg = (1 > self.buff_damageResist) and (damageData.damage * (1 - self.buff_damageResist)) or 0

	--����
	if self.army.single_refDamageRate > 0 then
		local refDamage = dmg * self.army.single_refDamageRate
		if self.hp < refDamage then refDamage = self.hp end
		if 0 < refDamage then
			--for client
			--table.insert(attacker.damageData, {source = self, damage = refDamage, delay = 1, directDamage = true})
			--self.onAttackeeSkillCast:Handle(100728842)
			--for client end
			
			--for server
			table.insert(attacker.damageData, {source = self, damage = refDamage, delay = 1, directDamage = true, attackerGidData = self:GetGidPlayerCopyData()})
			--for server end
		end
	end

	local castskill = false
	if self.attackeeSkill and not self.buff_banSkill then
		if 0 > self.attackedCount then
			self.attackedCount = self.attackedCount + 1
		else
			castskill = self.attackeeSkill.isByCount and 0 < self.attackedCount or self.battleRandom:Random(self.attackeeSkill.castChance)
		end
	end
	
	if castskill then
		for _,effect in pairs(self.attackeeSkill.effects) do
			if SkillEffectType.Block == effect.type then
				dmg = (1 > effect.effectData) and dmg * (1 - effect.effectData) or 0
			end
		end
		
		for _,effect in pairs(self.attackeeSkill.effects) do
			if SkillEffectType.RefDamage == effect.type then
				local refdmg = dmg
				if refdmg > self.hp then refdmg = self.hp end
				
				local dmgratio = MathPow(self.singleAttack, 0.975) * 3.46 / (self.singleAttack + 1.6 * attacker.singleDefence)
				if 1 < dmgratio then dmgratio = 1 end
				
				refdmg = refdmg * dmgratio * effect.effectData
				
				--for client
				--table.insert(attacker.damageData, {source = self, damage = refdmg, delay = damageData.delay, spellGid = self.attackeeSkill.gid, directDamage = true})
				--for client end 
				
				--for server
				table.insert(attacker.damageData, {source = self, damage = refdmg, delay = damageData.delay, spellGid = self.attackeeSkill.gid, directDamage = true, attackerGidData = self:GetGidPlayerCopyData()})
				--for server end
			end
		end
		
		for _,effect in pairs(self.attackeeSkill.effects) do
			if SkillEffectType.Buff == effect.type then
				self.buffManager:AddBuff(effect.effectData, self)
			end
		end
		
		if self.attackeeSkill.isByCount then self.attackedCount = -self.attackeeSkill.castCD end
		self.onAttackeeSkillCast:Handle(self.attackeeSkill.gid)
	end

	if 0 < dmg then
		--for client
		--table.insert(self.damageData, {source = attacker, damage = dmg, delay = damageData.delay, type = damageData.type, canEvade = damageData.canEvade, killExecute = damageData.killExecute, callBack = damageData.callBack, damageScale = damageData.damageScale})
		--for client end 
		
		--for server 
		table.insert(self.damageData, {source = attacker, damage = dmg, delay = damageData.delay, type = damageData.type, canEvade = damageData.canEvade, attackerGidData = attacker:GetGidPlayerCopyData(), killExecute = damageData.killExecute, callBack = damageData.callBack, damageScale = damageData.damageScale})
		--for server end 
	end
end

function class:GetGidPlayerCopyData()
	local result = {}
	
	for _, gidData in ipairs(self.gidPlayerDatas) do 
		table.insert(result, gidData:GetCopyData())
	end
	return result
end 

function class:LateUpdate()
	if #self.damageData > 0 then
		for i = #self.damageData, 1, -1 do 
			local data = self.damageData[i]
			if data.delay <= 0 then 
				local attackSource = data.source
				local normalAttack = true
				if data.canEvade then
					local evade = self.tech.evadeValueToMap:GetValue(attackSource.wtype) - (attackSource.tech.accuracy or 0)
					if (self.isWarPlane and self.army:IsMissFront2WarPlane(attackSource, self, self.evadeCDFrame)) or (0 < evade and self.battleRandom:Random(evade / (evade + 1))) then--�ض�ǰ�Ŵ�ɻ�ֱ��miss
						self.onAttackMiss:Handle()
						table.remove(self.damageData, i)
						normalAttack = false
					end
				end
				if normalAttack then
					self:Damage(attackSource, data)
					self.onDamageFromWarrior:Handle(attackSource, data)
					
					if self.hp <= 0 then
						if data.killExecute then
							data.killExecute(self)
							data.killExecute = nil
						else
							for j = #self.damageData, 1, -1 do
								local damData = self.damageData[j]
								if damData.killExecute then
									damData.killExecute()
									damData.killExecute = nil
								end
							end
						end
						self.damageData = {}
						self:StartDie()
						return
					else
						if data.killExecute then
							data.killExecute()
							data.killExecute = nil
						end
						if data.heroSpell then
							self:OnHeroSpellHit(data.heroSpell)
						end
						table.remove(self.damageData, i)
					end  
				end 
			else 
				data.delay = data.delay - 1
			end 
		end 
	end

	if self.evadeCDFrame and self.evadeCDFrame > 0 then
		self.evadeCDFrame = self.evadeCDFrame - 1
	end
	
	if self.startNextState then 
		self:CheckNextState()
		self.startNextState = nil
	end

	if self.immeDeadFrame then
		if self.immeDeadFrame > 0 then
			self.immeDeadFrame = self.immeDeadFrame - 1
		else
			if self.hp >= 0 then
				self.hp = 0
				self.damageData = {}
				self:StartDie()
				self.immeDeadFrame = nil
			end
		end
	end
end

function class:OnHeroSpellHit(heroSpell)
	if heroSpell.gid == 100859984 or heroSpell.gid == 100860007 then			--���ѣ��
		if heroSpell.misfireRate and self.battleRandom:Random(heroSpell.misfireRate) then
			self:StartMisfire(2 * BattleHelper.FPS)
		end
	end
end

function class:Waiting()
	if self.currentStateIndex > 2 then
		self.startNextState = true
	end
	if self.banTarget then 
		self.banTargetCD = self.banTargetCD + 1
		if self.banTargetCD > BattleHelper.FPS * 2 then 
			self.banTargetCD = 0
			self.banTarget = nil
		end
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

function class:IsTargetValid(target, factor)
	local disX, disY = self:GetDistance(target)
	factor = factor or 1
	return target:IsFighting() and disX <= self.attackRange * factor and disY <= self.attackRange * factor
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

function class:GetDistanceXY(x, y)
	local disX = MathAbs(x - self.x)
	local disY = MathAbs(y - self.y)
	
	return MathAbs(disX - disY) + MathMin(disX, disY) * 1.414 
end 


--For Attack and Damage 
function class:InitAttackData()
    self.gidPlayerDatas = {}         
	self.playerIds = {}
	self.playerCount = 0
	
	self.damageData = {}
	self.damageSpells = {}

	self.count = 0
	self.population = 0
	self.hp = 0

	self.attack = 0
	self.singleAttack = 0
	self.defence = 0
	self.power = 0
	self.level = 0

	self.totalHp = 0

	self.maxHp = 0

	self.titanPveTotalRate = 0
	self.warPlanePveTotalRate = 0

	-- active skill ���ڲ�ͬ�ȼ��ı���һ����
	self.skillCastCount = {}
	self.buffManager = BuffManager.new(self)
	
	self.tech = TechData.new(self.battleRow, self.isAttackSide, self.wtype, self.battleManager.isPvp)

	---@type SoldierActiveSkill
	self.attackerSkill = nil
	---@type SoldierActiveSkill
	self.attackeeSkill = nil

	local isAttackside = self.army:IsAttackSide()
	for _,skillgid in ipairs(self.config.skills) do
		if GIDHelper.IsSoldierActiveSkill(skillgid) then
			---@type SoldierActiveSkill
			local skillconfig = BattleConfigManager.GetSoldierActiveSkillConfig(skillgid)
			if skillconfig:IsValidForSide(isAttackside) then
				if skillconfig:IsAttackerSkill() then 
					self.attackerSkill = skillconfig
					--logGreen((isAttackside and '[attack side]' or '[defend side]') .. 'warrior: ' .. MultiLanguage:GetGIDName(self.gid) .. ' active skill: ' .. skillconfig:GetDesc() .. ' attack range:' .. self.attackRange)
				else 
					self.attackeeSkill = skillconfig 
					--logGreen((isAttackside and '[attack side]' or '[defend side]') .. 'warrior: ' .. MultiLanguage:GetGIDName(self.gid) .. ' passive skill: ' .. skillconfig:GetDesc() .. ' attack range:' .. self.attackRange)
				end
			end
		end
	end
	
	if self.attackerSkill then
		self.attackCount = 1 - self.attackerSkill.castWait
	end
	
	if self.attackeeSkill then
		self.attackedCount = 1 - self.attackeeSkill.castWait
	end
	
	-- passive skill ��ͬ�ȼ��ı���һ��
	SoldierPassiveSkillConfig.PrepareSoldier(self)
	self.shieldDamageRatio = 1
end


function class:AddUnits(data, init)
	local preCount = self.count

	local sourceId = data.sourceId
	local findPlayer = self:IsPlayerIn(sourceId)
	if not findPlayer then
		table.insert(self.playerIds, sourceId)
		self.playerCount = self.playerCount + 1
	end

	for gid, count in pairs(data.soldiers) do
		if count > 0 then 
			self:AddWarriorCount(sourceId, gid, count, data.player2Rates)
		end
	end

	self.immeDeadFrame = data.immeDeadFrame

	if not self.asid then 
		self.asid = self.battleManager.users[sourceId].asid
	end
		
	if not init then 
		self.onCountChange:Handle(self.count - preCount)
	else 
		if DWarriorType.IsBoss(self.wtype) then 
			self.totalHp = self.config.hp 
		elseif not self.isTitan and not self.isWarPlane then
			self.totalHp = self.hp
		end
	end 
end

function class:AddWarriorCount(sourceId, gid, count, player2Rates)
	local warriorConfig = BattleConfigManager.GetWarriorConfig(gid)
	local warriorLevel = warriorConfig.level

	local userData = self.battleManager.users[sourceId]

	--total data
	local addRate = count / (self.count + count)
	self.count = self.count + count
	self.population = self.count * self.config.population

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
	if player2Rates and self.wtype == DWarriorType.WarPlane_Bot then
		local playerCount = self:BindKillGid(playerData)
		local pCount = count / playerCount
		for playerId, _ in pairs(player2Rates) do
			if playerData.bindGid[playerId] then
				playerData:UpdateWarriorCount(playerId, pCount)
			end
		end
	else
		playerData:UpdateWarriorCount(sourceId, count)
	end

	local playerTech = self.battleManager.user2Techs[sourceId]
	local addTech = TechData.new(self.battleRow, self.isAttackSide, self.wtype, self.battleManager.isPvp)
	addTech:Affect(playerTech, count)

	TechData.MixTech(self.tech, addTech, addRate)

	local attackratio = 1
	local defenceratio = 1
	
	if self:IsAttackSide() then
		attackratio = warriorConfig.sideRatios.attack[SoldierPropertyType.Attack] or 1
		defenceratio = warriorConfig.sideRatios.attack[SoldierPropertyType.Defence] or 1
	else
		attackratio = warriorConfig.sideRatios.defend[SoldierPropertyType.Attack] or 1
		defenceratio = warriorConfig.sideRatios.defend[SoldierPropertyType.Defence] or 1
	end
	
	--update hp attack defence
	local hp, defence, attack
	if DWarriorType.IsTitan(self.wtype) then
 		hp = (warriorConfig.hp * count + addTech.hp) * (addTech.hpScale + 1) * self.buff_hp
		defence = (warriorConfig.defence * count * defenceratio + addTech.defence) * (addTech.defenceScale + 1)
		attack =  (warriorConfig.attack * count * attackratio + addTech.attack) * (addTech.attackScale + 1)
		if userData.t_b_r then
			attack = attack * userData.t_b_r
		end
		if userData.f_b_p_r then
			attack = attack * userData.f_b_p_r
		end
		if playerData then
			playerData:UpdateTitanWpHp(sourceId, hp)
		end
	elseif DWarriorType.IsWarPlane(self.wtype) then
		hp = (warriorConfig.hp * count + addTech.hp) * (addTech.hpScale + 1) * self.buff_hp
		defence = (warriorConfig.defence * count * defenceratio + addTech.defence) * (addTech.defenceScale + 1)
		attack =  (warriorConfig.attack * count * attackratio + addTech.attack) * (addTech.attackScale + 1)
		if userData.f_b_r then
			attack = attack * userData.f_b_r
		end
		if userData.f_b_p_r then
			attack = attack * userData.f_b_p_r
		end
		if playerData then
			playerData:UpdateTitanWpHp(sourceId, hp)
		end
	else
		hp = (warriorConfig.hp * count) * (addTech.hpScale + 1) * self.buff_hp + MathMin(addTech.hp / 2, warriorConfig.hp * SoliderAHDRate) * count
		if self.army.miscSpell_50462920 then
			hp = hp + self.army.miscSpell_50462920:Check_50462920(self, warriorConfig) * count
		end

		local attack1 = warriorConfig.attack * count * attackratio
		local attack2 = MathMin(addTech.attack / 2, warriorConfig.attack * SoliderAHDRate) * count * attackratio
		local attack3 = 0
		if self.army.miscSpell_50462916 then
			attack3 = self.army.miscSpell_50462916:Check_50462916(self, warriorConfig) * count * attackratio
		end
		attack = attack1 * (addTech.attackScale + 1) + attack2 + attack3

		if addTech.attackScale2Types or self.singleAttack2Types then
			if not self.singleAttack2Types then
				self.attack2Types = DWarriorType.CreateWarriorTypeMap_Normal(self.attack)
				self.singleAttack2Types = DWarriorType.CreateWarriorTypeMap_Normal()
			end

			if not addTech.attackScale2Types then
				for wType , _ in pairs(self.singleAttack2Types) do
					self.attack2Types[wType] = self.attack2Types[wType] + attack
					self.singleAttack2Types[wType] = self.attack2Types[wType] / self.population
				end
			else
				for wType, _ in pairs(addTech.attackScale2Types) do
					local addAttack = attack1 * (addTech.attackScale2Types[wType] + 1) + attack2 + attack3
					self.attack2Types[wType] = self.attack2Types[wType] + addAttack

					self.singleAttack2Types[wType] = self.attack2Types[wType] / self.population
				end
			end
		end



		local defence1 = (warriorConfig.defence * count * defenceratio)
		local defence2 = MathMin(addTech.defence / 2, warriorConfig.defence * SoliderAHDRate) * count * defenceratio
		defence = defence1 * (addTech.defenceScale + 1) + defence2

		if addTech.defenceScale2Types or self.singleDefence2Types then
			if not self.singleDefence2Types then
				self.defence2Types = DWarriorType.CreateWarriorTypeMap_Normal(self.defence)
				self.singleDefence2Types = DWarriorType.CreateWarriorTypeMap_Normal()
			end

			if not addTech.defenceScale2Types then
				for wType , _ in pairs(self.singleDefence2Types) do
					self.defence2Types[wType] = self.defence2Types[wType] + defence
					self.singleDefence2Types[wType] = self.defence2Types[wType] / self.population
				end
			else
				for wType, _ in pairs(addTech.defenceScale2Types) do
					local addDefence = defence1 * (addTech.defenceScale2Types[wType] + 1) + defence2
					self.defence2Types[wType] = self.defence2Types[wType] + addDefence

					self.singleDefence2Types[wType] = self.defence2Types[wType] / self.population
				end
			end

		end
	end

	local power = warriorConfig.power * count * (self.isAttackSide and self.battleManager.attackPowerRate or self.battleManager.defencePowerRate)
	local level = warriorConfig.level * count

	local totalcount = self.attack + attack
	local selfamount = self.attack / totalcount
	local addamount = attack / totalcount
	
--[[	for _,v in pairs(SoldierRegion) do
		self.damageRatioOnRegions[v] = self.damageRatioOnRegions[v] * selfamount + warriorConfig.damageRatioOnRegions[v] * addamount
	end]]
	
	for _,v in pairs(SoldierRow) do
		self.damageRatioOnRows[v] = self.damageRatioOnRows[v] * selfamount + warriorConfig.damageRatioOnRows[v] * addamount
	end

	self.shieldDamageRatio = self.shieldDamageRatio * selfamount +  warriorConfig.shieldDamageRatio * addamount

	--update spell
	if #warriorConfig.updateSpells > 0 and self.wtype ~= DWarriorType.BioTech then
		self.updateSpells = {}

		for i = 1, #warriorConfig.updateSpells, 2 do
			local spellGid = warriorConfig.updateSpells[i]
			local spellLevel = warriorConfig.updateSpells[i + 1]

			local updateSpell = WarriorUpdateSpell.new(self, spellGid, spellLevel)
			table.insert(self.updateSpells, updateSpell)
		end
	end

	if not self.isTitan and not self.isWarPlane then
		self.totalHp = self.totalHp + hp
	end

	-- bio tech spell check
	if self.wtype == DWarriorType.BioTech then
		local spellData = {
			[BioSpellGid_Charge] = 0,
			[BioSpellGid_PowerAttack] = 0,
			[BioSpellGid_ReduceTitanAttack] = 0,
		}

		for i = 1, #self.config.updateSpells, 2 do
			local gid = self.config.updateSpells[i]
			local value = self.config.updateSpells[i+1]
			spellData[gid] = value / 1000
			if not self.bioSpells[gid] then
				self.bioSpells[gid] = BioTechSpell.CreateSpell(gid, self)
			end
		end

		--bio tech handler
		for techGid, techData in pairs(playerTech) do
			if techGid == BioSpellGid_Charge or techGid == BioSpellGid_PowerAttack or techGid == BioSpellGid_ReduceTitanAttack then
				spellData[techGid] = spellData[techGid] + techData / 1000
				if not self.bioSpells[techGid] then
					self.bioSpells[techGid] = BioTechSpell.CreateSpell(techGid, self)
				end
			end
		end

		for gid, spell in pairs(self.bioSpells) do
			spell:AddEffectData(spellData[gid], addRate)
		end

	elseif self.isTitan then
		local titans = self.battleManager.titans[sourceId]
		self.army.type2Titan[self.wtype] = self
		if titans.spells then
			local spells = titans.spells[self.wtype]
			local rates = titans.rates

			attack, defence, hp = BattleTechs.SubTechForTitan(attack, defence, hp, titans.subTechs)

			for i = 1, #spells, 2 do
				local spellGid = spells[i]
				local spellLevel = spells[i+1]
				local titanSpellClass = TitanSpellClass[spellGid]
				if titanSpellClass then
					if not self.titanSpells[spellGid] then
						self.titanSpells[spellGid] = titanSpellClass.new(spellGid, self)
						if spellGid == TitanSpellType.Bison_DefaultAttack or spellGid == TitanSpellType.Empress_DefaultAttack then
							self.baseAttackSpell = self.titanSpells[spellGid]
						end
					end
					self.titanSpells[spellGid]:AddPlayer(sourceId, spellLevel, rates[spellGid])
				end
			end

			for _, spell in pairs(self.titanSpells) do
				spell:RefreshByTitanCount()
			end


			--for client
			--if self.totalHp ~= 0 then
				--self.battleManager.onTitan_Add:Handle(self, hp)
			--end
			--for client end

			self.totalHp = self.totalHp + hp

			if userData.tt_pe_r then
				self.titanPveTotalRate = self.titanPveTotalRate + userData.tt_pe_r
				self.titanPveRate = self.titanPveTotalRate / self.playerCount
			end

			local skinGid = 0

			if userData.titan_s_i then
				for i = 1, #userData.titan_s_i, 2 do
					if userData.titan_s_i[i] == self.wtype then
						skinGid = userData.titan_s_i[i + 1]
						break
					end
				end
			end

			if skinGid ~= 0 and self.titanSkinGid == 0 then
				self.titanSkinGid = skinGid
				self.onTitanSkinUpdate:Handle()
			end

		end

	elseif self.isWarPlane then
		local warPlane = self.battleManager.warPlanes[sourceId]
		if warPlane.spells then
			local spells = warPlane.spells
			local rates = warPlane.rates

			--attack, defence, hp = BattleTechs.SubTechForTitan(attack, defence, hp, titans.subTechs)

			for i = 1, #spells, 2 do
				local spellGid = spells[i]
				local spellLevel = spells[i+1]
				local warPlaneSpellClass = WarPlaneSpellClass[spellGid]
				if warPlaneSpellClass then
					if not self.warPlaneSpells[spellGid] then
						local spell =  warPlaneSpellClass.new(spellGid, self)
						if spellGid == WarPlaneSpellType.DefaultAttack then
							self.baseAttackSpell = spell

						elseif spellGid == WarPlaneSpellType.AttackTwoMore then
							self.attackSpellPlus = spell

						elseif spellGid == WarPlaneSpellType.AttackCrit then
							self.criticalSpell = spell

						elseif spellGid == WarPlaneSpellType.MS_SubAttack then
							self.msSubAttackSpell = spell

						elseif spellGid == WarPlaneSpellType.MS_Master then
							self.msMasterSpell = spell

						elseif spellGid == WarPlaneSpellType.MSCount_AddAttack then
							self.msCountAttackSpell = spell
						end

						self.warPlaneSpells[spellGid] = spell
					end
					self.warPlaneSpells[spellGid]:AddPlayer(sourceId, spellLevel, rates[spellGid])
				end
			end

			for _, spell in pairs(self.warPlaneSpells) do
				spell:RefreshByCount()
			end


			--for client
			--self.warPlaneAdvLevel = userData.fighter_a_l and math.max(self.warPlaneAdvLevel, userData.fighter_a_l) or 1

			--if self.totalHp ~= 0 then
				--self.battleManager.onWarPlane_Add:Handle(self, hp)
			--end

			--if userData.fighter_s_g ~= 0 and self.warPlaneSkinGid == 0 then
				--self.warPlaneSkinGid = userData.fighter_s_g
				--self.onWarPlaneSkinUpdate:Handle()
			--end
			--for client end

			if userData.fi_pe_r then
				self.warPlanePveTotalRate = self.warPlanePveTotalRate + userData.fi_pe_r
				self.warPlanePveRate = self.warPlanePveTotalRate / self.playerCount
			end

			self.totalHp = self.totalHp + hp
		end
	end

	--hp defence attack power level
	self.hp = self.hp + hp
	self.defence = self.defence + defence
	self.attack = self.attack + attack
	self.power = self.power + power
	self.level = self.level + level

	self.singleHp = self.hp / self.count
	self.singleLevel = MathFloor(self.level / self.count)

	self.singleDefence = self.defence / self.population
	self.singleAttack = self.attack / self.population
	self.singlePower = self.power / self.population

    --
    self:ParseArmorSkill(sourceId, addRate)
end

function class:ParseArmorSkill(sourceId, addRate)
	local armorSkillType = WarriorType2ArmorSkillType[self.wtype]
	if not armorSkillType then
		return
	end

    local asGid2Levels = self.battleManager.armors[sourceId]     --gid, level

	if asGid2Levels then
		if self.wtype == DWarriorType.GunMan then
			local skillLevel = asGid2Levels[ArmorSkillType.GunMan_AddActive] or -1
			if not self.armorSkillExtra then
				if skillLevel ~= -1 then
					self.armorSkillExtra = WarriorArmorSkill.new(ArmorSkillType.GunMan_AddActive, self)
					self.armorSkillExtra:MixSkillRate(skillLevel, addRate)
				end
			else
				self.armorSkillExtra:MixSkillRate(skillLevel, addRate)
			end

		elseif self.wtype == DWarriorType.BioTech then
			local skillLevel = asGid2Levels[ArmorSkillType.BioTech_PowerAttackPlus] or -1
			if not self.armorSkillExtra then
				if skillLevel ~= -1 then
					self.armorSkillExtra = WarriorArmorSkill.new(ArmorSkillType.BioTech_PowerAttackPlus, self)
					self.armorSkillExtra:MixSkillRate(skillLevel, addRate)
				end
			else
				self.armorSkillExtra:MixSkillRate(skillLevel, addRate)
			end
		end

		local skillLevel = asGid2Levels[armorSkillType] or -1
		if not self.armorSkill then
			if skillLevel ~= -1 then
				self.armorSkill = WarriorArmorSkill.new(armorSkillType, self)
				self.armorSkill:MixSkillRate(skillLevel, addRate)
			end
		else
			self.armorSkill:MixSkillRate(skillLevel, addRate)
		end
	else
		if self.armorSkill then
			self.armorSkill:MixSkillRate(-1, addRate)
		end

		if self.armorSkillExtra then
			self.armorSkillExtra:MixSkillRate(-1, addRate)
		end
	end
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

local transferKill = {
	[DWarriorType.WarPlane_Bot] = DWarriorType.WarPlane,
}
function class:BindKillGid(gidPlayerData)
	local bindWtype = transferKill[gidPlayerData.config.wtype]
	local playerCount = 0
	if bindWtype then
		for _, warrior in ipairs(self.army.warriors) do
			if warrior.wtype == bindWtype then
				for sourceId, count in pairs(gidPlayerData.datas) do
					if count and count > 0 then
						for _, playerData in pairs(warrior.gidPlayerDatas) do
							if playerData.datas[sourceId] then
								gidPlayerData.bindGid[sourceId] = playerData.gid
								playerCount = playerCount + 1
								break
							end
						end
					end
				end
				break
			end
		end
	end
	return playerCount
end

local CalShield = function (data, source, dmg, shield, clientHandle)
	if (not data.directDamage) and (0 < shield) then
		local shieldRatio = source and source.shieldDamageRatio or 1
		local sd = shield / shieldRatio

		if sd >= dmg then
			shield = shield - dmg * shieldRatio
			dmg = 0
		else
			dmg = dmg - sd
			shield = 0
			if clientHandle then
				clientHandle()
			end
		end
	end

	return dmg, shield
end

--�˺�����
function class:Damage(source, data)
	local dmg
	local needReturn = false
	if data.type ==  DamageType.DeathKill then
		dmg = self.hp
		self.hp = 0
	else
		if DamageType.Critical == data.type then
			dmg = (data.damageScale or 1.5) * data.damage
		elseif DamageType.AttackCritical == data.type then
			dmg = BattleHelper.AttackCriticalDamageRate * data.damage
		else
			dmg = data.damage
		end

		dmg = dmg * self.battleManager.pvpRate

		dmg, self.shield = CalShield(data, source, dmg, self.shield, function() self.onBuffRemove:Handle(BuffEffectGid.AddShield) end)
		dmg, self.overlayShield = CalShield(data, source, dmg, self.overlayShield, function() self.onBuffRemove:Handle(BuffEffectGid.AddShieldOverlay) end)

		if source then
			dmg = dmg * (1 + source.army.single_addDamageRate)
		end

		if not self.isTitan and not self.isWarPlane and data.minKillCount and 0 < data.minKillCount then
			local minDmg = data.minKillCount * self.singleHp
			if dmg < minDmg then
				dmg = minDmg + 0.6
			end
		end

		if self.army.subDamageRate2Warrior[self.wtype] then
			dmg = dmg * (1 - self.army.subDamageRate2Warrior[self.wtype])
		end


		if not data.ignoreImmunityRate then
			dmg = dmg * (1 - self.army.single_damageImmunityRate)
		end

		if 0 >= dmg then
			needReturn = true
		else
			self.hp = self.hp - dmg
		end
	end

	if data.callBack then
		data.callBack()
		data.callBack = nil
	end

	if needReturn then
		return
	end
	--for client
	--self.onShowDamageAmount:Handle(dmg, data.type)
	--for client end

	if self.isWorldBoss then
		if self.hp <= 0 then 
			self.hp = 1
		end
		--for server
		self.onShowDamageAmount:Handle(dmg)
		--for server end
	else
		if self.hp <= 0 then
			self.hp = 0
		end

		--deltaCount

		local deltaCount
		if self.isTitan or self.isWarPlane then
			deltaCount = self.count * (1 - self.hp / self.totalHp)
		else
			deltaCount = self.count - self.hp / self.singleHp
		end
		local attackDetail = {}
		if data.attackerGidData then
			attackDetail = source:GetAttackDetail(deltaCount, self.config, data.attackerGidData)
		else 
			
		end

		self:DamageForEachPlayer(deltaCount, attackDetail)
		if self.isTitan or self.isWarPlane then
			self:UpdateCountLogic(-deltaCount)
			--for client
			--self.onCountChange:Handle(-deltaCount, data)
			--for client end
			self.power = self.singlePower * self.population * (self.hp / self.totalHp)
		else
			self:UpdateCount(-deltaCount, data)
		end
	end
end

function class:DamageForEachPlayer(deltaCount, attackDetail)
	local deadDetail = self:UpdateDamage(deltaCount)
	self.onDamageForEachPlayer:Handle(attackDetail, deadDetail)
end

function class:UpdateCountLogic(count)
	self.count = self.count + count
	if self.count > 0 and self.count < 1e-5 then
		local allZero = true
		for _, playerData in ipairs(self.gidPlayerDatas) do
			if playerData.count > 0 then
				allZero = false
				break
			end
		end
		if allZero then
			self.count = 0
		end
	end
end

function class:RetreatTitanWp(count, retreatSid)
	self:UpdateCountLogic(count)
	self.population = self.config.population * self.count

	for _, gidPlayerData in ipairs(self.gidPlayerDatas) do
		local tHP = gidPlayerData:GetTitanWpHp(retreatSid, true)
		local THP = self.totalHp - tHP
		self.hp = math.min(THP, self.hp)
		self.hp = THP * self.hp / self.totalHp
		self.totalHp = THP
	end

	if self.totalHp <= 0 then
		self.totalHp = 0
		self.hp = 0
	end

	--update attack defence
	self.defence = self.singleDefence * self.population
	self.attack = self.singleAttack * self.population
	self.power = self.singlePower * self.population

	self.singleAttacks = {}

	--for client
	--self.onCountChange:Handle(count)
	--for client end

	--on dead
	if self.hp == 0 then
		if self.armorSkill then
			self.armorSkill:On_Dead()
		end
	end
end

function class:UpdateCount(count, data)
	self:UpdateCountLogic(count)

	self.population = self.config.population * self.count
	self.hp = self.singleHp * self.count

	if self.hp <= 0 then 
		self.hp = 0
	end

	--update attack defence 
	self.defence = self.singleDefence * self.population
	self.attack = self.singleAttack * self.population
	self.power = self.singlePower * self.population

	self.singleAttacks = {}

	--for client
	--self.onCountChange:Handle(count, data)
	--for client end

	--on dead
	if self.hp == 0 then
		if self.armorSkill then
			self.armorSkill:On_Dead()
		end
	end
end

local ignoreBeKilled = {
	[DWarriorType.WarPlane_Bot] = true,
}
function class:UpdateDamage(subCount)
	local deadData = {}			--sourceId1 ---gid1 count
											---gid2 count
											---gid3 count

	if not ignoreBeKilled[self.wtype] then
		for _, playerData in ipairs(self.gidPlayerDatas) do
			if playerData.count > 0 then
				subCount = self:UpdateDamageForEachPlayer(playerData, subCount, deadData)
				if subCount <= 0 then
					break
				end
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
	for sourceId, count in pairs(datas) do
		local deltaCount = (count / gidCount) * subCount
		count = count - deltaCount
		if self.hp == 0 then
			count = 0
		end
		
		if count <= 1e-5 then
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
	
	
	if #removeSourceIds > 0 then
		for _, sourceId in ipairs(removeSourceIds) do
		    playerData:RemovePlayer(sourceId)
			if self.titanSpells then
				for _, spell in pairs(self.titanSpells) do
					spell:RemovePlayer(sourceId)
				end
			end

			if self.warPlaneSpells then
				for _, spell in pairs(self.warPlaneSpells) do
					spell:RemovePlayer(sourceId)
				end
			end
		end
	end
	
	return leftCount
end

function class:GetAttackDetail(deltaCount, targetConfig, attackGidDatas)
	local result = {}		--sourceId1 
										-- gid1 count
										-- gid2 count 
										-- gid3 count
	local totalAttack = 0
	for _, playerDatas in ipairs(attackGidDatas) do
		totalAttack = totalAttack + playerDatas.attack
	end
	
	if totalAttack > 0 then 
		for _, playerDatas in ipairs(attackGidDatas) do
			local configAttack = playerDatas.config.attack
			local gid = playerDatas.config.gid
			for sourceId, count in pairs(playerDatas.datas) do
				local attack = count * configAttack
				local count = deltaCount * attack / totalAttack
				self:AddAttackData(sourceId, playerDatas.bindGid[sourceId] or gid, count, count * targetConfig.population, result)
			end
		end
	end

	return result
end

function class:AddAttackData(sourceId, gid, killCount, killPop, result)
	if not result[sourceId] then
		result[sourceId] = {}
	end

	if not result[sourceId][gid] then
		result[sourceId][gid] = {0, 0}
	end

	local datas = result[sourceId][gid]
	datas[1] = datas[1] + killCount
	datas[2] = datas[2] + killPop
end

function class:UpdateTech(playerTech, count, addRate)
	local addTech = TechData.new(self.battleRow, self.isAttackSide, self.wtype, self.battleManager.isPvp)
	addTech:Affect(playerTech, count)

	TechData.MixTech(self.tech, addTech, addRate)
end

return class
