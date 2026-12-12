require 'battle/server/BattleEngine/BattleGlobal'
require 'battle/server/BattleEngine/Army'
require 'battle/server/BattleEngine/BattleTechs'

local BattleRandom = require 'battle/server/BattleEngine/BattleRandom'

local PathSimulator = require 'battle/server/BattleEngine/Path/PathSimulator'

local pairs = BattlePairs

local class = class()

class.State = 
{
	NotStart = 1, 
	Prepare = 2,
	Fighting = 3, 
	Finished = 4,
}


function class:ctor(gridRows, gridColumns, techDatas)	
	self.onAddWarrior = EventHandler.new()
	self.onStart = EventHandler.new()
	self.onFinished = EventHandler.new()
	
	self.onTowerSpellReady = EventHandler.new()
	self.onTowerSpellExecute = EventHandler.new()
	self.onHeroSpellExecute = EventHandler.new()

	self.onTitanSpell_Launch = EventHandler.new()
	self.onTitanSpell_Execute = EventHandler.new()
	self.onTitanSpell_Cancel = EventHandler.new()
	self.onTitan_Add = EventHandler.new()

	self.onGVGSpellExecute = EventHandler.new()
	self.onTKSpellExecute = EventHandler.new()

	self.state = class.State.NotStart
	self.gridRows = gridRows
	self.gridColumns = gridColumns
		
	self.techDatas = techDatas
	
	--time 
	self.previousUpdatedTime = 0
	self.timeNotCounted = 0
	self.frameCount = 0

	self.pathSimuLator = PathSimulator.new(gridRows * BattleHelper.GridToPathScale, gridColumns * BattleHelper.GridToPathScale)
	
	self.users = {}
	self.techs = {}
	self.titans = {}
	self.armors = {}

	self.itemId = 0
	
	--army 
	self.attackArmy = Army.new(self, true)
	self.defenceArmy = Army.new(self, false)
	self.defenceArmy.targetArmy = self.attackArmy
	self.attackArmy.targetArmy = self.defenceArmy
	
	self.armies = {self.defenceArmy, self.attackArmy}
	
	self.battleRandom = BattleRandom.new()
end

function class:FindArmyBySourceId(id)
	if self.defenceArmy.sourceId == id then 
		return self.defenceArmy
	end 
	
	if self.attackArmy.sourceId == id then 
		return self.attackArmy
	end 
end


function class:IsPlayerInBattle(armySourceId, sourceId)
	local army = self:FindArmyBySourceId(armySourceId);
	if army then 
		return army:IsPlayerIn(sourceId)
	end 
end

--add troop data
function class:AddArmySpellByTroop(troop)
	local army = self:FindArmyBySourceId(troop.asid)
	if troop.population == 0 then
		return
	end

	army:AddMiscSpellByTroop(troop)
end


function class:AddUserData(troop)
	local user = troop.u_v
	local userId = user.id
	local army = self:FindArmyBySourceId(troop.asid)

	self.users[userId] = user

	if not self.techs[userId] then
		local user2Tech = {}
		if user.ba_tech then
			for i = 1, #user.ba_tech, 2 do
				local techGid = user.ba_tech[i]
				local techValue = user.ba_tech[i + 1]

				if not TitanSpellType.IsTitanSpell(techGid) then
					user2Tech[techGid] = techValue
				end
			end
		end

		if user.ba_h_tech then
			for i = 1, #user.ba_h_tech, 2 do
				local techGid = user.ba_h_tech[i]
				local techValue = user.ba_h_tech[i + 1]
				if not BattleEffectGid.IsTitanSubTech(techGid) then
					if not user2Tech[techGid] then
						user2Tech[techGid] = 0
					end
					user2Tech[techGid] = user2Tech[techGid] + techValue
				end
			end
		end

		self.techs[userId] = user2Tech
	end

	self.titans[userId] = self.titans[userId] or {}
	if user.titan_b_i then

		local titanSubTechs = {}
		if user.ba_h_tech then
			for i = 1, #user.ba_h_tech, 2 do
				local techGid = user.ba_h_tech[i]
				local techValue = user.ba_h_tech[i + 1]
				if BattleEffectGid.IsTitanSubTech(techGid) then
					titanSubTechs[techGid] = techValue
				end
			end
		end

		local titanType2Configs = {}
		for _, v in ipairs(troop.warrs) do
			local warriorConfig = BattleConfigManager.GetWarriorConfig(next(v.so))
			local warriorType = warriorConfig.wtype
			if DWarriorType.IsTitan(warriorType) then
				titanType2Configs[warriorType] = warriorConfig
			end
		end

		if next(titanType2Configs) then		--has titan

			local titanSpellRates = {}
			if user.ba_tech then
				for i = 1, #user.ba_tech, 2 do
					local techGid = user.ba_tech[i]
					local techValue = user.ba_tech[i + 1]
					if TitanSpellType.IsTitanSpell(techGid) then
						titanSpellRates[techGid] = techValue
					end
				end
			end

			local titanSpells = self:ParseTitanTechs(user.titan_b_i, userId, titanType2Configs, army)
			self.titans[userId] = {spells = titanSpells, rates = titanSpellRates, subTechs = titanSubTechs}
		end
	end

	if user.arm_s_b_i then
		local asIds = {}
		self.armors[userId] = {}
		for i = 1, #user.arm_s_b_i, 2 do
			asIds[user.arm_s_b_i[i]] = user.arm_s_b_i[i+1]
		end
		self.armors[userId] = asIds
	end

	if user.gvg_s then				--solo only
		army.gvgUserId = userId
		army.gvgSpellGids = user.gvg_s
		army:InitGVGSpells()
	end

	if user.tk_i_b then
		army.tkUserId = userId
		army.tkSpellGids = user.tk_i_b
		army:InitTKSpells(user.inherit_count, user.focus_count, user.s_i_c)
	end
