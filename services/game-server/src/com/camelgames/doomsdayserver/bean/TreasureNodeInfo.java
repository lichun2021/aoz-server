package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.FarmPointConf.FarmPointLevelConf;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "treasure_ni")
public class TreasureNodeInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 7296295084705805108L;

    public static final transient String EntryTableName = "treasure_node";

    private long id;
    private long allianceId;
    private int gid;
    private int level;
    private long nodeId;
    private long summonUser;
    private int summonTime = Time.nowInt();
    private int farmedResource;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.nodeId = rs.getLong("node_id");
        this.summonUser = rs.getLong("summon_user");
        this.summonTime = rs.getInt("summon_time");
        this.farmedResource = rs.getInt("farmed_resource");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "gid", "level", "node_id", "summon_user", "summon_time", "farmed_resource" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.gid, this.level, this.nodeId, this.summonUser, this.summonTime, this.farmedResource };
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
        return new String[] { "node_id" };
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
        return new long[] { this.nodeId };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public long getNodeId() {
        return nodeId;
    }

    public long getSummonUser() {
        return summonUser;
    }

    public int getSummonTime() {
        return summonTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public void setSummonUser(long summonUser) {
        this.summonUser = summonUser;
    }

    public void setSummonTime(int summonTime) {
        this.summonTime = summonTime;
    }

    public int getFarmedResource() {
        return farmedResource;
    }

    public void setFarmedResource(int farmedResource) {
        this.farmedResource = farmedResource;
    }

    public int getLeftResource() {
        FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(this.gid, this.level);
        return conf.getStock() - farmedResource;
    }

    public int getResourceType() {
        return GlobalType.getResourceTypeByNodeType(GlobalType.get(this.gid)).getId();
    }

    public int farmResource(int farm) {
        int leftResource = getLeftResource();
        farm = Math.min(leftResource, farm);
        setLeftResource(leftResource - farm);
        return farm;
    }

    public void setLeftResource(int leftResource) {
        if (leftResource < 0) {
            throw RPCExceptions.unknow();
        }
        FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(this.gid, this.level);
        farmedResource = conf.getStock() - leftResource;
    }

}
