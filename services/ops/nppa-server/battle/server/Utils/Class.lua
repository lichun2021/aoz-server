local _class={}
function class(super)
	local classType = {}
	classType.new = function (...)
		local o = {}
		setmetatable(o, classType)

		if o.ctor then
			o:ctor(...)
		end
		
		return o
	end
	
	if super then
		setmetatable(classType, super)
	end
	
	classType.__index = classType
	return classType
end
