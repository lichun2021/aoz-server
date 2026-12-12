package com.camelgames.doomsdayserver.service.kingdomwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameCountryFlag;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.KingdomPresidentPackage;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoExpedition;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoMerge;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMember;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMemberRequest;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomPackageLog;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomWar;
import com.camelgames.doomsdayserver.bean.mail.ExpeditionWarMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.KingdomMemberConf;
import com.camelgames.doomsdayserver.configs.KingdomPackageConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarCate;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNotifyPresidentPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPresidentPackageInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPresidentPackageInfo.ViewPresidentPackageUser;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarOfficerManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalOfficerManager;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class KingdomService {

    public static KingdomService instance;

    private GameStorageManager storageManager;
    private KingdomInfo currentKingdomInfo;
    private List<KingdomMember> currentKingdomMembers;

    private long lastReloadTime = Time.nowLong();

    public KingdomService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    private void reloadCurrentKingdomInfo() {
        KingdomWar war = KingdomWarService.instance.getWar();
        if (war != null && war.getStatus() == KingdomWarStatus.waitingNext) {
            long kingdomInfoId = war.getLastKingdomInfoId();
            if (kingdomInfoId != 0) {
                KingdomInfo kingdomInfo = this.findById(KingdomInfo.class, kingdomInfoId);
                if (kingdomInfo == null) {
                    currentKingdomInfo = null;
                } else {
                    if (kingdomInfo.isOccupiedInDefSvr()) {
                        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(kingdomInfo.getCrossWarAttackServerId());
                        if (dbTool != null) {
                            currentKingdomInfo = dbTool.findUniqueBy(KingdomInfo.class, "war_id", kingdomInfo.getWarId());
                        }
                    } else {
                        currentKingdomInfo = kingdomInfo;
                    }
                }
            } else {
                currentKingdomInfo = null;
            }
        } else {
            currentKingdomInfo = null;
        }
        if(currentKingdomInfo == null){
            LoggerService.debug("reloadCurrentKingdomInfo failed");
        }else {
            LoggerService.debug("reloadCurrentKingdomInfo success,currentKingdomInfo {}",currentKingdomInfo.getId());
        }
    }

    private void reloadCurrentKingdomMembers() {
        KingdomInfo kingdomInfo = this.findCurrentKingdomInfo();
        if (kingdomInfo != null) {
            if (kingdomInfo.isOccupiedInDefSvr()) {
                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(kingdomInfo.getCrossWarAttackServerId());
                if (dbTool != null) {
                    currentKingdomMembers = dbTool.queryList("select * from " + KingdomMember.EntryTableName + " where war_id=?", KingdomMember.class, new Object[] { kingdomInfo.getWarId() });
                }
            } else {
                currentKingdomMembers = this.storageManager.query(KingdomMember.class, kingdomInfo.getWarId());
            }
        }
    }

    private <T extends EntryObject> void tryReload(T t) {
        if (t instanceof KingdomInfo) {
            reloadCurrentKingdomInfo();
        }
        if (t instanceof KingdomMember) {
            reloadCurrentKingdomMembers();
        }
    }

    public <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
        tryReload(t);
        LoggerService.debug("create {} ", t.toString());
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
        tryReload(t);
        LoggerService.debug("delete {} ", t.toString());
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
        tryReload(t);
        LoggerService.debug("update {} ", t.toString());
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.get(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long ownerId) {
        return this.storageManager.query(clazz, ownerId);
    }

    public void onBootstrap() {

    }

    public long getCurrentKingId() {
        KingdomInfo kingdom = findCurrentKingdomInfo();
        return kingdom != null ? kingdom.getKingId() : UserInfo.NO_USER;
    }

    public boolean isCurrentWinAllianceId(long allianceId) {
        KingdomInfo kingdom = findCurrentKingdomInfo();
        return kingdom != null && kingdom.getAllianceId() == allianceId;
    }

    public boolean isCurrentKing(long userId) {
        KingdomInfo kingdom = findCurrentKingdomInfo();
        return kingdom != null && kingdom.getKingId() == userId;
    }
    
    public boolean isCurrentKingHelper(long userId) {
        KingdomInfo kingdom = findCurrentKingdomInfo();
        if (kingdom != null) {
            KingdomMember mem = this.findKingdomHelperByGid(kingdom, GlobalType.kingdomHelper.id());
            return mem != null && mem.getUserId() == userId;
        }
        return false;
    }
    
    public KingdomMember findKingdomHelperByGid(KingdomInfo kingdomInfo, int gid) {
        return findKingdomMemberByGid(kingdomInfo, gid, true);
    }


    public KingdomInfo findCurrentKingdomInfo() {
        long now = Time.nowLong();
        if (currentKingdomInfo == null && now - lastReloadTime >= Time.Second) {
        	LoggerService.debug("reloadCurrentKingdomInfo....");
            reloadCurrentKingdomInfo();
            lastReloadTime = now;
        }
        return currentKingdomInfo;
    }

    public KingdomMember findKingdomMemberByUserId(KingdomInfo kingdomInfo, long userId) {
        List<KingdomMember> members = this.findByOwnerId(KingdomMember.class, kingdomInfo.getWarId());
        for (KingdomMember member : members) {
            if (member.getUserId() == userId) {
                return member;
            }
        }
        return null;
    }
    
//    public KingdomMember findKingdomMemberByUserId(KingdomInfo kingdomInfo, long userId, boolean onlyHelper) {
//        List<KingdomMember> members = this.findByOwnerId(KingdomMember.class, kingdomInfo.getWarId());
//        for (KingdomMember member : members) {
//            if (onlyHelper) {
//                if (member.getUserId() == userId && GlobalType.isKingHelper(member.getGid())) {
//                    return member;
//                }
//            } else {
//                if (member.getUserId() == userId && !GlobalType.isKingHelper(member.getGid())) {
//                    return member;
//                }
//            }
//        }
//        return null;
//    }

    public KingdomMember findKingdomMemberByGid(KingdomInfo kingdomInfo, int gid) {
    	return findKingdomMemberByGid(kingdomInfo, gid, false);
    }
    
    private KingdomMember findKingdomMemberByGid(KingdomInfo kingdomInfo, int gid, boolean onlyHelper) {
        List<KingdomMember> members = this.findByOwnerId(KingdomMember.class, kingdomInfo.getWarId());
        for (KingdomMember member : members) {
            if (onlyHelper) {
                if (member.getGid() == gid && GlobalType.isKingHelper(gid)) {
                    return member;
                }
            } else {
                if (member.getGid() == gid && !GlobalType.isKingHelper(gid)) {
                    return member;
                }
            }
        }
        return null;
    }
    
    public KingdomMember findKingdomMember(long memberId, boolean onlyHelper) {
        List<KingdomMember> members = findCurrentKingdomMembers();
        for (KingdomMember mem : members) {
            if (onlyHelper) {
                if (mem.getUserId() == memberId && GlobalType.isKingHelper(mem.getGid())) {
                    return mem;
                }
            } else {
                if (mem.getUserId() == memberId && !GlobalType.isKingHelper(mem.getGid())) {
                    return mem;
                }
            }
        }
        return null;
    }

    public void setKingdomMember(long userId, int gid) {
    	KingdomInfo kingdomInfo = findCurrentKingdomInfo();
    	this.reloadCurrentKingdomMembers();
        KingdomMember mem = findKingdomMember(userId);
        if (mem == null) {
            mem = new KingdomMember();
            mem.setWarId(kingdomInfo.getWarId());
            mem.setUserId(userId);
            mem.setGid(gid);
            mem.setAppointmentTime(Time.nowInt());
            this.create(mem);
        } else {
            mem.setGid(gid);
            mem.setAppointmentTime(Time.nowInt());
            this.update(mem);
        }
    }

    public List<KingdomMember> findCurrentKingdomMembers() {
        if (currentKingdomMembers == null) {
            reloadCurrentKingdomMembers();
        }
        return currentKingdomMembers == null ? Collections.unmodifiableList(new ArrayList<KingdomMember>()) : currentKingdomMembers;
    }

    public KingdomMember findKingdomMember(long memberId) {
        List<KingdomMember> members = findCurrentKingdomMembers();
        for (KingdomMember mem : members) {
            if (mem.getUserId() == memberId)
                return mem;
        }
        return null;
    }

//    public Set<KingdomInfo> findKingdomInfos() {
//        SortedSet<KingdomInfo> set = new TreeSet<KingdomInfo>(new Comparator<KingdomInfo>() {
//            @Override
//            public int compare(KingdomInfo o1, KingdomInfo o2) {
//                if (o1.getId() == o2.getId())
//                    return 0;
//                return o1.getId() > o2.getId() ? -1 : 1;
//            }
//        });
//        List<KingdomInfo> list = this.storageManager.getMysqlStorageProvider().getDbTool().findAll(KingdomInfo.class);
//        for (KingdomInfo kingomdInfo : list) {
//            if (kingomdInfo.isOccupiedInDefSvr()) {
//                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(kingomdInfo.getCrossWarAttackServerId());
//                if (dbTool != null) {
//                    KingdomInfo crossKingdomInfo = dbTool.findUniqueBy(KingdomInfo.class, "war_id", kingomdInfo.getWarId());
//                    if (crossKingdomInfo != null && crossKingdomInfo.getKingId() != UserInfo.ADMIN_USER) {
//                        set.add(crossKingdomInfo);
//                    }
//                }
//            } else {
//                if (kingomdInfo.getKingId() != UserInfo.ADMIN_USER) {
//                    set.add(kingomdInfo);
//                }
//            }
//        }
//        return set;
//    }
    
    public List<KingdomInfo> findKingdomInfos() {
        List<KingdomInfo> ret = Lists.newArrayList();
        List<KingdomInfo> list = this.storageManager.getMysqlStorageProvider().getDbTool().findAll(KingdomInfo.class);
        for (KingdomInfo kingomdInfo : list) {
            if (kingomdInfo.isOccupiedInDefSvr()) {
                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(kingomdInfo.getCrossWarAttackServerId());
                if (dbTool != null) {
                    KingdomInfo crossKingdomInfo = dbTool.findUniqueBy(KingdomInfo.class, "war_id", kingomdInfo.getWarId());
                    if (crossKingdomInfo != null && crossKingdomInfo.getKingId() != UserInfo.ADMIN_USER) {
                        ret.add(crossKingdomInfo);
                    }
                }
            } else {
                if (kingomdInfo.getKingId() != UserInfo.ADMIN_USER) {
                    ret.add(kingomdInfo);
                }
            }
        }
        Collections.sort(ret, new Comparator<KingdomInfo>() {
            @Override
            public int compare(KingdomInfo o1, KingdomInfo o2) {
                return Integer.compare(o2.getStartTime(), o1.getStartTime());
            }
        });
        return ret;
    }

    public Set<KingdomPackageLog> findKingdomPackageLogs(KingdomInfo kingdomInfo) {
        SortedSet<KingdomPackageLog> set = new TreeSet<KingdomPackageLog>(new Comparator<KingdomPackageLog>() {
            @Override
            public int compare(KingdomPackageLog o1, KingdomPackageLog o2) {
                if (o1.getId() == o2.getId())
                    return 0;
                return o1.getId() > o2.getId() ? -1 : 1;
            }
        });
        JdbcDBTool dbTool = null;
        if (kingdomInfo.isOccupiedInDefSvr()) {
            dbTool = GameStorageManager.getInstance().getDbToolByServerId(kingdomInfo.getCrossWarAttackServerId());
        } else {
            dbTool = this.storageManager.getMysqlStorageProvider().getDbTool();
        }
        if (dbTool != null) {
            set.addAll(dbTool.queryList("select * from " + KingdomPackageLog.EntryTableName + " where war_id=?", KingdomPackageLog.class, new Object[] { kingdomInfo.getWarId() }));
        }
        return set;
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        KingdomMember mem = null;
        if (user.getFromServerId() == ConstantConfig.server_id) {
            mem = this.findKingdomMember(user.getId());
        } else {
            mem = SpaceWarOfficerManager.instance.getKingdomMember(user.getId());
            if (mem == null) {
                mem = SuperCarnivalOfficerManager.instance.getKingdomMember(user.getId());
            }
        }
        if (mem != null) {
            KingdomMemberConf conf = ConfigManager.getInstance().getKingdomMemberConfMap().get(mem.getGid());
            if (conf != null) {
                return conf.getEffectMap();
            }
        }
        return null;
    }
    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int effect = 0;
        KingdomMember mem = null;
        if (user.getFromServerId() == ConstantConfig.server_id) {
            mem = this.findKingdomMember(user.getId());
        } else {
            mem = SpaceWarOfficerManager.instance.getKingdomMember(user.getId());
            if (mem == null) {
                mem = SuperCarnivalOfficerManager.instance.getKingdomMember(user.getId());
            }
        }
        if (mem != null) {
            KingdomMemberConf conf = ConfigManager.getInstance().getKingdomMemberConfMap().get(mem.getGid());
            if (conf != null) {
                effect += conf.getEffect(type.id());
            }
        }

        return effect;
    }

    public int getSetKing(long userId) {
        int setKing = 0;
        KingdomInfo kingdomInfo = this.findCurrentKingdomInfo();
        if(AllianceService.instance.isAllianceChief(userId)){
            if(kingdomInfo == null){
                LoggerService.debug("Current KingdomInfo is null,userId {}", userId);
            }else{
                LoggerService.debug("Current KingdomInfo Id {} kingId {}",kingdomInfo.getId(),kingdomInfo.getKingId());
            }
        }
        if (kingdomInfo != null && kingdomInfo.getKingId() == UserInfo.ADMIN_USER) {
            setKing = AllianceService.instance.getAllianceMemberRank(kingdomInfo.getAllianceId(), userId) == ConstantConfig.alliance_member_rank5 ? 1 : 0;
        }
        return setKing;
    }
    
    /**
     * 只用来查非王国助手的数据
     */
    public int getKingdomMemberGid(long userId) {
        return getKingdomMemberGid(userId, false);
    }

    
    /**
     * 只用来查王国助手的数据
     */
    public int getKingdomHelperGid(long userId) {
        return getKingdomMemberGid(userId, true);
    }

    private int getKingdomMemberGid(long userId, boolean onlyHelper) {
        int gid = 0;
        KingdomMember mem = null;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user.getFromServerId() == ConstantConfig.server_id) {
            mem = this.findKingdomMember(userId, onlyHelper);
        } else {
            mem = SpaceWarOfficerManager.instance.getKingdomMember(userId);
            if (mem == null) {
                mem = SuperCarnivalOfficerManager.instance.getKingdomMember(userId);
            }
        }
        if (mem != null) {
            gid = mem.getGid();
        }
        return gid;
    }

    public float getKingdomResourceBuff(int nodeType) {
        if (GlobalType.isNormalResourceNode(nodeType) || GlobalType.isSuperResourceNode(nodeType)) {
            GlobalType resourceType = GlobalType.getResourceTypeByNodeType(GlobalType.get(nodeType));
            KingdomInfo kingdomInfo = this.findCurrentKingdomInfo();
            if (kingdomInfo != null && kingdomInfo.getResourceGid() == resourceType.id()) {
                return GlobalConf.instance.getChangeKingdomResourceProb();
            }
        }
        return 1f;
    }

    public void pushSetKingMsg(List<Long> userIds) {
        for (long userId : userIds) {
            CommonResponse.getUpdate(userId).setKing = KingdomService.instance.getSetKing(userId);
            CommonResponse.getUpdate(userId).kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(userId);
            CommonResponse.getUpdate(userId).kingdomHelperGid = KingdomService.instance.getKingdomHelperGid(userId);
        }
    }

    public void startCorwnFightStage() {
        clearCurrentKingdomData();
        // 更新sso server_info
        SSOService.instance.changeServerKing(ConstantConfig.server_id, KingdomInfo.DefaultKingdomName, KingdomInfo.DefaultKingName, null, null, KingdomInfo.NotQueen, 0);
    }

    public void clearCurrentKingdomData() {
        CityBuffService.instance.clearPresidentAndGovernorBuff(GlobalType.itemTitlePresident.id());
        Set<Long> users = Sets.newHashSet();
        if (this.currentKingdomMembers != null) {
            for (KingdomMember mem : this.currentKingdomMembers) {
                users.add(mem.getUserId());
            }
        }

        this.currentKingdomInfo = null;
        this.currentKingdomMembers = Lists.newArrayList();

        syncCityNodeView(users);

        List<Long> members = WorldUserManager.getInstance().getAllOnlineUserIdList();
        users.addAll(members);
        for (long userId : users) {
            RPCSync.Response response = new RPCSync.Response();
            response.commonResponse.getDelete().kingInfo = 1;
            response.commonResponse.getUpdate().kingdomMemberGid = 0;
            response.commonResponse.getUpdate().kingdomHelperGid = 0;
            response.commonResponse.getUpdate().setKing = 0;
            response.success = true;
            response.sid = 0;
            WorldMessageManager.instance.send(userId, response);
        }
    }

    public String getKingdomName() {
        ViewServerInfo server = GSService.instance.getServerInfo(ConstantConfig.server_id);
        if (server != null && GSService.instance.serverIsValid(ConstantConfig.server_id) && server.kingdomName != null && !server.kingdomName.equals("")) {
            return server.kingdomName + "(#" + server.serverId + ")";
        }
        return "(#" + ConstantConfig.server_id + ")";
    }

    public int getKingdomFlag() {
        ViewServerInfo server = GSService.instance.getServerInfo(ConstantConfig.server_id);
        return server != null && GSService.instance.serverIsValid(ConstantConfig.server_id) ? server.flagIcon : GameCountryFlag.US.id();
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

    public void finishWar() {
        this.reloadCurrentKingdomInfo();
        this.reloadCurrentKingdomMembers();
    }

    public boolean getKigndomQueen() {
        KingdomInfo kingdomInfo = this.findCurrentKingdomInfo();
        if (kingdomInfo != null) {
            return kingdomInfo.isQueen();
        }
        ViewServerInfo server = GSService.instance.getServerInfo(ConstantConfig.server_id);
        return server == null ? KingdomInfo.NotQueen : server.queen;
    }

    public void autoSetKingdomMember() {
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null && war.inMoveCityStage()) {
            return;
        }
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        if (kingdomInfo == null) {
            return;
        }

        List<KingdomMember> members = KingdomService.instance.findCurrentKingdomMembers();
        List<KingdomMember> finishedList = Lists.newArrayList();
        for (KingdomMember mem : members) {
            if (mem.getWaitList().size() == 0) {
                continue;
            }
            if (Time.nowInt() >= mem.getAppointmentTime() + GlobalConf.instance.getChangeKingdomMemberCD()) {
                finishedList.add(mem);
            }
        }
        Collections.sort(finishedList, new Comparator<KingdomMember>() {
            @Override
            public int compare(KingdomMember member1, KingdomMember member2) {
                return new Integer(member1.getAppointmentTime()).compareTo(member1.getAppointmentTime());
            }
        });
        autoCheckKingdomMem(kingdomInfo, finishedList, members);
        if (kingdomInfo.isCrossWar()) {
            CrossKingdomWar crosswar = CrossKingdomWarDataManager.instance.getWarMap().get(kingdomInfo.getWarId());
            if (crosswar != null) {
                CrossKingdomWarFightService.instance.tryUpdateOfficerToAtkSvr(crosswar, ConstantConfig.server_id);
            }
        }
        SpaceWarOfficerManager.instance.tryUpdateOfficerToOtherSvr(new ArrayList<Long>());
    }

    private void autoCheckKingdomMem(KingdomInfo kingdomInfo, List<KingdomMember> finishedList, List<KingdomMember> allMembers) {
        List<KingdomMember> clearMemList = Lists.newArrayList();
        for (KingdomMember mem : finishedList) {
            if (mem.getWaitList().size() == 0) {
                continue;
            }
            if (!GlobalType.isOfficer(mem.getGid())) {
                continue;
            }
            long targetUserId = mem.getWaitList().get(0);
            UserInfo oldUser = AccountService.instance.getUserInfo(mem.getUserId());
            UserInfo targetUser = AccountService.instance.getUserInfo(targetUserId);
            mem.setUserId(targetUserId);
            mem.setAppointmentTime(Time.nowInt());
            mem.getWaitList().remove(0);
            for (KingdomMember oldMem : allMembers) {
                if (oldMem.getGid() != mem.getGid()) {
                    if (oldMem.getUserId() == targetUserId) {
                        oldMem.setUserId(KingdomMember.DefaultUser);
                        oldMem.setAppointmentTime(0);
                        clearMemList.add(oldMem);
                        KingdomService.instance.update(oldMem);
                    }
                    if (oldMem.getWaitList().contains(targetUserId)) {
                        oldMem.getWaitList().remove(new Long(targetUserId));
                        KingdomService.instance.update(oldMem);
                    }
                }
            }
            KingdomService.instance.update(mem);
            KingdomMemberRequestService.instance.removeAllReq(kingdomInfo.getWarId(), targetUser.getId());
            int tickerType = kingdomInfo.isQueen() ? 1 : 0;
            KingdomWarService.instance.setKingdomMemberTicker(targetUser.getName(), mem.getGid(), tickerType);
            Mails.sendKingdomMemberMail(kingdomInfo, targetUser.getId(), mem.getGid());
            CityService.instance.refreshUserEffects(targetUser);
            KingdomService.instance.syncCityNodeView(Sets.newHashSet(oldUser != null ? oldUser.getId() : targetUser.getId(), targetUser.getId()));

        }
        if (clearMemList.size() > 0) {
            autoCheckKingdomMem(kingdomInfo, clearMemList, allMembers);
        }

    }

    public List<KingdomInfoMerge> findKingdomInfoMerges() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + KingdomInfoMerge.EntryTableName, KingdomInfoMerge.class,
                new Object[] {});
    }


    public void sendKingdomPresidentPackage(UserInfo user, int gid, int level, int count, String message) {
        Assertion.isTrue(message.length() <= 500, RPCErrorType.ErrorDataError, "kingdompresident pacakge message is too long");
        message = BadWordManager.instance.removeInvalidWords(user.getId(), message);
        RewardService.getInstance().pay(user, gid, 1, level);
        KingdomPresidentPackage presidentPackage = new KingdomPresidentPackage();
        presidentPackage.setUserId(user.getId());
        presidentPackage.setMessage(message);
        presidentPackage.setFinishTime(Time.nowInt() + GlobalConf.instance.getPresidentPackageSurvivalTime()*Time.Hour/1000);
        
        ItemLevelConf itemLevelConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        presidentPackage.setPackageGid(gid);
        presidentPackage.setPackageLevel(level);
        presidentPackage.setLeftCount(itemLevelConf.getEffectValue1());
        
        KingdomService.instance.create(presidentPackage);

        TopicInfo topicInfo = ChatService.instance.addKingdomPresidentPackage(user, presidentPackage.getId(), presidentPackage.getMessage());
        ChatService.instance.pushCreateTopicMessageToWorld(topicInfo);
        findAndSendNewNotice(user.getId(), -1);
        presidentPackage.setChatId(topicInfo.getId());
        KingdomService.instance.update(presidentPackage);
        RequestContext.addRewardLogExtData("president_package_id", String.valueOf(presidentPackage.getId()));
        
    }
    
    public ViewPresidentPackageInfo giveKingdomPresidentPackageReward(UserInfo user, long packageId, long packageUserId) {
        MapNodeManager.getInstance().lockUser(packageUserId);

        KingdomPresidentPackage presidentPackage = this.findById(KingdomPresidentPackage.class, packageId);
        Assertion.notNull(presidentPackage, RPCErrorType.ErrorDataError, "president package not exists");
        Assertion.isTrue(!presidentPackage.isExpire() && !presidentPackage.isInvalid(), RPCErrorType.ErrorRedPacakgeExpire, "President package ErrorPresidentPacakgeExpire");
        Assertion.isTrue(presidentPackage.hasLeft(), RPCErrorType.ErrorRedPacakgeNoLeft, "President package ErrorPresidentPacakgeNoLeft");
        Assertion.isTrue(!presidentPackage.hasGot(user.getId()), RPCErrorType.ErrorRedPacakgeGot, "President package ErrorPresidentPacakgeGot");
        
        Reward reward = presidentPackage.randomReward();
        
        RewardService.getInstance().giveReward(user, reward);
        presidentPackage.setLeftCount(presidentPackage.getLeftCount() - 1);
        presidentPackage.addData(user.getId(),reward,Time.nowInt());
        
        this.update(presidentPackage);
        findAndSendNewNotice(user.getId(), presidentPackage.getId());
        return getKingdomPresidentPackageInfo(user, packageId);
    }
    
    public ViewPresidentPackageInfo getKingdomPresidentPackageInfo(UserInfo user, long packageId) {
        KingdomPresidentPackage presidentPackage = this.findById(KingdomPresidentPackage.class, packageId);
        Assertion.notNull(presidentPackage, RPCErrorType.ErrorDataError, "president package not exists");
        ViewPresidentPackageInfo presidentPackageInfo = new ViewPresidentPackageInfo();
        presidentPackageInfo.gotCount = presidentPackage.getTotalCount() - presidentPackage.getLeftCount();
        presidentPackageInfo.totalCount = presidentPackage.getTotalCount();
        presidentPackageInfo.user = ViewService.instance.createSimplestUserInfoView(user.getId());
        presidentPackageInfo.gotUsers = new ArrayList<ViewPresidentPackageInfo.ViewPresidentPackageUser>();
        presidentPackageInfo.packageGid = presidentPackage.getPackageGid();
        int total = 0;
        for (int i = 0; i < presidentPackage.getData().size() / 5; i++) {
            long userId = presidentPackage.getData().get(i * 5);
            int gid = presidentPackage.getData().get(i * 5 + 1).intValue();
            int level = presidentPackage.getData().get(i * 5 + 2).intValue();
            int count = presidentPackage.getData().get(i * 5 + 3).intValue();
            int time = presidentPackage.getData().get(i * 5 + 4).intValue();
            
            ViewPresidentPackageUser gotUser = new ViewPresidentPackageUser();
            if (userId <= 0 || !WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            if(user.getId() == userId){
                ViewUserSimple userSimple = ViewService.instance.createSimplestUserInfoView(userId);
                gotUser.allianceShortName = userSimple.allianceShortName;
                gotUser.time = time;
                gotUser.userId = userId;
                gotUser.icon = userSimple.icon;
                gotUser.customIcon = userSimple.customIcon;
                gotUser.userName = userSimple.name;
                gotUser.reward = new Reward(gid, level, count);
                presidentPackageInfo.gotUsers.add(gotUser);
            }else{
                if(total > 4){
                    continue;
                }
                ViewUserSimple userSimple = ViewService.instance.createSimplestUserInfoView(userId);
                gotUser.allianceShortName = userSimple.allianceShortName;
                gotUser.time = time;
                gotUser.userId = userId;
                gotUser.icon = userSimple.icon;
                gotUser.customIcon = userSimple.customIcon;
                gotUser.userName = userSimple.name;
                gotUser.reward = new Reward(gid, level, count);
                presidentPackageInfo.gotUsers.add(gotUser);
                total++;
            }
        }
        return presidentPackageInfo;
    }
    
    public void findAndSendNewNotice(final long userId, long exceptPackageId) {
        KingdomPresidentPackage presidentPackage = (KingdomPresidentPackage) GameStorageManager.getInstance().getDbTool().getJdbcTemplate().query(
                "select * from " + KingdomPresidentPackage.EntryTableName + " where finish_time>? and id <> ? and  data not like '%" + userId + "%' order by id ",
                new Object[] { Time.nowInt(), exceptPackageId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                        while (rs.next()) {
                            KingdomPresidentPackage presidentPackage = new KingdomPresidentPackage();
                            presidentPackage.processRow(rs);
                            if (!presidentPackage.hasGot(userId) && presidentPackage.hasLeft()) {
                                return presidentPackage;
                            }
                        }
                        return null;
                    }
                });

        if (presidentPackage != null) {
            RPCNotifyPresidentPackage.Response response = new RPCNotifyPresidentPackage.Response();
            ViewService.instance.fillResponseMessage(response);
            response.packageId = presidentPackage.getId();
            response.packageGid = presidentPackage.getPackageGid();
            response.message = presidentPackage.getMessage();
            response.user = ViewService.instance.createSimplestUserInfoView(presidentPackage.getUserId());
            WorldMessageManager.instance.send(userId, response);
        }
    }
    
    
    public void checkExpeditionWar() {
        this.reloadCurrentKingdomInfo();
        KingdomInfo kingdomInfo = this.findCurrentKingdomInfo();
        if (kingdomInfo == null) {
            return;
        }
        ExpeditionWar expeditionWar = ExpeditionWarService.instance.getCurrentWar();
        if (expeditionWar == null || expeditionWar.getWarStatus() == ExpeditionWarStatus.Cancel) {
            return;
        }
        if (expeditionWar.getWarStatus() != ExpeditionWarStatus.WaitFinish && expeditionWar.getWarStatus() != ExpeditionWarStatus.Finish) {
            return;
        }
        if (Time.nowLong() <= expeditionWar.getFight3End() + Time.Minute * 2) {
            return;
        }
        List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ExpeditionWarFlagServer.EntryTableName
                + " where war_id=? and server_id=? and no_use=0 and king_tip=0", ExpeditionWarFlagServer.class, new Object[] { expeditionWar.getId(), ConstantConfig.server_id });
        if (flags.isEmpty()) {
            return;
        }
        ExpeditionWarFlagServer flag = flags.get(0);
        LoggerService.debug("checkExpeditionWar flagid:{},kingdomInfoId:{},kingId:{},kingTime:{}",flag.getId(),kingdomInfo.getId(),kingdomInfo.getKingId(),kingdomInfo.getKingTime());

        // 0049509: 远征期间国王没有在国王记录列表中显示
        if (kingdomInfo.getKingId() > 0) {
            KingdomInfoExpedition kie = new KingdomInfoExpedition();
            kie.setKingId(kingdomInfo.getKingId());
            kie.setKingTime(Time.nowInt() - Time.DailyTime * 7);
            this.storageManager.create(kie);
        }

        Set<Long> changeUsers = Sets.newHashSet();
        changeUsers.add(kingdomInfo.getKingId());
        
        CityBuffService.instance.clearPresidentAndGovernorBuff(GlobalType.itemTitlePresident.id());
        
        Map<Integer, Integer> packages = Maps.newHashMap();
        for (KingdomPackageConf conf : ConfigManager.getInstance().getKingdomPackageConfMap().values()) {
            packages.put(conf.getGid(), conf.getCount());
        }
        kingdomInfo.setKingId(KingdomMember.DefaultUser);
        kingdomInfo.setKingName("");
        kingdomInfo.setPackages(packages);
        KingdomService.instance.update(kingdomInfo);

        if (kingdomInfo.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
            AllianceMember chief = AllianceService.instance.getAllianceChief(kingdomInfo.getAllianceId());
            if (chief != null) {
                changeUsers.add(chief.getUserId());
                CommonResponse.getUpdate(chief.getUserId()).setKing = KingdomService.instance.getSetKing(chief.getUserId());
                CommonResponse.getUpdate(chief.getUserId()).kingdomMemberGid = 0;
                CommonResponse.getUpdate(chief.getUserId()).kingdomHelperGid = 0;
            }
        }

        List<KingdomMember> kingMembers = this.findCurrentKingdomMembers();
        for (KingdomMember mem : kingMembers) {
        	changeUsers.add(mem.getUserId());
            mem.setUserId(0);
            mem.clearWaitList();
            this.update(mem);
        }
        changeUsers.remove(UserInfo.NPC_USER);
        changeUsers.remove(UserInfo.ADMIN_USER);
        changeUsers.remove(UserInfo.NO_USER);
        for (long uid : changeUsers) {
            WorldUserManager.getInstance().refreshUser(uid);
            UserInfo u = AccountService.instance.getUserInfo(uid);
            if (u != null) {
                CityService.instance.refreshUserEffects(u);
            }
            CommonResponse.getUpdate(uid).kingdomMemberGid = 0;
            CommonResponse.getUpdate(uid).kingdomHelperGid = 0;

            ExpeditionWarMail mail = new ExpeditionWarMail();
            mail.setUserId(uid);
            mail.setReceiver(uid);
            mail.setMailType(MailType.ExpeditionWar);
            mail.setWarCate(ExpeditionWarCate.ResetKing);
            MailService.instance.createNewMail(mail);
        }
        List<KingdomMemberRequest> reqs = KingdomMemberRequestService.instance.getMemberRequestList(kingdomInfo.getWarId());
        for (KingdomMemberRequest req : reqs) {
            req.reset();
            KingdomMemberRequestService.instance.update(req);
        }
        KingdomService.instance.syncCityNodeView(changeUsers);
        Set<KingdomPackageLog> logs = KingdomService.instance.findKingdomPackageLogs(kingdomInfo);
        for (KingdomPackageLog log : logs) {
            KingdomService.instance.delete(log);
        }
        flag.setKingTip(1);
        ExpeditionWarDbToolManager.instance.updateServerFlag(flag, "checkExpeditionWar");
        this.reloadCurrentKingdomInfo();
        this.reloadCurrentKingdomMembers();
    }
}
