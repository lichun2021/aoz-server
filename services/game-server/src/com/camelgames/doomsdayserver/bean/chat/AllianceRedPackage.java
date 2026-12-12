package com.camelgames.doomsdayserver.bean.chat;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "a_red_p")
public class AllianceRedPackage extends EntryObject implements SqlObject {
    long id;
    long userId;
    long allianceId;
    long finishTime;
    long chatId;
    List<Long> data;
    String message;
    boolean invalid;
    protected transient Object[] oldColumnValue;

    private static final long serialVersionUID = -8404257369271487637L;

    public static String EntryTableName = "red_package";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        finishTime = rs.getLong("finish_time");
        allianceId = rs.getLong("alliance_id");
        try {
            message = URLDecoder.decode(rs.getString("message"), "utf8");
        } catch (Exception e) {
            message = rs.getString("message");
        }
        chatId = rs.getInt("chat_id");
        data = GameUtility.convertStringToList(rs.getString("data"), Long.class);
        invalid = rs.getBoolean("invalid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "finish_time", "alliance_id", "message", "chat_id", "data", "invalid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String decodeMessage = null;
        try {
            decodeMessage = URLEncoder.encode(message, "utf8");
        } catch (Exception e) {
            decodeMessage = message;
        }
        return new Object[] { id, userId, finishTime, allianceId, decodeMessage, chatId, GameUtility.convertListToString(data), invalid };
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
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public List<Long> getData() {
        return Collections.unmodifiableList(data);
    }

    public void setData(List<Long> data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        try {
            this.message = URLDecoder.decode(URLEncoder.encode(message, "utf8").replaceAll("%EF%B8%8F", ""), "utf8");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean hasGot(long userId) {
        for (int i = 0; i < data.size() / 3; i++) {
            if (data.get(i * 3 + 1) == userId) {
                return true;
            }
        }
        return false;
    }

    public int getTotalCount() {
        return data.size() / 3;
    }

    public int getTotalMojo() {
        int ret = 0;
        for (int i = 0; i < data.size() / 3; i++) {
            ret += data.get(i * 3);
        }
        return ret;
    }

    public int getLeftMojo() {
        int ret = 0;
        for (int i = 0; i < data.size() / 3; i++) {
            if (data.get(i * 3 + 1) == 0) {
                ret += data.get(i * 3);
            }
        }
        return ret;
    }

    public int getLeftCount() {
        int ret = 0;
        for (int i = 0; i < data.size() / 3; i++) {
            if (data.get(i * 3 + 1) == 0) {
                ret++;
            }
        }
        return ret;
    }

    public int getGotCount() {
        int ret = 0;
        for (int i = 0; i < data.size() / 3; i++) {
            if (data.get(i * 3 + 1) > 0) {
                ret++;
            }
        }
        return ret;
    }

    public boolean hasLeft() {
        for (int i = 0; i < data.size() / 3; i++) {
            if (data.get(i * 3 + 1) == 0) {
                return true;
            }
        }
        return false;
    }

    public long giveMojo(long userId) {
        if (hasGot(userId) || !hasLeft()) {
            return 0;
        }
        for (int i = 0; i < data.size() / 3; i++) {
            if (data.get(i * 3 + 1) == 0) {
                data.set(i * 3 + 1, userId);
                data.set(i * 3 + 2, (long) Time.nowInt());
                return data.get(i * 3);
            }
        }
        return 0;
    }

    public boolean isExpire() {
        return this.getFinishTime() < Time.nowInt();
    }

    public long getChatId() {
        return chatId;
    }

    public void setChatId(long chatId) {
        this.chatId = chatId;
    }

    public int getAndClearLeftMojo() {
        int ret = 0;
        for (int i = 0; i < data.size() / 3; i++) {
            if (data.get(i * 3 + 1) == 0) {
                ret += data.get(i * 3);
                data.set(i * 3 + 1, UserInfo.NO_USER);
            }
        }
        return ret;
    }

    public boolean isInvalid() {
        return invalid;
    }

    public void setInvalid(boolean invalid) {
        this.invalid = invalid;
    }
}
