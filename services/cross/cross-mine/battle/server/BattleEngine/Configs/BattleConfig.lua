require 'battle/server/BattleEngine/BattleGlobal'
require 'battle/server/BattleEngine/Configs/SoldierPassiveSkillConfig'

SpellPBConfig = class()
function SpellPBConfig:FromMp(mp)
	self.gid = mp.gid			--sp 
	self.effectGid = mp.e_id
	self.effectDatas = {mp.e_va, mp.e_va2, mp.e_va3, mp.e_va4}
	self.cd = mp.cd				--sp
	if self.effectGid == WarriorSpellEffectType.AngelSpell then
		self.cd = mp.e_va2
	end 
	self.doTime = mp.adt
	self.totalTime = mp.att
	
	self.costExp = mp.ce
	self.exp = mp.e 
end


WarriorPBConfig = class()
function WarriorPBConfig:FromMp(mp, passiveSkills)
	self.hp = mp.hp
	self.power = mp.pwr
	self.attackCD = mp.at_cd
	self.attackDo = mp.a_d
	self.doFrame = math.floor(self.attackDo / BattleHelper.FixedFrameTime) + 1
	self.totalFrame = math.floor(self.attackCD / BattleHelper.FixedFrameTime)
	self.population = mp.pop
	self.canCure = mp.can_c
	self.battleRow = mp.b_r
	self.buildingLevel = mp.b_lv
	self.wtype = mp.wty
	self.recruitTime = mp.rec_t
	self.level = mp.lv
	self.costData = mp.cost
	self.needTech = mp.pret or {}
	self.recruitBuilding = mp.rec_b
	self.region = BuildingType2SoldierRegion[self.recruitBuilding]
	self.attack = mp.atk
	self.defence = mp.def
	self.upkeep = mp.upk
	self.load = mp.ld
	self.weaponSpeed = mp.w_sp
	self.attackRange = mp.atr
	
	self.gid = mp.gid

	self.moveSpeed = mp.m_sp
    self.battleSpeed = mp.b_sp
	self.rank = self.wtype * 100 + self.level

	self.skills = mp.spe -- 技能

	self.order = mp.order
	self.fluidCost = mp.fluid_c
	self.costGlory = {}
	self.costGlory[67174429] = mp.cos_gl

	SoldierPassiveSkillConfig.PrepareSoldier(self, true)

	for i=1,#self.skills do
		local skillgid = self.skills[i]
		if GIDHelper.IsSoldierPassiveSkill(skillgid) then
			local passiveskill = passiveSkills.skills[skillgid]
			if passiveskill then
				passiveskill:AffectSoldier(self)
			end
		end
	end

	self.hp = self.hp * self.propertyRatios[SoldierPropertyType.HP]
	self.attack = self.attack * self.propertyRatios[SoldierPropertyType.Attack]
	self.defence = self.defence * self.propertyRatios[SoldierPropertyType.Defence]

	self.hpShow = mp.hp_s and mp.hp_s * self.propertyRatios[SoldierPropertyType.HP] or self.hp
	self.attackShow = mp.atk_s and mp.atk_s * self.propertyRatios[SoldierPropertyType.Attack] or self.attack
	self.defenceShow = mp.def_s and mp.def_s * self.propertyRatios[SoldierPropertyType.HP] or self.defence

	self.shieldDamageRatio = self.propertyRatios[SoldierPropertyType.ShieldDamage]	
	self.propertyRatios = nil

	self.updateSpells = mp.sk_a
end

function WarriorPBConfig:IsFarRange()
    return self.weaponSpeed ~= 0
end

WarriorPBConfigs = class()
function WarriorPBConfigs:ctor()
	self.configs = {}
end

function WarriorPBConfigs:FromMp(mpWarrior, passiveSkills)
	for _, item in ipairs(mpWarrior) do
		local warriorConf = WarriorPBConfig.new()
		warriorConf:FromMp(item, passiveSkills)
		self.configs[warriorConf.gid] = warriorConf
	end
end 


TowerSpellLevelConfig = class()
function TowerSpellLevelConfig:FromMp(mp)
	self.damage = mp.d
	self.range = mp.ran
	self.pveRatio = mp.p_ratio
	
	self.resTypes = mp.r_types
	self.restrainRatio = mp.r_ratio
	
	self.doTime = mp.d_t
	
	self.initCD = mp.i_cd
	self.cd = mp.cd 
end


TowerSpellConfigs = class()
function TowerSpellConfigs:ctor()
	self.configs = {}		--gid levels 
end

