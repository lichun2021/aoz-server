package com.camelgames.doomsdayserver.cross;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;

import com.camelgames.doomsdayserver.ConnectionHandle;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliBattleServerConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.code.yanf4j.util.ConcurrentHashSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class AlliBattleDataManager implements ConnectionHandle {

    public static AlliBattleDataManager instance = new AlliBattleDataManager();

    private ConcurrentHashMap<Long, CrossAlliance> allianceMap = new ConcurrentHashMap<Long, CrossAlliance>();
    private ConcurrentHashMap<Long, CrossUser> userMap = new ConcurrentHashMap<Long, CrossUser>();
    private ConcurrentHashMap<Long, AlliBattle> alliBattleMap = new ConcurrentHashMap<Long, AlliBattle>();
    private ConcurrentHashMap<Integer, CrossServerConfig> serverMap = new ConcurrentHashMap<Integer, CrossServerConfig>();
    private ConcurrentHashMap<Integer, CrossAlliBattleServerConfig> normalServerMap = new ConcurrentHashMap<Integer, CrossAlliBattleServerConfig>();

    private ConcurrentSkipListSet<Long> joinUsers = new ConcurrentSkipListSet<Long>();

    // key:battleServerId,value:Set<UserId>, 每个battleServer有多少用户
    private ConcurrentHashMap<Long, ConcurrentHashSet<Long>> battleOnlineUserMap = new ConcurrentHashMap<Long, ConcurrentHashSet<Long>>();
    private ConcurrentHashMap<Long, Long> alliBattleSyncTimeMap = new ConcurrentHashMap<Long, Long>();
    // key:userId,value:battleServerId,userId在哪个battleServer
    private ConcurrentHashMap<Long, Long> onlineUserBattleMap = new ConcurrentHashMap<Long, Long>();

    public synchronized void loadAlliance() {
        if (AlliBattleService.instance.isOpenAlliBattle()) {
            List<CrossAlliance> list = AlliBattleDBToolManager.instance.findAlliancesList();
            ConcurrentHashMap<Long, CrossAlliance> map = new ConcurrentHashMap<Long, CrossAlliance>();
            for (CrossAlliance t : list) {
                map.put(t.getId(), t);
            }
            allianceMap = map;
        }
    }

    public synchronized void loadUser() {
        if (AlliBattleService.instance.isOpenAlliBattle()) {
            // 首先找到和当前服最近两天相关的所有的battle,将这些battle的对手服务器的用户数据全部抓取
            String sql = "select * from " + AlliBattle.EntryTableName + " where declare_time > ? and declare_time < ? and (attack_server_id = ? or defend_server_id = ?)";
            long now = Time.nowLong();
            List<AlliBattle> recentlyBattles = AlliBattleDBToolManager.instance.getReadDbTool().queryList(sql, AlliBattle.class, new Object[] { now - Time.Day, now + Time.Day, ConstantConfig.server_id,
                    ConstantConfig.server_id });
            
            Set<Long> alliIds = Sets.newHashSet();
            for (AlliBattle b : recentlyBattles) {
                alliIds.add(b.getAttackAllianceId());
                alliIds.add(b.getDefendAllianceId());
            }

            sql = "select * from " + CrossUser.EntryTableName + " where server_id=" + ConstantConfig.server_id;
            if (!alliIds.isEmpty()) {
                sql += " or alliance_id in (" + GameUtility.convertListToString(alliIds) + ")";
            }
            LoggerService.debug("AlliBattleDataManager optimize {}", sql);

            List<CrossUser> list = AlliBattleDBToolManager.instance.getReadDbTool().queryList(sql, CrossUser.class, new Object[] {});
            ConcurrentHashMap<Long, CrossUser> map = new ConcurrentHashMap<Long, CrossUser>();
            for (CrossUser t : list) {
                map.put(t.getId(), t);
            }
            LoggerService.debug("AlliBattleDataManager update user map, users={}", map.keySet().toString());
            userMap = map;
        }
    }

    public synchronized void loadAlliBattle() {
        if (AlliBattleService.instance.isOpenAlliBattle()) {
            List<AlliBattle> list = AlliBattleDBToolManager.instance.findAlliBattleList();
            ConcurrentHashMap<Long, AlliBattle> map = new ConcurrentHashMap<Long, AlliBattle>();
            for (AlliBattle t : list) {
                map.put(t.getId(), t);
            }
            alliBattleMap = map;
        }
    }

    public synchronized void loadServer() {
        List<CrossServerConfig> list = AlliBattleDBToolManager.instance.findServerList();
        ConcurrentHashMap<Integer, CrossServerConfig> map = new ConcurrentHashMap<Integer, CrossServerConfig>();
        for (CrossServerConfig t : list) {
            map.put(t.getCrossServerId(), t);
        }
        serverMap = map;
        
        List<CrossAlliBattleServerConfig> list1 = AlliBattleDBToolManager.instance.findNormalServerList();
        ConcurrentHashMap<Integer, CrossAlliBattleServerConfig> map1 = new ConcurrentHashMap<Integer, CrossAlliBattleServerConfig>();
        for (CrossAlliBattleServerConfig t : list1) {
            map1.put(t.getCrossServerId(), t);
        }
        normalServerMap = map1;
    }

    public synchronized void loadJoining() {
        if (AlliBattleService.instance.isOpenAlliBattle()) {
            joinUsers = new ConcurrentSkipListSet<Long>(AlliBattleDBToolManager.instance.findJoinUsers());
        }
    }

    public ConcurrentHashMap<Long, AlliBattle> getAlliBattleMap() {
        return alliBattleMap;
    }

    public ConcurrentHashMap<Integer, CrossServerConfig> getServerMap() {
        return serverMap;
    }

    public List<CrossServerConfig> getAllServerConfs() {
        return Lists.newArrayList(serverMap.values());
    }

    public ConcurrentSkipListSet<Long> getJoinUsers() {
        return joinUsers;
    }

    public void setServerMap(ConcurrentHashMap<Integer, CrossServerConfig> serverMap) {
        this.serverMap = serverMap;
    }

    public void setJoinUsers(ConcurrentSkipListSet<Long> joinUsers) {
        this.joinUsers = joinUsers;
    }

    public AlliBattle findAlliBattle(long warId) {
        return this.alliBattleMap.get(warId);
    }

    public CrossAlliance findCrossAlliance(long allianceId) {
        return this.allianceMap.get(allianceId);
    }

    public CrossUser findCrossUser(long userId) {
        return this.userMap.get(userId);
    }

    public ConcurrentHashMap<Long, CrossAlliance> getAllianceMap() {
        return allianceMap;
    }

    public ConcurrentHashMap<Long, CrossUser> getUserMap() {
        return userMap;
    }

    public List<AlliBattle> findUnfinishedWar(long allianceId) {
        List<AlliBattle> list = Lists.newArrayList();
        for (AlliBattle war : this.alliBattleMap.values()) {
            if (war.getStatus() == CrossWarStatus.waiting || war.getStatus() == CrossWarStatus.fight) {
                if (war.getAttackAllianceId() == allianceId || war.getDefendAllianceId() == allianceId)
                    list.add(war);
            }
        }
        return list;
    }

    public CrossServerConfig getCrossServer(int serverId) {
        return this.serverMap.get(serverId);
    }
    
    public CrossAlliBattleServerConfig getNormalCrossServer(int serverId) {
    	return this.normalServerMap.get(serverId);
    }

    public int getMinBattleServerId() {
        int min = Integer.MAX_VALUE;
        for (int temp : serverMap.keySet())
            min = Math.min(min, temp);
        return min;
    }
    
    public int getNormalCrossServerId() {
    	int serverId = getMinBattleServerId();
    	for (int id : normalServerMap.keySet())
    		serverId = id;
    	return serverId;
    }

    public int getCurrentBattleServerId(long userId) {
        AlliBattle ret = this.getCurrentBattle(userId);
        return ret == null ? 0 : ret.getBattleServerId();
    }

    public AlliBattle getCurrentBattle(long userId) {
        AlliBattle ret = null;
        CrossUser cu = AlliBattleDataManager.instance.findCrossUser(userId);
        if (cu != null) {
            for (AlliBattle war : this.alliBattleMap.values()) {
                if (war.getStatus() == CrossWarStatus.waiting || war.getStatus() == CrossWarStatus.fight) {
                    if (war.getAttackAllianceId() == cu.getAllianceId() || war.getDefendAllianceId() == cu.getAllianceId()) {
                        if (ret == null) {
                            ret = war;
                        } else {
                            if (ret.getDeclareTime() >= war.getDeclareTime())
                                ret = war;
                        }
                    }
                }
            }
        }
        return ret;
    }

    public void joinWar(UserInfo user) {
        this.joinUsers.add(user.getId());
    }

    public boolean isJoinWar(long userId) {
        if (userId == UserInfo.ADMIN_USER || userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
            return false;
        return joinUsers.contains(userId);
    }

    public AlliBattle updateAlliBattle(long warId) {
        AlliBattle war = AlliBattleDBToolManager.instance.findAlliBattle(warId);
        if (war != null) {
            LoggerService.debug("update war_id:{} success , status:{} finish_time:{} end_time:{} ", warId, war.getStatus(), war.getFinishTime(), war.getEndTime());
            this.alliBattleMap.put(war.getId(), war);
            AlliBattleLiveManager.instance.updateRecommentWar(war);
        } else {
            LoggerService.debug("update war_id:{} error   , war is null ", warId);
        }
        return war;
    }

    public void addAlliBattleUser(CrossUser user) {
        this.userMap.put(user.getId(), user);
        LoggerService.debug("AlliBattleDataManager add user map, user={}", user.getId());
    }

    public void setAlliBattleOffline(long userId) {
        if (onlineUserBattleMap.contains(userId)) {
            quitAlliBattle(userId, onlineUserBattleMap.get(userId));
            onlineUserBattleMap.remove(userId);
        }
    }

    public List<Long> getAllUserInAlliBattle(long battleServerId) {
        ConcurrentHashSet<Long> oldUses = battleOnlineUserMap.get(battleServerId);
        if (oldUses != null) {
            return Lists.newArrayList(oldUses);
        } else {
            return Lists.newArrayList();
        }
    }

    public void enterAlliBattle(long userId, long battleServerId) {
        refreshSyncAllianceBattleTime(userId);
        onlineUserBattleMap.put(userId, battleServerId);
        if (battleOnlineUserMap.containsKey(battleServerId)) {
            battleOnlineUserMap.get(battleServerId).add(userId);
        } else {
            ConcurrentHashSet<Long> users = new ConcurrentHashSet<Long>();
            users.add(userId);
            ConcurrentHashSet<Long> oldUsers = battleOnlineUserMap.putIfAbsent(battleServerId, users);
            if (oldUsers != null) {
                oldUsers.add(userId);
            }
        }
    }

    public void quitAlliBattle(long userId, long battleServerId) {
        ConcurrentHashSet<Long> oldUses = battleOnlineUserMap.get(battleServerId);
        if (oldUses != null) {
            oldUses.remove(userId);
        }
    }

    public long getLastSyncAlliBattleTime(long userId) {
        Long syncTime = alliBattleSyncTimeMap.get(userId);
        if (syncTime == null) {
            return 0;
        } else {
            return syncTime;
        }
    }

    public void refreshSyncAllianceBattleTime(long userId) {
        alliBattleSyncTimeMap.put(userId, Time.nowLong());
    }

    public void createConnections() {

        for (CrossServerConfig conf : serverMap.values()) {
            try {
                boolean createSuccess = CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "AlliBattleDataManager");
                if (createSuccess) {
                    // 所有受影响的用户做一次syncAlliBattle操作
                    List<Long> usersInAlliBattle = getAllUserInAlliBattle(conf.getId());
                    LoggerService.debug("allibattle-reconnect battleserver:{}, userInbattle:{}", conf.getId(), JsonUtils.toString(usersInAlliBattle));
                    for (Long uid : usersInAlliBattle) {
                        proxySyncAlliBattle(uid, conf.getCrossServerId());
                    }
                    AlliBattleWatcherManager.watcherSyncAlliBattle(conf.getCrossServerId());
                }

            } catch (Throwable exp) {
                LoggerService.error("checkAlliBattleServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
        
        for (CrossAlliBattleServerConfig conf : normalServerMap.values()) {
        	if(serverMap.containsKey(conf.getCrossServerId()))
        		continue;
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "AlliBattleDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkAlliBattleServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public void proxySyncAlliBattle(long uid, int battleServer) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(uid);
        if (!worldUser.isOnline()) {
            return;
        }
        LoggerService.debug("allibattle-reconnect battleserver:{}, user:{}, sync alli battle", battleServer, worldUser.getId());
        RPCSyncAlliBattle.Request request = new RPCSyncAlliBattle.Request();
        request.toServerId = battleServer;
        request.fromServerId = ConstantConfig.server_id;
        request.userId = worldUser.getId();
        request.commonRequest.sid = 0;
        CrossServerProxy.instance.sendMessage(request);

        AlliBattle war = AlliBattleDataManager.instance.getCurrentBattle(uid);
        if (war != null && war.getBattleServerId() == battleServer) {
            RPCEnterAlliBattle.Request req = new RPCEnterAlliBattle.Request();
            req.toServerId = battleServer;
            req.fromServerId = ConstantConfig.server_id;
            req.userId = worldUser.getId();
            req.commonRequest.sid = 1;

            CrossServerProxy.instance.sendMessage(request);
        }
    }

    public boolean isSyncAlliBattleAfter10Sec(long allianceId) {
        for (AlliBattle war : this.alliBattleMap.values()) {
            if (war.getAttackAllianceId() == allianceId || war.getDefendAllianceId() == allianceId) {
                if (war.getEndTime() > 0 && war.getEndTime() <= Time.nowLong() + Time.Second * 10) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void onDisconnected(int serverId) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void onConnected(int serverId) {
        // TODO Auto-generated method stub
        
    }

}
