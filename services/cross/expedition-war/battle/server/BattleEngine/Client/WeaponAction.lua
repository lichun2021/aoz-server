require 'battle/server/Global'

WeaponAction = class()

function WeaponAction:Start(source, target)
	self.source = source
	self.target = target

	self.isFinished = false

	self.currentFrameIndex = 0
	
	local duration = BattleHelper.GetDistance(source, target) / source.config.weaponSpeed
	self.totalFrameCount = math.floor(duration / BattleHelper.FixedFrameTime) + 1

	source:AddWeapon(self)
end

function WeaponAction:Finish()
	
	self.source.isValidToDie = true
	self.target.isValidToDie = true
	
	if self.onFinish_callback then 
		self.onFinish_callback()
	end
	
	self.isFinished = true
end

function WeaponAction:Process()
	return self.currentFrameIndex / self.totalFrameCount
end

function WeaponAction:Update()
	if not self.isFinished then 
		self.currentFrameIndex = self.currentFrameIndex + 1
		if self.currentFrameIndex >= self.totalFrameCount then 
			self:Finish()
		end
	end
end

function WeaponAction:AccumulatedTime()
	return self.currentFrameIndex * BattleHelper.FixedFrameTime
end

function WeaponAction:Duration()
	return self.totalFrameCount * BattleHelper.FixedFrameTime
end

