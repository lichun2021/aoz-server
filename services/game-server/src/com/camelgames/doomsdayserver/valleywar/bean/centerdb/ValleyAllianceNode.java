package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.valleywar.view.ViewValleyAllianceNode;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 联盟节点
 */
@CacheAnnotation(prefix = "valley_alliance_node")
public class ValleyAllianceNode extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974641456762962887L;

    public static final String EntryTableName = "valley_alliance_node";

    private long id;
    private long allianceId;
    private long actId;// 索引,活动Id
    private int nodeId;
	private int score;
	private int randomNodeId;
    
	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.actId = rs.getLong("act_id");
        this.nodeId = rs.getInt("node_id");
        this.score = rs.getInt("score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id",  "alliance_id", "act_id", "node_id", "score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id,  this.allianceId, this.actId, this.nodeId, this.score};
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }


    public long getAllianceId() {
        return allianceId;
    }


    public ValleyAllianceNode setId(long id) {
        this.id = id;
        return this;
    }

    public ValleyAllianceNode setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }



    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }
    
    public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}
	
	public ViewValleyAllianceNode toView() {
		ViewValleyAllianceNode view = new ViewValleyAllianceNode();
		view.nodeId = this.nodeId;
		view.score = this.score;
		return view;
	}

	public int getRandomNodeId() {
		return randomNodeId;
	}

	public void setRandomNodeId(int randomNodeId) {
		this.randomNodeId = randomNodeId;
	}
}