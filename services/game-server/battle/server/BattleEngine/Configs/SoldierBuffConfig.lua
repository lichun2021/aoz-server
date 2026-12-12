require 'battle/server/BattleEngine/BattleGlobal'

local SoldierBuff = class()

function SoldierBuff:FromMp(mp)
	mp.ev_pe = mp.ev_pe or 0
	mp.ev = mp.ev or 0
	mp.t = mp.t or 0
	mp.t_pe = mp.t_pe or 0
	
	self.gid = mp.gid

	self.effectIdArray = {}
	self.effectValueArray = {}
	self.effectValuePvEArray = {}
	self.effectValueShowArray = {}

	for i = 1, #mp.e_l do
		table.insert(self.effectIdArray, mp.e_l[i])
	end
	local gidCount = #self.effectIdArray


	local levelCount = #mp.ev_l / gidCount
	for i = 1, gidCount do
		local gid = self.effectIdArray[i]
		self.effectValueArray[gid] = {}
		self.effectValuePvEArray[gid] = {}
		self.effectValueShowArray[gid] = {}

		for j = 1, levelCount do
			local index = (i - 1) * levelCount + j
			table.insert(self.effectValueArray[gid], mp.ev_pe_p[index] / 1000)
			table.insert(self.effectValuePvEArray[gid], mp.ev_pe_l[index] / 1000)
			table.insert(self.effectValueShowArray[gid], mp.ev_l[index] / 1000)
		end
	end

	self.effectid = self.effectIdArray[1]			--first buff gid
	self.effectValue = self.effectValueArray[self.effectid][1]
	self.effectValuePvE = self.effectValuePvEArray[self.effectid][1]
	self.effectValueShow = self.effectValueShowArray[self.effectid][1]

	self.multiCount = mp.c
	self.lastFrame = math.floor(mp.t * BattleHelper.FPS)
	self.lastFramePvE = math.floor(mp.t_pe * BattleHelper.FPS)
	self.timePve = mp.t_pe
end

function SoldierBuff:GetEffectValue(isPvp)
	return isPvp and self.effectValue or self.effectValuePvE
end

function SoldierBuff:GetEffectValueShow(isPvp)
	return isPvp and self.effectValueShow or self.effectValuePvE
end

function SoldierBuff:GetLastFrame(isPvp)
	return isPvp and self.lastFrame or self.lastFramePvE
end

function SoldierBuff:GetDesc()
	return 'buff ' .. MultiLanguage:GetGIDName(self.gid) .. ' lastFrame:' .. self.lastFrame .. ' effect:' .. MultiLanguage:GetGIDName(self.effectid) .. ' value:' .. self.effectValueShow .. ' multi count:' .. self.multiCount
end

SoldierBuffConfig = class()

function SoldierBuffConfig:FromMp(mp)
	self.buffs = {}
	for _,v in ipairs(mp) do
		local buff = SoldierBuff.new()
		buff:FromMp(v)
		self.buffs[buff.gid] = buff
	end
end

function SoldierBuffConfig:GetBuffById(gid)
	return self.buffs[gid]
end
