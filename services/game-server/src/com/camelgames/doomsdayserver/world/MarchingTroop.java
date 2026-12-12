package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class MarchingTroop extends WorldEntity {
    long userId;
    long from;
    long to;
    long endMarchTime;
    int marchTime;
    MarchType marchType;
    List<Integer> formationData = new ArrayList<Integer>();
    int power;
    boolean isWithdrawing = false;
    List<Double> blacklandIntersectPoints;
    long npcId;
    long lastSpeedUpTime;
    int speedUpCount;
    boolean udpateForSpeedUp = false;//这个在wao里面似乎是没有放到copyFrom, 似乎是有深意
    List<Integer> pathNodes;
    boolean fightAllianceBoss; //是否是玩家针对allianceBoss的行军，包括进攻联盟boss，以及在联盟boss期间防守联盟旗帜

    Integer fighterAdvanceLevel = -1; // 带的飞行单位的等级，-1是未带飞行单位

    Integer fighterSkinGid = -1; // 飞行单位皮肤

    @Override
    protected WorldEntity copyTo() {
        MarchingTroop obj = new MarchingTroop();
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        MarchingTroop troop = (MarchingTroop) entity;
        this.from = troop.from;
        this.id = troop.id;
        this.to = troop.to;
        this.marchTime = troop.marchTime;
        this.endMarchTime = troop.endMarchTime;
        this.userId = troop.userId;
        this.marchType = troop.marchType;
        this.formationData = new ArrayList<Integer>(troop.formationData);
        this.power = troop.power;
        this.isWithdrawing = troop.isWithdrawing;
        this.blacklandIntersectPoints = troop.blacklandIntersectPoints;
        this.npcId = troop.npcId;
        this.lastSpeedUpTime = troop.lastSpeedUpTime;
        this.speedUpCount = troop.speedUpCount;
        this.pathNodes = troop.pathNodes;
        this.fightAllianceBoss = troop.fightAllianceBoss;
        //        this.udpateForSpeedUp = troop.udpateForSpeedUp;
        this.fighterAdvanceLevel = troop.fighterAdvanceLevel;
        this.fighterSkinGid = troop.fighterSkinGid;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getFrom() {
        return from;
    }

    public void setFrom(long from) {
        needSync();
        this.from = from;
    }

    public long getTo() {
        return to;
    }

    public void setTo(long to) {
        needSync();
        this.to = to;
    }

    public int getMarchTime() {
        return marchTime;
    }

    public void setMarchTime(int marchTime) {
        needSync();
        this.marchTime = marchTime;
    }

    public long getEndMarchTime() {
        return endMarchTime;
    }

    public void setEndMarchTime(long endMarchTime) {
        needSync();
        this.endMarchTime = endMarchTime;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public MarchType getMarchType() {
        return marchType;
    }

    public void setMarchType(MarchType marchType) {
        needSync();
        this.marchType = marchType;
    }

    @Override
    public void update() {
        super.update();
    }

    @Override
    public void delete() {
        super.delete();
    }

    public List<Integer> getFormationData() {
        return Collections.unmodifiableList(formationData);
    }

    public void setFormationData(List<Integer> formationData) {
        this.formationData = formationData;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public boolean isWithdrawing() {
        return isWithdrawing;
    }

    public void setWithdrawing(boolean isWithdrawing) {
        this.isWithdrawing = isWithdrawing;
    }

    public List<Double> getBlacklandIntersectPoints() {
        return blacklandIntersectPoints;
    }

    public void genBlacklandIntersection() {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(from);
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(to);
        Segment segment = MapNode.getSegment(fromNode, toNode);
        List<double[]> intersectPoints = segment.getIntersectPoints(WorldMapManager.instance.getBlacklandRect());
        if (intersectPoints.isEmpty()) {
            blacklandIntersectPoints = null;
        } else {
            blacklandIntersectPoints = new ArrayList<Double>();
            // 调整交点的顺序和From,To的一致，客户端需求
            if (intersectPoints.size() == 2) {
                double[] fromIntersection = intersectPoints.get(0);
                double[] toIntersection = intersectPoints.get(1);
                if (fromNode.x() == toNode.x()) {
                    if (fromNode.y() < toNode.y()) {
                        if (fromIntersection[1] > toIntersection[1]) {
                            Collections.reverse(intersectPoints);
                        }
                    } else {
                        if (fromIntersection[1] < toIntersection[1]) {
                            Collections.reverse(intersectPoints);
                        }
                    }
                } else {
                    if (fromNode.x() < toNode.x()) {
                        if (fromIntersection[0] > toIntersection[0]) {
                            Collections.reverse(intersectPoints);
                        }
                    } else {
                        if (fromIntersection[0] < toIntersection[0]) {
                            Collections.reverse(intersectPoints);
                        }
                    }
                }
            }
            for (double[] point : intersectPoints) {
                blacklandIntersectPoints.add(point[0]);
                blacklandIntersectPoints.add(point[1]);
            }
        }
    }

    public boolean isFromEqualTo() {
        return from == to;
    }

    public long getNpcId() {
        return npcId;
    }

    public void setNpcId(long npcId) {
        this.npcId = npcId;
    }

    public boolean isAllianceBossStay() {
        // 如果marchingType是allianceNpc 同时 marchingTroop已经到了目的地,那么就是stay了
        long now = Time.nowLong();
        return marchType == MarchType.allianceNpc && now >= endMarchTime && npcId > 0;
    }

    public long getLastSpeedUpTime() {
        return lastSpeedUpTime;
    }

    public void setLastSpeedUpTime(long lastSpeedUpTime) {
        this.lastSpeedUpTime = lastSpeedUpTime;
    }

    public int getSpeedUpCount() {
        return speedUpCount;
    }

    public void setSpeedUpCount(int speedUpCount) {
        this.speedUpCount = speedUpCount;
    }

    private int getSpeedUpInterval() {
        return (int) (Math.min(1, 0.05 * Math.pow(2, speedUpCount)) * 1000);
    }

    public boolean canSpeedUp() {
        if (lastSpeedUpTime == 0) {
            return true;
        } else {
            return Time.nowLong() - lastSpeedUpTime > getSpeedUpInterval();
        }
    }

    public void addSpeedUpCount() {
        lastSpeedUpTime = Time.nowLong();
        speedUpCount++;
        udpateForSpeedUp = true;
    }

    public boolean isUpdateForSpeedUp() {
        return udpateForSpeedUp;
    }

    public List<Integer> getPathNodes() {
        return pathNodes;
    }

    public void setPathNodes(List<Integer> pathNodes) {
        if (pathNodes == null) {
            this.pathNodes = Collections.unmodifiableList(new ArrayList<Integer>());
        } else {
            this.pathNodes = Collections.unmodifiableList(new ArrayList<Integer>(pathNodes));
        }
    }

    public boolean isFightAllianceBoss() {
        return fightAllianceBoss;
    }

    public void setFightAllianceBoss(boolean fightAllianceBoss) {
        this.fightAllianceBoss = fightAllianceBoss;
    }

    public Integer getFighterAdvanceLevel() {
        return fighterAdvanceLevel;
    }

    public void setFighterAdvanceLevel(Integer fighterAdvanceLevel) {
        this.fighterAdvanceLevel = fighterAdvanceLevel;
    }

    public Integer getFighterSkinGid() {
        return fighterSkinGid;
    }

    public void setFighterSkinGid(Integer fighterSkinGid) {
        this.fighterSkinGid = fighterSkinGid;
    }
}
