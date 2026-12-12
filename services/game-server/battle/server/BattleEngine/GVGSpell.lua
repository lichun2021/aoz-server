require 'battle/server/BattleEngine/BattleGlobal'

local GVGSpellBase = class()
function GVGSpellBase:ctor(army, gid, effects)
	self.army = army
	self.targetArmy = army.targetArmy
	self.battleManager = army.battleManager
	self.gid = gid
	self.effects = effects

	self.started = false
end

--buff spell
function GVGSpellBase:ParseBuffConfig(buffGid)
	self.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid)
	self.buffGid = self.buffConfig.gid
	self.effectGids = self.buffConfig.effectIdArray
	self.buffLastFrame = self.buffConfig.lastFrame
	self.effectValues = {}

	for _, gid in ipairs(self.effectGids) do
		self.effectValues[gid] = self.buffConfig.effectValueArray[gid][1]
	end
end

function GVGSpellBase:Update()

end

function GVGSpellBase:Finish()
end

local GVG_DamageRebound = class(GVGSpellBase)		--前N秒 反弹
function GVG_DamageRebound:ctor(army,  gid, effects)
	GVGSpellBase.ctor(self, army,  gid, effects)

	self.cd = self.effects[1] * BattleHelper.FPS
	self.refDamageRate = self.effects[2] / 1000
end

function GVG_DamageRebound:Update()
	if not self.executed then
		self.battleManager.onGVGSpellExecute:Handle(self.gid, self.army)
		self.executed = true
	end
	self.army.single_refDamageRate = self.army.single_refDamageRate + self.refDamageRate
	self.cd = self.cd - 1
	if self.cd <= 0 then
		self:Finish()
	end
end

function GVG_DamageRebound:Finish()
	self.finished = true
end


local GVG_Mine = class(GVGSpellBase)
function GVG_Mine:ctor(army,  gid, effects)
	GVGSpellBase.ctor(self, army,  gid, effects)

	self.killCountRate = self.effects[1] / 1000
end

function GVG_Mine:OnStart()
	for _, target in ipairs(self.targetArmy.warriors) do
		table.insert(target.damageData, {damage = target.hp * self.killCountRate, delay = BattleHelper.FPS / 2, spellGid = self.gid, minKillCount = 1 })
	end
	self.battleManager.onGVGSpellExecute:Handle(self.gid, self.targetArmy)
	self.finished = true
end

function GVG_Mine:Update()
	if not self.started then
		self.started = true
		self:OnStart()
	end
end


local GVG_OneLastEffect = class(GVGSpellBase)
function GVG_OneLastEffect:ctor(army,  gid, effects)
	GVGSpellBase.ctor(self, army,  gid, effects)

	self.cd = self.effects[1] * BattleHelper.FPS
	self.damageRate1 = self.effects[2] / 1000
	self.damageRate2 = self.effects[3] / 1000

	self.state = 0
end


function GVG_OneLastEffect:Update()
	if self.state == 0 then
		self.state = 1
		self.battleManager.onGVGSpellExecute:Handle(self.gid, self.army, 1)

	elseif self.state == 1 then
		self.cd = self.cd - 1
		if self.cd <= 0 then
			self.state = 2
			self.battleManager.onGVGSpellExecute:Handle(self.gid, self.army, 2)
		end
	end

	self.army.single_addDamageRate = self.army.single_addDamageRate + (self.state == 2 and self.damageRate2 or self.damageRate1)
end


local GVG_SuperShield = class(GVGSpellBase)
function GVG_SuperShield:ctor(army,  gid, effects)
	GVGSpellBase.ctor(self, army,  gid, effects)

	self.shieldRate = self.effects[1] / 1000
	self.cd = self.effects[2] * BattleHelper.FPS
	self.refDamageRate = self.effects[3] / 1000
end

function GVG_SuperShield:OnStart()
	for _, warrior in ipairs(self.army.warriors) do
		warrior.shield = warrior.shield + warrior.hp * self.shieldRate
		warrior.onBuffAdd:Handle(BuffEffectGid.AddShield)
	end
	self.battleManager.onGVGSpellExecute:Handle(self.gid, self.army)
end

function GVG_SuperShield:Update()
	if not self.started then
		self.started = true
		self:OnStart()
	else
		self.army.single_refDamageRate = self.army.single_refDamageRate + self.refDamageRate
		self.cd = self.cd - 1
		if self.cd <= 0 then
			self:Finish()
		end
	end
end

function GVG_SuperShield:Finish()
	self.finished = true
end

local GVG_GasBomb = class(GVGSpellBase)
function GVG_GasBomb:ctor(army,  gid, effects)
	GVGSpellBase.ctor(self, army,  gid, effects)

	self.cd = self.effects[1] * BattleHelper.FPS
	self.killCountRate = self.effects[2] / 1000
	self.exeCD = BattleHelper.FPS
