package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ArmySorter {
    int RefreshMargin = BattleHelper.FPS / 2;

    public Army army;
    public List<Warrior> popArray;
    public List<Warrior> hpArray;
    public int frameIndex;
    public boolean needSort = false;
    public int buffBanSkillCount;

    public Map<Integer, Double> row2Pop;

    public ArmySorter(Army army) {
        this.army = army;
        this.popArray = new ArrayList<>();
        this.hpArray = new ArrayList<>();
        this.frameIndex = 0;
        this.buffBanSkillCount = 0;
        this.row2Pop = new TreeMap<Integer, Double>() {
            {
                put(SoldierRow.Top.id(), 0d);
		        put(SoldierRow.Front.id(), 0d);
		        put(SoldierRow.Middle.id(), 0d);
		        put(SoldierRow.Back.id(), 0d);
		        put(SoldierRow.End.id(), 0d);
                put(SoldierRow.Tail.id(), 0d);
            }
        };
    }

    public void Update() {
        this.frameIndex = this.frameIndex + 1;
        if (this.frameIndex >= RefreshMargin) {
            this.Reset();
        }
    }

    public void Reset() {
        this.popArray = new ArrayList<>();
        this.hpArray = new ArrayList<>();
        this.needSort = true;
        this.frameIndex = 0;
        this.buffBanSkillCount = 0;
        this.row2Pop = new TreeMap<Integer, Double>() {
            {
                put(SoldierRow.Top.id(), 0d);
                put(SoldierRow.Front.id(), 0d);
                put(SoldierRow.Middle.id(), 0d);
                put(SoldierRow.Back.id(), 0d);
                put(SoldierRow.End.id(), 0d);
                put(SoldierRow.Tail.id(), 0d);
            }
        };
    }
    
    public void InsertWarrior(Warrior warrior) {
        //-- pop 人口多在前面
        boolean insert = false;
        for (int i = 0; i < this.popArray.size(); i++) { //Java下标从0开始
            if (warrior.population > this.popArray.get(i).population) {
                this.popArray.add(i, warrior);
                insert = true;
                break;
            }
        }

        if (!insert) {
            this.popArray.add(warrior);
        }

        this.row2Pop.put(warrior.battleRow, this.row2Pop.get(warrior.battleRow) + warrior.population);

        //--hp        血量少的在前面
        insert = false;
        for (int i = 0; i < this.hpArray.size(); i++) {//Java下表从0开始
            if (warrior.hp < this.hpArray.get(i).hp) {
                this.hpArray.add(i, warrior);
                insert = true;
                break;
            }
        }

        if (!insert) {
            this.hpArray.add(warrior);
        }

        if (warrior.buff_banSkill) {
            this.buffBanSkillCount = this.buffBanSkillCount + 1;
        }

    }

    /**
     * Java这边单独写的代码，能够兼容Lua到Java的下标变化，以及考虑下标越界直接返回null的情况
     * 
     * @param luaIndex
     * @return
     */
    public Warrior getPopArray(int luaIndex) {
        int javaIndex = luaIndex - 1;
        if (javaIndex >= 0 && javaIndex < popArray.size()) {
            return popArray.get(javaIndex);
        } else {
            return null;
        }
    }
}
