package com.camelgames.doomsdayserver.survivalwar;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalServerConfig;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

public class SurvivalWarDataManager {

    public static SurvivalWarDataManager instance = new SurvivalWarDataManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    private ConcurrentMap<Long, SurvivalAct> actMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, SurvivalWar> warMap = Maps.newConcurrentMap();
    private Multimap<Long, Long> warAlliMap = ArrayListMultimap.create();
    private ConcurrentMap<Integer, SurvivalServerConfig> serverConfMap = Maps.newConcurrentMap();
//    private ConcurrentMap<Integer, SurvialServerInfo> serverInfoMap = Maps.newConcurrentMap();
//    private ConcurrentMap<Long, SurvivalWarFlagAct> actMap = Maps.newConcurrentMap();
//    private ConcurrentMap<Long, SurvivalWarRegisterAlli> registerAlliMap = Maps.newConcurrentMap();
//
//    public void loadServerInfoMap() {
//        ConcurrentMap<Integer, SurvialServerInfo> map = Maps.newConcurrentMap();
//        List<SurvialServerInfo> list = SurvivalWarDbToolManager.instance.findAllServer();
//        for (SurvialServerInfo l : list) {
//            map.put(l.getId(), l);
//        }
//        this.serverInfoMap = map;
//    }
//
//    public void loadSurvivalWarFlagAct() {
//        ConcurrentMap<Long, SurvivalWarFlagAct> map = Maps.newConcurrentMap();
//        List<SurvivalWarFlagAct> list = SurvivalWarDbToolManager.instance.findSurvivalWarActList();
//        for (SurvivalWarFlagAct l : list) {
//            map.put(l.getId(), l);
//        }
//        this.actMap = map;
//    }
//
//    public void loadRegisterAlliMap() {
//        ConcurrentMap<Long, SurvivalWarRegisterAlli> map = Maps.newConcurrentMap();
//        List<SurvivalWarRegisterAlli> list = SurvivalWarDbToolManager.instance.findSurvivalWarRegisterAlliList();
//        for (SurvivalWarRegisterAlli l : list) {
//            map.put(l.getId(), l);
//        }
//        this.registerAlliMap = map;
//    }
//
//    public void createConnections() {
//        for (SurvialServerConfig conf : serverConfMap.values()) {
//            try {
//                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory());
//            } catch (Throwable exp) {
//                LoggerService.error("checkRaceServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
//            }
//        }
//    }
//
//    public SurvialServerInfo findServerInfo(int serverId) {
//        return this.serverInfoMap.get(serverId);
//    }

    public SurvivalWar findWar(long warId) {
        return this.warMap.get(warId);
    }
//
//    public void addWar(SurvivalWar war, List<Long> alliIds) {
//        this.warMap.put(war.getId(), war);
//        if (alliIds != null) {
//            this.warAlliMap.putAll(war.getId(), alliIds);
//        }
//    }
//
//    public ConcurrentMap<Integer, SurvialServerConfig> getServerConfMap() {
//        return serverConfMap;
//    }

//    public ConcurrentMap<Long, SurvivalWarFlagAct> getActMap() {
//        return actMap;
//    }
//
//    public void addRegisterAlli(SurvivalWarRegisterAlli registerAlli) {
//        this.registerAlliMap.put(registerAlli.getId(), registerAlli);
//    }
//
//    public boolean isAlliRegister(long allianceId) {
//        long weekStart = SurvivalWarTimeManager.getCurMonday(Time.nowLong());
//        for (SurvivalWarRegisterAlli reg : this.registerAlliMap.values()) {
//            if (reg.getAllianceId() == allianceId && weekStart <= reg.getWarTime() && reg.getWarTime() <= weekStart + Time.Week) {
//                return true;
//            }
//        }
//        return false;
//    }

    public void loadAct() {
        this.actMap = SurvivalWarDbToolManager.instance.findAllSurvivalAct();
        this.actMap.forEach((id, act) -> {
            LoggerService.debug("load survival war activity data. activity id {}, season id {}, round id {}, begin time {}", id, act.getSeason(), act.getRound(), act.getChooseTime());
        });
    }

    public SurvivalAct getActById(long actId) {
        return actMap.get(actId);
    }

    public SurvivalAct getCurAct() {
        return this.actMap.values().stream().filter(SurvivalAct::isActValid).findFirst().orElse(null);
    }

    public SurvivalAct getActBySeason(int id) {
        return actMap.values().stream().filter(act -> act.getSeason() == id).findFirst().orElse(null);
    }

    public void loadWarMap() {
        List<SurvivalWar> list = SurvivalWarDbToolManager.instance.findSurvivalWarList();
        ConcurrentMap<Long, SurvivalWar> map = Maps.newConcurrentMap();
        for (SurvivalWar l : list) {
            map.put(l.getId(), l);
        }
        this.warMap = map;
    }

    public ConcurrentMap<Long, SurvivalWar> getWarMap() {
        return warMap;
    }

    public boolean isAlliInWar(long warId, long alliId) {
        return this.warMap.containsKey(warId) && this.warAlliMap.containsEntry(warId, alliId);
    }

    public void loadWarAlliMap() {
        List<Long> warIds = Lists.newArrayList();
        for (SurvivalWar war : this.warMap.values()) {
            warIds.add(war.getId());
        }
        this.warAlliMap = SurvivalWarDbToolManager.instance.findSurvivalWarAlliList(warIds);
    }

    public int findMinBattleServer() {
        return GameUtility.min(serverConfMap.keySet());
    }

    public void loadServerConfigMap() {
        ConcurrentMap<Integer, SurvivalServerConfig> map = Maps.newConcurrentMap();
        List<SurvivalServerConfig> list = SurvivalWarDbToolManager.instance.findServerConfigList();
        for (SurvivalServerConfig l : list) {
            map.put(l.getId(), l);
            LoggerService.debug("SurvivalWar loadServerConfigMap confId:{}", l.getId());
        }
        this.serverConfMap = map;
    }

    public ConcurrentMap<Integer, SurvivalServerConfig> getServerConfMap() {
        return serverConfMap;
    }

    public void createConnections() {
        for (SurvivalServerConfig conf : serverConfMap.values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "SurvivalWarDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkSurvivalServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }
}
