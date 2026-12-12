require 'battle/server/BattleEngine/BattleGlobal'

BattleTechs = {}

BattleEffectGid = {
	---
	AddDefence_Defence = 50397325,
	AddHp_Defence = 50397262,
	AddAttack_Defence = 50397267,

	--
	AddAttack_Attack = 50397332,
	AddHp_Attack = 50397333,
	AddDefence_Attack = 50397313,

	---
	AddAttack_Front = 50397213,
	AddAttack_Middle = 50397215,
	AddAttack_Back = 50397217,

	AddDefence_Front = 50397275,
	AddDefence_Middle = 50397276,
	AddDefence_Back = 50397277,

	AddHp_Front = 50397214,
	AddHp_Middle = 50397216,
	AddHp_Back = 50397218,
	--
	AddDefence_All = 50397279,
	AddAttack_All = 50397254,
	AddHp_All = 50397255,

	--
	AddDamageToFar = 50397245,
	AddDamageToMiddle = 50397246,
	AddDamageToNear = 50397247,

	Evade_Front = 50397394, --近程闪避
	Evade_Middle = 50397395, --中程闪避
	Evade_Back = 50397396, --远程闪避
	Critical_Front = 50397398, --近程暴击
	Critical_Middle = 50397399, --中程暴击
	Critical_Back = 50397400, --远程暴击
	Accuracy_Front = 50397402, --近程命中
	Accuracy_Middle = 50397403, --中程命中
	Accuracy_Back = 50397404, --远程命中
	Evade_FromMiddle = 50397465,	--闪避来自中程所有伤害
	Evade_FromFar = 50397466,	--闪避来自远程所有伤害
	Evade_FromFront = 50397467,	--闪避来自近程所有伤害


	SubDamageFromFar = 50397335,
	SubDamageFromMiddle = 50397336,
	SubDamageFromNear = 50397337,

	--
	AddAttack_FightCar = 50397409,
	AddHp_FightCar = 50397410,

	AddAttack_Flame = 50397411,
	AddHp_Flame = 50397412,

	AddHp_ArmorMan = 50397413,

	SubDamageFromAll_ArmorMan = 50397407,
	AddDamageToAll_Cannon = 50397408,

	SubDamageFromAll_RocketMan = 50397414,
	SubDamageFromAll_Cannon = 50397415,

	Evade_TeslaMan = 50397416,
	Evade_LaserGun = 50397417,

	SubDamage_WhenMove = 50397421,

	--
	SubDamage_ForNear = 50397384,

	--
	AddAttack_ToNear = 50397422,
	AddAttack_ToMiddle = 50397423,
	AddAttack_ToFar = 50397424,
	AddAttack_ToBio =50397425,
	--
	SubAttack_ToNear = 50397426,
	SubAttack_ToMiddle = 50397427,
	SubAttack_ToFar = 50397428,
	SubAttack_ToBio = 50397429,

	SubAttack_ToAll = 50397430,

	--
	AddDefence_ToNear = 50397432,
	AddDefence_ToMiddle = 50397433,
	AddDefence_ToFar = 50397434 ,
	AddDefence_ToBio = 50397435 ,
	--
	SubDefence_ToNear = 50397436 ,
	SubDefence_ToMiddle = 50397437,
	SubDefence_ToFar = 50397438,
	SubDefence_ToBio = 50397439 ,

	--
	ReduceDamageAsDefence = 50397343,

	SubDamageFromAsDefence = 50397339,
	AddDamageFromAsDefence= 50397344,

	BioTech_AddAttack = 50397353,
	BioTech_AddHp = 50397354,
	BioTech_AddDefence = 50397355,
	BioTech_SubDamage = 50397362,
	BioTech_Evade = 50397397, --丧尸闪避
	BioTech_Critical = 50397401, --丧尸暴击
	BioTech_Accuracy = 50397405, --丧尸命中

	--titan
	Titan_Attack = 50397378,
	Titan_Defence = 50397379,
	Titan_Hp = 50397380,

	Titan_Bison_Hp = 50462864,
	Titan_Bison_Attack = 50462865,
	Titan_Bison_Defence = 50462866,

	Titan_Empress_Hp = 50462867,
	Titan_Empress_Attack = 50462868,
	Titan_Empress_Defence = 50462869,

	Titan_Attack_Sub = 50397385,
	Titan_Defence_Sub = 50397386,
	Titan_Hp_Sub = 50397387,

	Titan_Bison_AttackRate = 50397388,
	Titan_Bison_DefenceRate = 50397389,
	Titan_Bison_HpRate = 50397390,

	Titan_Empress_AttackRate = 50397391,
	Titan_Empress_DefenceRate = 50397392,
	Titan_Empress_HpRate = 50397393,

	Titan_Bison_AddDamageToMiddle = 50397441,
	Titan_Empress_AddDamageToFar = 50397442,

	--
	AddAttack_Amount_FootMan = 50462875,
	AddDefence_Amount_FootMan = 50462876,
	AddHp_Amount_FootMan = 50462877,

	AddAttack_Amount_Fighter = 50462878,
	AddDefence_Amount_Fighter = 50462879,
	AddHp_Amount_Fighter = 50462880,

	AddAttack_Amount_Fire = 50462881,
	AddDefence_Amount_Fire = 50462882,
	AddHp_Amount_Fire = 50462883,

	AddAttack_Amount_ArmorMan = 50462884,
	AddDefence_Amount_ArmorMan = 50462885,
	AddHp_Amount_ArmorMan = 50462886,

	AddAttack_Amount_GunMan = 50462887,
	AddDefence_Amount_GunMan = 50462888,
	AddHp_Amount_GunMan = 50462889,

	AddAttack_Amount_RocketMan = 50462890,
	AddDefence_Amount_RocketMan = 50462891,
	AddHp_Amount_RocketMan = 50462892,

	AddAttack_Amount_Moto = 50462893,
	AddDefence_Amount_Moto = 50462894,
	AddHp_Amount_Moto = 50462895,

	AddAttack_Amount_TeslaMan = 50462896,
	AddDefence_Amount_TeslaMan = 50462897,
	AddHp_Amount_TeslaMan = 50462898,

	AddAttack_Amount_Sniper = 50462899,
	AddDefence_Amount_Sniper = 50462900,
	AddHp_Amount_Sniper = 50462901,

	AddAttack_Amount_Cannon = 50462902,
	AddDefence_Amount_Cannon = 50462903,
	AddHp_Amount_Cannon = 50462904,

	AddAttack_Amount_ShieldCar = 50462905,
	AddDefence_Amount_ShieldCar = 50462906,
	AddHp_Amount_ShieldCar = 50462907,

	AddAttack_Amount_Laser = 50462908,
	AddDefence_Amount_Laser = 50462909,
	AddHp_Amount_Laser = 50462910,

	AddAttack_Amount_BioTech = 50462911,
	AddDefence_Amount_BioTech = 50462912,
	AddHp_Amount_BioTech = 50462913,

	--
	AddDamageTo_Titan = 50397459,
	SubDamageFrom_Titan = 50397460,


	--war plane
	WarPlane_AttackRate = 50397462,
	WarPlane_HpRate = 50397463,
	WarPlane_DefenceRate = 50397464,

	WarPlane_Attack = 50462917,
	WarPlane_Hp = 50462918,
	WarPlane_Defence = 50462919,
}

