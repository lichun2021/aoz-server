require 'battle/server/Global'

BattleTechs = {}

BattleEffectGid = {
	AddAttackToAll = 50397254,
	AddHpToAll = 50397255,
	
	AddDamageToAll = 50397313,			   --伤害加成
    AddDamageToCavalry = 50397246,         --对骑兵伤害加成
    AddDamageToCavalry2 = 50397332,         --对骑兵伤害加成
    AddDamageToInfantry = 50397247,        --对步兵伤害加成
    AddDamageToInfantry2 = 50397331,        --对步兵伤害加成
	AddDamageToArcher = 50397245,		   --对弓兵伤害加成
    AddDamageToArcher2 = 50397333,		   --对弓兵伤害加成
    
    AddDamageToMage = 50397256,            --对法师伤害加成
    AddDamageToMage2 = 50397334,            --对法师伤害加成
	AddDamageToAngel = 50397315,		   --对天使伤害加成
	
	SubDamageFromArcher = 50397259,         --弓箭减伤
    SubDamageFromArcher2 = 50397337,         --弓箭减伤
    SubDamageFromMage = 50397260,           --法师减伤
    SubDamageFromMage2 = 50397338,           --法师减伤
	SubDamageFromInfantry = 50397257, 		--步兵减伤 
    SubDamageFromInfantry2 = 50397335, 		--步兵减伤 
	SubDamageFromCavalry = 50397258, 		--骑兵减伤
    SubDamageFromCavalry2 = 50397336, 		--骑兵减伤
	SubDamageFromAngel = 50397314,			--天使减伤
	SubDamageFromAll = 50397304,			--全體減傷
	
	--???
    battleInfantryAtt = 50397213, 			--步兵攻击力
    battleInfantryDef = 50397275, 			--步兵防御力
    battleInfantryHp = 50397214,			--步兵血量
	
    battleCavalryAtt = 50397215, 			--骑兵攻击力
    battleCavalryDef = 50397276, 			--骑兵防御力
    battleCavalryHp = 50397216,				--骑兵血量
	
    battleArcherAtt = 50397217,				--弓兵攻击力
    battleArcherDef = 50397277, 			--弓兵防御力
    battleArcherHp = 50397218, 				--弓兵血量
	
    battleMageAtt = 50397219, 				--法师攻击力
    battleMageDef = 50397278, 				--法师防御力
    battleMageHp = 50397220, 				--法师血量
	
    battlePuppetAtt = 50397238,				--傀儡攻击力
    battlePuppetDef = 50397280, 			--傀儡防御力
    battlePuppetHp = 50397239, 				--傀儡血量
	
	battleAngelHp = 50397290, 				-- 天使生命
    battleAngelAtt = 50397291, 				-- 天使攻击
    battleAngelDef = 50397292, 				-- 天使防御
	
	AddDamageToPeak = 50397316,				-- 提升部队巅峰战役伤害
	AddDamageToExpedition = 50397318,		-- 提高部队王国远征伤害
	
	SubDamageToPeak = 50397317,				-- 降低部队巅峰战役时受到的伤害
	SubDamageToExpedition = 50397319,		-- 降低部队王国远征时受到的伤害
	
	AddDamageToAllWhenDefence = 50397248,	--对全体伤害加成
    AddDamageToAllWhenDefence2 = 50397339,	--对全体伤害加成
	AddAttackWhenAttack = 50397261,         --攻方全体攻击力
    AddHpWhenDefence = 50397262,            --守方全体HP  
	
	AddDamageToAllWhenAttack = 50397320,    --提高部队进攻时的伤害
	SubDamageToAllWhenAttack = 50397321, 	--降低部队进攻时受到的伤害
	SubDamageToAllWhenDefence = 50397322,	--降低部队防守时受到的伤害
    
    --
    AddAttackToInfantryWhenAttack = 50397340,   --进攻时提高攻击力
    AddHpToInfantryWhenAttack = 50397341,       --进攻时提高血量
    AddDefenceToInfantryWhenAttack = 50397342,  --进攻时提高防御
    
    AddAttackToInfantryWhenDefence = 50397343,   --进攻时提高攻击力
    AddHpToInfantryWhenDefence = 50397344,       --进攻时提高血量
    AddDefenceToInfantryWhenDefence = 50397345,  --进攻时提高防御
    
    AddAttackToCavalryWhenAttack = 50397346,   --进攻时提高攻击力
    AddHpToCavalryWhenAttack = 50397347,       --进攻时提高血量
    AddDefenceToCavalryWhenAttack = 50397348,  --进攻时提高防御
    
    AddAttackToCavalryWhenDefence = 50397349,   --进攻时提高攻击力
    AddHpToCavalryWhenDefence = 50397350,       --进攻时提高血量
    AddDefenceToCavalryWhenDefence = 50397351,  --进攻时提高防御
    
    AddAttackToArcherWhenAttack = 50397352,   --进攻时提高攻击力
    AddHpToArcherWhenAttack = 50397353,       --进攻时提高血量
    AddDefenceToArcherWhenAttack = 50397354,  --进攻时提高防御
    
    AddAttackToArcherWhenDefence = 50397355,   --进攻时提高攻击力
    AddHpToArcherWhenDefence = 50397356,       --进攻时提高血量
    AddDefenceToArcherWhenDefence = 50397357,  --进攻时提高防御
    
    AddAttackToMageWhenAttack = 50397358,   --进攻时提高攻击力
    AddHpToMageWhenAttack = 50397359,       --进攻时提高血量
    AddDefenceToMageWhenAttack = 50397360,  --进攻时提高防御
    
    AddAttackToMageWhenDefence = 50397361,   --进攻时提高攻击力
    AddHpToMageWhenDefence = 50397362,       --进攻时提高血量
    AddDefenceToMageWhenDefence = 50397363,  --进攻时提高防御
    
    AddAttackToAngelWhenAttack = 50397364,   --进攻时提高攻击力
    AddHpToAngelWhenAttack = 50397365,       --进攻时提高血量
    AddDefenceToAngelWhenAttack = 50397366,  --进攻时提高防御
    
    AddAttackToAngelWhenDefence = 50397367,   --进攻时提高攻击力
    AddHpToAngelWhenDefence = 50397368,       --进攻时提高血量
    AddDefenceToAngelWhenDefence = 50397369,  --进攻时提高防御
    
    --全体
    AddAttackToAllWhenAttack = 50397385,   --进攻时提高攻击力
    AddHpToAllWhenAttack = 50397370,       --进攻时提高血量
    AddDefenceToAllWhenAttack = 50397371,  --进攻时提高防御
    
    AddAttackToAllWhenDefence = 50397372,   --进攻时提高攻击力
    AddHpToAllWhenDefence = 50397386,       --进攻时提高血量
    AddDefenceToAllWhenDefence = 50397373,  --进攻时提高防御
    
    AddInfantryDamageToAll = 50397374,       --进攻时提高血量
    AddCavalryDamageToAll  = 50397375,  --进攻时提高防御
    AddArcherDamageToAll   = 50397376,   --进攻时提高攻击力
    AddMageDamageToAll     = 50397377,       --进攻时提高血量
    AddAngelDamageToAll    = 50397378,  --进攻时提高防御
    AddDamageToAll2 = 50397387,			   --伤害加成
    
    SubInfantryDamageAll = 50397379, 		--步兵减伤
	SubCavalryDamageFromAll = 50397380,     --骑兵减伤
	SubArcherDamageFromAll = 50397381,		--弓兵减伤
	SubMageDamageFromAll = 50397382,	    --法师減傷
    SubAngelDamageFromAll = 50397383,		--天使減傷
    SubDamageFromAll2 = 50397384,			--全體減傷
}

