package com.camelgames.doomsdayserver.service.citywar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameEnums.ViceCityWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.StageInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityChief;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityPackageLog;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityWar;
import com.camelgames.doomsdayserver.configs.CityMemberConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.ViceCityPackageConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewViceCityWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewViceCityWarRankItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.CreateFirstViceCityWarEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarOfficerManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalOfficerManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.ViceCityNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class ViceCityWarService extends Thread {
    public static ViceCityWarService instance;
    protected GameStorageManager storageManager;
    public final int currentWarId = 0;
    List<MapNode> nodes = new ArrayList<MapNode>();
    long lastUpdateScoreTime;
    int updateScoreInterval = 60000;
    final int rankShowCount = 3;
    final int defaultTickerCount = 3;
    List<ViewViceCityWarRankItem> rankViews = new ArrayList<ViewViceCityWarRankItem>();
    Map<Long,List<ViewViceCityWarRankItem>> cityRankViewsMap = new HashMap<Long, List<ViewViceCityWarRankItem>>();
    ViewTicker ticker;
    int leftTickerCount = 0;
    ConcurrentLinkedQueue<ViewTicker> tickerQueue = new ConcurrentLinkedQueue<ViewTicker>();
    int lastUpdateTime = Time.nowInt();
    int continueTime = 3 * 3600 ;
    
    List<ViceCityChief> viceCityChiefs = new ArrayList<ViceCityChief>();
    Map<Long, Long> lastCityWinners = new HashMap<Long, Long>();
    private AtomicBoolean blackLand = new AtomicBoolean();

    public ViceCityWarService() {
        instance = this;
    }

    public void onBootstrap() {
        ViceCityWar war = getWar();
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        if (war == null) {
            if(worldStage.getStageLevel() >= 2){
                createFirstViceCityWar();
            }
        }else {
            if (war.getStatus() != ViceCityWarStatus.waitingNext) {
                openNodeShield(false);
            }
        }
//        ScheduleEventManager.instance.submit(new ViceCityWarUpdateEvent());
        ScheduleEventManager.instance.submitWithFixedDelay(new CreateFirstViceCityWarEvent(), Time.Minute * 10, Time.Minute * 10);

        buildRankViews();
        
        loadViceCityChiefs();
        loadLastViceCityWinners();
    }

    public void createViceCityWarNodes() {
        Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getMapFixNodeConfigs();
        for (MapFixNodeConf conf : confs.values()) {
            int gid = conf.getGid();
            GlobalType type = GlobalType.get(gid);
            MapBuildingConf mapNodeConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, 0);
            for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                long nodeId = MapNode.toId(pos.getX() - mapNodeConf.getWidth() / 2, pos.getY() - mapNodeConf.getHeight() / 2);
                if(type == GlobalType.mapViceCityYD || type == GlobalType.mapViceCityHJ || type == GlobalType.mapViceCityWS){
                    nodes.add(MapNodeManager.getInstance().createViceCityNode(nodeId,type.id()));
                    List<ViewViceCityWarRankItem> viceCityWarRankItems = new ArrayList<ViewViceCityWarRankItem>();
                    cityRankViewsMap.put(nodeId, viceCityWarRankItems);
                }
            }

        }
    }

    public ViceCityWar createFirstViceCityWar() {
        StageInfo stageInfo3 = WorldStageService.instance.getStageInfoByStageLevel(2);
        if(stageInfo3 == null){
//            LoggerService.error("World Stage 3 not exsit");
            return null;
        }
        int stageOpenTime = stageInfo3.getStartTime();
        if (stageOpenTime > 0) {
            ViceCityWar viceCityWar = new ViceCityWar();
            viceCityWar.setId(0);
            long killEventTime = (stageOpenTime) * 1000l;
            int startTime = (int) (getNextStartTime(killEventTime,true) / 1000);
            viceCityWar.setStartFightTime(startTime);
            viceCityWar.setFinishWarTime(startTime + GlobalConf.instance.getViceCityWarDuration());
            viceCityWar.setStatus(ViceCityWarStatus.waitingNext);
            storageManager.create(viceCityWar);
            sendViceCityWarOpenMail(startTime);
            
            return viceCityWar;
        } else {
            return null;
        }
    }
    
    private void sendViceCityWarOpenMail(int startTime){
        List<Long> userIds = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
        for (long userId : userIds) {
            Mails.sendKingdomViceCityWarOpen(userId, startTime,MailType.ViceCityWarOpen);
        }
    }

    public ViceCityWar getWar() {
        return storageManager.get(ViceCityWar.class, currentWarId);
    }
    
    public ViceCityWar getLastWar(){
        int lastId = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("SELECT max(id) FROM " + ViceCityWar.EntryTableName);
        return storageManager.get(ViceCityWar.class, lastId);
    }

    public void update() {
        ViceCityWar war = getWar();
        if (war == null) {
            this.blackLand.set(false);
            return;
        }
        int timeNow = Time.nowInt();
        this.blackLand.set(timeNow >= war.getStartFightTime() - 5 * 60 && timeNow <= war.getFinishWarTime());
        switch (war.getStatus()) {
        case waitingNext:
            if (timeNow > war.getStartFightTime()) {
                startFightStage();
            }
            int[] tickerTimes = new int[] { 600, 3600, 7200 };
            for (int tickerTime : tickerTimes) {
                if (war.getStartFightTime() - tickerTime < Time.nowInt() && war.getStartFightTime() - tickerTime > lastUpdateTime) {
                    setTicker(TickerNoticeType.ViceCityWarPrepare, Math.max(0, war.getStartFightTime() - Time.nowInt()));
                    break;
                }
            }
            break;
        case Fighting:
            if (timeNow > war.getFinishWarTime()) {
                finishWar();
            } else {
                updateScore();
            }
            break;
        default:
            break;
        }
        sendTicker();
        lastUpdateTime = Time.nowInt();
    }
    
    public boolean isBlackLand() {
        return blackLand.get();
    }

    public void test(ViceCityWarStatus status) {
        ViceCityWar war = getWar();
        switch (status) {
        case waitingFirst:
            if (war == null) {
                createFirstViceCityWar();
            }
            break;
        case Fighting:
            if (war.getStatus() != ViceCityWarStatus.waitingFirst && war.getStatus() != ViceCityWarStatus.waitingNext) {
                throw RPCExceptions.unknow();
            }
            startFightStage();
            break;
        case waitingNext:
            if (war.getStatus() != ViceCityWarStatus.Fighting) {
                throw RPCExceptions.unknow();
            }
            finishWar();
            break;
        }
    }
    
    public void testChangeFightTime(int startTime) {
        ViceCityWar war = getWar();
        if(war == null){
            LoggerService.error("viceCityWar is null!!");
        }
        if(war.getStatus() == ViceCityWarStatus.waitingNext){
            war.setStartFightTime(startTime);
            war.setFinishWarTime(startTime + GlobalConf.instance.getViceCityWarDuration());
            update(war);
        }
    }

    private void finishWar() {
        ViceCityWar war = getWar();
        List<Long> sortedCityNodes = getSortedCityNodes(war);
        Map<Long, Long> cityWinners = war.getCityWinnerMap();
        for (long cityNodeId : sortedCityNodes) {
            List<Long> sortedAllianceList = war.getCityScoreSortedAlliancedIds(cityNodeId);
            if(sortedAllianceList.size() > 0){
                for(long allianceId : sortedAllianceList){
                    if(!cityWinners.containsValue(allianceId)){
                        cityWinners.put(cityNodeId, allianceId);
                        break;
                    }
                }
            }
        }
        sendViceCityWarScoreReward();
        setTicker(TickerNoticeType.ViceCityWarEnd);
        ViceCityWar backupWar = clearViceCityWar();
        LoggerService.debug("finishWar war {} backupwar {}", war.toString(), backupWar.toString());
        
        loadLastViceCityWinners();
        loadViceCityChiefs();
        for(Entry<Long, Long> entry : cityWinners.entrySet()){
            Long allianceId = entry.getValue();
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            AllianceMember allianceChief = AllianceService.instance.getAllianceChief(worldAlliance.getId());
            CommonResponse.getUpdate(allianceChief.getUserId()).setViceCityChief = getSetViceCityChief(allianceChief.getUserId());
        }
        
        for(long allianceId : cityWinners.values()){
            AllianceService.instance.refreshAllianceMembersEffects(allianceId);
        }
    }

    private List<Long> getSortedCityNodes(final ViceCityWar war) {
        List<Long> sortedCityNodes = new ArrayList<Long>();
        for (MapNode node : nodes) {
            sortedCityNodes.add(node.getId());
        }
        
        Collections.sort(sortedCityNodes, new Comparator<Long>() {
            @Override
            public int compare(Long o1, Long o2) {
                return Integer.compare(war.getCityMaxScore(o2), war.getCityMaxScore(o1));
            }
        });
        return sortedCityNodes;
    }

    public static long getNextStartTime(long currentWarStartTime, boolean isFirst) {
        Calendar cal = Calendar.getInstance();
        if (currentWarStartTime > 0) {
            cal.setTimeInMillis(currentWarStartTime);
        }

        cal.set(Calendar.HOUR, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        if(isFirst){
            cal.add(Calendar.DATE, 7);
        }else{
            cal.add(Calendar.DATE, 14);
        }
        cal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
        while (cal.getTimeInMillis() < Time.nowLong()) {
            cal.add(Calendar.DATE, 7);
        }
        int hour = 0;
        if(GSService.instance.isCNGroup(ConstantConfig.server_id)) {
        	hour = 10;
        }else {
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

    private ViceCityWar clearViceCityWar() {
        ViceCityWar war = getWar();
        int currentWarStartTime = war.getStartFightTime();
        ViceCityWar backupWar = war.clone();

        int id = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("SELECT max(id)+1 FROM " + ViceCityWar.EntryTableName);
        backupWar.setId(id);
        storageManager.create(backupWar);
        war.setStatus(ViceCityWarStatus.waitingNext);
        openNodeShield(true);

        int startTime = (int) (getNextStartTime(currentWarStartTime * 1000l,false) / 1000);
        war.setStartFightTime(startTime);
        war.setFinishWarTime(0);
        war.clearCityWinners();
        war.clearScore();
        update(war);
        this.cityRankViewsMap.clear();
//        ticker = null;
        broadcastWarStatus();
        return backupWar;
    }
    
    
    public Map<Integer,Integer> getViceCityEffectMap(UserInfo user){
        if (!user.hasAlliance()) {
            return Maps.newHashMap();
        }
        return getViceCityEffectMap(user.getAllianceId());
    }

    public Map<Integer, Integer> getViceCityEffectMap(long allianceId) {
        ViceCityWar war = getWar();
        Map<Integer, Integer> viceCityEffectMap = Maps.newHashMap();
//        Map<Long, Long> viceCityWinMap = getCityWinners();
        if (lastCityWinners.containsValue(allianceId) && war.getStatus() == ViceCityWarStatus.waitingNext) {
            for(Entry<Long, Long> entry : lastCityWinners.entrySet()){
                if(entry.getValue() == allianceId){
                    MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(entry.getKey());
                    MapBuildingConf mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(cityNode.getTypeId(), cityNode.getLevel());
                    Map<Integer, Integer> effectMap = GameUtility.convertIntListToMap(mapBuildingConf.getBuffEffectList());
                    for(Entry<Integer,Integer> effectEntry : effectMap.entrySet()){
                       int oldValue = viceCityEffectMap.get(effectEntry.getKey()) == null ? 0 : viceCityEffectMap.get(effectEntry.getKey());
                       viceCityEffectMap.put(effectEntry.getKey(), oldValue + effectEntry.getValue());
                    } 
                }
            }
        } 
        return viceCityEffectMap;
    }
    
    
//    private Map<Long, Long> getCityWinners(){
//        Map<Long, Long> cityWinners = new HashMap<Long, Long>();
//        int warid = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("SELECT max(id) FROM " + ViceCityWar.EntryTableName);
//        ViceCityWar viceCityWar = storageManager.get(ViceCityWar.class, warid);
//        if(viceCityWar != null && warid > 0){
//            cityWinners = viceCityWar.getCityWinnerMap();
//        }
//        return cityWinners;
//    }
    
    private void loadLastViceCityWinners(){
        int warid = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("SELECT max(id) FROM " + ViceCityWar.EntryTableName);
        ViceCityWar viceCityWar = storageManager.get(ViceCityWar.class, warid);
        if(viceCityWar != null && warid > 0){
            lastCityWinners = viceCityWar.getCityWinnerMap();
        }
    }
    
    public Set<ViceCityWar> findViceCityWars() {
        SortedSet<ViceCityWar> set = new TreeSet<ViceCityWar>(new Comparator<ViceCityWar>() {
            @Override
            public int compare(ViceCityWar o1, ViceCityWar o2) {
                if (o1.getId() == o2.getId())
                    return 0;
                return o1.getId() > o2.getId() ? -1 : 1;
            }
        });
        List<ViceCityWar> list = this.storageManager.getMysqlStorageProvider().getDbTool().findAll(ViceCityWar.class);
        for (ViceCityWar viceCityWar : list) {
            if(viceCityWar.getId() > 0){
                set.add(viceCityWar);
            }
        }
        return set;
    }

    private void openNodeShield(boolean open) {
        for (MapNode node : nodes) {
            if (node instanceof ViceCityNode) {
                ((ViceCityNode) node).setProtect(open);
            } 
            if (open) {
                for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
                    TroopService.instance.withdraw(troopInfo);
                }
                for(TroopInfo troopInfo : TroopService.instance.getMarchingTroopList(node.getId())){
                    TroopService.instance.withdraw(troopInfo);
                }
            }
            node.update();
            node.needSync();
        }
    }

    private void updateScore() {
        long nowTime = Time.nowLong();
        if (nowTime - lastUpdateScoreTime >= updateScoreInterval) {
            ViceCityWar war = getWar();
            boolean changed = false;
            for (MapNode node : nodes) {
                if (!node.getDefendTroops().isEmpty()) {
                    int score = GlobalConf.instance.getViceCityScore();
                    if(nowTime - war.getStartFightTime()*Time.Second > 3600 * Time.Second && nowTime - war.getStartFightTime()*Time.Second <= 2* 3600 * Time.Second ){
                        score = GlobalConf.instance.getViceCityScore2();
                    }else if(nowTime - war.getStartFightTime()*Time.Second > 2* 3600 * Time.Second){
                        score = GlobalConf.instance.getViceCityScore3();
                    }
                    WorldUser user = WorldUserManager.getInstance().getUserRead(node.getUserId());
                    if (user.hasAlliance()) {
                        war.addAllianceCityScore(user.getAllianceId(), score, node.getId());
                        changed = true;
                    }
                }
            }
            lastUpdateScoreTime = nowTime;
            if (changed) {
                update(war);
                buildRankViews();
                broadcastWarStatus();
                LoggerService.debug("Update Score ViceCityWar {}", war.toString());
            }
        }
    }

    public void dismissAlliance(long allianceId) {
        ViceCityWar war = getWar();
        if (war != null) {
            war.dismissAlliance(allianceId);

            update(war);
            buildRankViews();
            broadcastWarStatus();
        }
    }
    
    public MapNode getNodeByGid(int cityGid){
        MapNode node = null;
        for(MapNode mapNode : nodes){
            if(mapNode.getGid() == cityGid){
                node = mapNode;
                break;
            }
        }
        return node;
    }

    private void buildRankViews() {
        ViceCityWar war = getWar();
        if (war != null) {
            cityRankViewsMap.clear();
            for(MapNode mapNode : nodes){
                Long cityNodeId = mapNode.getId();
                List<ViewViceCityWarRankItem> rankViews =  new ArrayList<ViewViceCityWarRankItem>();// cityRankViewsMap.get(cityNodeId);
                if(war.getCityScoreSortedAlliancedIds(cityNodeId).size() > 0){
                    Iterator<Long> iter = war.getCityScoreSortedAlliancedIds(cityNodeId).iterator();
                    for (int i = 0; i < 5; i++) {
                        if (iter.hasNext()) {
                            ViewViceCityWarRankItem view = getRankView(cityNodeId,iter.next());
                            if (view != null)
                                rankViews.add(view);
                        }
                    }  
                }
                cityRankViewsMap.put(cityNodeId, rankViews);
            }
        }
    }

    private void sendViceCityWarScoreReward() {
        ViceCityWar war = getWar();
        //先发占领城市的联盟的奖励
        Map<Long, Long> cityWinnerMap = war.getCityWinnerMap();
        Set<Long> winnerAlliances = new HashSet<Long>();
        for(Entry<Long, Long> entry : cityWinnerMap.entrySet()){
            if(entry.getValue() > 0){
                int score = getAllianceTotalScore(entry.getValue());
                if(score > 0){
                    Mails.sendViceCityWarWinnerRewardMail(entry.getKey(),entry.getValue(),score,true);  
                    winnerAlliances.add(entry.getValue());
                }
            }
        }
        Set<Long> scoredAlliances = new HashSet<Long>();
        for(MapNode node : nodes){
            Map<Long, Integer> allianceScoreMap = war.getScoresMap().get(node.getId());
            if(allianceScoreMap == null){
                continue;
            }
            for(Entry<Long, Integer> entry : allianceScoreMap.entrySet()){
               if(winnerAlliances.contains(entry.getKey()) || scoredAlliances.contains(entry.getKey())){
                   continue;
               }
               int score = getAllianceTotalScore(entry.getKey());
               if(score > 0){
                   Mails.sendViceCityWarScoreRewardMail(entry.getKey(),score); 
                   scoredAlliances.add(entry.getKey());
               }
            }
        }
        LoggerService.debug("sendViceCityWarScoreReward ViceCityWar {}", war.toString());
    }
    
    
    /**
     * 获取联盟总积分
     * @param value
     * @return
     */
    public int getAllianceTotalScore(long allianceId) {
        ViceCityWar war = getWar();
        int score = 0;
        for(MapNode node : nodes){
            score += war.getAllianceCityScore(node.getId(), allianceId);
        }
        return score;
    }


    public void setTicker(TickerNoticeType type, Object... params) {
        ticker = new ViewTicker();
        ticker.type = type.id();
        leftTickerCount = defaultTickerCount;
        if (type == TickerNoticeType.ViceCityWarPrepare) {
            ticker.value1 = params[0].toString();
        }else if(type == TickerNoticeType.ViceCityWarEnd){
            ViceCityWar war = getWar();
            Map<Long, Long> cityWinnerMap = war.getCityWinnerMap();
            List<String> tickerContentList = new ArrayList<String>();
            if(cityWinnerMap != null && cityWinnerMap.size() > 0){
                for(Entry<Long, Long> entry : cityWinnerMap.entrySet()){
                    Long nodeId = entry.getKey();
                    Long allianceId = entry.getValue();
                    MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                    WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                    tickerContentList.add(worldAlliance.getName());
                    tickerContentList.add(String.valueOf(cityNode.getGid()));
                }
            }
            if(tickerContentList.size() >= 2){
                ticker.value1 = tickerContentList.get(0);
                ticker.value2 = tickerContentList.get(1);
            }
            if(tickerContentList.size() >= 4){
                ticker.value3 = tickerContentList.get(2);
                ticker.value4 = tickerContentList.get(3);
            }
            if(tickerContentList.size() >= 6){
                ticker.value5 = tickerContentList.get(4);
                ticker.value6 = tickerContentList.get(5);
            }
        }else if(type == TickerNoticeType.ViceCitySetChief){
            ticker.value1 = params[0].toString();
            ticker.value2 = params[1].toString();
            ticker.value3 = params[2].toString();
        }
        LoggerService.debug("setTicker {} ticker {}", getWar().toString(), ticker.toString());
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

    private void update(ViceCityWar war) {
        storageManager.update(war);
    }
    
    public void updateChief(ViceCityChief chief) {
        storageManager.update(chief);
    }
    
    public void createPackageLog(ViceCityPackageLog log){
        storageManager.create(log);
    }

    private void startFightStage() {
        CityBuffService.instance.clearPresidentAndGovernorBuff(GlobalType.itemTitleGovernor.id());
        ViceCityWar war = getWar();
        war.setStatus(ViceCityWarStatus.Fighting);
        war.setStartFightTime(Time.nowInt());
        war.setFinishWarTime(Time.nowInt() + GlobalConf.instance.getViceCityWarDuration());
        update(war);
        broadcastWarStatus();
        openNodeShield(false);
        setTicker(TickerNoticeType.ViceCityWarStart);
        Set<Long> oldChiefSet = Sets.newHashSet();
        for(ViceCityChief viceCityChief : viceCityChiefs){
            oldChiefSet.add(viceCityChief.getChiefId());
        }
        loadViceCityChiefs();
        for(Long oldChief : oldChiefSet){
            CommonResponse.getUpdate(oldChief).viceCityChiefGid = getViceCityChiefGid(oldChief);
            CommonResponse.getUpdate(oldChief).userInfo = ViewService.instance.createUserInfoView(oldChief);;
        }
        syncCityNodeView(oldChiefSet);
        
//        Map<Long, Long> lastCityWinnersMap = getCityWinners();
        if(lastCityWinners != null){
            if (lastCityWinners.size() > 0) {
                for(long allianceId : lastCityWinners.values()){
                    AllianceService.instance.refreshAllianceMembersEffects(allianceId);
                }
            }
            lastCityWinners.clear();
        }
        LoggerService.debug("startViceCityWarFightStage viceCityWar {}", war.toString());
    }

    private ViewViceCityWarRankItem getRankView(long cityNodeId,long allianceId) {
        ViceCityWar war = getWar();
//        Map<Long,Integer> allianceScoresMap = war.getScoresMap().get(cityNodeId);
//        if(allianceScoresMap == null || !allianceScoresMap.containsKey(allianceId)){
//            return null;
//        }
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (worldAlliance != null) {
            
            ViewViceCityWarRankItem rankView = new ViewViceCityWarRankItem();
            rankView.alliance = ViewService.instance.createAllianceSimplestView(worldAlliance);
            rankView.score = war.getAllianceCityScore(cityNodeId, allianceId);
            rankView.rank = war.getAllianceScoreRank(cityNodeId,allianceId);
            WorldUser chiefUser = WorldUserManager.getInstance().getUserRead(worldAlliance.getChiefId());
            rankView.alliance.chiefInfo = new ViewUserSimple();
            rankView.alliance.chiefInfo.id = chiefUser.getId();
            rankView.alliance.chiefInfo.icon = chiefUser.getSystemIcon();
            rankView.alliance.chiefInfo.customIcon = chiefUser.getCustomIcon();
            rankView.alliance.chiefInfo.name = chiefUser.getName();
            
            long mapAllianceCityNodeId = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity) == null ?
                    0 :  AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity).getNodeId();
            if(mapAllianceCityNodeId == 0){
                rankView.allianceCityPosX = -1;
                rankView.allianceCityPosY = -1;
            }else {
                rankView.allianceCityPosX = MapNode.idToX(mapAllianceCityNodeId);
                rankView.allianceCityPosY = MapNode.idToY(mapAllianceCityNodeId);
            }
            return rankView;
        }
        return null;
    }

    public List<ViewViceCityWarRankItem> getRankList(long userId,long cityNodeId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        List<ViewViceCityWarRankItem> ranks = new ArrayList<ViewViceCityWarRankItem>();
        if (user.hasAlliance()) {
            ViewViceCityWarRankItem view = this.getRankView(cityNodeId, user.getAllianceId());
            if (view != null)
                ranks.add(view);
        }
        if(cityRankViewsMap.get(cityNodeId) != null){
            ranks.addAll(cityRankViewsMap.get(cityNodeId));
        }
        return ranks;
    }

    public ViewViceCityWar getViceCityWarView() {
        try {
            ViewViceCityWar view = new ViewViceCityWar();
            List<Long> nodeInfos = new ArrayList<Long>();
            for(MapNode node : nodes){
                nodeInfos.add(node.getId());
                nodeInfos.add(node.getGid()*1l);
                nodeInfos.add(node.x()*1l);
                nodeInfos.add(node.y()*1l);
            }
            view.nodeInfos = nodeInfos;
            ViceCityWar war = getWar();
            if (war == null) {
                return null;
            }
            int timeLeft = 0;
            view.status = war.getStatus();
            switch (war.getStatus()) {
            case waitingNext:
                timeLeft = war.getStartFightTime() - Time.nowInt();
                Map<Long, Long> occupiedAlliancesMap = lastCityWinners;
                if(occupiedAlliancesMap != null && occupiedAlliancesMap.size() > 0){
                    List<String> list = new ArrayList<String>();
                    for(Entry<Long, Long> entry : occupiedAlliancesMap.entrySet()){
                        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(entry.getValue());
                        if (alliance != null) {
                            list.add(entry.getKey().toString());
                            list.add(entry.getValue().toString());
                            list.add(alliance.getName());
                            list.add(alliance.getShortName());
                            list.add(alliance.getFlag());
                        }
                    }
                    view.occupiedAlliances = list;
                }
                break;
            case Fighting:
                timeLeft = war.getFinishWarTime() - Time.nowInt();
                break;
            default:
                break;
            }
            view.timeLeft = timeLeft;
            return view;
        } catch (Exception e) {
            LoggerService.error("get ViceCitywar view failed", e);
            return null;
        }
    }

    public void broadcastWarStatus() {
        ViewViceCityWar message = getViceCityWarView();
        if (message != null) {
            List<Long> members = WorldUserManager.getInstance().getAllOnlineUserIdList();
            RPCSync.Response response = new RPCSync.Response();
            response.commonResponse.getUpdate().viewViceCityWar = message;
            response.success = true;
            response.sid = 0;
            WorldMessageManager.instance.send(members, response);
        }
    }


    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void tryBroadcastWarStatus(long allianceId) {
    }

    public void addTicker(ViewTicker ticker) {
        this.tickerQueue.add(ticker);
    }

    public ViceCityChief findCurrentViceCityChief(int cityGid) {
        ViceCityChief chief = null;
        if(viceCityChiefs.size() > 0){
            for (ViceCityChief c : viceCityChiefs) {
                if(c.getCityGid() == cityGid){
                    chief = c;
                    break;
                }
            }
        }
        return chief;
    }
    
    public void loadViceCityChiefs(){
        viceCityChiefs.clear();
        ViceCityWar currentWar = getWar();
        ViceCityWar lastWar = getLastWar();
        if(currentWar != null && currentWar.getStatus() == ViceCityWarStatus.waitingNext && lastWar != null && lastWar.getId() > 0){
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            if (dbTool != null) {
                viceCityChiefs = dbTool.findBy(ViceCityChief.class, new String[] { "war_id"}, new Object[] { lastWar.getId()});
            }
        }
    }
    
    public ViceCityChief getViceCityChiefByWarIdAndCityId(long warId,int cityGid){
        ViceCityChief viceCityChief= null;
        List<ViceCityChief> chiefs = new ArrayList<ViceCityChief>();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        if (dbTool != null) {
            chiefs = dbTool.findBy(ViceCityChief.class, new String[] { "war_id","city_gid"}, new Object[] { warId,cityGid});
        }
        if(chiefs.size() > 0){
            viceCityChief = chiefs.get(0);
        }
        return viceCityChief;
    }
    
    public int getUserChiefCity(long userId){
        int chiefCityId = 0;
        for(MapNode node : nodes){
            int cityGid = node.getGid();
            ViceCityChief viceCityChief =  findCurrentViceCityChief(cityGid);
            if(viceCityChief != null && userId == viceCityChief.getChiefId()){
                chiefCityId = cityGid;
                break;
            }
        }
        return chiefCityId;
    }
    
    public Set<ViceCityPackageLog> findAllViceCityPackageLogs() {
        ViceCityWar currentWar = getWar();
        ViceCityWar lastWar = getLastWar();
        long lastViceCityWarId = 0;
        if(currentWar != null && currentWar.getStatus() == ViceCityWarStatus.waitingNext && lastWar != null && lastWar.getId() > 0){
            lastViceCityWarId = lastWar.getId();
        }
        SortedSet<ViceCityPackageLog> set = new TreeSet<ViceCityPackageLog>(new Comparator<ViceCityPackageLog>() {
            @Override
            public int compare(ViceCityPackageLog o1, ViceCityPackageLog o2) {
                if (o1.getId() == o2.getId())
                    return 0;
                return o1.getId() > o2.getId() ? -1 : 1;
            }
        });
        if(lastViceCityWarId > 0){
            JdbcDBTool dbTool = this.storageManager.getMysqlStorageProvider().getDbTool();
            if (dbTool != null) {
                set.addAll(dbTool.queryList("select * from " + ViceCityPackageLog.EntryTableName + " where war_id=?", ViceCityPackageLog.class, new Object[] { lastViceCityWarId }));
            }
        }
       return set;
    }
    
    public Set<ViceCityPackageLog> findViceCityPackageLogs(ViceCityChief viceCityChief,boolean getAll) {
        SortedSet<ViceCityPackageLog> set = new TreeSet<ViceCityPackageLog>(new Comparator<ViceCityPackageLog>() {
            @Override
            public int compare(ViceCityPackageLog o1, ViceCityPackageLog o2) {
                if (o1.getId() == o2.getId())
                    return 0;
                return o1.getId() > o2.getId() ? -1 : 1;
            }
        });
        JdbcDBTool dbTool = this.storageManager.getMysqlStorageProvider().getDbTool();
        if (dbTool != null) {
            if(getAll){
                set.addAll(dbTool.queryList("select * from " + ViceCityPackageLog.EntryTableName + " where war_id=?", ViceCityPackageLog.class, new Object[] { viceCityChief.getWarId() }));
            }else {
                set.addAll(dbTool.findBy(ViceCityPackageLog.class,new String[] { "war_id" ,"chief_id"}, new Object[] { viceCityChief.getWarId(), viceCityChief.getChiefId()}));
            }
        }
        return set;
    }

    public int getSetViceCityChief(long userId) {
        int canSet = 0;
        WorldAlliance alliance = WorldAllianceManager.getInstance().getUserAlliance(userId);
        if(alliance != null && lastCityWinners.containsValue(alliance.getId()) && AllianceService.instance.isAllianceChief(userId)){
            for(Entry<Long, Long> entry : lastCityWinners.entrySet()){
                if(entry.getValue() == alliance.getId()){
                    MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(entry.getKey()); 
                    ViceCityChief viceCityChief = findCurrentViceCityChief(cityNode.getGid());
                    if(viceCityChief == null){
                        canSet = cityNode.getGid();
                        break;
                    }
                }
            }
        }
        return canSet;
    }

    public int getViceCityChiefGid(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
    	if(user == null)
    		return 0;
        int chiefGid = 0;
        int userChiefCity = 0;
        if (user.getFromServerId() == ConstantConfig.server_id) {
        	userChiefCity = getUserChiefCity(userId);
        }else {
            SpaceWar stWar = SpaceWarService.instance.getCurrentWar();
            if (stWar != null && stWar.isFight()) {
                userChiefCity = SpaceWarOfficerManager.instance.getUserChiefCity(userId);
            }
            SuperCarnivalWar scWar = SuperCarnivalService.instance.getCurrentWar();
            if (scWar != null && scWar.isFight()) {
                userChiefCity = SuperCarnivalOfficerManager.instance.getUserChiefCity(userId);
            }
		}
         
        Map<Integer, CityMemberConf> cityMemberConfMap = ConfigManager.getInstance().getCityMemberConfMap();
        if(userChiefCity > 0){
            for (Entry<Integer, CityMemberConf> entry : cityMemberConfMap.entrySet()) {
                if(entry.getValue().getCityGid() == userChiefCity){
                    chiefGid = entry.getKey();
                    break;
                }
            }
        }
        return chiefGid;
    }
    
    /**
     * 任命市长
     * @param id
     * @param targetUser
     */
    public void setViceCityChief(UserInfo alliancChief, UserInfo targetUser) {
        int cityGid = getSetViceCityChief(alliancChief.getId());
        ViceCityNode viceCityNode = null;
        for(MapNode node : nodes){
            if(node.getGid() == cityGid){
                viceCityNode =  (ViceCityNode)MapNodeManager.getInstance().getMapNodeRead(node.getId());
            }
        }
        ViceCityWar lastWar = getLastWar();
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(alliancChief.getAllianceId());
//        AllianceMember allianceChief = AllianceService.instance.getAllianceChief(worldAlliance.getId());
//        UserInfo userInfo = AccountService.instance.getUserInfo(allianceChief.getUserId());
        ViceCityChief viceCityChief = new ViceCityChief();
        viceCityChief.setWarId(lastWar.getId());
        viceCityChief.setAllianceId(worldAlliance.getId());
        viceCityChief.setChiefId(targetUser.getId());
        viceCityChief.setChiefName(targetUser.getName());
        viceCityChief.setChiefTime(Time.nowInt());
        Map<Integer, Integer> packages = Maps.newHashMap();
        for (ViceCityPackageConf conf : ConfigManager.getInstance().getViceCityPackageConfMap().values()) {
            packages.put(conf.getGid(), conf.getCount());
        }
        viceCityChief.setPackages(packages);
        viceCityChief.setStartTime(lastWar.getStartFightTime());
        viceCityChief.setFinishTime(lastWar.getFinishWarTime());
        viceCityChief.setCityGid(viceCityNode.getGid());
        
        storageManager.create(viceCityChief);
        
        CommonResponse.getUpdate(viceCityChief.getChiefId()).userInfo = ViewService.instance.createUserInfoView(viceCityChief.getChiefId());
    }

    public Map<Integer, Integer> getCityChiefEffectMap(UserInfo userInfo) {
        int viceCityChiefGid = getViceCityChiefGid(userInfo.getId());
        if (viceCityChiefGid > 0) {
            CityMemberConf memberConf = ConfigManager.getInstance().getCityMemberConfMap().get(viceCityChiefGid);
            return memberConf.getEffectMap();
        } else {
            return null;
        }
    }
    public int getCityChiefEffectValue(UserInfo userInfo, TechEffectType type) {
        int effectValue = 0;
        int viceCityChiefGid = getViceCityChiefGid(userInfo.getId());
        if(viceCityChiefGid > 0){
            CityMemberConf memberConf = ConfigManager.getInstance().getCityMemberConfMap().get(viceCityChiefGid);
            effectValue = memberConf.getEffect(type.getId());
        }
        return effectValue;
    }
    
    public void syncCityNodeView(Set<Long> users) {
        for (long userId : users) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu != null) {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(wu.getCityNodeId());
                if (mapNode != null && mapNode.isCity()) {
                    MapNodeManager.getInstance().sendMapNodeMessage(mapNode);
                }
            }
        }
    }
    
}
