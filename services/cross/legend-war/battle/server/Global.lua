require "battle/server/Utils/Class"
require "battle/server/Utils/List"
require "battle/server/EventHandler"
require "battle/server/Utils/GlobalType"
require "battle/server/Utils/RandomHelper"

local function print_table_(lua_table, indent, strs)
	for k, v in pairs(lua_table) do
		if v == lua_table then
			table.insert(strs, "------------------ break circle reference. " .. k .. '\n')
		else
			if type(k) == "string" then
				k = string.format("%q", k)
			end
			local szSuffix = ""
			isTable = type(v) == "table" --and k ~= "__index" -- __index should not considered as table. Otherwise the stack will overflow
			if isTable  then
				szSuffix = "{"
			end
			local szPrefix = string.rep("    ", indent)
			local formatting = szPrefix.."["..k.."]".." = "..szSuffix
			if isTable then
				table.insert(strs, formatting .. '\n')
				print_table_(v, indent + 1, strs)
				table.insert(strs, szPrefix.."},\n")
			else
				local szValue = ""
				if type(v) == "string" then
					szValue = string.format("%q", v)
				else
					szValue = tostring(v)
				end
				table.insert(strs, formatting..szValue..",\n")
			end
		end
	end
end
math.round = function(num)
	return math.floor(num + 0.5)
end
function print_table (lua_table, indent)
	indent = indent or 0
	local strs = {}
	print_table_(lua_table, indent, strs)
	print(table.concat(strs))
end

function CopyTable(st)
    local tab = {}
    for k, v in pairs(st or {}) do
        if type(v) ~= "table" then
            tab[k] = v
        else
            tab[k] = CopyTable(v)
        end
    end
    return tab
end 


table.reverse = function(t)
	local t2 = {}
	local count = #t
	for i = 1, count do
		t2[count - i + 1] = t[i]
	end
	
	return t2
end

--list table
table.indexOf = function (list, value)
	for i =1 ,#list do 
		if list[i] == value then 
			return i
		end
	end
	return -1
end 


table.removeItem = function (list, value)
	local index = table.indexOf(list, value)
	if index ~= -1 then 
		return table.remove(list, index)
	end
end

table.popBack = function(list) 
	return table.remove(list, #list)
end

table.addFront = function(list, value) 
	return table.insert(list, 1, value)
end 
