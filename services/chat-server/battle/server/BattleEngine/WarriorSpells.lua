require 'battle/server/Global'
local MathAbs = math.abs
local MathFloor = math.floor
local MathPow = math.pow

--spell type 
WarriorSpellEffectType = {
	SingleDamage = 50397296,
	AllDamage = 50397298,
	
	AddAttack = 50397299,
	AddDefence = 50397297,
	
	AngelSpell = 50397294,					--天使技能
	
	AngelSpellBuff = 50397309,				--天使技能加成
	Faint = 50397305,						--眩晕
	Miss = 50397306,						--闪避
	Critical = 50397307,					--暴击
	SlowDown = 50397308,					--减速
	BounceAttack = 50397310,				--多一次攻击
	TrippleAttack = 50397311,				--三次分裂攻击  
}

--angel skill
AngelSpell = class()
function AngelSpell:ctor(warrior, config)
	self.warrior = warrior  
	self.army = warrior.army
	self.config = config

	--cd 
	self.launchCD = self.config.cd * BattleHelper.FPS
	self.cd = self.launchCD
	self.data = self.config.effectDatas[1]
end

function AngelSpell:Execute()
	self.cd = self.launchCD
	
	local target = self.army:GetTargetFN(true, true)
	if not target then
		return
	end
	
	local distance = MathAbs(self.warrior.x - target.x) + MathAbs(self.warrior.y - target.y)
	local attackDelayTime = distance / 8
	
	self.warrior.onSpellLaunch:Handle(self, {target = target, delay = attackDelayTime})
	
	attackDelayTime = MathFloor(BattleHelper.FPS * attackDelayTime) + 1
	local damage = self.data * self.warrior:GetDamageData(target)
	if self.warrior.angelSpellBuff then 
		damage = damage *( 1 + self.warrior.angelSpellBuff.data1)
	end
	table.insert(target.damageData, {self.warrior, damage, attackDelayTime})
end

function AngelSpell:Update()
	self.cd = self.cd - 1
	if self.cd == 0 then 
		self:Execute()
		self.cd = self.launchCD
	end
end 


local SpellBase = class()

function SpellBase:ctor(warrior, gid)
	self.warrior = warrior  
	self.army = warrior.army
	self.battleManager = warrior.battleManager
	self.gid = gid 
	
	self.config = BattleConfigManager.GetPetSpellConfig(self.gid)
	self.effectGid = self.config.effectGid
	
	--cd 
	self.launchCD = math.floor(self.config.cd * BattleHelper.FPS)
	self.totalFrame = math.floor(self.config.totalTime * BattleHelper.FPS)
	self.doFrame = math.floor(self.config.doTime * BattleHelper.FPS)
	self.cd = self.launchCD
	
	self.data = 0
end

function SpellBase:Update()
	if self.cd ~= 0 then 
		self.cd = self.cd - 1
	end
end

function SpellBase:Reset()
	self.cd = self.launchCD
end 

function SpellBase:GetSnap()
	return {self.gid, self.data * 10000, self.cd}
end

function SpellBase:SetSnap(snap)
	self.data = snap[2] / 10000
	self.cd = snap[3]
end 

function SpellBase:IsReady()
	return self.cd == 0
end 


function SpellBase:MixData(spellConfig, addCount, count)
	local rate = count / (count + addCount)
	local addRate = addCount / (count + addCount)
	self.data = self.data * rate + spellConfig.effectDatas[1] * addRate		--data 
end

--add buff skill
AddBuffSpell = class(SpellBase)
function AddBuffSpell:ctor(warrior, gid)
	SpellBase.ctor(self, warrior, gid)
	self.effectDuration = math.floor(self.config.effectDatas[2] * BattleHelper.FPS)
end 

function AddBuffSpell:MixData(spellConfig, addCount, count)
	self.data = self.data + spellConfig.effectDatas[1]
end

function AddBuffSpell:Execute()
	local target = self.warrior.army:GetTargetFN(self.effectGid == WarriorSpellEffectType.AddAttack, false)
	if target then 
		local userCount = self.battleManager.sideUsersCount[self.warrior.asid]
		if userCount and userCount > 0 then 
			target:SetBuffData(self.effectGid, self.data / userCount, self.effectDuration)
		end
	end
end


--single damage
SingleDamageSpell = class(SpellBase)
function SingleDamageSpell:ctor(warrior, gid)
	SpellBase.ctor(self, warrior, gid)
end 

function SingleDamageSpell:Execute()
	local attackDelayTime = 0
	
	if self.warrior.config.weaponSpeed > 0 then 
        if not self.warrior.target then
            return
        end
        
		local distance =  MathAbs(self.warrior.x - self.warrior.target.x) + MathAbs(self.warrior.y - self.warrior.target.y)
		attackDelayTime = distance / self.warrior.config.weaponSpeed
	end
	
	self.warrior.onSpellLaunch:Handle(self, {target = self.warrior.target, delay = attackDelayTime})
	
	if attackDelayTime > 0 then 
		attackDelayTime = MathFloor(BattleHelper.FPS * attackDelayTime) + 1
	end		
	table.insert(self.warrior.target.damageData, {self.warrior, self.warrior:GetDamageData(self.warrior.target) * self.data, attackDelayTime, false, self.gid})
	
end

function SingleDamageSpell:IsReady()
	return self.cd == 0 and (self.warrior:IsAttacking() or (self.warrior.target and self.warrior:IsAttackTargetValid(self.warrior.target)))
end 

-- all damage 
AllDamageSpell = class(SpellBase)
function AllDamageSpell:ctor(warrior, gid)
	SpellBase.ctor(self, warrior, gid)
end 

function AllDamageSpell:Execute()
	self.warrior.onSpellLaunch:Handle(self)
	local targets = self.warrior.army:GetTargetArmy().warriors 
	for _, target in ipairs(targets) do 
		table.insert(target.damageData, {self.warrior, self.warrior:GetDamageData(target) * self.data, 0})
	end 
end


