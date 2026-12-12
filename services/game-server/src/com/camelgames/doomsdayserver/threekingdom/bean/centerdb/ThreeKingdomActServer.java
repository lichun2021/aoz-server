package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "three_king_act_server_")
public class ThreeKingdomActServer extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_act_server";

    private long id;
    private long actId;
    private int serverId;
    private long initTime;
    private long previewMailTime;
    private long previewStartMailTime;
    private long groupResultMailTime; // 小组赛赛程邮件时间
    private long settleMailTime; // 积分赛第3次赛程邮件,也是结算邮件时间
    private long sendOtherRwdTime;//自动探宝结算时间


    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.serverId = rs.getInt("server_id");
        this.initTime = rs.getLong("init_time");
        this.previewMailTime = rs.getLong("pre_mt");
        this.previewStartMailTime = rs.getLong("pre_st_mt");
        this.groupResultMailTime = rs.getLong("gr_mt");
        this.settleMailTime = rs.getLong("stl_mt");
        this.sendOtherRwdTime = rs.getLong("sor_mt");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "act_id", "server_id", "init_time", "pre_mt", "pre_st_mt", "gr_mt","stl_mt","sor_mt"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, actId, serverId, initTime, previewMailTime, previewStartMailTime, groupResultMailTime,  settleMailTime, sendOtherRwdTime};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[]{"act_id"};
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
        return new long[]{this.actId};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getInitTime() {
        return initTime;
    }

    public void setInitTime(long initTime) {
        this.initTime = initTime;
    }

    public long getPreviewMailTime() {
        return previewMailTime;
    }

    public void setPreviewMailTime(long previewMailTime) {
        this.previewMailTime = previewMailTime;
    }

    public long getGroupResultMailTime() {
        return groupResultMailTime;
    }

    public void setGroupResultMailTime(long groupResultMailTime) {
        this.groupResultMailTime = groupResultMailTime;
    }

    public long getPreviewStartMailTime() {
        return previewStartMailTime;
    }

    public void setPreviewStartMailTime(long previewStartMailTime) {
        this.previewStartMailTime = previewStartMailTime;
    }

    public long getSettleMailTime() {
        return settleMailTime;
    }

    public void setSettleMailTime(long settleMailTime) {
        this.settleMailTime = settleMailTime;
    }

    public long getSendOtherRwdTime() {
        return sendOtherRwdTime;
    }

    public void setSendOtherRwdTime(long sendOtherRwdTime) {
        this.sendOtherRwdTime = sendOtherRwdTime;
    }
}
