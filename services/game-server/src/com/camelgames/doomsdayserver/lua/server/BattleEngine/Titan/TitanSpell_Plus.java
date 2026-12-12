package com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.TitanSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell.TitanSpell_Default;

public class TitanSpell_Plus extends TitanSpell_Default {
    public int rangeTotalFrame;

    public TitanSpell_Plus(int gid, Warrior warrior) {
        super(gid, warrior);
    }

    public void AddBuff(Warrior warrior) {
        throw new RuntimeException("unsupport method!gid=" + this.gid);
    }

    public void RemoveBuff(Warrior warrior) {
        throw new RuntimeException("unsupport method!gid=" + this.gid);
    }

    public void Execute(Warrior warrior) {
        throw new RuntimeException("unsupport method!gid=" + this.gid);
    }

    public static class TitanSpell_EmpressAddBuff_Plus extends TitanSpell_Plus {
        public TitanSpell_EmpressAddBuff_Plus(int gid, Warrior warrior) {
            super(gid, warrior);
            this.ParseBuffConfig(this.levelConfigs.get(0).effects.get(0)); //Lua下标从1开始

            this.targetSpell = this.warrior.titanSpells.get(TitanSpellType.Empress_AddBuff.id());
            this.targetSpell.plusSpell = this;
        }

        @Override
        public void AddBuff(Warrior warrior) {
            warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
        }

        @Override
        public void RemoveBuff(Warrior warrior) {
            warrior.buffManager.RemoveBuffMix(this.buffGid);
        }
    }

    public static class TitanSpell_EmpressBlood_Plus extends TitanSpell_Plus {
        public TitanSpell_EmpressBlood_Plus(int gid, Warrior warrior) {
            super(gid, warrior);
            this.ParseBuffConfig(this.levelConfigs.get(0).effects.get(0)); //Lua下标从1开始

            this.targetSpell = this.warrior.titanSpells.get(TitanSpellType.Empress_Blood.id());
            this.targetSpell.plusSpell = this;
        }

        @Override
        public void Execute(Warrior warrior) {
            warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
        }
    }

    public static class TitanSpell_BisonLaser_Plus extends TitanSpell_Plus {
        public TitanSpell_BisonLaser_Plus(int gid, Warrior warrior) {
            super(gid,warrior);
            this.ParseBuffConfig(this.levelConfigs.get(0).effects.get(0)); //Lua下标从1开始

            this.targetSpell = this.warrior.titanSpells.get(TitanSpellType.Bison_Laser.id());
            this.targetSpell.plusSpell = this;
        }

        @Override
        public void Execute(Warrior target) {
            target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
        }
    }

    public static class TitanSpell_BisonCharge_Plus extends TitanSpell_Plus {

        public TitanSpell_BisonCharge_Plus(int gid, Warrior warrior) {
            super(gid, warrior);
            this.rangeTotalFrame = 0;
        }

        @Override
        public void RefreshByTitanCount() {
            int playerCount = 0;
            for (int level: this.player2Levels.values()) {
                //self.rangeTotalFrame = self.rangeTotalFrame + self.levelConfigs[level].effects[2] * BattleHelper.FPS
                rangeTotalFrame = rangeTotalFrame + this.levelConfigs.get(level).effects.get(1) * BattleHelper.FPS; //Lua下标从1开始
                playerCount = playerCount + 1;
            }

            this.rangeTotalFrame = Math.floorDiv(this.rangeTotalFrame, playerCount);
        }
    }
}