function BattleEffectGid.IsTitanSubTech(gid)
	return gid == BattleEffectGid.Titan_Attack_Sub or gid == BattleEffectGid.Titan_Defence_Sub or gid == BattleEffectGid.Titan_Hp_Sub
end

function BattleTechs.AddAttack(tech, data, rowType)
	if not rowType or tech.rowType == rowType then 
	    tech.attackScale = tech.attackScale + data
	end
end

function BattleTechs.AddHp(tech, data, rowType)
	if not rowType or tech.rowType == rowType then
	    tech.hpScale = tech.hpScale + data
	end 
end

function BattleTechs.AddDefence(tech, data, rowType)
	if not rowType or tech.rowType == rowType then 
	    tech.defenceScale = tech.defenceScale + data
	end 
end

function BattleTechs.AddHpAmount(tech, data)
	tech.hp = tech.hp + data
end

function BattleTechs.AddDefenceAmount(tech, data)
	tech.defence = tech.defence + data
end

function BattleTechs.AddAttackAmount(tech, data)
	tech.attack = tech.attack + data
end

function BattleTechs.AddEvade(tech, data, rowType, count)
	if not rowType or tech.rowType == rowType then
		local func = function(evadeValue, newV)
			evadeValue = evadeValue + newV
			if 0 > evadeValue then
				evadeValue = 0
			end
			if 0 < evadeValue then
				local factor = count * BattleHelper.EvadeCountLimitFactor
				if 1 > factor then
					evadeValue = evadeValue * math.sqrt(factor)
				end
			end
			return evadeValue
		end
		tech.evadeValueToMap:Update_RowType(SoldierRow.Front, data, func)
		tech.evadeValueToMap:Update_RowType(SoldierRow.Middle, data, func)
		tech.evadeValueToMap:Update_RowType(SoldierRow.Back, data, func)
		tech.evadeToMap:CoverMap(tech.evadeValueToMap, function(evadeValue)
			if evadeValue then
				return evadeValue / (evadeValue + 1)
			end
		end)
	end
end

function BattleTechs.AddEvade_ByRow(tech, data, rowType)
	tech.evadeValueToMap:Update_RowType(rowType, data)
	tech.evadeToMap:CoverMap(tech.evadeValueToMap, function(evadeValue)
		if evadeValue then
			return evadeValue / (evadeValue + 1)
		end
	end)
end

function BattleTechs.AddAccuracy(tech, data, rowType)
	if tech.rowType == rowType or not rowType then
		tech.accuracy = tech.accuracy + data
	end
end

function BattleTechs.AddCritical(tech, data, rowType)
	if tech.rowType == rowType or not rowType then
		tech.critical = tech.critical + data
	end
end

function BattleTechs.CheckFrontRow(tech)
	return tech.rowType == SoldierRow.Front
end

function BattleTechs.CheckAttackSide(tech)
	return tech.isAttackSide ~= nil and tech.isAttackSide == true
end

function BattleTechs.CheckDefenceSide(tech)
	return tech.isAttackSide ~= nil and tech.isAttackSide == false
end

function BattleTechs.CheckTitan(tech)
	return DWarriorType.IsTitan(tech.warriorType)
end

--- check warriorType
function BattleTechs.CheckWarriorType(tech, wType)
	return wType == tech.warriorType
end


function BattleTechs.AddDamageTo_ByRow(tech, data, rowType)
	tech.damageToMap:Update_RowType(rowType, data)
end

function BattleTechs.SubDamageTo_ByRow(tech, data, rowType)
	tech.damageToMap:Update_RowType(rowType, -data)
end

function BattleTechs.AddDamageTo_ForTitan(tech, data)
	tech.damageToMap:Update_Titan(data)
end

function BattleTechs.SubDamageFrom_ByRow(tech, data, rowType)
	tech.damageFromMap:Update_RowType(rowType, data)
end

function BattleTechs.AddDamageFrom_ByRow(tech, data, rowType)
	tech.damageFromMap:Update_RowType(rowType, -data)
end

function BattleTechs.Sub_DamageFrom_Moving(tech, data)
	tech.damageFromRate_Moving = tech.damageFromRate_Moving + data