BattleEffectGidMap = {}
for k, v in pairs(BattleEffectGid) do
	BattleEffectGidMap[v] = 1
end

--效果不打折
BattleEffectGid2 = {
[BattleEffectGid.AddDamageToPeak] = 1,
[BattleEffectGid.AddDamageToExpedition] = 1,
[BattleEffectGid.AddDamageToAll] = 1,
[BattleEffectGid.AddDamageToAll2] = 1,
[BattleEffectGid.AddDamageToInfantry2] = 1,
[BattleEffectGid.AddDamageToCavalry2] = 1,

[BattleEffectGid.AddDamageToMage2] = 1,
[BattleEffectGid.AddDamageToArcher2] = 1,
[BattleEffectGid.AddDamageToAngel] = 1,
[BattleEffectGid.AddDamageToAllWhenDefence2] = 1,
[BattleEffectGid.AddDamageToAllWhenAttack] = 1,

[BattleEffectGid.AddInfantryDamageToAll] = 1,
[BattleEffectGid.AddCavalryDamageToAll] = 1,
[BattleEffectGid.AddArcherDamageToAll] = 1,
[BattleEffectGid.AddMageDamageToAll] = 1,
[BattleEffectGid.AddAngelDamageToAll] = 1,

[BattleEffectGid.SubInfantryDamageAll] = 1,
[BattleEffectGid.SubCavalryDamageFromAll] = 1,
[BattleEffectGid.SubArcherDamageFromAll] = 1,
[BattleEffectGid.SubMageDamageFromAll] = 1,
[BattleEffectGid.SubAngelDamageFromAll] = 1,
[BattleEffectGid.SubDamageFromAll2] = 1,

[BattleEffectGid.SubDamageFromAngel] = 1,
[BattleEffectGid.SubDamageToPeak] = 1,
[BattleEffectGid.SubDamageToExpedition] = 1,
[BattleEffectGid.SubDamageToAllWhenAttack] = 1,
[BattleEffectGid.SubDamageToAllWhenDefence] = 1,
[BattleEffectGid.SubDamageFromInfantry2] = 1,
[BattleEffectGid.SubDamageFromCavalry2] = 1,
[BattleEffectGid.SubDamageFromArcher2] = 1,
[BattleEffectGid.SubDamageFromMage2] = 1,
}

