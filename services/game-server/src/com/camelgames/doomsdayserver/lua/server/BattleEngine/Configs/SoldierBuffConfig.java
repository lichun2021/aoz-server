package com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs;

import com.camelgames.doomsdayserver.configs.SpellBuffConf;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;

import java.util.*;

public strictfp class SoldierBuffConfig {

    public strictfp static class SoldierBuff {
        public int gid;
        public int effectid;
        public int multiCount;
        public double effectValue;
        public double effectValuePvE;
        public double effectValueShow;
        public double lastFrame;
        public double lastFramePvE;
        public double timePve;

        public List<Integer> effectIdArray;
        public Map<Integer, double []> effectValueArray;
        public TreeMap<Integer, List<Double>> effectValuePvEArray;
        public TreeMap<Integer, List<Double>> effectValueShowArray;

        public void FromMp(SpellBuffConf mp) {
            this.gid = mp.getGid();

            this.effectIdArray = new ArrayList<Integer>();
            this.effectValueArray = new HashMap<>();
            this.effectValuePvEArray = new TreeMap<>();
            this.effectValueShowArray = new TreeMap<>();
            
            this.effectIdArray.addAll(mp.getEffectIdList());
            
            int gidCount = this.effectIdArray.size();
            
            
            int levelCount = mp.getEffectValueList().size() / gidCount;
            for (int i = 0; i < gidCount; ++i) { //Lua下标从1开始
                int gid = this.effectIdArray.get(i);
                this.effectValueArray.put(gid, new double[levelCount]);
                this.effectValuePvEArray.put(gid, new ArrayList<>());
                this.effectValueShowArray.put(gid, new ArrayList<>());
            
                for (int j = 0; j < levelCount; ++j) { //Lua下标从1开始
                    int index = i * levelCount + j; //Lua下标从1开始，导致Java算法和Lua有一些差别
                    this.effectValueArray.get(gid)[j]= (mp.getEffectValuePvPList().get(index) / 1000d);
                    this.effectValuePvEArray.get(gid).add(mp.getEffectValuePveList().get(index) / 1000d);                    
                    this.effectValueShowArray.get(gid).add(mp.getEffectValueList().get(index) / 1000d);
                }
            }
            
            this.effectid = this.effectIdArray.get(0);// --first buff gid, lua下标从1开始
            this.effectValue = this.effectValueArray.get(this.effectid)[0]; //Lua下标从1开始
            this.effectValuePvE = this.effectValuePvEArray.get(this.effectid).get(0); //Lua下标从1开始
            this.effectValueShow = this.effectValueShowArray.get(this.effectid).get(0); //Lua下标从1开始
            
            this.multiCount = mp.getMultiCount();
            
            this.lastFrame = Math.floor(((double) mp.getTime()) * BattleHelper.FPS);
            this.lastFramePvE = Math.floor(((double) mp.getTimePve()) * BattleHelper.FPS);
            this.timePve = mp.getTimePve();
        }

        public double GetEffectValue(boolean IsPvp) {
            return IsPvp ? this.effectValue : this.effectValuePvE;
        }

        public double GetEffectValueShow(boolean isPvp) {
            return isPvp ? this.effectValueShow : this.effectValuePvE;
        }

        public double GetLastFrame(boolean IsPvp) {
            return IsPvp ? this.lastFrame : this.lastFramePvE;
        }
    }

    public TreeMap<Integer, SoldierBuff> buffs = new TreeMap<>();
    public void FromMp(List<SpellBuffConf> mp) {
        for (SpellBuffConf v : mp) {
            SoldierBuff buff = new SoldierBuff();
            buff.FromMp(v);
            buffs.put(buff.gid, buff);
        }
    }

    public SoldierBuff GetBuffById(int gid) {
        return buffs.get(gid);
    }
}
