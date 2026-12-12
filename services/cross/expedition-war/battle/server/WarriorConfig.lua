require "battle/server/BattleEngine/Configs/BattleConfig"

WarriorPBConfigs = class()
function WarriorPBConfigs:ctor()
	self.configs = {}
end

function WarriorPBConfigs:FromMp(mpWarrior, passiveSkills)
	for _, item in ipairs(mpWarrior) do
		local warriorConf = WarriorPBConfig.new()
		warriorConf:FromMp(item, passiveSkills)
		self.configs[warriorConf.gid] = warriorConf
	end
end

TowerSpellConfigs = class()

function TowerSpellConfigs:ctor()
	self.configs = {}		--gid levels 
end

function TowerSpellConfigs:FromMp(mp)
	for _, v in ipairs(mp) do
		local levelConfigs = {}
		for _, lv in ipairs(v.lvs) do 
			local levelConfig = TowerSpellLevelConfig.new()
			levelConfig:FromMp(lv)
			table.insert(levelConfigs, levelConfig)
		end
		self.configs[v.gid] = levelConfigs 
	end
end