end


function class:ParseTitanTechs(titan_b_i, userId, titanType2Configs, army)
	local titan2Spells = {}			--titan type 2 techs

	local spellInfo = nil
	for _, v in ipairs(titan_b_i) do
		if v == -100 then
			spellInfo = nil
		elseif not spellInfo then
			spellInfo = {}
			titan2Spells[v] = spellInfo		--v is titan type
		else
			table.insert(spellInfo, v)
		end
	end

	self:SortTitan2Spells(titan2Spells)

	local titanTechSpells = {}
	for wType, spells in pairs(titan2Spells) do
		if titanType2Configs[wType] then
			for i = #spells, 1, -2 do
				local value = spells[i]
				local gid = spells[i - 1]
				if not TitanSpellType.IsTitanSpell(gid) then
					titanTechSpells[gid] = value
					table.remove(spells, i)
					table.remove(spells, i - 1)
				end
			end
		end
	end

	local userTechs = self.techs[userId]

	for gid, level in pairs(titanTechSpells) do
		local titanTechConfig = BattleConfigManager.GetTitanTechConfigByGid(gid)
		if not titanTechConfig then
			titanTechConfig = BattleConfigManager.GetTitanEquipSpellConfigByGid(gid)
		end
		if titanTechConfig then
			local effects = titanTechConfig.configs[level].effects
			for i = 1, #effects, 2 do
				local gid = effects[i]
				local value = effects[i+1]
				if not userTechs[gid] then
					userTechs[gid] = 0
				end
				userTechs[gid] = userTechs[gid] + value
			end
		end
	end


	--计算泰坦攻击力
	army:UpdateTitanAttacks(userId, userTechs, titanType2Configs)

	return titan2Spells
end

function class:SortTitan2Spells(titan2Spells)
	for wType, spells in pairs(titan2Spells) do
		titan2Spells[wType] = self:SortTitanSpells(spells)
	end
end

function class:SortTitanSpells(spellInfo)
	local gidTable = {}
	local levelTable = {}
	local spells = {}
	for i = 1, #spellInfo, 2 do
		local spellGid = spellInfo[i]
		local spellLevel = spellInfo[i+1]
		table.insert(gidTable, spellGid)
		levelTable[spellGid] = spellLevel
	end
	table.sort(gidTable, function(a, b) return a < b end)
	for _ , gid in ipairs(gidTable) do
		table.insert(spells, gid)
		table.insert(spells, levelTable[gid])
	end
	return spells
end

function class:SetTowerSpells(userData)
	self.defenceArmy:AddTowerSpells(userData)
end

function class:Prepare()
	if self.state == class.State.NotStart then
		self.state = class.State.Prepare	
		self.onStart:Handle()
	end 
end

function class:Fight()
	self.state = class.State.Fighting
	self.defenceArmy:StartFight()
	self.attackArmy:StartFight()
end



function class:JumpPrepare()
	while self.state == class.State.Prepare do
		self.frameCount = self.frameCount + 1
		if self.frameCount == BattleHelper.PrepareCount then 
			self:Fight()
			break
		end 
	end
end 


