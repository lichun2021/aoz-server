require 'battle/server/BattleEngine/BattleGlobal'

local SoldierPassiveSkill = class()

function SoldierPassiveSkill:FromMp(mp)
	self.gid = mp.gid
	self.effectdata = {}
	for i=1,#mp.effs,2 do
		local effectid = mp.effs[i]
		local effectvalue = mp.effs[i+1]
		if not self.effectdata[effectid] then
			self.effectdata[effectid] = 0
		end
		
		self.effectdata[effectid] = self.effectdata[effectid] + effectvalue
	end
end

function SoldierPassiveSkill:AffectSoldier(soldierConfig)
	for effectid,effectvalue in pairs(self.effectdata) do
		local v = nil
		local p = effectvalue / 1000
		v = SoldierPropertyEffect[effectid]
		if v then
			soldierConfig.propertyRatios[v] = soldierConfig.propertyRatios[v] + p
		end
		
		v = SoldierAttackEffect[effectid]
		if v then
			soldierConfig.sideRatios.attack[v] = soldierConfig.sideRatios.attack[v] + p
		end
		
		v = SoldierDefendEffect[effectid]
		if v then
			soldierConfig.sideRatios.defend[v] = soldierConfig.sideRatios.defend[v] + p
		end
		
		v = TargetRegionEffect[effectid]
		if v then
			soldierConfig.damageRatioOnRegions[v] = soldierConfig.damageRatioOnRegions[v] + p
		end
		
		v = TargetRowEffect[effectid]
		if v then
			soldierConfig.damageRatioOnRows[v] = soldierConfig.damageRatioOnRows[v] + p
		end
	end
end

function SoldierPassiveSkill:GetDesc()
	local effectDesc = ''
	for k,v in pairs(self.effectdata) do
		effectDesc = effectDesc .. MultiLanguage:GetGIDName(k) .. ':' .. v .. ' '
	end
	return 'name: ' .. MultiLanguage:GetGIDName(self.gid) .. ' effects: ' .. effectDesc
end

SoldierPassiveSkillConfig = class()

function SoldierPassiveSkillConfig:FromMp(mp)
	self.skills = {}
	for _,v in ipairs(mp) do
		local passiveSkill = SoldierPassiveSkill.new()
		passiveSkill:FromMp(v)
		self.skills[passiveSkill.gid] = passiveSkill
	end
end

function SoldierPassiveSkillConfig:GetSkillById(gid)
	return self.skills[gid]
end

function SoldierPassiveSkillConfig.PrepareSoldier(item, isSoldier)
	if isSoldier then
		if (not item.propertyRatios) or (not item.sideRatios) then
			item.propertyRatios = {}
			item.sideRatios = {}
			item.sideRatios.attack = {}
			item.sideRatios.defend = {}
			for _,v in pairs(SoldierPropertyType) do
				item.propertyRatios[v] = 1
				item.sideRatios.attack[v] = 1
				item.sideRatios.defend[v] = 1
			end
		end
	end
	
--[[	if not item.damageRatioOnRegions then
		item.damageRatioOnRegions = {}
		for _,v in pairs(SoldierRegion) do
			item.damageRatioOnRegions[v] = 0
		end
	end]]
	
	if not item.damageRatioOnRows then 
		item.damageRatioOnRows = {}
		for _,v in pairs(SoldierRow) do
			item.damageRatioOnRows[v] = 0
		end
	end
end
