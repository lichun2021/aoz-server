package com.camelgames.doomsdayserver.royalwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalServerConfig;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.schedule.BattleChatSyncRoyalWarEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

public class RoyalWarDataManager {

    public static RoyalWarDataManager instance = new RoyalWarDataManager();

    private ConcurrentMap<Integer, RoyalServerConfig> serverConfMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, RoyalWar> warMap = Maps.newConcurrentMap();

    private Map<Long, List<ViewUserSimple>> totalRanks = Maps.newConcurrentMap();
    private Map<Long, Map<Integer, List<ViewUserSimple>>> fightRanks = Maps.newConcurrentMap();


    public synchronized void loadWarMap() {
        List<RoyalWar> list = RoyalWarDbToolManager.instance.findRoyalWarList();
        ConcurrentMap<Long, RoyalWar> newWarMap = Maps.newConcurrentMap();
        for (RoyalWar l : list) {
            newWarMap.put(l.getId(), l);
            if (!BattleChatService.instance.closeRoyalWarBattleChat()) {
                if (l.getFight1S1() > Time.nowLong()) {
                    BattleChatSyncRoyalWarEvent.submitEvent(l.getFight1S1(), l.getId(), false);
                }
                if (l.getFight3End() > Time.nowLong()) {
                    BattleChatSyncRoyalWarEvent.submitEvent(l.getFight3End(), l.getId(), true);
                }
            }
        }
        warMap = newWarMap;
    }

    public synchronized void loadServerConfigMap() {
        List<RoyalServerConfig> list = RoyalWarDbToolManager.instance.findServerConfigList();
        ConcurrentMap<Integer, RoyalServerConfig> newServerConfMap = Maps.newConcurrentMap();
        for (RoyalServerConfig t : list) {
            newServerConfMap.put(t.getId(), t);
        }
        this.serverConfMap = newServerConfMap;
    }

    public ConcurrentMap<Integer, RoyalServerConfig> getServerConfMap() {
        return serverConfMap;
    }

    public ConcurrentMap<Long, RoyalWar> getWarMap() {
        return warMap;
    }

    public RoyalWar findWar(long warId) {
        return this.warMap.get(warId);
    }

    public void addWar(RoyalWar war) {
        this.warMap.put(war.getId(), war);
    }

    public int findMinBattleServer() {
        return GameUtility.min(serverConfMap.keySet());
    }

    public void createConnections() {
        for (RoyalServerConfig conf : serverConfMap.values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "RoyalWarDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkRaceServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public RoyalWar findRoyalWarByActId(long actId) {
        for (RoyalWar war : warMap.values()) {
            if (war.getActivityId() == actId) {
                return war;
            }
        }

        return null;
    }

    public void refreshRank(long warId) {
        this.totalRanks.put(warId, RoyalWarDbToolManager.instance.getUserTotalRank(warId));
        this.fightRanks.put(warId, RoyalWarDbToolManager.instance.getUserFightRank(warId));
    }

    public List<ViewUserSimple> getTotalRank(long warId, int limit) {
        List<ViewUserSimple> ret = Lists.newArrayList();
        List<ViewUserSimple> views = totalRanks.get(warId);
        if (views == null) {
            return ret;
        }
        for (int i = 0; i < Math.min(limit, views.size()); i++) {
            ret.add(views.get(i));
        }
        return ret;
    }

    public ViewUserSimple getTotalRank(long warId, long userId) {
        List<ViewUserSimple> views = totalRanks.get(warId);
        if (views == null) {
            return null;
        }
        for (ViewUserSimple view : views) {
            if (view.id == userId) {
                return view;
            }
        }
        return null;
    }

    public List<ViewUserSimple> getFightRank(long warId, int fight) {
        List<ViewUserSimple> views = fightRanks.get(warId).get(fight);
        return views;
    }

    public List<ViewUserSimple> getFightRank(long warId, int fight, int limit) {
        List<ViewUserSimple> ret = Lists.newArrayList();
        if (!fightRanks.containsKey(warId)) {
            return ret;
        }
        List<ViewUserSimple> views = fightRanks.get(warId).get(fight);
        for (int i = 0; i < Math.min(limit, views.size()); i++) {
            ret.add(views.get(i));
        }
        return ret;
    }

    public ViewUserSimple getFightRank(long warId, int fight, long userId) {
        if (!fightRanks.containsKey(warId)) {
            return null;
        }
        List<ViewUserSimple> views = fightRanks.get(warId).get(fight);
        for (ViewUserSimple view : views) {
            if (view.id == userId) {
                return view;
            }
        }
        return null;
    }
}
