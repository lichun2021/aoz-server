package com.camelgames.doomsdayserver.bean.trans;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "topic_c_t", timeout = 3600)
public class TopicCommentText extends TransBasic {

    private static final long serialVersionUID = -1365494393629896471L;
    public static final String EntryTableName = "topic_comment_text";
    protected long userId;
    protected long atUserId;

    protected int dateId;
    protected long topicId;
    protected int gif;
    protected int emojiGid;

    static String[] columns;
    static {
        List<String> colList = new ArrayList<String>();
        colList.add("id");
        colList.add("user_id");
        colList.add("send_time");
        colList.add("default_lan");
        colList.add("at_user_id");
        colList.add("date_id");
        colList.add("topic_id");
        colList.add("gif");
        colList.add("emoji");

        for (GameLanguage lan : GameLanguage.values()) {
            colList.add(lan.toString());
        }
        columns = colList.toArray(new String[0]);
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.userId = rs.getLong("user_id");
        this.atUserId = rs.getLong("at_user_id");
        this.dateId = rs.getInt("date_id");
        this.topicId = rs.getLong("topic_id");
        this.gif = rs.getInt("gif");
        this.emojiGid = rs.getInt("emoji");

    }

    @Override
    public String[] getEntryColunms() {
        return columns;
    }

    @Override
    public Object[] getEntryColunmValues() {
        List<Object> values = new ArrayList<Object>();
        values.add(id);
        values.add(userId);
        values.add(sendTime);
        values.add(defaultLan == null ? 0 : defaultLan.id());
        values.add(this.atUserId);

        values.add(this.dateId);
        values.add(topicId);
        values.add(this.gif);
        values.add(emojiGid);

        addTexts(values);
        return values.toArray(new Object[0]);
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getAtUserId() {
        return atUserId;
    }

    public void setAtUserId(long atUserId) {
        this.atUserId = atUserId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public int getDateId() {
        return dateId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public long getTopicId() {
        return topicId;
    }

    public void setTopicId(long topicId) {
        this.topicId = topicId;
    }

    public int getGif() {
        return gif;
    }

    public void setGif(int gif) {
        this.gif = gif;
    }

    public int getEmojiGid() {
        return emojiGid;
    }

    public void setEmojiGid(int emojiGid) {
        this.emojiGid = emojiGid;
    }

}
