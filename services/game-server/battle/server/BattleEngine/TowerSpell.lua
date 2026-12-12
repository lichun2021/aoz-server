require 'battle/server/BattleEngine/BattleGlobal'

local class = class()

class.GidArray = {
	[50397327] = true,
	[50397326] = true,

	[50397317] = true,
	[50397318] = true,

	[50397319] = true,
	[50397320] = true,

	[50397321] = true,
	[50397322] = true,

	[50397323] = true,
	[50397324] = true,
}

function class:ctor(army, gid, level)
	self.army = army
	self.targetArmy = army.targetArmy
	self.battleManager = army.battleManager
	self.gid = gid 
	self.level = level
	self.config = BattleConfigManager.GetTowerSpellConfig(self.gid)[level+1]
	
	--cd 
	self.doFrame = math.floor(self.config.doTime * BattleHelper.FPS)
	self.cd = math.floor(self.config.cd * BattleHelper.FPS)
	
	if self.config.initCD ~= 0 then 
		self.currentCD = math.floor(self.config.initCD * BattleHelper.FPS)
	else 
		self.currentCD = self.cd
	end
	self.totalCD = self.currentCD 
	
	self.resType1 = self.config.resTypes[1]
	self.resType2 = #self.config.resTypes > 1 and self.config.resTypes[2] or self.config.resTypes[1]
	self.restrainRatio = 1 + self.config.restrainRatio / 1000
	self.damage = self.config.damage * (self.battleManager.isPve and (1 + self.config.pveRatio / 1000) or 1)

	self.battleRandom = self.battleManager.battleRandom
end

function class:SetDamageScale(scale)
	self.damage = self.damage * (1 + scale)
end 

function class:SetCDScale(scale)
	self.cd = math.floor(self.cd / (1 + scale))
	self.currentCD = math.floor(self.currentCD / (1 + scale))
	self.totalCD = self.currentCD
end 

function class:Update()
	if self.currentCD > 0 then 
		self.currentCD = self.currentCD - 1
		if self.currentCD == 0 then 
			self.battleManager.onTowerSpellReady:Handle(self)
			if self.army.autoTowerSpell then 
				self:AutoExecute()
			end 
		end
	end
end

function class:AutoExecute()
	for _, warrior in ipairs(self.targetArmy.warriors) do 		--most population
		if warrior.battleRow == self.resType1 or warrior.battleRow == self.resType2 then 
			if not self.target or self.target.population < warrior.population then 
				self.target = warrior
			end
		end
	end
	
	if not self.target then 										--get random one 
		local index = self.battleRandom:RandomInt(#self.targetArmy.warriors)
		self.target = self.targetArmy.warriors[index]
	end
	
	self:PostExecute(MathFloor(self.target.x * BattleHelper.SpellPosScale), MathFloor(self.target.y * BattleHelper.SpellPosScale))
end 

local MathPow = math.pow
function class:GetDamage(target) 
	local damage = self.damage 
	damage = 0.8 * (MathPow(damage, 1.975) / (damage + 1.6 * target.singleDefence))
	if target.battleRow == self.resType1 or target.battleRow == self.resType2 then 
		damage = damage * self.restrainRatio
	end
	return damage
end 

function class:PostExecute(x, y)
	self.army:PostSpellExecute(self, x, y)
end 

function class:Execute(x, y)
	x = x / BattleHelper.SpellPosScale
	y = y / BattleHelper.SpellPosScale
	
	local targets = self.targetArmy:GetTargetsInRange(x, y, self.config.range)

	for _, v in ipairs(targets) do 
		table.insert(v.damageData, {damage = self:GetDamage(v), delay = self.doFrame})
	end
	
	self.currentCD = self.cd
	self.totalCD = self.currentCD
	
	self.target = nil
	
	self.battleManager.onTowerSpellExecute:Handle(self, x, y)
end



function class:GetLeftProcess()
	return self.currentCD / self.totalCD
end 

return class
