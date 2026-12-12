require 'battle/server/BattleEngine/BattleGlobal'

---@class SoldierActiveSkillEffect
local SkillEffectData = class()

function SkillEffectData:ctor(effectType, effectData, targetCount)
	self.type = effectType
	self.effectData = effectData
	if SkillEffectType.Buff ~= self.type and self.effectData > 0 then
		self.effectData = self.effectData / 1000
	end
	
	if 0 < targetCount then
		self.preferType = math.floor(targetCount / 100)
		self.targetCount = targetCount % 100
	else
		self.targetCount = targetCount
	end
end

function SkillEffectData:DataSetFinish()
	self.targetType = GetTargetTypeByEffectTypeAndCount(self.type, self.targetCount)
end

---@class SoldierActiveSkill
local SoldierActiveSkill = class()

function SoldierActiveSkill:FromMp(mp)
	self.gid = mp.gid
	self.type = mp.skill_t
	self.sideType = mp.side_t
	self.totalFrame = math.floor(mp.a_t * BattleHelper.FPS)
	self.doFrame = math.floor(mp.d_t * BattleHelper.FPS)
	self.isSilentSkill = (0 >= self.totalFrame)
	self.castLimit = mp.c_l
	self.castWait = mp.c_w
	self.isByCount = (mp.c_t == SkillCastType.ByCount)
	if self.isByCount then
		self.castCD = mp.c_d
	else
		self.castChance = mp.c_d / 1000
	end
	
	---@type SoldierActiveSkillEffect[]
	self.effects = {}
	---@type table<number,number>
	self.targetTypes = {}
	for i=1,#mp.effs,3 do
		local effect = SkillEffectData.new(mp.effs[i], mp.effs[i+1], mp.effs[i+2])
		self:AddEffect(effect)
	end
end

function SoldierActiveSkill:AddEffect(effect)
	effect:DataSetFinish()
	local skilltype = SkillEffectValidSkillType[effect.type]
	if (not skilltype) or skilltype == self.type then
		table.insert(self.effects, effect)
		
		if not self.targetTypes[effect.targetType] then
			self.targetTypes[effect.targetType] = 0
		end
	end
end

function SoldierActiveSkill:IsValidForSide(isAttack)
	return (SkillSideType.All == self.sideType) or (isAttack == (SkillSideType.Attack == self.sideType))
end

function SoldierActiveSkill:IsAttackerSkill()
	return SkillCastCondition.Attacker == self.type
end

function SoldierActiveSkill:GetDesc()
	return 'name:' .. MultiLanguage:GetGIDName(self.gid) .. ' cast limit:' .. self.castLimit .. (self.isSilentSkill and ' silent ' or ' not silent ') .. (self.isByCount and ('by count:' .. self.castCD) or ('by chance:' .. self.castChance))
end

---@class SoldierActiveSkillConfig 
SoldierActiveSkillConfig = class()

function SoldierActiveSkillConfig:FromMp(mp)
	---@type table<number, SoldierActiveSkill>
	self.skills = {}
	for _,v in ipairs(mp) do
		local activeSkill = SoldierActiveSkill.new()
		activeSkill:FromMp(v)
		self.skills[activeSkill.gid] = activeSkill
	end
end

function SoldierActiveSkillConfig:GetSkillById(gid)
	return self.skills[gid]
end
