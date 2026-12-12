package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarRoundInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarStage;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarLadderManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarTimeManager;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class SurvivalWarActivityConf {

    protected ActivityBaseConf base;
    // Map<赛季ID, Map<战斗时间, SurvivalMatchConf>> size=1表示普通战斗,size>1表示赛季
    private final Map<Long, Map<Long, SurvivalMatchConf>> seasonMap = Maps.newHashMap();
    private int round;
    //调时间阶段
    private int days1;
    //准备阶段
    private int days2;
    //比赛阶段
    private int days3;
    //展示阶段
    private int days4;
    //活动开始时间
    private long activityTime;
    private int season;
    
//    private Map<Integer, Integer> roundSeedMap = Maps.newHashMap();
//    private Map<Integer, Integer> roundIntervalMap = Maps.newHashMap();

	public SurvivalWarActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseConstantConf();
//        this.parseRoundSeedIntervalConf();
    }

    private void parseConstantConf() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("icon").getString();
            if (Strings.isNullOrEmpty(s)) {
                return;
            }
            round = row.getCellByName("round").getInt(8);
            days1 = row.getCellByName("days1").getInt();
            days2 = row.getCellByName("days2").getInt();
            days3 = row.getCellByName("days3").getInt();
            days4 = row.getCellByName("days4").getInt();
            activityTime = Time.getYYYYMMDDTime(row.getCellByName("activitytime").getString().trim());
            season = row.getCellByName("season").getInt();
        }
    }
    
