package com.camelgames.doomsdayserver.googlecloudtranslate.bean;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

public class CamelCloudTranslateLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "camel_cloud_translate_log";

    private long id;
    private String md5;
    private int defLan;
    private String defText = "";
    private int tranLan;
    private String tranText = "";
    private long userId;
    private int serverId;
    private int dateId;
    private long chatType;
    private long chatId;
    private int createTime = Time.nowInt();
    private int apiType;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.md5 = rs.getString("md5");
        this.defLan = rs.getInt("def_lan");
        try {
            this.defText = URLDecoder.decode(rs.getString("def_text"), "utf-8");
        } catch (Exception e) {
        }
        this.tranLan = rs.getInt("tran_lan");
        try {
            this.tranText = URLDecoder.decode(rs.getString("tran_text"), "utf-8");
        } catch (Exception e) {

        }
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.dateId = rs.getInt("date_id");
        this.chatType = rs.getLong("chat_type");
        this.chatId = rs.getLong("chat_id");
        this.createTime = rs.getInt("create_time");
        this.apiType = rs.getInt("api_type");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "md5", "def_lan", "def_text", "tran_lan", "tran_text", "user_id", "server_id", "date_id", "chat_type", "chat_id", "create_time", "api_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String defTextStr = "";
        try {
            defTextStr = URLEncoder.encode(this.defText, "utf8");
        } catch (Exception e) {

        }
        String tranTextStr = "";
        try {
            tranTextStr = URLEncoder.encode(this.tranText, "utf8");
        } catch (Exception e) {

        }
        return new Object[] { id, md5, this.defLan, defTextStr, this.tranLan, tranTextStr, this.userId, this.serverId, this.dateId, this.chatType, this.chatId, this.createTime, this.apiType };
    }

    @Override
    public Object[] getOldColumnValue() {
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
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
        return new long[] { id };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public int getDefLan() {
        return defLan;
    }

    public void setDefLan(int defLan) {
        this.defLan = defLan;
    }

    public String getDefText() {
        return defText;
    }

    public void setDefText(String defText) {
        this.defText = defText;
    }

    public int getTranLan() {
        return tranLan;
    }

    public void setTranLan(int tranLan) {
        this.tranLan = tranLan;
    }

    public String getTranText() {
        return tranText;
    }

    public void setTranText(String tranText) {
        this.tranText = tranText;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getDateId() {
        return dateId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public long getChatType() {
        return chatType;
    }

    public void setChatType(long chatType) {
        this.chatType = chatType;
    }

    public long getChatId() {
        return chatId;
    }

    public void setChatId(long chatId) {
        this.chatId = chatId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public int getApiType() {
        return apiType;
    }

    public void setApiType(int apiType) {
        this.apiType = apiType;
    }

}
