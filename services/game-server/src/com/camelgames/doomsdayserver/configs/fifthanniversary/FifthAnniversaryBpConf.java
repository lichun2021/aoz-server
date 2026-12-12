package com.camelgames.doomsdayserver.configs.fifthanniversary;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.dom4j.Element;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class FifthAnniversaryBpConf extends CommonActivityConf {

    private Map<Integer, SubRewardConf> rewardConfMap = Maps.newHashMap();
    private List<Reward> showRewards;

    private List<Integer> showRewardGidOrder;

    private int signCost;

    private int unlockLevel;

    private int maxRewardDay;

    @Override
    public void init() {
        parseBaseConf();
        parseSubRewardConf();
    }

    private void parseBaseConf() {
        elements("base_image").forEach(e -> {
            Row row = new Row(e);
            this.showRewardGidOrder = GameUtility.convertStringToList(row.getCellByName("show_reward_gid_order").getString(), Integer.TYPE);
            this.signCost = row.getInt("signcost");
            this.unlockLevel = ConfUtil.getDataLevel(row.getInt("citylevel"));
        });
    }

    private void parseSubRewardConf() {
        int maxRewardDay = 0;
        for (Element dailyReward : elements("daily_reward")) {
            SubRewardConf rewardConf = new SubRewardConf(new Row(dailyReward));
            rewardConfMap.put(rewardConf.getDay(), rewardConf);
            if (rewardConf.getDay() >= maxRewardDay) {
                maxRewardDay = rewardConf.getDay();
            }
        }
        this.maxRewardDay = maxRewardDay;
        List<Reward> showRewardList = rewardConfMap.entrySet().stream().flatMap(conf -> {
            List<Reward> allReward = Lists.newArrayList();
            allReward.addAll(conf.getValue().getCostReward());
            return allReward.stream();
        }).collect(Collectors.toList());
        showRewardList = RewardUtil.combine(showRewardList);
        TreeMap<Integer, List<Reward>> showRewardMap = Maps.newTreeMap();
        showRewardList.forEach(r -> {
            int index = showRewardGidOrder.indexOf(r.getId());
            if (index < 0) {
                index = r.getId();
            }
            showRewardMap.computeIfAbsent(index, v -> Lists.newArrayList()).add(r);
        });
        List<Reward> showReward = Lists.newArrayList();
        for (Map.Entry<Integer, List<Reward>> r : showRewardMap.entrySet()) {
            List<Reward> rewards = r.getValue();
            if (rewards.size() > 1) {
                rewards = r.getValue().stream().sorted(Comparator.comparingInt(Reward::getLevel).reversed()).collect(Collectors.toList());
            }
            showReward.addAll(rewards);
        }
        this.showRewards = showReward;
    }

    public class SubRewardConf {
        private int day;
        private List<Reward> freeReward;
        private List<Reward> costReward;

        public SubRewardConf(Row row) {
            this.day = row.getInt("id");
            this.freeReward = ConfUtil.parseRewardStr(row.getString("freereward"));
            this.costReward = ConfUtil.parseRewardStr(row.getString("paidreward"));
        }

        public int getDay() {
            return day;
        }

        public List<Reward> getFreeReward() {
            return freeReward;
        }

        public List<Reward> getCostReward() {
            return costReward;
        }
    }

    public int getSignCost() {
        return signCost;
    }

    public int getUnlockLevel() {
        return unlockLevel;
    }

    public Map<Integer, SubRewardConf> getRewardConfMap() {
        return rewardConfMap;
    }

    public List<Reward> getShowRewards() {
        return showRewards;
    }

    public int getMaxRewardDay() {
        return maxRewardDay;
    }
}