local MathFloor = math.floor
function class:Update(elapsedTime, frameHandler)
	local totalTime = self.timeNotCounted + elapsedTime
	local interation = MathFloor(totalTime / BattleHelper.FixedFrameTime)
	local currentInteration = interation
	
	if self.state == class.State.Prepare then 
		local addFrameCount = 0
		if self.frameCount + currentInteration >= BattleHelper.PrepareCount then 
			addFrameCount = BattleHelper.PrepareCount - self.frameCount
			currentInteration = currentInteration - addFrameCount
		else 
			addFrameCount = currentInteration
			currentInteration = 0
		end
		
		for i = 1, addFrameCount do 
			if frameHandler then
				frameHandler(self.frameCount)
			end
			self.frameCount = self.frameCount + 1
			if self.frameCount == BattleHelper.PrepareCount then
				self:Fight()
			end
		end
	end  
	
	if currentInteration > 0 then 
		if self.state == class.State.Fighting then
			for i = 1, currentInteration do
				if frameHandler then
					frameHandler(self.frameCount)
				end

				self.defenceArmy:Update()
				self.attackArmy:Update()
				
				self.defenceArmy:LateUpdate()
				self.attackArmy:LateUpdate()
				
				-- If only one army is not empty, the battle finishes and the army is the winner.
				local winArmy
				local hasLeftCount
				
				if not self.defenceArmy:IsWarriorsEmpty() then
					hasLeftCount = true 
					winArmy = self.defenceArmy 
				end
				
				if not self.attackArmy:IsWarriorsEmpty() then 
					hasLeftCount = true
					if winArmy then 
						winArmy = nil
					else 
						winArmy = self.attackArmy
					end
				end 
				
				-- all army is finished
				if not hasLeftCount then 
					winArmy = self.defenceArmy
				end 

				if winArmy then 
					self:Finish(winArmy)
				else
					self.frameCount = self.frameCount + 1
					self.pathSimuLator:Update()
				end 
			end
		end
	end 
	
	self.previousUpdatedTime = BattleHelper.FixedFrameTime * interation
	self.timeNotCounted = totalTime - self.previousUpdatedTime

	--self:PrintBattleResult()
end

function class:Finish(army)
	if self.state == class.State.Fighting then 
		self.state = class.State.Finished
		self.winArmy = army
		self.winArmy:Win()
		
		--battle finish call back
		self.onFinished:Handle()
	end
end

function class:IsAttackWin()
	return self.state == class.State.Finished and self.winArmy == self.attackArmy
end 

function class:GetAttackArmy()
	return self.attackArmy
end 

function class:GetDefenceArmy()
	return self.defenceArmy
end 

function class:Clear()
	self.previousUpdatedTime = 0
    self.timeNotCounted = 0
    self.frameCount = 0
    self.itemId = 0
    self.winArmy = nil
	
	self.defenceArmy:Clear()
	self.attackArmy:Clear()
	
	self.state = class.State.NotStart
	
	self.techs = {}
	self.users = {}
	self.titans = {}
	self.armors = {}
	self.user2Count = {}
	
	self.pathSimuLator:Clear()
	self.battleRandom:Reset()
end


function class:IsNotStart()
	return self.state == class.State.NotStart
end

function class:IsPrepare()
	return self.state == class.State.Prepare
end 

function class:IsFighting()
	return self.state == class.State.Fighting
end 

function class:IsFinished()
	return self.state == class.State.Finished
end

function class:GetPrepareLeftTime()
	if self:IsPrepare() then 
		return BattleHelper.FixedFrameTime * (BattleHelper.PrepareCount - self.frameCount)
	end
	return 0
end 

function class:AddWarriorToBattle(warrior)
	self.onAddWarrior:Handle(warrior)
end

function class:GetElapsedTime()
	return self.frameCount * BattleHelper.FixedFrameTime
end

function class:PrintDebugStringToFile(content)
	local f = io.open("test.txt", "a")
	f:write(content)
	f:flush()
	f:close()
end

function class:ClearDebugFile()
	local f = io.open("test.txt", "w")
	f:close()
end

function class:PrintBattleResult()
	if self.frameCount < 150 then
		return
	end
	if self.frameCount == 150 then
		self:ClearDebugFile()
	end
	if self.lastPrintFrame ~= self.frameCount then
		local content = ("Lua Battle Data Begin: " .. self.frameCount .. "\n")
		content = content .. self.defenceArmy:BattleResultToString()
		content = content .. self.attackArmy:BattleResultToString()
		content = content .. "Lua Battle Data End\n\n"
		-- local f = io.open("D:\\BattleResult.txt", "a")
		self:PrintDebugStringToFile(content)
		self.lastPrintFrame = self.frameCount
	end
end

function class:PrintPathResult(simulator, fromIndex, targetIndex, path)
	local content = ("from " .. fromIndex .. " to " .. targetIndex .. ":")
	for _, index in ipairs(path) do
		content = content .. self:toXYDebugString(simulator, index) .. ","
	end
	content = content .. "\n"
	self:PrintDebugStringToFile(content)
end

function class:toXYDebugString(simulator, index)
	local left, top = simulator:GetLeftTop(index)
	return "(" .. left .. "," .. top .. ")"
end

return class
