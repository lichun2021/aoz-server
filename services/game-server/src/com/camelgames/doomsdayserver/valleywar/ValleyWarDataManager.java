package com.camelgames.doomsdayserver.valleywar;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyServerConfig;
import com.google.common.collect.Maps;

public class ValleyWarDataManager {
    public static ValleyWarDataManager instance = new ValleyWarDataManager();
    
    private ConcurrentMap<Integer, ValleyServerConfig> svrConfMap = Maps.newConcurrentMap();
    /**
     * 活动的各种状态,开始,结束,初赛,半决赛,决赛等都以中心库的ValleyAct为准,通过ValleyActServer进行服务器关联
     */
    private ConcurrentMap<Long, ValleyAct> actMap = Maps.newConcurrentMap();
    
    private ConcurrentMap<Long, List<ValleyGrade>> gradeMap = Maps.newConcurrentMap();
    
    private Map<Long, String> scoreRank = Maps.newHashMap();
    private Map<Long, Map<Integer, String>> killRank = Maps.newHashMap();
    
    public void loadInitData() {
        this.svrConfMap = ValleyWarDbToolManager.instance.loadValleyServerConfig();
        this.actMap = ValleyWarDbToolManager.instance.findAllValleyAct();
        this.gradeMap = ValleyWarDbToolManager.instance.findAllValleyGrade();
    }

    public void createConnections() {
        for (ValleyServerConfig conf : svrConfMap.values()) {
            try {
                LoggerService.debug("checkValleyServer" + conf.getId());
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "ValleyWarDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkValleyServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }
    
    public ValleyAct getCurAct() {
        for (ValleyAct act : actMap.values()) {
            if (act.isActValid()) {
                return act;
            }
        }
        return null;
    }

    public ValleyAct getActById(long actId) {
        return actMap.get(actId);
    }

    public int findMinBattleServer() {
        return GameUtility.min(svrConfMap.keySet());
    }
    
    public List<ValleyGrade> getGrades(long actId) {
        return gradeMap.get(actId);
    }
    
    public ValleyGrade getGrade(long actId, long allianceId) {
        List<ValleyGrade> list = gradeMap.get(actId);
        if (list == null || list.size() == 0) {
            return null;
        }
        for (ValleyGrade vg : list) {
            if (vg.getAllianceId() == allianceId) {
                return vg;
            }
        }
        return null;
    }
    
    public void setScoreRank(long actId, String rank) {
        this.scoreRank.put(actId, rank);
    }
    
    public String getScoreRank(long actId) {
        return this.scoreRank.get(actId);
    }
    
    public void setKillRank(long actId, int status, String rank) {
        Map<Integer, String> map = this.killRank.get(actId);
        if (map == null) {
            map = Maps.newHashMap();
            this.killRank.put(actId, map);
        }
        map.put(status, rank);
    }
    
    public String getKillRank(long actId, int status) {
        Map<Integer, String> map = this.killRank.get(actId);
        if (map == null) {
            return null;
        }
        return map.get(status);
    }
}
