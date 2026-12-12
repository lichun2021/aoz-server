package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroLotteryItem;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class HeroLotteryActivityConf extends CommonActivityConf {

    private static final String idx_base_image = "base_image";
    private static final String idx_base_item = "random_item";
    private static final String idx_base_times_rewards = "times_rewards";

    private int openLevel;
    private int gid;
    private int showIcon;
    private List<Integer> dailyFreeTimes;
    private int weight1Times;
    private int heroGid;
    private List<ItemConf> itemConfs;
    private RandomElementFactory<Integer> pool0;
    private RandomElementFactory<Integer> pool1;
    private Map<Integer, List<Reward>> box;

    @Override
    public void init() {
        parseConf();
        parseItem();
        parseTimesRewards();
    }

    private void parseTimesRewards() {
        Map<Integer, List<Reward>> boxMap = Maps.newTreeMap();
        elements(idx_base_times_rewards).forEach(e -> {
            Row row = new Row(e);
            boxMap.put(row.getInt("times"), ConfUtil.parseRewardStr(row.getString("rewards")));
        });
        this.box = boxMap;
    }

    private void parseItem() {
        List<ItemConf> itemConfList = Lists.newArrayList();
        RandomElementFactory<Integer> pool0 = new RandomElementFactory<>();
        RandomElementFactory<Integer> pool1 = new RandomElementFactory<>();
        elements(idx_base_item).forEach(e -> {
            ItemConf itemConf = new ItemConf(new Row(e));
            itemConfList.add(itemConf);
            pool0.add(itemConf.getGid(), itemConf.getWeight());
            pool1.add(itemConf.getGid(), itemConf.getWeight1());
        });
        this.itemConfs = itemConfList;
        this.pool0 = pool0;
        this.pool1 = pool1;
    }

    private void parseConf() {
        elements(idx_base_image).forEach(e -> {
            Row row = new Row(e);
            this.openLevel = row.getInt("openLevel");
            this.gid = row.getInt("cost");
            this.showIcon = row.getInt("showIcon", 0);
            this.dailyFreeTimes = GameUtility.convertStringToList(row.getString("dailyFree"), Integer.TYPE);
            this.weight1Times = row.getInt("weight1Times");
            this.heroGid = row.getInt("rewardOfficer");
        });
    }

    public boolean isLevelValid(long id) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(id);
        return user.getCityLevel() + 1 >= openLevel;
    }

    public int getOpenLevel() {
        return openLevel;
    }

    public int getGid() {
        return gid;
    }

    public int getShowIcon() {
        return showIcon;
    }

    public List<Integer> getDailyFreeTimes() {
        return dailyFreeTimes;
    }

    /** @param day 从1开始 */
    public Integer getDailyFreeTimes(int day) {
        return dailyFreeTimes.get(Math.min(day - 1, this.dailyFreeTimes.size() - 1));
    }

    public int getWeight1Times() {
        return weight1Times;
    }

    public int getHeroGid() {
        return heroGid;
    }

    public List<ItemConf> getItemConfs() {
        return itemConfs;
    }

    public ItemConf getItemConf(int id) {
        return getItemConfs().stream().filter(item -> item.getGid() == id).findFirst().orElse(null);
    }

    public RandomElementFactory<Integer> getPool0() {
        return pool0;
    }

    public RandomElementFactory<Integer> getPool1() {
        return pool1;
    }

    public Map<Integer, List<Reward>> getBox() {
        return box;
    }

    public static class ItemConf {
        private final int gid;
        private final int place;
        private final int quality;
        private final String icon;
        private final Reward reward;
        private final int weight;
        private final int weight1;

        public ItemConf(Row row) {
            this.gid = row.getInt("gid");
            this.place = row.getInt("place");
            this.quality = row.getInt("placeQuality", 0);
            this.icon = row.getString("placeIcon", "");
            this.reward = ConfUtil.parseRewardStr(row.getString("rewards")).get(0);
            this.weight = row.getInt("weight");
            this.weight1 = row.getInt("weight1");
        }

        public ViewHeroLotteryItem toView() {
            ViewHeroLotteryItem view = new ViewHeroLotteryItem();
            view.id = this.gid;
            view.place = this.place;
            view.quality = this.quality;
            view.icon = this.icon;
            view.reward = this.reward;
            return view;
        }

        public int getGid() {
            return gid;
        }

        public int getPlace() {
            return place;
        }

        public int getQuality() {
            return quality;
        }

        public String getIcon() {
            return icon;
        }

        public Reward getReward() {
            return reward;
        }

        public int getWeight() {
            return weight;
        }

        public int getWeight1() {
            return weight1;
        }
    }
}