function TowerSpellConfigs:FromMp(mp)
	for _, v in ipairs(mp) do
		local levelConfigs = {}
		for _, lv in ipairs(v.lvs) do 
			local levelConfig = TowerSpellLevelConfig.new()
			levelConfig:FromMp(lv)
			table.insert(levelConfigs, levelConfig)
		end
		self.configs[v.gid] = levelConfigs 
	end
end

function TowerSpellConfigs:GetSpellConfig(gid)
	return self.configs[gid]
end

---@class HeroSuperSpellConfig
HeroSuperSpellConfig = class()
function HeroSuperSpellConfig:FromMp(mp)
	self.gid = mp.gid

	self.worldCD = mp.cd							--seconds
	self.battleCD = mp.cd1							--seconds
    self.descCD = mp.cd1
	self.duration = mp.duration						--seconds

	self.isActive = (mp.cd > 0)
	self.effectType = mp.eff_t[1]
	local result = {}
	local values = string.split( mp.eff_v[1], ',')
	for i = 1, #values do
		table.insert(result,tonumber(values[i]))
	end
	self.effectValues = result

	self.maxLevel = #values
	self.upgradeCost = mp.up_c
	self.upgradeType = mp.up_t

	self.preview = mp.pr
end

function HeroSuperSpellConfig:GetEffectData(level)
	return self.effectValues[level]
end

local AmountSpellGid = {
	[100859982] = true,
	[100859984] = true,
	[100859986] = true,
	[100860007] = true,
}
function HeroSuperSpellConfig:GetDes(level)
	local gid = self.gid
	local effectValue = self.effectValues[level]
	if not AmountSpellGid[gid] then
		effectValue = effectValue * 0.1
	end

	if gid == 100859987 then
		return MultiLanguage:GetGIDDescription(gid, SecondsToTime(self.duration,true),effectValue)
	elseif gid == 100859981 then
		return MultiLanguage:GetGIDDescription(gid, SecondsToTime(self.duration,true),effectValue, self.battleCD)
	elseif gid == 100859977 or gid == 100859985 then
		return MultiLanguage:GetGIDDescription(gid,effectValue , SecondsToTime(self.duration,true))
	elseif gid == 100859982 or gid == 100859984 or gid == 100859986 then
		return MultiLanguage:GetGIDDescription(gid,effectValue , self.descCD)
	elseif gid == 100860004 then
		return MultiLanguage:GetGIDDescription(gid, AddPercent(effectValue, true))
	elseif gid == 100860007 then
		return MultiLanguage:GetGIDDescription(gid, effectValue, AddPercent(16 + effectValue / 4, true), self.battleCD)
	else
		return MultiLanguage:GetGIDDescription(gid, effectValue)
	end
end


HeroSuperSpellConfigs = class()
function HeroSuperSpellConfigs:ctor()
	self.configs = {}		--gid levels
end

function HeroSuperSpellConfigs:FromMp(mp)
	for _, v in ipairs(mp) do
		local config = HeroSuperSpellConfig.new()
		config:FromMp(v)
		self.configs[v.gid] = config
	end
end

function HeroSuperSpellConfigs:GetConfig(gid)
	return self.configs[gid]
end

---@class BioTechSpellConfig
BioTechSpellConfig = class()
function BioTechSpellConfig:FromMp(mp)
	self.gid = mp.gid
	local result = {}
	local values = string.split( mp.e_d, ',')
	for i = 1, #values do
		table.insert(result,tonumber(values[i]))
	end
	self.effectValues = result
end

BioTechSpellConfigs = class()
function BioTechSpellConfigs:ctor()
	self.configs = {}
end

function BioTechSpellConfigs:FromMp(mp)
	for _, v in ipairs(mp) do
		local config = BioTechSpellConfig.new()
		config:FromMp(v)
		self.configs[v.gid] = config
	end
end

function BioTechSpellConfigs:GetConfig(gid)
	return self.configs[gid]
end

---@class SoldierUpdateSkillConfig
SoldierUpdateSkillConfig = class()
function SoldierUpdateSkillConfig:FromMp(mp)
	self.gid = mp.gid
	self.type = mp.type
	self.targetType = mp.type
	self.doTime = mp.d_t
	self.castLimit = mp.c_l
	self.castWait = mp.c_w
	self.castCD = mp.c_d
	self.targetCount = mp.tar

	self.effectValues = {}
	local values = string.split(mp.effs, ',')
	for i = 1, #values do
		table.insert(self.effectValues, tonumber(values[i]))
	end
end

---@class SoldierUpdateSkillConfigs
SoldierUpdateSkillConfigs = class()
function SoldierUpdateSkillConfigs:ctor()
	self.configs = {}
end

function SoldierUpdateSkillConfigs:FromMp(mp)
	if mp then
		for _, v in ipairs(mp) do
			local config = SoldierUpdateSkillConfig.new()
			config:FromMp(v)
			self.configs[v.gid] = config
		end
	end
