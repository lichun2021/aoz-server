package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;

import java.util.Map;
import java.util.Set;

public class TrailRandomEventConf extends MessageBase {

    private final int BASE_PROB = 100000;
    private int groupId;
    private RandomElementFactory<Boolean> randomEvent;
    private Map<Integer, Integer> valMap;
    // 保底
    private boolean isMin;

    public void init(Row row) {
        this.groupId = row.getInt("id");
        int prob = row.getInt("probability");
        prob = Math.min(BASE_PROB, prob);
        randomEvent = new RandomElementFactory();
        randomEvent.add(true, prob);
        randomEvent.add(false, BASE_PROB - prob);
        this.valMap = GameUtility.convertStringToIntMap(row.getString("value"));
        this.isMin = row.getInt("mini") > 0;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getEventId(Set<Integer> stageMiniSet, int stageId) {
        if (this.isRandom()) {
            RandomElementFactory<Integer> randomSubEvent = new RandomElementFactory<>();
            for (Map.Entry<Integer, Integer> v : this.getValMapCopy().entrySet()) {
                if (GameEnums.EmergencyTrainingEventType.HERO_SKILL.id() == v.getKey() && stageMiniSet.contains(stageId)) {
                    continue;
                }
                randomSubEvent.add(v.getKey(), v.getValue());
            }
            if (randomSubEvent.isEmpty()) {
                return 0;
            }
            return randomSubEvent.get();
        }
        return -1;
    }

    public int getEventId() {
        if (this.isRandom()) {
            RandomElementFactory<Integer> randomSubEvent = new RandomElementFactory<>();
            for (Map.Entry<Integer, Integer> v : this.valMap.entrySet()) {
                randomSubEvent.add(v.getKey(), v.getValue());
            }
            return randomSubEvent.get();
        }
        return -2;
    }

    public boolean isRandom() {
        return randomEvent.get();
    }

    public Map<Integer, Integer> getValMapCopy() {
        return Maps.newHashMap(this.valMap);
    }

    public boolean isMin() {
        return isMin;
    }
}
