require 'battle/server/Global'

BattleTechs = {}

BattleEffectGid = {
	AddAttackToAll = 50397254, 				
	AddHpToAll = 50397255,
	
    AddDamageToAllWhenDefence = 50397248,	           --对全体伤害加成
	
    AddDamageToCavalry = 50397246,         --对骑兵伤害加成
    AddDamageToInfantry = 50397247,        --对步兵伤害加成
	--AddDamageToArcher = 50397245,		   --对弓兵伤害加成
    AddDamageToMage = 50397256,            --对法师伤害加成
	
	SubDamageFromArcher = 50397259,         --弓箭减伤
    SubDamageFromMage = 50397260,           --法师减伤
	
	SubDamageFromInfantry = 50397257, 		--步兵减伤 
	SubDamageFromCavalry = 50397258, 		--骑兵减伤
	
	SubDamageFromAll = 50397304,			--全體減傷
	
    AddAttackWhenAttack = 50397261,          --攻方全体攻击力
    AddHpWhenDefence = 50397262,             --守方全体HP     
	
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
 

BattleEffect_WarriorType = {
    [BattleEffectGid.SubDamageFromArcher] = WarriorType.Archer,
    [BattleEffectGid.SubDamageFromMage] = WarriorType.Mage,
	[BattleEffectGid.SubDamageFromInfantry] = WarriorType.Footman,
	[BattleEffectGid.SubDamageFromCavalry] = WarriorType.Knight,
	
    [BattleEffectGid.AddDamageToInfantry] = WarriorType.Footman,
    [BattleEffectGid.AddDamageToCavalry] = WarriorType.Knight,
    [BattleEffectGid.AddDamageToMage] = WarriorType.Mage, 
	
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
}

BattleEffect_Condition = {
    [BattleEffectGid.AddAttackWhenAttack] = BattleTechs.CheckAttackSide,               --??
    [BattleEffectGid.AddHpWhenDefence] = BattleTechs.CheckDefenceSide,              --???? 
	[BattleEffectGid.AddDamageToAllWhenDefence] = BattleTechs.CheckDefenceSide,              --???? 
}

BattleEffect_ExecuteFunctions = {
    [BattleEffectGid.SubDamageFromArcher] = BattleTechs.UpdateSubDamage,
    [BattleEffectGid.SubDamageFromMage] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageFromInfantry] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageFromCavalry] = BattleTechs.UpdateSubDamage,
	[BattleEffectGid.SubDamageFromAll] = BattleTechs.UpdateSubDamage,
	
    [BattleEffectGid.AddDamageToInfantry] = BattleTechs.UpdateAddDamage,
    [BattleEffectGid.AddDamageToCavalry] = BattleTechs.UpdateAddDamage,
    [BattleEffectGid.AddDamageToMage] = BattleTechs.UpdateAddDamage,
    [BattleEffectGid.AddDamageToAllWhenDefence] = BattleTechs.UpdateAddDamage,
	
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
}

function BattleTechs.Affect(gid, data, tech)
	local check = true
	
	if BattleEffect_Condition[gid] then 
		check = BattleEffect_Condition[gid](tech)
	end 
	
	if check then 
		if not BattleEffect_ExecuteFunctions[gid] then 			
			print("<color=red>" .. "not effect in battle tech : " .. gid .. "</color>")
		else 
			BattleEffect_ExecuteFunctions[gid](tech, data, BattleEffect_WarriorType[gid])
		end 
	end
end
