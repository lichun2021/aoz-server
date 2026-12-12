package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarDisplayType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionStarManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPopBet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareAllianceScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServerSimple;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

public class ExpeditionWarActivityConf {

    protected ActivityBaseConf base;
    protected List<ExpeditionWarActivityGroupConf> groups = Lists.newArrayList();
    protected Map<Integer, PrepareTaskConf> prepareTaskConfs = Maps.newHashMap();
    protected Map<Integer, PrepareAllianceConf> prepareAllianceConfMap = Maps.newHashMap();
    protected int scoreAddRate; // 千分比
    protected int startOffset; // 战斗日0点,单位为分钟数
    protected int endOffset; // 战斗日0点，单位为分钟数
    protected int groupOneJoinAllianceTime; // 备战任务第一组积分入盟时间要求
    protected int taskCityLevel;
    protected long serverIdx = -1;
    protected long clientIdx = -1;

    public static final Long ExpeditionWarPrepareActivityId = -1L;

    public static final String prepareTitleTextId = "1";
    private static final String prepareDescTextId = "2";
    private static final String prepareContentTextId = "3";
    public static final String prepareMailContentId = "4";
    public static final String prepareJumpToWebLink = "8";

    protected Map<String, Map<GameEnums.GameLanguage, String>> preparel10nTextMap = Maps.newHashMap();

