require 'battle/server/BattleEngine/BattleGlobal'

WarriorUpdateSpell = class()

local Type_Buff = 0
local Type_Damage = 1
local Type_DamageMulti = 4

function WarriorUpdateSpell:ctor(warrior, gid, level)
	self.owner = warrior
	self.army = warrior.army
	self.targetArmy = self.army.targetArmy
	self.battleManager = self.army.battleManager

	self.gid = gid
	self.level = level
	self.config = BattleConfigManager.GetSoldierUpdateSkillConfig(self.gid)
	self.type = self.config.type

	self.currentFrame = 0
	self.isLaunch = false

	self.targetWarriors = self.targetArmy.warriors
	self.warriors = self.army.warriors
	self.battleRandom = self.battleManager.battleRandom

	self.castLimit = self.config.castLimit

	if self.type == Type_Buff then
		self.buffGid = self.config.effectValues[self.level]

	elseif self.type == Type_Damage or self.type == Type_DamageMulti then
		self.effectData = self.config.effectValues[1]

	end

	self.waitFrame = self.config.castWait * BattleHelper.FPS
	self.totalFrame = self.config.castCD * BattleHelper.FPS
	self.doFrame = self.config.doTime * BattleHelper.FPS
end

function WarriorUpdateSpell:Update()
	if not self.isLaunch then
		if self.currentFrame >= self.waitFrame then
			self:Execute()
			self.isLaunch = true
		else
			self.currentFrame = self.currentFrame + 1
		end
	else
		self.currentFrame = self.currentFrame + 1
		if self.currentFrame >= self.totalFrame then
			self.currentFrame = 0
			self.isLaunch = false
			if self.castLimit == 0 then
				return true
			end
		end
	end
end

function WarriorUpdateSpell:Execute()
	if self.type == Type_Buff then
		self.owner.buffManager:AddBuff(self.buffGid, self.owner)

	elseif self.type == Type_Damage or self.type == Type_DamageMulti then
		if self.effectData == -1 then
			for _, target in ipairs(self.targetWarriors) do
				--attack
				target:ReceiveDamage(self.owner, {damage = 1, delay = self.doFrame, type = DamageType.DeathKill} )
			end
			self.owner.onDoUpdateSpell:Handle(self, self.targetWarriors)
		else
			local targetCount = self.config.targetCount
			if targetCount <= 0 then			-- all target
				for _, target in ipairs(self.targetWarriors) do
					--attack
					target:ReceiveDamage(self.owner, {damage = self.owner:GetDamageData(target) * self.effectData / 1000, delay = self.doFrame} )
				end

				self.owner.onDoUpdateSpell:Handle(self, self.targetWarriors)
			else
				local targets = {}
				local allTargetCount = #self.targetWarriors
				if self.type == Type_DamageMulti then
					while targetCount > 0 do		-- target count
						local target = self.targetWarriors[self.battleRandom:RandomInt(allTargetCount)]
						targetCount = targetCount - 1
						target:ReceiveDamage(self.owner, {damage = self.owner:GetDamageData(target) * self.effectData / 1000, delay = self.doFrame} )
						table.insert(targets, target)
					end
				else
					local count = allTargetCount > targetCount and targetCount or allTargetCount
					for i = 1, count do
						local target = self.targetWarriors[i]
						target:ReceiveDamage(self.owner, {damage = self.owner:GetDamageData(target) * self.effectData / 1000, delay = self.doFrame} )
						table.insert(targets, target)
					end
				end
				self.owner.onDoUpdateSpell:Handle(self, targets)
			end
		end

	end

	if self.castLimit ~= -1 then
		self.castLimit = self.castLimit - 1
	end
end

function WarriorUpdateSpell:Clear()

end