end

function BattleTechs.SubDamageFrom_ForTitan(tech, data)
	tech.damageFromMap:Update_Titan(data)
end

function BattleTechs.Add_AttackToRow(tech, data, rowType)
	local attackScale2Types = tech:GetAttackScale2Types()
	if not rowType then
		for warriorType, _ in pairs(attackScale2Types) do		--all warrior types
			attackScale2Types[warriorType] = attackScale2Types[warriorType] + data
		end
	else
		local types = SoldierRow2WarriorTypes[rowType]
		for _, type in ipairs(types) do
			BattleTechs.Add_AttackToWarriorType(tech, data, type)
		end
	end
end

function BattleTechs.Add_AttackToWarriorType(tech, data, type)
	local attackScale2Types = tech:GetAttackScale2Types()
	attackScale2Types[type] = attackScale2Types[type] + data
end

function BattleTechs.Sub_AttackerToRow(tech, data, rowType)
	local subAttacker2Types = tech:GetSubAttacker2Types()
	if not rowType then
		for warriorType, _ in pairs(subAttacker2Types) do		--all warrior types
			subAttacker2Types[warriorType] = subAttacker2Types[warriorType] + data
		end
	else
		local types = SoldierRow2WarriorTypes[rowType]
		for _, type in ipairs(types) do
			BattleTechs.Sub_AttackerToWarriorType(tech, data, type)
		end
	end
end

function BattleTechs.Sub_AttackerToWarriorType(tech, data, type)
	local subAttacker2Types = tech:GetSubAttacker2Types()
	subAttacker2Types[type] = subAttacker2Types[type] + data
end


function BattleTechs.Add_DefenceToRow(tech, data, rowType)
	local defenceScale2Types = tech:GetDefenceScale2Types()
	if not rowType then
		for warriorType, _ in pairs(defenceScale2Types) do		--all warrior types
			tech.defenceScale2Types[warriorType] = defenceScale2Types[warriorType] + data
		end
	else
		local types = SoldierRow2WarriorTypes[rowType]
		for _, type in ipairs(types) do
			BattleTechs.Add_DefenceToWarriorType(tech, data, type)
		end
	end
end

function BattleTechs.Add_DefenceToWarriorType(tech, data, type)
	local defenceScale2Types = tech:GetDefenceScale2Types()
	defenceScale2Types[type] = defenceScale2Types[type] + data
end


function BattleTechs.Sub_DefenderToRow(tech, data, rowType)
	local subDefender2Types = tech:GetSubDefender2Types()
	if not rowType then
		for warriorType, _ in pairs(subDefender2Types) do		--all warrior types
			tech.subDefender2Types[warriorType] = subDefender2Types[warriorType] + data
		end
	else
		local types = SoldierRow2WarriorTypes[rowType]
		for _, type in ipairs(types) do
			BattleTechs.Sub_DefenderToWarriorType(tech, data, type)
		end
	end
end

function BattleTechs.Sub_DefenderToWarriorType(tech, data, type)
	local subDefender2Types = tech:GetSubDefender2Types()
	subDefender2Types[type] = subDefender2Types[type] + data
end


BattleEffect_RowType = {
	[BattleEffectGid.AddAttack_Front] = SoldierRow.Front,
	[BattleEffectGid.AddAttack_Middle] = SoldierRow.Middle,
	[BattleEffectGid.AddAttack_Back] = SoldierRow.Back,
	
	[BattleEffectGid.AddDefence_Front] = SoldierRow.Front,
	[BattleEffectGid.AddDefence_Middle] = SoldierRow.Middle,
	[BattleEffectGid.AddDefence_Back] = SoldierRow.Back,
	
	[BattleEffectGid.AddHp_Front] = SoldierRow.Front,
	[BattleEffectGid.AddHp_Middle] = SoldierRow.Middle,
	[BattleEffectGid.AddHp_Back] = SoldierRow.Back,


	[BattleEffectGid.AddDamageToFar] = SoldierRow.Back,
	[BattleEffectGid.AddDamageToMiddle] = SoldierRow.Middle,
	[BattleEffectGid.AddDamageToNear] = SoldierRow.Front,
	
	[BattleEffectGid.SubDamageFromFar] = SoldierRow.Back,
	[BattleEffectGid.SubDamageFromMiddle] = SoldierRow.Middle,
	[BattleEffectGid.SubDamageFromNear] = SoldierRow.Front,

	[BattleEffectGid.Evade_Front] = SoldierRow.Front,
	[BattleEffectGid.Evade_Middle] = SoldierRow.Middle,
	[BattleEffectGid.Evade_Back] = SoldierRow.Back,

	[BattleEffectGid.Evade_FromFront] = SoldierRow.Front,
	[BattleEffectGid.Evade_FromMiddle] = SoldierRow.Middle,
	[BattleEffectGid.Evade_FromFar] = SoldierRow.Back,

	[BattleEffectGid.Accuracy_Front] = SoldierRow.Front,
	[BattleEffectGid.Accuracy_Middle] = SoldierRow.Middle,
	[BattleEffectGid.Accuracy_Back] = SoldierRow.Back,
	
	[BattleEffectGid.Critical_Front] = SoldierRow.Front,
	[BattleEffectGid.Critical_Middle] = SoldierRow.Middle,
	[BattleEffectGid.Critical_Back] = SoldierRow.Back,

	[BattleEffectGid.AddAttack_ToNear] = SoldierRow.Front,
	[BattleEffectGid.AddAttack_ToMiddle] = SoldierRow.Middle,
	[BattleEffectGid.AddAttack_ToFar] = SoldierRow.Back,
	[BattleEffectGid.AddAttack_ToBio] = DWarriorType.BioTech,

	[BattleEffectGid.SubAttack_ToNear] = SoldierRow.Front,
	[BattleEffectGid.SubAttack_ToMiddle] = SoldierRow.Middle,
	[BattleEffectGid.SubAttack_ToFar] = SoldierRow.Back,
	[BattleEffectGid.SubAttack_ToBio] = DWarriorType.BioTech,

	[BattleEffectGid.AddDefence_ToNear] = SoldierRow.Front,
	[BattleEffectGid.AddDefence_ToMiddle] = SoldierRow.Middle,
	[BattleEffectGid.AddDefence_ToFar] = SoldierRow.Back,
	[BattleEffectGid.AddDefence_ToBio] = DWarriorType.BioTech,

	[BattleEffectGid.SubDefence_ToNear] = SoldierRow.Front,
	[BattleEffectGid.SubDefence_ToMiddle] = SoldierRow.Middle,
	[BattleEffectGid.SubDefence_ToFar] = SoldierRow.Back,
	[BattleEffectGid.SubDefence_ToBio] = DWarriorType.BioTech,

	[BattleEffectGid.Titan_Bison_AddDamageToMiddle] = SoldierRow.Middle,
	[BattleEffectGid.Titan_Empress_AddDamageToFar] = SoldierRow.Back,
}


