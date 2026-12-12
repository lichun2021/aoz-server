package com.camelgames.doomsdayserver.world;

import java.util.HashMap;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class AllianceCarnivalCityNode extends AllianceMapNode {

	private int score;
	public AllianceCarnivalCityNode(long nodeId, long allianceId, int level, long buildingId, int score) {
        super(nodeId, allianceId, buildingId, GlobalType.mapAllianceCarnivalCity.getId());
        this.level = level;
        this.score = score;
    }

    @Override
    protected WorldEntity copyTo() {
        AllianceCarnivalCityNode obj = new AllianceCarnivalCityNode(id, allianceId, level, buildingId, score);
        obj.copyFrom(this);
        return obj;
    }
    
    @Override
    protected void copyFrom(WorldEntity entity) {
        copy(this, (MapNode) entity);
    }
    
    @Override
    protected void copy(MapNode a, MapNode b) {
    	a.inBattle = b.inBattle;
        a.gid = b.gid;
        a.id = b.id;
        a.battleIndex = b.battleIndex;
        if (b.troopCountMap == null) {
            a.troopCountMap = null;
        } else {
            a.troopCountMap = new HashMap<Long, Integer>(b.troopCountMap);
        }
        AllianceCarnivalCityNode nodeA = (AllianceCarnivalCityNode) a;
        if(b instanceof AllianceCarnivalCityNode) {
        	 AllianceCarnivalCityNode nodeB = (AllianceCarnivalCityNode) b;
             nodeA.allianceId = nodeB.allianceId;
             nodeA.level = nodeB.level;
             nodeA.buildingId = nodeB.buildingId;
             nodeA.burning = nodeB.burning;
             nodeA.finishBurnTime = nodeB.finishBurnTime;
             nodeA.startBurnTime = nodeB.startBurnTime;
             nodeA.startRecoverTime = nodeB.startRecoverTime;
             nodeA.rebuildCdFinishTime = nodeB.rebuildCdFinishTime;
             nodeA.hp = nodeB.hp;
             nodeA.active = nodeB.active;
             nodeA.globalStateId = nodeB.globalStateId;
             nodeA.score = nodeB.score;
        }
       
    }
    
    public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}
}
