package com.camelgames.doomsdayserver.valleywar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.OperateValleyWarLogType;
import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarMail;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.ValleyWarItem;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarDonateReward;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarScore;
import com.camelgames.doomsdayserver.bean.oplog.OperateValleyItemLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateValleyItemUseLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateValleyWarLog;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarUpdateAlliUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewValleyUserKill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.LoadValleyItemLogEvent;
import com.camelgames.doomsdayserver.schedule.LoadValleyItemUseLogEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyItemTakeEffect;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyUserInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarInspire;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarRetreatItem;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarSpyInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUserActScore;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarDonateUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarInspireUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarShop;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarUserScore;
import com.camelgames.doomsdayserver.valleywar.schedules.CheckValleyWarTickerEvent;
import com.camelgames.doomsdayserver.valleywar.schedules.LeaveAllianceEvent;
import com.camelgames.doomsdayserver.valleywar.schedules.LoadValleyWarInitDataEvent;
import com.camelgames.doomsdayserver.valleywar.schedules.UpdateValleyActServerEvent;
import com.camelgames.doomsdayserver.valleywar.schedules.ValleyWarKillTikerEvent;
import com.camelgames.doomsdayserver.valleywar.schedules.ValleyWarPosTickerEvent;
import com.camelgames.doomsdayserver.valleywar.schedules.ValleyWarScoreTikerEvent;
import com.camelgames.doomsdayserver.valleywar.schedules.ValleyWarUpdateAlliUserDataEvent;
import com.camelgames.doomsdayserver.valleywar.view.ViewAlliTroopInfo;
import com.camelgames.doomsdayserver.valleywar.view.ViewFormation;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarAlliMsg;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarField;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarItem;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarMatchingMap;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarSpy;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ValleyWarService {

    public static ValleyWarService instance = new ValleyWarService();

    private Map<Integer, List<ViewAlliance>> rankInfoByGroupId = new ConcurrentHashMap<Integer, List<ViewAlliance>>();

    private Map<Integer, Long> rankInfoRefTime = new ConcurrentHashMap<Integer, Long>();
    
    private Map<Long, Map<Long, Integer>> inspireUserMap = new ConcurrentHashMap<Long, Map<Long, Integer>>();
    private Map<Long, Long> inspireUserRefTime = new ConcurrentHashMap<>(); 

    protected GameStorageManager storageManager;

    public ValleyWarService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(OperateValleyItemLog log) {
        this.storageManager.create(log);
    }

    public void create(OperateValleyItemUseLog log) {
        this.storageManager.create(log);
    }

    public void onBootstrap() {
        ValleyWarDataManager.instance.loadInitData();

        ScheduleEventManager.instance.submitWithFixedDelay(new LoadValleyWarInitDataEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateValleyActServerEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckValleyWarTickerEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new ValleyWarPosTickerEvent(), Time.Minute, Time.Minute);
        
        ScheduleEventManager.instance.submit(new ValleyWarScoreTikerEvent(getStartTickerTime(15) - Time.nowLong()));
        ScheduleEventManager.instance.submit(new ValleyWarKillTikerEvent(getStartTickerTime(45) - Time.nowLong()));
        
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
        List<ActivityExhibitionItem> items = ValleyWarActivityManager.instance.getValidActivityExhibitionItems(userId);
        for (ActivityExhibitionItem item : items) {
            CommonResponse.addUpdateView(userId, item);
        }
    }

    public void processLogin(UserInfo user) {

    }

    public List<ViewValleyWarField> getValleyWarBattleInfo(UserInfo user) {
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();

        List<ValleyWar> warList = ValleyWarDbToolManager.instance.getCurrentWarList(user.getAllianceId(),
                act.getActId());
        List<Long> warIdList = warIdList(warList);
        Map<Long, ValleyAlliInfo> alliMap = ValleyWarDbToolManager.instance.findAlliMap(warList);
        Map<String, ViewValleyWarField> fieldMap = Maps.newHashMap();
        Map<Long, ValleyWarUser> warUserMap = ValleyWarDbToolManager.instance.findValleyWarUser(user.getId(), warIdList);
        for (ValleyWar war : warList) {
            if (war.getAttAllianceId() == user.getAllianceId()) {
                ViewValleyWarField field = fieldMap.get(war.getWarKey());
                if (field == null) {
                    field = new ViewValleyWarField();

                    ValleyAlliInfo atkAlli = alliMap.get(war.getAttAllianceId());
                    field.selfMsg.id = atkAlli.getId();
                    field.selfMsg.shortName = atkAlli.getShortName();
                    field.selfMsg.name = atkAlli.getName();
                    field.selfMsg.flag = getAllianceCustomFlagStr(atkAlli.getFlag(), atkAlli.getCustomFlag(), atkAlli.getCustomFlagEffect());
                    field.selfMsg.serverId = atkAlli.getServerId();
                    field.selfMsg.power = atkAlli.getPower();
                    field.selfMsg.attScore = war.getAtkScore();
                    field.selfMsg.attMemberCount = war.getAtkMemberCount();
                    field.selfMsg.attLostCount = war.getAtkLostCount();

                    ValleyAlliInfo defAlli = alliMap.get(war.getDefAllianceId());
                    field.msg.id = defAlli.getId();
                    field.msg.shortName = defAlli.getShortName();
                    field.msg.name = defAlli.getName();
                    field.msg.flag = getAllianceCustomFlagStr(defAlli.getFlag(), defAlli.getCustomFlag(), defAlli.getCustomFlagEffect());
                    field.msg.serverId = defAlli.getServerId();
                    field.msg.power = defAlli.getPower();
                    field.msg.warId = war.getId();
                    field.msg.defScore = war.getDefScore();
                    field.msg.memberCount = getJoinMemberSize(war.getId());
                    field.selfMsg.memberNumeber = war.getAtkMemberCount();

                    field.startTime = war.getStartTime();
                    field.endTime = war.getEndTime();
                    // field.canAttack = checkAttack(user, war.getId(),
                    // war.getActId()) && haveSoldiers(war.getId(),
                    // user.getId());
                    field.canAttack = checkAttack(user, war.getId(), warList) ? haveSoldiers(war.getId(), warUserMap) : 0;
                    fieldMap.put(war.getWarKey(), field);
                }
            }
        }
        for (ValleyWar war : warList) {
            if (war.getAttAllianceId() == user.getAllianceId()) {
                continue;
            }
            ViewValleyWarField field = fieldMap.get(war.getWarKey());
            if (field == null) {
                continue;
            }
            field.msg.attScore = war.getAtkScore();
            field.selfMsg.defScore = war.getDefScore();
            field.msg.totalScore = field.msg.attScore + field.msg.defScore;
            field.selfMsg.warId = war.getId();
            field.selfMsg.totalScore = field.selfMsg.attScore + field.selfMsg.defScore;
            field.selfMsg.memberCount = getJoinMemberSize(war.getId());
            field.msg.memberNumeber = war.getAtkMemberCount();
            field.valleyWarStatus = act.getActStatus(field.startTime).id();
            field.msg.attMemberCount = war.getAtkMemberCount();
            field.msg.attLostCount = war.getAtkLostCount();
            // order by s desc, c.m asc, c.l asc, power desc
            if (field.selfMsg.attScore.intValue() == field.msg.attScore.intValue()) {
                if (field.selfMsg.attMemberCount.intValue() == field.msg.attMemberCount.intValue()) {
                    if (field.selfMsg.attLostCount.intValue() == field.msg.attLostCount.intValue()) {
                        if (field.selfMsg.power.longValue() == field.msg.power.longValue()) {
                            field.selfWin = field.selfMsg.id > field.msg.id;
                        } else {
                            field.selfWin = field.selfMsg.power > field.msg.power;
                        }
                    } else {
                        field.selfWin = field.selfMsg.attLostCount.intValue() < field.msg.attLostCount.intValue();
                    }
                } else {
                    field.selfWin = field.selfMsg.attMemberCount.intValue() < field.msg.attMemberCount.intValue();
                }
            } else {
                field.selfWin = field.selfMsg.attScore > field.msg.attScore;
            }
        }
        
        LoggerService.debug("getValleyWarBattleInfo user:{} ,fieldWarKeys:{}",user.getId(),fieldMap.keySet());
        return Lists.newArrayList(fieldMap.values());
    }

    public List<ViewValleyWarSpy> viewSpyActive(List<ValleyWarSpyInfo> spyList, int count, ValleyUserInfo userInfo,
            ValleyAlliInfo alliInfo) {
        List<ViewValleyWarSpy> list = Lists.newArrayList();
        ViewValleyWarSpy view = new ViewValleyWarSpy();
        for (ValleyWarSpyInfo info : spyList) {
            view = new ViewValleyWarSpy();

            view.techs = info.getTechs();
            view.solider = GameUtility.convertMapToIntList(info.getSoliders());
            view.spyTimes = info.getSpyTime();
            if (userInfo != null) {
                view.icon = userInfo.getSystemIcon();
                view.customIcon = userInfo.getCustomIcon();
                view.name = userInfo.getName();
                view.serverId = userInfo.getServerId();
                view.userId = userInfo.getId();
            }
            if (alliInfo != null) {
                view.alliShortName = alliInfo.getShortName();
            }
            if (info.getItemId() != 0) {
                view.itemBuffs = Lists.newArrayList();

                view.itemBuffs.add(info.getItemId());
                view.itemBuffs.add(info.getItemLevel());
            }
            list.add(view);
        }
        return list;
    }

    public List<Integer> fillPet(int gid, int lv) {
        List<Integer> ret = Lists.newArrayList();
        ret.add(gid);
        ret.add(lv);
        return ret;
    }

    public ViewValleyWarMatchingMap viewValleyWarMatchingMapTop(UserInfo user) {
        ViewValleyWarMatchingMap map = new ViewValleyWarMatchingMap();

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        List<Map> resultMap = ValleyWarDbToolManager.instance.getAlliMsgByGrade(act.getActId(), ValleyActAlliGrade.Top32.id(), conf.getServerMap().get(ConstantConfig.server_id));

        for (Map resultItem : resultMap) {
            ViewValleyWarAlliMsg msg = new ViewValleyWarAlliMsg();
            msg.id = ((Number) resultItem.get("id")).longValue();
            msg.name = resultItem.get("name").toString();
            msg.shortName = resultItem.get("short_name").toString();
            String flag = resultItem.get("flag").toString();
            long customFlag = ((Number) resultItem.get("custom_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("custom_flag_effect")).intValue();
            msg.flag = getAllianceCustomFlagStr(flag, customFlag, customFlagEffect);
            msg.serverId = ((Number) resultItem.get("server_id")).intValue();
            int g = ((Number) resultItem.get("grade")).intValue();

            map.group32.add(msg);

            if (g >= ValleyActAlliGrade.Top16.id()) {
                map.group16.add(msg.id);
            }
            if (g >= ValleyActAlliGrade.Top8.id()) {
                map.group8.add(msg.id);
            }
            if (g >= ValleyActAlliGrade.Top4.id()) {
                map.group4.add(msg.id);
            }
            if (g >= ValleyActAlliGrade.Top2.id()) {
                map.group2.add(msg.id);
            }
            if (g >= ValleyActAlliGrade.Champion.id()) {
                map.group1.add(msg.id);
            }
        }

        return map;
    }

    public List<ViewAlliance> viewValleyTopFourRank(UserInfo user) {
        ViewValleyWarMatchingMap map = new ViewValleyWarMatchingMap();

        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        List<Map> resultMap = ValleyWarDbToolManager.instance.getAlliRankByGrade(act.getActId(),
                ValleyActAlliGrade.Top4.id(), conf.getServerMap().get(ConstantConfig.server_id));
        List<ViewAlliance> list = Lists.newArrayList();
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewAlliance view = new ViewAlliance();
            view.id = ((Number) resultItem.get("id")).longValue();
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            view.shortName = (String) resultItem.get("short_name");
            view.name = (String) resultItem.get("name");
            view.commonRankIndex = i + 1;
            view.memberCount = ((Number) resultItem.get("member_count")).intValue();
            view.power = ((Number) resultItem.get("power")).longValue();
            String flag = (String) resultItem.get("flag");
            long customFlag = ((Number) resultItem.get("custom_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("custom_flag_effect")).intValue();
            view.flag = this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect);
            list.add(view);
        }
        return list;
    }

    public List<ViewFormation> getValleyWarFieldInfo(Long alliId, long warId) {
        List<ViewFormation> list = Lists.newArrayList();
        ViewFormation view = new ViewFormation();
        ValleyWar war = ValleyWarDbToolManager.instance.findWar(warId);
        
        Map<Integer, Integer> spyMap = ValleyWarDbToolManager.instance.findValleySpyInfo(warId);
        List<ValleyWarNode> nodeList = ValleyWarDbToolManager.instance.findValleyWarNodes(warId);
        long attAllianceId = war.getAttAllianceId();
        long defAllianceId = war.getDefAllianceId();
        ValleyWarInspire attInspire = ValleyWarDbToolManager.instance.findValleyWarInspire(war.getActId(), attAllianceId);
        ValleyWarInspire defInspire = ValleyWarDbToolManager.instance.findValleyWarInspire(war.getActId(), defAllianceId);
        
        for (ValleyWarNode node : nodeList) {
        	ValleyWarInspire inspire = null;
        	if(node.getAlliId() == attAllianceId) {
        		inspire = attInspire;
        	}else {
        		inspire = defInspire;
			}
        	
            view = new ViewFormation();
            view.nodeId = node.getNodeId();
            view.battled = node.getDefCount() == 0 ? false : true;
            view.fail = node.getWinUserId() != 0 ? false : true;
            if(node.getWinUserId() != 0 || node.getAlliId() == alliId || spyMap.containsKey(node.getNodeId())) {
            	view.nodeScore = node.getScore();
            }
            if (node.getUserId() != 0 && (node.getAlliId() == alliId || spyMap.containsKey(node.getNodeId())) ) {
                view.allSoldiers = GameUtility.convertMapToIntList(node.getOldSoliders());
                view.soldiers = GameUtility.convertMapToIntList(node.getNewSoliders());
                view.killSoldiers = GameUtility.convertMapToIntList(node.getKillSoliders());
                view.defCount = node.getDefCount();
                view.buffList = node.getBuffList();
                view.itemBuffs = new ArrayList<Integer>();
                view.titanSkinInfo = node.getTitanSkinInfo();
                view.techs = node.getTechs();
                if(inspire != null) {
                	view.inspire = inspire.getActiveLevel();
                }
                if (node.getItemId() != 0) {
                    view.itemBuffs.add(node.getItemId());
                    view.itemBuffs.add(node.getItemLevel());
                    ValleyFormation formation = ValleyWarDbToolManager.instance.findFormation(alliId, war.getActId(), node.getNodeId());
                    if(formation != null && formation.getUseUser() > 0) {
                    	view.itemUseUser = formation.getUseUser();
                    }
                }
                ValleyUserInfo userInfo = ValleyWarDbToolManager.instance.findUser(node.getUserId());
                if (userInfo != null) {
                    view.userId = node.getUserId();
                    view.name = userInfo.getName();
                    view.power = node.getPower();
                    view.icon = userInfo.getSystemIcon();
                    view.customIcon = userInfo.getCustomIcon();
                }
            }

        	view.spy = spyMap.containsKey(node.getNodeId());
            list.add(view);
        }
        return list;
    }
    
    public Map<Long, Integer> getInspireUsers(ValleyAct act, UserInfo user) {
        if (inspireUserMap.containsKey(user.getAllianceId()) && inspireUserRefTime.get(user.getAllianceId()) >= Time.nowLong() - 5 * Time.Second) {
            return inspireUserMap.get(user.getAllianceId());
        }
        List<ValleyWarInspireUser> lst = ValleyWarService.instance.findValleyWarInspireUsers(act.getActId(), user.getAllianceId());
        Map<Long, Integer> ret = Maps.newHashMap();
        for (ValleyWarInspireUser vu : lst) {
            ret.put(vu.getUserId(), vu.getTotal());
        }
        inspireUserMap.put(user.getAllianceId(), ret);
        inspireUserRefTime.put(user.getAllianceId(), Time.nowLong());
        return ret;
    }

    public List<ViewAlliance> getRankList(ValleyAct act, int groupId, int serverGrop, boolean rankMial) {
        if (rankInfoRefTime.containsKey(groupId) && rankInfoRefTime.get(groupId) > act.getFinalStageDays().get(0) && !rankMial) {
            return rankInfoByGroupId.get(groupId);
        }

        if (rankInfoRefTime.containsKey(groupId) && rankInfoRefTime.get(groupId) >= Time.nowLong() - 1 * Time.Minute && !rankMial) {
            return rankInfoByGroupId.get(groupId);
        }

        List<ViewAlliance> list = Lists.newArrayList();
        List<Long> stList = Lists.newArrayList();
        stList.addAll(act.getGroupStageDays());
        List<Map> resultMap = ValleyWarDbToolManager.instance.queryValleyRankList(act.getActId(), groupId, stList, serverGrop);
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
        if (!rankMial) {
            rankInfoRefTime.put(groupId, Time.nowLong());
            rankInfoByGroupId.put(groupId, list);
        }

        return list;
    }
    
    public List<ViewAlliTroopInfo> viewAlliTroopInfoList(long warId) {
        List<ViewAlliTroopInfo> viewList = Lists.newArrayList();
        List<ValleyWarUser> list = ValleyWarDbToolManager.instance.findValleyWarUser(warId);
        for (ValleyWarUser war : list) {
            ViewAlliTroopInfo view = new ViewAlliTroopInfo();
            WorldUser user = WorldUserManager.getInstance().getUserRead(war.getUserId());
            view.userId = user.getId();
            view.name = user.getName();
            view.icon = user.getSystemIcon();
            view.customIcon = user.getCustomIcon();
            view.iconBox = user.getIconBox();
            view.allSoldiers = GameUtility.convertMapToIntList(war.getOldSoliders());
            view.curSoldiers = GameUtility.convertMapToIntList(war.getNewSoliders());
            view.killSoldiers = GameUtility.convertMapToIntList(war.getKillSoliders());
            view.power = WarriorConfManager.getInstance().getWarriorPower(war.getNewSoliders());
            viewList.add(view);
        }
        return viewList;

    }

    public String getAllianceCustomFlagStr(String flag, long customFlag, int customFlagEffect) {
        if (customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect
                    : customFlagEffect;
            return flag + ";" + customFlag + "," + flagEffect;
        }
        return flag;
    }

    public void checkJoin(long allianceId, long userId, ValleyWarActivityConf conf) {
        AllianceMember mem = AllianceService.instance.getAllianceMember(allianceId, userId);
        Assertion.notNull(mem, RPCErrorType.ErrorDataError, "alliance %d userId %d not exists", allianceId, userId);
        int cityLevel = CityService.instance.getCityLevel(userId);
        Assertion.isTrue(Time.nowInt() - mem.getJoinTime() >= conf.getJoinAlliance(), RPCErrorType.ErrorValleyJoinAllianceTimeLimit, "user %d join alliance time is less than  day", userId);
        Assertion.isTrue(cityLevel >= conf.getCityLevel(), RPCErrorType.ErrorValleyCityLevelLimit, "user %d city level %d is less than %d", userId, cityLevel, conf.getCityLevel());
    }

    public void checkPrepareTime(ValleyAct act) {
        Assertion.isTrue(act.isSettle(), RPCErrorType.ErrorValleyWithinOneHour, "act %d not settle", act.getActId());
    }

    public int getJoinMemberSize(long warId) {
        return ValleyWarDbToolManager.instance.getReadDbTool().getJdbcTemplate()
                .queryForList(
                        "select id from " + ValleyWarNode.EntryTableName + " where war_id=" + warId + " and user_id>0",
                        Long.class)
                .size();
    }

    public List<Long> getJoinWarIds(long userId) {
        return ValleyWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList(
                "select distinct war_id from " + ValleyWarNode.EntryTableName + " where user_id=" + userId, Long.class);
    }

    public boolean checkAttack(UserInfo user, long warId, List<ValleyWar> warList) {
        Long attAlliId = (long) 0;
        Long defAlliId = (long) 0;
        for (ValleyWar war : warList) {
            if (war.getId() == warId) {
                attAlliId = war.getDefAllianceId();
                defAlliId = war.getAttAllianceId();
                break;
            }
        }
        for (ValleyWar war : warList) {
            if (defAlliId - war.getDefAllianceId() == 0 && attAlliId - war.getAttAllianceId() == 0) {
                List<ValleyWarNode> nodeList = ValleyWarDbToolManager.instance.findValleyWarNodes(war.getId());
                for (ValleyWarNode node : nodeList) {
                    if (node.getUserId() == user.getId()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int haveSoldiers(long warId, Map<Long, ValleyWarUser> warUserMap) {
        ValleyWarUser user = warUserMap.get(warId);
        if (user == null) {
            return 3;
        }
        if (user.getNewSoliders().size() > 0) {
            return 2;
        }
        return 1;
    }

    public void updateAlliUserData(UserInfo user) {
        RPCValleyWarUpdateAlliUserData.Request r = new RPCValleyWarUpdateAlliUserData.Request();
        r.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        r.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());

        ValleyWarUpdateAlliUserDataEvent ent = new ValleyWarUpdateAlliUserDataEvent(10 * Time.Minute, user.getId(), r);
        if (ScheduleEventManager.instance.hasFuture(ent.getId())) {
            return;
        }
        ScheduleEventManager.instance.submit(ent);
    }

    public List<Long> warIdList(List<ValleyWar> warList) {
        List<Long> list = Lists.newArrayList();
        for (ValleyWar war : warList) {
            list.add(war.getId());
        }
        return list;
    }

    public Map<Integer, Integer> getItemLeftCount(long userId, long warId) {
//        int date = OperateLogService.instance.getDateId(Time.nowLong());
//        ValleyWarUseItemLog itemLog = ValleyWarDbToolManager.instance.findUserItemLog(userId, date, warId);
//
//        Map<Integer, ValleyItemConstantConf> confMap = ConfigManager.getInstance().getValleyItemConstantConfMap();
        Map<Integer, Integer> itemMap = Maps.newConcurrentMap();

//        for (ValleyItemConstantConf conf : confMap.values()) {
//            if (warId == 0 && conf.isDefend()) {
//                itemMap.put(conf.getGid(), conf.getUsecount());
//            }
//            if (warId != 0 && conf.isAttack()) {
//                itemMap.put(conf.getGid(), conf.getUsecount());
//            }
//        }
//        if (itemLog != null) {
//            for (ValleyItemConstantConf conf : confMap.values()) {
//                if (warId == 0 && conf.isDefend()) {
//                    itemMap.put(conf.getGid(), itemMap.get(conf.getGid()) - itemLog.getItemCount(conf.getGid()));
//                }
//                if (warId != 0 && conf.isAttack()) {
//                    itemMap.put(conf.getGid(), itemMap.get(conf.getGid()) - itemLog.getItemCount(conf.getGid()));
//                }
//            }
//        }
        return itemMap;

    }

    public void valleyWarRetreatItem() {
        List<ValleyWarRetreatItem> list = ValleyWarDbToolManager.instance.valleyWarRetreatItemList();
        List<Long> ids = Lists.newArrayList();
        for (ValleyWarRetreatItem item : list) {
            ids.add(item.getId());
            UserInfo user = AccountService.instance.getUserInfo(item.getUserId());
            if (user == null || !user.isLocalUser()) {
                continue;
            }
            ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(item.getActId());
            if (conf != null) {
                item.setRetreat(true);
                ValleyWarMailManager.repatriateItemMail(item.getUserId(), conf, item.getGid(), item.getLevel(), IdEnum.get(ValleyWarMail.class, item.getFtype()), item.getOperateUserName(),item.getNodeId());
            }
        }
        if (ids.size() != 0) {
            ValleyWarDbToolManager.instance.getWriteDbTool().executeUpdate("update " + ValleyWarRetreatItem.EntryTableName + " set retreat=1 where id in (" + GameUtility.convertListToString(ids)
                    + ")", new Object[] {});
        }

    }

    public void leaveAlliance(long allianceId, long userId) {
        ScheduleEventManager.instance.submit(new LeaveAllianceEvent(allianceId, userId));
    }

    public void loadValleyItemLog(long userId) {
        ScheduleEventManager.instance.submit(new LoadValleyItemLogEvent(userId));
    }

    public void loadValleyItemUseLog(long userId, long warId, int nodeId, int itemId) {
        ScheduleEventManager.instance.submit(new LoadValleyItemUseLogEvent(userId, warId, nodeId, itemId));
    }

    public List<ValleyWarItem> findValleyWarItem(long userId) {
        return this.storageManager.query(ValleyWarItem.class, userId);
    }

    public void createLocalDBEntry(EntryObject entry) {
        this.storageManager.create(entry);
    }
    
    public void updateLocalDBEntry(EntryObject entry) {
        this.storageManager.update(entry);
    }

    public void deleteLocalDBEntry(EntryObject entry) {
        this.storageManager.delete(entry);
    }
    
    public void createValleyWarItem(ValleyWarItem item) {
        this.storageManager.create(item);
        CommonResponse.addCreateView(item.getUserId(), item.toView());
    }
    
    public void updateValleyWarItem(ValleyWarItem item) {
        this.storageManager.update(item);
        CommonResponse.addUpdateView(item.getUserId(), item.toView());
    }
    
    public void deleteValleyWarItem(ValleyWarItem item) {
        this.storageManager.delete(item);
        CommonResponse.addDeleteView(item.getUserId(), ViewValleyWarItem.class, item.getId());
    }

    public ValleyWarItem findValleyWarItem(long userId, int gid) {
        List<ValleyWarItem> items = findValleyWarItem(userId);
        for (ValleyWarItem item : items) {
            if (item.getGid() == gid) {
                return item;
            }
        }
        return null;
    }

    public ValleyWarShop findValleyWarShop(long userId) {
        ValleyWarShop shop = this.storageManager.getCross(ValleyWarShop.class, userId);
        if (shop == null) {
            shop = new ValleyWarShop();
            shop.setUserId(userId);
            shop.setRefreshCount(0);
            shop.refresh();
            this.createLocalDBEntry(shop);
        }
        return shop;
    }

    public List<ValleyWarInspireUser> findValleyWarInspireUser(long userId) {
        return this.storageManager.query(ValleyWarInspireUser.class, userId);
    }

    public ValleyWarInspireUser findValleyWarInspireUser(long userId, long activityId) {
        List<ValleyWarInspireUser> lst = findValleyWarInspireUser(userId);
        for (ValleyWarInspireUser user : lst) {
            if (user.getActId() == activityId) {
                return user;
            }
        }
        return null;
    }
    
    

    public List<ValleyWarInspireUser> findValleyWarInspireUsers(long activityId, long allianceId) {
        return this.storageManager.getDbTool().findBy(ValleyWarInspireUser.class, new String[] { "act_id", "alli_id" },
                new Object[] { activityId, allianceId });
    }
    
    
    public void valleyItemTakeEffect() {
        List<ValleyItemTakeEffect> list = ValleyWarDbToolManager.instance.valleyItemTakeEffectList();
        List<Long> ids = Lists.newArrayList();
        for (ValleyItemTakeEffect item : list) {
            ids.add(item.getId());
            UserInfo user = AccountService.instance.getUserInfo(item.getUserId());
            if (user == null || !user.isLocalUser()) {
                continue;
            }
            ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(item.getActId());
            if (conf != null) {
                item.setComplete(1);
                ValleyWarMailManager.ItemTackEffectMail(item.getUserId(), conf, item.getGid(),item.getScore(),item.getAttkServerId(),item.getAttkAllianceName(),item.getAttkAllianceShortName());
                ValleyWarService.instance.log(item.getUserId(), OperateValleyWarLogType.DefendItem, 1);
                ValleyWarService.instance.log(user.getId(), OperateValleyWarLogType.DefendItemScore, item.getScore());
                ValleyWarService.instance.log(user.getId(), OperateValleyWarLogType.Score, item.getScore());
                ValleyWarUserActScore userActScore = ValleyWarDbToolManager.instance.findValleyWarUserActScore(item.getUserId(), item.getActId());
                if(userActScore != null) {
                	userActScore.addScore(item.getScore());
                	ValleyWarDbToolManager.instance.updateValleyWarUserActScore(userActScore);
                }
            }
        }
        if (ids.size() != 0) {
            ValleyWarDbToolManager.instance.getWriteDbTool().executeUpdate("update " + ValleyItemTakeEffect.EntryTableName + " set complete=1 where id in (" + GameUtility.convertListToString(ids)
                    + ")", new Object[] {});
        }

    }
    
    public ValleyWarDonateUser findDonateUser(long userId, long activityId) {
        List<ValleyWarDonateUser> list = this.storageManager.query(ValleyWarDonateUser.class, userId);
        for (ValleyWarDonateUser entry : list) {
            if (entry.getActId() == activityId) {
                return entry;
            }
        }
        return null;
    }
    
    public int getDonateRewardCount(long userId, long activityId) {
        int count = 0;
        ValleyWarDonateUser entry = ValleyWarService.instance.findDonateUser(userId, activityId);
        if (entry == null) {
            return count;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(activityId);
        Map<Integer, ValleyWarDonateReward> donateRewardConf = conf.getValleyWarDonateRewardConf();
        
        for (Entry<Integer, ValleyWarDonateReward> entrySet : donateRewardConf.entrySet()) {
            ValleyWarDonateReward donate = entrySet.getValue();
            int status = entry.getStatus().get(donate.getPhase() - 1);
            if (status == 0 && entry.getPoint() >= donate.getPoints()) {
                count++;
            }
        }
        return count;
    }
    
    public List<ValleyWarDonateUser> findDonateUser(long activityId) {
        return this.storageManager.getDbTool().findBy(ValleyWarDonateUser.class, "act_id", activityId);
    }
    
    public List<ValleyWarDonateUser> findDonateUserByUserId(long userId) {
        return this.storageManager.query(ValleyWarDonateUser.class, userId);
    }
    
    public List<ValleyWarUserScore> findUserScoresByUserId(long userId) {
        return this.storageManager.query(ValleyWarUserScore.class, userId);
    }
    
    public List<ValleyWarUserScore> findUserScores(long activityId) {
        return this.storageManager.getDbTool().findBy(ValleyWarUserScore.class, "act_id", activityId);
    }
    
    public int getUserScoresRewardCount(long userId, long activityId) {
        int count = 0;
        ValleyWarUserScore entry = this.findUserScore(userId, activityId);
        if (entry == null) {
            return count;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(activityId);
        List<ValleyWarScore> scoreConfs = conf.getScoreConfs();
        for (int i = 0; i < scoreConfs.size(); i++) {
            ValleyWarScore scoreConf = scoreConfs.get(i);
            int status = entry.getStatus().get(i);
            if (status == 0 && entry.getScore() >= scoreConf.getPoint()) {
                count++;
            }
        }
        return count;
    }
    
    public ValleyWarUserScore findUserScore(long userId, long activityId) {
        List<ValleyWarUserScore> list = this.storageManager.query(ValleyWarUserScore.class, userId);
        for (ValleyWarUserScore entry : list) {
            if (entry.getActId() == activityId) {
                return entry;
            }
        }
        return null;
    }
    
    public ValleyWarUserScore getOrCreateUserScore(long userId, long activityId) {
        ValleyWarUserScore score = this.findUserScore(userId, activityId);
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(activityId);
        if (conf == null) {
            return null;
        }
        List<ValleyWarScore> scoreConfs = conf.getScoreConfs();
        if (score == null) {
            score = new ValleyWarUserScore();
            score.setActId(activityId);
            score.setUserId(userId);
            
            List<Integer> status = Lists.newArrayList();
            for (int i = 0; i < scoreConfs.size(); i++) {
                status.add(0);
            }
            score.setStatus(status);
            ValleyWarService.instance.createLocalDBEntry(score);
        }
        return score;
    }

    public void addUserScore(long userId, long count) {
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ValleyWarUserScore score = getOrCreateUserScore(userId, act.getActId());
        if (score == null) {
            return;
        }
        score.setScore(score.getScore() + count);
        ValleyWarService.instance.updateLocalDBEntry(score);
        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
    }
    
    public void log(long userId, OperateValleyWarLogType type, int count) {
        OperateValleyWarLog log = OperateLogService.instance.tryCreateValleyWarLog(userId);
        if (log == null) {
            return;
        }
        switch(type) {
        case Score:
            log.setScore(log.getScore() + count);
            break;
        case AllianceScore:
            log.setAllianceScore(log.getAllianceScore() + count);
            break;
        case DonateReward:
            log.setDonateCoin(log.getDonateCoin() + count);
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
        default:
            break;
        }
        OperateLogService.instance.updateLog(log);
    }

	public void SyncFormationBuffList(long userId) {
		ValleyAct act = ValleyWarDataManager.instance.getCurAct();
		if(act != null) {
			UserInfo user = AccountService.instance.getUserInfo(userId);
			if(user != null) {
				ValleyFormation formation = ValleyWarDbToolManager.instance.findFormationByUserId(user.getAllianceId(), act.getActId(), userId);
				if(formation != null) {
					List<Integer> buffList = CityService.instance.getBuffList(user);
					List<Integer> effeList = BattleService.instance.getCrossMineBattleEffects(user.getId());
					formation.setBuffList(buffList);
					formation.setTechs(effeList);
					ValleyWarDbToolManager.instance.updateValleyFormation(formation);
				}
			}
			
		}
	}
	
	public List<ViewValleyUserKill> getUserKillRankList(long warId,long defendWarId) {
        List<ViewValleyUserKill> list = Lists.newArrayList();
        ValleyWar war = ValleyWarDbToolManager.instance.findWar(warId);
        
        Assertion.isTrue(war != null, RPCErrorType.ErrorValleyStatusChanged, "war %d not exists", war.getId());
        
        List<ValleyWarUser> attWarUsers = ValleyWarDbToolManager.instance.findValleyWarUser(warId);
        
        Collections.sort(attWarUsers, new Comparator<ValleyWarUser>() {
            @Override
            public int compare(ValleyWarUser o1, ValleyWarUser o2) {
                return o1.compareTo(o2);
            }
        });
        List<Long> warUserIds = Lists.newArrayList();
        
        List<ValleyWarNode> nodeList = ValleyWarDbToolManager.instance.findValleyWarNodes(defendWarId);
        List<Long> memberIds = Lists.newArrayList();
        for(ValleyWarNode node : nodeList) {
        	if(node.getUserId() > 0) {
        		memberIds.add(node.getUserId());
        	}
        }
        
        int index = 0;
        for (int i = 0; i < attWarUsers.size(); i++) {
            ValleyWarUser wUser = attWarUsers.get(i);
            if(wUser.getAttNodeId() <= 0)
            	continue;
            ViewValleyUserKill viewKill = new ViewValleyUserKill();
            ViewUserSimple viewUserSimple = ViewService.instance.createUserInfoViewByOthers(wUser.getUserId());
            if(viewUserSimple == null) {
            	LoggerService.error("Valleywar getUserKillRankList null user_id :{}",wUser.getUserId());
            	continue;
            }
            index ++;
            viewUserSimple.commnRankScore = (long)wUser.getKillSoliderPop();
            viewUserSimple.commonRankIndex = index;
            
            viewKill.userInfo = viewUserSimple;
            viewKill.currentSolider = wUser.getNewSoliders() != null? WarriorConfManager.getInstance().getWarriorPopulation(wUser.getNewSoliders()) : 0;
            viewKill.maxSolider = wUser.getOldSoliders() != null? WarriorConfManager.getInstance().getWarriorPopulation(wUser.getOldSoliders()) : 0;
            
            viewKill.attackNode = wUser.getAttNodeId() > 0;
            
            list.add(viewKill);
            warUserIds.add(wUser.getUserId());
        }
        
        for(Long memberId : memberIds) {
        	if(!warUserIds.contains(memberId)) {
        		ViewValleyUserKill viewKill = new ViewValleyUserKill();
        		ViewUserSimple viewUserSimple = ViewService.instance.createUserInfoViewByOthers(memberId);
        		viewKill.currentSolider = 0;
        		viewKill.maxSolider = 0;
        		viewKill.userInfo = viewUserSimple;
        		list.add(viewKill);
        	}
        }

        return list;
    }
}
