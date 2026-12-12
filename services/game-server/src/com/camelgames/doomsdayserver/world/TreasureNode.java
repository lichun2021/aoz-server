package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.tools.Time;

public class TreasureNode extends MapNode {

    private int level;
    private long infoId;
    private long allianceId;
    private long summonUser;
    private int summonTime;

    public TreasureNode(long nodeId, int gid, int level, long infoId, long summonUser, long allianceId, int summonTime) {
        super(nodeId, gid);
        this.level = level;
        this.infoId = infoId;
        this.allianceId = allianceId;
        this.summonUser = summonUser;
        this.summonTime = summonTime;
    }

    @Override
    protected WorldEntity copyTo() {
        TreasureNode obj = new TreasureNode(id, gid, level, infoId, summonUser, allianceId, summonTime);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        copy(this, (MapNode) entity);
        if (entity instanceof TreasureNode) {
            TreasureNode node = (TreasureNode) entity;
            this.gid = node.gid;
            this.level = node.level;
            this.infoId = node.infoId;
            this.allianceId = node.allianceId;
            this.summonUser = node.summonUser;
            this.summonTime = node.summonTime;
        }
    }

    @Override
    protected void onAdd() {
        if (this.isTreasureNode()) {
            WorldMapRegionManager.instance.addTreasureNode(id);
        }
    }

    @Override
    protected void onDelete() {
        if (this.isTreasureNode()) {
            WorldMapRegionManager.instance.removeTreasureNode(id);
        }
    }

    public int getLevel() {
        return level;
    }

    public long getInfoId() {
        return infoId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getSummonUser() {
        return summonUser;
    }

    public int getSummonTime() {
        return summonTime;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setInfoId(long infoId) {
        this.infoId = infoId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setSummonUser(long summonUser) {
        this.summonUser = summonUser;
    }

    public void setSummonTime(int summonTime) {
        this.summonTime = summonTime;
    }

    public GlobalType getResourceType() {
        return GlobalType.itemTreasureMapBox;
    }

    public int getLeftTime() {
        return Math.max(0, this.summonTime + GlobalConf.instance.getTreasuerMineExpireTime() - Time.nowInt());
    }

}
