require 'battle/server/Global'
require 'battle/server/BattleEngine/WarriorSpells'

SpellPBConfig = class()
function SpellPBConfig:FromMp(mp)
	self.gid = mp.gid			--sp 
	self.effectGid = mp.e_id
	self.effectDatas = {mp.e_va, mp.e_va2, mp.e_va3, mp.e_va4}
					--sp
	if self.effectGid == WarriorSpellEffectType.AngelSpell or self.effectGid == WarriorSpellEffectType.WorldBossTrick then
		self.cd = mp.e_va2
	else
		self.cd = mp.cd
	end 
	self.doTime = mp.adt
	self.totalTime = mp.att
	
	self.costExp = mp.ce
	self.exp = mp.e 
end

WarriorPBConfig = class()
function WarriorPBConfig:FromMp(mp)
	self.hp = mp.hp
	self.power = mp.pwr
	self.attackCD = mp.at_cd
	self.attackDo = mp.a_d
	self.doFrame = math.floor(self.attackDo / BattleHelper.FixedFrameTime) + 1
	self.totalFrame = math.floor(self.attackCD / BattleHelper.FixedFrameTime)
	
	self.canCure = mp.can_c
	self.buildingLevel = mp.b_lv
	self.wtype = mp.wty
	self.recruitTime = mp.rec_t
	self.level = mp.lv
	self.costData = mp.cost
	self.recruitBuilding = mp.rec_b
	self.attack = mp.atk
	self.defence = mp.def
	self.upkeep = mp.upk
	self.load = mp.ld
	self.weaponSpeed = mp.w_sp
	self.attackRange = mp.atr
	
	self.gid = mp.gid
	self.moveSpeed = mp.m_sp
    self.battleSpeed = mp.b_sp
	self.model = self.wtype * 10 + mp.mo		-- 澶栬			澹叺绫诲瀷鍜宮odel
	self.rank = self.wtype * 100 + self.level			
	
	--  skills
	self.spells = {}
	if mp.p_spe then 
		for _, item in ipairs(mp.p_spe) do
			local spellConfig = SpellPBConfig.new()
			spellConfig:FromMp(item)
			
			table.insert(self.spells, spellConfig)
		end
	end 
end

function WarriorPBConfig:IsFarRange()
    return self.weaponSpeed ~= 0
end

--pet advance config
PetPBAdvanceConfig = class()
function PetPBAdvanceConfig:FromMp(mp)
	self.wtype = mp.wtype 
	self.cost = mp.cost
	self.needLevel = mp.nl
	self.activeSpell = mp.act_skill
	self.passiveSpCount = mp.f_n
	self.power = mp.power
end 
