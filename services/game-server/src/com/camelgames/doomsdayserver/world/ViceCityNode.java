package com.camelgames.doomsdayserver.world;


public class ViceCityNode extends MapNode {
    boolean shielded = true;

//    public ViceCityNode(long nodeId) {
//        super(nodeId, 111111);
//    }
    public ViceCityNode(long nodeId, int gid) {
        super(nodeId, gid);
    }

    public boolean hasProtect() {
        return shielded;
    }

    public void setProtect(boolean shielded) {
        this.shielded = shielded;
    }

    @Override
    protected WorldEntity copyTo() {
        ViceCityNode obj = new ViceCityNode(id,gid);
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
        ViceCityNode nodeA = (ViceCityNode) a;
        ViceCityNode nodeB = (ViceCityNode) b;
        nodeA.shielded = nodeB.shielded;
    }
}
