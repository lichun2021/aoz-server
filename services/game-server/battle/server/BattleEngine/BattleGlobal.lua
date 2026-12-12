require "battle/server/Utils/Class"
require "battle/server/Utils/GIDHelper"
require "battle/server/EventType"
require "battle/server/EventHandler"
require "battle/server/EventManager"
require "battle/server/BattleEngine/BattleHelper"

MathPow = math.pow
MathFloor = math.floor
MathAbs = math.abs
MathMin = math.min
MathMax = math.max

math.round = function(num)
    return math.floor(num + 0.5)
end

MathRound = math.round


function ListToTable(mp)
	if not mp then
		return
	end
	
    local result = {}
	
    for i = 1, #mp, 2 do
        result[mp[i]] = mp[i + 1]
    end

    return result
end

function ListToTableExt(mp)
	if not mp then
		return
	end

	local result = {}

	for i = 1, #mp do
		result[mp[i]] = 1
	end

	return result
end


function TableToList(tab)
    if tab then
        local ret = {}
        for _, v in pairs(tab) do
            table.insert(ret, v)
        end
        return ret
    end
end


function GetKeyCountInTable(tab)
    local ret = 0
    if tab then
        for k, v in pairs(tab) do
            ret = ret + 1
        end
    end
	return ret
end

--[gid] = count --> [1] = {gid = , count = }
function TableToVary(data)
    local result = {}

    for k, v in pairs(data) do
        if v > 0 then
            table.insert(result, {gid = k, count = v})
        end
    end
    return result
end

--[1]=gid, [2]=count --> [1] = { gid, count }
function TableToVary2(data)
	local result = {}
	for i = 1, #data, 2 do
		table.insert(result, { gid = data[i], count = data[i + 1] })
	end
	return result
end

function TableToListExt(data)
	if data then
		local result = {}
		for k, v in pairs(data) do
			if v > 0 then
				table.insert(result, k)
				table.insert(result, v)
			end
		end
		return result
	end
end

function TableToListExt1(datas)
	local result = {}
	for i = 1, #datas do
		local gid = datas[i].gid
		local count = datas[i].count
		table.insert(result, gid)
		table.insert(result, count)
	end
	return result
end

function MergeTable(tab1, tab2)
	local result = CopyTable(tab1)
	for gid, count in pairs(tab2) do
		if not result[gid] then 
			result[gid] = 0
		end
		result[gid] = result[gid] + count
	end
	return result
end 

function CopyTable(st)
    local tab = {}
    for k, v in pairs(st or {}) do
        if type(v) ~= "table" then
            tab[k] = v
        else
            tab[k] = CopyTable(v)
        end
    end
    return tab
end

function CountTable(t)
	local count = 0
	for _ in pairs(t) do 
		count = count + 1
	end
	
	return count
end

table.removeItem = function (list, value)
    local index = table.indexOf(list, value)
    if index ~= -1 then
        return table.remove(list, index)
    end
end

table.reverse = function(t)
    local t2 = {}
    local count = #t
    for i = 1, count do
        t2[count - i + 1] = t[i]
    end

    return t2
end

--list table
table.indexOf = function (list, value)
    for i =1 ,#list do
        if list[i] == value then
            return i
        end
    end
    return -1
end

table.removeAll = function (list)
	while #list > 0 do
		table.remove(list, 1)
	end
end

