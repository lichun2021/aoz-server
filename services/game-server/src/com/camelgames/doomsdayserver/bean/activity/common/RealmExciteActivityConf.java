package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.ExciteType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAct;
import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RealmExciteActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, ExciteTaskConf> taskConfMap = Maps.newHashMap();
    protected Map<Integer, ExciteTaskGroupConf> groupConfMap = Maps.newHashMap();
    protected List<ExciteScoreConf> scoreConfList = Lists.newArrayList();
    protected List<ExciteRewardConf> alliRewardList = Lists.newArrayList();
    protected List<ExciteRewardConf> userRewardList = Lists.newArrayList();
    protected Map<Integer, ExciteStageConf> stageConfMap = Maps.newHashMap();
    protected List<ExciteContributeConf> contributeList = Lists.newArrayList();

    public RealmExciteActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseTaskConf();
        this.parseGroupConf();
        this.parseScoreConf();
        this.parseAlliRewardConf();
        this.parseUserRewardConf();
        this.parseStageRewardConf();
        this.parseContributeConf();
    }

    private void parseTaskConf() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ExciteTaskConf conf = new ExciteTaskConf();
            conf.init(new Row(child));
            this.taskConfMap.put(conf.getConfId(), conf);
        }
    }

    private void parseGroupConf() {
        Element root = base.getXml().getRootElement().element("task_group");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ExciteTaskGroupConf conf = new ExciteTaskGroupConf();
            conf.init(new Row(child));
            this.groupConfMap.put(conf.getGroupId(), conf);
        }
    }

    private void parseScoreConf() {
        Element root = base.getXml().getRootElement().element("task_score");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ExciteScoreConf conf = new ExciteScoreConf();
            conf.init(new Row(child));
            this.scoreConfList.add(conf);
        }
    }

    private void parseAlliRewardConf() {
        Element root = base.getXml().getRootElement().element("alli_reward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ExciteRewardConf conf = new ExciteRewardConf();
            conf.init(new Row(child));
            this.alliRewardList.add(conf);
        }
    }

    private void parseUserRewardConf() {
        Element root = base.getXml().getRootElement().element("user_reward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ExciteRewardConf conf = new ExciteRewardConf();
            conf.init(new Row(child));
            this.userRewardList.add(conf);
        }
    }

    private void parseStageRewardConf() {
        Element root = base.getXml().getRootElement().element("stage_reward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ExciteStageConf conf = new ExciteStageConf();
            conf.init(new Row(child));
            this.stageConfMap.put(conf.getStageId(), conf);
        }
    }

    private void parseContributeConf() {
        Element root = base.getXml().getRootElement().element("alli_contribute");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ExciteContributeConf conf = new ExciteContributeConf();
            conf.init(new Row(child));
            this.contributeList.add(conf);
        }
    }

    public class ExciteTaskConf {

        int confId;
        int groupId;
        int showOrder;
        List<Reward> preUserBuild = Lists.newArrayList();
        List<Reward> preAlliBuid = Lists.newArrayList();

        public void init(Row row) {
            confId = row.getCellByName("confId").getInt();
            groupId = row.getCellByName("groupId").getInt();
            showOrder = row.getCellByName("showOrder").getInt();
            ConfUtil.parseRewardWithLevel(row.getCellByName("preUserBuild").getString(), preUserBuild);
            ConfUtil.parseRewardWithLevel(row.getCellByName("preAlliBuid").getString(), preAlliBuid);
        }

        public int getConfId() {
            return confId;
        }

        public int getGroupId() {
            return groupId;
        }

        public int getShowOrder() {
            return showOrder;
        }

        public List<Reward> getPreUserBuild() {
            return preUserBuild;
        }

        public List<Reward> getPreAlliBuid() {
            return preAlliBuid;
        }

        public boolean isValid(long userId) {
            boolean valid = true;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            for (Reward rwd : this.preUserBuild) {
                Building build = CityService.instance.getMaxLevelBuilding(user, rwd.getId());
                if (build == null || build.getLevel() < rwd.getLevel()) {
                    valid = false;
                }
            }
            if (!this.preAlliBuid.isEmpty() && !user.hasAlliance()) {
                valid = false;
            }
            if (valid) {
                for (Reward rwd : this.preAlliBuid) {
                    AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), IdEnum.get(GlobalType.class, rwd.getId()));
                    if (build == null) {
                        valid = false;
                    }
                }
            }
            return valid;
        }

    }

    public class ExciteTaskGroupConf {

        int groupId;
        String pic;
        int groupOrder;

        public void init(Row row) {
            groupId = row.getCellByName("groupId").getInt();
            pic = row.getCellByName("pic").getString();
            groupOrder = row.getCellByName("groupOrder").getInt();
        }

        public int getGroupId() {
            return groupId;
        }

        public String getPic() {
            return pic;
        }

        public int getGroupOrder() {
            return groupOrder;
        }

        public String getGroupTitle() {
            return "" + (this.groupId * 100 + 1);
        }

        public String getGroupContent() {
            return "" + (this.groupId * 100 + 2);
        }

    }

    public class ExciteScoreConf {

        int confId;
        int count;
        int level;
        int gid;
        int score;

        public void init(Row row) {
            confId = row.getCellByName("confId").getInt();
            count = row.getCellByName("count").getInt();
            level = row.getCellByName("level").getInt();
            gid = row.getCellByName("gid").getInt();
            score = row.getCellByName("score").getInt();
        }

        public int getConfId() {
            return confId;
        }

        public int getCount() {
            return count;
        }

        public int getLevel() {
            return level;
        }

        public int getGid() {
            return gid;
        }

        public int getScore() {
            return score;
        }

    }

    public class ExciteRewardConf {

        int min;
        int max;
        List<Reward> reward = Lists.newArrayList();

        public void init(Row row) {
            min = row.getCellByName("min").getInt();
            max = row.getCellByName("max").getInt();
            reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        }

        public int getMin() {
            return min;
        }

        public int getMax() {
            return max;
        }

        public List<Reward> getReward() {
            return reward;
        }

        public AllianceBossRankRewardConf toView() {
            AllianceBossRankRewardConf view = new AllianceBossRankRewardConf();
            view.setRank(this.min);
            view.setEndRank(this.max);
            view.setRewards(this.reward);
            return view;
        }

    }

    public class ExciteStageConf {

        int stageId;
        int minLvl;
        int maxLvl;
        long tarVal;
        List<Reward> reward = Lists.newArrayList();

        public void init(Row row) {
            stageId = row.getCellByName("stageId").getInt();
            minLvl = ConfUtil.getDataLevel(row.getCellByName("minLvl").getInt());
            maxLvl = ConfUtil.getDataLevel(row.getCellByName("maxLvl").getInt());
            tarVal = row.getCellByName("tarVal").getLong(0);
            reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        }

        public int getStageId() {
            return stageId;
        }

        public int getMinLvl() {
            return minLvl;
        }

        public int getMaxLvl() {
            return maxLvl;
        }

        public long getTarVal() {
            return tarVal;
        }

        public List<Reward> getReward() {
            return reward;
        }

        public boolean isValid(int cityLvl) {
            return this.minLvl <= cityLvl && cityLvl <= this.maxLvl;
        }

    }

    public class ExciteContributeConf {

        int minLvl;
        int maxLvl;
        long tarVal;

        public void init(Row row) {
            minLvl = ConfUtil.getDataLevel(row.getCellByName("minLvl").getInt());
            maxLvl = ConfUtil.getDataLevel(row.getCellByName("maxLvl").getInt());
            tarVal = row.getCellByName("tarVal").getLong(0);
        }

        public int getMinLvl() {
            return minLvl;
        }

        public int getMaxLvl() {
            return maxLvl;
        }

        public long getTarVal() {
            return tarVal;
        }

    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public long getId() {
        return base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public Map<Integer, ExciteTaskConf> getTaskConfMap() {
        return taskConfMap;
    }

    public List<ExciteScoreConf> getScoreConfList() {
        return scoreConfList;
    }

    public List<ExciteRewardConf> getAlliRewardList() {
        return alliRewardList;
    }

    public List<ExciteRewardConf> getUserRewardList() {
        return userRewardList;
    }

    public Map<Integer, ExciteStageConf> getStageConfMap() {
        return stageConfMap;
    }

    public Map<Integer, ExciteTaskGroupConf> getGroupConfMap() {
        return groupConfMap;
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        UserRealmExciteAct taskAct = UserRealmExciteService.instance.findAct(this.getId());
        if (taskAct == null) {
            return null;
        }
        if (this.isStarted() && !this.isFinished() && this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(user.getLanguage()))) {
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.desc = this.base.getDesc(user.getLanguage());
                item.title = this.base.getTitle(user.getLanguage());
                item.type = this.base.getType().id();
                return item;
            }
        }
        return null;
    }

    public List<ExciteStageConf> findStageListByCityLvl(int cityLvl) {
        List<ExciteStageConf> list = Lists.newArrayList();
        for (ExciteStageConf conf : this.stageConfMap.values()) {
            if (conf.getMinLvl() <= cityLvl && cityLvl <= conf.getMaxLvl()) {
                list.add(conf);
            }
        }
        return list;
    }

    public long getAddScore(ExciteType exciteType, int gid, int level, int count) {
        long score = 0;
        for (ExciteScoreConf conf : this.scoreConfList) {
            if (conf.getConfId() == exciteType.id() && gid == conf.getGid() && level == conf.getLevel()) {
                score += count / conf.getCount() * conf.getScore();
            }
        }
        return score;
    }

    public List<Integer> getConditions(int confId) {
        List<Integer> list = Lists.newArrayList();
        for (ExciteScoreConf conf : this.scoreConfList) {
            if (conf.getConfId() == confId) {
                list.add(conf.getCount());
                list.add(conf.getLevel());
                list.add(conf.getGid());
                list.add(conf.getScore());
            }
        }
        return list;
    }

    public ExciteRewardConf findAlliRankRewards(int rank) {
        for (ExciteRewardConf conf : this.alliRewardList) {
            if (conf.getMin() <= rank && rank <= conf.getMax()) {
                return conf;
            }
        }
        return null;
    }

    public List<Reward> findUserRankRewards(int rank) {
        for (ExciteRewardConf conf : this.userRewardList) {
            if (conf.getMin() <= rank && rank <= conf.getMax()) {
                return conf.getReward();
            }
        }
        return new ArrayList<Reward>() {
        };
    }

    public long findMinContribute(int cityLvl) {
        ExciteContributeConf min = null;
        for (ExciteContributeConf conf : this.contributeList) {
            if (conf.getMinLvl() <= cityLvl && cityLvl <= conf.getMaxLvl()) {
                min = conf;
                break;
            }
        }
        if (min == null) {
            min = this.contributeList.isEmpty() ? null : this.contributeList.get(this.contributeList.size() - 1);
        }
        return min == null ? 0 : min.getTarVal();
    }

}