BattleEffect_Condition = {
    [BattleEffectGid.AddHp_Defence] = BattleTechs.CheckDefenceSide,               --??] 
    [BattleEffectGid.AddAttack_Defence] = BattleTechs.CheckDefenceSide,               --??
    [BattleEffectGid.AddDefence_Defence] = BattleTechs.CheckDefenceSide,               --??
	
    [BattleEffectGid.AddHp_Attack] = BattleTechs.CheckAttackSide,               --??] 
    [BattleEffectGid.AddAttack_Attack] = BattleTechs.CheckAttackSide,               --??
    [BattleEffectGid.AddDefence_Attack] = BattleTechs.CheckAttackSide,               --??

	[BattleEffectGid.ReduceDamageAsDefence] = BattleTechs.CheckDefenceSide,               --??
	[BattleEffectGid.SubDamageFromAsDefence] = BattleTechs.CheckDefenceSide,               --??
	[BattleEffectGid.AddDamageFromAsDefence] = BattleTechs.CheckDefenceSide,               --??]

	[BattleEffectGid.SubDamage_ForNear] = BattleTechs.CheckFrontRow,               --??]
}

local TechGid2WarriorTypes = {
	[BattleEffectGid.Titan_Attack] = {DWarriorType.Titan_Bison, DWarriorType.Titan_Empress},
	[BattleEffectGid.Titan_Defence] = {DWarriorType.Titan_Bison, DWarriorType.Titan_Empress},
	[BattleEffectGid.Titan_Hp] ={DWarriorType.Titan_Bison, DWarriorType.Titan_Empress},


	[BattleEffectGid.Titan_Bison_Hp] = DWarriorType.Titan_Bison,
	[BattleEffectGid.Titan_Bison_Attack] = DWarriorType.Titan_Bison,
	[BattleEffectGid.Titan_Bison_Defence] = DWarriorType.Titan_Bison,

	[BattleEffectGid.Titan_Empress_Hp] = DWarriorType.Titan_Empress,
	[BattleEffectGid.Titan_Empress_Attack] = DWarriorType.Titan_Empress,
	[BattleEffectGid.Titan_Empress_Defence] = DWarriorType.Titan_Empress,


	[BattleEffectGid.Titan_Bison_HpRate] = DWarriorType.Titan_Bison,
	[BattleEffectGid.Titan_Bison_AttackRate] = DWarriorType.Titan_Bison,
	[BattleEffectGid.Titan_Bison_DefenceRate] = DWarriorType.Titan_Bison,

	[BattleEffectGid.Titan_Empress_HpRate] = DWarriorType.Titan_Empress,
	[BattleEffectGid.Titan_Empress_AttackRate] = DWarriorType.Titan_Empress,
	[BattleEffectGid.Titan_Empress_DefenceRate] =DWarriorType.Titan_Empress,

	--
	[BattleEffectGid.AddAttack_Amount_FootMan] = DWarriorType.FootMan,
	[BattleEffectGid.AddDefence_Amount_FootMan] = DWarriorType.FootMan,
	[BattleEffectGid.AddHp_Amount_FootMan] = DWarriorType.FootMan,


	[BattleEffectGid.AddAttack_Amount_Fire] = DWarriorType.FlameCar,
	[BattleEffectGid.AddDefence_Amount_Fire] = DWarriorType.FlameCar,
	[BattleEffectGid.AddHp_Amount_Fire] = DWarriorType.FlameCar,

	[BattleEffectGid.AddAttack_Amount_ArmorMan] = DWarriorType.ArmorMan,               --??
	[BattleEffectGid.AddDefence_Amount_ArmorMan] = DWarriorType.ArmorMan,               --??
	[BattleEffectGid.AddHp_Amount_ArmorMan] = DWarriorType.ArmorMan,               --??]

	[BattleEffectGid.AddAttack_Amount_GunMan] = DWarriorType.GunMan,               --??
	[BattleEffectGid.AddDefence_Amount_GunMan] = DWarriorType.GunMan,               --??
	[BattleEffectGid.AddHp_Amount_GunMan] = DWarriorType.GunMan,               --??]


	[BattleEffectGid.AddAttack_Amount_RocketMan] = DWarriorType.RocketMan,               --??
	[BattleEffectGid.AddDefence_Amount_RocketMan] = DWarriorType.RocketMan,               --??
	[BattleEffectGid.AddHp_Amount_RocketMan] = DWarriorType.RocketMan,               --??]

	[BattleEffectGid.AddAttack_Amount_Moto] = DWarriorType.Moto,               --??
	[BattleEffectGid.AddDefence_Amount_Moto] = DWarriorType.Moto,               --??
	[BattleEffectGid.AddHp_Amount_Moto] = DWarriorType.Moto,               --??]


	[BattleEffectGid.AddAttack_Amount_TeslaMan] = DWarriorType.TeslaMan,               --??
	[BattleEffectGid.AddDefence_Amount_TeslaMan] = DWarriorType.TeslaMan,               --??
	[BattleEffectGid.AddHp_Amount_TeslaMan] = DWarriorType.TeslaMan,               --??]


	[BattleEffectGid.AddAttack_Amount_Sniper] = DWarriorType.Sniper,               --??
	[BattleEffectGid.AddDefence_Amount_Sniper] = DWarriorType.Sniper,               --??
	[BattleEffectGid.AddHp_Amount_Sniper] = DWarriorType.Sniper,               --??]

	[BattleEffectGid.AddAttack_Amount_Cannon] = DWarriorType.Cannon,               --??
	[BattleEffectGid.AddDefence_Amount_Cannon] = DWarriorType.Cannon,               --??
	[BattleEffectGid.AddHp_Amount_Cannon] = DWarriorType.Cannon,               --??]

	[BattleEffectGid.AddAttack_Amount_ShieldCar] = DWarriorType.ShieldCar,               --??
	[BattleEffectGid.AddDefence_Amount_ShieldCar] = DWarriorType.ShieldCar,               --??
	[BattleEffectGid.AddHp_Amount_ShieldCar] = DWarriorType.ShieldCar,               --??]

	[BattleEffectGid.AddAttack_Amount_Laser] = DWarriorType.LaserGun,               --??
	[BattleEffectGid.AddDefence_Amount_Laser] = DWarriorType.LaserGun,               --??
	[BattleEffectGid.AddHp_Amount_Laser] = DWarriorType.LaserGun,               --??]

	[BattleEffectGid.AddAttack_Amount_BioTech] = DWarriorType.BioTech,               --??
	[BattleEffectGid.AddDefence_Amount_BioTech] = DWarriorType.BioTech,               --??
	[BattleEffectGid.AddHp_Amount_BioTech] = DWarriorType.BioTech,               --??]

	[BattleEffectGid.SubDamageFromAll_ArmorMan] = DWarriorType.ArmorMan,               --??
	[BattleEffectGid.AddDamageToAll_Cannon] = DWarriorType.Cannon,               --??]

	[BattleEffectGid.SubDamageFromAll_RocketMan] = DWarriorType.ArmorMan,               --??
	[BattleEffectGid.SubDamageFromAll_Cannon] = DWarriorType.Cannon,               --??]


	[BattleEffectGid.AddAttack_FightCar] = DWarriorType.FightCar,
	[BattleEffectGid.AddHp_FightCar] = DWarriorType.FightCar,

	[BattleEffectGid.AddAttack_Flame] = DWarriorType.FlameCar,
	[BattleEffectGid.AddHp_Flame] = DWarriorType.FlameCar,

	[BattleEffectGid.AddHp_ArmorMan] = DWarriorType.ArmorMan,

	[BattleEffectGid.Evade_TeslaMan] = DWarriorType.TeslaMan,
	[BattleEffectGid.Evade_LaserGun] = DWarriorType.LaserGun,


	[BattleEffectGid.WarPlane_Attack] = DWarriorType.WarPlane,
	[BattleEffectGid.WarPlane_Defence] = DWarriorType.WarPlane,
	[BattleEffectGid.WarPlane_Hp] = DWarriorType.WarPlane,
	[BattleEffectGid.WarPlane_AttackRate] = DWarriorType.WarPlane,
	[BattleEffectGid.WarPlane_DefenceRate] = DWarriorType.WarPlane,
	[BattleEffectGid.WarPlane_HpRate] = DWarriorType.WarPlane,
	[BattleEffectGid.Evade_FromMiddle] = DWarriorType.WarPlane,
	[BattleEffectGid.Evade_FromFar] = DWarriorType.WarPlane,
	[BattleEffectGid.Evade_FromFront] = DWarriorType.WarPlane,
}

