package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;

public class CityMineExtraActivityConf  extends CommonActivityConf {

    protected Map<Integer, RewardObj> probValues = new HashMap<Integer, RewardObj>();

    public void init() {
        Element root = base.getXml().getRootElement().element("task");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            RewardObj obj = new RewardObj(row);
            probValues.put(obj.castleLevel, obj);
        }
    }

   public boolean isValidResource(int resourceGid) {
        if (resourceGid == GlobalType.food.getId() || resourceGid == GlobalType.rareEarth.getId() || resourceGid == GlobalType.iron.getId()
                || resourceGid == GlobalType.oil.getId()) {
            return true;
        }
        return false;
    }

    public List<Reward> getRewards(int castleLevel, int buildingGid, int time) {
        List<Reward> result = new ArrayList<Reward>();
        if (this.probValues.containsKey(castleLevel)) {
            RewardObj obj = this.probValues.get(castleLevel);
            int count = time / obj.time;
            if (count > 0) {
                for (Reward reward : obj.rewards) {
                    result.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount() * count));
                }
            }

        }

        return result;
    }

    private class RewardObj {
        public int castleLevel;
        public int time;
        public List<Reward> rewards;

        public RewardObj(Row row) {
            castleLevel = ConfUtil.getDataLevel(row.getCellByName("castle_lv").getInt());
            time = row.getCellByName("time_extra").getInt() * ConstantConfig.seconds_per_hour;
            rewards = ConfUtil.parseRewardStr(row.getCellByName("reward_extra").getString());
        }

    }

}
