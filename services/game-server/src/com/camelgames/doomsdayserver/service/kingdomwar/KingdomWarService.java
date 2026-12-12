package com.camelgames.doomsdayserver.service.kingdomwar;

import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.StageInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomWar;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomWarRankItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.CreateFirstKingdomWarEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.AllianceCityNode;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.KingdomNode;
import com.camelgames.doomsdayserver.world.KingdomTowerNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;

public class KingdomWarService extends Thread {
    public static KingdomWarService instance;
    protected GameStorageManager storageManager;
    public final int currentWarId = 0;
    List<KingdomTowerNode> towerNodes = new ArrayList<KingdomTowerNode>();
    List<MapNode> nodes = new ArrayList<MapNode>();
    KingdomNode kingdomNode;
    long lastUpdateScoreTime;
    int updateScoreInterval = 60000;
    final int rankShowCount = 3;
    final int defaultTickerCount = 3;
    long crownTroopId = 0;
    List<ViewKingdomWarRankItem> rankViews = new ArrayList<ViewKingdomWarRankItem>();
    ViewTicker ticker;
    int leftTickerCount = 0;
    ConcurrentLinkedQueue<ViewTicker> tickerQueue = new ConcurrentLinkedQueue<ViewTicker>();
    int lastUpdateTime = Time.nowInt();

    public KingdomWarService() {
        instance = this;
    }

    public void onBootstrap() {
        KingdomWar war = getWar();
        if (war != null) {
            if (!CrossKingdomWarService.instance.hasCrossWar()) {
                if (war.getStatus() != KingdomWarStatus.waitingNext) {
                    openNodeShield(false);
                }
                LoggerService.debug("war.getScoreSortedAllianceIds() " + JsonUtils.toString(war.getScoreSortedAllianceIds()));
            }
        } else {
            createFirstKingdomWar();
        }
//        ScheduleEventManager.instance.submit(new KingdomWarUpdateEvent());
        ScheduleEventManager.instance.submitWithFixedDelay(new CreateFirstKingdomWarEvent(), Time.Minute * 10, Time.Minute * 10);

        buildRankViews();
        LoggerService.debug("rankViews.size " + rankViews.size());
    }