BattleEffect_ExecuteFunctions = {
    [BattleEffectGid.AddDefence_Defence] = BattleTechs.AddDefence,
    [BattleEffectGid.AddHp_Defence] = BattleTechs.AddHp,
    [BattleEffectGid.AddAttack_Defence] = BattleTechs.AddAttack,
	
	[BattleEffectGid.AddDefence_Attack] = BattleTechs.AddDefence,
    [BattleEffectGid.AddHp_Attack] = BattleTechs.AddHp,
	[BattleEffectGid.AddAttack_Attack] = BattleTechs.AddAttack,
	
    [BattleEffectGid.AddAttack_Front] = BattleTechs.AddAttack,
	[BattleEffectGid.AddAttack_Middle] = BattleTechs.AddAttack,
	[BattleEffectGid.AddAttack_Back] = BattleTechs.AddAttack,
	
    [BattleEffectGid.AddDefence_Front] = BattleTechs.AddDefence,
    [BattleEffectGid.AddDefence_Middle] = BattleTechs.AddDefence,
    [BattleEffectGid.AddDefence_Back] = BattleTechs.AddDefence,
	
    [BattleEffectGid.AddHp_Front] = BattleTechs.AddHp,
    [BattleEffectGid.AddHp_Middle] = BattleTechs.AddHp,
    [BattleEffectGid.AddHp_Back] = BattleTechs.AddHp,
	
    [BattleEffectGid.AddDefence_All] = BattleTechs.AddDefence,
    [BattleEffectGid.AddAttack_All] = BattleTechs.AddAttack,
    [BattleEffectGid.AddHp_All] = BattleTechs.AddHp,


	[BattleEffectGid.AddAttack_FightCar] = BattleTechs.AddAttack,
	[BattleEffectGid.AddHp_FightCar] = BattleTechs.AddHp,

	[BattleEffectGid.AddAttack_Flame] = BattleTechs.AddAttack,
	[BattleEffectGid.AddHp_Flame] = BattleTechs.AddHp,

	[BattleEffectGid.AddHp_ArmorMan] = BattleTechs.AddHp,

	[BattleEffectGid.Evade_Front] = BattleTechs.AddEvade,
	[BattleEffectGid.Evade_Middle] = BattleTechs.AddEvade,
	[BattleEffectGid.Evade_Back] = BattleTechs.AddEvade,

	[BattleEffectGid.Evade_FromMiddle] = BattleTechs.AddEvade_ByRow,
	[BattleEffectGid.Evade_FromFar] = BattleTechs.AddEvade_ByRow,
	[BattleEffectGid.Evade_FromFront] = BattleTechs.AddEvade_ByRow,
	
	[BattleEffectGid.Accuracy_Front] = BattleTechs.AddAccuracy,
	[BattleEffectGid.Accuracy_Middle] = BattleTechs.AddAccuracy,
	[BattleEffectGid.Accuracy_Back] = BattleTechs.AddAccuracy,
	
	[BattleEffectGid.Critical_Front] = BattleTechs.AddCritical,
	[BattleEffectGid.Critical_Middle] = BattleTechs.AddCritical,
	[BattleEffectGid.Critical_Back] = BattleTechs.AddCritical,

	[BattleEffectGid.AddDamageToFar] = BattleTechs.AddDamageTo_ByRow,
	[BattleEffectGid.AddDamageToMiddle] = BattleTechs.AddDamageTo_ByRow,
	[BattleEffectGid.AddDamageToNear] = BattleTechs.AddDamageTo_ByRow,

	[BattleEffectGid.SubDamageFromFar] = BattleTechs.SubDamageFrom_ByRow,
	[BattleEffectGid.SubDamageFromMiddle] = BattleTechs.SubDamageFrom_ByRow,
	[BattleEffectGid.SubDamageFromNear] = BattleTechs.SubDamageFrom_ByRow,

	[BattleEffectGid.ReduceDamageAsDefence] = BattleTechs.SubDamageTo_ByRow,
	[BattleEffectGid.SubDamageFromAsDefence] = BattleTechs.SubDamageFrom_ByRow,               --??
	[BattleEffectGid.AddDamageFromAsDefence] = BattleTechs.AddDamageFrom_ByRow,               --??]

	[BattleEffectGid.SubDamage_ForNear] = BattleTechs.SubDamageFrom_ByRow,               --??


	[BattleEffectGid.AddDamageTo_Titan] = BattleTechs.AddDamageTo_ForTitan,
	[BattleEffectGid.SubDamageFrom_Titan] = BattleTechs.SubDamageFrom_ForTitan,

	[BattleEffectGid.Evade_TeslaMan] = BattleTechs.AddEvade,               --??
	[BattleEffectGid.Evade_LaserGun] = BattleTechs.AddEvade,               --??]

	[BattleEffectGid.SubDamageFromAll_ArmorMan] = BattleTechs.SubDamageFrom_ByRow,               --??
	[BattleEffectGid.AddDamageToAll_Cannon] = BattleTechs.AddDamageTo_ByRow,               --??]
	[BattleEffectGid.SubDamageFromAll_RocketMan] = BattleTechs.SubDamageFrom_ByRow,               --??
	[BattleEffectGid.SubDamageFromAll_Cannon] = BattleTechs.SubDamageFrom_ByRow,               --??]

	[BattleEffectGid.BioTech_AddDefence] = BattleTechs.AddDefence,
	[BattleEffectGid.BioTech_AddAttack] = BattleTechs.AddAttack,
	[BattleEffectGid.BioTech_AddHp] = BattleTechs.AddHp,
	[BattleEffectGid.BioTech_SubDamage] = BattleTechs.SubDamageFrom_ByRow,
	[BattleEffectGid.BioTech_Evade] = BattleTechs.AddEvade,
	[BattleEffectGid.BioTech_Accuracy] = BattleTechs.AddAccuracy,
	[BattleEffectGid.BioTech_Critical] = BattleTechs.AddCritical,

	[BattleEffectGid.Titan_Defence] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.Titan_Attack] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.Titan_Hp] = BattleTechs.AddHpAmount,

	[BattleEffectGid.Titan_Bison_Hp] = BattleTechs.AddHpAmount,
	[BattleEffectGid.Titan_Bison_Attack] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.Titan_Bison_Defence] = BattleTechs.AddDefenceAmount,

	[BattleEffectGid.Titan_Empress_Hp] = BattleTechs.AddHpAmount,
	[BattleEffectGid.Titan_Empress_Attack] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.Titan_Empress_Defence] = BattleTechs.AddDefenceAmount,

	--
	[BattleEffectGid.Titan_Bison_HpRate] = BattleTechs.AddHp,
	[BattleEffectGid.Titan_Bison_AttackRate] = BattleTechs.AddAttack,
	[BattleEffectGid.Titan_Bison_DefenceRate] = BattleTechs.AddDefence,

	[BattleEffectGid.Titan_Empress_HpRate] = BattleTechs.AddHp,
	[BattleEffectGid.Titan_Empress_AttackRate] = BattleTechs.AddAttack,
	[BattleEffectGid.Titan_Empress_DefenceRate] = BattleTechs.AddDefence,

	[BattleEffectGid.Titan_Bison_AddDamageToMiddle] = BattleTechs.AddDamageTo_ByRow,
	[BattleEffectGid.Titan_Empress_AddDamageToFar] = BattleTechs.AddDamageTo_ByRow,

	[BattleEffectGid.WarPlane_Attack] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.WarPlane_Defence] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.WarPlane_Hp] = BattleTechs.AddHpAmount,
	[BattleEffectGid.WarPlane_AttackRate] = BattleTechs.AddAttack,
	[BattleEffectGid.WarPlane_DefenceRate] = BattleTechs.AddDefence,
	[BattleEffectGid.WarPlane_HpRate] = BattleTechs.AddHp,

	[BattleEffectGid.AddAttack_Amount_FootMan] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_FootMan] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_FootMan] = BattleTechs.AddHpAmount,


	[BattleEffectGid.AddAttack_Amount_Fighter] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_Fighter] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_Fighter] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_Fire] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_Fire] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_Fire] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_ArmorMan] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_ArmorMan] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_ArmorMan] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_GunMan] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_GunMan] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_GunMan] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_RocketMan] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_RocketMan] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_RocketMan] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_Moto] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_Moto] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_Moto] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_TeslaMan] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_TeslaMan] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_TeslaMan] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_Sniper] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_Sniper] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_Sniper] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_Cannon] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_Cannon] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_Cannon] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_ShieldCar] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_ShieldCar] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_ShieldCar] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_Laser] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_Laser] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_Laser] = BattleTechs.AddHpAmount,

	[BattleEffectGid.AddAttack_Amount_BioTech] = BattleTechs.AddAttackAmount,
	[BattleEffectGid.AddDefence_Amount_BioTech] = BattleTechs.AddDefenceAmount,
	[BattleEffectGid.AddHp_Amount_BioTech] = BattleTechs.AddHpAmount,


	[BattleEffectGid.SubDamage_WhenMove] = BattleTechs.Sub_DamageFrom_Moving,               --??


	[BattleEffectGid.AddAttack_ToNear] = BattleTechs.Add_AttackToRow,
	[BattleEffectGid.AddAttack_ToMiddle] = BattleTechs.Add_AttackToRow,
	[BattleEffectGid.AddAttack_ToFar] = BattleTechs.Add_AttackToRow,
	[BattleEffectGid.AddAttack_ToBio] = BattleTechs.Add_AttackToWarriorType,

	[BattleEffectGid.SubAttack_ToNear] = BattleTechs.Sub_AttackerToRow,
	[BattleEffectGid.SubAttack_ToMiddle] = BattleTechs.Sub_AttackerToRow,
	[BattleEffectGid.SubAttack_ToFar] = BattleTechs.Sub_AttackerToRow,
	[BattleEffectGid.SubAttack_ToAll] = BattleTechs.Sub_AttackerToRow,
	[BattleEffectGid.SubAttack_ToBio] = BattleTechs.Sub_AttackerToWarriorType,


	[BattleEffectGid.AddDefence_ToNear] = BattleTechs.Add_DefenceToRow,
	[BattleEffectGid.AddDefence_ToMiddle] = BattleTechs.Add_DefenceToRow,
	[BattleEffectGid.AddDefence_ToFar] = BattleTechs.Add_DefenceToRow,
	[BattleEffectGid.AddDefence_ToBio] = BattleTechs.Add_DefenceToWarriorType,


	[BattleEffectGid.SubDefence_ToNear] = BattleTechs.Sub_DefenderToRow,
	[BattleEffectGid.SubDefence_ToMiddle] = BattleTechs.Sub_DefenderToRow,
	[BattleEffectGid.SubDefence_ToFar] = BattleTechs.Sub_DefenderToRow,
	[BattleEffectGid.SubDefence_ToBio] = BattleTechs.Sub_DefenderToWarriorType,
}