function BattleTechs.AddAttack(tech, data, targetType)
	if not targetType or tech.wtype == targetType then 
	    tech.attackScale = tech.attackScale + data
	end
end

function BattleTechs.AddHp(tech, data, targetType)
	if not targetType or tech.wtype == targetType then 
	    tech.hpScale = tech.hpScale + data
	end 
end  

function BattleTechs.AddDefence(tech, data, targetType)
	if not targetType or tech.wtype == targetType then 
	    tech.defenceScale = tech.defenceScale + data
	end 
end

--????
function BattleTechs.UpdateAddDamage(tech, data, targetType)
	if not targetType then 
		for t, v in pairs(tech.damageToMap) do
		    tech.damageToMap[t] = v + data
		end
	else 
		tech.damageToMap[targetType] = tech.damageToMap[targetType] + data
	end 
end 

--伤害2 效果不打折
function BattleTechs.UpdateAddDamage2(tech, data, targetType)
	if not targetType then 
		for t, v in pairs(tech.damageToMap2) do
		    tech.damageToMap2[t] = v + data
		end
	else 
		tech.damageToMap2[targetType] = tech.damageToMap2[targetType] + data
	end 
end 

--????
function BattleTechs.UpdateSubDamage(tech, data, targetType)
	if not targetType then 
		for t, v in pairs(tech.damageFromMap) do
		    tech.damageFromMap[t] = v + data
		end
	else 
	    tech.damageFromMap[targetType] = tech.damageFromMap[targetType] + data
	end
end  

function BattleTechs.CheckAttackSide(tech)
	return tech.isAttackSide ~= nil and tech.isAttackSide == true
end

function BattleTechs.CheckDefenceSide(tech)
	return tech.isAttackSide ~= nil and tech.isAttackSide == false
end

function BattleTechs.CheckWarriorsWType(tech, wType)
	return tech.wtype == wType
end

