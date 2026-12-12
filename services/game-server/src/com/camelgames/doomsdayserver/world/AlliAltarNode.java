package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class AlliAltarNode extends MapNode {

    int rankIndex; // 排行榜的位置数据

    public AlliAltarNode(long nodeId, int rankIndex) {
        super(nodeId, GlobalType.mapAlliAltar.id());
        this.rankIndex = rankIndex;
    }

    @Override
    protected WorldEntity copyTo() {
        AlliAltarNode obj = new AlliAltarNode(id, rankIndex);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        copy(this, (MapNode) entity);
    }

    @Override
    protected void copy(MapNode a, MapNode b) {
        super.copy(a, b);
        AlliAltarNode nodeA = (AlliAltarNode) a;
        AlliAltarNode nodeB = (AlliAltarNode) b;
        nodeA.rankIndex = nodeB.rankIndex;
    }

    public int getRankIndex() {
        return rankIndex;
    }

}
