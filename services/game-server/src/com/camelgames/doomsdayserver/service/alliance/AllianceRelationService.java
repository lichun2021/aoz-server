package com.camelgames.doomsdayserver.service.alliance;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ChangeAllianceRelationEvent;
import com.camelgames.doomsdayserver.world.AllianceRelationManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class AllianceRelationService {

    public static AllianceRelationService instance;

    protected GameStorageManager storageManager;

    public AllianceRelationService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceRelation t) {
        this.storageManager.create(t);

        AllianceRelationManager.instance.update(t.getAllianceId(), t.getTargetAllianceId(), t.getRelation().id());
    }

    public void delete(AllianceRelation t) {
        this.storageManager.delete(t);

        AllianceRelationManager.instance.remove(t.getAllianceId(), t.getTargetAllianceId(), t.getRelation().id());
    }

    public void update(AllianceRelation t) {
        this.storageManager.update(t);

        AllianceRelationManager.instance.update(t.getAllianceId(), t.getTargetAllianceId(), t.getRelation().id());
    }

    public List<AllianceRelation> findByOwnerId(long allianceId) {
        return this.storageManager.query(AllianceRelation.class, allianceId);
    }

    public AllianceRelation findById(long allianceId, long id) {
        return this.storageManager.get(AllianceRelation.class, allianceId, id);
    }

    public AllianceRelation findRelationship(long allianceId, long targetAllianceId) {
        List<AllianceRelation> relations = findByOwnerId(allianceId);
        for (AllianceRelation relation : relations) {
            if (relation.getTargetAllianceId() == targetAllianceId)
                return relation;
        }
        return null;
    }

    public List<Long> getTargetAllianceList(long allianceId) {
        List<Long> targetList = Lists.newArrayList();
        List<AllianceRelation> relations = AllianceRelationService.instance.findByOwnerId(allianceId);
        for (AllianceRelation relation : relations) {
            targetList.add(relation.getTargetAllianceId());
        }
        return targetList;
    }

    public List<Long> getAllianceRelationList(long allianceId) {
        List<Long> targetList = Lists.newArrayList();
        List<AllianceRelation> relations = AllianceRelationService.instance.findByOwnerId(allianceId);
        for (AllianceRelation relation : relations) {
            targetList.add(relation.getTargetAllianceId());
            targetList.add((long) relation.getRelation().id());
        }
        return targetList;
    }

    public void pushAllianceRelationList(List<Long> alliances) {
        for (long allianceId : alliances) {
            List<Long> relation = AllianceRelationService.instance.getAllianceRelationList(allianceId);
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
            for (AllianceMember mem : members) {
                if (WorldUserManager.getInstance().isOnline(mem.getUserId()))
                    CommonResponse.getUpdate(mem.getUserId()).allianceRelations = relation;
            }
        }
    }

    @SuppressWarnings("unchecked")
    public void dismissAlliance(long allianceId) {
        JdbcDBTool dbTool = storageManager.getMysqlStorageProvider().getDbTool();
        List<Long> ids = dbTool.getJdbcTemplate().queryForList("select id from " + AllianceRelation.EntryTableName + " where alliance_id=" + allianceId + " or target_alliance_id=" + allianceId,
                Long.class);
        for (long id : ids) {
            AllianceRelation relation = AllianceRelationService.instance.findById(allianceId, id);
            if (relation != null)
                this.delete(relation);
        }
    }

    public int getAllianceFamilyNum(long allianceId) {
        int familyNum = 0;
        List<AllianceRelation> relations = this.findByOwnerId(allianceId);
        for (AllianceRelation relation : relations) {
            if (relation.getRelation() == AllianceRelationType.family)
                familyNum += 1;
        }
        return familyNum;
    }

    public void syncMapData(List<Long> allianceIds) {
    	Set<Long> watcherIds = Sets.newHashSet();
        for (long allianceId : allianceIds) {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
            for (AllianceMember mem : members) {
                long viewportId = WorldUserManager.getInstance().getUserRead(mem.getUserId()).getViewportNodeId();
                if (viewportId == -1)
                    continue;
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(viewportId);
                watcherIds.addAll(Sets.newHashSet(WorldMapManager.instance.findWatchersWithNode(node)));
                watcherIds.add(mem.getUserId());
            }
        }
        for (long watcherId : watcherIds) {
            ChangeAllianceRelationEvent.submitEvent(watcherId);
        }
    }

    public List<AllianceRelation> getAllianceFamily(long allianceId) {
        List<AllianceRelation> ret = Lists.newArrayList();
        List<AllianceRelation> relations = this.findByOwnerId(allianceId);
        for (AllianceRelation relation : relations) {
            if (relation.getRelation() == AllianceRelationType.family)
                ret.add(relation);
        }
        return ret;
    }

}
