package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class KingdomNode extends MapNode {
    boolean shielded = true;

    public KingdomNode(long nodeId) {
        super(nodeId, GlobalType.mapKingdom.id());
    }

    public boolean hasProtect() {
        return shielded;
    }

    public void setProtect(boolean shielded) {
        this.shielded = shielded;
    }

    @Override
    protected WorldEntity copyTo() {
        KingdomNode obj = new KingdomNode(id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copy(MapNode a, MapNode b) {
        super.copy(a, b);
        KingdomNode nodeA = (KingdomNode) a;
        KingdomNode nodeB = (KingdomNode) b;
        nodeA.shielded = nodeB.shielded;
    }
}
