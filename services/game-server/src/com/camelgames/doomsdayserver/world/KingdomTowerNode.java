package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class KingdomTowerNode extends MapNode {
    boolean shielded = true;

    public KingdomTowerNode(long nodeId) {
        super(nodeId, GlobalType.mapKingdomTower.id());
    }

    public boolean hasProtect() {
        return shielded;
    }

    public void setProtect(boolean shielded) {
        this.shielded = shielded;
    }

    @Override
    protected WorldEntity copyTo() {
        KingdomTowerNode obj = new KingdomTowerNode(id);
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
        KingdomTowerNode nodeA = (KingdomTowerNode) a;
        KingdomTowerNode nodeB = (KingdomTowerNode) b;
        nodeA.shielded = nodeB.shielded;
    }
}
