package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public class InCityWarActivityWaveConf {
    int level;
    int time;
    int hpRate;
    
    List<WaveMonsterConf> monsterConfs;
    public static class WaveMonsterConf {
        int count;
        List<Integer> areas;
        RandomElementFactory<Reward> monsterRandomFactory;

        public int getRandomArea() {
            int areaIndex = areas.size() > 1 ? (int) (Math.random() * areas.size()) : 0;
            return areaIndex < areas.size() ? areas.get(areaIndex) : areas.get(areaIndex - 1);
        }
    }

    public InCityWarActivityWaveConf() {

    }

    public InCityWarActivityWaveConf(Row row) {
        level = row.getInt("lv");
        time = row.getInt("time");
        hpRate = (int)(row.getFloat("rate") * ConstantConfig.base_percent_value);
        monsterConfs = Lists.newArrayList();

        for (int index = 1;; index++) {
            int monsterCount = row.getInt("monstersNum" + index, -1);
            if (monsterCount == -1) {
                break;
            }
            if (monsterCount > 0) {
                WaveMonsterConf conf = new WaveMonsterConf();
                conf.count = monsterCount;
                conf.areas = GameUtility.splitAsIntegerList(row.getString("area" + index), ",");
                RandomElementFactory<Reward> factory = new RandomElementFactory<>();
                List<Integer> monsterData = GameUtility.splitAsIntegerList(row.getString("monsters" + index), ",");
                for (int i = 0; i < monsterData.size(); i += 3) {
                    Reward r = new Reward(monsterData.get(i), monsterData.get(i + 1));
                    factory.add(r, monsterData.get(i + 2));
                }
                conf.monsterRandomFactory = factory;
                monsterConfs.add(conf);
            }
        }
    }

    public void addMonsterData(List<Integer> data) {
        data.add(-10000);
        data.add(this.time);
        data.add(this.hpRate);
        for (WaveMonsterConf conf: monsterConfs) {
            for (int i = 0; i < conf.count; ++i) {
                int areaIndex = conf.areas.size() > 1 ? (int)(Math.random() * conf.areas.size()) : 0;
                if (areaIndex >= conf.areas.size()) {
                    areaIndex = conf.areas.size() - 1;
                }
                int area = conf.getRandomArea();
                Reward r = conf.monsterRandomFactory.get();

                data.add(r.getId());
                data.add(r.getCount());
                data.add(area);
            }
        }
    }

    public int getLevel() {
        return level;
    }

}
