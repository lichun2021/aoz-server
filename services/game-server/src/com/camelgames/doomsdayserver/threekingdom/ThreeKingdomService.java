package com.camelgames.doomsdayserver.threekingdom;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.OperateTkWarLogType;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomMailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TkWarItem;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.oplog.OperateTkWarLog;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.TkHuntTreasurePaymentConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGBreakConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGInspireConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureDataMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureExchangeDataMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKUpdateAlliUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTkHuntTreasure;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTkOpenHuntTreasure;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTkQueryHuntTreasureInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTkQueryHuntTreasureUntakeRwds;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTkUserKill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTkUserKillList;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBreakLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomDefendFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomFinalRankData;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomInspire;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomItemTakeEffect;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomRetreatItem;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserActScore;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarUser;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.ThreeKingdomInspireLog;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.ThreeKingdomInspireUser;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkHuntTreasureUser;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkKillRank;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkUserKillData;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkWarShop;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkWarUserScore;
import com.camelgames.doomsdayserver.threekingdom.schedules.CheckTkWarTickerEvent;
import com.camelgames.doomsdayserver.threekingdom.schedules.LoadThreeKingdomInitDataEvent;
import com.camelgames.doomsdayserver.threekingdom.schedules.ThreeKingdomUpdateAlliUserDataEvent;
import com.camelgames.doomsdayserver.threekingdom.schedules.TkKillTikerEvent;
import com.camelgames.doomsdayserver.threekingdom.schedules.TkPosTickerEvent;
import com.camelgames.doomsdayserver.threekingdom.schedules.TkWarScoreTikerEvent;
import com.camelgames.doomsdayserver.threekingdom.schedules.UpdateThreeKingdomActServerEvent;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKAllianceField;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKBreakLog;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKInspireAlli;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKInspireEffect;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKWarFormation;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkFinalRank;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarAlliMsg;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarField;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarItem;
import com.camelgames.doomsdayserver.valleywar.schedules.LeaveAllianceEvent;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class ThreeKingdomService {

    public static ThreeKingdomService instance = new ThreeKingdomService();

    private Map<Integer, List<ViewAlliance>> rankInfoByGroupId = new ConcurrentHashMap<Integer, List<ViewAlliance>>();
    private Map<Integer, Long> rankInfoRefTime = new ConcurrentHashMap<Integer, Long>();

    private Map<Integer, List<ViewAlliance>> finalAlliRankListCacheByGroupId = Maps.newConcurrentMap();
    private Map<Integer, Long> finalAlliRankListCacheTimeByGroupId = Maps.newConcurrentMap();

    private Map<Integer, List<ViewTkFinalRank>> finalAlliRankList = Maps.newConcurrentMap();
    private Map<Integer, Long> finalAlliRankListCacheTime = Maps.newConcurrentMap();

    private Map<String, List<ViewTkFinalRank>> finalHisRankListCacheByGroupIdAndP = Maps.newConcurrentMap();
    private Map<String, Long> finalHisAlliRankListCacheTimeByGroupIdAndP = Maps.newConcurrentMap();

    private Map<Integer, List<ViewUserSimple>> personalHonorRankListCacheByGroupId = Maps.newConcurrentMap();
    private Map<Integer, Long> personalHonorRankListCacheTimeByGroupId = Maps.newConcurrentMap();

    private Map<Long, TkKillRank> userKillRankListCacheByWarId = Maps.newConcurrentMap();
    private Map<Long, Long> userKillListCacheTimeByWarId = Maps.newConcurrentMap();


    private Map<Long, Map<Long, Integer>> inspireUserMap = new ConcurrentHashMap<Long, Map<Long, Integer>>();
    private Map<Long, Long> inspireUserRefTime = new ConcurrentHashMap<>();

    private Map<Long, List<ViewTKBreakLog>> breakLogs = new ConcurrentHashMap<>();
    private Map<Long, Long> breakLogRefTime = new ConcurrentHashMap<>();


    protected GameStorageManager storageManager;

    public ThreeKingdomService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void onBootstrap() {
        Integer configIntercal = SystemConfigService.instance.getTkCheckSecond();
        ThreeKingdomDataManager.instance.loadInitData();

        ScheduleEventManager.instance.submitWithFixedDelay(new LoadThreeKingdomInitDataEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateThreeKingdomActServerEvent(), Time.Minute, configIntercal==null?Time.Minute:Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckTkWarTickerEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new TkPosTickerEvent(), Time.Minute, Time.Minute);
        long delay = 5000l;
        long killDelay = 10000l;

        if (configIntercal == null) {
            delay = getStartTickerTime(15) - Time.nowLong();
            killDelay = getStartTickerTime(45) - Time.nowLong();
        } else {
            delay = configIntercal * 1000l;
            killDelay = (configIntercal + 2) * 1000l;
        }
        ScheduleEventManager.instance.submit(new TkWarScoreTikerEvent(delay));
        ScheduleEventManager.instance.submit(new TkKillTikerEvent(killDelay));
    }

    private long getStartTickerTime(int offset) {
        long now = Time.nowLong();
        long startOfTime = Time.startOfDay(now);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(startOfTime);
        calendar.add(Calendar.MINUTE, offset);
        long startTime = calendar.getTimeInMillis();
        while (startTime < now) {
            calendar.add(Calendar.HOUR, 1);
            startTime = calendar.getTimeInMillis();
        }
        return startTime;
    }

    public void syncAct() {
        List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : users) {
            syncAct(userId);
        }
    }

    public void syncAct(long userId) {
        List<ActivityExhibitionItem> items = ThreeKingdomActivityManager.instance.getValidActivityExhibitionItems(userId);
        for (ActivityExhibitionItem item : items) {
            CommonResponse.addUpdateView(userId, item);
        }
    }

    public List<ViewTkWarField> getTkBattleInfo(UserInfo user) {
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();

        List<Map> warList = ThreeKingdomDbToolManager.instance.getCurrentWarIdList(user.getAllianceId(), act.getActId());
        Map<String, ViewTkWarField> fieldMap = Maps.newHashMap();
        warList.forEach(idMap -> {
            long warId = ((Number) idMap.get("id")).longValue();
            addWarField(act, fieldMap, warId);
        });

        return Lists.newArrayList(fieldMap.values());
    }

    private void addWarField(ThreeKingdomAct act, Map<String, ViewTkWarField> fieldMap, Long warId) {
        ThreeKingdomWar war = ThreeKingdomDbToolManager.instance.findWar(warId);
        List<ThreeKingdomWarRealm> realmList = ThreeKingdomDbToolManager.instance.findWarRealm(warId);

        ViewTkWarField field = new ViewTkWarField();
        realmList = realmList.stream().sorted(
                Comparator.comparing(ThreeKingdomWarRealm::getAtkScore, Comparator.reverseOrder())
                .thenComparing(ThreeKingdomWarRealm::getAtkMemberCount)
                .thenComparing(ThreeKingdomWarRealm::getAtkLostCount))
                .collect(Collectors.toList());
        int realmSize = realmList.size();
        for (int i = 0; i < realmSize; i++) {
            ThreeKingdomAlliInfo atkAlli = ThreeKingdomDbToolManager.instance.findAlli(realmList.get(i).getAttAllianceId());
            ViewTkWarAlliMsg msg = new ViewTkWarAlliMsg();
            msg.id = atkAlli.getId();
            msg.shortName = atkAlli.getShortName();
            msg.name = atkAlli.getName();
            msg.flag = getAllianceCustomFlagStr(atkAlli.getFlag(), atkAlli.getCustomFlag(), atkAlli.getCustomFlagEffect());
            msg.serverId = atkAlli.getServerId();
            msg.power = atkAlli.getPower();
            msg.attScore = realmList.get(i).getAtkScore();
            msg.attMemberCount = realmList.get(i).getAtkMemberCount();
            msg.attLostCount = realmList.get(i).getAtkLostCount();
            msg.rankIndex = realmList.get(i).getIdx();
            field.tkWarAlliMsgs.add(msg);
        }


        field.warId = warId;
        field.startTime = war.getStartTime();
        field.endTime = war.getEndTime();
        field.threeKingdomStatus = act.getActStatus(field.startTime).id();
        fieldMap.put(String.valueOf(war.getId()), field);
    }

    public int getIslandId(int nodeId) {
        return (nodeId - 1) / 16;
    }

    private List<ThreeKingdomWarNode> getNodesByIslandId(List<ThreeKingdomWarNode> nodes, long defendAllianceId, int islandId) {
        List<ThreeKingdomWarNode> resultNodes = Lists.newArrayList();

        for(ThreeKingdomWarNode n : nodes) {
            if(getIslandId(n.getNodeId()) == islandId && n.getDefAlliId() == defendAllianceId) {
                resultNodes.add(n);
            }
        }
        return resultNodes;
    }

    public int getFocusItemCount(List<ThreeKingdomWarNode> nodes, long defendAllianceId, int islandId) {
        int count = 0;
        List<ThreeKingdomWarNode> inodes = getNodesByIslandId(nodes, defendAllianceId, islandId);
        for(ThreeKingdomWarNode node : inodes) {
            if(node.getItemId() == GlobalType.tkFocusItem.id()) {
                count ++;
            }
        }
        return count;
    }

    public List<ViewTKAllianceField> getTKFieldInfo(Long alliId, long warId) {
        List<ViewTKAllianceField> list = Lists.newArrayList();
        List<ThreeKingdomWarRealm> matches = ThreeKingdomDbToolManager.instance.findWarRealm(warId);
        Map<Integer, Long> alliIds = Maps.newHashMap();
        ThreeKingdomWarRealm match = null;
        for (ThreeKingdomWarRealm m : matches) {
            if (m.getAttAllianceId() == alliId) {
                match = m;
            }
            alliIds.put(m.getIdx(), m.getAttAllianceId());
        }

        Map<Long, Map<Integer, Integer>> spyMap = ThreeKingdomDbToolManager.instance.findSpyInfo(match.getId());

        List<ThreeKingdomWarNode> nodeList = ThreeKingdomDbToolManager.instance.findWarNodes(match.getId());

        int atkIdx = match.getIdx();
        for (int i = 1; i <= 2; i++) {
            long defAlliId = alliIds.get((atkIdx + i) % 3);
            ViewTKAllianceField field = new ViewTKAllianceField();
            ThreeKingdomInspire inspire = ThreeKingdomDbToolManager.instance.findInspire(match.getActId(), defAlliId);
            field.allianceId = defAlliId;
            for (ThreeKingdomWarNode node : nodeList) {
                if (node.getDefAlliId() == defAlliId) {
                    ViewTKWarFormation view = new ViewTKWarFormation();
                    view.nodeId = node.getNodeId();
                    view.battled = node.getDefCount() > 0;
                    view.fail = node.getWinUserId() == 0;
                    boolean spied = spyMap.containsKey(defAlliId) && spyMap.get(defAlliId).containsKey(node.getNodeId());
                    if (node.getDefUserId() > 0 && spied) {
                        view.allSoldiers = GameUtility.convertMapToIntList(node.getOldSoliders());
                        view.soldiers = GameUtility.convertMapToIntList(node.getNewSoliders());
                        view.killSoldiers = GameUtility.convertMapToIntList(node.getKillSoliders());
                        view.defCount = node.getDefCount();
                        view.buffList = node.getBuffList();
                        view.itemBuffs = new ArrayList<Integer>();
                        view.titanBattleInfo = node.getTitanBattleInfo();
                        view.titanSkinInfo = node.getTitanSkinInfo();
                        view.techs = node.getTechs();
                        if (inspire != null) {
                            view.inspire = inspire.getBuffActiveLevel();
                            view.destroy = inspire.getDebuffActiveLevel();
                        }
                        if (node.getItemId() > 0) {
                            view.itemBuffs.add(node.getItemId());
                        }
                        view.inheritCount = node.getInheritCount();
                        view.focusCount = getFocusItemCount(nodeList, defAlliId, getIslandId(node.getNodeId()));
                        com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo userInfo = ThreeKingdomDbToolManager.instance.findUser(node.getDefUserId());
                        if (userInfo != null) {
                            view.userId = node.getDefUserId();
                            view.name = userInfo.getName();
                            int power = node.getPower();
                            view.power = power;
                            view.icon = userInfo.getSystemIcon();
                            view.customIcon = userInfo.getCustomIcon();
                        }
                    }
                    view.spy = spied;
                    view.nodeOpen = node.getNodeOpen();
                    ThreeKingdomLuckyDice dice = ThreeKingdomDbToolManager.instance.findLuckyDiceByNode(match.getId(), node.getDefAlliId(), node.getNodeId());
                    if (dice != null) {
                        view.luckyDice = dice.toView();
                    }
                    field.list.add(view);
                }
            }
            list.add(field);
        }
        return list;
    }

    public Map<Long, Integer> getInspireUsers(ThreeKingdomAct act, UserInfo user) {
        if (inspireUserMap.containsKey(user.getAllianceId()) && inspireUserRefTime.get(user.getAllianceId()) >= Time.nowLong() - 5 * Time.Second) {
            return inspireUserMap.get(user.getAllianceId());
        }
        List<ThreeKingdomInspireUser> lst = ThreeKingdomService.instance.findInspireUsers(act.getActId(), user.getAllianceId());
        Map<Long, Integer> ret = Maps.newHashMap();
        for (ThreeKingdomInspireUser vu : lst) {
            if (vu.getTotal() > 0) {
                ret.put(vu.getUserId(), vu.getTotal());
            }
        }
        inspireUserMap.put(user.getAllianceId(), ret);
        inspireUserRefTime.put(user.getAllianceId(), Time.nowLong());
        return ret;
    }


    public TkKillRank getUserKillRankListWithAlliId(long warId, long myUid) {
        ThreeKingdomWar war = ThreeKingdomDbToolManager.instance.findWar(warId);
        Assertion.isTrue(war != null, RPCErrorType.ErrorValleyStatusChanged, "war %d not exists", warId);


        if (userKillRankListCacheByWarId.containsKey(warId) && userKillListCacheTimeByWarId.get(warId) >= Time.nowLong() - 1 * Time.Minute) {
            return userKillRankListCacheByWarId.get(warId);
        }

        TkKillRank tkKillRank = new TkKillRank();
        List<ThreeKingdomWarRealm> realmList = ThreeKingdomDbToolManager.instance.findWarRealm(warId);
        List<ViewTkUserKillList> respUserKillList = Lists.newArrayList();
        for (ThreeKingdomWarRealm r : realmList) {
            genRankViewList(respUserKillList, r);
        }

        tkKillRank.ranks = respUserKillList;

        userKillListCacheTimeByWarId.put(warId, Time.nowLong());
        userKillRankListCacheByWarId.put(warId, tkKillRank);

        return tkKillRank;
    }
    private void genRankViewList(List<ViewTkUserKillList> respUserKillList, ThreeKingdomWarRealm r) {
        List<Map> resultMap = ThreeKingdomDbToolManager.instance.queryWarUserKillRankList(r.getWarId(), r.getAttAllianceId());
        List<TkUserKillData> tkUserKillDatas = Lists.newArrayList();
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            TkUserKillData userKillData = new TkUserKillData();
            long userId = ((Number) resultItem.get("id")).longValue();
            ThreeKingdomWarUser warUser = ThreeKingdomDbToolManager.instance.findThreeKingdomWarUser(userId, r.getWarId());

            Map<Integer, Integer> oldSolMap = GameUtility.parseTypeCountStringToMap((String) resultItem.get("old_sol"));
            Map<Integer, Integer> newSolMap = GameUtility.parseTypeCountStringToMap((String) resultItem.get("new_sol"));
            Map<Integer, Integer> killSolMap = GameUtility.parseTypeCountStringToMap((String) resultItem.get("kill_sol"));
            userKillData.setSoldierNum(warUser!=null?warUser.getMaxSoldierPop():WarriorConfManager.getInstance().getWarriorPopulation(oldSolMap));
            userKillData.setCurSoldierNum(WarriorConfManager.getInstance().getWarriorPopulation(newSolMap));
            userKillData.setCommnRankScore(WarriorConfManager.getInstance().getWarriorPopulation(killSolMap));
            
            if(!r.getAtkMemberList().contains(userId)) {
            	continue;
            }
            userKillData.setId(userId);
            userKillData.setName((String) resultItem.get("name"));
            userKillData.setLang(((Number) resultItem.get("language")).intValue());
            userKillData.setIcon(((Number) resultItem.get("icon")).longValue());
            userKillData.setCustomIcon(((Number) resultItem.get("customIcon")).longValue());
            userKillData.setServerId(((Number) resultItem.get("server_id")).intValue());
            userKillData.setKingdomMemberGidSimple(((Number) resultItem.get("kingdom_member_gid")).intValue());
            userKillData.setIconBox(((Number) resultItem.get("icon_box")).intValue());

            userKillData.setAllianceId(((Number) resultItem.get("alli_id")).longValue());
            userKillData.setAllianceFullName((String) resultItem.get("alli_name"));
            userKillData.setAllianceShortName((String) resultItem.get("alli_short_name"));
            String flag = (String) resultItem.get("alli_flag");
            long customFlag = ((Number) resultItem.get("alli_cus_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("alli_cus_flag_effect")).intValue();
            userKillData.setAllianceFlag(this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect));
            tkUserKillDatas.add(userKillData);
        }

        List<TkUserKillData> aKillDatas = tkUserKillDatas.stream()
                .sorted(Comparator.comparing(TkUserKillData::getCommnRankScore, Comparator.reverseOrder())
                              .thenComparing(TkUserKillData::getSoldierNum, Comparator.reverseOrder())
                              .thenComparing(TkUserKillData::getId, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        List<ViewTkUserKill> vtukList = Lists.newArrayList();
        for (int i = 0; i < aKillDatas.size(); i++) {
            TkUserKillData k = aKillDatas.get(i);
            ViewUserSimple ve = new ViewUserSimple();
            ve.id = k.getId();
            ve.name = k.getName();
            ve.language = k.getLang();
            ve.icon = k.getIcon();
            ve.customIcon = k.getCustomIcon();
            ve.serverId = k.getServerId();
            ve.iconBox = k.getIconBox();
            ve.allianceId = k.getAllianceId();
            ve.allianceFullName = k.getAllianceFullName();
            ve.allianceShortName = k.getAllianceShortName();
            ve.allianceFlag = k.getAllianceFlag();
            ve.commnRankScore = k.getCommnRankScore();
            ve.commonRankIndex = i + 1;

            ViewTkUserKill vtuk = new ViewTkUserKill();
            vtuk.userInfo = ve;
            vtuk.currentSolider = k.getCurSoldierNum();
            vtuk.maxSolider = k.getSoldierNum();
            vtuk.attackNode = true;

            vtukList.add(vtuk);
        }


        ThreeKingdomAlliInfo alliInfo = ThreeKingdomDbToolManager.instance.findAlli(r.getAttAllianceId());
        ViewTkUserKillList vtuks = new ViewTkUserKillList();
        vtuks.tkUserKillList = vtukList;
        vtuks.alliShortName = alliInfo != null ? alliInfo.getShortName() : "";
        vtuks.alliName = alliInfo != null ? alliInfo.getName() : "";
        vtuks.alliSid = alliInfo != null ? alliInfo.getServerId() : -1;
        vtuks.alliId = alliInfo != null ? alliInfo.getId() : 0L;
        vtuks.totalAttackCount = vtukList.size();
        respUserKillList.add(vtuks);
    }

    public List<ViewAlliance> getRankList(ThreeKingdomAct act, int groupId, int serverGroup, boolean rankMail) {
        if (rankInfoRefTime.containsKey(groupId) && rankInfoRefTime.get(groupId) >= Time.nowLong() - 1 * Time.Minute && !rankMail) {
            return rankInfoByGroupId.get(groupId);
        }

        List<ViewAlliance> list = Lists.newArrayList();
        List<Long> stList = Lists.newArrayList();
        stList.addAll(act.getGroupStageDays());
        String startTimesArr = GameUtility.convertListToString(stList);
        List<Map> resultMap = ThreeKingdomDbToolManager.instance.queryThreeKingdomGroupRankList(act.getActId(), groupId, startTimesArr, serverGroup);
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewAlliance view = new ViewAlliance();
            view.id = ((Number) resultItem.get("id")).longValue();
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            view.shortName = (String) resultItem.get("short_name");
            view.name = (String) resultItem.get("name");
            view.commonRankIndex = i + 1;
            view.commnRankScore = ((Number) resultItem.get("s")).longValue();
            view.memberCount = ((Number) resultItem.get("member_count")).intValue();
            view.power = ((Number) resultItem.get("power")).longValue();
            String flag = (String) resultItem.get("flag");
            long customFlag = ((Number) resultItem.get("custom_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("custom_flag_effect")).intValue();
            view.flag = this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect);
            list.add(view);
        }
        if (!rankMail) {
            rankInfoRefTime.put(groupId, Time.nowLong());
            rankInfoByGroupId.put(groupId, list);
        }

        return list;
    }

    public List<ViewAlliance> getFinalRankList(ThreeKingdomAct act, int groupId) {

        if (finalAlliRankListCacheTimeByGroupId.containsKey(groupId) && finalAlliRankListCacheTimeByGroupId.get(groupId) >= Time.nowLong() - 1 * Time.Minute) {
            return finalAlliRankListCacheByGroupId.get(groupId);
        }

        List<ViewAlliance> list = Lists.newArrayList();
        List<Map> resultMap = ThreeKingdomDbToolManager.instance.queryThreeKingdomFinalRankList(act.getActId(), groupId);
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewAlliance view = new ViewAlliance();
            view.id = ((Number) resultItem.get("id")).longValue();
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            view.shortName = (String) resultItem.get("short_name");
            view.name = (String) resultItem.get("name");
            view.commonRankIndex = i + 1;
            view.commnRankScore = ((Number) resultItem.get("s")).longValue();
            view.memberCount = ((Number) resultItem.get("member_count")).intValue();
            view.power = ((Number) resultItem.get("power")).longValue();
            view.crossWarScore = ((Number) resultItem.get("final_group_id")).intValue();
            String flag = (String) resultItem.get("flag");
            long customFlag = ((Number) resultItem.get("custom_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("custom_flag_effect")).intValue();
            view.flag = this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect);
            list.add(view);
        }
        finalAlliRankListCacheTimeByGroupId.put(groupId, Time.nowLong());
        finalAlliRankListCacheByGroupId.put(groupId, list);

        return list;
    }

    public List<ViewTkFinalRank> getFinalRankListGroup(ThreeKingdomAct act, int groupId) {
        if (finalAlliRankListCacheTime.containsKey(groupId) && finalAlliRankListCacheTime.get(groupId) >= Time.nowLong() - 1 * Time.Minute) {
            return finalAlliRankList.get(groupId);
        }

        List<ViewTkFinalRank> list = Lists.newArrayList();
        List<ThreeKingdomFinalRankData> ds = Lists.newArrayList();
        List<Map> resultMap = ThreeKingdomDbToolManager.instance.queryThreeKingdomFinalRankList(act.getActId(), groupId);
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewAlliance view = new ViewAlliance();
            view.id = ((Number) resultItem.get("id")).longValue();
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            view.shortName = (String) resultItem.get("short_name");
            view.name = (String) resultItem.get("name");
            view.commonRankIndex = i + 1;
            view.commnRankScore = ((Number) resultItem.get("s")).longValue();
            view.memberCount = ((Number) resultItem.get("member_count")).intValue();
            view.power = ((Number) resultItem.get("power")).longValue();
            view.crossWarScore = ((Number) resultItem.get("final_group_id")).intValue();
            String flag = (String) resultItem.get("flag");
            long customFlag = ((Number) resultItem.get("custom_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("custom_flag_effect")).intValue();
            view.flag = this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect);

            ThreeKingdomFinalRankData d = new ThreeKingdomFinalRankData();
            d.copyFromView(view);
            ds.add(d);
        }
        Map<Integer, List<ThreeKingdomFinalRankData>> dataMap = ds.stream().collect(Collectors.groupingBy(ThreeKingdomFinalRankData::getFinalGroupId));

        genFinalRankView(list, dataMap);

        Collections.sort(list, new Comparator<ViewTkFinalRank>() {
            @Override
            public int compare(ViewTkFinalRank o1, ViewTkFinalRank o2) {
                return Long.compare(o2.getMaxScore(), o1.getMaxScore());
            }
        });
        finalAlliRankListCacheTime.put(groupId, Time.nowLong());
        finalAlliRankList.put(groupId, list);

        return list;
    }

    public List<ViewTkFinalRank> getHisFinalRankList(ThreeKingdomAct act, int groupId, int period) {

        String key = String.format("%s-%s", groupId, period);
        if (finalHisRankListCacheByGroupIdAndP.containsKey(key) && finalHisAlliRankListCacheTimeByGroupIdAndP.get(key) >= Time.nowLong() - 1 * Time.Minute) {
            return finalHisRankListCacheByGroupIdAndP.get(key);
        }
        List<ViewTkFinalRank> tkfhrs = Lists.newArrayList();
        List<ThreeKingdomFinalRankData> finalRankDataList = ThreeKingdomDbToolManager.instance.queryHisTkFinalRankList(act.getActId(), groupId, period);

        Map<Integer, List<ThreeKingdomFinalRankData>> hisFinalRankMap = finalRankDataList.stream().collect(Collectors.groupingBy(ThreeKingdomFinalRankData::getFinalGroupId));
        genFinalRankView(tkfhrs, hisFinalRankMap);
        Collections.sort(tkfhrs, new Comparator<ViewTkFinalRank>() {
            @Override
            public int compare(ViewTkFinalRank o1, ViewTkFinalRank o2) {

                return Long.compare(o2.getMaxScore(), o1.getMaxScore());

            }
        });

        finalHisAlliRankListCacheTimeByGroupIdAndP.put(key, Time.nowLong());
        finalHisRankListCacheByGroupIdAndP.put(key, tkfhrs);

        return tkfhrs;
    }

    private void genFinalRankView(List<ViewTkFinalRank> tkfhrs, Map<Integer, List<ThreeKingdomFinalRankData>> hisFinalRankMap) {
        for (Entry<Integer, List<ThreeKingdomFinalRankData>> e : hisFinalRankMap.entrySet()) {
            ViewTkFinalRank vtfhr = new ViewTkFinalRank();
            List<ViewAlliance> vas = Lists.newArrayList();
            List<ThreeKingdomFinalRankData> tkfrds = e.getValue().stream().sorted(Comparator.comparingLong(ThreeKingdomFinalRankData::getCommnRankScore).reversed()).collect(Collectors.toList());
            for (ThreeKingdomFinalRankData d : tkfrds) {
                vas.add(d.toView());
            }
            vtfhr.viewAlliances = vas;
            tkfhrs.add(vtfhr);
        }
    }

    public List<ViewUserSimple> getPersonalHornorRankList(ThreeKingdomAct act, int groupId, int rankNum) {

        if (personalHonorRankListCacheByGroupId.containsKey(groupId) && personalHonorRankListCacheTimeByGroupId.get(groupId) >= Time.nowLong() - 1 * Time.Minute) {
            return personalHonorRankListCacheByGroupId.get(groupId);
        }

        List<ViewUserSimple> list = Lists.newArrayList();
        List<Map> resultMap = ThreeKingdomDbToolManager.instance.queryPersonalHonorRankList(act.getActId(), groupId, rankNum);
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewUserSimple view = new ViewUserSimple();
            view.id = ((Number) resultItem.get("id")).longValue();
            view.name = (String) resultItem.get("name");
            view.language = ((Number) resultItem.get("language")).intValue();
            view.icon = ((Number) resultItem.get("icon")).longValue();
            view.customIcon = ((Number) resultItem.get("customIcon")).longValue();
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            view.kingdomMemberGidSimple = ((Number) resultItem.get("kingdom_member_gid")).intValue();
            view.iconBox = ((Number) resultItem.get("icon_box")).intValue();
            view.allianceId = ((Number) resultItem.get("alli_id")).longValue();
            view.allianceFullName = (String) resultItem.get("alli_name");
            view.allianceShortName = (String) resultItem.get("alli_short_name");
            String flag = (String) resultItem.get("alli_flag");
            long customFlag = ((Number) resultItem.get("alli_cus_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("alli_cus_flag_effect")).intValue();
            view.allianceFlag = this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect);
            view.commnRankScore = ((Number) resultItem.get("score")).longValue();
            view.commonRankIndex = i + 1;
            list.add(view);
        }
        personalHonorRankListCacheTimeByGroupId.put(groupId, Time.nowLong());
        personalHonorRankListCacheByGroupId.put(groupId, list);

        return list;
    }

    public String getAllianceCustomFlagStr(String flag, long customFlag, int customFlagEffect) {
        if (customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : customFlagEffect;
            return flag + ";" + customFlag + "," + flagEffect;
        }
        return flag;
    }

    public void checkPrepareTime(ThreeKingdomAct act) {
        Assertion.isTrue(act.isSettle(), RPCErrorType.ErrorValleyWithinOneHour, "act %d not settle", act.getActId());
    }

    public void updateAlliUserData(UserInfo user) {
        RPCTKUpdateAlliUserData.Request r = new RPCTKUpdateAlliUserData.Request();
        r.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        r.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());

        ThreeKingdomUpdateAlliUserDataEvent ent = new ThreeKingdomUpdateAlliUserDataEvent(10 * Time.Minute, user.getId(), r);
        if (ScheduleEventManager.instance.hasFuture(ent.getId())) {
            return;
        }
        ScheduleEventManager.instance.submit(ent);
    }

    public void tkWarRetreatItem() {
        List<ThreeKingdomRetreatItem> list = ThreeKingdomDbToolManager.instance.tkWarRetreatItemList();
        List<Long> ids = Lists.newArrayList();
        for (ThreeKingdomRetreatItem item : list) {
            ids.add(item.getId());
            UserInfo user = AccountService.instance.getUserInfo(item.getUserId());
            if (user == null || !user.isLocalUser()) {
                continue;
            }
            ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(item.getActId());
            if (conf != null) {
                item.setRetreat(true);
                ThreeKingdomMailManager.repatriateItemMail(item.getUserId(), conf, item.getGid(), item.getLevel(), IdEnum.get(ThreeKingdomMailType.class, item.getFtype()), item.getOperateUserName(), item.getNodeId());
            }
        }
        if (ids.size() != 0) {
            ThreeKingdomDbToolManager.instance.getWriteDbTool().executeUpdate("update " + ThreeKingdomRetreatItem.EntryTableName + " set retreat=1 where id in (" + GameUtility.convertListToString(ids)
                    + ")", new Object[]{});
        }

    }

    public void leaveAlliance(long allianceId, long userId) {
        ScheduleEventManager.instance.submit(new LeaveAllianceEvent(allianceId, userId));
    }

    public List<TkWarItem> findThreeKingdomWarItem(long userId) {
        return this.storageManager.query(TkWarItem.class, userId);
    }

    public void createLocalDBEntry(EntryObject entry) {
        this.storageManager.create(entry);
    }

    public void updateLocalDBEntry(EntryObject entry) {
        this.storageManager.update(entry);
    }


    public void createTkWarItem(TkWarItem item) {
        this.storageManager.create(item);
        CommonResponse.addCreateView(item.getUserId(), item.toView());
    }

    public void updateTkWarItem(TkWarItem item) {
        this.storageManager.update(item);
        CommonResponse.addUpdateView(item.getUserId(), item.toView());
    }

    public void deleteTkWarItem(TkWarItem item) {
        this.storageManager.delete(item);
        CommonResponse.addDeleteView(item.getUserId(), ViewTkWarItem.class, item.getId());
    }

    public TkWarItem findTkWarItem(long userId, int gid) {
        List<TkWarItem> items = findThreeKingdomWarItem(userId);
        for (TkWarItem item : items) {
            if (item.getGid() == gid) {
                return item;
            }
        }
        return null;
    }

    public TkWarShop findTkWarShop(long userId) {
        TkWarShop shop = this.storageManager.getCross(TkWarShop.class, userId);
        if (shop == null) {
            shop = new TkWarShop();
            shop.setUserId(userId);
            shop.setRefreshCount(0);
            shop.refresh();
            this.createLocalDBEntry(shop);
        }
        return shop;
    }

    public List<ThreeKingdomInspireUser> findInspireUsers(long activityId, long allianceId) {
        return this.storageManager.getDbTool().findBy(ThreeKingdomInspireUser.class, new String[]{"act_id", "alli_id"},
                new Object[]{activityId, allianceId});
    }

    public ThreeKingdomUserInfo findThreeKingdomWarUserInfo(long activityId, long userId, long warId) {
        List<ThreeKingdomUserInfo> userInfoList = this.storageManager.query(ThreeKingdomUserInfo.class, userId);
        ThreeKingdomUserInfo tkUserInfo = userInfoList.stream().filter(ent -> ent.getActivityId() == activityId).findFirst().orElse(null);
        if (tkUserInfo != null && tkUserInfo.getWarId() != warId) {
            tkUserInfo.setWarId(warId);
            tkUserInfo.setContinuousKillTip(0l);
            tkUserInfo.getIslandDestroyedTips().clear();
            updateLocalDBEntry(tkUserInfo);
        }
        return tkUserInfo;
    }

    public ThreeKingdomUserInfo findOrCreateThreeKingdomWarUserInfo(long activityId, long warId, long userId) {
        ThreeKingdomUserInfo warUserInfo = findThreeKingdomWarUserInfo(activityId, userId, warId);
        if (warUserInfo == null) {
            warUserInfo = new ThreeKingdomUserInfo();
            warUserInfo.setWarId(warId);
            warUserInfo.setUserId(userId);
            warUserInfo.setActivityId(activityId);
            createLocalDBEntry(warUserInfo);
        }
        return warUserInfo;
    }

    public void threeKingdomItemTakeEffect() {
        List<ThreeKingdomItemTakeEffect> list = ThreeKingdomDbToolManager.instance.threeKingdomItemTakeEffectList();
        List<Long> ids = Lists.newArrayList();
        for (ThreeKingdomItemTakeEffect item : list) {
            ids.add(item.getId());
            UserInfo user = AccountService.instance.getUserInfo(item.getUserId());
            if (user == null || !user.isLocalUser()) {
                continue;
            }
            ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(item.getActId());
            if (conf != null) {
                item.setComplete(1);
                ThreeKingdomMailManager.ItemTackEffectMail(item.getUserId(), conf, item.getGid(), item.getScore(), item.getAttkServerId(), item.getAttkAllianceName(), item.getAttkAllianceShortName());
                ThreeKingdomService.instance.log(item.getUserId(), GameEnums.OperateTkWarLogType.DefendItem, 1);
                ThreeKingdomService.instance.log(user.getId(), GameEnums.OperateTkWarLogType.DefendItemScore, item.getScore());
                ThreeKingdomService.instance.log(user.getId(), GameEnums.OperateTkWarLogType.Score, item.getScore());
                ThreeKingdomUserActScore userActScore = ThreeKingdomDbToolManager.instance.findThreeKingdomUserActScore(item.getUserId(), item.getActId());
                if (userActScore != null) {
                    userActScore.addScore(item.getScore());
                    ThreeKingdomDbToolManager.instance.updateThreeKingdomUserActScore(userActScore);
                }
            }
        }
        if (ids.size() != 0) {
            ThreeKingdomDbToolManager.instance.getWriteDbTool().executeUpdate("update " + ThreeKingdomItemTakeEffect.EntryTableName + " set complete=1 where id in (" + GameUtility.convertListToString(ids)
                    + ")", new Object[]{});
        }

    }

    public TkHuntTreasureUser findHuntTreasureUser(long userId, long activityId) {
        List<TkHuntTreasureUser> list = this.storageManager.query(TkHuntTreasureUser.class, userId);
        for (TkHuntTreasureUser entry : list) {
            if (entry.getActId() == activityId) {
                return entry;
            }
        }
        return null;
    }




    public List<Long> getHuntTreasureTips(long userId) {
        ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getRecentConf();
        List<Long> l = Lists.newArrayList();
        if (actConf == null) {
            return l;
        }
        TkHuntTreasureUser huntTreasureUser = findHuntTreasureUser(userId, actConf.getId());
        if (huntTreasureUser == null) {
            return l;
        }

        ItemInfo keyItem = ItemService.instance.getItem(userId, GlobalType.tkHuntTreasureKey.id(), ConfUtil.getDataLevel(1));

        if (keyItem != null && keyItem.getCount() >= actConf.getHuntTreasureConsumeItem().getCount() && !isHuntTreasureCompleted(userId, actConf.getId())) {
            l.add(actConf.getId());
            l.add(1L);
            return l;
        }
        return l;
    }

    public boolean isHuntTreasureCompleted(long userId, long actId) {
        TkHuntTreasureUser huntTreasureUser = findHuntTreasureUser(userId, actId);
        if (huntTreasureUser == null) {
            return false;
        }

        if (huntTreasureUser.getIsOpen() == 0) {
            return false;
        }

        int size = huntTreasureUser.getItemDatas().size();
        for (int i = 0; i < size / 2; i += 2) {
            if (huntTreasureUser.getItemDatas().get(i + 1) == 0) {
                return false;
            }
        }

        return true;
    }

    public RPCTkQueryHuntTreasureInfo.Response queryHuntTreasureInfo(UserInfo user, ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        Map<Integer, ThreeKingdomActivityConf.HuntTreasureExchangeItemConf> exchangeItemConfMapConfMap = conf.getHuntTreasureExchangeConfMap();

        RPCTkQueryHuntTreasureInfo.Response resp = new RPCTkQueryHuntTreasureInfo.Response();

        TkHuntTreasureUser entry = ThreeKingdomService.instance.findHuntTreasureUser(user.getId(), act.getActId());

        List<HuntTreasureDataMessage> userHuntTreasureDatas = Lists.newArrayList();
        List<HuntTreasureExchangeDataMessage> exchangeDatas = Lists.newArrayList();
        if (entry == null) {
            entry = new TkHuntTreasureUser();
            entry.setActId(act.getActId());
            entry.setUserId(user.getId());

            List<Integer> entryItemDatas = Lists.newArrayList();
            Map<Integer, ThreeKingdomActivityConf.HuntTreasureConf> htConfs = conf.getHuntTreasureConfMap();
            htConfs.forEach((k, v) -> {
                HuntTreasureDataMessage huntTreasureDataMessage = new HuntTreasureDataMessage();
                huntTreasureDataMessage.cellId = k;//cellId
                Reward rwd = v.getReward();
                huntTreasureDataMessage.gid = rwd.getId();//goods:gid
                huntTreasureDataMessage.level = rwd.getLevel();//goods:lv
                huntTreasureDataMessage.count = rwd.getCount();//goods:cnt

                userHuntTreasureDatas.add(huntTreasureDataMessage);

                entryItemDatas.add(k);
                entryItemDatas.add(k);//存储为用户的所有数据
            });

            List<Integer> exchangeEtryDatas = Lists.newArrayList();
            exchangeItemConfMapConfMap.forEach((k, v) -> {
                HuntTreasureExchangeDataMessage huntTreasureExchangeDataMessage = new HuntTreasureExchangeDataMessage();
                huntTreasureExchangeDataMessage.number = v.getNumber();
                huntTreasureExchangeDataMessage.exchangeGet = v.getExchangeGet();
                huntTreasureExchangeDataMessage.exchangeItemId = v.getExchangeItemId();
                huntTreasureExchangeDataMessage.exchangeNumber = v.getExchangeNumber();
                huntTreasureExchangeDataMessage.exchangeLimit = v.getExchangeLimit();
                huntTreasureExchangeDataMessage.userNum = 0;
                exchangeDatas.add(huntTreasureExchangeDataMessage);
                exchangeEtryDatas.add(huntTreasureExchangeDataMessage.number);
                exchangeEtryDatas.add(huntTreasureExchangeDataMessage.userNum);
            });


            entry.setExchangeDatas(exchangeEtryDatas);
            entry.setItemDatas(entryItemDatas);

            ThreeKingdomService.instance.createLocalDBEntry(entry);

        } else {
            int iSize = entry.getItemDatas().size();
            for (int i = 0; i < iSize; i += 2) {
                int cellId = entry.getItemDatas().get(i);
                int choosedCellId = entry.getItemDatas().get(i + 1);

                HuntTreasureDataMessage huntTreasureDataMessage = new HuntTreasureDataMessage();
                huntTreasureDataMessage.cellId = cellId;

                if (choosedCellId == 0) {
                    huntTreasureDataMessage.gid = 0;
                    huntTreasureDataMessage.level = 0;
                    huntTreasureDataMessage.count = 0;
                } else {
                    ThreeKingdomActivityConf.HuntTreasureConf huntTreasureConf = conf.getHuntTreasureConfMap().get(choosedCellId);
                    huntTreasureDataMessage.gid = huntTreasureConf.getReward().getId();
                    huntTreasureDataMessage.level = huntTreasureConf.getReward().getLevel();
                    huntTreasureDataMessage.count = huntTreasureConf.getReward().getCount();
                }
                userHuntTreasureDatas.add(huntTreasureDataMessage);

            }

            int eSize = entry.getExchangeDatas().size();
            for (int i = 0; i < eSize; i += 2) {
                ThreeKingdomActivityConf.HuntTreasureExchangeItemConf itemConf = exchangeItemConfMapConfMap.get(entry.getExchangeDatas().get(i));
                HuntTreasureExchangeDataMessage huntTreasureExchangeDataMessage = new HuntTreasureExchangeDataMessage();
                huntTreasureExchangeDataMessage.number = itemConf.getNumber();
                huntTreasureExchangeDataMessage.exchangeLimit = itemConf.getExchangeLimit();
                huntTreasureExchangeDataMessage.exchangeNumber = itemConf.getExchangeNumber();
                huntTreasureExchangeDataMessage.exchangeItemId = itemConf.getExchangeItemId();
                huntTreasureExchangeDataMessage.exchangeGet = itemConf.getExchangeGet();
                huntTreasureExchangeDataMessage.userNum = entry.getExchangeDatas().get(i + 1);
                exchangeDatas.add(huntTreasureExchangeDataMessage);
            }
        }

        resp.cellItems = userHuntTreasureDatas;
        resp.isOpen = entry.getIsOpen();
        resp.exchangeDatas = exchangeDatas;
        resp.keyNum = entry.getKeyNum();
        resp.eachCellNeedNum = conf.getHuntTreasureConsumeItem().getCount();
        resp.canBuy = entry.getBuiedNum() == 0 ? true : false;
        resp.superReward = conf.getSuperReward();

        return resp;
    }

    public RPCTkHuntTreasure.Response huntTreasure(UserInfo user, ThreeKingdomActivityConf conf, TkHuntTreasureUser entry, int cellId) {

        RPCTkHuntTreasure.Response resp = new RPCTkHuntTreasure.Response();
        int iSize = entry.getItemDatas().size();
        int chooseIdx = -1;
        Set<Integer> alreadyChoosedCellIds = Sets.newHashSet();
        Map<Integer, Integer> resMap = Maps.newHashMap();
        for (int i = 0; i < iSize; i += 2) {
            Integer uCellId = entry.getItemDatas().get(i);
            Integer isCanHuntInt = entry.getItemDatas().get(i + 1);
            if (isCanHuntInt > 0) {
                alreadyChoosedCellIds.add(isCanHuntInt);
            }
            if (cellId == uCellId.intValue()) {
                Assertion.isTrue(isCanHuntInt.intValue() == 0, RPCErrorType.ErrorDataError, "user hunt treasure %d has used.", user.getId());
                chooseIdx = i;
            }

            resMap.put(uCellId, isCanHuntInt);
        }

        HuntTreasureDataMessage huntTreasureDataMessage = new HuntTreasureDataMessage();
        if (conf.getSureTreasureConfMap().keySet().contains(entry.getExchangeNum() + 1) && !alreadyChoosedCellIds.contains(conf.getSureTreasureConfMap().get(entry.getExchangeNum() + 1).getCellId())) {
            ThreeKingdomActivityConf.HuntTreasureConf choosedHuntTreasureConf = conf.getSureTreasureConfMap().get(entry.getExchangeNum() + 1);
            genResp(user, conf, entry, resp, cellId, chooseIdx, huntTreasureDataMessage, choosedHuntTreasureConf);
            return resp;
        }

        RandomElementFactory<ThreeKingdomActivityConf.HuntTreasureConf> fac = new RandomElementFactory<>();

        for (Map.Entry<Integer, ThreeKingdomActivityConf.HuntTreasureConf> e : conf.getHuntTreasureConfMap().entrySet()) {
            if (e.getValue().getNotGetLimit() > entry.getExchangeNum() + 1 || alreadyChoosedCellIds.contains(e.getKey())) {
                LoggerService.debug("HuntTreasureConf e.cellId:{}, getNotGetLimit:{}, e.getValue().getNotGetLimit() > entry.getExchangeNum() + 1 is :{}, alreadyChoosedCellIds.contains(e.getKey()):{}",
                        e.getKey(), e.getValue().getNotGetLimit(), e.getValue().getNotGetLimit() > entry.getExchangeNum() + 1, alreadyChoosedCellIds.contains(e.getKey()));
                continue;
            } else {
                fac.add(e.getValue(), e.getValue().getWetight());
            }
        }

        if (!fac.isEmpty()) {
            ThreeKingdomActivityConf.HuntTreasureConf choosedConf = fac.get();
            genResp(user, conf, entry, resp, cellId, chooseIdx, huntTreasureDataMessage, choosedConf);
        } else {
            LoggerService.debug("Tk, Hunt treasure fac is null");
        }

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        return resp;
    }


    private void genResp(UserInfo user, ThreeKingdomActivityConf conf, TkHuntTreasureUser entry, RPCTkHuntTreasure.Response resp, int cellId, int chooseIdx, HuntTreasureDataMessage huntTreasureDataMessage, ThreeKingdomActivityConf.HuntTreasureConf choosedHuntTreasureConf) {
        entry.getItemDatas().set(chooseIdx + 1, choosedHuntTreasureConf.getCellId());

        RewardService.getInstance().pay(user, conf.getHuntTreasureConsumeItem());
        entry.setExchangeNum(entry.getExchangeNum() + 1);
        huntTreasureDataMessage.cellId = cellId;
        huntTreasureDataMessage.gid = choosedHuntTreasureConf.getReward().getId();
        huntTreasureDataMessage.level = choosedHuntTreasureConf.getReward().getLevel();
        huntTreasureDataMessage.count = choosedHuntTreasureConf.getReward().getCount();

        RewardService.getInstance().giveReward(user, choosedHuntTreasureConf.getReward());


        try {
            if(choosedHuntTreasureConf.getReward() != null) {
                if (choosedHuntTreasureConf.getReward().getId() == GlobalType.tkWarShopCoin.id()) {
                    ThreeKingdomService.instance.log(user.getId(), OperateTkWarLogType.hurtTreasureGetStamsNum, choosedHuntTreasureConf.getReward().getCount());
                }
            }
        }catch (Exception ex){
            LoggerService.debug("Save huntTreasureGetStampNum error", ex);
        }


        this.storageManager.update(entry);
        resp.cellItem = huntTreasureDataMessage;
    }

    public Reward processLogin(UserInfo user, ThreeKingdomActivityConf conf, TkHuntTreasureUser huntTreasureUser, int cellId) {

        int iSize = huntTreasureUser.getItemDatas().size();
        int chooseIdx = -1;
        Set<Integer> alreadyChoosedCellIds = Sets.newHashSet();
        Map<Integer, Integer> resMap = Maps.newHashMap();
        for (int i = 0; i < iSize; i += 2) {
            Integer uCellId = huntTreasureUser.getItemDatas().get(i);
            Integer isCanHuntInt = huntTreasureUser.getItemDatas().get(i + 1);
            if (isCanHuntInt > 0) {
                alreadyChoosedCellIds.add(isCanHuntInt);
            }
            if (cellId == uCellId.intValue()) {
                Assertion.isTrue(isCanHuntInt.intValue() == 0, RPCErrorType.ErrorDataError, "user hunt treasure %d has used.", user.getId());
                chooseIdx = i;
            }

            resMap.put(uCellId, isCanHuntInt);
        }

        if (conf.getSureTreasureConfMap().keySet().contains(huntTreasureUser.getExchangeNum() + 1)) {
            ThreeKingdomActivityConf.HuntTreasureConf choosedHuntTreasureConf = conf.getSureTreasureConfMap().get(huntTreasureUser.getExchangeNum() + 1);
            if (resMap.get(choosedHuntTreasureConf.getCellId()) == 0) {
                dealHuntTreasure(user, conf, huntTreasureUser, chooseIdx, choosedHuntTreasureConf);
                return choosedHuntTreasureConf.getReward();
            }
        }

        RandomElementFactory<ThreeKingdomActivityConf.HuntTreasureConf> fac = new RandomElementFactory<>();

        for (Map.Entry<Integer, ThreeKingdomActivityConf.HuntTreasureConf> e : conf.getHuntTreasureConfMap().entrySet()) {
            if (e.getValue().getNotGetLimit() > huntTreasureUser.getExchangeNum() + 1 || alreadyChoosedCellIds.contains(e.getKey())) {
                continue;
            } else {
                fac.add(e.getValue(), e.getValue().getWetight());
            }
        }

        if (!fac.isEmpty()) {
            ThreeKingdomActivityConf.HuntTreasureConf choosedHuntTreasureConf = fac.get();
            dealHuntTreasure(user, conf, huntTreasureUser, chooseIdx, choosedHuntTreasureConf);
            return choosedHuntTreasureConf.getReward();
        } else {
            LoggerService.debug("Tk, Hunt treasure fac is null");
            return null;
        }


    }

    private void dealHuntTreasure(UserInfo user, ThreeKingdomActivityConf conf, TkHuntTreasureUser huntTreasureUser, int chooseIdx, ThreeKingdomActivityConf.HuntTreasureConf choosedHuntTreasureConf) {
        huntTreasureUser.getItemDatas().set(chooseIdx + 1, choosedHuntTreasureConf.getCellId());

        RewardService.getInstance().pay(user, conf.getHuntTreasureConsumeItem());
        huntTreasureUser.setExchangeNum(huntTreasureUser.getExchangeNum() + 1);


        this.storageManager.update(huntTreasureUser);
    }

    public RPCTkQueryHuntTreasureUntakeRwds.Response queryUntakeRwds(ThreeKingdomActivityConf conf, TkHuntTreasureUser huntTreasureUser) {

        RPCTkQueryHuntTreasureUntakeRwds.Response resp = new RPCTkQueryHuntTreasureUntakeRwds.Response();
        List<Reward> rwds = Lists.newArrayList();


        Map<Integer, ThreeKingdomActivityConf.HuntTreasureConf> copyMap = conf.getHunTreasureConfMap().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        for (int i = 0; i < huntTreasureUser.getItemDatas().size(); i += 2) {
            int userCellId = huntTreasureUser.getItemDatas().get(i + 1);
            if (userCellId != 0) {
                copyMap.remove(userCellId);
            }
        }

        List<ThreeKingdomActivityConf.HuntTreasureConf> confs = Lists.newArrayList(copyMap.values());
        confs.forEach(c -> rwds.add(c.getReward()));
        resp.rwds = rwds;
        return resp;
    }


    public RPCTkOpenHuntTreasure.Response openHuntTreasure(UserInfo user, ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        Map<Integer, ThreeKingdomActivityConf.HuntTreasureExchangeItemConf> exchangeItemConfMapConfMap = conf.getHuntTreasureExchangeConfMap();

        TkHuntTreasureUser entry = ThreeKingdomService.instance.findHuntTreasureUser(user.getId(), act.getActId());
        Assertion.isTrue(entry != null && entry.getIsOpen() == 0, RPCErrorType.ErrorDataError, "user %d hunt treasure state error", user.getId());

        RPCTkOpenHuntTreasure.Response resp = new RPCTkOpenHuntTreasure.Response();


        List<HuntTreasureDataMessage> userHuntTreasureDatas = Lists.newArrayList();
        List<HuntTreasureExchangeDataMessage> exchangeDatas = Lists.newArrayList();

        int iSize = entry.getItemDatas().size();
        for (int i = 0; i < iSize; i += 2) {
            int cellId = entry.getItemDatas().get(i);
            entry.getItemDatas().set(i + 1, 0);

            HuntTreasureDataMessage huntTreasureDataMessage = new HuntTreasureDataMessage();
            huntTreasureDataMessage.cellId = cellId;

            huntTreasureDataMessage.gid = 0;
            huntTreasureDataMessage.level = 0;
            huntTreasureDataMessage.count = 0;

            userHuntTreasureDatas.add(huntTreasureDataMessage);
        }

        int eSize = entry.getExchangeDatas().size();
        for (int i = 0; i < eSize; i += 2) {
            ThreeKingdomActivityConf.HuntTreasureExchangeItemConf itemConf = exchangeItemConfMapConfMap.get(entry.getExchangeDatas().get(i));
            HuntTreasureExchangeDataMessage huntTreasureExchangeDataMessage = new HuntTreasureExchangeDataMessage();
            huntTreasureExchangeDataMessage.number = itemConf.getNumber();
            huntTreasureExchangeDataMessage.exchangeLimit = itemConf.getExchangeLimit();
            huntTreasureExchangeDataMessage.exchangeNumber = itemConf.getExchangeNumber();
            huntTreasureExchangeDataMessage.exchangeItemId = itemConf.getExchangeItemId();
            huntTreasureExchangeDataMessage.exchangeGet = itemConf.getExchangeGet();
            huntTreasureExchangeDataMessage.userNum = entry.getExchangeDatas().get(i + 1);
            exchangeDatas.add(huntTreasureExchangeDataMessage);
        }
        entry.setIsOpen(1);
        ThreeKingdomService.instance.updateLocalDBEntry(entry);


        resp.cellItems = userHuntTreasureDatas;
        resp.isOpen = entry.getIsOpen();
        resp.exchangeDatas = exchangeDatas;

        return resp;
    }

    public void addUserCoinScore(long userId, int count) {
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        TkWarUserScore score = getOrCreateUserScore(userId, act.getActId());
        if (score == null) {
            return;
        }
        score.setScore(score.getScore() + count);
        ThreeKingdomService.instance.updateLocalDBEntry(score);
        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
    }

    public void addUserScore(UserInfo user, int count) {
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        TkHuntTreasureUser tkHuntTreasureUser = this.findHuntTreasureUser(user.getId(), act.getActId());
        if (tkHuntTreasureUser == null) {
            return;
        }
        RewardService.getInstance().giveReward(user, GlobalType.tkHuntTreasureKey.id(), count);
        tkHuntTreasureUser.setBuiedNum(tkHuntTreasureUser.getBuiedNum() + 1);
        ThreeKingdomService.instance.updateLocalDBEntry(tkHuntTreasureUser);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
    }

    /*public void processLogin(UserInfo user) {
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        LoggerService.debug("Tk auto hunt treasure , act = {}, uid={}", act!=null?act.getActStatus():"null", user.getId());
        if (act == null) {
            ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getRecentConf();
            if (conf == null) {
                LoggerService.debug("Tk auto hunt treasure , act = null, conf =null, uid ={}", user.getId());

                return;
            } else {
                LoggerService.debug("Tk auto hunt treasure , act = null, conf not null, uid ={}", user.getId());

                dealLoginHuntTreasure(user, conf);
            }
        } else {
            LoggerService.debug("Tk auto hunt treasure , act is not null, act status ={}, uid ={}", act.getActStatus(),  user.getId());

            if (act.getActStatus().id() >= GameEnums.ThreeKingdomStatus.RESULT.id()) {
                ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
                LoggerService.debug("Tk auto hunt treasure , act is not null, act status ={}, uid ={}", act.getActStatus(),  user.getId());
                dealLoginHuntTreasure(user, conf);
            }
        }

    }*/

    public void sendHuntTreasure(ThreeKingdomAct act, ThreeKingdomActivityConf conf) {
        String sql = "select * from " + TkHuntTreasureUser.EntryTableName + " where act_id = ?";
        List<TkHuntTreasureUser> tkHuntTreasureUsers = this.storageManager.getDbTool().queryList(sql, TkHuntTreasureUser.class, new Object[]{conf.getId()});
        LoggerService.debug("tk auto hunt treasure user size:{}", tkHuntTreasureUsers!=null?tkHuntTreasureUsers.size():0);
        for (TkHuntTreasureUser u : tkHuntTreasureUsers) {
            ItemInfo ii = ItemService.instance.getItem(u.getUserId(), GlobalType.tkHuntTreasureKey.id(), ConfUtil.getDataLevel(1));
            LoggerService.debug("tk auto hunt treasure user, uid:{}, key num:{}", u.getUserId(), ii!=null?ii.getCount():0);
            if (ii != null) {
                if (ii.getCount() >= conf.getHuntTreasureConsumeItem().getCount()) {
                    UserInfo user = AccountService.instance.getUserInfo(u.getUserId());
                    dealAutoHuntTreasure(user, conf, ii);
                } else {
                    UserInfo user = AccountService.instance.getUserInfo(u.getUserId());
                    RewardService.getInstance().pay(user, GlobalType.tkHuntTreasureKey.id(), ii.getCount());
                }
            }else{
                LoggerService.debug("tk auto hunt treasure user, uid:{}, keyitem is null", u.getUserId());
            }
        }
    }

    private void dealAutoHuntTreasure(UserInfo user, ThreeKingdomActivityConf conf, ItemInfo keyItem ) {
        Reward huntTreasureConsumeItem = conf.getHuntTreasureConsumeItem();
        LoggerService.debug("Tk auto hunt treasure uid:{}, keyItem num:{}",user.getId(),  keyItem.getCount());
        if (keyItem.getCount() >= huntTreasureConsumeItem.getCount()) {
            TkHuntTreasureUser huntTreasureUser = findHuntTreasureUser(user.getId(), conf.getId());
            if (huntTreasureUser != null) {
                if (huntTreasureUser.getIsSendAll() == 0) {

                    List<Integer> alreadyOPenCellIds = Lists.newArrayList();
                    Set<Integer> confCellIds = conf.getAllHurtTreasureCellIds();

                    if (huntTreasureUser.getIsOpen() > 0) {
                        int userCellDataSize = huntTreasureUser.getItemDatas().size();
                        for (int i = 0; i < userCellDataSize; i += 2) {
                            if (huntTreasureUser.getItemDatas().get(i + 1) != 0) {
                                int choosedCellId = huntTreasureUser.getItemDatas().get(i + 1);
                                alreadyOPenCellIds.add(choosedCellId);
                            }
                        }
                    }
                    int itemNum = keyItem.getCount();
                    List<Integer> needSetCellIds = Lists.newArrayList();
                    int count = 0;
                    int cost = 0;
                    List<Integer> sortedCellIds = confCellIds.stream().sorted(Comparator.comparingInt(Integer::intValue).reversed()).collect(Collectors.toList());
                    for (Integer i : sortedCellIds) {
                        if (itemNum >= huntTreasureConsumeItem.getCount() && count <= conf.getHunTreasureConfMap().size()) {
                            if (!alreadyOPenCellIds.contains(i)) {
                                needSetCellIds.add(i);
                                itemNum -= huntTreasureConsumeItem.getCount();
                                cost += huntTreasureConsumeItem.getCount();
                                count++;
                            }
                        }
                    }

                    RewardService.getInstance().pay(user, GlobalType.tkHuntTreasureKey.id(), cost);

                    //如果配置获取多余消耗直接扣除
                    if (keyItem.getCount() > cost) {
                        RewardService.getInstance().pay(user, GlobalType.tkHuntTreasureKey.id(), keyItem.getCount() - cost);
                    }

                    List<Reward> rwds = Lists.newArrayList();

                    needSetCellIds.forEach(cId -> {
                        ThreeKingdomActivityConf.HuntTreasureConf huntTreasureConf = conf.getHuntTreasureConfMap().get(cId);
                        Reward rwd = huntTreasureConf.getReward();
                        if (rwd != null) {
                            rwds.add(rwd);
                        }
                        LoggerService.debug("Tk auto hunt treasure, uid:{}, choosedCellid:{}", user.getId(), cId);
                    });

                    huntTreasureUser.setIsSendAll(1);
                    if (needSetCellIds.size() > 0) {
                        ThreeKingdomService.instance.updateLocalDBEntry(huntTreasureUser);
                        ThreeKingdomMailManager.sendAutoHuntTreasureMail(conf, user.getId(), rwds, cost);
                    }
                }
            } else {
                LoggerService.debug("Tk, auto hunt treasure user not found hunt treasure user:uid= {}", user.getId());
            }
        } else {
            LoggerService.debug("tk, auto hunt treasure user data:{}", user.getId());
        }
    }

    public void checkJoin(long allianceId, long userId, ThreeKingdomActivityConf conf) {
        AllianceMember mem = AllianceService.instance.getAllianceMember(allianceId, userId);
        Assertion.notNull(mem, RPCErrorType.ErrorDataError, "alliance %d userId %d not exists", allianceId, userId);
        int cityLevel = CityService.instance.getCityLevel(userId);
        Assertion.isTrue(Time.nowInt() - mem.getJoinTime() >= conf.getJoinAlliance(), RPCErrorType.ErrorTKJoinAllianceTimeLimit, "user %d join alliance time is less than  day", userId);
        Assertion.isTrue(cityLevel >= conf.getCityLevel(), RPCErrorType.ErrorTKLevelLimit, "user %d city level %d is less than %d", userId, cityLevel, conf.getCityLevel());
    }

    public List<ThreeKingdomInspireUser> findInspireUsers(long userId) {
        return this.storageManager.query(ThreeKingdomInspireUser.class, userId);
    }

    public ThreeKingdomInspireUser findInspireUser(long userId, long activityId) {
        List<ThreeKingdomInspireUser> lst = findInspireUsers(userId);
        for (ThreeKingdomInspireUser user : lst) {
            if (user.getActId() == activityId) {
                return user;
            }
        }
        return null;
    }

    public long getCurrentWarId(long allianceId, long activityId) {
        long warId = 0;
        List<Map> warList = ThreeKingdomDbToolManager.instance.getCurrentWarIdList(allianceId, activityId);
        for (Map war : warList) {
            long st = ((Number) war.get("st")).longValue();
            if (st >= Time.startOfDay(Time.nowLong())) {
                warId = ((Number) war.get("id")).longValue();
                break;
            }
        }
        return warId;
    }

    public Boolean checkFightLogTip(long activityId, UserInfo user) {
        if (!user.hasAlliance()) {
            return false;
        }
        long warId = getCurrentWarId(user.getAllianceId(), activityId);
        if (warId <= 0L) {
            return false;
        }
        LoggerService.debug("ThreeKingdomService.checkFightLogTip war id = {}", warId);
        ThreeKingdomUserInfo warUserInfo = findOrCreateThreeKingdomWarUserInfo(activityId, warId, user.getId());
        List<Long> logIdList = ThreeKingdomDbToolManager.instance.findBaseDestroyLogIdList(warId);
        LoggerService.debug("ThreeKingdomService.checkFightLogTip warUserInfo.time = {}", warUserInfo.getContinuousKillTip());
        List<Long> tips = Lists.newArrayList();
        for (Long id : logIdList) {
            if (!warUserInfo.getIslandDestroyedTips().contains(id)) {
                // 需要提示红点
                tips.add(id);
            }
        }
        if (!tips.isEmpty()) {
            for (Long id : tips) {
                warUserInfo.addIslandDestroyedTip(id);
            }
            updateLocalDBEntry(warUserInfo);
        }
        long latestTime = ThreeKingdomDbToolManager.instance.findUserContinuousKillLogLatestTime(warId);
        if (warUserInfo.getContinuousKillTip() < latestTime) {
            warUserInfo.setContinuousKillTip(latestTime);
            updateLocalDBEntry(warUserInfo);
            // 需要提示红点
            tips.add(1L);
        }
        return !tips.isEmpty();
    }

    public boolean checkDefTip(long activityId, long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        ThreeKingdomDefendFormation fa = ThreeKingdomDbToolManager.instance.findFormationByUserId(wu.getAllianceId(), activityId, userId);
        if (fa == null) {
            return true;
        }
        if (!fa.isIdle()) {
            ThreeKingdomPrepareNode node = ThreeKingdomDbToolManager.instance.findPrepareNode(wu.getAllianceId(), activityId, fa.getNodeId());
            if (node.getItemId() == 0) {
                Map<Integer, TKItemConf> confs = ConfigManager.getInstance().getTKItemConfMap();
                List<TkWarItem> items = ThreeKingdomService.instance.findThreeKingdomWarItem(userId);
                for (Entry<Integer, TKItemConf> entrySet : confs.entrySet()) {
                    int gid = entrySet.getKey();
                    TKItemConf conf = entrySet.getValue();
                    if (conf.getType() == 2) {
                        for (TkWarItem item : items) {
                            if (item.getGid() == gid) {
                                if (item.getCount() > 0) {
                                    return true;
                                }
                                break;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public ThreeKingdomInspireUser getOrCreateInspireUser(long userId, long activityId) {
        ThreeKingdomInspireUser iu = findInspireUser(userId, activityId);
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (iu == null) {
            iu = new ThreeKingdomInspireUser();
            iu.setActId(activityId);
            iu.setUserId(userId);
            iu.setAllianceId(wu.getAllianceId());
            iu.setCount(0);
            iu.setTotal(0);
            iu.setLastTime(Time.nowLong());
            create(iu);
        } else {
            ThreeKingdomAct act = ThreeKingdomDataManager.instance.getActById(activityId);
            long now = Time.nowLong();
            if (act.needRefreshInspire(iu.getLastTime())) {
                iu.setCount(0);
                iu.setDestroyCount(0);
            }
            iu.setLastTime(now);
            update(iu);
        }
        return iu;
    }

    public void create(ThreeKingdomInspireUser user) {
        this.storageManager.create(user);
    }

    public void update(ThreeKingdomInspireUser user) {
        this.storageManager.update(user);
    }


    public ThreeKingdomInspire findInspire(JdbcDBTool dbTool, long actId, long allianceId) {
        List<ThreeKingdomInspire> inspires = dbTool.findBy(ThreeKingdomInspire.class, "act_id", actId);
        for (ThreeKingdomInspire inspire : inspires) {
            if (inspire.getAllianceId() == allianceId) {
                return inspire;
            }
        }
        return null;
    }

    public ThreeKingdomInspire findInspire(long actId, long allianceId) {
        List<ThreeKingdomInspire> inspires = ThreeKingdomDbToolManager.instance.findInspires(actId);
        for (ThreeKingdomInspire inspire : inspires) {
            if (inspire.getAllianceId() == allianceId) {
                return inspire;
            }
        }
        return null;
    }

    public List<ViewTKInspireAlli> getTKInspireAlliByWarId(long actId, long warId, long alliId, boolean fromWrite) {
        List<ViewTKInspireAlli> lst = Lists.newArrayList();
        Map<Integer, TKGVGInspireConf> map = ConfigManager.getInstance().getTKGVGInspireConfMap();
        Map<Integer, TKGVGBreakConf> dmap = ConfigManager.getInstance().getTKGVGBreakConfMap();

        JdbcDBTool dbTool = fromWrite ? ThreeKingdomDbToolManager.instance.getWriteDbTool() : ThreeKingdomDbToolManager.instance.getReadDbTool();

        List<ThreeKingdomWarRealm> matches = ThreeKingdomDbToolManager.instance.findWarRealm(warId);
        for (ThreeKingdomWarRealm m : matches) {
            ViewTKInspireAlli view = new ViewTKInspireAlli();
            long aid = m.getAttAllianceId();
            AllianceInfo alli = AllianceService.instance.getAllianceInfo(aid);
            ViewAlliance va = new ViewAlliance();
            va.id = alli.getId();
            va.name = alli.getName();
            va.serverId = alli.getFromServerId();
            va.shortName = alli.getShortName();
            va.flag = AllianceService.instance.getFlag(alli.getFlag(), alli.getCustomFlag(), alli.getCustomFlagEffect());
            view.alliance = va;

            ThreeKingdomInspire ins = findInspire(dbTool, actId, aid);
            List<ViewTKInspireEffect> effects = Lists.newArrayList();
            for (int i = 1; i <= 8; i++) {
                TKGVGInspireConf iConf = map.get(i);
                TKGVGBreakConf dConf = dmap.get(i);
                ViewTKInspireEffect effect = new ViewTKInspireEffect();
                effect.id = i;
                effect.msg = iConf.getText();
                effect.resource = iConf.getResource();
                effect.level = ins.getBuffInProgress().get(i - 1);
                effect.value = effect.level * iConf.getLvValue();
                effect.destroyLevel = ins.getDebuffInProgressLevel(alliId, i - 1);
                effect.destroyValue = effect.destroyLevel * dConf.getLvValue();
                effects.add(effect);
            }
            view.effects = effects;
            lst.add(view);
        }
        return lst;
    }

    public List<ViewTKBreakLog> findBreakLogs(long actId, long warId, long allianceId) {
        List<ViewTKBreakLog> ret = null;
        if (breakLogRefTime.containsKey(allianceId) && Time.nowLong() - breakLogRefTime.get(allianceId) < Time.Minute) {
            ret = breakLogs.get(allianceId);
        }
        if (ret == null) {
            ret = Lists.newArrayList();
            List<ThreeKingdomBreakLog> logs = ThreeKingdomDbToolManager.instance.findBreakLogs(actId, warId, allianceId);
            for (ThreeKingdomBreakLog log : logs) {
                ret.add(log.toView());
            }
            breakLogs.put(allianceId, ret);
        }

        return ret;
    }

    public void createThreeKingdomItemTakeEffect(ThreeKingdomItemTakeEffect itemEffect) {
        this.storageManager.create(itemEffect);
    }

    public Optional<Long> findNextWarId(long allianceId, long actId) {
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getActById(actId);
        if (act == null) {
            return Optional.empty();
        }
        if (!act.canLayout()) {
            return Optional.empty();
        }
        long startTime = act.getNextWarTime();
        if (startTime == 0) {
            return Optional.empty();
        }

        List<Map> resultMap = ThreeKingdomDbToolManager.instance.getCurrentWarIdList(allianceId, actId);

        Map<Long, Long> wars = Maps.newHashMap();
        for (Map result : resultMap) {
            long warId = ((Number) result.get("id")).longValue();
            long st = ((Number) result.get("st")).longValue();
            wars.put(st, warId);
        }
        if (!wars.containsKey(startTime)) {
            return Optional.empty();
        }
        return Optional.of(wars.get(startTime));
    }

    public List<ThreeKingdomUserActScore> findUserScores(long activityId) {
        return this.storageManager.getDbTool().findBy(ThreeKingdomUserActScore.class, "act_id", activityId);
    }

    public List<TkWarUserScore> findUserCoinScores(long activityId) {
        return this.storageManager.getDbTool().findBy(TkWarUserScore.class, "act_id", activityId);
    }


    public TkWarUserScore findUserScore(long userId, long activityId) {
        List<TkWarUserScore> list = this.storageManager.query(TkWarUserScore.class, userId);
        for (TkWarUserScore entry : list) {
            if (entry.getActId() == activityId) {
                return entry;
            }
        }
        return null;
    }

    public TkWarUserScore getOrCreateUserScore(long userId, long activityId) {
        TkWarUserScore score = ThreeKingdomService.instance.findUserScore(userId, activityId);
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(activityId);
        if (conf == null) {
            return null;
        }
        List<ThreeKingdomActivityConf.ThreeKingdomScoreConf> scoreConfs = conf.getScoreConfs();
        if (score == null) {
            score = new TkWarUserScore();
            score.setActId(activityId);
            score.setUserId(userId);

            List<Integer> status = Lists.newArrayList();
            for (int i = 0; i < scoreConfs.size(); i++) {
                status.add(0);
            }
            score.setStatus(status);
            ThreeKingdomService.instance.createLocalDBEntry(score);
        }
        return score;
    }

    public void log(long userId, OperateTkWarLogType type, int count) {
        OperateTkWarLog log = OperateLogService.instance.tryCreateTkWarLog(userId);
        if (log == null) {
            return;
        }
        switch (type) {
            case Score:
                log.setScore(log.getScore() + count);
                break;
            case AllianceScore:
                log.setAllianceScore(count);
                break;
            case HuntTreasure:
                log.setHuntTreasureCoin(log.getHuntTreasureCoin() + count);
                break;
            case Pay:
                log.setPaymentCoin(log.getPaymentCoin() + count);
                break;
            case Inspire:
                log.setInspireCoin(log.getInspireCoin() + count);
                break;
            case ItemBuy:
                log.setItemBuyCoin(log.getItemBuyCoin() + count);
                break;
            case ShopRefresh:
                log.setShopRefreshCoin(log.getShopRefreshCoin() + count);
                break;
            case AttackItem:
                log.setAttackItem(log.getAttackItem() + count);
                break;
            case DefendItem:
                log.setDefendItem(log.getDefendItem() + count);
                break;
            case ComposeItem:
                log.setComposeItem(log.getComposeItem() + count);
                break;
            case DefendItemScore:
                log.setDefendItemScore(log.getDefendItemScore() + count);
                break;
            case InspireScore:
                log.setInspireScore(log.getInspireScore() + count);
                break;
            case SpyScore:
                log.setSpyScore(log.getSpyScore() + count);
                break;
            case AttackItemScore:
                log.setAttackItemScore(log.getAttackItemScore() + count);
                break;
            case AttackBreakItemScore:
                log.setAttackBreakItemScore(log.getAttackBreakItemScore() + count);
                break;
            case KillScore:
                log.setKillScore(log.getKillScore() + count);
                break;
            case BuyLuckyCoin:
                log.setBuyLuckyCoin(log.getBuyLuckyCoin() + count);
                break;
            case RefreshLuckyCoin:
                log.setRefreshLuckyCoin(log.getRefreshLuckyCoin() + count);
                break;
            case BuyGoldCoin:
                log.setBuyGoldCoin(log.getBuyGoldCoin() + count);
                break;
            case RefreshGoldCoin:
                log.setRefreshGoldCoin(log.getRefreshGoldCoin() + count);
                break;
            case Break:
                log.setBreakNum(log.getBreakNum() + count);
                break;
            case BeBreak:
                //log.setBeBreakNum(log.getBeBreakNum() + count);
                break;
            case TurnNodeScore:
                log.setTurnNodeScore(log.getTurnNodeScore() + count);
                break;
            case OpenDiceScore:
                log.setOpenDiceScore(log.getOpenDiceScore() + count);
                break;
            case RefreshDiceScore:
                log.setRefreshDiceScore(log.getRefreshDiceScore()+count);
                break;
            case InspireNum:
                log.setInspireNum(log.getInspireNum() + count);
                break;
            case hurtTreasureGetStamsNum:
                log.setHurtTreasureGetStampsNum(log.getHurtTreasureGetStampsNum()+count);
                break;
            default:
                break;
        }
        OperateLogService.instance.updateLog(log);


    }

    public boolean isCanDismiss(long alliId) {
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        ThreeKingdomAlliInfo ta = ThreeKingdomDbToolManager.instance.findAlli(alliId);
        if (act != null && ta != null) {
            return false;
        }

        return true;


    }

    public void dismissAlliance(long allianceId) {

        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                ThreeKingdomAlliInfo ta = ThreeKingdomDbToolManager.instance.findAlli(allianceId);
                if (ta != null && !ta.isDismiss()) {
                    ta.setDismiss(true);
                    ThreeKingdomDbToolManager.instance.updateThreeKingdomAlliInfo(ta);
                }
            }

            @Override
            public String getId() {
                return "Three_kingdom_alli_dismiss_alliance_" + allianceId;
            }
        });
    }

    public void quitAlliance(long userId, long oldAllianceId) {
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ThreeKingdomDefendFormation fa = ThreeKingdomDbToolManager.instance.findFormationByUserId(oldAllianceId, act.getActId(), userId);
        if (fa != null) {
            if (fa.getNodeId() > 0) {
                ThreeKingdomPrepareNode node = ThreeKingdomDbToolManager.instance.findPrepareNode(oldAllianceId, act.getActId(), fa.getNodeId());
                if (node.getItemId() > 0) {
                    UserInfo user = AccountService.instance.getUserInfo(node.getItemUserId());
                    RewardService.getInstance().giveReward(user, node.getItemId(), 1);
                    node.setItemId(0);
                    node.setItemUserId(0);
                    ThreeKingdomDbToolManager.instance.getWriteDbTool().update(node);
                }
            }
            ThreeKingdomDbToolManager.instance.getWriteDbTool().delete(fa);
        }
    }

    public void logInspire(long actId, long userId, int inspireId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu != null && wu.getAllianceId() > 0) {
            WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
            if (wa != null) {
                String alliName = wa.getShortName();
                ThreeKingdomInspireLog log = new ThreeKingdomInspireLog(actId, wa.getId(), alliName, wu.getId(), wu.getName(), inspireId);
                this.storageManager.create(log);
            }
        }
    }

    public List<Long> getTips(Long userId){
        List<Long> list = Lists.newArrayList();
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if(act==null){
            return list;
        }


        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        if(conf == null){
            return list;
        }

        TkWarUserScore tkWarUserScore = ThreeKingdomService.instance.findUserScore(userId, act.getActId());
        if(tkWarUserScore==null){
            return list;
        }
        List<ThreeKingdomActivityConf.ThreeKingdomScoreConf> scoreConfs = conf.getScoreConfs();
        for (int i = 0; i < scoreConfs.size(); i++) {
            ThreeKingdomActivityConf.ThreeKingdomScoreConf scoreConf = scoreConfs.get(i);
            int status = tkWarUserScore.getStatus().get(i);
            if (status == 1) {

            } else {
                if (tkWarUserScore.getScore() >= scoreConf.getPoint()) {
                    list.add(act.getActId());
                    list.add(1L);
                    return list;
                }
            }
        }

        return list;
    }


    
    public List<ViewTKAllianceField> getTKMyFieldInfo(Long alliId, long warId) {
        List<ViewTKAllianceField> list = Lists.newArrayList();
        List<ThreeKingdomWarRealm> matches = ThreeKingdomDbToolManager.instance.findWarRealm(warId);
        
        for (ThreeKingdomWarRealm m : matches) {
            if (m.getAttAllianceId() != alliId) {
            	 List<ThreeKingdomWarNode> nodeList = ThreeKingdomDbToolManager.instance.findWarNodes(m.getId());
            	 long atkAllianceId = m.getAttAllianceId();
                 long defAlliId = alliId;
                 
                 ViewTKAllianceField field = new ViewTKAllianceField();
                 ThreeKingdomInspire inspire = ThreeKingdomDbToolManager.instance.findInspire(m.getActId(), defAlliId);
                 field.allianceId = atkAllianceId;
                 for (ThreeKingdomWarNode node : nodeList) {
                     if (node.getDefAlliId() == defAlliId) {
                         ViewTKWarFormation view = new ViewTKWarFormation();
                         view.nodeId = node.getNodeId();
                         view.battled = node.getDefCount() > 0;
                         view.fail = node.getWinUserId() == 0;
                         if (node.getDefUserId() > 0) {
                             view.allSoldiers = GameUtility.convertMapToIntList(node.getOldSoliders());
                             view.soldiers = GameUtility.convertMapToIntList(node.getNewSoliders());
                             view.killSoldiers = GameUtility.convertMapToIntList(node.getKillSoliders());
                             view.defCount = node.getDefCount();
                             view.buffList = node.getBuffList();
                             view.titanBattleInfo = node.getTitanBattleInfo();
                             view.titanSkinInfo = node.getTitanSkinInfo();
                             view.techs = node.getTechs();
                             if (inspire != null) {
                                 view.inspire = inspire.getBuffActiveLevel();
                                 view.destroy = inspire.getDebuffActiveLevel();
                             }
                             view.inheritCount = node.getInheritCount();
                             view.focusCount = getFocusItemCount(nodeList, defAlliId, getIslandId(node.getNodeId()));
                             com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo userInfo = ThreeKingdomDbToolManager.instance.findUser(node.getDefUserId());
                             if (userInfo != null) {
                                 view.userId = node.getDefUserId();
                                 view.name = userInfo.getName();
                                 int power = node.getPower();
                                 view.power = power;
                                 view.icon = userInfo.getSystemIcon();
                                 view.customIcon = userInfo.getCustomIcon();
                             }
                         }
                         if (node.getItemId() > 0) {
                        	 view.itemBuffs = new ArrayList<Integer>();
                             view.itemBuffs.add(node.getItemId());
                         }
                         view.nodeOpen = node.getNodeOpen();
                         field.list.add(view);
                     }
                 }
                 list.add(field);
             
            }
        }
       
        return list;
    }

    // 以下为测试接口
    public String testAddScore(long alliId, int num) {
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();

        List<ThreeKingdomWar> wars = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomWar.EntryTableName + " where act_id = ?", ThreeKingdomWar.class, new Object[]{act.getActId()});
        List<ThreeKingdomWar> fightWars = Lists.newArrayList();
        wars.forEach(w -> {
            if (w.inFight()) {
                fightWars.add(w);
            }
        });

        int score = 0, oldValue = 0, newScore = 0;
        for (ThreeKingdomWar w : fightWars) {
            List<ThreeKingdomWarRealm> realms = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomWarRealm.EntryTableName + " where war_id = ? and att_alli_id = ? order by id asc limit 1", ThreeKingdomWarRealm.class, new Object[]{w.getId(), alliId});
            if (realms.size() > 0) {
                ThreeKingdomWarRealm realm = realms.get(0);
                oldValue = realm.getAtkScore();
                realm.setAtkScore(realm.getAtkScore() + num);
                score = num;
                newScore = realm.getAtkScore();
                ThreeKingdomDbToolManager.instance.getWriteDbTool().update(realm);
                LoggerService.debug("add alliId:{} score:{}", alliId, num);
                break;
            }
        }

        String res = score > 0 ? String.format("old is %d now is %d score %d", oldValue, alliId, newScore) : "No war in progress, cannot update score";
        return res;
    }

    public void testDeleteHuntTreasureUser(TkHuntTreasureUser user) {
        this.storageManager.delete(user);
    }

    public void testDeleteHuntTreasurePaymentRecord(UserInfo user) {
        List<TkHuntTreasurePaymentConf> tkHuntTreasurePaymentConfList = PaymentConfManager.instance.getTkHuntTreasurePaymentConfByChannel(user.getLoginChannel());
        List<String> gidList = tkHuntTreasurePaymentConfList.stream().map(TkHuntTreasurePaymentConf::getGid).map(e -> String.valueOf(e)).collect(Collectors.toList());

        String sql = "delete from payment_record where user_id =" + user.getId() + " and gid in (" + String.join(",", gidList) + ")";
        this.storageManager.getMysqlStorageProvider().getDbTool().executeUpdate(sql, new Object[]{});
    }

    public void testDeleteHuntTreasureKeys(UserInfo user) {

        String sql = "delete from item_info where user_id =" + user.getId() + " and gid = 67502340";
        this.storageManager.getMysqlStorageProvider().getDbTool().executeUpdate(sql, new Object[]{});
    }
}
