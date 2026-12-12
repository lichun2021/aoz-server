package com.camelgames.doomsdayserver.race;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.race.bean.AlliVsBet;
import com.camelgames.doomsdayserver.race.bean.AlliVsBetLimit;
import com.camelgames.doomsdayserver.race.bean.AlliVsRoundResult;
import com.camelgames.doomsdayserver.race.bean.AlliVsServerConfig;
import com.camelgames.doomsdayserver.race.bean.AlliVsTeam;
import com.camelgames.doomsdayserver.race.bean.AlliVsTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Maps;

public class AlliVsDataManager {

    public static AlliVsDataManager instance = new AlliVsDataManager();

    private ConcurrentMap<Integer, AlliVsServerConfig> serverMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, AlliVs> allivsMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, AlliVsTeam> teamMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, AlliVsRoundResult> roundMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, AlliVsTroop> troopMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, AlliVsBet> betMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, AlliVsBetLimit> betLimitMap = Maps.newConcurrentMap();

    public synchronized void loadServer() {
        List<AlliVsServerConfig> list = AlliVsDbToolManager.instance.findServerList();
        ConcurrentMap<Integer, AlliVsServerConfig> map = Maps.newConcurrentMap();
        for (AlliVsServerConfig t : list) {
            map.put(t.getCrossServerId(), t);
        }
        serverMap = map;
    }

    public synchronized void loadAlliVsMap() {
        ConcurrentMap<Long, AlliVs> newAllivsMap = Maps.newConcurrentMap();
        List<AlliVs> wars = AlliVsDbToolManager.instance.findAlliVs();
        for (AlliVs war : wars) {
            newAllivsMap.put(war.getId(), war);
        }
        allivsMap = newAllivsMap;
    }

    public void loadAlliVsTeam() {
        ConcurrentMap<Long, AlliVsTeam> newTeamMap = Maps.newConcurrentMap();
        List<AlliVsTeam> teams = AlliVsDbToolManager.instance.findAllTeam();
        for (AlliVsTeam team : teams) {
            newTeamMap.put(team.getId(), team);
        }
        teamMap = newTeamMap;
    }

    public void loadAlliVsRoundResult() {
        ConcurrentMap<Long, AlliVsRoundResult> newRoundMap = Maps.newConcurrentMap();
        List<AlliVsRoundResult> rounds = AlliVsDbToolManager.instance.findAlliVsRoundResult();
        for (AlliVsRoundResult round : rounds) {
            newRoundMap.put(round.getId(), round);
        }
        roundMap = newRoundMap;
    }

    public void loadAlliVsTroop() {
        ConcurrentMap<Long, AlliVsTroop> newTroopMap = Maps.newConcurrentMap();
        List<AlliVsTroop> troops = AlliVsDbToolManager.instance.findAllTroop();
        for (AlliVsTroop troop : troops) {
            newTroopMap.put(troop.getId(), troop);
        }
        troopMap = newTroopMap;
    }

    public void loadAlliVsBet() {
        ConcurrentMap<Long, AlliVsBet> newBetMap = Maps.newConcurrentMap();
        List<AlliVsBet> bets = AlliVsDbToolManager.instance.findAllBets();
        for (AlliVsBet bet : bets) {
            newBetMap.put(bet.getId(), bet);
        }
        betMap = newBetMap;
    }

    public void loadAlliVsBetLimit() {
        ConcurrentMap<Long, AlliVsBetLimit> newMap = Maps.newConcurrentMap();
        List<AlliVsBetLimit> limits = AlliVsDbToolManager.instance.findAllBetLimits();
        for (AlliVsBetLimit limit : limits) {
            newMap.put(limit.getId(), limit);
        }
        betLimitMap = newMap;
    }

    public AlliVsServerConfig getRaceServer(int serverId) {
        return this.serverMap.get(serverId);
    }

    public int getMinRaceServerId() {
        int min = Integer.MAX_VALUE;
        for (int temp : serverMap.keySet())
            min = Math.min(min, temp);
        return min;
    }

    public ConcurrentMap<Integer, AlliVsServerConfig> getServerMap() {
        return serverMap;
    }

    public ConcurrentMap<Long, AlliVs> getAllivsMap() {
        return allivsMap;
    }

    public ConcurrentMap<Long, AlliVsTeam> getTeamMap() {
        return teamMap;
    }

    public ConcurrentMap<Long, AlliVsRoundResult> getRoundMap() {
        return roundMap;
    }

    public ConcurrentMap<Long, AlliVsTroop> getTroopMap() {
        return troopMap;
    }

    public ConcurrentMap<Long, AlliVsBet> getBetMap() {
        return betMap;
    }

    public ConcurrentMap<Long, AlliVsBetLimit> getBetLimitMap() {
        return betLimitMap;
    }

    public void createConnections() {
        for (CrossServerConfig conf : AlliVsDataManager.instance.getServerMap().values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "AlliVsDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkRaceServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public AlliVsTeam findTeam(long warId, long allianceId) {
        for (AlliVsTeam t : this.teamMap.values()) {
            if (t.getWarId() == warId && t.getAllianceId() == allianceId) {
                return t;
            }
        }
        return null;
    }

    public AlliVsTroop findTroop(long warId, long userId) {
        for (AlliVsTroop t : this.troopMap.values()) {
            if (t.getWarId() == warId && t.getUserId() == userId) {
                return t;
            }
        }
        return null;
    }

    public void updateAlliVsBetLimit(long id, long warId, long userId, int serverId, boolean bet16, boolean bet8, boolean bet4, boolean bet2, boolean bet1) {
        AlliVsBetLimit limit = this.betLimitMap.get(id);
        if (limit == null) {
            limit = new AlliVsBetLimit();
            limit.setId(id);
            this.betLimitMap.put(limit.getId(), limit);
        }
        limit.setWarId(warId);
        limit.setUserId(userId);
        limit.setServerId(serverId);
        limit.setBet16(bet16);
        limit.setBet8(bet8);
        limit.setBet4(bet4);
        limit.setBet2(bet2);
        limit.setBet1(bet1);
    }
    
    public AlliVsBetLimit findBetLimit(long warId, long userId) {
        for(AlliVsBetLimit limit : this.betLimitMap.values()) {
            if(limit.getWarId() - warId == 0 && limit.getUserId() - userId == 0) {
                return limit;
            }
        }
        return null;
    }

}
