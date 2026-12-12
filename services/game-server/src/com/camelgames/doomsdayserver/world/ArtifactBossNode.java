package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ArtifactBossNode extends MapNode {

    private int level;
    private long infoId;
    private long activityId;

    public ArtifactBossNode(long nodeId, int gid, int level, long infoId, long activityId) {
        super(nodeId, gid);
        this.infoId = infoId;
        this.level = level;
        this.activityId = activityId;
    }

    @Override
    protected WorldEntity copyTo() {
        ArtifactBossNode obj = new ArtifactBossNode(id, gid, level, infoId, activityId);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    public long getUserId() {
        return UserInfo.NPC_USER;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        copy(this, (MapNode) entity);
        if (entity instanceof ArtifactBossNode) {
            ArtifactBossNode node = (ArtifactBossNode) entity;
            this.gid = node.gid;
            this.infoId = node.infoId;
            this.level = node.level;
            this.activityId = node.activityId;
        }
    }

    @Override
    public void onAdd() {
        if (this.isArtifactBoss()) {
            LoggerService.debug("add ArtifactBossNode, id={}, infoId={}, activityId={}, level={}", id, infoId, activityId, level);
            WorldMapRegionManager.instance.addArtifactBossNode(id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isArtifactBoss()) {
            LoggerService.debug("remove ArtifactBossNode, id={}, infoId={}, activityId={}, level={}", id, infoId, activityId, level);
            WorldMapRegionManager.instance.removeArtifactBossNode(id);
        }
    }

    @Override
    public int getLevel() {
        return level;
    }

    public int getGid() {
        return gid;
    }

    public long getInfoId() {
        return infoId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setInfoId(long infoId) {
        this.infoId = infoId;
    }

}
