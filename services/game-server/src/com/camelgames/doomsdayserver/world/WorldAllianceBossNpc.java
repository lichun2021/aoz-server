package com.camelgames.doomsdayserver.world;

import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceNPC;

public class WorldAllianceBossNpc extends WorldEntity {
    long globalStateId;
    long allianceId;
    int gid;
    int level;
    long nodeId;
    int fightCount;
    double leftHp;
    long createTime;
    long initTime;
    int state;
    int wave;

    public void updateByInfo(AllianceBossNpcInfo npcInfo) {
        this.copyFrom(new WorldAllianceBossNpc(npcInfo));
    }

    public WorldAllianceBossNpc(AllianceBossNpcInfo npcInfo) {
        this.id = npcInfo.getId();
        this.globalStateId = npcInfo.getGlobalStateId();
        this.allianceId = npcInfo.getAllianceId();
        this.gid = npcInfo.getGid();
        this.level = npcInfo.getLevel();
        this.nodeId = npcInfo.getNodeId();
        this.fightCount = npcInfo.getFightCount();
        this.leftHp = npcInfo.getFirstBossLeftHp();
        this.createTime = npcInfo.getCreateTime();
        this.state = npcInfo.getState();
        this.wave = npcInfo.getWave();
    }

    public WorldAllianceBossNpc() {

    }

    @Override
    protected WorldEntity copyTo() {
        WorldAllianceBossNpc copy = new WorldAllianceBossNpc();
        copy.copyFrom(this);
        return copy;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldAllianceBossNpc source = (WorldAllianceBossNpc) entity;

        this.id = source.id;
        this.globalStateId = source.globalStateId;
        this.allianceId = source.allianceId;
        this.gid = source.gid;
        this.level = source.level;
        this.nodeId = source.nodeId;
        this.fightCount = source.fightCount;
        this.leftHp = source.leftHp;
        this.createTime = source.createTime;
        this.initTime = source.initTime;
        this.state = source.state;
        this.wave = source.wave;

    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public ViewAllianceNPC toView() {
        ViewAllianceNPC view = new ViewAllianceNPC();
        WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
        view.fromX = MapNode.idToX(nodeId);
        view.fromY = MapNode.idToY(nodeId);
        view.gid = gid;
        view.hp = (int) (leftHp * conf.getHp());
        view.level = level;
        view.totalHp = conf.getHp();
        return view;
    }

    public long getGlobalStateId() {
        return globalStateId;
    }

    public void setGlobalStateId(long globalStateId) {
        this.globalStateId = globalStateId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public double getLeftHp() {
        return leftHp;
    }

    public void setLeftHp(double leftHp) {
        this.leftHp = leftHp;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getInitTime() {
        return initTime;
    }

    public void setInitTime(long initTime) {
        this.initTime = initTime;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public int getWave() {
        return wave;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

}
