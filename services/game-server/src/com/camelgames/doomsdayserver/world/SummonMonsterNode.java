package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class SummonMonsterNode extends MapNode {

    private int level;
    private long infoId;
    private double hp;
    private long allianceId;
    private long summonUser;
    private int summonTime;

    public SummonMonsterNode(long nodeId, int gid, int level, long infoId, double hp, long summonUser, long allianceId, int summonTime) {
        super(nodeId, gid);
        this.level = level;
        this.infoId = infoId;
        this.hp = hp;
        this.allianceId = allianceId;
        this.summonUser = summonUser;
        this.summonTime = summonTime;
    }

    @Override
    protected WorldEntity copyTo() {
        SummonMonsterNode obj = new SummonMonsterNode(id, gid, level, infoId, hp, summonUser, allianceId, summonTime);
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
        if (entity instanceof SummonMonsterNode) {
            SummonMonsterNode node = (SummonMonsterNode) entity;
            this.gid = node.gid;
            this.level = node.level;
            this.infoId = node.infoId;
            this.hp = node.hp;
            this.allianceId = node.allianceId;
            this.summonUser = node.summonUser;
            this.summonTime = node.summonTime;
        }
    }

    @Override
    protected void onAdd() {
        if (this.isSummonMonster()) {
            WorldMapRegionManager.instance.addSummonMonsterNode(id);
        }
    }

    @Override
    protected void onDelete() {
        if (this.isSummonMonster()) {
            WorldMapRegionManager.instance.removeSummonMonsterNode(id);
        }
    }

    public int getLevel() {
        return level;
    }

    public long getInfoId() {
        return infoId;
    }

    public double getHp() {
        return hp;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setInfoId(long infoId) {
        this.infoId = infoId;
    }

    public void setHp(double hp) {
        this.hp = hp;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getSummonUser() {
        return summonUser;
    }

    public void setSummonUser(long summonUser) {
        this.summonUser = summonUser;
    }

    public int getSummonTime() {
        return summonTime;
    }

    public void setSummonTime(int summonTime) {
        this.summonTime = summonTime;
    }

}