    public void createKingdomWarNodes() {
        Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getMapFixNodeConfigs();
        for (MapFixNodeConf conf : confs.values()) {
            int gid = conf.getGid();
            GlobalType type = GlobalType.get(gid);
            MapBuildingConf mapNodeConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, 0);
            for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                long nodeId = MapNode.toId(pos.getX() - mapNodeConf.getWidth() / 2, pos.getY() - mapNodeConf.getHeight() / 2);
                switch (type) {
                case mapKingdom:
                    kingdomNode = MapNodeManager.getInstance().createKingdomNode(nodeId);
                    break;
                case mapKingdomTower:
                    towerNodes.add(MapNodeManager.getInstance().createKingdomTowerNode(nodeId));
                    break;
                default:
                    break;
                }
            }

        }
        nodes.add(kingdomNode);
        nodes.addAll(towerNodes);
    }

    public KingdomWar createFirstKingdomWar() {
        StageInfo stageInfo4 = WorldStageService.instance.getStageInfoByStageLevel(3);
        if(stageInfo4 == null){
            LoggerService.debug("World Stage 4 not exsit");
            return null;
        }
//        ViceCityWar viceCityWar = ViceCityWarService.instance.getWar();
//        int viceCityWarOpenTime = 0;
//        if(viceCityWar != null){
//            viceCityWarOpenTime = viceCityWar.getStartFightTime();
//        }
         
        if (stageInfo4.getStartTime() > 0) {
            KingdomWar kingdomWar = new KingdomWar();
            kingdomWar.setId(0);
            long killEventTime = (stageInfo4.getStartTime()) * 1000l;
            int startTime = (int) (getNextStartTime(killEventTime,true) / 1000);
            kingdomWar.setStartCrownFightTime(startTime);
            kingdomWar.setStatus(KingdomWarStatus.waitingNext);
            storageManager.create(kingdomWar);
            sendKingdomWarOpenMail(startTime);
            return kingdomWar;
        } else {
            return null;
        }
    }

    public KingdomWar getWar() {
        return storageManager.get(KingdomWar.class, currentWarId);
    }

    public void update() {
        KingdomWar war = getWar();
        if (war == null || CrossKingdomWarService.instance.hasCrossWar()) {
            return;
        }
        switch (war.getStatus()) {
        case waitingNext:
            if (Time.nowInt() > war.getStartCrownFightTime()) {
                startCrownFightStage();
            }
            KingdomWarTickerService.instance.checkWar();
            int[] tickerTimes = new int[] { 600, 3600, 7200 };
            for (int tickerTime : tickerTimes) {
                if (war.getStartCrownFightTime() - tickerTime < Time.nowInt() && war.getStartCrownFightTime() - tickerTime > lastUpdateTime) {
                    setTicker(TickerNoticeType.KingdomWarPrepare, Math.max(0, war.getStartCrownFightTime() - Time.nowInt()));
                    break;
                }
            }
            break;
        case crownFight:
            if (Time.nowInt() > war.getFinishWarTime()) {
                if (!war.getScores().isEmpty()) {
                    startCrownStage();
                    finishWar();
                } else {
                    LoggerService.debug("startCrownMarch KingdomWar {} failed, no alliance in crownFight, finishWar", war.toString());
                    finishWar();
                }
            } else {
                updateScore();
            }
            break;
        // case crownGuard:
        //     if (Time.nowInt() > war.getFinishWarTime()) {
        //         finishWar();
        //     }
        //     break;
        default:
            break;
        }
        sendTicker();
        lastUpdateTime = Time.nowInt();
    }

    private void finishWar() {
        if (CrossKingdomWarService.instance.hasCrossWar())
            return;
        KingdomWar war = getWar();
        KingdomWar backupWar = clearKingdomWar();

        KingdomInfo kingdomInfo = new KingdomInfo();
        kingdomInfo.setWarId(backupWar.getId());
        kingdomInfo.setAllianceId(backupWar.getWinAllianceId());
        kingdomInfo.setStartTime(Time.nowInt());
        kingdomInfo.setFinishTime(war.getStartCrownFightTime());
        KingdomService.instance.create(kingdomInfo);
        war.setLastKingdomInfoId(kingdomInfo.getId());
        update(war);
        LoggerService.debug("finishWar war {} backupwar {}", war.toString(), backupWar.toString());

        AllianceMember chief = AllianceService.instance.getAllianceChief(backupWar.getWinAllianceId());
        if (chief != null) {
            CommonResponse.getUpdate(chief.getUserId()).setKing = KingdomService.instance.getSetKing(chief.getUserId());
        } else {
            LoggerService.error("war " + war.getId() + " data error, chief not found");
        }

        KingdomService.instance.finishWar();
    }

    public static long getNextStartTime(long currentWarStartTime,boolean isFirst) {
        Calendar cal = Calendar.getInstance();
        if (currentWarStartTime > 0) {
            cal.setTimeInMillis(currentWarStartTime);
        }

        cal.set(Calendar.HOUR, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.DATE, 7);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY);
        while (cal.getTimeInMillis() < Time.nowLong()) {
            cal.add(Calendar.DATE, 7);
        }
        
        int hour = 0;
        if(GSService.instance.isCNGroup(ConstantConfig.server_id)) {
        	hour = 5;
        } else if (ConstantConfig.taiqiCN) {
            hour = 6; //泰奇王战固定在服务器时间6 （6+8=14，北京时间14点)
        } else {
        	 int[] hours = new int[] { 4, 10, 16, 22 };
             if(isFirst){
                 hour = 14;
             }else {
                 hour = hours[(int) (Math.random() * 4)];
             }
             if (currentWarStartTime > 0 && !isFirst) {
                 Calendar last = Calendar.getInstance();
                 last.setTimeInMillis(currentWarStartTime);
                 hour = last.get(Calendar.HOUR_OF_DAY);

                 boolean changed = false;
                 for (int h : hours) {
                     if (h > hour) {
                         hour = h;
                         changed = true;
                         break;
                     }
                 }
                 if (!changed) {
                     hour = hours[0];
                 }
             }
		}
        cal.set(Calendar.HOUR_OF_DAY, hour);
        return cal.getTimeInMillis();
    }

    public static void main(String[] argv) {
//        System.out.println(new Date(getNextStartTime(0l)));
//        System.out.println(new Date(getNextStartTime(1463515200000l)));

    }

    private KingdomWar clearKingdomWar() {
        KingdomWar war = getWar();
        war.setWinAllianceId(war.getCrownAllianceId());
        int currentWarStartTime = war.getStartCrownFightTime();
        KingdomWar backupWar = war.clone();

        int id = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("SELECT max(id)+1 FROM " + KingdomWar.EntryTableName);
        backupWar.setId(id);
        storageManager.create(backupWar);
        war.setStatus(KingdomWarStatus.waitingNext);

        int startTime = (int) (getNextStartTime(currentWarStartTime * 1000l,false) / 1000);
        war.setStartCrownFightTime(startTime);
        war.setFinishWarTime(0);
        war.setStartCrownMarchTime(0);
        war.setCrownAllianceId(0);
        war.setWinAllianceId(0);
        war.clearScore();
        war.setSendReward(false);
        update(war);
        this.rankViews.clear();
        ticker = null;
        broadcastWarStatus();
        return backupWar;
    }

    private void openNodeShield(boolean open) {
        for (MapNode node : nodes) {
            if (node instanceof KingdomNode) {
                ((KingdomNode) node).setProtect(open);
            } else {
                ((KingdomTowerNode) node).setProtect(open);
            }
            if (open) {
                LoggerService.debug("KingdomWarService openNodeShield node {} {}", node.getType(), node.isInBattle());
                if (node.isInBattle()) {
                    long battleId = node.getBattleId();
                    Battle battle = WorldBattleManager.getInstance().getBattleWrite(battleId);
                    if (battle != null) {
                        CrossOptimizeManager.sendGetBattleResultMessage(battle.getWatcherIds(), battleId, false);
                    }
                    BattleService.instance.failBattle(node.getId());
                }
                for(Entry<Long, Long> entry :node.getAllTroops().entrySet()) {
                    TroopInfo troop = TroopService.instance.getTroopInfo(entry.getValue(), entry.getKey());
                    if (troop != null) {
                        TroopService.instance.withdraw(troop);
                    }
                }
            }
            node.update();
            node.needSync();
        }
    }

    private void updateScore() {
        long nowTime = Time.nowLong();
        if (nowTime - lastUpdateScoreTime >= updateScoreInterval) {
            KingdomWar war = getWar();
            boolean changed = false;
            for (MapNode node : nodes) {
                if (!node.getDefendTroops().isEmpty()) {
                    int score = node.isKingdomNode() ? GlobalConf.instance.getKingdomScore() : GlobalConf.instance.getTowerScore();
                    WorldUser user = WorldUserManager.getInstance().getUserRead(node.getUserId());
                    if (user.hasAlliance()) {
                        war.addAllianceScore(user.getAllianceId(), score);
                        changed = true;
                    }
                }
            }
            lastUpdateScoreTime = nowTime;
            if (changed) {
                update(war);
                buildRankViews();
                broadcastWarStatus();
                LoggerService.debug("Update Score KingdomWar {}", war.toString());
            }
        }
    }

    public void dismissAlliance(long allianceId) {
        KingdomWar war = getWar();
        if (war != null) {
            war.dismissAlliance(allianceId);

            update(war);
            buildRankViews();
            broadcastWarStatus();
        }
    }

    private void buildRankViews() {
        KingdomWar war = getWar();
        if (war != null && !CrossKingdomWarService.instance.hasCrossWar()) {
            rankViews.clear();
            Iterator<Long> iter = war.getScoreSortedAllianceIds().iterator();
            for (int i = 0; i < 5; i++) {
                if (iter.hasNext()) {
                    ViewKingdomWarRankItem view = getRankView(iter.next());
                    if (view != null)
                        rankViews.add(view);
                }
            }
        }
    }

    public void startCrownStage() {
        KingdomWar war = getWar();
        long topAllianceId = 0;
        for (long allianceId : war.getScoreSortedAllianceIds()) {
            AllianceMember chief = AllianceService.instance.getAllianceChief(allianceId);
            if (chief != null && BanService.instance.isBanUserId(chief.getUserId())) {
                LoggerService.debug("startCrownMarchingStage chief is ban allianceId:{},chiefId:{}", allianceId, chief.getUserId());
            }
            if (chief != null && !BanService.instance.isBanUserId(chief.getUserId())) {
                topAllianceId = allianceId;
                break;
            }
        }
        if (topAllianceId != 0) {
            war.setFinishWarTime(Time.nowInt());
            war.setCrownAllianceId(topAllianceId);
            update(war);
            LoggerService.debug("startCrownMarch topAlliance:{} KingdomWar {}", topAllianceId, war.toString());
            broadcastWarStatus();
            setTicker(TickerNoticeType.KingdomWarFinishCrownFight);
            openNodeShield(true);
        } else {
            LoggerService.debug("startCrownMarch KingdomWar {} failed, no alliance to start crown march, finishWar", war.toString());
            finishWar();
        }
        // 能源核心第一次运输时发积分奖励(只发一次)
        if (!war.isSendReward()) {
            sendKingdomWarScoreReward();
        }
    }

    public void startCrownMarchingStage() {
        // KingdomWar war = getWar();
        // long topAllianceId = 0;
        // for (long allianceId : war.getScoreSortedAllianceIds()) {
        //     AllianceBuildingInfo buildingInfo = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
        //     AllianceMember chief = AllianceService.instance.getAllianceChief(allianceId);
        //     if(chief != null && BanService.instance.isBanUserId(chief.getUserId())) {
        //     	LoggerService.debug("startCrownMarchingStage chief is ban allianceId:{},chiefId:{}",allianceId,chief.getUserId());
        //     }
        //     if (chief != null && !BanService.instance.isBanUserId(chief.getUserId())) {
        //         if (buildingInfo != null && !buildingInfo.isDemolished()) {
        //             topAllianceId = allianceId;
        //             break;
        //         }
        //     }
        // }
        // TroopInfo troopInfo = startCrownMarch(topAllianceId);
        // if (troopInfo != null) {
        //     war.setStatus(KingdomWarStatus.crownMarching);
        //     war.setCrownMarchTroopId(troopInfo.getId());
        //     war.setStartCrownGuardTime(Time.nowInt() + troopInfo.getTimeLeft() / 1000);
        //     update(war);
        //     LoggerService.debug("startCrownMarch topAlliance:{} KingdomWar {}", topAllianceId,war.toString());
        //     broadcastWarStatus(); 
        //     setTicker(TickerNoticeType.KingdomWarFinishCrownFight);
        //     openNodeShield(true);
        // } else {
        //     LoggerService.debug("startCrownMarch KingdomWar {} failed, no alliance to start crown march, finishWar", war.toString());
        //     finishWar();
        // }
        // // 能源核心第一次运输时发积分奖励(只发一次)
        // if (!war.isSendReward()) {
        //     sendKingdomWarScoreReward();
        // }
    }

    private void sendKingdomWarScoreReward() {
        KingdomWar war = getWar();
        Map<Long, Integer> allianceScoreMapTemp = Maps.newHashMap(war.getScores());
        for (Entry<Long, Integer> ent : allianceScoreMapTemp.entrySet()) {
            Mails.sendKingdomWarRewardMail(ent.getKey(), ent.getValue(), ent.getKey() == war.getCrownAllianceId());
        }
        war.setSendReward(true);
        update(war);
        LoggerService.debug("sendKingdomWarScoreReward KingdomWar {}", war.toString());
    }
    
    private void sendKingdomWarOpenMail(int startTime){
        List<Long> userIds = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
        for (long userId : userIds) {
            Mails.sendKingdomViceCityWarOpen(userId, startTime,MailType.KingdomWarOpen);
        }
    }

    private void setTicker(TickerNoticeType type, Object... params) {
        ticker = new ViewTicker();
        ticker.type = type.id();
        leftTickerCount = defaultTickerCount;
        if (type == TickerNoticeType.KingdomWarFinishCrownFight || type == TickerNoticeType.KingdomWarStartCrownGuard) {
            ticker.value1 = WorldAllianceManager.getInstance().getAllianceRead(getWar().getCrownAllianceId()).getShortName();
        }
        if (type == TickerNoticeType.KingdomWarChangeCrownOwner) {
            ticker.value1 = WorldAllianceManager.getInstance().getAllianceRead((Long) params[0]).getShortName();
            ticker.value2 = WorldAllianceManager.getInstance().getAllianceRead(getWar().getCrownAllianceId()).getShortName();
        }
        if (type == TickerNoticeType.KingdomWarPrepare) {
            ticker.value1 = params[0].toString();
        }
        LoggerService.debug("setTicker {} ticker {}", getWar().toString(), ticker.toString());
    }

    public void setKingdomMemberTicker(String userName, int gid, int tickerType) {
        ViewTicker viewTicker = new ViewTicker();
        if (GlobalType.isKing(gid)) {
            viewTicker.type = TickerNoticeType.KingdomWarNewKing.id();
        } else if (GlobalType.isGoodOfficer(gid)) {
            viewTicker.type = TickerNoticeType.KingdomOfficerGood.id();
        } else if (GlobalType.isBadOfficer(gid)) {
            viewTicker.type = TickerNoticeType.KingdomOfficerBad.id();
        } else {
            return;
        }

        viewTicker.value1 = userName;
        viewTicker.value2 = String.valueOf(gid);
        viewTicker.value4 = String.valueOf(tickerType);
        this.tickerQueue.add(viewTicker);
    }

    public void setKingdomSettingTicker(TickerNoticeType type, KingdomInfo kingdomInfo) {
        ViewTicker viewTicker = new ViewTicker();
        viewTicker.type = type.id();
        viewTicker.value1 = kingdomInfo.getKingName();
        if (type == TickerNoticeType.KingdomWarChangeKingdomName) {
            viewTicker.value2 = kingdomInfo.getKingdomName();
        } else if (type == TickerNoticeType.KingdomWarChangeFlag) {

        } else if (type == TickerNoticeType.KingdomResourceChange) {
            int gid = kingdomInfo.getResourceGid();
            viewTicker.value2 = String.valueOf(gid);
            if (GlobalType.oil.id() == gid) {
                viewTicker.value3 = String.valueOf(GlobalType.mapOilMine.id());
            } else if (GlobalType.food.id() == gid) {
                viewTicker.value3 = String.valueOf(GlobalType.mapFoodMine.id());
            } else if (GlobalType.iron.id() == gid) {
                viewTicker.value3 = String.valueOf(GlobalType.mapIronMine.id());
            } else if (GlobalType.rareEarth.id() == gid) {
                viewTicker.value3 = String.valueOf(GlobalType.mapRareEarthMine.id());
            } else if (GlobalType.mojo.id() == gid || GlobalType.freeMojo.id() == gid) {
                viewTicker.value2 = String.valueOf(GlobalType.mojo.id());
                viewTicker.value3 = String.valueOf(GlobalType.mapMojoMine.id());
            }
        } else {
            return;
        }
        viewTicker.value4 = kingdomInfo.isQueen() ? "1" : "0";
        this.tickerQueue.add(viewTicker);
    }

    private void sendTicker() {
        if (ticker != null && leftTickerCount > 0) {
            TickerNoticeService.instance.addToNoticeTail(ticker);
            leftTickerCount--;
        } else {
            ViewTicker viewTicker = this.tickerQueue.poll();
            if (viewTicker != null) {
                TickerNoticeService.instance.addToNoticeTail(viewTicker);
            }
        }
    }

    private TroopInfo startCrownMarch(long topAllianceId) {
        KingdomWar war = getWar();

        long currentCrownNodeId = 0;
        if (war.getCrownAllianceId() != AllianceInfo.NO_ALLIANCE) {
            AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(war.getCrownAllianceId(), GlobalType.mapAllianceCity);
            if (building != null && !building.isDemolished()) {
                currentCrownNodeId = building.getNodeId();
            }
        }
        if (currentCrownNodeId == AllianceInfo.NO_ALLIANCE) {
            currentCrownNodeId = kingdomNode.getId();
        }

        TroopInfo troopInfo = null;
        AllianceMember member = AllianceService.instance.getAllianceChief(topAllianceId);
        if (member != null) {
            UserInfo allianceChiefUser = AccountService.instance.getUserInfo(member.getUserId());
            troopInfo = TroopService.instance.startCrownMarch(allianceChiefUser, currentCrownNodeId);
            if (troopInfo != null) {
                war.setCrownAllianceId(topAllianceId);
                update(war);
            }
        }
        return troopInfo;
    }

    private void update(KingdomWar war) {
        storageManager.update(war);
    }

    private void startCrownFightStage() {
        KingdomWar war = getWar();
        war.setStatus(KingdomWarStatus.crownFight);
        war.setFinishWarTime(Time.nowInt() + GlobalConf.instance.getCrownFightDuration());
        update(war);
        broadcastWarStatus();
        openNodeShield(false);
        setTicker(TickerNoticeType.KingdomWarStart);
        KingdomService.instance.startCorwnFightStage();
        LoggerService.debug("startCrownFightStage KingdomWar {}", war.toString());

    }

    private ViewKingdomWarRankItem getRankView(long allianceId) {
        if (CrossKingdomWarService.instance.hasCrossWar())
            return null;
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (worldAlliance != null) {
            KingdomWar war = getWar();
            ViewKingdomWarRankItem rankView = new ViewKingdomWarRankItem();
            rankView.alliance = ViewService.instance.createAllianceSimplestView(worldAlliance);
            rankView.score = war.getAllianceScore(allianceId);
            rankView.rank = war.getAllianceScoreRank(allianceId);
            AllianceBuildingInfo allianceCityInfo = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
            int x = allianceCityInfo == null?-1: MapNode.idToX(allianceCityInfo.getNodeId());
            int y = allianceCityInfo == null?-1: MapNode.idToY(allianceCityInfo.getNodeId());
            rankView.allianceCityPosX = x;
            rankView.allianceCityPosY = y;
            WorldUser chiefUser = WorldUserManager.getInstance().getUserRead(worldAlliance.getChiefId());
            rankView.alliance.chiefInfo = new ViewUserSimple();
            rankView.alliance.chiefInfo.id = chiefUser.getId();
            rankView.alliance.chiefInfo.icon = chiefUser.getSystemIcon();
            rankView.alliance.chiefInfo.customIcon = chiefUser.getCustomIcon();
            rankView.alliance.chiefInfo.name = chiefUser.getName();
            return rankView;
        }
        return null;
    }

    public List<ViewKingdomWarRankItem> getRankList(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        List<ViewKingdomWarRankItem> ranks = new ArrayList<ViewKingdomWarRankItem>();
        if (user.hasAlliance()) {
            ViewKingdomWarRankItem view = this.getRankView(user.getAllianceId());
            if (view != null)
                ranks.add(view);
        }
        ranks.addAll(rankViews);
        return ranks;
    }

    public ViewKingdomWar getKingdomWarView() {
        try {
            ViewKingdomWar view = new ViewKingdomWar();
            KingdomWar war = getWar();
            if (war == null) {
                return null;
            }
            int timeLeft = 0;
            if (CrossKingdomWarService.instance.hasCrossWar()) {
                CrossKingdomWar crossWar = CrossKingdomWarService.instance.getCurrentWar();
                view.status = crossWar.getStatus();
                switch (crossWar.getStatus()) {
                case waitingNext:
                    timeLeft = war.getStartCrownFightTime() - Time.nowInt();
                    break;
                case waitingFirst:
                    timeLeft = crossWar.getStartTimeInt() - Time.nowInt();
                    break;
                case crownFight:
                    timeLeft = crossWar.getFinishTimeInt() - Time.nowInt();
                    break;
                // case crownMarching:
                // case crownGuard:
                //     break;
                }

                if (crossWar.getStatus() == KingdomWarStatus.waitingFirst || crossWar.getStatus() == KingdomWarStatus.waitingNext) {
                    KingdomInfo kingdomInfo = KingdomService.instance.findById(KingdomInfo.class, war.getLastKingdomInfoId());
                    if (kingdomInfo != null && kingdomInfo.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
                        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(kingdomInfo.getAllianceId());
                        if (worldAlliance != null) {
                            view.allianceShortName = worldAlliance.getShortName();
                            view.allianceFullName = worldAlliance.getName();
                            view.allianceFlag = worldAlliance.getAllianceCustomFlagStr();
                            view.allianceId = worldAlliance.getId();
                            view.allianceServerId = worldAlliance.getFromServerId();
                        }
                    }
                }
                view.timeLeft = timeLeft;
            } else {
                view.status = war.getStatus();
                switch (war.getStatus()) {
                case waitingNext:
                    timeLeft = war.getStartCrownFightTime() - Time.nowInt();
                    KingdomInfo kingdomInfo = KingdomService.instance.findById(KingdomInfo.class, war.getLastKingdomInfoId());
                    if (kingdomInfo != null && kingdomInfo.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
                        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(kingdomInfo.getAllianceId());
                        if (worldAlliance != null) {
                            view.allianceShortName = worldAlliance.getShortName();
                            view.allianceFullName = worldAlliance.getName();
                            view.allianceFlag = worldAlliance.getAllianceCustomFlagStr();
                            view.allianceId = worldAlliance.getId();
                            view.allianceServerId = worldAlliance.getFromServerId();
                        }
                    }
                    break;
                case crownFight:
                    timeLeft = war.getFinishWarTime() - Time.nowInt();
                    break;
                // case crownMarching:
                //     TroopInfo troopInfo = getCrownMarchTroop();
                //     view.allianceShortName = WorldAllianceManager.getInstance().getAllianceRead(war.getCrownAllianceId()).getShortName();
                //     view.allianceFullName = WorldAllianceManager.getInstance().getAllianceRead(war.getCrownAllianceId()).getName();
                //     view.x = MapNode.idToX(troopInfo.getToNodeId());
                //     view.y = MapNode.idToY(troopInfo.getToNodeId());
                //     timeLeft = troopInfo.getTimeLeft() / 1000;
                //     break;
                // case crownGuard:
                //     timeLeft = war.getFinishWarTime() - Time.nowInt();
                //     view.allianceShortName = WorldAllianceManager.getInstance().getAllianceRead(war.getCrownAllianceId()).getShortName();
                //     view.allianceFullName = WorldAllianceManager.getInstance().getAllianceRead(war.getCrownAllianceId()).getName();
                //     AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(war.getCrownAllianceId(), GlobalType.mapAllianceCity);
                //     view.x = MapNode.idToX(allianceCity.getNodeId());
                //     view.y = MapNode.idToY(allianceCity.getNodeId());
                //     break;
                }
                view.timeLeft = timeLeft;
            }
            return view;
        } catch (Exception e) {
            LoggerService.error("get kingdomwar view failed", e);
            return null;
        }
    }

    public TroopInfo getCrownMarchTroop() {
        if (CrossKingdomWarService.instance.hasCrossWar())
            return null;
        KingdomWar war = getWar();
        if (war == null) {
            return null;
        }
        MarchingTroop troop = MarchingTroopManager.getInstance().getTroopRead(war.getCrownMarchTroopId());
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(troop.getUserId(), troop.getId());
        return troopInfo;
    }

    public void broadcastWarStatus() {
        ViewKingdomWar message = getKingdomWarView();
        if (message != null) {
            List<Long> members = WorldUserManager.getInstance().getAllOnlineUserIdList();
            RPCSync.Response response = new RPCSync.Response();
            response.commonResponse.getUpdate().kingdomWar = message;
            response.success = true;
            response.sid = 0;
            WorldMessageManager.instance.send(members, response);
        }
    }

    public void finishCrownMarch(TroopInfo troopInfo) {
        TroopService.instance.safeRemove(troopInfo);
        UserInfo userInfo = AccountService.instance.getUserInfo(troopInfo.getUserId());
        MapNode node = MapNodeManager.getInstance().getMapNodeWrite(troopInfo.getToNodeId());
        LoggerService.debug("finishCrownMarch user {} troop {} node {} ", troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId());
        if (node.getType() != GlobalType.mapAllianceCity || ((AllianceCityNode) node).getAllianceId() != userInfo.getAllianceId()) {
            LoggerService.debug("finishCrownMarch AllianceCityNode check failed node {} {}", node.getId(), node.getType());
            startCrownStage();
        } else {
            LoggerService.debug("finishCrownMarch success");
            // startCrownGuardStage();
        }
    }

    // private void startCrownGuardStage() {
    //     KingdomWar war = getWar();
    //     war.setStatus(KingdomWarStatus.crownGuard);
    //     war.setFinishWarTime(Time.nowInt() + GlobalConf.instance.getCrownGuardDuration());
    //     update(war);
    //     broadcastWarStatus();
    //     LoggerService.debug("startCrownGuardStage KingdomWar {}", war.toString());
    //     setTicker(TickerNoticeType.KingdomWarStartCrownGuard);
    // }

    public KingdomNode getKingdomNode() {
        return kingdomNode;
    }

    public boolean isCrownAlliance(long allianceId) {
        KingdomWar war = getWar();
        return war != null && war.getCrownAllianceId() == allianceId;
    }

    // public void changeCrownAlliance(long winAllianceId, long fromAllianceId) {
    //     KingdomWar war = getWar();
    //     if (war.getStatus() == KingdomWarStatus.crownMarching) {
    //         TroopInfo troopInfo = getCrownMarchTroop();
    //         if (troopInfo != null) {
    //             TroopService.instance.safeRemove(troopInfo);
    //         }
    //     }
    //     long lostCrownAllianceId = war.getCrownAllianceId();
    //     TroopInfo troopInfo = startCrownMarch(winAllianceId);
    //     if (troopInfo != null) {
    //         war.setStatus(KingdomWarStatus.crownMarching);
    //         war.setCrownMarchTroopId(troopInfo.getId());
    //         war.setStartCrownGuardTime(Time.nowInt() + troopInfo.getTimeLeft() / 1000);
    //         update(war);
    //         broadcastWarStatus();
    //         LoggerService.debug("changeCrownAlliance KingdomWar {} success, winAlliance {} fromAlliance {} ", war.toString(), winAllianceId, fromAllianceId);
    //         setTicker(TickerNoticeType.KingdomWarChangeCrownOwner, fromAllianceId);
    //         Mails.sendKingdomCrownMail(lostCrownAllianceId, winAllianceId);
    //     } else {
    //         LoggerService.debug("changeCrownAlliance KingdomWar {} failed, winAlliance {}", war.toString(), winAllianceId);
    //     }
    // }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    // public boolean isInCrownGuard() {
    //     KingdomWar war = getWar();
    //     return war != null && war.getStatus() == KingdomWarStatus.crownGuard;
    // }

    public boolean isInCrownFight() {
        KingdomWar war = getWar();
        return war != null && war.getStatus() == KingdomWarStatus.crownFight;
    }

    // public boolean isInCrownMarching() {
    //     KingdomWar war = getWar();
    //     return war != null && war.getStatus() == KingdomWarStatus.crownMarching;
    // }

    public void test(KingdomWarStatus status) {
        KingdomWar war = getWar();
        switch (status) {
        case waitingFirst:
            if (war == null) {
                createFirstKingdomWar();
            }
            break;
        case crownFight:
            if (war.getStatus() != KingdomWarStatus.waitingFirst && war.getStatus() != KingdomWarStatus.waitingNext) {
                throw RPCExceptions.unknow();
            }
            startCrownFightStage();
            break;
        // case crownMarching:
        //     if (war.getStatus() != KingdomWarStatus.crownFight) {
        //         throw RPCExceptions.unknow();
        //     }
        //     startCrownMarchingStage2();
        //     break;
        // case crownGuard:
        //     if (war.getStatus() != KingdomWarStatus.crownMarching) {
        //         throw RPCExceptions.unknow();
        //     }
        //     TroopInfo troopInfo = getCrownMarchTroop();
        //     if (troopInfo != null) {
        //         finishCrownMarch(troopInfo);
        //     } else { 
        //         startCrownGuardStage();
        //     }
        //     break;
        case waitingNext:
            if (war.getStatus() != KingdomWarStatus.crownFight) {
                throw RPCExceptions.unknow();
            }
            war.setFinishWarTime(Time.nowInt() + (int) ((5 * Time.Minute) / Time.Second));
            update(war);
            // finishWar();
            break;
        }
    }
    
    public void testChangeStartCrownFightTime(RPCTestAny.Response response, int startTime) {
        KingdomWar war = getWar();
        if(war == null){
            LoggerService.error("kingdomwar is null!!");
        }
        KingdomWarStatus status = war.getStatus();
        if (status == KingdomWarStatus.waitingNext) {
            war.setStartCrownFightTime(startTime);
            update(war);
            response.result = "开始时间已修改为[" + Time.formatDateTime1(war.getStartCrownFightTime() * Time.Second) + "]";
        } else {
            response.result = "当前状态为[" + status.name() + "], 不能修改时间, 等战斗结束";
        }
    }

    public boolean isInCrownFight(long userId) {
        boolean hasTroop = false;
        for (MapNode node : nodes) {
            if (node.getMarchingTroops().containsValue(userId)) {
                LoggerService.debug("user {} in crownfight, node getMarchingTroops {}", userId, JsonUtils.toString(node.getMarchingTroops()));
                hasTroop = true;
            }
            if (node.getDefendTroops().containsValue(userId)) {
                LoggerService.debug("user {} in crownfight, node getDefendTroops {}", userId, JsonUtils.toString(node.getDefendTroops()));
                hasTroop = true;
            }
            if (node.getRallyingTroops().containsValue(userId)) {
                LoggerService.debug("user {} in crownfight, node getRallyingTroops {}", userId, JsonUtils.toString(node.getRallyingTroops()));
                hasTroop = true;
            }
            if (node.getWaitingAttackTroops().containsValue(userId)) {
                LoggerService.debug("user {} in crownfight, node getWaitingAttackTroops {}", userId, JsonUtils.toString(node.getWaitingAttackTroops()));
                hasTroop = true;
            }
        }
        return isInCrownFight() && hasTroop;
    }

    public void tryBroadcastWarStatus(long allianceId) {
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        if (kingdomInfo != null && kingdomInfo.getAllianceId() == allianceId) {
            KingdomWarService.instance.broadcastWarStatus();
        }
    }

    public void addTicker(ViewTicker ticker) {
        this.tickerQueue.add(ticker);
    }
    
    public void checkExpeditionWar() {
        ExpeditionWar expeditionWar = ExpeditionWarService.instance.getCurrentWar();
        if (expeditionWar == null || expeditionWar.getWarStatus() == ExpeditionWarStatus.Cancel) {
            return;
        }
        List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + expeditionWar
                .getId() + " and server_id=" + ConstantConfig.server_id, ExpeditionWarFlagServer.class, new Object[] {});
        if (flags.isEmpty()) {
            return;
        }
        ExpeditionWarFlagServer flag = flags.get(0);
        if (flag.isNoUse()) {
            return;
        }
        KingdomWar kingdomWar = KingdomWarService.instance.getWar();
        if (kingdomWar == null) {
            return;
        }
        long weekStart = CrossKingdomWarTimeManager.monday(Time.nowLong()); // 周日为第一天
        long kingdomWarTime = kingdomWar.getStartCrownFightTime() * Time.Second;
        if (weekStart < kingdomWarTime && kingdomWarTime < weekStart + Time.Week) {
            kingdomWar.setStartCrownFightTime((int) ((kingdomWarTime + Time.Week) / Time.Second));
            this.update(kingdomWar);
            
            LoggerService.debug("checkExpeditionWar set Time :{}",kingdomWar.getStartCrownFightTime());
        }
    }

}
