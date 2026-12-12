package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingNodeType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.base.Strings;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class TrailRandomGrowConf extends MessageBase {
    int id;
    Map<Integer, Integer> randomGroupProb = new HashMap<>();
    Map<EmergencyTrainingNodeType, Map<Integer, Integer>> randomProb = new HashMap<>();

    public void init(Row row) {
        id = row.getInt("id");
        randomGroupProb = GameUtility.convertStringToIntMap(row.getString("randomGroup"));
        for (int idx : randomGroupProb.keySet()) {
            EmergencyTrainingNodeType type = IdEnum.get(EmergencyTrainingNodeType.class, idx);
            String probStr = row.getString("random" + idx);
            if (Strings.isNullOrEmpty(probStr)) {
                throw new RuntimeException("trail_randomGroup error, random group " + idx + " random is null or empty!");
            }
            randomProb.put(type, GameUtility.convertStringToIntMap(probStr));
        }
    }

    public void checkValid() {
        for (Entry<EmergencyTrainingNodeType, Map<Integer, Integer>> entry : randomProb.entrySet()) {
            EmergencyTrainingNodeType type = entry.getKey();
            Map<Integer, ?> conf = null;
            switch (type) {
                case BUFF:
                    conf = ConfigManager.getInstance().getTrailBuffConfMap();
                    break;
                case ENLARGE_TROOP:
                    conf = ConfigManager.getInstance().getTrailSoldierConfMap();
                    break;
                case HOSPITAL:
                    conf = ConfigManager.getInstance().getTrailHospitalConfMap();
                    break;
            }
            if (conf == null) {
                throw new RuntimeException("trail_randomGroup error, random group " + type.id());
            }
            for (int gid : entry.getValue().keySet()) {
                if (!conf.containsKey(gid)) {
                    throw new RuntimeException("trail_randomGroup error, random group " + type.id() + " doesn't contains gid " + gid);
                }
            }
        }
    }

    public int getId() {
        return id;
    }

    public Map<Integer, Integer> getRandomGroupProb() {
        return randomGroupProb;
    }

    public Map<EmergencyTrainingNodeType, Map<Integer, Integer>> getRandomProb() {
        return randomProb;
    }

    public List<Integer> randomTypeAndGid(boolean excludeHospital) {
        List<Integer> ret = new ArrayList<>();
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (Entry<Integer, Integer> entry : randomGroupProb.entrySet()) {
            if (entry.getKey() == EmergencyTrainingNodeType.HOSPITAL.id() && excludeHospital) {
                continue;
            }
            fac.add(entry.getKey(), entry.getValue());
        }
        EmergencyTrainingNodeType type = IdEnum.get(EmergencyTrainingNodeType.class, fac.get());
        ret.add(type.id());
        fac = new RandomElementFactory<>();
        for (Entry<Integer, Integer> entry : randomProb.get(type).entrySet()) {
            fac.add(entry.getKey(), entry.getValue());
        }
        ret.add(fac.get());
        return ret;
    }
}