//    private void parseRoundSeedIntervalConf() {
//        Element root = base.getXml().getRootElement().element("match");
//        if (root == null) {
//            return;
//        }
//        List<Element> childElements = root.elements();
//        for (Element child : childElements) {
//            Row row = new Row(child);
//            int r = row.getCellByName("round").getInt();
//            int seed = row.getCellByName("alliance").getInt();
//            int interval = row.getCellByName("rank").getInt();
//            roundSeedMap.put(r, seed);
//            roundIntervalMap.put(r, interval);
//        }
//    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public long getId() {
        return this.base.getId();
    }

    public int getRound() {
        return round;
    }

    public int getDays1() {
        return days1;
    }

    public int getDays2() {
        return days2;
    }

    public int getDays3() {
        return days3;
    }

    public int getDays4() {
        return days4;
    }

    public long getActivityTime() {
        return activityTime;
    }

    public int getSeason() {
        return season;
    }
    
    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityExhibitionItem toExhibitionItem(long userId) {
        ActivityExhibitionItem item = null;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu == null || wu.getAllianceId() == 0) {
            return item;
        }
        ViewSurvivalWarRoundInfo roundInfo = SurvivalWarService.instance.getRoundInfo(userId, getId());
        if (roundInfo == null) {
            return item;
        }
        if (this.base.isEnable() && this.base.isValid() && this.base.getStatus() == GameEnums.ActivityStatus.Valid) {
            String title = this.base.getTitle(wu.getLanguage());
            String desc = this.base.getDesc(wu.getLanguage());
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(title) && !StringUtils.isEmpty(desc)) {
                item = new ActivityExhibitionItem();
                item.id = this.base.getId();
                item.type = this.base.getType().id();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.title = title;
                item.desc = desc;
                item.swSeasonId = roundInfo.currentSeason;
                item.swRoundId = roundInfo.id;
                item.swRoundEndTime = roundEnd(roundInfo);
                // 未加入联盟或者联盟没有参赛资格时, 不显示匹配中 准备中 战斗中这些状态
                item.swStageId = GameEnums.SurvivalWarRoundStage.show.id();
                item.swEndTime = Time.nowInt();
                item.swJoinLevel = ConfigManager.getInstance().getSurvivalWarConstantConf().getJoinCityLv();
                SurvivalActServer actServer = SurvivalWarDbToolManager.instance.findSurvivalActServer(this.base.getId(), ConstantConfig.server_id);
                item.swJoin = actServer != null && actServer.isSeedAlliance(wu.getAllianceId());
                if (wu.hasAlliance()) {
                    // 有资格的联盟
                    if (actServer != null && actServer.isSeedAlliance(wu.getAllianceId())) {
                        item.swStageId = roundInfo.currentStage;
                        item.swEndTime = roundInfo.stageList.stream().filter(stage -> stage.id == roundInfo.currentStage).findFirst().orElse(new ViewSurvivalWarStage()).endTime;
                        SurvivalWar currentWar = SurvivalWarService.instance.getCurrentWar(userId);
                        if (currentWar != null) {
                            item.swFightStartTime = (int) (currentWar.getStartTime() / Time.Second);
                            item.swFightEndTime = (int) (currentWar.getEndTime() / Time.Second);
                        }
                    }
                }
                item.banner = this.base.getBanner();
                return item;
            }
        }
        return item;
    }

    // 每轮结束的倒计时
    private int roundEnd(ViewSurvivalWarRoundInfo roundInfo) {
        if (roundInfo == null) {
            return 0;
        }
        ViewSurvivalWarStage stage = roundInfo.stageList.stream().filter(s -> s.id == GameEnums.SurvivalWarRoundStage.show.id()).findFirst().orElse(null);
        if (stage == null) {
            return 0;
        }
        return stage.endTime - Time.nowInt();
    }

    public void to(RPCSWQueryInfo.Response response) {
        int joinCityLv = ConfigManager.getInstance().getSurvivalWarConstantConf().getJoinCityLv() - 1;
        response.confs = Arrays.asList(joinCityLv, this.round, this.days1, this.days2, this.days3, this.days4);
    }

    public class SurvivalMatchConf {

        protected long confId;
        protected long warTime;
        protected List<SurvivalMatchServerConf> serverList = Lists.newArrayList();

        public void init(Row row) {
            this.confId = row.getCellByName("confId").getLong(0);
            this.warTime = Time.getYYYYMMDDTime(row.getCellByName("warTime").getString().trim());
        }

        public long getConfId() {
            return confId;
        }

        public long getWarTime() {
            return warTime;
        }

        public List<SurvivalMatchServerConf> getServerList() {
            return serverList;
        }

        public List<Integer> getAllMatchServerIds() {
            List<Integer> list = Lists.newArrayList();
            for (SurvivalMatchServerConf c : serverList) {
                list.addAll(c.getServerIds());
            }
            return list;
        }

        public void addServerConf(Row row) {
            SurvivalMatchServerConf c = new SurvivalMatchServerConf();
            c.init(row);
            this.serverList.add(c);
        }

        public boolean isRegisterDay() {
            return isCurWeek() && Time.nowLong() <= getMatchStartTime();
        }

        public boolean isMatchDay() {
            return getMatchStartTime() <= Time.nowLong() && Time.nowLong() <= getMatchStartTime() + Time.Day;
        }

//        public boolean inAutoMatchCreateGroup() {
//            return getMatchStartTime() + Time.Minute * 10 <= Time.nowLong() && Time.nowLong() <= getMatchStartTime() + autoMatchTime;
//        }
//
//        public boolean inAutoMatchCreateWar() {
//            return getMatchStartTime() + autoMatchTime <= Time.nowLong() && Time.nowLong() <= getMatchStartTime() + Time.Day;
//        }

        private long getMatchStartTime() {
//            return warTime - ConfigManager.getInstance().getSurvialWarConstantConf().getSurvialWarMatchTime() * Time.Second;
            return 0;
        }

        public boolean isCurWeek() {
            long curMonday = SurvivalWarTimeManager.getCurMonday(Time.nowLong());
            return curMonday <= warTime && warTime <= curMonday + Time.Week;
        }
    }

    public class SurvivalMatchServerConf {

        protected List<Integer> serverIds = Lists.newArrayList();
        protected long minPower = 0;

        public void init(Row row) {
            this.serverIds = GameUtility.convertStringToList(row.getCellByName("servers").getString(), Integer.class);
            this.minPower = row.getCellByName("minPower").getLong(0);
        }

        public List<Integer> getServerIds() {
            return serverIds;
        }

        public long getMinPower() {
            return minPower;
        }
    }

    public Map<Long, Map<Long, SurvivalMatchConf>> getSeasonMap() {
        return seasonMap;
    }

    public long getSeasonIdx(long confId) {
        return Math.max(0, confId - SurvivalWarLadderManager.MinSeasonIdx + 1);
    }

    public long getLoopIdx(long confId, long warTime) {
        List<Long> l = Lists.newArrayList();
        Map<Long, SurvivalMatchConf> m = this.seasonMap.get(confId);
        if (m != null) {
            l.addAll(m.keySet());
        }
        Collections.sort(l);
        return l.contains(warTime) ? l.indexOf(warTime) + 1 : 1;
    }

}