    public ExpeditionWarActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parsePrepareText();
        this.parseGroup();
        this.parsePrepareTaskConf();
        this.parsePrepareAllianceConf();
        this.parseConstants();
    }

    private void parsePrepareText() {
        preparel10nTextMap.clear();
        Element root = base.getXml().getRootElement().element("prepare_text");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String textId = row.getCellByName("id").getString();
            if (StringUtils.isEmpty(textId)) {
                continue;
            }
            Map<GameEnums.GameLanguage, String> map = new HashMap<GameEnums.GameLanguage, String>();
            for (GameEnums.GameLanguage lan : GameEnums.GameLanguage.values()) {
                map.put(lan, row.getCellByName(lan.toString()).getString());
            }
            // 兼容运营配置使用pl作为波兰语的情况
            if (row.getString("pl") != null) {
                map.put(GameEnums.GameLanguage.po, row.getString("pl"));
            }
            preparel10nTextMap.put(textId, map);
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
            long seasonIdx = row.getCellByName("seasonIdx").getLong(0);
            if (seasonIdx == 0)
                return;
            long confId = row.getCellByName("confId").getLong(0);
            long loopIdx = row.getCellByName("loopIdx").getLong(0);
            boolean seasonValid = row.getCellByName("seasonValid").getInt(0) == 1 ? true : false;
            long seasonTime = 0;
            try {
                seasonTime = new SimpleDateFormat("yyyy-MM-dd").parse(row.getCellByName("seasonTime").getString()).getTime();
            } catch (ParseException e) {
                seasonValid = false;
            }
            List<Integer> loopServers = GameUtility.convertStringToList(row.getCellByName("loopServers").getString(), Integer.class);
            int loopNum = row.getCellByName("loopNum").getInt();
            int semiNum = row.getCellByName("semiNum").getInt();
            int battleServerId = row.getCellByName("battleServerId").getInt();
            ExpeditionWarType warType = IdEnum.get(ExpeditionWarType.class, row.getCellByName("warType").getInt());
            clientIdx = row.getCellByName("clientIdx").getLong(-1l);
            groups.add(new ExpeditionWarActivityGroupConf(confId, seasonIdx, loopIdx, seasonValid, seasonTime, loopServers, loopNum, semiNum, warType, battleServerId,clientIdx));
            serverIdx = seasonIdx;
        }
    }

    private void parsePrepareTaskConf() {
        Element root = base.getXml().getRootElement().element("prepare_task");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            PrepareTaskConf taskConf = new PrepareTaskConf(row);
            prepareTaskConfs.put(taskConf.getId(), taskConf);
        }
    }

    private void parsePrepareAllianceConf() {
        Element root = base.getXml().getRootElement().element("prepare_reward");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            PrepareAllianceConf allianceConf = new PrepareAllianceConf(row);
            prepareAllianceConfMap.put(allianceConf.getPrepareLevel(), allianceConf);
        }
    }

    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("prepare_constants");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            this.scoreAddRate = row.getInt("scoreAddRate");
            this.startOffset = row.getInt("timeStart");
            this.endOffset = row.getInt("timeEnd");
            this.groupOneJoinAllianceTime = row.getInt("joinAllianceTime");
            this.taskCityLevel = row.getInt("taskCitylvMin");
        }
    }

    public class PrepareTaskConf {
        private int id;
        private int group;
        private TaskTypeEnum targetType;
        private int targetCount;
        private List<Reward> rewards;
        private String icon;
        private int jumpId;

        public PrepareTaskConf(Row row) {
            this.id = row.getInt("id");
            this.group = row.getInt("group");
            this.targetType = IdEnum.get(TaskTypeEnum.class, row.getInt("targetType"));
            this.targetCount = row.getInt("targetCount");
            this.rewards = ConfUtil.parseRewardStr(row.getString("reward"));
            this.icon = row.getString("image");
            this.jumpId = row.getInt("taskJumpID", 0);
        }

        public int getId() {
            return id;
        }

        public int getGroup() {
            return group;
        }

        public TaskTypeEnum getTargetType() {
            return targetType;
        }

        public int getTargetCount() {
            return targetCount;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public String getIcon() {
            return icon;
        }

        public int getJumpId() {
            return jumpId;
        }

        // 获取稀有/神秘物资任务可以增加积分加成
        public boolean isPaidTask() {
            return this.group == 2 || this.group == 3;
        }
    }

    public class PrepareAllianceConf {
        private int prepareLevel;
        private String icon;
        private int prepareScore;
        private Map<Integer, Integer> prepareBuff;
        private List<Integer> prepareSkill;

        public PrepareAllianceConf(Row row) {
            this.prepareLevel = row.getInt("prepareLevel");
            this.icon = row.getString("prepareIcon");
            this.prepareScore = row.getInt("prepareScore");
            this.prepareBuff = GameUtility.convertStringToIntMap(row.getString("prepareBuff"));
            this.prepareSkill = GameUtility.convertStringToList(row.getString("prepareSkill"), Integer.class);
        }

        public int getPrepareLevel() {
            return prepareLevel;
        }

        public String getIcon() {
            return icon;
        }

        public int getPrepareScore() {
            return prepareScore;
        }

        public Map<Integer, Integer> getPrepareBuff() {
            return prepareBuff;
        }

        public List<Integer> getPrepareSkill() {
            return prepareSkill;
        }
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public long getBeginTimeLong() {
        return Time.Second * this.base.getBeginTime();
    }

    public long getEndTimeLong() {
        return Time.Second * this.base.getEndTime();
    }

    public int getStartOffset() {
        return startOffset;
    }

    public int getEndOffset() {
        return endOffset;
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu == null) {
            return null;
        }
        ExpeditionWar currentWar = ExpeditionWarService.instance.getCurrentOrNextWar();
        if (currentWar == null || currentWar.getActivityId() != this.getId()) {
            return null;
        }
        // 第一轮比赛不提前一周显示
        if (currentWar.getLoopIdx() == 1 && Time.nowLong() < CrossKingdomWarTimeManager.monday(currentWar.getFight1())) {
            return null;
        }

        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid && !StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(wu.getLanguage()))
                && !StringUtils.isEmpty(this.base.getDesc(wu.getLanguage())) && this.isStarted()) {
            String desc = this.base.getDesc(wu.getLanguage());
            String title = this.base.getTitle(wu.getLanguage());
            ActivityExhibitionItem item = new ActivityExhibitionItem();
            item.background = this.base.getBackGround();
            item.icon = this.base.getIcon();
            item.id = this.base.getId();
            item.startTime = this.base.getBeginTime();
            item.endTime = this.base.getEndTime();
            item.desc = desc;
            item.title = title;
            item.type = this.base.getType().id();
            item.startTime = 1;
            item.banner = this.base.getBanner();

            item.ewSeasonIdx = currentWar.getClientSeasonIdx();
            item.ewLoopIdx = currentWar.getLoopIdx();
            long now = Time.nowLong();
            long endTime = 0;
            if (now <= currentWar.getFight1()) {
                item.ewDisplayType = ExpeditionWarDisplayType.Wait.id();
                item.ewBattleIdx = 1;
                endTime = currentWar.getFight1();
            } else if (now <= currentWar.getFight1End()) {
                item.ewBattleIdx = 1;
                item.ewDisplayType = ExpeditionWarDisplayType.Fight.id();
                endTime = currentWar.getFight1End();
            } else if (now <= currentWar.getFight2()) {
                item.ewDisplayType = ExpeditionWarDisplayType.Wait.id();
                item.ewBattleIdx = 2;
                endTime = currentWar.getFight2();
            } else if (now <= currentWar.getFight2End()) {
                item.ewDisplayType = ExpeditionWarDisplayType.Fight.id();
                item.ewBattleIdx = 2;
                endTime = currentWar.getFight2End();
            } else if (now <= currentWar.getFight3()) {
                item.ewDisplayType = ExpeditionWarDisplayType.Wait.id();
                item.ewBattleIdx = 3;
                endTime = currentWar.getFight3();
            } else if (now <= currentWar.getFight3End()) {
                item.ewDisplayType = ExpeditionWarDisplayType.Fight.id();
                item.ewBattleIdx = 3;
                endTime = currentWar.getFight3End();
            } else {
                item.ewDisplayType = ExpeditionWarDisplayType.Finish.id();
                item.ewBattleIdx = 3;
                endTime = currentWar.getEndTime();
                if(currentWar.getWarType() == ExpeditionWarType.Finals) {//获胜的国家
                	int winServer = ExpeditionWarService.instance.getFinalWinServer(currentWar);
                	if(winServer > 0) {
                		ViewEWServerSimple view = ExpeditionWarService.instance.createViewEWSvr(winServer);
                        if (view != null) {
                        	item.winServer = view;
                        }
                	}
                }
            }
            item.ewWarType = currentWar.getWarType().id();
            item.endTime = Math.max(0, (int) (endTime / Time.Second));
            ExpeditionWar curWeekWar = ExpeditionWarService.instance.getCurrentWar();
            if (curWeekWar == null) {
                item.textId = 1;
            } else {
                if (now < curWeekWar.getFight1() - GlobalConf.instance.getExpeditionWarMatchTime() * Time.Second) {
                    item.textId = 3;
                } else if (now < curWeekWar.getFight1()) {
                    item.textId = 5;
                } else if (now < curWeekWar.getFight1End()) {
                    item.textId = 6;
                } else if (now < curWeekWar.getFight2()) {
                    item.textId = 7;
                } else if (now < curWeekWar.getFight2End()) {
                    item.textId = 6;
                } else if (now < curWeekWar.getFight3()) {
                    item.textId = 7;
                } else if (now < curWeekWar.getFight3End()) {
                    item.textId = 6;
                } else {
                    item.textId = 8;
                }
                if (curWeekWar.inBetStage()) {
                    item.textId = 9;
                }
            }
            item.ewHasWar = curWeekWar == null ? 1 : 0;
            long dayStart = Time.startOfDay(now);
            long dayEnd = dayStart + Time.Day;
            if(currentWar.getFight1() > dayStart && currentWar.getFight1() < dayEnd) {
            	item.todayHasEw = true;
            }
            
            //是否弹半决赛决赛晋级弹板
            
            if(curWeekWar != null && curWeekWar.getLoopIdx() >= 3) {
            	long curWeekWarStart = Time.startOfDay(curWeekWar.getFight1());
                long curWeekWarEnd = curWeekWarStart + Time.Day;
                UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
                if(now > curWeekWarEnd && now < curWeekWarEnd + 24*Time.Hour) {//远征结束后的第二天
                	if(now - userInfoExt.getExpeditionRankPopTime()*Time.Second > Time.Week) {
            			List<ViewEWServerSimple> ewPopRankServers = ExpeditionWarService.instance.getPopRankServers(curWeekWar);
            			item.ewPopRankServers = ewPopRankServers;
                	}
                }
                
                if(curWeekWar.inBetStage()) {
                	if(now - userInfoExt.getExpeditionRankPopTime()*Time.Second > Time.Week) {
            			ViewEWPopBet viewEWPopBet = ExpeditionWarService.instance.getPopBet(curWeekWar);
            			item.ewPopBet = viewEWPopBet;
                	}
                }
            	
            }
            
            item.actEndTime = this.base.getEndTime();
            return item;
        }
        return null;
    }

    public ActivityExhibitionItem toPrepareExhibitionItem(long userId) {
        // 备战功能至少需要全球争霸生效才能生效
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu == null) {
            return null;
        }
        ExpeditionWar currentWar = ExpeditionWarService.instance.getCurrentOrNextWar();
        if (currentWar == null || currentWar.getActivityId() != this.getId()) {
            return null;
        }
        if (currentWar.getLoopIdx() == 1 && Time.nowLong() < CrossKingdomWarTimeManager.monday(currentWar.getFight1())) {
            return null;
        }
        if (!isPrepareValid(currentWar.getFight1())) {
            return null;
        }
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid && !StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(wu.getLanguage()))
                && !StringUtils.isEmpty(this.base.getDesc(wu.getLanguage())) && this.isStarted()) {
            ActivityExhibitionItem item = new ActivityExhibitionItem();
            item.id = ExpeditionWarPrepareActivityId;
            item.title = getPreparel10nText(prepareTitleTextId, wu.getLanguage());
            item.desc = getPreparel10nText(prepareDescTextId, wu.getLanguage());
            item.text1 = getPreparel10nText(prepareContentTextId, wu.getLanguage());
            item.type = GameEnums.ActivityType.ExpeditionWarPrepare.id();
            long startOfDay = Time.startOfDay(currentWar.getFight1());
            item.startTime = (startOfDay + startOffset * Time.Minute) / Time.Second;
            item.endTime = (startOfDay + endOffset * Time.Minute) / Time.Second;
            item.taskCityLevel = taskCityLevel;
            return item;
        }
        return null;
    }

    public class ExpeditionWarActivityGroupConf {

        protected long confId;
        protected long seasonIdx;
        protected long loopIdx;
        protected boolean seasonValid;
        protected long seasonTime;
        protected List<Integer> loopServers = Lists.newArrayList();
        protected int loopNum;
        protected int semiNum;
        protected ExpeditionWarType warType;
        protected int battleServerId;
        protected long clientSeasonIdx;

		public ExpeditionWarActivityGroupConf(long confId, long seasonIdx, long loopIdx, boolean seasonValid, long seasonTime, List<Integer> loopServers, int loopNum, int semiNum,
                ExpeditionWarType warType, int battleServerId, long clientSeasonIdx) {
            this.confId = confId;
            this.seasonIdx = seasonIdx;
            this.loopIdx = loopIdx;
            this.seasonValid = seasonValid;
            this.seasonTime = seasonTime;
            this.loopServers = loopServers;
            this.loopNum = loopNum;
            this.semiNum = semiNum;
            this.warType = warType;
            this.battleServerId = battleServerId;
            this.clientSeasonIdx = clientSeasonIdx;
        }

        public long getConfId() {
            return confId;
        }

        public long getSeasonIdx() {
            return seasonIdx;
        }

        public long getLoopIdx() {
            return loopIdx;
        }

        public boolean isSeasonValid() {
            return seasonValid;
        }

        public long getSeasonTime() {
            return seasonTime;
        }

        public List<Integer> getLoopServers() {
            return loopServers;
        }

        public int getLoopNum() {
            return loopNum;
        }

        public int getSemiNum() {
            return semiNum;
        }

        public ExpeditionWarType getWarType() {
            return warType;
        }

        public int getBattleServerId() {
            return battleServerId;
        }
        
        public long getClientSeasonIdx() {
			return clientSeasonIdx;
		}

		public void setClientSeasonIdx(long clientSeasonIdx) {
			this.clientSeasonIdx = clientSeasonIdx;
		}

    }

    public List<ExpeditionWarActivityGroupConf> getGroups() {
        return groups;
    }

    public int getTaskCityLevel() {
        return taskCityLevel;
    }

    public int getGroupOneJoinAllianceTime() {
        return groupOneJoinAllianceTime;
    }

    public List<Long> getValidSeasonIdx() {
        List<Long> list = Lists.newArrayList();
        for (ExpeditionWarActivityGroupConf group : this.groups) {
            if (group.isSeasonValid()) {
                list.add(group.getSeasonIdx());
            }
        }
        return list;
    }

    public long getClientIdx() {
        return this.clientIdx == -1 ? this.serverIdx : this.clientIdx;
    }

    public int getExpeditionServer(boolean max) {
        List<Integer> starIds = Lists.newArrayList();
        for (ExpeditionWarActivityGroupConf conf : this.groups) {
            if (conf.isSeasonValid()) {
                for (int svr : conf.getLoopServers()) {
                    starIds.add(ExpeditionStarManager.getStarId(svr));
                }
            }
        }
        if (starIds.isEmpty()) {
            return -1;
        }
        if (max) {
            return ExpeditionStarManager.getStarMaxServer(GameUtility.max(starIds));
        } else {
            return ExpeditionStarManager.getStarMinServer(GameUtility.min(starIds));
        }
    }

    public String getPreparel10nText(String textId, GameEnums.GameLanguage language, Object... values) {
        if (!this.preparel10nTextMap.containsKey(textId)) {
            return null;
        }
        Map<GameEnums.GameLanguage, String> map = this.preparel10nTextMap.get(textId);
        String value = map.get(language);
        if (value == null) {
            value = map.get(GameEnums.GameLanguage.en_US);
        }
        return getFormatString(value, values);
    }

    private String getFormatString(String str, Object... params) {
        if (str == null) {
            return null;
        }
        if (params.length > 0) {
            String tmpString = str;
            for (int i = 0; i < params.length; i++) {
                try {
                    tmpString = tmpString.replaceAll("\\{" + i + "\\}", params[i] == null ? "" : Matcher.quoteReplacement(params[i].toString()));
                } catch (Exception e) {
                    LoggerService.error("expedition war prepare activity replace text error source=" + str + " target=" + i + " tarseStr=" + params[i], e);
                }
            }
            return tmpString;
        } else {
            return str;
        }
    }

    public List<PrepareTaskConf> getPrepareTaskConfs() {
        return prepareTaskConfs.values().stream().collect(Collectors.toList());
    }

    public List<Reward> getPrepareTaskReward(int taskId, boolean excludePrepareScore) {
        PrepareTaskConf taskConf = prepareTaskConfs.get(taskId);
        if (Objects.isNull(taskConf)) {
            return Lists.newArrayList();
        } else {
            List<Reward> realRewards = Lists.newArrayList();
            List<Reward> rewards = taskConf.getRewards();
            if (excludePrepareScore) {
                for (Reward reward : rewards) {
                    if (reward.getId() != GlobalType.expeditionWarAlliancePrepareScore.id()) {
                        realRewards.add(reward);
                    }
                }
                return realRewards;
            } else {
                return rewards;
            }
        }
    }

    public boolean isPrepareValid(long fightStartTime) {
        long startOfDay = Time.startOfDay(fightStartTime);
        long now = Time.nowLong();
        return (startOfDay + startOffset * Time.Minute) <= now && now <= (startOfDay + endOffset * Time.Minute);
    }

    public long getPrepareBuffExpireTime(long fightStartTime) {
        long startOfDay = Time.startOfDay(fightStartTime);
        return startOfDay + endOffset * Time.Minute;
    }

    public int getScoreAddRate() {
        return scoreAddRate;
    }

    public List<PrepareTaskConf> getPaidTasks() {
        return prepareTaskConfs.values().stream().filter(e -> e.getGroup() == 3).collect(Collectors.toList());
    }

    public boolean isAddScorePaidTask(int taskId) {
        for (PrepareTaskConf prepareTaskConf : prepareTaskConfs.values()) {
            if (prepareTaskConf.getId() == taskId) {
                return prepareTaskConf.getGroup() == 2 || prepareTaskConf.getGroup() == 3;
            }
        }
        return false;
    }

    public boolean isPaidTask(int taskId) {
        for (PrepareTaskConf prepareTaskConf : prepareTaskConfs.values()) {
            if (prepareTaskConf.getId() == taskId) {
                return prepareTaskConf.getGroup() == 3;
            }
        }
        return false;
    }

    public int alliancePrepareSize() {
        return prepareAllianceConfMap.size();
    }

    public PrepareAllianceConf getAlliancePrepareConf(int level) {
        return prepareAllianceConfMap.get(level);
    }

    public List<ViewEWPrepareAllianceScore> toViewAllianceScore() {
        List<ViewEWPrepareAllianceScore> allianceScores = Lists.newArrayList();
        for (PrepareAllianceConf conf : prepareAllianceConfMap.values()) {
            ViewEWPrepareAllianceScore view = new ViewEWPrepareAllianceScore();
            view.prepareLevel = conf.getPrepareLevel();
            view.icon = conf.getIcon();
            view.prepareBuff = GameUtility.convertMapToIntList(conf.getPrepareBuff());
            view.prepareScoreRequire = conf.getPrepareScore();
            view.prepareSkill = conf.getPrepareSkill();
            allianceScores.add(view);
        }
        return allianceScores;
    }
}
