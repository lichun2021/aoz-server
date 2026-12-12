package com.camelgames.doomsdayserver.nppa.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "nppa_log_")
public class NppaLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "nppa_log";

    private long id;
    private long userId;

    /**
     * 在批量模式中标识一条行为数据，取值范围1-128
     */
    private int noId;
    /**
     * 32位一个会话标识只能对应唯一的实名用户，一个实名用户可以拥有多个会话标识；同一用户单次游戏会话中，上下线动作必须使用同一会话标识上报备注：会话标识仅标识一次用户会话，生命周期仅为一次上线和与之配的一次下线，不会对生命周期之外的任何业务有任何影响
     */
    private String si = "";
    /**
     * 游戏用户行为类型 0：下线 1：上线
     */
    private long bt;
    /**
     * 行为发生时间戳，单位秒, 北京时间
     */
    private int ot;
    /**
     * 用户行为数据上报类型 0：已认证通过用户 2：游客用户
     */
    private int ct = 0;
    /**
     * 32位游客模式设备标识，由游戏运营单位生成，游客用户下必填
     */
    private String di = "";
    /**
     * 38位已通过实名认证用户的唯一标识，已认证通过用户必填
     */
    private String pi = "";

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.noId = rs.getInt("no_id");
        this.si = rs.getString("si");
        this.bt = rs.getLong("bt");
        this.ot = rs.getInt("ot");
        this.ct = rs.getInt("ct");
        this.di = rs.getString("di");
        this.pi = rs.getString("pi");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "no_id", "si", "bt", "ot", "ct", "di", "pi" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.noId, this.si, this.bt, this.ot, this.ct, this.di, this.pi };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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
        return this.id;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getNoId() {
        return noId;
    }

    public void setNoId(int noId) {
        this.noId = noId;
    }

    public String getSi() {
        return si;
    }

    public void setSi(String si) {
        this.si = si;
    }

    public long getBt() {
        return bt;
    }

    public void setBt(long bt) {
        this.bt = bt;
    }

    public int getOt() {
        return ot;
    }

    public void setOt(int ot) {
        this.ot = ot;
    }

    public int getCt() {
        return ct;
    }

    public void setCt(int ct) {
        this.ct = ct;
    }

    public String getDi() {
        return di;
    }

    public void setDi(String di) {
        this.di = di;
    }

    public String getPi() {
        return pi;
    }

    public void setPi(String pi) {
        this.pi = pi;
    }

    /**
     * 已实名用户,北京时间
     */
    public static NppaLog pi(long userId, int no, String si, int bt, int beiJingOT, String pi) {
        NppaLog l = new NppaLog();
        l.userId = userId;
        l.noId = no;
        l.si = si;
        l.bt = bt;
        l.ot = beiJingOT;
        l.ct = 0;
        l.pi = pi;
        return l;
    }

    /**
     * 未实名用户,北京时间
     */
    public static NppaLog di(long userId, int no, String si, int bt, int beiJingOT, String di) {
        NppaLog l = new NppaLog();
        l.userId = userId;
        l.noId = no;
        l.si = si;
        l.bt = bt;
        l.ot = beiJingOT;
        l.ct = 2;
        l.di = di;
        return l;
    }

    public static String toNppaStr(List<NppaLog> nppas) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"collections\":[");
        for (int i = 0; i < nppas.size(); i++) {
            NppaLog nppa = nppas.get(i);
            if (nppa.ct == 0) {
                sb.append("{\"no\":" + nppa.noId + ",\"si\":\"" + nppa.si + "\",\"bt\":" + nppa.bt + ",\"ot\":" + nppa.ot + ",\"ct\":" + nppa.ct + ",\"pi\":\"" + nppa.pi + "\"}");
            } else {
                sb.append("{\"no\":" + nppa.noId + ",\"si\":\"" + nppa.si + "\",\"bt\":" + nppa.bt + ",\"ot\":" + nppa.ot + ",\"ct\":" + nppa.ct + ",\"di\":\"" + nppa.di + "\"}");
            }
            if (i != nppas.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]}");
        return sb.toString();
    }

}
