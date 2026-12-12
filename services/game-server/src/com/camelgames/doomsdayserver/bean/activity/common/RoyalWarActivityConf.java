package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWStatus;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class RoyalWarActivityConf {
    private ActivityBaseConf base;
    private List<RoyalWarGroupConf> groupConfs = Lists.newArrayList();
    private int showHours;
    private int resultHours;
    private int serverGroupId;
    private int battlefield;
    private Map<Integer, List<Reward>> stageRewards = Maps.newHashMap();
    private List<RoyalWarPayReward> payRewards = Lists.newArrayList();
    private List<RankRewardConf> rankRewards = Lists.newArrayList();
    private int citySkinMaxRank;
    private int personalRankMax;

    public RoyalWarActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseGroup();
        parseConstantConf();
        parseStageReward();
        parsePayReward();
        parseRankReward();
    }

    private void parseRankReward() {
        Element root = base.getXml().getRootElement().element("rank_rewards");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
            String skinStr = row.getCellByName("cityskin").getString("0");
            List<Reward> city = Lists.newArrayList();
            if (!skinStr.equals("0")) {
                city = ConfUtil.parseRewardStr(skinStr);
                citySkinMaxRank = Math.max(citySkinMaxRank, Integer.parseInt(inds[1]));
            }
            RankRewardConf conf = new RankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), rewards, city);
            rankRewards.add(conf);
            if (conf.getEndIndex() >= this.personalRankMax) {
                this.personalRankMax = conf.getEndIndex();
            }
        }
    }

    public class RoyalWarPayReward {
        protected int point;
        protected List<Reward> rewards = Lists.newArrayList();

        public int getPoint() {
            return point;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public RoyalWarPayReward() {
        }

        public RoyalWarPayReward(int point) {
            this.point = point;
        }
    }

    private void parsePayReward() {
        Element root = base.getXml().getRootElement().element("pay_rewards");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            RoyalWarPayReward item = new RoyalWarPayReward();
            item.point = row.getCellByName("points").getInt();
            item.rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
            payRewards.add(item);
        }
        payRewards.sort(new Comparator<RoyalWarPayReward>() {
            @Override
            public int compare(RoyalWarPayReward o1, RoyalWarPayReward o2) {
                return o1.point - o2.point;
            }
        });
    }

    private void parseStageReward() {
        Element root = base.getXml().getRootElement().element("stage_rewards");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int id = row.getInt("gid");
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
            stageRewards.put(id, rewards);
        }
    }

    private void parseConstantConf() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            showHours = row.getInt("showHours");
            resultHours = row.getInt("resultHours");
        }
    }

    private void parseGroup() {
        Element root = base.getXml().getRootElement().element("group");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int groupId = row.getCellByName("groupId").getInt(0);
            if (groupId == 0)
                return;
            Map<Integer, List<Integer>> map = Maps.newHashMap();
            for (int i = 1; i <= 4; i++) {
                List<Integer> servers = GameUtility.convertStringToList(row.getString("servers" + i, ""), Integer.class);
                map.put(i, servers);
                if (servers.contains(ConstantConfig.server_id)) {
                    serverGroupId = groupId;
                    battlefield = i;
                }
            }
            int serverId = row.getCellByName("battleserver").getInt();
            RoyalWarGroupConf groupConf = new RoyalWarGroupConf();
            groupConf.setGroupId(groupId);
            groupConf.setServerIds(map);
            groupConf.setBattleServerId(serverId);
            groupConfs.add(groupConf);
        }
    }

    public static class RoyalWarGroupConf {
        int groupId;
        Map<Integer, List<Integer>> serverIds;// 分4个战区

        int battleServerId;

        public int getBattleServerId() {
            return battleServerId;
        }

        public void setBattleServerId(int battleServerId) {
            this.battleServerId = battleServerId;
        }

        public int getGroupId() {
            return groupId;
        }

        public void setGroupId(int groupId) {
            this.groupId = groupId;
        }

        public Map<Integer, List<Integer>> getServerIds() {
            return serverIds;
        }

        public void setServerIds(Map<Integer, List<Integer>> serverIds) {
            this.serverIds = serverIds;
        }
    }

    public class RankRewardConf {
        int startIndex;
        int endIndex;
        List<Reward> rewards = Lists.newArrayList();

        List<Reward> citySkin = Lists.newArrayList();

        public RankRewardConf() {

        }

        public RankRewardConf(int startInd, int endInd, List<Reward> rewards, List<Reward> citySkin) {
            this.startIndex = startInd;
            this.endIndex = endInd;
            this.rewards = rewards;
            this.citySkin = citySkin;
        }

        public final ActivityRankReward toMessage() {
            ActivityRankReward message = new ActivityRankReward();
            message.startIndex = startIndex;
            message.endIndex = endIndex;
            message.rewards = rewards;
            message.otherRewards = citySkin;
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

        public List<Reward> getCitySkin() {
            return citySkin;
        }
    }

    public long getId() {
        return this.base.getId();
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu == null || !wu.isLocalUser()) {
            return null;
        }
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        ViewRWStatus rw = RoyalWarService.instance.getRwStatus(userId);
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid && war != null && rw != null && rw.activityId == getId()) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(wu.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(wu.getLanguage()))) {
                String desc = this.base.getDesc(wu.getLanguage());
                String title = this.base.getTitle(wu.getLanguage());
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = rw.startTime;
                item.endTime = war.getFight3End();
                item.actEndTime = war.getEndviewTime();
                item.actStatusEndTime = rw.endTime;
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                item.rwStatus = rw.status;
                item.startTime = 1;
                item.fightCount = rw.fightCount;
                item.currentFightJoined = rw.currentFightJoined;
                item.banner = this.base.getBanner();
                return item;
            }
        }

        return null;
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public boolean isVaild() {
        return isStarted() && !isFinished();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public List<RoyalWarGroupConf> getGroupConfs() {
        return groupConfs;
    }

    public int getShowHours() {
        return showHours;
    }

    public int getResultHours() {
        return resultHours;
    }

    public int getServerGroupId() {
        return serverGroupId;
    }

    public Map<Integer, List<Reward>> getStageRewards() {
        return stageRewards;
    }

    public List<RoyalWarPayReward> getPayRewards() {
        return payRewards;
    }

    public List<RankRewardConf> getRankRewards() {
        return rankRewards;
    }

    public int getPersonalRankMax() {
        return personalRankMax;
    }

    public int getCitySkinMaxRank() {
        return citySkinMaxRank;
    }
}