end

function GVG_GasBomb:OnStart()
	self.battleManager.onGVGSpellExecute:Handle(self.gid, self.targetArmy, 1)
end

function GVG_GasBomb:Update()
	if not self.started then
		self.started = true
		self:OnStart()
	else
		self.exeCD = self.exeCD - 1
		if self.exeCD <= 0 then
			self.exeCD = BattleHelper.FPS
			for _, target in ipairs(self.targetArmy.warriors) do
				table.insert(target.damageData, {damage = target.hp * self.killCountRate, delay = 1, minKillCount = 1})
			end
		end

		self.cd = self.cd - 1
		if self.cd <= 0 then
			self:Finish()
		end
	end
end


function GVG_GasBomb:Finish()
	self.finished = true
	self.battleManager.onGVGSpellExecute:Handle(self.gid, self.targetArmy, 2)
end


local GVG_FrozenEnemy = class(GVGSpellBase)
function GVG_FrozenEnemy:ctor(army,  gid, effects)
	GVGSpellBase.ctor(self, army,  gid, effects)

	self.cd = self.effects[1] * BattleHelper.FPS
end

function GVG_FrozenEnemy:OnStart()
	for _, warrior in ipairs(self.targetArmy.warriors) do
		warrior.frozenEnemy = true
		warrior:StartFaint(self.cd)
	end
	self.battleManager.onGVGSpellExecute:Handle(self.gid, self.targetArmy, 1)
end

function GVG_FrozenEnemy:Update()
	if not self.started then
		self.started = true
		self:OnStart()
	else
		self.cd = self.cd - 1
		if self.cd <= 0 then
			self:Finish()
		end
	end
end


function GVG_FrozenEnemy:Finish()
	self.battleManager.onGVGSpellExecute:Handle(self.gid, self.targetArmy, 2)
	self.finished = true
end

local GVG_DarkBuff = class(GVGSpellBase)
function GVG_DarkBuff:ctor(army,  gid, effects, spcialValue)
	GVGSpellBase.ctor(self, army,  gid, effects)

	self:ParseBuffConfig(self.effects[1])
	for gid, _ in pairs(self.effectValues) do
		self.effectValues[gid] = spcialValue / 1000
	end
end

function GVG_DarkBuff:Update()
	if not self.started then
		self.started = true
		self:OnStart()
	end
end

function GVG_DarkBuff:OnStart()
	for _, warrior in ipairs(self.army.warriors) do
		warrior.buffManager:AddBuffMix(self.buffGid, self.effectGids, self.effectValues, self.buffLastFrame)
	end
end

local GVGTechSpells = {
	[GVGSpellType.Attack_ForDef] = true,
	[GVGSpellType.Defence_ForDef] = true,
	[GVGSpellType.AD_ForDef] = true,
	[GVGSpellType.Attack_ForAtt] = true,
	[GVGSpellType.Defence_ForAtt] = true,
	[GVGSpellType.AD_ForAtt] = true,
	[GVGSpellType.Anti_Middle] = true,
	[GVGSpellType.Anti_Back] = true,
	[GVGSpellType.Doping] = true,
}

local Gid2GVGSpell = {
	[GVGSpellType.DamageRebound] = GVG_DamageRebound,
	[GVGSpellType.Mine] = GVG_Mine,
	[GVGSpellType.OneLastEffect] = GVG_OneLastEffect,
	[GVGSpellType.SuperShield] = GVG_SuperShield,

	[GVGSpellType.GasBomb] = GVG_GasBomb,

	[GVGSpellType.FrozenEnemy] = GVG_FrozenEnemy,
	[GVGSpellType.DarkBuff] = GVG_DarkBuff,
}

function CreateGVGSpells(gidArray, sourceId, army, spellConfigs, spcialValue)
	local result = {}
	local battleManager = army.battleManager
	for _, gid in ipairs(gidArray) do
		local effects = spellConfigs:GetItemConfig(gid).effects
		if GVGTechSpells[gid] then
			local userTech = battleManager.user2Techs[sourceId]
			for i = 1, #effects, 2 do
				local techGid = effects[i]
				local techValue = effects[i+1]
				if not userTech[techGid] then
					userTech[techGid] = 0
				end
				userTech[techGid] = userTech[techGid] + techValue
			end

			if gid == GVGSpellType.Doping then
				army.endDeath = true
			end

			battleManager.onGVGSpellExecute:Handle(gid, army)
		else
            if Gid2GVGSpell[gid] then
                table.insert(result, Gid2GVGSpell[gid].new(army, gid, effects, spcialValue))
            end
		end
	end

	return result
end
