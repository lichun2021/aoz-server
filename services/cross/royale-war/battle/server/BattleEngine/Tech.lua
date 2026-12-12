require 'battle/server/Global'

local class = class()

BattleTechType = {
	Attack = 1,
	Defence = 2,
	Hp = 3,
}

function class:ctor()
	self.datas = {}
end

--WTYPE, { techType, data, techType, data, techType, data, techType, data, techType, data}
--WTYPE, { techType, data, techType, data, techType, data, techType, data, techType, data}
--WTYPE, { techType, data, techType, data, techType, data, techType, data, techType, data}

function class:Affect(warrior)
	if self.datas then 
		local wtype = warrior.wtype
		if self.datas[wtype] then 
			local techArray = self.datas[wtype]
			for i = 1, #techArray, 2 do
				local techType = techArray[i]
				local techData = techArray[i+1]
				if techType == BattleTechType.Attack then 
					warrior.attackScale = warrior.attackScale + techData
					
				elseif techType == BattleTechType.Defence then 
					warrior.defenceScale = warrior.defenceScale + techData
					
				elseif techType == BattleTechType.Hp then 
					warrior.hpScale = warrior.hpScale + techData
				end 
			end
		end
	end 
end


function class:SetSnap(snap)
    self.datas = snap
end

function class:GetSnap()
	return self.datas
end

return class
