require 'battle/server/Global'
require 'battle/server/BattleEngine/Client/WeaponAction'

WeaponActionPool = class()

function WeaponActionPool:ctor()
	self.weaponPool = List.new()
end

function WeaponActionPool:Allocate()
	if self.weaponPool:Count() == 0 then 
		return WeaponAction.new()
	else
		return self.weaponPool:PopFront()
	end 		
end

function WeaponActionPool:Recycle(weaponAction)
	self.weaponPool:Add(weaponAction)		
end

function WeaponActionPool:Clear()
	self.weaponPool:Clear()
end
