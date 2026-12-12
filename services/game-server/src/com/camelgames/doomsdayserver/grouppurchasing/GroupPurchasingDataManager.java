package com.camelgames.doomsdayserver.grouppurchasing;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAchieve;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingActServer;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLottery;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingServerConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Maps;

public class GroupPurchasingDataManager {
    public static GroupPurchasingDataManager instance = new GroupPurchasingDataManager();
    
    private ConcurrentMap<Long, GroupPurchasingAct> actMap = Maps.newConcurrentMap();
    private ConcurrentMap<Integer, GroupPurchasingServerConfig> svrConfMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, Map<Long, GroupPurchasingCrossAllianceScore>> crossAlliancScoreMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, Map<Long, GroupPurchasingCrossAllianceReward>> crossAllianceRewardMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, GroupPurchasingCrossServerScore> crossServerScoreMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, GroupPurchasingCrossServerReward> crossServerRewardMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, Map<Long, GroupPurchasingCrossUserScore>> crossUserScoreMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, Map<Integer, GroupPurchasingLottery>> lotteryMap = Maps.newConcurrentMap(); // <act <group, entry>>
    private ConcurrentMap<Long, Map<Integer, GroupPurchasingAchieve>> achieveMap = Maps.newConcurrentMap(); // <act <group, entry>>
    
    public void loadInitData() {
        this.svrConfMap = GroupPurchasingDbToolManager.instance.loadServerConfig();
        this.actMap = GroupPurchasingDbToolManager.instance.findAllAct();
        this.crossAlliancScoreMap = GroupPurchasingDbToolManager.instance.loadAllianceScore();
        this.crossAllianceRewardMap = GroupPurchasingDbToolManager.instance.loadAllianceReward();
        this.crossServerScoreMap = GroupPurchasingDbToolManager.instance.loadServerScore();
        this.crossServerRewardMap = GroupPurchasingDbToolManager.instance.loadServerReward();
        this.crossUserScoreMap = GroupPurchasingDbToolManager.instance.loadUserScore();
        this.lotteryMap = GroupPurchasingDbToolManager.instance.findAllLottery();
        this.achieveMap = GroupPurchasingDbToolManager.instance.findAllAchieve();
    }
    
    public void createConnections() {
        for (GroupPurchasingServerConfig conf : svrConfMap.values()) {
            try {
                LoggerService.debug("checkGroupPurchasingServer" + conf.getId());
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "GroupPurchasingDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkGroupPurchasingServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }
    
    public GroupPurchasingAct getCurAct() {
        Optional<GroupPurchasingAct> o = actMap.values().stream().filter(l -> l.isActValid()).findAny();
        return o.isPresent() ? o.get() : null;
    }
    
    public GroupPurchasingAct getActById(long actId) {
        return actMap.get(actId);
    }
    
    public int findMinBattleServer() {
        return GameUtility.min(svrConfMap.keySet());
    }
    
    public GroupPurchasingCrossAllianceScore getCrossAllianceScore(long actId, long allianceId) {
        if (!this.crossAlliancScoreMap.containsKey(actId)) {
            return null;
        }
        return this.crossAlliancScoreMap.get(actId).get(allianceId);
    }
    
    public Map<Long, GroupPurchasingCrossAllianceScore> getCrossAllianceScore(long actId) {
        return this.crossAlliancScoreMap.get(actId);
    }
    
    public Map<Long, GroupPurchasingCrossAllianceReward> getCrossAllianceReward(long actId) {
        return this.crossAllianceRewardMap.get(actId);
    }
    
    public GroupPurchasingCrossServerScore getCrossServerScore(long actId) {
        return this.crossServerScoreMap.get(actId);
    }
    
    public GroupPurchasingCrossServerReward getCrossServerReward(long actId) {
        return this.crossServerRewardMap.get(actId);
    }
    
    public Map<Long, GroupPurchasingCrossUserScore> getCrossUserScore(long actId) {
        return this.crossUserScoreMap.get(actId);
    }
    
    public GroupPurchasingCrossUserScore getCrossUserScore(long actId, long userId) {
        if (!this.crossUserScoreMap.containsKey(actId)) {
            return null;
        }
        return this.crossUserScoreMap.get(actId).get(userId);
    }
    
    public GroupPurchasingLottery getGroupPurchasingLottery(long actId, int groupId) {
        if (!this.lotteryMap.containsKey(actId)) {
            return null;
        }
        return this.lotteryMap.get(actId).get(groupId);
    }
    
    public GroupPurchasingAchieve getGroupPurchasingAchieve(long actId, int groupId) {
        if (!this.achieveMap.containsKey(actId)) {
            return null;
        }
        return this.achieveMap.get(actId).get(groupId);
    }
}