local FullRateTech = {
	[50397245] = 1,
	[50397246] = 1,
	[50397247] = 1,

	[50397335] = 1,
	[50397336] = 1,
	[50397337] = 1,

	[50397343] = 1,
	[50397344] = 1,
	[50397339] = 1,
}

function BattleTechs.ConvertAHD(data, isPvp)
	data = data * 1000
	if isPvp then
		if data < 1500 then
			data = 0.5 * data
		elseif data < 2500 then
			data = 0.4 * (data - 1500) + 1500 * 0.5
		elseif data < 3500 then
			data = 0.3 * (data - 2500) + 0.4 * 1000 + 1500 * 0.5
		else
			data = 0.25 * (data - 3500) + 0.3 * 1000 + 0.4 * 1000 + 0.5 * 1500
		end

	else
		data = 0.5 * data
	end
	return data / 1000
end


function BattleTechs.ConvertSubADRate(data)
	data = data * 1000
	if data < 500 then
		data = 0.2 * data
	elseif data < 1000 then
		data = 0.15 * (data - 500) + 500 * 0.2
	else
		data = 0.1 * (data - 1000) + 500 * 0.15 + 500 * 0.2
	end

	return data / 1000
end

local NoForBioTech = {
	[50397214] = true,
	[50397216] = true,
	[50397218] = true,
	[50397275] = true,
	[50397276] = true,
	[50397277] = true,
	[50397213] = true,
	[50397215] = true,
	[50397217] = true,
	[BattleEffectGid.Evade_Front] = true,
	[BattleEffectGid.Evade_Middle] = true,
	[BattleEffectGid.Evade_Back] = true,
	[BattleEffectGid.Critical_Front] = true,
	[BattleEffectGid.Critical_Middle] = true,
	[BattleEffectGid.Critical_Back] = true,
	[BattleEffectGid.Accuracy_Front] = true,
	[BattleEffectGid.Accuracy_Middle] = true,
	[BattleEffectGid.Accuracy_Back] = true,
}

