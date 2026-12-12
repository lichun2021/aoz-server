package com.camelgames.doomsdayserver.bean.goldfarmer;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "GoldFarmerLocate_")
public class GoldFarmerLocate extends GoldFarmer {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "gold_farmer_locate";

    private int moveType;
    private long fromNode;
    private long toNode;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.moveType = rs.getInt("move_type");
        this.fromNode = rs.getLong("from_node");
        this.toNode = rs.getLong("to_node");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "move_type", "from_node", "to_node" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.moveType, this.fromNode, this.toNode };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getMoveType() {
        return moveType;
    }

    public long getFromNode() {
        return fromNode;
    }

    public long getToNode() {
        return toNode;
    }

    public void setMoveType(int moveType) {
        this.moveType = moveType;
    }

    public void setFromNode(long fromNode) {
        this.fromNode = fromNode;
    }

    public void setToNode(long toNode) {
        this.toNode = toNode;
    }

}