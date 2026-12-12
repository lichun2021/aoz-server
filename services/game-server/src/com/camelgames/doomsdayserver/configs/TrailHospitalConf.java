package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class TrailHospitalConf extends MessageBase {
    int id;
    Map<Integer, Integer> cureProb = new HashMap<>();

    public void init(Row row) {
        id = row.getInt("id");
        cureProb = GameUtility.convertStringToIntMap(row.getString("value"));
    }

    public int getId() {
        return id;
    }

    public Map<Integer, Integer> getCureProb() {
        return cureProb;
    }

    public double getRandomCurePercent() {
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (Entry<Integer, Integer> entry : cureProb.entrySet()) {
            fac.add(entry.getKey(), entry.getValue());
        }
        int prob = fac.get();
        return prob / 1000d;
    }
}