BattleEffect_WarriorType = {
    [BattleEffectGid.SubDamageFromArcher] = WarriorType.Archer,
    [BattleEffectGid.SubDamageFromArcher2] = WarriorType.Archer,
    [BattleEffectGid.SubDamageFromMage] = WarriorType.Mage,
    [BattleEffectGid.SubDamageFromMage2] = WarriorType.Mage,
	[BattleEffectGid.SubDamageFromInfantry] = WarriorType.Footman,
    [BattleEffectGid.SubDamageFromInfantry2] = WarriorType.Footman,
	[BattleEffectGid.SubDamageFromCavalry] = WarriorType.Knight,
    [BattleEffectGid.SubDamageFromCavalry2] = WarriorType.Knight,
	[BattleEffectGid.SubDamageFromAngel] = WarriorType.Angel,
	
    [BattleEffectGid.AddDamageToInfantry] = WarriorType.Footman,
    [BattleEffectGid.AddDamageToInfantry2] = WarriorType.Footman,
    [BattleEffectGid.AddDamageToCavalry] = WarriorType.Knight,
    [BattleEffectGid.AddDamageToCavalry2] = WarriorType.Knight,
    [BattleEffectGid.AddDamageToMage] = WarriorType.Mage, 
    [BattleEffectGid.AddDamageToMage2] = WarriorType.Mage, 
	[BattleEffectGid.AddDamageToArcher] = WarriorType.Archer,
    [BattleEffectGid.AddDamageToArcher2] = WarriorType.Archer,
	[BattleEffectGid.AddDamageToAngel] = WarriorType.Angel,
	
	[BattleEffectGid.battleInfantryAtt] = WarriorType.Footman,
    [BattleEffectGid.battleInfantryDef] = WarriorType.Footman,
    [BattleEffectGid.battleInfantryHp] = WarriorType.Footman,
	
    [BattleEffectGid.battleCavalryAtt] = WarriorType.Knight,
    [BattleEffectGid.battleCavalryDef] = WarriorType.Knight,
    [BattleEffectGid.battleCavalryHp] = WarriorType.Knight,
	
    [BattleEffectGid.battleArcherAtt] = WarriorType.Archer,
    [BattleEffectGid.battleArcherDef] = WarriorType.Archer, 
    [BattleEffectGid.battleArcherHp] = WarriorType.Archer, 
	
    [BattleEffectGid.battleMageAtt] = WarriorType.Mage, 
    [BattleEffectGid.battleMageDef] = WarriorType.Mage, 
    [BattleEffectGid.battleMageHp] = WarriorType.Mage, 
	
    [BattleEffectGid.battlePuppetAtt] = WarriorType.Puppet, 
    [BattleEffectGid.battlePuppetDef] = WarriorType.Puppet, 
    [BattleEffectGid.battlePuppetHp] = WarriorType.Puppet,
	
    [BattleEffectGid.battleAngelHp] = WarriorType.Angel, 
    [BattleEffectGid.battleAngelAtt] = WarriorType.Angel, 
    [BattleEffectGid.battleAngelDef] = WarriorType.Angel,
    
    --
    [BattleEffectGid.AddAttackToInfantryWhenAttack] = WarriorType.Footman, 
    [BattleEffectGid.AddHpToInfantryWhenAttack] = WarriorType.Footman, 
    [BattleEffectGid.AddDefenceToInfantryWhenAttack] = WarriorType.Footman,
    
    [BattleEffectGid.AddAttackToInfantryWhenDefence] = WarriorType.Footman, 
    [BattleEffectGid.AddHpToInfantryWhenDefence] = WarriorType.Footman, 
    [BattleEffectGid.AddDefenceToInfantryWhenDefence] = WarriorType.Footman,
    
    [BattleEffectGid.AddAttackToCavalryWhenAttack] = WarriorType.Knight, 
    [BattleEffectGid.AddHpToCavalryWhenAttack] = WarriorType.Knight, 
    [BattleEffectGid.AddDefenceToCavalryWhenAttack] = WarriorType.Knight,
    
    [BattleEffectGid.AddAttackToCavalryWhenDefence] = WarriorType.Knight, 
    [BattleEffectGid.AddHpToCavalryWhenDefence] = WarriorType.Knight, 
    [BattleEffectGid.AddDefenceToCavalryWhenDefence] = WarriorType.Knight,
    
    [BattleEffectGid.AddAttackToArcherWhenAttack] = WarriorType.Archer, 
    [BattleEffectGid.AddHpToArcherWhenAttack] = WarriorType.Archer, 
    [BattleEffectGid.AddDefenceToArcherWhenAttack] = WarriorType.Archer,
    
    [BattleEffectGid.AddAttackToArcherWhenDefence] = WarriorType.Archer, 
    [BattleEffectGid.AddHpToArcherWhenDefence] = WarriorType.Archer, 
    [BattleEffectGid.AddDefenceToArcherWhenDefence] = WarriorType.Archer,
    
    [BattleEffectGid.AddAttackToMageWhenAttack] = WarriorType.Mage, 
    [BattleEffectGid.AddHpToMageWhenAttack] = WarriorType.Mage, 
    [BattleEffectGid.AddDefenceToMageWhenAttack] = WarriorType.Mage,
    
    [BattleEffectGid.AddAttackToMageWhenDefence] = WarriorType.Mage, 
    [BattleEffectGid.AddHpToMageWhenDefence] = WarriorType.Mage, 
    [BattleEffectGid.AddDefenceToMageWhenDefence] = WarriorType.Mage,
    
    [BattleEffectGid.AddAttackToAngelWhenAttack] = WarriorType.Angel, 
    [BattleEffectGid.AddHpToAngelWhenAttack] = WarriorType.Angel, 
    [BattleEffectGid.AddDefenceToAngelWhenAttack] = WarriorType.Angel,
    
    [BattleEffectGid.AddAttackToAngelWhenDefence] = WarriorType.Angel, 
    [BattleEffectGid.AddHpToAngelWhenDefence] = WarriorType.Angel, 
    [BattleEffectGid.AddDefenceToAngelWhenDefence] = WarriorType.Angel,
    
}

