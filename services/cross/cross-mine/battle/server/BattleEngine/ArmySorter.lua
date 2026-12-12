require 'battle/server/BattleEngine/BattleGlobal'

local class = class()

local RefreshMargin = BattleHelper.FPS / 2

function class:ctor(army)
	self.army = army

	self.popArray = {}
	self.hpArray = {}

	self.frameIndex = 0

	self.buffBanSkillCount = 0

	self.row2Pop = {
		[SoldierRow.Top] = 0,
		[SoldierRow.Front] = 0,
		[SoldierRow.Middle] = 0,
		[SoldierRow.Back] = 0,
		[SoldierRow.End] = 0,
		[SoldierRow.Tail] = 0,
	}
end


function class:Update()
	self.frameIndex = self.frameIndex + 1
	if self.frameIndex >= RefreshMargin then
		self:Reset()
	end
end

function class:Reset()
	self.popArray = {}
	self.row2Pop = {
		[SoldierRow.Top] = 0,
		[SoldierRow.Front] = 0,
		[SoldierRow.Middle] = 0,
		[SoldierRow.Back] = 0,
		[SoldierRow.End] = 0,
		[SoldierRow.Tail] = 0,
	}

	self.hpArray = {}
	self.needSort = true
	self.frameIndex = 0
	self.buffBanSkillCount = 0
end

function class:InsertWarrior(warrior)
	-- pop 人口多在前面
	local insert = false
	for i = 1, #self.popArray do
		if warrior.population > self.popArray[i].population then
			table.insert(self.popArray, i, warrior)
			insert = true
			break
		end
	end

	if not insert then
		table.insert(self.popArray, warrior)
	end

	self.row2Pop[warrior.battleRow] = self.row2Pop[warrior.battleRow] + warrior.population

	--hp		血量少的在前面
	insert = false
	for i = 1, #self.hpArray do
		if warrior.hp < self.hpArray[i].hp then
			table.insert(self.hpArray, i, warrior)
			insert = true
			break
		end
	end

	if not insert then
		table.insert(self.hpArray, warrior)
	end

	if warrior.buff_banSkill then
		self.buffBanSkillCount = self.buffBanSkillCount + 1
	end
end


return class
