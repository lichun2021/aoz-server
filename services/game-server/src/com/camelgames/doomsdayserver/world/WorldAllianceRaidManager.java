package com.camelgames.doomsdayserver.world;

import java.util.concurrent.ConcurrentMap;

import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.service.LoggerService;

public class WorldAllianceRaidManager extends WorldEntityProcessor<WorldAllianceRaid> {
    ConcurrentMap<Long, WorldAllianceRaid> raidMap = new ConcurrentHashMap<Long, WorldAllianceRaid>();
    ConcurrentHashMap<Long, Long> allianceToWarMap = new ConcurrentHashMap<Long, Long>();

    @Override
    protected WorldAllianceRaid get(long id) {
        return raidMap.get(id);
    }

    @Override
    protected void add(WorldAllianceRaid war) {
        LoggerService.debug("WorldAllianceWarManager-add warId:{},attackAlliance:{}", war.getId(), war.getAllianceId());
        raidMap.put(war.getId(), war);
        allianceToWarMap.put(war.getAllianceId(), war.getId());

    }

    @Override
    protected void update(WorldAllianceRaid war) {
        raidMap.put(war.getId(), war);
    }

    @Override
    protected void delete(WorldAllianceRaid war) {
        raidMap.remove(war.getId());
        allianceToWarMap.remove(war.getAllianceId());

    }

    public WorldAllianceRaid getAllianceCurrentWar(long allianceId) {
        if (allianceToWarMap.containsKey(allianceId)) {
            return getReadRaid(allianceToWarMap.get(allianceId));
        } else {
            return null;
        }
    }

    public void createWar(WorldAllianceRaid alliWar) {
        LoggerService.debug("create allianceRaid id:{},allianceId:{}", alliWar.getId(), alliWar.getAllianceId());
        alliWar.create();

    }

    public WorldAllianceRaid getReadRaid(long warId) {
        return getWorldAllianceRaid(warId, true);
    }

    public WorldAllianceRaid getWriteRaid(long id) {
        return getWorldAllianceRaid(id, false);
    }

    private WorldAllianceRaid getWorldAllianceRaid(long id, boolean readOnly) {
        WorldAllianceRaid war = WorldEntityManager.instance.getEntity(WorldAllianceRaid.class, id);
        if (war == null) {
            return null;
        }

        return war.begin(readOnly);
    }

    public static WorldAllianceRaidManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldAllianceRaid.class);
    }

}