local BioOnlyTech = {
	[BattleEffectGid.BioTech_AddAttack] = true,
	[BattleEffectGid.BioTech_AddHp] = true,
	[BattleEffectGid.BioTech_AddDefence] = true,
	[BattleEffectGid.BioTech_SubDamage] = true,
	[BattleEffectGid.BioTech_Evade] = true,
	[BattleEffectGid.BioTech_Critical] = true,
	[BattleEffectGid.BioTech_Accuracy] = true,
}

local TitanOnlyTech = {
	[BattleEffectGid.Titan_Attack] = true,
	[BattleEffectGid.Titan_Defence] = true,
	[BattleEffectGid.Titan_Hp] = true,

	[BattleEffectGid.Titan_Bison_Hp] = true,
	[BattleEffectGid.Titan_Bison_Attack] = true,
	[BattleEffectGid.Titan_Bison_Defence] = true,

	[BattleEffectGid.Titan_Empress_Hp] = true,
	[BattleEffectGid.Titan_Empress_Attack] = true,
	[BattleEffectGid.Titan_Empress_Defence] = true,

	[BattleEffectGid.Titan_Empress_HpRate] = true,
	[BattleEffectGid.Titan_Empress_AttackRate] = true,
	[BattleEffectGid.Titan_Empress_DefenceRate] = true,

	[BattleEffectGid.Titan_Bison_HpRate] = true,
	[BattleEffectGid.Titan_Bison_AttackRate] = true,
	[BattleEffectGid.Titan_Bison_DefenceRate] = true,

	[BattleEffectGid.SubAttack_ToAll] = true,

	[BattleEffectGid.Titan_Bison_AddDamageToMiddle] = true,
	[BattleEffectGid.Titan_Empress_AddDamageToFar] = true,
}

