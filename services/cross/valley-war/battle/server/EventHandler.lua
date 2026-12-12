
local Handler = class()
function Handler:ctor(func, obj, owner)
	self.Handle = function (...)
		if obj then
			obj[func](obj, ...)
		else
			func(...)
		end
	end
	
	self.owner = owner
end

function Handler:Destroy()
	self.owner:Remove(self)
end


EventHandler = class()
function EventHandler:ctor()
	self.handlers = {}
end

function EventHandler:Add(func, obj)
	local handler = Handler.new(func, obj, self)
	table.insert(self.handlers, handler)
	
	return handler
end

function EventHandler:Remove(handler)
	if not handler then
		return
	end
	
	local handlers = self.handlers
	if #handlers > 0 then
		for i, item in ipairs(handlers) do
			if item == handler then
				table.remove(handlers, i)
				break
			end
		end
	end
end

function EventHandler:Clear()
	if #self.handlers > 0 then
		self.handlers = {}
	end
end

function EventHandler:Handle(...)
	local handlers = self.handlers
	if #handlers > 0 then
		for _, handler in ipairs(handlers) do
			handler.Handle(...)
		end
	end
end

return EventHandler