require "battle/server/Utils/Class"

List = class()

function List:ctor()
	self.m_list = {}
end

function List:AddFront(value)
	self:Insert(1, value)
end

function List:Add(value)
	table.insert(self.m_list, value)
end

function List:Remove(value) 
	local index = self:IndexOf(value)
	if index then 
		table.remove(self.m_list, index)
	end
	
end

function List:RemoveAt(index)
	return table.remove(self.m_list, index)
end

function List:Clear()
	self.m_list = {}
end

function List:Contains(value)
	return self:IndexOf(value) and true or false
end

function List:IndexOf(value)
	for i= 1, #self.m_list do
		if self.m_list[i] == value then
			return i
		end
	end
	return nil
end

function List:Get(index)
	return self.m_list[index]
end 

function List:Insert(index, value)
	table.insert(self.m_list, index, value)
end

function List:Sort(func)
	table.sort(self.m_list,func)
end

function List:PopFront()
	return self:RemoveAt(1)
end

function List:PopBack()
	return self:RemoveAt(#self.m_list)
end

function List:Count()
	return #self.m_list
end
