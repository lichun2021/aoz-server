package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class EquipConf extends MessageBase {

    int gid;
    int pos;
    List<EquipLevelConf> levelConfs = Lists.newArrayList();

    public static class EquipLevelConf extends MessageBase {

        int rank;
        int minLvl;
        List<Integer> effects = Lists.newArrayList();
        int fightPower;
        List<Integer> peripheralType = Lists.newArrayList();

        public EquipLevelConf() {

        }

        public EquipLevelConf(Row row) {
            this.rank = ConfUtil.getDataLevel(row.getCellByName("rank").getInt());
            this.minLvl = ConfUtil.getDataLevel(row.getCellByName("Lvl").getInt());
            for (int i = 1; i <= 6; i++) {
                List<Integer> effList = GameUtility.convertStringToList(row.getCellByName("eff" + i).getString(), Integer.class);
                if (effList.size() > 0 && effList.get(0) != 0)
                    this.effects.addAll(effList);
            }
            this.fightPower = row.getCellByName("fightPower").getInt(0);
            this.peripheralType = GameUtility.convertStringToList(row.getCellByName("peripheral_type").getString(),Integer.class);
        }

        @MessageField(name = "rank")
        public int getRank() {
            return rank;
        }

        @MessageField(name = "Lvl")
        public int getMinLvl() {
            return minLvl;
        }

        @MessageField(name = "effs")
        public List<Integer> getEffects() {
            return effects;
        }

        @MessageField(name = "p")
        public int getFightPower() {
            return fightPower;
        }
        
        @MessageField(name = "pt")
        public List<Integer> getPeripheralType(){
            return peripheralType;
        }

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.pos = row.getCellByName("pos").getInt();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "pos")
    public int getPos() {
        return pos;
    }

    @MessageField(name = "lvls")
    public List<EquipLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public void addEquipLevelConf(Row row) {
        EquipLevelConf lvlConf = new EquipLevelConf(row);
        this.levelConfs.add(lvlConf);
    }

    public EquipLevelConf getEquipLevelConf(int level) {
        for (EquipLevelConf conf : this.levelConfs) {
            if (conf.getRank() == level)
                return conf;
        }
        return null;
    }

    public int getMinLevel() {
        for (EquipLevelConf conf : this.levelConfs)
            return conf.getMinLvl();
        return 0;
    }

}