table.popBack = function(list)
    return table.remove(list, #list)
end

table.addFront = function(list, value)
    return table.insert(list, 1, value)
end

table.getLength = function(list)
	local length = 0
	if list then
		for _, value in pairs(list) do
			length = length + 1
		end
	end
	return length
end

table.containValue = function (list, value)
    for k, v in pairs(list) do
        if value == v then
            return true
        end
    end
    return false
end

table.find = function(list, predicate)
	for i, v in ipairs(list) do
		if predicate(v) then
			return v, i
		end
	end
end

string.split = function(String, p)
    local rt= {}
    string.gsub(String, '[^'..p..']+', function(w) table.insert(rt, w) end )
    return rt
end

string.starts = function(String, Start)
    return string.sub(String,1,string.len(Start))==Start
end

string.ends = function(String, End)
    return End=='' or string.sub(String,-string.len(End))==End
end

RoleState = {
	Idle = 1,
	Move = 2,
	Attack = 3,
	Dead = 4,
	Win = 5,
	Skill = 6,
}
			
DWarriorType = {
	FootMan = 1,
	GunMan = 2,
	RocketMan = 3,
	Sniper = 4, 
	FlameCar = 5, 
	Cannon = 6, 
	FightCar = 7,	 
	Moto = 8,	 
	ArmorMan = 9,	 
	LaserGun = 10, 
	TeslaMan = 11,
	ShieldCar = 12,
	BioTech = 70,

	Titan_Empress = 20,
    Titan_Bison = 21,
	Titan_Bison_Skin_68222979 = 68222979,
	Titan_Empress_Skin_68222978 = 68222978,
	Titan_Empress_Skin_68222981 = 68222981,
	Titan_Bison_Skin_68222982 = 68222982,

	WarPlane = 66,
	WarPlane_Bot = 67,
	WarPlane_Skin_68616194 = 68616194,

	--enemy 
	Enemy_Creep = 101,
	Enemy_Butcher = 102,
	Enemy_Bear = 103,
	Enemy_Eater= 104,
	Enemy_Blade = 105,
	Enemy_Mother = 106,
	Enemy_Dog = 107,
	Enemy_Zombie = 108,
	Enemy_ZombieA = 109,
	Enemy_ZombieAA = 110,
	Enemy_ZombieB = 111,
	Enemy_ZombieBB = 112,
	Enemy_MiniExp = 113,

	
	Boss_Worm = 201,
	Boss_Dragon = 202,
	Boss_Worm1 = 203,
	Boss_Worm2 = 204,
	Boss_Terr = 205,
	Boss_TerrGroup = 206,
	Boss_Worm3 = 207,
	Boss_Worm4 = 208,
	Boss_Alli = 209,
	Boss_Buster = 210,
	Boss_WildWorm = 211,
	Boss_SelfExp = 212,

	Boss_Uranium = 213,

	Boss_World = 500,
	Boss_WorldMan = 501,
	Boss_WorldTurkey = 502,
	Boss_ZombieKing = 503,

	Boss_Dungeon_1 = 504,
	Boss_Dungeon_2 = 505,

	Boss_DungeonBio = 506,
	Boss_SurvivalWorm = 507,

	Boss_AllianceDaily1  = 1001,
	Boss_AllianceDaily2  = 1002,
	Boss_AllianceDaily3  = 1003,
	Boss_AllianceDaily4  = 1004,
	
	TroopTrunk = 10000,
	SpyCraft = 11000,
	FarmTrunk = 12000,
	CorePower = 13000,
	ShieldTrunk = 14000,
	OW_Car = 15000,
	
	QMCannon    = 20000,
	QMDD_car    = 20001,
	QMFightCar  = 20002,
	QMFlameCar  = 20003,
	QMLaserGun  = 20004,
	QMShieldCar = 20005,

	DE_Zombie1 = 5001,
	DE_Zombie2 = 5002,
	DE_Zombie3 = 5003,
	DE_Zombie4 = 5004,

	DE_ZombieA1 = 5101,
	DE_ZombieA2 = 5102,
	DE_ZombieA3 = 5103,
	DE_ZombieA4 = 5104,

	DE_Dog1 = 5201,
	DE_Dog2 = 5202,
	DE_Dog3 = 5203,
	DE_Dog4 = 5204,

	DE_Creep1 = 5301,
	DE_Creep2 = 5302,
	DE_Creep3 = 5303,
	DE_Creep4 = 5304,

	DE_MiniExp1 = 5401,
	DE_MiniExp2 = 5402,
	DE_MiniExp3 = 5403,
	DE_MiniExp4 = 5404,

	DE_Butcher1 = 5501,
	DE_Butcher2 = 5502,
	DE_Butcher3 = 5503,
	DE_Butcher4 = 5504,

	DE_BossBear = 5601,
	DE_BossEater = 5701,
	DE_BossBlade = 5801,
	DE_BossSelfExp = 5901,
	DE_BossBuster = 6001,
	DE_BossWorm = 6101,
	DE_BossDragon = 6201,
	DE_BossQueen = 6301,
	DE_BossWorldMan = 6401,
	DE_BossAlli = 6501,
}


function DWarriorType.IsBoss(wtype)
	return wtype == DWarriorType.Enemy_Butcher or
			wtype == DWarriorType.Enemy_Bear or
			wtype == DWarriorType.Enemy_Eater or
			wtype == DWarriorType.Enemy_Blade or
			wtype == DWarriorType.Enemy_Mother or
			DWarriorType.IsBoss_Worm(wtype) or
			wtype == DWarriorType.Boss_Dragon or
			wtype == DWarriorType.Boss_Terr or
			wtype == DWarriorType.Boss_Alli or
			wtype == DWarriorType.Boss_Buster or
			wtype == DWarriorType.Boss_AllianceDaily1 or
			wtype == DWarriorType.Boss_AllianceDaily2 or
			wtype == DWarriorType.Boss_AllianceDaily3 or
			wtype == DWarriorType.Boss_AllianceDaily4
end

function DWarriorType.IsZombieFrame(wtype)
	return wtype == DWarriorType.Enemy_Dog or
			wtype == DWarriorType.Enemy_Zombie or
			wtype == DWarriorType.Enemy_ZombieA or
			wtype == DWarriorType.Enemy_ZombieAA or
			wtype == DWarriorType.Enemy_ZombieB or
			wtype == DWarriorType.Enemy_ZombieBB
end

function DWarriorType.IsBoss_Worm(wtype)
	return wtype == DWarriorType.Boss_Worm or
		   wtype == DWarriorType.Boss_Worm1 or
		   wtype == DWarriorType.Boss_Worm2 or
		   wtype == DWarriorType.Boss_Worm3 or
		   wtype == DWarriorType.Boss_Worm4 or
			wtype == DWarriorType.Boss_WildWorm or
			wtype == DWarriorType.Boss_SurvivalWorm
end

function DWarriorType.IsBoss_Daily(wtype)
	return wtype == DWarriorType.Boss_AllianceDaily1 or
		   wtype == DWarriorType.Boss_AllianceDaily2 or
		   wtype == DWarriorType.Boss_AllianceDaily3 or
		   wtype == DWarriorType.Boss_AllianceDaily4
end

function DWarriorType.IsBoss_Dungeon(wtype)
	return wtype == DWarriorType.Boss_Dungeon_1 or wtype == DWarriorType.Boss_Dungeon_2 or wtype == DWarriorType.Boss_DungeonBio
end

function DWarriorType.IsWorldBoss(wtype)
	return wtype == DWarriorType.Boss_World or wtype == DWarriorType.Boss_WorldMan or wtype == DWarriorType.Boss_WorldTurkey or wtype == DWarriorType.Boss_DungeonBio
end

function DWarriorType.IsTitan(wtype)
    return wtype == DWarriorType.Titan_Empress or wtype == DWarriorType.Titan_Bison
end

function DWarriorType.IsWarPlane(wtype)
	return wtype == DWarriorType.WarPlane
end

function DWarriorType.IsTitanOrWP(wtype)
	return DWarriorType.IsTitan(wtype) or DWarriorType.IsWarPlane(wtype)
end

local CommonWarriorTypes = {
	[DWarriorType.FootMan] = true,
	[DWarriorType.GunMan] = true,
	[DWarriorType.RocketMan] = true,
	[DWarriorType.Sniper] = true,
	[DWarriorType.FlameCar] = true,
	[DWarriorType.Cannon] = true,
	[DWarriorType.FightCar] = true,
	[DWarriorType.Moto] = true,
	[DWarriorType.ArmorMan] = true,
	[DWarriorType.LaserGun] = true,
	[DWarriorType.TeslaMan] = true,
	[DWarriorType.ShieldCar] = true,
	[DWarriorType.BioTech] = true,
}
function DWarriorType.IsCommonWarrior(wtype)
	return CommonWarriorTypes[wtype]
end

function DWarriorType.CreateWarriorTypeMap_Normal(v)
	v = v or 0
	return {
		[DWarriorType.FootMan] = v,
		[DWarriorType.GunMan] = v,
		[DWarriorType.RocketMan] = v,
		[DWarriorType.Sniper] = v,
		[DWarriorType.FlameCar] = v,
		[DWarriorType.Cannon] = v,
		[DWarriorType.FightCar] = v,
		[DWarriorType.Moto] = v,
		[DWarriorType.ArmorMan] = v,
		[DWarriorType.LaserGun] = v,
		[DWarriorType.TeslaMan] = v,
		[DWarriorType.ShieldCar] = v,
		[DWarriorType.BioTech] = v,
	}
end

local MissFront2WarPlaneTypes = {
	[DWarriorType.FootMan] = true,
	[DWarriorType.FlameCar] = true,
	[DWarriorType.FightCar] = true,
	[DWarriorType.ArmorMan] = true,
	[DWarriorType.WarPlane_Bot] = true,
	[DWarriorType.Enemy_Creep] = true,
	[DWarriorType.Enemy_Butcher] = true,
	[DWarriorType.Enemy_Dog] = true,
	[DWarriorType.Enemy_Zombie] = true,
	[DWarriorType.Enemy_ZombieB] = true,
}
function DWarriorType.IsMissFrontWarrior(wtype)
	return MissFront2WarPlaneTypes[wtype]
end

-- active skill
SkillSideType = {
All = 0,
Defend = 1,
Attack = 2,
}

SkillCastCondition = {
Attacker = 0,
Attackee = 1,
}

SkillCastType = {
ByCount = 0,
ByChance = 1,
}

SkillEffectType = {
Buff = 0,			-- 释放buff
DoDamage = 1,		-- 伤害
RefDamage = 2,		-- 反伤
Block = 3,			-- 格挡
CastAgent = 4,		-- 闪电链
TotalDamage = 5,		-- 总伤害不变
}

SkillEffectTargetType = {
Ally = 0,			-- 己方随机
Enemy = 1,			-- 敌方随机
Self = 2,			-- 自己
Attackee = 3,		-- 自己攻击的对象
Attacker = 4,		-- 攻击自己的对象
EnemyAll = 5,
AllyAll = 6,
}

-- 有些技能效果仅在攻击/被攻击时能触发
-- 没有定义的说明没有上述限制
SkillEffectValidSkillType = {
[SkillEffectType.DoDamage] = SkillCastCondition.Attacker,
[SkillEffectType.RefDamage] = SkillCastCondition.Attackee,
[SkillEffectType.Block] = SkillCastCondition.Attackee,
[SkillEffectType.CastAgent] = SkillCastCondition.Attacker,
}

function GetTargetTypeByEffectTypeAndCount(effectType, count)
	if (SkillEffectType.RefDamage == effectType) or (SkillEffectType.Block == effectType) then return SkillEffectTargetType.Attacker end

	if SkillEffectType.Buff == effectType then
		if 0 == count then
			return SkillEffectTargetType.Self
		else
			return -1 == count and SkillEffectTargetType.AllyAll or SkillEffectTargetType.Ally
		end
	else
		if 0 == count then
			return SkillEffectTargetType.Attackee
		else
			return -1 == count and SkillEffectTargetType.EnemyAll or SkillEffectTargetType.Enemy
		end
	end
end

-- buff
BuffEffectGid = {
SpeedUp = 50462832,						-- 攻速
DamageResistUp = 50462833,				-- 免伤
AddShield = 50462834,					-- 护盾值
AddShieldOverlay = 50397496,			-- 额外护盾值
Damage = 50462872,						--持续伤害

AttackUp = 50397254,					-- 攻击力
DefenceUp = 50397279,					-- 防御
HpUp = 50397255,						--血量

AttackUp_Bio = 50397353,				-- 攻击力 生化兵
HpUp_Bio = 50397354,					-- HP 生化兵
DefenceUp_Bio = 50397355,				-- 防御 生化兵

AttackUp_Titan = 50397378,				-- 攻击力 泰坦
DefenceUp_Titan = 50397379,				-- 防御 泰坦
HpUp_Titan = 50397380,					-- HP 泰坦

DamageReduce = 50397446,				-- 伤害降低 全兵种
DamageReduce_Titan = 50397447,			-- 伤害降低 泰坦

DamagedAdd = 50397454,				--收到伤害增加

BanSkill = 50397461,			--技能禁止
}

local BuffGidConvert = {
	[BuffEffectGid.AttackUp] = {
		CheckValid = function(warriorType)
			return not DWarriorType.IsTitanOrWP(warriorType)
		end,
		EffectGid = BuffEffectGid.AttackUp
	},
	[BuffEffectGid.DefenceUp] = {
		CheckValid = function(warriorType)
			return not DWarriorType.IsTitanOrWP(warriorType)
		end,
		EffectGid = BuffEffectGid.DefenceUp
	},

	[BuffEffectGid.HpUp] = {
		CheckValid = function(warriorType)
			return not DWarriorType.IsTitanOrWP(warriorType)
		end,
		EffectGid = BuffEffectGid.HpUp
	},

	[BuffEffectGid.DefenceUp_Bio] = {
		CheckValid = function(warriorType)
			return warriorType == DWarriorType.BioTech
		end,
		EffectGid = BuffEffectGid.DefenceUp
	},

	[BuffEffectGid.HpUp_Bio] = {
		CheckValid = function(warriorType)
			return warriorType == DWarriorType.BioTech
		end,
		EffectGid = BuffEffectGid.HpUp
	},


	[BuffEffectGid.AttackUp_Bio] = {
		CheckValid = function(warriorType)
			return warriorType == DWarriorType.BioTech
		end,
		EffectGid = BuffEffectGid.AttackUp
	},

	[BuffEffectGid.AttackUp_Titan] = {
		CheckValid = function(warriorType)
			return DWarriorType.IsTitan(warriorType)
		end,
		EffectGid = BuffEffectGid.AttackUp
	},

	[BuffEffectGid.DefenceUp_Titan] = {
		CheckValid = function(warriorType)
			return DWarriorType.IsTitan(warriorType)
		end,
		EffectGid = BuffEffectGid.DefenceUp
	},

	[BuffEffectGid.HpUp_Titan] = {
		CheckValid = function(warriorType)
			return DWarriorType.IsTitan(warriorType)
		end,
		EffectGid = BuffEffectGid.HpUp
	},

	[BuffEffectGid.DamageReduce_Titan] = {
		CheckValid = function(warriorType)
			return DWarriorType.IsTitan(warriorType)
		end,
		EffectGid = BuffEffectGid.DamageReduce
	},
}

function BuffEffectGid.ConvertValidBuff(effectGid, warriorType)
	local convert = BuffGidConvert[effectGid]
	if convert then
		return convert.CheckValid(warriorType) and convert.EffectGid or nil
	else
		return effectGid
	end
end

-- passive skill

SoldierPropertyType = {
HP = 1,
Attack = 2,
Defence = 3,
ShieldDamage = 4,
}

SoldierRegion = {
Human = 1,			-- 人形单位
Machinery = 2,		-- 机械单位
Technology = 3,		-- 科技单位
}

BuildingType2SoldierRegion = {
	[16842761] = SoldierRegion.Human,		-- 人形单位
	[16842782] = SoldierRegion.Machinery,	-- 机械单位
	[16842783] = SoldierRegion.Technology,	-- 机械单位
}

SoldierRow = {
Top = 0,		-- 最前排
Front = 1,		-- 前排
Middle = 2,		-- 中排
Back = 3,		-- 后排
End = 4,		-- 泰坦排
Tail = 5,		-- 飞行排
}


SoldierRow2WarriorTypes = {
	[SoldierRow.Front] = { DWarriorType.FootMan, DWarriorType.FlameCar, DWarriorType.FightCar, DWarriorType.ArmorMan },
	[SoldierRow.Middle] = { DWarriorType.GunMan, DWarriorType.RocketMan, DWarriorType.Moto, DWarriorType.TeslaMan },
	[SoldierRow.Back] = { DWarriorType.Sniper, DWarriorType.Cannon, DWarriorType.LaserGun, DWarriorType.ShieldCar },
}


SoldierPropertyEffect = {
[50397254] = SoldierPropertyType.Attack,			-- 攻击提高
[50397255] = SoldierPropertyType.HP,				-- 血量提高
[50397279] = SoldierPropertyType.Defence,			-- 防御提高
[50397314] = SoldierPropertyType.ShieldDamage,		-- 对护盾值的伤害提高
}

SoldierAttackEffect = {								-- 攻击战加成
[50397313] = SoldierPropertyType.Defence,			-- 防御提高
}

SoldierDefendEffect = {								-- 防御战加成
[50397267] = SoldierPropertyType.Attack,			-- 攻击提高
}

TargetRegionEffect = {
[50397315] = SoldierRegion.Human, 		-- 对人形的伤害提高
[50397316] = SoldierRegion.Machinery, 	-- 对机械的伤害提高
}

TargetRowEffect = {
[50397247] = SoldierRow.Front, 		-- 对前排的伤害提高
[50397246] = SoldierRow.Middle, 	-- 对中排的伤害提高
[50397245] = SoldierRow.Back, 		-- 对后排的伤害提高
}

--spell type
TowerSpellType = {
	MachineGun = 100663338,
	Rocket = 100663339,
	BoltBomb = 100663340,
	Missile = 100663341,
}

TowerEffectGid = {
	TowerSpell_Attack = 50397327,
	TowerSpell_CD = 50397326,

	TowerRocket_Attack = 50397317,
	TowerRocket_CD = 50397318,

	TowerMissile_Attack = 50397319,
	TowerMissile_CD = 50397320,

	TowerBoltBomb_Attack = 50397321,
	TowerBoltBomb_CD = 50397322,

	TowerMachineGun_Attack = 50397323,
	TowerMachineGun_CD = 50397324,
}


TowerGid2EffectGids = {
	[TowerSpellType.Rocket] = {TowerEffectGid.TowerRocket_Attack, TowerEffectGid.TowerRocket_CD},
	[TowerSpellType.Missile] = {TowerEffectGid.TowerMissile_Attack, TowerEffectGid.TowerMissile_CD},
	[TowerSpellType.BoltBomb] = {TowerEffectGid.TowerBoltBomb_Attack, TowerEffectGid.TowerBoltBomb_CD},
	[TowerSpellType.MachineGun] = {TowerEffectGid.TowerMachineGun_Attack, TowerEffectGid.TowerMachineGun_CD},
}

HeroSpellEffect2Gid = {
	[50397347] = 100859975,
	[50397348] = 100859981,
	[50462842] = 100859982,
	[50462844] = 100859984,
	[50462843] = 100859986,
	[50397431] = 100859990,

	[50397449] = 100860000,
}

BioSpellGid_Charge = 50397363
BioSpellGid_PowerAttack = 50397364
BioSpellGid_ReduceTitanAttack = 50397447

BioSpellCharge_BuffGid = 100
BioSpellReduceTitanAttack_BuffGid = 101

ArmyMiscSpell_50397452_BuffGid = 102

WarPlaneSpell_MS_BuffGid = 103
WarPlaneSpell_MS_SubAttack_BuffGid = 104

ArmyMiscSpell_50397493_BuffGid = 105
ArmyMiscSpell_50397494_BuffGid = 106

--TITan

TitanSpellType = {
	Empress_DefaultAttack = 100925442,
	Empress_AddBuff = 100925443,
	Empress_Blood 	= 100925444,
	Empress_Tail 	= 100925445,

	Bison_DefaultAttack  = 100925446,
	Bison_Laser  = 100925447,
	Bison_Shield = 100925448,
	Bison_Charge = 100925449,

	--buff spellGid
	Empress_AddBuff_Plus = 100990978,
	Empress_Blood_Plus   = 100990979,
	Bison_Laser_Plus     = 100990980,
	Bison_Charge_Plus 	 = 100990981,

	--equip spellGid
	Bison_RuinLighting_Equip = 101384194,
	Bison_Thor_Equip = 101384195,
	Bison_PowerReduce_Equip = 101384196,

	Empress_FrontBlood_Equip = 101384197,
	Empress_SubDamage_Equip = 101384198,
	Empress_AddTail_Equip = 101384199,
}

function TitanSpellType.IsTitanSpell(gid)
	return gid == TitanSpellType.Empress_DefaultAttack
			or gid == TitanSpellType.Empress_AddBuff
			or gid == TitanSpellType.Empress_Blood
			or gid == TitanSpellType.Empress_Tail

			or gid == TitanSpellType.Bison_DefaultAttack
			or gid == TitanSpellType.Bison_Laser
			or gid == TitanSpellType.Bison_Shield
			or gid == TitanSpellType.Bison_Charge

			or gid == TitanSpellType.Empress_AddBuff_Plus
			or gid == TitanSpellType.Empress_Blood_Plus
			or gid == TitanSpellType.Bison_Laser_Plus
			or gid == TitanSpellType.Bison_Charge_Plus

			or gid == TitanSpellType.Bison_RuinLighting_Equip
			or gid == TitanSpellType.Bison_Thor_Equip
			or gid == TitanSpellType.Bison_PowerReduce_Equip
			or gid == TitanSpellType.Empress_FrontBlood_Equip
			or gid == TitanSpellType.Empress_SubDamage_Equip
			or gid == TitanSpellType.Empress_AddTail_Equip

end

-- War Plane
WarPlaneSpellType = {
	DefaultAttack = 101449730,		--攻击

	AttackTwoMore = 101449731,		--多余两次攻击

	Robot = 101449732,		--傀儡机器人

	AttackCrit = 101449734,			--攻击加暴击

	MSBomb = 101449736,					--电磁弹
	MSBomb_MSRate = 101449735,				--电磁干扰弹触发磁暴的概率提升$0
	MS_Master = 101449740,					--激光命中敌人后，有$0%概率附加磁暴
	MS_SubAttack = 101449737,				--处于磁暴干扰状态的敌人，攻击降低$0%

	LockLaser = 101449738,					--锁定敌方单位数最高的兵种，2秒内连续发射3束激光，每束$0%伤害
	LockLaser_OneMore = 101449739,			--$0%概率让超脉冲激光术额外+1

	MSCount_AddAttack = 101449741,			--每有1个敌人处于磁暴状态，我方战机攻击增加$0%
}

WarPlaneRobot_Gid = 33620629

function WarPlaneSpellType.IsWarPlaneSpell(gid)
	return gid == WarPlaneSpellType.DefaultAttack
			or gid == WarPlaneSpellType.AttackTwoMore
			or gid == WarPlaneSpellType.Robot

			or gid == WarPlaneSpellType.AttackCrit

			or gid == WarPlaneSpellType.MSBomb
			or gid == WarPlaneSpellType.MSBomb_MSRate

			or gid == WarPlaneSpellType.MS_Master

			or gid == WarPlaneSpellType.MS_SubAttack
			or gid == WarPlaneSpellType.LockLaser
			or gid == WarPlaneSpellType.LockLaser_OneMore

			or gid == WarPlaneSpellType.MSCount_AddAttack
end
DamageType = {
	Critical = 1,
	HeroSpell = 2,
	TitanLaser = 3,
	AttackCritical = 4,
	AttackMiss = 5,
	DeathKill = 10,
}

SoliderAHDRate = 1200 / 1000

ArmorSkillType = {
	FootMan_AddActive = 101187591,

	FightCar_AddActive = 101187597,

	FlameCar_DeathBomb = 101187603,

	GunMan_AddActive = 101187614,
	GunMan_AddOther = 101187615,

	RocketMan_ExtraHit = 101187621,

	Moto_LiveBuff = 101187627,

	TeslaMan_AddActive = 101187633,

	Sniper_AddActive = 101187639,

	ShieldCar_AddActive = 101187651,

	Laser_AddActive = 101187657,

	BioTech_PowerAttackPlus = 101187662,

	BioTech_TitanEffect = 101187663,
}

WarriorType2ArmorSkillType = {
	[DWarriorType.FootMan] = ArmorSkillType.FootMan_AddActive,

	[DWarriorType.FightCar] = ArmorSkillType.FightCar_AddActive,

	[DWarriorType.FlameCar] = ArmorSkillType.FlameCar_DeathBomb,

	[DWarriorType.GunMan] = ArmorSkillType.GunMan_AddOther,

	[DWarriorType.RocketMan] = ArmorSkillType.RocketMan_ExtraHit,

	[DWarriorType.Moto] = ArmorSkillType.Moto_LiveBuff,

	[DWarriorType.TeslaMan] = ArmorSkillType.TeslaMan_AddActive,

	[DWarriorType.Sniper] = ArmorSkillType.Sniper_AddActive,

	[DWarriorType.ShieldCar] = ArmorSkillType.ShieldCar_AddActive,

	[DWarriorType.LaserGun] = ArmorSkillType.Laser_AddActive,

	[DWarriorType.BioTech] = ArmorSkillType.BioTech_TitanEffect,
}

TKSpellType = {
	Attack_ForDef = 419561474,			--加攻击 守方
	FullUp_ForDef = 419561475,			--全攻击全血量 守方
	Inherit_ForDef = 419561477,			--全攻击全血量 守方
	AttBloodReduce = 419561478,			--全攻击全血量降低 buff类
	GroupAdd_ForDef = 419561479,		--全攻击全血量 守方
	AttackAllTime = 419561480,			--增加全攻击，每N秒多增加百分之N
	DamageRebound = 419561481,			--前N秒 反弹百分之N
	DamageImmunity = 419561482,			--免疫所有伤害 持续N秒
	Mine = 419561483,					--一次性伤害
	Attack_ForAtt = 419495938,			--加攻击 攻方
	FullUp_ForAtt = 419495939,			--全攻击全血量 攻方
	FireBomb = 419495940,				--每秒死亡百分之N
	Feint = 419495941,					--佯攻
	SuperPower = 419495942,				--全士兵攻击N%，泰坦N%，攻击镜像部队全士兵加N%
	AttSpeedUp = 419495943,				--N%的全攻击速度 buff类
	PowerStorm = 419495944,				--敌方部队沉默，并每秒阵亡N%的部队（伤害效果无视绝对防御）持续16+0秒在当日对战中,下次使用时持续时间+1秒（最高+10）
	DarkBuff = 419495945,				--动态修改属性
}

GVGSpellType = {
	Attack_ForDef = 352452610,			--加攻击 守方
	Defence_ForDef = 352452611,			--加防御 守方
	DamageRebound = 352452612,			--前N秒 反弹
	Mine = 352452613,					--一次性伤害
	AD_ForDef = 352452614,				--加攻防 守方
	OneLastEffect = 352452615,			--前N秒 受伤害  之后伤害降低
	SuperShield = 352452616,			--加护盾
	Attack_ForAtt = 352387074,			--加攻击 攻方
	Defence_ForAtt = 352387075,			--加防御 守方
	GasBomb = 352387076,				--前N秒每秒死亡百分之N
	Doping = 352387077,					--造成伤害提高百分之N 战斗后自己全灭
	Feint = 352387078,					--佯攻
	AD_ForAtt = 352387079,				--加攻防  攻方
	Anti_Middle = 352387080,			--中排伤害降低
	Anti_Back = 352387081,				--后排伤害降低
	FrozenEnemy = 352387082,			--前N秒 受伤害降低
	DarkBuff = 352387083,				--动态修改属性
}

SurvivalSpellType = {
	Attack_ForDef = 453050375,			--加攻击 守方
	Rebound_Damage = 453050374,			--反弹护甲 近程部队反弹伤害
	Hacker_Attack = 453050372,			--黑客攻击 目标城市伤害降低
	Nucleus_Attack = 453050377,			--核弹攻击
}

OccupiedWarSpellType = {
	NodeIntensive = 503382020,	--据点加强
	NodeWeaken = 503382021,	--据点弱化
	IcePiton = 503382023,	--冰锥炸弹
	FullArmy = 503382024,	--全面武装
}

WarriorType2Map = class()

function WarriorType2Map:ctor(needRowValue)
	self.type2Value = {
		[DWarriorType.FootMan] = 0,
		[DWarriorType.FlameCar] = 0,
		[DWarriorType.ArmorMan] = 0,
		[DWarriorType.FightCar]  = 0,

		[DWarriorType.GunMan] = 0,
		[DWarriorType.RocketMan] = 0,
		[DWarriorType.Moto] = 0,
		[DWarriorType.TeslaMan] = 0,

		[DWarriorType.Sniper] = 0,
		[DWarriorType.Cannon] = 0,
		[DWarriorType.LaserGun] = 0,
		[DWarriorType.ShieldCar] = 0,

		[DWarriorType.BioTech] = 0,
		[DWarriorType.Titan_Empress] = 0,
		[DWarriorType.Titan_Bison] = 0,

		[DWarriorType.WarPlane] = 0,
		[DWarriorType.WarPlane_Bot] = 0,
	}

	if needRowValue then
		self.row2Value = {
			[SoldierRow.Top] = 0,
			[SoldierRow.Front] = 0,
			[SoldierRow.Middle] = 0,
			[SoldierRow.Back] = 0,
			[SoldierRow.End] = 0,
			[SoldierRow.Tail] = 0,
		}
	end
end

function WarriorType2Map:Reset()
	self.type2Value[DWarriorType.FootMan] = 0
	self.type2Value[DWarriorType.FlameCar] = 0
	self.type2Value[DWarriorType.ArmorMan] = 0
	self.type2Value[DWarriorType.FightCar] = 0

	self.type2Value[DWarriorType.GunMan] = 0
	self.type2Value[DWarriorType.Moto] = 0
	self.type2Value[DWarriorType.TeslaMan] = 0
	self.type2Value[DWarriorType.RocketMan] = 0

	self.type2Value[DWarriorType.ShieldCar] = 0
	self.type2Value[DWarriorType.Cannon] = 0
	self.type2Value[DWarriorType.Sniper] = 0
	self.type2Value[DWarriorType.LaserGun] = 0

	self.type2Value[DWarriorType.BioTech] = 0
	self.type2Value[DWarriorType.Titan_Empress] = 0
	self.type2Value[DWarriorType.Titan_Bison] = 0
	self.type2Value[DWarriorType.WarPlane] = 0
	self.type2Value[DWarriorType.WarPlane_Bot] = 0

	if self.row2Value then
		self.row2Value[SoldierRow.Top] = 0
		self.row2Value[SoldierRow.Front] = 0
		self.row2Value[SoldierRow.Middle] = 0
		self.row2Value[SoldierRow.Back] = 0
		self.row2Value[SoldierRow.End] = 0
		self.row2Value[SoldierRow.Tail] = 0
	end
end

function WarriorType2Map:Update_Front(v, func)
	self.type2Value[DWarriorType.FootMan] = self:CalculateValue(self.type2Value[DWarriorType.FootMan], v, func)
	self.type2Value[DWarriorType.FlameCar] = self:CalculateValue(self.type2Value[DWarriorType.FlameCar], v, func)
	self.type2Value[DWarriorType.ArmorMan] = self:CalculateValue(self.type2Value[DWarriorType.ArmorMan], v, func)
	self.type2Value[DWarriorType.FightCar] = self:CalculateValue(self.type2Value[DWarriorType.FightCar], v, func)
	self.type2Value[DWarriorType.WarPlane_Bot] = self:CalculateValue(self.type2Value[DWarriorType.WarPlane_Bot], v, func)

	if self.row2Value then
		self.row2Value[SoldierRow.Front] = self:CalculateValue(self.row2Value[SoldierRow.Front], v, func)
	end
end

function WarriorType2Map:Update_Middle(v, func)
	self.type2Value[DWarriorType.GunMan] = self:CalculateValue(self.type2Value[DWarriorType.GunMan], v, func)
	self.type2Value[DWarriorType.Moto] = self:CalculateValue(self.type2Value[DWarriorType.Moto], v, func)
	self.type2Value[DWarriorType.TeslaMan] = self:CalculateValue(self.type2Value[DWarriorType.TeslaMan], v, func)
	self.type2Value[DWarriorType.RocketMan] = self:CalculateValue(self.type2Value[DWarriorType.RocketMan], v, func)
	self.type2Value[DWarriorType.BioTech] = self:CalculateValue(self.type2Value[DWarriorType.BioTech], v, func)

	if self.row2Value then
		self.row2Value[SoldierRow.Middle] = self:CalculateValue(self.row2Value[SoldierRow.Middle], v, func)
	end
end

function WarriorType2Map:Update_Back(v, func)
	self.type2Value[DWarriorType.ShieldCar] = self:CalculateValue(self.type2Value[DWarriorType.ShieldCar], v, func)
	self.type2Value[DWarriorType.Cannon] = self:CalculateValue(self.type2Value[DWarriorType.Cannon], v, func)
	self.type2Value[DWarriorType.Sniper] = self:CalculateValue(self.type2Value[DWarriorType.Sniper], v, func)
	self.type2Value[DWarriorType.LaserGun] = self:CalculateValue(self.type2Value[DWarriorType.LaserGun], v, func)

	if self.row2Value then
		self.row2Value[SoldierRow.Back] = self:CalculateValue(self.row2Value[SoldierRow.Back], v, func)
	end
end

function WarriorType2Map:CalculateValue(oldV, newV, func)
	if func then
		return func(oldV, newV)
	else
		return oldV + newV
	end
end

function WarriorType2Map:Update_RowType(rowType, v, func)
	if not self.rowType2Updates then
		self.rowType2Updates = {
			[SoldierRow.Front] = function(v, func)
				self:Update_Front(v, func)
			end,
			[SoldierRow.Middle] = function(v, func)
				self:Update_Middle(v, func)
			end,
			[SoldierRow.Back] = function(v, func)
				self:Update_Back(v, func)
			end,
		}
	end

	local fun = self.rowType2Updates[rowType]
	if fun then
		fun(v, func)
	else
		self.rowType2Updates[SoldierRow.Front](v, func)
		self.rowType2Updates[SoldierRow.Middle](v, func)
		self.rowType2Updates[SoldierRow.Back](v, func)
	end
end

function WarriorType2Map:Update_NoTitan(v)
	self.type2Value[DWarriorType.FootMan] = self.type2Value[DWarriorType.FootMan] + v
	self.type2Value[DWarriorType.FlameCar] = self.type2Value[DWarriorType.FlameCar] + v
	self.type2Value[DWarriorType.ArmorMan] = self.type2Value[DWarriorType.ArmorMan] + v
	self.type2Value[DWarriorType.FightCar] = self.type2Value[DWarriorType.FightCar] + v
	self.type2Value[DWarriorType.WarPlane_Bot] = self.type2Value[DWarriorType.WarPlane_Bot] + v

	self.type2Value[DWarriorType.GunMan] = self.type2Value[DWarriorType.GunMan] + v
	self.type2Value[DWarriorType.Moto] = self.type2Value[DWarriorType.Moto] + v
	self.type2Value[DWarriorType.TeslaMan] = self.type2Value[DWarriorType.TeslaMan] + v
	self.type2Value[DWarriorType.RocketMan] = self.type2Value[DWarriorType.RocketMan] + v

	self.type2Value[DWarriorType.ShieldCar] = self.type2Value[DWarriorType.ShieldCar] + v
	self.type2Value[DWarriorType.Cannon] = self.type2Value[DWarriorType.Cannon] + v
	self.type2Value[DWarriorType.Sniper] = self.type2Value[DWarriorType.Sniper] + v
	self.type2Value[DWarriorType.LaserGun] = self.type2Value[DWarriorType.LaserGun] + v


	self.type2Value[DWarriorType.BioTech] = self.type2Value[DWarriorType.BioTech] + v
end

function WarriorType2Map:Update_All(v)
	self.type2Value[DWarriorType.FootMan] = self.type2Value[DWarriorType.FootMan] + v
	self.type2Value[DWarriorType.FlameCar] = self.type2Value[DWarriorType.FlameCar] + v
	self.type2Value[DWarriorType.ArmorMan] = self.type2Value[DWarriorType.ArmorMan] + v
	self.type2Value[DWarriorType.FightCar] = self.type2Value[DWarriorType.FightCar] + v
	self.type2Value[DWarriorType.WarPlane_Bot] = self.type2Value[DWarriorType.WarPlane_Bot] + v

	self.type2Value[DWarriorType.GunMan] = self.type2Value[DWarriorType.GunMan] + v
	self.type2Value[DWarriorType.Moto] = self.type2Value[DWarriorType.Moto] + v
	self.type2Value[DWarriorType.TeslaMan] = self.type2Value[DWarriorType.TeslaMan] + v
	self.type2Value[DWarriorType.RocketMan] = self.type2Value[DWarriorType.RocketMan] + v

	self.type2Value[DWarriorType.ShieldCar] = self.type2Value[DWarriorType.ShieldCar] + v
	self.type2Value[DWarriorType.Cannon] = self.type2Value[DWarriorType.Cannon] + v
	self.type2Value[DWarriorType.Sniper] = self.type2Value[DWarriorType.Sniper] + v
	self.type2Value[DWarriorType.LaserGun] = self.type2Value[DWarriorType.LaserGun] + v


	self.type2Value[DWarriorType.BioTech] = self.type2Value[DWarriorType.BioTech] + v
	self.type2Value[DWarriorType.Titan_Empress] = self.type2Value[DWarriorType.Titan_Empress] + v
	self.type2Value[DWarriorType.Titan_Bison] = self.type2Value[DWarriorType.Titan_Bison] + v

	self.type2Value[DWarriorType.WarPlane] = self.type2Value[DWarriorType.WarPlane] + v
end

function WarriorType2Map:Update_Titan(v)
	self.type2Value[DWarriorType.Titan_Empress] = self.type2Value[DWarriorType.Titan_Empress] + v
	self.type2Value[DWarriorType.Titan_Bison] = self.type2Value[DWarriorType.Titan_Bison] + v
end

function WarriorType2Map:Update_WarPlane(v)
	self.type2Value[DWarriorType.WarPlane] = self.type2Value[DWarriorType.WarPlane] + v
end

function WarriorType2Map:GetValue(warriorType, rowType)
	local result = self.type2Value[warriorType]
	if result then
		return result
	end
	if rowType and self.row2Value then
		result = self.row2Value[rowType]
	end

	return result or 0
end


function WarriorType2Map:AddMap(rate, addMap, addRate)
	for t, _ in pairs(self.type2Value) do
		self.type2Value[t] = self.type2Value[t] * rate + addMap.type2Value[t] * addRate
	end

	if self.row2Value then
		for t, _ in pairs(self.row2Value) do
			self.row2Value[t] = self.row2Value[t] * rate + addMap.row2Value[t] * addRate
		end
	end
end

function WarriorType2Map:CoverMap(otherMap, func)
	local calFun = func or function(a)
		return a
	end
	for t, _ in pairs(self.type2Value) do
		self.type2Value[t] = calFun(otherMap.type2Value[t])
	end

	if self.row2Value then
		for t, _ in pairs(self.row2Value) do
			self.row2Value[t] = calFun(otherMap.row2Value[t])
		end
	end
end







