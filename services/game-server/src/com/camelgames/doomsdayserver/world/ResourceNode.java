package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class ResourceNode extends MapNode {
    int level;
    GlobalType resourceType;
    boolean recovering;
    long infoId;

    public ResourceNode(long nodeId, int resourceLevel, int gid, long infoId) {
        super(nodeId, gid);
        this.level = resourceLevel;
        this.resourceType = GlobalType.getResourceTypeByNodeType(GlobalType.get(gid));
        this.infoId = infoId;
    }

    public int getLevel() {
        return level;
    }

    @Override
    protected WorldEntity copyTo() {
        ResourceNode obj = new ResourceNode(id, level, gid, infoId);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        copy(this, (MapNode) entity);
        if (entity instanceof ResourceNode) {
            ResourceNode node = (ResourceNode) entity;
            this.resourceType = node.resourceType;
            this.level = node.level;
            this.recovering = node.recovering;
            this.infoId = node.infoId;
        }
    }

    public GlobalType getResourceType() {
        return resourceType;
    }

    public long getInfoId() {
        return infoId;
    }

    public boolean isRecovering() {
        return recovering;
    }

    public void startRecovering() {
        this.recovering = true;
        needSync();
    }

    public void recover(int nodeGid, int level) {
        this.gid = nodeGid;
        this.level = level;
        this.resourceType = GlobalType.getResourceTypeByNodeType(GlobalType.get(nodeGid));
        this.recovering = false;
        needSync();
    }

    @Override
    public void onAdd() {
        if (GlobalType.isSuperResourceNode(gid)) {
            WorldMapRegionManager.instance.addSuperResourceNode(id);
        } else {
            WorldMapRegionManager.instance.addResourceNode(id);
        }
    }

    @Override
    public void onDelete() {
        if (GlobalType.isSuperResourceNode(gid)) {
            WorldMapRegionManager.instance.removeSuperResourceNode(id);
        } else {
            WorldMapRegionManager.instance.removeResourceNode(id);
        }
    }

}