--单一兵种对全体
BattleEffect_Condition2 = {
    [BattleEffectGid.AddInfantryDamageToAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Footman)
    end,
    [BattleEffectGid.AddCavalryDamageToAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Knight)
    end,
    [BattleEffectGid.AddArcherDamageToAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Archer)
    end,
    [BattleEffectGid.AddMageDamageToAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Mage)
    end,
    [BattleEffectGid.AddAngelDamageToAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Angel)
    end,
    
    [BattleEffectGid.SubInfantryDamageAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Footman)
    end,
    [BattleEffectGid.SubCavalryDamageFromAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Knight)
    end,
    [BattleEffectGid.SubArcherDamageFromAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Archer)
    end,
    [BattleEffectGid.SubMageDamageFromAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Mage)
    end,
    [BattleEffectGid.SubAngelDamageFromAll] = function (tech)
        return BattleTechs.CheckWarriorsWType(tech, WarriorType.Angel)
    end,
}

BattleEffect_Condition = {
    [BattleEffectGid.AddAttackWhenAttack] = BattleTechs.CheckAttackSide,               --??
    [BattleEffectGid.AddHpWhenDefence] = BattleTechs.CheckDefenceSide,              --???? 
	[BattleEffectGid.AddDamageToAllWhenDefence] = BattleTechs.CheckDefenceSide,              --???? 
	[BattleEffectGid.AddDamageToAllWhenDefence2] = BattleTechs.CheckDefenceSide,  
    
	[BattleEffectGid.AddDamageToAllWhenAttack] = BattleTechs.CheckAttackSide,               --??
    [BattleEffectGid.SubDamageToAllWhenAttack] = BattleTechs.CheckAttackSide,              --???? 
	[BattleEffectGid.SubDamageToAllWhenDefence] = BattleTechs.CheckDefenceSide,              --???? 
    
    --
    [BattleEffectGid.AddAttackToInfantryWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddHpToInfantryWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddDefenceToInfantryWhenAttack] = BattleTechs.CheckAttackSide,
    
    [BattleEffectGid.AddAttackToInfantryWhenDefence] = BattleTechs.CheckDefenceSide, 
    [BattleEffectGid.AddHpToInfantryWhenDefence] = BattleTechs.CheckDefenceSide, 
    [BattleEffectGid.AddDefenceToInfantryWhenDefence] = BattleTechs.CheckDefenceSide,
    
    [BattleEffectGid.AddAttackToCavalryWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddHpToCavalryWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddDefenceToCavalryWhenAttack] = BattleTechs.CheckAttackSide,
    
    [BattleEffectGid.AddAttackToCavalryWhenDefence] = BattleTechs.CheckDefenceSide, 
    [BattleEffectGid.AddHpToCavalryWhenDefence] = BattleTechs.CheckDefenceSide, 
    [BattleEffectGid.AddDefenceToCavalryWhenDefence] = BattleTechs.CheckDefenceSide,
    
    [BattleEffectGid.AddAttackToArcherWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddHpToArcherWhenAttack] = BattleTechs.CheckAttackSide,
    [BattleEffectGid.AddDefenceToArcherWhenAttack] = BattleTechs.CheckAttackSide,
    
    [BattleEffectGid.AddAttackToArcherWhenDefence] = BattleTechs.CheckDefenceSide, 
    [BattleEffectGid.AddHpToArcherWhenDefence] = BattleTechs.CheckDefenceSide, 
    [BattleEffectGid.AddDefenceToArcherWhenDefence] = BattleTechs.CheckDefenceSide,
    
    [BattleEffectGid.AddAttackToMageWhenAttack] = BattleTechs.CheckAttackSide,
    [BattleEffectGid.AddHpToMageWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddDefenceToMageWhenAttack] = BattleTechs.CheckAttackSide,
    
    [BattleEffectGid.AddAttackToMageWhenDefence] = BattleTechs.CheckDefenceSide,
    [BattleEffectGid.AddHpToMageWhenDefence] = BattleTechs.CheckDefenceSide,
    [BattleEffectGid.AddDefenceToMageWhenDefence] = BattleTechs.CheckDefenceSide,
    
    [BattleEffectGid.AddAttackToAngelWhenAttack] = BattleTechs.CheckAttackSide,
    [BattleEffectGid.AddHpToAngelWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddDefenceToAngelWhenAttack] = BattleTechs.CheckAttackSide,
    
    [BattleEffectGid.AddAttackToAngelWhenDefence] = BattleTechs.CheckDefenceSide, 
    [BattleEffectGid.AddHpToAngelWhenDefence] = BattleTechs.CheckDefenceSide, 
    [BattleEffectGid.AddDefenceToAngelWhenDefence] = BattleTechs.CheckDefenceSide,
    
    [BattleEffectGid.AddHpToAllWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddAttackToAllWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddDefenceToAllWhenAttack] = BattleTechs.CheckAttackSide, 
    [BattleEffectGid.AddAttackToAllWhenDefence] = BattleTechs.CheckDefenceSide,
    [BattleEffectGid.AddHpToAllWhenDefence] = BattleTechs.CheckDefenceSide,
    [BattleEffectGid.AddDefenceToAllWhenDefence] = BattleTechs.CheckDefenceSide,
}

