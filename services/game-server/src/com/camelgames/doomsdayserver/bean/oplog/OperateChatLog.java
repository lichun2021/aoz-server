package com.camelgames.doomsdayserver.bean.oplog;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "operate_chat_log_")
public class OperateChatLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "operate_chat_log";

    private transient Object[] oldColumnValue;

    private long id;
    private long userId;
    private long alliId;
    private int serverId;
    private long topicId;
    private long atUserId;
    private long atAlliId;
    private int atServerId;
    private int defType = 0; //这个是云测相关的一个分类，dd暂时还没有引入 
    private int defLan = GameLanguage.en_US.id();
    private String defText = "";
    private long createTime = Time.nowLong();
    private int dateId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.alliId = rs.getLong("alli_id");
        this.serverId = rs.getInt("server_id");
        this.topicId = rs.getLong("topic_id");
        this.atUserId = rs.getLong("at_user_id");
        this.atAlliId = rs.getLong("at_alli_id");
        this.atServerId = rs.getInt("at_server_id");
        this.defType = rs.getInt("def_type");
        this.defLan = rs.getInt("def_lan");
        try {
            this.defText = URLDecoder.decode(rs.getString("def_text"), "utf-8");
        } catch (Exception e) {
        }
        this.createTime = rs.getLong("create_time");
        this.dateId = rs.getInt("date_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "alli_id", "server_id", "topic_id", "at_user_id", "at_alli_id", "at_server_id", "def_type", "def_lan", "def_text", "create_time", "date_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String text1 = "";
        try {
            text1 = URLEncoder.encode(this.defText, "utf8");
        } catch (Exception e) {

        }
        return new Object[] { this.id, this.userId, this.alliId, this.serverId, this.topicId, this.atUserId, this.atAlliId, this.atServerId, this.defType, this.defLan, text1, this.createTime,
                this.dateId };
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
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
        return new String[] { "user_id" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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
    public String[] getIncrementColunmNames() {
        return null;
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

    public long getAlliId() {
        return alliId;
    }

    public void setAlliId(long alliId) {
        this.alliId = alliId;
    }

    public long getTopicId() {
        return topicId;
    }

    public void setTopicId(long topicId) {
        this.topicId = topicId;
    }

    public long getAtUserId() {
        return atUserId;
    }

    public void setAtUserId(long atUserId) {
        this.atUserId = atUserId;
    }

    public long getAtAlliId() {
        return atAlliId;
    }

    public void setAtAlliId(long atAlliId) {
        this.atAlliId = atAlliId;
    }

    public int getDefType() {
        return defType;
    }

    public void setDefType(int defType) {
        this.defType = defType;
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

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public int getDateId() {
        return dateId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getAtServerId() {
        return atServerId;
    }

    public void setAtServerId(int atServerId) {
        this.atServerId = atServerId;
    }

}