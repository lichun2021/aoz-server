require 'battle/server/BattleEngine/BattleGlobal'

local class = class()

function class:ctor()
	self:Reset()
end

function class:Random(rate)
	self.result = math.fmod(self.a * self.result + self.b, self.max)
	return self.result / self.max <= rate
end


function class:RandomInt(count)
	self.result = math.fmod(self.a * self.result + self.b, self.max)
	return math.floor(count * self.result / self.max + 1)
end

function class:Reset(seed)
	self.result = seed or 5000
	
	self.a = 9
	self.b = 7
	self.max = 100000
end

function class:SpellRandom(rate, spell)
	if spell then
		spell.random_attackCount = spell.random_attackCount + 1		--�ۼƹ�������
		spell.random_rateExecuteCount = math.floor(spell.random_attackCount * rate)		--���۴�������
		if spell.random_rateExecuteCount == spell.random_totalExecuteCount then		--�����ܸ����ж��Ƿ񴥷�
			if self:Random(rate) then
				spell.random_totalExecuteCount = spell.random_totalExecuteCount + 1
				return true
			end
		elseif spell.random_rateExecuteCount > spell.random_totalExecuteCount then	--�ض�����
			spell.random_totalExecuteCount = spell.random_totalExecuteCount + 1--���۴�������
			return true
		else	--�ض�������
			return false
		end
	end
	return false
end

return class 
