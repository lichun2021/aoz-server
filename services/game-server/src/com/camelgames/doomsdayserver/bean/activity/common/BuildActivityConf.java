package com.camelgames.doomsdayserver.bean.activity.common;


import com.camelgames.GameEnum;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDataManager;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.schedule.DeleteActivityViewEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BuildActivityConf extends CommonActivityConf{

    public Map<Integer, List<BuildActivityTask>> taskConfs = Maps.newHashMap();
    public Map<Integer, BuildActivityTask> taskGidConfs = Maps.newHashMap();
    public Map<Integer, List<Reward>> taskPageRewards = Maps.newHashMap();
    public int minTaskPage;
    public int maxTaskPage;
    public Map<Integer, List<BuildActivityShop>> shopConfs = Maps.newHashMap();
    public Map<Integer, BuildActivityShop> shopGidConfs = Maps.newHashMap();
    private Map<Integer, List<Integer>> groupMap = new HashMap<>();
    private Map<Integer, Integer> serverGroupMap = new HashMap<>();
    private int groupId = -1;
    private List<RankRewardConf> personalRankRewards = Lists.newArrayList();
    private Map<Integer, List<Reward>> scoreRewards = Maps.newHashMap();
    private int personalRankMax;

    private String bannerShop; // 兑换商店banner
    private String bannerPurchasing; // 支付项banner
    private int rankLimit; // 排行榜上限

    private int ratio;

    @Override
    public void init() {
        parseTasks();
        parseTaskPageRewards();
        parseShops();
        parseGroup();
        parsePersonalRankRewards();
        parseBase();
        parseScoreRewards();
    }

    private void parseScoreRewards() {
        Element root = base.getXml().getRootElement().element("score_rewards");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int score = row.getInt("score");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("scoreReward"));
            scoreRewards.put(score, rewards);
        }
    }

    private void parseTasks() {
        Element root = base.getXml().getRootElement().element("tasks");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            BuildActivityTask task = new BuildActivityTask();
            task.setId(row.getInt("id"));
            task.setType(row.getInt("type"));
            task.setDetail(row.getString("detail"));
            task.setTarget(row.getInt("requirement"));
            task.setJump(row.getInt("jump"));
            task.setRewards(ConfUtil.parseRewardStr(row.getString("rewards")));
            task.setTaskPage(row.getInt("taskPage"));
            task.setTargetId(row.getInt("target_id", 0));
            List<BuildActivityTask> tasks = taskConfs.getOrDefault(task.getTaskPage(), Lists.newArrayList());
            tasks.add(task);
            taskConfs.put(task.getTaskPage(), tasks);
            taskGidConfs.put(task.getId(), task);
        }
        minTaskPage = taskConfs.keySet().stream().mapToInt(s -> s).min().getAsInt();
        maxTaskPage = taskConfs.keySet().stream().mapToInt(s -> s).max().getAsInt();
    }

    private void parseTaskPageRewards() {
        Element root = base.getXml().getRootElement().element("taskPage_rewards");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int taskPage = row.getInt("taskPage");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("page_rewards"));
            taskPageRewards.put(taskPage, rewards);
        }
    }

    private void parseShops() {
        Element root = base.getXml().getRootElement().element("shopBuy");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            BuildActivityShop shop = new BuildActivityShop();
            shop.setId(row.getInt("id"));
            shop.setWares(ConfUtil.parseRewardStr(row.getString("item")).get(0));
            shop.setLimit(row.getInt("limitBuy"));
            if (!row.getString("price").equals("0")) {
                shop.setCost(ConfUtil.parseRewardStr(row.getString("price")).get(0));
            }
            shop.setUnlockBuy(row.getInt("limitScore"));
            shop.setUnlockPage(row.getInt("pageShow"));
            shop.setNew(row.getInt("newItem", 0) == 1);
            List<BuildActivityShop> shops = shopConfs.getOrDefault(shop.getUnlockPage(), Lists.newArrayList());
            shops.add(shop);
            shopConfs.put(shop.getUnlockPage(), shops);
            shopGidConfs.put(shop.getId(), shop);
        }
    }

    private void parseGroup() {
        Element root = base.getXml().getRootElement().element("match_groups");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int groupId = row.getInt("group");
            for (String s : row.getString("server").split(",")) {
                int serverId = Integer.parseInt(s);
                serverGroupMap.put(serverId, groupId);
                if (serverId == ConstantConfig.server_id) {
                    this.groupId = groupId;
                }
            }
            groupMap.put(groupId, GameUtility.convertStringToList(row.getCellByName("server").getString(), Integer.class));
        }
    }

    private void parsePersonalRankRewards() {
        Element root = base.getXml().getRootElement().element("personal_rewards");
        if (root == null) return;
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getString("personalRankingInd");
            String[] inds = indStr.split(",");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("personalRankingReward"));
            RankRewardConf conf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), rewards);
            personalRankRewards.add(conf);
            if (conf.getEndIndex() >= this.personalRankMax) {
                this.personalRankMax = conf.getEndIndex();
            }
        }
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            bannerShop = row.getString("banner_shop");
            bannerPurchasing = row.getString("banner_buy");
            rankLimit = row.getInt("rank_min", 10);
            ratio = row.getInt("ratio", 10);
        }
    }

    public int getRatio() {
        return ratio;
    }

    public Map<Integer, List<BuildActivityTask>> getTaskConfs() {
        return taskConfs;
    }

    public Map<Integer, BuildActivityTask> getTaskGidConfs() {
        return taskGidConfs;
    }

    public Map<Integer, List<Reward>> getTaskPageRewards() {
        return taskPageRewards;
    }

    public Map<Integer, List<BuildActivityShop>> getShopConfs() {
        return shopConfs;
    }

    public Map<Integer, BuildActivityShop> getShopGidConfs() {
        return shopGidConfs;
    }

    public Map<Integer, List<Integer>> getGroupMap() {
        return groupMap;
    }

    public Map<Integer, Integer> getServerGroupMap() {
        return serverGroupMap;
    }

    public int getGroupId() {
        return groupId;
    }

    public Map<Integer, List<Reward>> getScoreRewards() {
        return scoreRewards;
    }

    public List<RankRewardConf> getPersonalRankRewards() {
        return personalRankRewards;
    }

    public int getPersonalRankMax() {
        return personalRankMax;
    }

    public String getBannerShop() {
        return bannerShop;
    }

    public String getBannerPurchasing() {
        return bannerPurchasing;
    }

    public int getRankLimit() {
        return rankLimit;
    }

    public static class BuildActivityTask {
        private int id;
        private int type;
        private String detail;
        private int target;
        private int jump;
        private List<Reward> rewards;
        private int taskPage;
        private int targetId;

        public BuildActivityTask() {

        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getDetail(GameLanguage lan) {
            return detail;
        }

        public void setDetail(String detail) {
            this.detail = detail;
        }

        public int getTarget() {
            return target;
        }

        public void setTarget(int target) {
            this.target = target;
        }

        public int getJump() {
            return jump;
        }

        public void setJump(int jump) {
            this.jump = jump;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public void setRewards(List<Reward> rewards) {
            this.rewards = rewards;
        }

        public int getTaskPage() {
            return taskPage;
        }

        public void setTaskPage(int taskPage) {
            this.taskPage = taskPage;
        }

        public int getTargetId() {
            return targetId;
        }

        public void setTargetId(int targetId) {
            this.targetId = targetId;
        }
    }

    public static class BuildActivityShop {
        private int id;
        private Reward wares;
        private int limit;
        private Reward cost;
        private int unlockBuy;
        private int unlockPage;
        private boolean isNew;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public Reward getWares() {
            return wares;
        }

        public void setWares(Reward wares) {
            this.wares = wares;
        }

        public int getLimit() {
            return limit;
        }

        public void setLimit(int limit) {
            this.limit = limit;
        }

        public Reward getCost() {
            return cost;
        }

        public void setCost(Reward cost) {
            this.cost = cost;
        }

        public int getUnlockBuy() {
            return unlockBuy;
        }

        public void setUnlockBuy(int unlockBuy) {
            this.unlockBuy = unlockBuy;
        }

        public int getUnlockPage() {
            return unlockPage;
        }

        public void setUnlockPage(int unlockPage) {
            this.unlockPage = unlockPage;
        }

        public boolean isNew() {
            return isNew;
        }

        public void setNew(boolean aNew) {
            isNew = aNew;
        }
    }

    public class RankRewardConf {
        int startIndex;
        int endIndex;
        List<Reward> rewards = Lists.newArrayList();

        public RankRewardConf() {

        }

        public RankRewardConf(int startInd, int endInd, List<Reward> rewards) {
            this.startIndex = startInd;
            this.endIndex = endInd;
            this.rewards = rewards;
        }

        public final ActivityRankReward toMessage() {
            ActivityRankReward message = new ActivityRankReward();
            message.startIndex = startIndex;
            message.endIndex = endIndex;
            message.rewards = rewards;
            return message;
        }

        public boolean isCurrentReward(int rank) {
            if (rank >= startIndex && rank <= endIndex) {
                return true;
            }
            return false;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getEndIndex() {
            return endIndex;
        }
    }

    public int getJoinCityLevel() {
        return 9;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu.getCityLevel() < getJoinCityLevel()) {
            return null;
        }
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        if (act == null) {
            return null;
        }
        BuildActivityConf conf = act.getActConf();
        if (conf == null) {
            return null;
        }
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(wu.getLanguage()))
                    && !StringUtils.isEmpty(this.base.getDesc(wu.getLanguage()))) {
                String desc = this.base.getDesc(wu.getLanguage());
                String title = this.base.getTitle(wu.getLanguage());
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = act.getStartTime() / Time.Second;
                item.endTime = act.getEndTime() / Time.Second;
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                item.banner = this.base.getBanner();
                ScheduleEventManager.instance
                        .submit(new DeleteActivityViewEvent(userId, act.getActId(), act.getEndTime()));
                return item;
            }
        }
        return null;
    }

    public int getMinTaskPage() {
        return minTaskPage;
    }

    public int getMaxTaskPage() {
        return maxTaskPage;
    }

    public static enum PageStatus implements GameEnum {
        close(0), // 未开启
        open(1), // 开启
        reward(2), // 任务全部完成等待领奖
        finish(3) // 已领取奖励
        ;

        private final int id;
        PageStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }
}