local WarPlaneOnlyTech = {
	[BattleEffectGid.WarPlane_Defence] = true,
	[BattleEffectGid.WarPlane_AttackRate] = true,
	[BattleEffectGid.WarPlane_HpRate] = true,
	[BattleEffectGid.WarPlane_DefenceRate] = true,

	[BattleEffectGid.WarPlane_Attack] = true,
	[BattleEffectGid.WarPlane_Hp] = true,
	[BattleEffectGid.WarPlane_Defence] = true,

	[BattleEffectGid.Evade_FromMiddle] = true,
	[BattleEffectGid.Evade_FromFar] = true,
	[BattleEffectGid.Evade_FromFront] = true,
}


local OnlyNormaWarriorTechs = {
	[BattleEffectGid.AddAttack_ToNear] = true,
	[BattleEffectGid.AddAttack_ToMiddle] = true,
	[BattleEffectGid.AddAttack_ToFar] = true,
	[BattleEffectGid.AddAttack_ToBio] = true,
	--
	[BattleEffectGid.SubAttack_ToNear] = true,
	[BattleEffectGid.SubAttack_ToMiddle] = true,
	[BattleEffectGid.SubAttack_ToFar] = true,
	[BattleEffectGid.SubAttack_ToBio] = true,
	[BattleEffectGid.SubAttack_ToAll] = true,

	[BattleEffectGid.AddDefence_ToNear] = true,
	[BattleEffectGid.AddDefence_ToMiddle] = true,
	[BattleEffectGid.AddDefence_ToFar] = true,
	[BattleEffectGid.AddDefence_ToBio] = true,

	[BattleEffectGid.SubDefence_ToNear] = true,
	[BattleEffectGid.SubDefence_ToMiddle] = true,
	[BattleEffectGid.SubDefence_ToFar] = true,
	[BattleEffectGid.SubDefence_ToBio] = true,
}


local function IsAmountTech(gid)
	local fun = BattleEffect_ExecuteFunctions[gid]
	return fun == BattleTechs.AddAttackAmount or fun == BattleTechs.AddDefenceAmount or fun == BattleTechs.AddHpAmount
end


function BattleTechs.Affect(gid, data, tech, count)
	if not BattleEffect_ExecuteFunctions[gid] then
		return
	end

	if DWarriorType.IsTitan(tech.warriorType) and not TitanOnlyTech[gid] then		--泰坦只能由泰坦科技加成
		return
	end

	if DWarriorType.IsWarPlane(tech.warriorType) and not WarPlaneOnlyTech[gid] then  --飞机只能由飞机科技加成
		return
	end

	if tech.warriorType == DWarriorType.BioTech and NoForBioTech[gid] then			--生化兵不需要某些科技
		return
	end

	if tech.warriorType ~= DWarriorType.BioTech and BioOnlyTech[gid] then			--生化科技不对普通兵生效
		return
	end

	if OnlyNormaWarriorTechs[gid] and not DWarriorType.IsCommonWarrior(tech.warriorType) then
		return
	end

	local check = true

	local checkWarriors = TechGid2WarriorTypes[gid]
	if checkWarriors then
		check = false
		if type(checkWarriors) == "table" and #checkWarriors > 0 then
			for _, v in ipairs(checkWarriors) do
				if v == tech.warriorType then
					check = true
					break
				end
			end
		else
			check = tech.warriorType == checkWarriors
		end
	else
		if BattleEffect_Condition[gid] then
			check = BattleEffect_Condition[gid](tech)
		end
	end

	if check then
		local techData = IsAmountTech(gid) and data or data / 1000
		BattleEffect_ExecuteFunctions[gid](tech, techData, BattleEffect_RowType[gid], count)
	end
end

function BattleTechs.SubTechForTitan(attack, defence, hp, subTechs)
	for gid, value in pairs(subTechs) do
		local rate = 1 - value / 1000
		if gid == BattleEffectGid.Titan_Attack_Sub then
			attack = attack * rate
		elseif gid == BattleEffectGid.Titan_Defence_Sub then
			defence = defence * rate
		elseif gid == BattleEffectGid.Titan_Hp_Sub then
			hp = hp * rate
		end
	end

	return attack, defence, hp
end

