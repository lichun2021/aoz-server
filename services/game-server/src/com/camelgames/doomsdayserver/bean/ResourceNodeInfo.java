package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.FarmPointConf.FarmPointLevelConf;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "res_i")
public class ResourceNodeInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 3971288553859601087L;
    long id;
    long nodeId;
    int farmedResource;
    int resourceLevel;
    int nodeGid;
    long nextRefreshTime;
    int recoverTime;
    long createTime;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        nodeId = rs.getLong("node_id");
        farmedResource = rs.getInt("farmed_resource");
        resourceLevel = rs.getInt("level");
        nodeGid = rs.getInt("gid");
        nextRefreshTime = rs.getLong("refresh_time");
        recoverTime = rs.getInt("recover_time");
        createTime = rs.getLong("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "node_id", "farmed_resource", "level", "gid", "refresh_time", "recover_time", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, nodeId, farmedResource, resourceLevel, nodeGid, nextRefreshTime, recoverTime, createTime };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    public long getId() {
        return id;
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
    public String getEntryTableName() {
        return "resource_node";
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { nodeId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getFarmedResource() {
        return farmedResource;
    }

    public void setFarmedResource(int farmedResource) {
        this.farmedResource = farmedResource;
    }

    public int getResourceLevel() {
        return resourceLevel;
    }

    public void setResourceLevel(int resourceLevel) {
        this.resourceLevel = resourceLevel;
    }

    public int getResourceType() {
        return GlobalType.getResourceTypeByNodeType(GlobalType.get(nodeGid)).getId();
    }

    public int getLeftResource() {
        FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(this.getNodeGid(), this.resourceLevel);
        return conf.getStock() - farmedResource;
    }

    public void setLeftResource(int leftResource) {
        if (leftResource < 0) {
            throw RPCExceptions.unknow();
        }
        FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(this.getNodeGid(), this.resourceLevel);
        farmedResource = conf.getStock() - leftResource;
    }

    public int getNodeGid() {
        return nodeGid;
    }

    public void setNodeGid(int nodeGid) {
        this.nodeGid = nodeGid;
    }

    public long getNextRefreshTime() {
        return nextRefreshTime;
    }

    public void setNextRefreshTime(long nextRefreshTime) {
        this.nextRefreshTime = nextRefreshTime;
    }

    public int getRecoverTime() {
        return recoverTime;
    }

    public void setRecoverTime(int recoverTime) {
        this.recoverTime = recoverTime;
    }

    public boolean isRecovering() {
        return recoverTime != 0;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public int farmResource(int farm) {
        int leftResource = getLeftResource();
        farm = Math.min(leftResource, farm);
        setLeftResource(leftResource - farm);
        return farm;
    }

    public boolean needClear() {
        return Time.nowInt() - createTime / 1000 > GlobalConf.instance.getResourceNodeLifeTime();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}