end

function SoldierUpdateSkillConfigs:GetConfig(gid)
	return self.configs[gid]
end

---@class GVGItemConfig
---@field gid number
---@field effect number
---@field compose number[] 合成配方
---@field points number 使用积分
---@field quality number 品质
---@field sort number 排序
---@field type number 攻防类型
---@field useInEmpty boolean 空城可用
---@field effects number[]
---@field canBuy boolean 是否可以直接买
---@field price number 价格
local GVGItemConfig = class()

function GVGItemConfig:FromMp(mp)
	self.compose = mp.c
	self.gid = mp.g
	self.points = mp.p
	self.quality = mp.q
	self.sort = mp.s
	self.type = mp.t
	self.useInEmpty = mp.ue
	self.canBuy = mp.cb
	self.price = mp.price

	self.effects = mp.eff
end

function GVGItemConfig:GetItemName()
	return MultiLanguage:GetGIDName(self.gid)
end

function GVGItemConfig:GetName()
	return self:GetItemName()
end

function GVGItemConfig:GetItemDescription()
	return MultiLanguage:GetGVGGIDDescription(self.gid, self.effects, self.points)
end

---@class GVGItemConfigs
---@field itemConfigs GVGItemConfig[]
GVGItemConfigs = class()

---@public
function GVGItemConfigs:ctor()
	self.itemConfigs = {}
	self.itemType = {}
	self.compoundItems = {}
end

function GVGItemConfigs:FromMp(mp)
	if not mp then
		return
	end

	self.itemConfigs = {}

	self.itemType = {}
	self.compoundItems = {}
	local data
	if mp then
		for _, v in ipairs(mp) do
			data = GVGItemConfig.new()
			data:FromMp(v)
			self.itemConfigs[data.gid] = data

			if data.compose and data.compose[1] then
				table.insert(self.compoundItems, data)
			end

			if not self.itemType[data.type] then
				self.itemType[data.type] = {}
			end
			table.insert(self.itemType[data.type], data)
		end
	end
end

function GVGItemConfigs:GetItemConfig(gid)
	return self.itemConfigs[gid]
end

function GVGItemConfigs:GetAllItemConfig()
	return self.itemConfigs
end

function GVGItemConfigs:GetItemByType(type)
	return self.itemType[type] or {}
end

function GVGItemConfigs:GetItemComposeConfig()
	return self.compoundItems or {}
end


---@class TKItemConfig
local TKItemConfig = class()
function TKItemConfig:FromMp(mp)
	self.canBuy = mp.cb
	self.effectType = mp.e_t
	self.effects = mp.eff
	self.effects1 = mp.eff1
	self.gid = mp.g
	self.points = mp.p
	self.price = mp.price
	self.quality = mp.q
	self.revive = mp.revive
	self.sort = mp.s
	self.type = mp.t
	self.useInEmpty = mp.ue
	self.win = mp.win
	self.winEffect = mp.win_eff
end

function TKItemConfig:GetItemName()
	return MultiLanguage:GetGIDName(self.gid)
end

function TKItemConfig:GetName()
	return self:GetItemName()
end

function TKItemConfig:GetItemDescription()
	return MultiLanguage:GetTKGIDDescription(self.gid, self.effects, self.points, self.effects1, self.winEffect)
end

---@class TKItemConfigs
---@field itemConfigs TKItemConfig[]
TKItemConfigs = class()

---@public
function TKItemConfigs:ctor()
	self.itemConfigs = {}
	self.itemType = {}
end

function TKItemConfigs:FromMp(mp)
	if not mp then
		return
	end

	self.itemConfigs = {}

	self.itemType = {}
	self.compoundItems = {}
	local data
	if mp then
		for _, v in ipairs(mp) do
			data = TKItemConfig.new()
			data:FromMp(v)
			self.itemConfigs[data.gid] = data

			if not self.itemType[data.type] then
				self.itemType[data.type] = {}
			end
			table.insert(self.itemType[data.type], data)
		end
	end
end

function TKItemConfigs:GetItemConfig(gid)
	return self.itemConfigs[gid]
end

function TKItemConfigs:GetAllItemConfig()
	return self.itemConfigs
end

function TKItemConfigs:GetItemByType(type)
	return self.itemType[type] or {}
end

---@class BattleGlobalConfig
BattleGlobalConfig = class()

---@public
function BattleGlobalConfig:ctor()
	self.attackAmountRate = 0
end

function BattleGlobalConfig:FromMp(mp)
	if not mp then
		return
	end
	self.attackAmountRate = mp.a_a_r
end



