package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_s_c")
public class CrossServerConfig extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_server_config";

    public static final long DefaultServerId = 1L;

    private int id;
    private String extranetIp;
    private int extranetTcpPort;
    private int extranetHttpPort;
    private String intranetIp;
    private int intranetPort;
    private int status;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.extranetIp = rs.getString("extranet_ip");
        this.extranetTcpPort = rs.getInt("extranet_tcp_port");
        this.extranetHttpPort = rs.getInt("extranet_http_port");
        this.intranetIp = rs.getString("intranet_ip");
        this.intranetPort = rs.getInt("intranet_port");
        this.status = rs.getInt("status");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "extranet_ip", "extranet_tcp_port", "extranet_http_port", "intranet_ip", "intranet_port", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.extranetIp, this.extranetTcpPort, this.extranetHttpPort, this.intranetIp, this.intranetPort, this.status };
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
    public void setEntryObjectId(long id) {
        this.id = (int) id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getId() {
        return id;
    }

    public String getExtranetIp() {
        return extranetIp;
    }

    public int getExtranetTcpPort() {
        return extranetTcpPort;
    }

    public int getExtranetHttpPort() {
        return extranetHttpPort;
    }

    public String getIntranetIp() {
        return intranetIp;
    }

    public int getIntranetPort() {
        return intranetPort;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setExtranetIp(String extranetIp) {
        this.extranetIp = extranetIp;
    }

    public void setExtranetTcpPort(int extranetTcpPort) {
        this.extranetTcpPort = extranetTcpPort;
    }

    public void setExtranetHttpPort(int extranetHttpPort) {
        this.extranetHttpPort = extranetHttpPort;
    }

    public void setIntranetIp(String intranetIp) {
        this.intranetIp = intranetIp;
    }

    public void setIntranetPort(int intranetPort) {
        this.intranetPort = intranetPort;
    }

    public int getCrossServerId() {
        return (int) this.id;
    }

    public boolean isRunning() {
        // public static final int STATUS_OK = 1; // 正常
        return status == 1;
    }

    public String getHttpUrl() {
        return intranetIp + ":" + extranetHttpPort;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}