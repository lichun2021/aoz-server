package com.camelgames.doomsdayserver.bean.oplog;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "operate_repeat_chat_log_")
public class OperateRepeatChatLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "operate_repeat_chat_log";

    private long id;
    private String md5;
    private String defText = "";
    private long userId;
    private int dateId;
    private int createTime = Time.nowInt();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.md5 = rs.getString("md5");
        try {
            this.defText = URLDecoder.decode(rs.getString("def_text"), "utf-8");
        } catch (Exception e) {
        }
        this.userId = rs.getLong("user_id");
        this.dateId = rs.getInt("date_id");
        this.createTime = rs.getInt("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "md5", "def_text", "user_id", "date_id", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String defTextStr = "";
        try {
            defTextStr = URLEncoder.encode(this.defText, "utf8");
        } catch (Exception e) {

        }
        return new Object[] { id, md5, defTextStr, this.userId, this.dateId, this.createTime };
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
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public String getMd5() {
        return md5;
    }

    public String getDefText() {
        return defText;
    }

    public long getUserId() {
        return userId;
    }

    public int getDateId() {
        return dateId;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public void setDefText(String defText) {
        this.defText = defText;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

}