BattleEffect_ExecuteFunctions = {
    [BattleEffectGid.SubDamageFromArcher] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubDamageFromArcher2] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubDamageFromMage] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubDamageFromMage2] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageFromInfantry] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubDamageFromInfantry2] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageFromCavalry] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubDamageFromCavalry2] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageFromAngel] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageFromAll] = BattleTechs.UpdateSubDamage,
	
	[BattleEffectGid.SubDamageToPeak] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageToExpedition] = BattleTechs.UpdateSubDamage,
	
	[BattleEffectGid.SubDamageToAllWhenAttack] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageToAllWhenDefence] = BattleTechs.UpdateSubDamage,
	
	[BattleEffectGid.AddDamageToPeak] = BattleTechs.UpdateAddDamage2,
    [BattleEffectGid.AddDamageToExpedition] = BattleTechs.UpdateAddDamage2,
	
	[BattleEffectGid.AddDamageToAll] = BattleTechs.UpdateAddDamage2,
    [BattleEffectGid.AddDamageToAll2] = BattleTechs.UpdateAddDamage2,
    [BattleEffectGid.AddDamageToInfantry] = BattleTechs.UpdateAddDamage,
    [BattleEffectGid.AddDamageToInfantry2] = BattleTechs.UpdateAddDamage2,
    [BattleEffectGid.AddDamageToCavalry] = BattleTechs.UpdateAddDamage,
    [BattleEffectGid.AddDamageToCavalry2] = BattleTechs.UpdateAddDamage2,
    [BattleEffectGid.AddDamageToMage] = BattleTechs.UpdateAddDamage,
    [BattleEffectGid.AddDamageToMage2] = BattleTechs.UpdateAddDamage2,
	[BattleEffectGid.AddDamageToArcher] = BattleTechs.UpdateAddDamage,
    [BattleEffectGid.AddDamageToArcher2] = BattleTechs.UpdateAddDamage2,
	[BattleEffectGid.AddDamageToAngel] = BattleTechs.UpdateAddDamage2,

    [BattleEffectGid.AddDamageToAllWhenDefence] = BattleTechs.UpdateAddDamage,
    [BattleEffectGid.AddDamageToAllWhenDefence2] = BattleTechs.UpdateAddDamage2,
	[BattleEffectGid.AddDamageToAllWhenAttack] = BattleTechs.UpdateAddDamage2,
	
    [BattleEffectGid.AddAttackToAll] = BattleTechs.AddAttack,         --?????
    [BattleEffectGid.AddHpToAll] = BattleTechs.AddHp,                --?????? 
	
    [BattleEffectGid.AddAttackWhenAttack] = BattleTechs.AddAttack,         --?????
    [BattleEffectGid.AddHpWhenDefence] = BattleTechs.AddHp,                --?????? 
	
	[BattleEffectGid.battleInfantryAtt] = BattleTechs.AddAttack, 
    [BattleEffectGid.battleInfantryDef] = BattleTechs.AddDefence,
    [BattleEffectGid.battleInfantryHp] = BattleTechs.AddHp,
	
    [BattleEffectGid.battleCavalryAtt] = BattleTechs.AddAttack,
    [BattleEffectGid.battleCavalryDef] = BattleTechs.AddDefence,
    [BattleEffectGid.battleCavalryHp] = BattleTechs.AddHp,
	
    [BattleEffectGid.battleArcherAtt] = BattleTechs.AddAttack,
    [BattleEffectGid.battleArcherDef] = BattleTechs.AddDefence, 
    [BattleEffectGid.battleArcherHp] = BattleTechs.AddHp, 
	
    [BattleEffectGid.battleMageAtt] = BattleTechs.AddAttack, 
    [BattleEffectGid.battleMageDef] = BattleTechs.AddDefence, 
    [BattleEffectGid.battleMageHp] = BattleTechs.AddHp, 
	
    [BattleEffectGid.battlePuppetAtt] = BattleTechs.AddAttack, 
    [BattleEffectGid.battlePuppetDef] = BattleTechs.AddDefence, 
    [BattleEffectGid.battlePuppetHp] = BattleTechs.AddHp, 
	
    [BattleEffectGid.battleAngelAtt] = BattleTechs.AddAttack,
    [BattleEffectGid.battleAngelDef] = BattleTechs.AddDefence,
    [BattleEffectGid.battleAngelHp] = BattleTechs.AddHp,
    
    [BattleEffectGid.AddAttackToInfantryWhenAttack] = BattleTechs.AddAttack,
    [BattleEffectGid.AddHpToInfantryWhenAttack] = BattleTechs.AddHp,
    [BattleEffectGid.AddDefenceToInfantryWhenAttack] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToInfantryWhenDefence] = BattleTechs.AddAttack, 
    [BattleEffectGid.AddHpToInfantryWhenDefence] = BattleTechs.AddHp, 
    [BattleEffectGid.AddDefenceToInfantryWhenDefence] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToCavalryWhenAttack] = BattleTechs.AddAttack, 
    [BattleEffectGid.AddHpToCavalryWhenAttack] = BattleTechs.AddHp, 
    [BattleEffectGid.AddDefenceToCavalryWhenAttack] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToCavalryWhenDefence] = BattleTechs.AddAttack, 
    [BattleEffectGid.AddHpToCavalryWhenDefence] = BattleTechs.AddHp, 
    [BattleEffectGid.AddDefenceToCavalryWhenDefence] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToArcherWhenAttack] = BattleTechs.AddAttack, 
    [BattleEffectGid.AddHpToArcherWhenAttack] = BattleTechs.AddHp,
    [BattleEffectGid.AddDefenceToArcherWhenAttack] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToArcherWhenDefence] = BattleTechs.AddAttack, 
    [BattleEffectGid.AddHpToArcherWhenDefence] = BattleTechs.AddHp, 
    [BattleEffectGid.AddDefenceToArcherWhenDefence] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToMageWhenAttack] = BattleTechs.AddAttack,
    [BattleEffectGid.AddHpToMageWhenAttack] = BattleTechs.AddHp, 
    [BattleEffectGid.AddDefenceToMageWhenAttack] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToMageWhenDefence] = BattleTechs.AddAttack,
    [BattleEffectGid.AddHpToMageWhenDefence] = BattleTechs.AddHp,
    [BattleEffectGid.AddDefenceToMageWhenDefence] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToAngelWhenAttack] = BattleTechs.AddAttack,
    [BattleEffectGid.AddHpToAngelWhenAttack] = BattleTechs.AddHp, 
    [BattleEffectGid.AddDefenceToAngelWhenAttack] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddAttackToAngelWhenDefence] = BattleTechs.AddAttack, 
    [BattleEffectGid.AddHpToAngelWhenDefence] = BattleTechs.AddHp, 
    [BattleEffectGid.AddDefenceToAngelWhenDefence] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddHpToAllWhenAttack] = BattleTechs.AddHp, 
    [BattleEffectGid.AddAttackToAllWhenAttack] = BattleTechs.AddAttack, 
    [BattleEffectGid.AddDefenceToAllWhenAttack] = BattleTechs.AddDefence, 
    [BattleEffectGid.AddAttackToAllWhenDefence] = BattleTechs.AddAttack,
    [BattleEffectGid.AddHpToAllWhenDefence] = BattleTechs.AddHp,
    
    [BattleEffectGid.AddDefenceToAllWhenDefence] = BattleTechs.AddDefence,
    
    [BattleEffectGid.AddInfantryDamageToAll] = BattleTechs.UpdateAddDamage2,
	[BattleEffectGid.AddCavalryDamageToAll] = BattleTechs.UpdateAddDamage2,
    [BattleEffectGid.AddArcherDamageToAll] = BattleTechs.UpdateAddDamage2,
	[BattleEffectGid.AddMageDamageToAll] = BattleTechs.UpdateAddDamage2,
    [BattleEffectGid.AddAngelDamageToAll] = BattleTechs.UpdateAddDamage2,
    
    
    [BattleEffectGid.SubInfantryDamageAll] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubCavalryDamageFromAll] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubArcherDamageFromAll] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubMageDamageFromAll] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubAngelDamageFromAll] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubDamageFromAll2] = BattleTechs.UpdateSubDamage,
}

function BattleTechs.Affect(gid, data, tech)
	local check = true
	
	if BattleEffect_Condition[gid] then 
		check = BattleEffect_Condition[gid](tech)
	end 
	
    if check and BattleEffect_Condition2[gid] then
        check = BattleEffect_Condition2[gid](tech)
    end
    
	if check then
        if not BattleEffect_ExecuteFunctions[gid] then 			
            print("<color=red>" .. "not effect in battle tech : " .. gid .. "</color>")
        else 
            BattleEffect_ExecuteFunctions[gid](tech, data, BattleEffect_WarriorType[gid])
        end
	end
end
