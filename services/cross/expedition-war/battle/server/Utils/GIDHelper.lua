GIDHelper = {}

TypeCategory = {
Building = 1,
Soldier = 2,
Effect = 3,
Property = 4,
Tech = 5,
Skill = 6,
Hero = 13,
Buff = 14,
}

PropertyCategory = {
Resource = 1,
Equip = 3,
Activity = 6,
CastleDeco = 7,
ChatBk = 8,
Patch = 9,
Badge = 10,
}

BuldingType = {
InnerCityBuilding = 1,-- 城内，
OutsideCityBuilding = 2, -- 城外
AllianceBuilding = 3, -- 联盟
NPCBuilding = 4,  -- 系统产生
MapBuilding = 5,  -- 玩家建筑
}

_EffectType = {
PercentTech = 1,
AmountTech = 2,
}

SoldierType = {
NormalSoldier = 1,
GhostSoldier = 2,
}

SkillType = {
Pet = 0,
SoldierActive = 1,
SoldierPassive = 2,
}

local Right24 = 2 ^ 24
function GIDHelper.GetGIDCategory(gid)
	return math.floor(gid / Right24)
end

local Right16 = 2 ^ 16
local Right8 = 2 ^ 8
function GIDHelper.GetGIDSubCategory(gid)
	local result = math.floor(gid / Right16)
	return math.fmod(result, Right8)
end

--[[
function GIDHelper.GetGIDCategory(gid)
	--return bit.rshift(gid, 24)
end

function GIDHelper.GetGIDSubCategory(gid)
	--return bit.band(bit.rshift(gid, 16), 0xff)
end
]]

-- EffectType function

function GIDHelper.IsPercentEffect(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Effect and GIDHelper.GetGIDSubCategory(gid) == _EffectType.PercentTech
end

function GIDHelper.IsEffect(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Effect
end

function GIDHelper.IsCastleDecoProp(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Property and GIDHelper.GetGIDSubCategory(gid) == PropertyCategory.CastleDeco
end

function GIDHelper.IsChatBkProp(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Property and GIDHelper.GetGIDSubCategory(gid) == PropertyCategory.ChatBk
end

function GIDHelper.IsActivityProp(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Property and GIDHelper.GetGIDSubCategory(gid) == PropertyCategory.Activity
end

function GIDHelper.IsEquip(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Property and GIDHelper.GetGIDSubCategory(gid) == PropertyCategory.Equip
end

function GIDHelper.IsPatch(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Property and GIDHelper.GetGIDSubCategory(gid) == PropertyCategory.Patch
end

function GIDHelper.IsBadge(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Property and GIDHelper.GetGIDSubCategory(gid) == PropertyCategory.Badge
end

function GIDHelper.IsResource(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Property and GIDHelper.GetGIDSubCategory(gid) == PropertyCategory.Resource
end

function GIDHelper.IsHero(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Hero
end

function GIDHelper.IsSkill(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Skill
end

function GIDHelper.IsSoldierActiveSkill(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Skill and GIDHelper.GetGIDSubCategory(gid) == SkillType.SoldierActive
end

function GIDHelper.IsSoldierPassiveSkill(gid)
	return GIDHelper.GetGIDCategory(gid) == TypeCategory.Skill and GIDHelper.GetGIDSubCategory(gid) == SkillType.SoldierPassive
end