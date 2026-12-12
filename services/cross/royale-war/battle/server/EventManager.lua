EventManager = {}

local eventsInProcessing = {}
local eventsQueue = {}
local waitToRegister = {}
local waitToUnregister = {}
local handlers = {}
local eventPool = {}


local function Allocate(type, ...)
	local data = {...}
	if #data == 0 then
		data = nil
	end
	
	local event
	local count = #eventPool
	if count > 0 then
		event = eventPool[count]
		table.remove(eventPool)
	else
		event = {}
	end
	
	event.type = type
	event.data = data
	return event
end

local function Recycle(event)
	-- Avoid memory leak
	event.data = nil
	table.insert(eventPool, event)
end

local function RegisterInternal(handler)
	local type = handler.type
	local eventHandler = handlers[type]
	if not eventHandler then
		eventHandler = EventHandler.new()
		handlers[type] = eventHandler
	end
	
	handler.handler = eventHandler:Add(handler.func, handler.obj)
end

local function GetHandler(type, func, obj)
	local eventHandler = handlers[type]
	if eventHandler then
		return eventHandler:GetHandler(func, obj)
	end
end

function EventManager:GetHandlers()
    return handlers
end

function EventManager:Send(type, ...)
	table.insert(eventsQueue, Allocate(type, ...))
end

function EventManager:Execute(type, ...)
	local event = Allocate(type, ...)
	self:Handle(event)
	Recycle(event)
end

local function SyncHandlers()
	if #waitToRegister > 0 then
		for _, handler in ipairs(waitToRegister) do
			RegisterInternal(handler)
		end
		
		waitToRegister = {}
	end
	
	if #waitToUnregister > 0 then
		for _, handler in ipairs(waitToUnregister) do
			if handler.handler then
				handler.handler:Destroy()
			end
		end
		
		waitToUnregister = {}
	end
end

function EventManager:Update()
	if #eventsQueue > 0 then
		eventsInProcessing = eventsQueue
		eventsQueue = {}
		
		for _, event in ipairs(eventsInProcessing) do
			SyncHandlers()
			
			self:Handle(event)
			Recycle(event)
		end
		
		-- Avoid memory leak
		eventsInProcessing = nil
	end
end

-- The handler returned is used as the pass-in value for unregister
function EventManager:Register(type, func, obj)
	for i, item in ipairs(waitToUnregister) do
		if item.type == type and item.func == func and item.obj == obj then
			table.remove(waitToUnregister, i)
			break
		end
	end

	for i, item in ipairs(waitToRegister) do
		if item.type == type and item.func == func and item.obj == obj then
			print 'dup register'
			return item
		end
	end
		
	local handler = GetHandler(type, func, obj)
	if handler then
		return handler
	end
			
	handler = {type = type, func = func, obj = obj, Destroy = function(handlerSelf)
		EventManager:Unregister(handlerSelf)
	end}
	
	table.insert(waitToRegister, handler)
	return handler
end

function EventManager:Unregister(handler)
	if not handler then
		return
	end
	
	for i, item in ipairs(waitToRegister) do
		if item == handler then
			table.remove(waitToRegister, i)
			return
		end
	end
	
	table.insert(waitToUnregister, handler)
end

function EventManager:Handle(event)
	local eventHandler = handlers[event.type]
	if eventHandler then
		if event.data then
			eventHandler:Handle(unpack(event.data))
		else
			eventHandler:Handle()
		end
	end
end

function EventManager:PrintEvents() 
	local handlers = EventManager:GetHandlers()
	for k, v in pairs(handlers) do
		log('EventManager : type = ' .. k .. ' have handlers :' .. #v)
	end
end 


return EventManager
