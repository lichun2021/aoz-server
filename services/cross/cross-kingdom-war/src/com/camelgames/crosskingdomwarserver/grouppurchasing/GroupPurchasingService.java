package com.camelgames.crosskingdomwarserver.grouppurchasing;

import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.crosskingdomwarserver.schedule.GroupPurchasingCheckLotteryEvent;
import com.camelgames.crosskingdomwarserver.schedule.GroupPurchasingScoreOperateEvent;
import com.camelgames.crosskingdomwarserver.schedule.LoadGroupPurchasingActivityEvent;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.crosskingdomwarserver.world.WorldGroupPurchasingLottery;
import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingLotteryType;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAchieve;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingActServer;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAlliInfo;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLottery;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLotteryResult;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingScoreOperate;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class GroupPurchasingService {
    public static GroupPurchasingService instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;

    private Map<Long, GroupPurchasingActivityConf> confMap = Maps.newConcurrentMap();
    
    public GroupPurchasingService() {
        instance = this;
    }
    
    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }
    
    
    public void onBootstrap() {
        ScheduleEventManager.instance.submit(new LoadGroupPurchasingActivityEvent());
        ScheduleEventManager.instance.submit(new GroupPurchasingScoreOperateEvent());
        ScheduleEventManager.instance.submit(new GroupPurchasingCheckLotteryEvent());
    }
    
    public void fillConfMap(GroupPurchasingActivityConf conf) {
        if (!confMap.containsKey(conf.getBase().getId())) {
            confMap.put(conf.getBase().getId(), conf);
        }
    }
    
    public GroupPurchasingAct findGroupPurchasingAct(long activitytId) {
        GroupPurchasingAct act = this.storageManager.get(GroupPurchasingAct.class, activitytId);
        return act;
    }
    
    public void update(GroupPurchasingAct act) {
        this.storageManager.update(act);
    }
    
    public GroupPurchasingActServer findGroupPurchasingActServer(long activityId, int serverId) {
        List<GroupPurchasingActServer> list = this.storageManager.query(GroupPurchasingActServer.class, activityId);
        for (GroupPurchasingActServer l : list) {
            if (l.getServerId() == serverId) {
                return l;
            }
        }
        return null;
    }
    
    public GroupPurchasingUserInfo findUser(long userId) {
        return this.storageManager.get(GroupPurchasingUserInfo.class, userId);
    }
    
    public GroupPurchasingAlliInfo findAlli(long alliId) {
        return this.storageManager.get(GroupPurchasingAlliInfo.class, alliId);
    }
    
    public void tryUpdate(ViewLegendUserInfo viewUser, ViewLegendAlliInfo viewAlli) {
        LoggerService.debug("GroupPurchasingService.tryUpdate {} {}", viewUser != null, viewAlli != null);
        if (viewUser != null) {
            GroupPurchasingUserInfo user = this.findUser(viewUser.id);
            if (user == null) {
                LoggerService.debug("tryUpdate viewUser user :{}",viewUser.id);
                user = new GroupPurchasingUserInfo();
                user.fill(viewUser);
                this.storageManager.create(user);
            } else {
                user.fill(viewUser);
                this.storageManager.update(user);
            }
        }
        
        if (viewAlli != null) {
            GroupPurchasingAlliInfo alli = this.findAlli(viewAlli.id);
            if (alli == null) {
                alli = new GroupPurchasingAlliInfo();
                alli.fillData(viewAlli);
                this.storageManager.create(alli);
            } else {
                alli.fillData(viewAlli);
                this.storageManager.update(alli);
            }
        }
    }
    
    public ViewUserSimple toViewUser(long userId) {
        GroupPurchasingUserInfo user = this.findUser(userId);
        if (user != null) {
            ViewUserSimple view = new ViewUserSimple();
            view.id = user.getId();
            view.name = user.getName();
            view.language = user.getLanguage().id();
            view.icon = user.getSystemIcon();
            view.customIcon = user.getCustomIcon();
            view.serverId = user.getServerId();
            view.kingdomMemberGidSimple = user.getKingdomMemberGid();
            view.iconBox = user.getIconBox();
            if (user.hasAlliance()) {
                GroupPurchasingAlliInfo alliance = this.findAlli(user.getAllianceId());
                if (alliance != null) {
                    view.allianceId = alliance.getId();
                    view.allianceFullName = alliance.getName();
                    view.allianceShortName = alliance.getShortName();
                    view.allianceFlag = alliance.getFlag();
                }
            }
            return view;
        }
        return null;
    }

    public ViewAlliance toViewAlli(long allianceId) {
        GroupPurchasingAlliInfo alliance = this.findAlli(allianceId);
        if (alliance != null) {
            ViewAlliance view = new ViewAlliance();
            view.id = alliance.getId();
            view.serverId = alliance.getServerId();
            view.name = alliance.getName();
            view.shortName = alliance.getShortName();
            view.flag = alliance.getAllianceCustomFlagStr();
            view.power = alliance.getPower();
            view.memberCount = alliance.getMemberCount();
            view.betTotalMojo = 0;
            view.betMojo = 0;
            return view;
        }
        return null;
    }
    
    public void createGroupPurchasing(GroupPurchasingActivityConf conf, List<Integer> serverIds) {
        GroupPurchasingAct act = this.findGroupPurchasingAct(conf.getBase().getId());
        if (act == null) {
            act = new GroupPurchasingAct();
            act.setActId(conf.getBase().getId());
            act.setStartTime(conf.getBase().getBeginTime() * Time.Second);
            act.setEndTime(conf.getBase().getEndTime() * Time.Second);
            act.setPurchasingTime((conf.getBase().getBeginTime() + Time.DailyTime * 2) * Time.Second);
            this.storageManager.create(act);
        }
        for (int serverId : serverIds) {
            GroupPurchasingActServer svr = this.findGroupPurchasingActServer(conf.getBase().getId(), serverId);
            if (svr == null) {
                svr = new GroupPurchasingActServer();
                svr.setActivityId(conf.getBase().getId());
                svr.setServerId(serverId);
                this.storageManager.create(svr);
            }
        }
        for (int groupId : conf.getGroupMap().keySet()) {
            GroupPurchasingLottery lottery = getLottery(conf.getBase().getId(), groupId);
            if (lottery == null) {
                lottery = new GroupPurchasingLottery();
                lottery.setActId(conf.getBase().getId());
                lottery.setGroupId(groupId);
                Set<String> prize = Sets.newHashSet();
                String firstPrize = this.generateLottery();
                lottery.setFirstPrize(firstPrize);
                prize.add(firstPrize);
                while (true) {
                    String secondPrize = this.generateLottery();
                    if (!prize.contains(secondPrize)) {
                        lottery.setSecondPrize(secondPrize);
                        prize.add(secondPrize);
                        break;
                    }
                }
                while (true) {
                    String thirdPrize = this.generateLottery();
                    if (!prize.contains(thirdPrize)) {
                        lottery.setThirdPrize(thirdPrize);
                        prize.add(thirdPrize);
                        break;
                    }
                }
                List<Integer> index = Lists.newArrayList();
                for (int i = 0; i < WorldGroupPurchasingLottery.LOTTERY_FAKE_TURN; i++) {
                    index.add(i);
                }
                Collections.shuffle(index);
                List<Integer> turnIndex = Lists.newArrayList();
                for (int i = 0; i < WorldGroupPurchasingLottery.LOTTERY_FAKE_TURN_COUNT; i++) {
                    turnIndex.add(i);
                }
                Map<Integer, Integer> lotteryCountConf =  conf.getLotteryCount();
                lottery.setFirstPrizeIndex(generatePrizeIndex(turnIndex, lotteryCountConf.get(GroupPurchasingLotteryType.FirstPrize.id()), index.get(0)));
                lottery.setSecondPrizeIndex(generatePrizeIndex(turnIndex, lotteryCountConf.get(GroupPurchasingLotteryType.SecondPrize.id()), index.get(1)));
                lottery.setThirdPrizeIndex(generatePrizeIndex(turnIndex, lotteryCountConf.get(GroupPurchasingLotteryType.ThirdPrize.id()), index.get(2)));
                this.storageManager.create(lottery);
            }
        }
    }
    
    private List<Integer> generatePrizeIndex(List<Integer> turnIndex, int count, int x) {
        List<Integer> pIndex = Lists.newArrayList();
        Collections.shuffle(turnIndex);
        for (int i = 0; i < count; i++) {
            int y = turnIndex.get(i);
            pIndex.add(WorldGroupPurchasingLottery.LOTTERY_FAKE_TURN * y + x);
        }
        return pIndex;
    }
    
    public GroupPurchasingLottery getLottery(long actId, int groupId) {
        List<GroupPurchasingLottery> lotteries = this.storageManager.query(GroupPurchasingLottery.class, actId);
        for (GroupPurchasingLottery lottery : lotteries) {
            if (lottery.getGroupId() == groupId) {
                return lottery;
            }
        }
        return null;
    }
    
    public Map<Long, GroupPurchasingActivityConf> getConfs() {
        return confMap;
    }
    
    public GroupPurchasingActivityConf getConf(long actId) {
        return confMap.get(actId);
    }
    
    public GroupPurchasingCrossServerReward getOrCreateGroupPurchasingCrossServerReward(long activityId, int serverId) {
        List<GroupPurchasingCrossServerReward> rewards = this.storageManager.query(GroupPurchasingCrossServerReward.class, serverId);
        for (GroupPurchasingCrossServerReward reward : rewards) {
            if (reward.getActId() == activityId) {
                return reward;
            }
        }
        GroupPurchasingCrossServerReward reward = new GroupPurchasingCrossServerReward();
        reward.setActId(activityId);
        reward.setServerId(serverId);
        this.storageManager.create(reward);
        return reward;
    }
    
    public GroupPurchasingCrossServerScore getOrCreateGroupPurchasingCrossServerScore(long activityId, int serverId) {
        GroupPurchasingActivityConf conf = this.getConf(activityId);
        List<GroupPurchasingCrossServerScore> scores = this.storageManager.query(GroupPurchasingCrossServerScore.class, serverId);
        for (GroupPurchasingCrossServerScore score : scores) {
            if (score.getActId() == activityId) {
                return score;
            }
        }
        GroupPurchasingCrossServerScore score = new GroupPurchasingCrossServerScore();
        score.setActId(activityId);
        score.setServerId(serverId);
        score.setGroupId(conf.getServerGroupMap().get(serverId));
        this.storageManager.create(score);
        return score;
    }
    
    public void update(GroupPurchasingCrossServerScore score) {
        this.storageManager.update(score);
    }
    
    public void update(GroupPurchasingCrossAllianceReward reward) {
        this.storageManager.update(reward);
    }
    
    public void update(GroupPurchasingCrossServerReward reward) {
        this.storageManager.update(reward);
    }
    
    public GroupPurchasingCrossAllianceReward getOrCreateGroupPurchasingAllianceReward(long activityId, long allianceId) {
        List<GroupPurchasingCrossAllianceReward> rewards = this.storageManager.query(GroupPurchasingCrossAllianceReward.class, allianceId);
        for (GroupPurchasingCrossAllianceReward reward : rewards) {
            if (reward.getActId() == activityId) {
                return reward;
            }
        }
        GroupPurchasingCrossAllianceReward reward = new GroupPurchasingCrossAllianceReward();
        reward.setActId(activityId);
        reward.setAllianceId(allianceId);
        this.storageManager.create(reward);
        return reward;
    }
    
    public GroupPurchasingCrossAllianceScore getOrCreateGroupPurchasingAllianceScore(long activityId, long allianceId, int serverId) {
        GroupPurchasingActivityConf conf = this.getConf(activityId);
        List<GroupPurchasingCrossAllianceScore> scores = this.storageManager.query(GroupPurchasingCrossAllianceScore.class, allianceId);
        for (GroupPurchasingCrossAllianceScore score : scores) {
            if (score.getActId() == activityId) {
                return score;
            }
        }
        LoggerService.debug("getOrCreateGroupPurchasingAllianceScore create new alliance score actId {} allianceid {}", activityId, allianceId);
        GroupPurchasingCrossAllianceScore score = new GroupPurchasingCrossAllianceScore();
        score.setActId(activityId);
        score.setAllianceId(allianceId);
        score.setGroupId(conf.getServerGroupMap().get(serverId));
        this.storageManager.create(score);
        return score;
    }
    
    public void update(GroupPurchasingCrossAllianceScore score) {
        this.storageManager.update(score);
    }
    
    public GroupPurchasingCrossUserScore getOrCreateGroupPurchasingUserScore(long activityId, long userId, long allianceId, int serverId) {
        GroupPurchasingActivityConf conf = this.getConf(activityId);
        List<GroupPurchasingCrossUserScore> scores = this.storageManager.query(GroupPurchasingCrossUserScore.class, userId);
        for (GroupPurchasingCrossUserScore score : scores) {
            if (score.getActId() == activityId) {
                return score;
            }
        }
        GroupPurchasingCrossUserScore score = new GroupPurchasingCrossUserScore();
        score.setActId(activityId);
        score.setUserId(userId);
        score.setGroupId(conf.getServerGroupMap().get(serverId));
        score.setAllianceId(allianceId);
        this.storageManager.create(score);
        return score;
    }
    
    public void update(GroupPurchasingCrossUserScore score) {
        this.storageManager.update(score);
    }
    
    public List<GroupPurchasingScoreOperate> findAllOperate(long actId) {
        return this.storageManager.query(GroupPurchasingScoreOperate.class, actId);
    }
    
    public GroupPurchasingAct findAct(long activityId) {        
        GroupPurchasingAct act = this.storageManager.get(GroupPurchasingAct.class, activityId);
        return act;
    }
    
    public void delete(GroupPurchasingScoreOperate op) {
        this.storageManager.delete(op);
    }
    
    public GroupPurchasingAchieve findAchieve(long actId, int groupId) {
        List<GroupPurchasingAchieve> achieves = this.storageManager.query(GroupPurchasingAchieve.class, actId);
        for (GroupPurchasingAchieve achieve : achieves) {
            if (achieve.getGroupId() == groupId) {
                return achieve;
            }
        }
        return null;
    }
    
    public GroupPurchasingAchieve getOrCreateGroupPurchasingAchieve(long actId, int groupId) {
        GroupPurchasingAchieve achieve = this.findAchieve(actId, groupId);
        if (achieve == null) {
            achieve = new GroupPurchasingAchieve();
            achieve.setActId(actId);
            achieve.setGroupId(groupId);
            achieve.setAllianceId(GroupPurchasingAchieve.NONE);
            achieve.setServerId(GroupPurchasingAchieve.NONE);
            achieve.setUserId(GroupPurchasingAchieve.NONE);
            this.create(achieve);
        }
        return achieve;
    }
    
    public void create(GroupPurchasingAchieve achieve) {
        this.storageManager.create(achieve);
    }
    
    public void update(GroupPurchasingAchieve achieve) {
        this.storageManager.update(achieve);
    }
    
    public List<GroupPurchasingLotteryResult> queryLotteryResult(long actId, int groupId) {
        List<GroupPurchasingLotteryResult> list = this.storageManager.query(GroupPurchasingLotteryResult.class, actId);
        List<GroupPurchasingLotteryResult> ret = Lists.newArrayList();
        for (GroupPurchasingLotteryResult l : list) {
            if (l.getGroupId() == groupId) {
                ret.add(l);
            }
        }
        return ret;
    }
    
    public void fillFirstPrize(long actId, int groupId) {
        List<GroupPurchasingLotteryResult> list = queryLotteryResult(actId, groupId);
        LoggerService.debug("fillFirstPrize act {} groupId {} list size {}", actId, groupId, list.size());
        if (list.size() < 50) {
            LoggerService.error("fillFirstPrize act {} groupId {} lottery keys not enough", actId, groupId);
            return;
        }
        List<GroupPurchasingLotteryResult> bak = list.stream().filter(r -> r.getLotteryType() == GroupPurchasingLotteryType.NONE).collect(Collectors.toList());
        Map<String, List<GroupPurchasingLotteryResult>> lrMap = bak.stream().collect(Collectors.groupingBy(GroupPurchasingLotteryResult::getLottery));
        Map<Integer, List<String>> lrCntMap = new TreeMap<Integer, List<String>>(new Comparator<Integer>() {

            @Override
            public int compare(Integer o1, Integer o2) {
                return o1.compareTo(o2);
            }
        });
        for (String lr : lrMap.keySet()) {
            int count = lrMap.get(lr).size();
            if (!lrCntMap.containsKey(count)) {
                List<String> lrs = Lists.newArrayList(lr);
                lrCntMap.put(count, lrs);
            } else {
                List<String> lrs = lrCntMap.get(count);
                lrs.add(lr);
            }
        }
        if (lrCntMap.size() == 0) {
            LoggerService.error("fillFirstPrize act {} groupId {} lottery keys lrCntMap not enough", actId, groupId);
            return;
        }
        Iterator<Integer> it = lrCntMap.keySet().iterator();
        int minDupCnt = it.next();
        if (minDupCnt > 2) {
            LoggerService.error("fillFirstPrize act {} groupId {} min duplicate lottery key {} {}", actId, groupId, minDupCnt, lrCntMap.get(minDupCnt).toString());
            return;
        }
        List<String> lotterys = lrCntMap.get(minDupCnt);
        String lottery = lotterys.get(MathUtils.randomInt(lotterys.size()));
        for (GroupPurchasingLotteryResult r : list) {
            if (r.getLottery().equals(lottery)) {
                r.setLotteryType(GroupPurchasingLotteryType.FirstPrize);
                this.update(r);
            }
        }
        
        GroupPurchasingLottery entry = this.getLottery(actId, groupId);
        entry.setFirstPrize(lottery);
        this.update(entry);
    }
    
    public void update(GroupPurchasingLotteryResult result) {
        this.storageManager.update(result);
    }
    
    public void update(GroupPurchasingLottery lottery) {
        this.storageManager.update(lottery);
    }
    
    public int getLotteryResultCount(long actId, int groupId, int lotteryType) {
        List<GroupPurchasingLotteryResult> list = queryLotteryResult(actId, groupId);
        int count = 0;
        for (GroupPurchasingLotteryResult r : list) {
            if (r.getLotteryType().id() == lotteryType) {
                count++;
            }
        }
        return count;
    }
    
    public GroupPurchasingLotteryResult getLotterResult(long actId, long userId) {
        List<GroupPurchasingLotteryResult> list = this.storageManager.query(GroupPurchasingLotteryResult.class, actId);
        for (GroupPurchasingLotteryResult l : list) {
            if (l.getUserId() == userId) {
                return l;
            }
        }
        return null;
    }
    
    public void create(GroupPurchasingLotteryResult result) {
        this.storageManager.create(result);
    }
    
    public final static String[] chars = new String[] { "0", "1", "2", "3", "4", "5",  
            "6", "7", "8", "9" };
    
    public final static Set<String> lottery = Sets.newHashSet("01234567", "23153456", "57686781");
    
    public String generateLottery() {
        StringBuffer buffer = new StringBuffer();
        String uuid = UUID.randomUUID().toString().replace("-", "");
        for (int i = 0; i < 8; i++) {
            String str = uuid.substring(i * 4, i * 4 + 4);
            int x = Integer.parseInt(str, 16);
            buffer.append(chars[x % 0x0A]);
        }
        return buffer.toString();
    }
    
    public static String testGenerateLottery() {
        StringBuffer buffer = new StringBuffer();
        String uuid = UUID.randomUUID().toString().replace("-", "");
        for (int i = 0; i < 8; i++) {
            String str = uuid.substring(i * 4, i * 4 + 4);
            int x = Integer.parseInt(str, 16);
            buffer.append(chars[x % 0x0A]);
        }
        return buffer.toString();
    }
    
    public static void main(String[] args) {
        int count = 1000000;
        int fail = 0;
        for (int i = 0; i < count; i ++) {
            boolean succ = false;
            for (int j = 0; j < 100; j++) {
                String key = testGenerateLottery();
                if (!lottery.contains(key)) {
                    succ = true;
                    break;
                }
            }
            if (!succ) {
                fail++;
                System.out.println("generate fail");
            }
        }
        System.out.println("finaly fail :" + fail);
    }
}
