package com.camelgames.doomsdayserver.threekingdom;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomGrade;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomServerConfig;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

public class ThreeKingdomDataManager {
    public static ThreeKingdomDataManager instance = new ThreeKingdomDataManager();
    
    private ConcurrentMap<Integer, ThreeKingdomServerConfig> svrConfMap = Maps.newConcurrentMap();
    /**
     * 活动的各种状态,开始,结束,初赛,半决赛,决赛等都以中心库的ThreeKingdomAct为准,通过ThreeKingdomActServer进行服务器关联
     */
    private ConcurrentMap<Long, ThreeKingdomAct> actMap = Maps.newConcurrentMap();
    
    private ConcurrentMap<Long, List<ThreeKingdomGrade>> gradeMap = Maps.newConcurrentMap();
    
    private Map<Long, String> scoreRank = Maps.newHashMap();
    private Map<Long, Map<Integer, String>> killRank = Maps.newHashMap();
    
    public void loadInitData() {
        this.svrConfMap = ThreeKingdomDbToolManager.instance.loadThreeKingdomServerConfig();
        this.actMap = ThreeKingdomDbToolManager.instance.findAllThreeKingdomAct();
        this.gradeMap = ThreeKingdomDbToolManager.instance.findAllThreeKingdomGrade();
    }

    public void createConnections() {
        for (ThreeKingdomServerConfig conf : svrConfMap.values()) {
            try {
                LoggerService.debug("checkThreeKingdomServer" + conf.getId());
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "ThreeKingdomWarDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkThreeKingdomServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }
    
    public ThreeKingdomAct getCurAct() {
        for (ThreeKingdomAct act : actMap.values()) {
            //LoggerService.debug("Tk get current act:{}-ctStatus:{}, act.getId()={}, {}", act.getActStatus(), act.getActStatus(), act.getActId(), act.isActValid());
            if (act.isActValid()) {
                //LoggerService.debug("Tk get current act:{}-ctStatus:{}, choosed:", act.getActStatus(), act.getActStatus(), act.getActId());
                return act;
            }
        }
        return null;
    }

    public ThreeKingdomAct getActById(long actId) {
        return actMap.get(actId);
    }

    public int findMinBattleServer() {
        return GameUtility.min(svrConfMap.keySet());
    }
    
    public List<ThreeKingdomGrade> getGrades(long actId) {
        return gradeMap.get(actId);
    }
    
    public ThreeKingdomGrade getGrade(long actId, long allianceId) {
        List<ThreeKingdomGrade> list = gradeMap.get(actId);
        if (list == null || list.size() == 0) {
            return null;
        }
        for (ThreeKingdomGrade vg : list) {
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
