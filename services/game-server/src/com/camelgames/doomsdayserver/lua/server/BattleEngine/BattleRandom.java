package com.camelgames.doomsdayserver.lua.server.BattleEngine;

public strictfp class BattleRandom {
    public long result;
    public long a;
    public long b;
    public long max;
    public BattleManager battleManager = null;
    public BattleRandom() {
        this.Reset(null);
    }

    public boolean Random(double rate) {
        this.result = Math.floorMod(this.a * this.result + this.b, this.max);
        return ((double) this.result) / this.max <= rate;
    }

    public int RandomInt(int count) {
        this.result = Math.floorMod(this.a * this.result + this.b, this.max);
        return (int) Math.floor(((double) count) * ((double) this.result) / this.max + 1d);
    }

    public void Reset(Integer seed) {
        this.result = seed != null ? seed.longValue() : 5000;
        this.a = 9;
        this.b = 7;
        this.max = 100000;
    }

    public boolean SpellRandom(double rate, ArmyMiscSpell spell) {
        if (spell!= null) {
            spell.random_attackCount = spell.random_attackCount + 1;//--累计攻击次数
            spell.random_rateExecuteCount = (int) Math.floor(spell.random_attackCount * rate);// --理论触发次数
            if (spell.random_rateExecuteCount == spell.random_totalExecuteCount) {//--按技能概率判断是否触发
                if (this.Random(rate)) {
                    spell.random_totalExecuteCount = spell.random_totalExecuteCount + 1;
                    return true;
                }
            } else if (spell.random_rateExecuteCount > spell.random_totalExecuteCount) {// --必定触发
                spell.random_totalExecuteCount = spell.random_totalExecuteCount + 1; //--理论触发次数
                return true;
            } else {//--必定不触发
                return false;
            }
        }
        return false;
    }
}
