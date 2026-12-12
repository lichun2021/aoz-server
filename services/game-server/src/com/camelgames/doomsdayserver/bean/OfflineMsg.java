package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "off_m_")
public class OfflineMsg extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "offline_msg";
    public static final int DefaultAndroidPushId = 1;

    private long id;
    private long userId;
    private long noticeId;
    private String title1;
    private String title2;
    private String title3;
    private String title4;
    private String content1;
    private String content2;
    private String content3;
    private String content4;
    private boolean send;
    private long createTime = Time.nowLong();

    transient Object[] oldColumnValue;

    public OfflineMsg() {
    };

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.noticeId = rs.getLong("notice_id");
        this.title1 = rs.getString("t1");
        this.title2 = rs.getString("t2");
        this.title3 = rs.getString("t3");
        this.title4 = rs.getString("t4");
        this.content1 = rs.getString("c1");
        this.content2 = rs.getString("c2");
        this.content3 = rs.getString("c3");
        this.content4 = rs.getString("c4");
        this.send = rs.getBoolean("send");
        this.createTime = rs.getLong("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "notice_id", "t1", "t2", "t3", "t4", "c1", "c2", "c3", "c4", "send", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.noticeId, this.title1, this.title2, this.title3, this.title4, this.content1, this.content2, this.content3, this.content4, this.send,
                this.createTime };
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
    public String[] getIncrementColunmNames() {
        return null;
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

    public long getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(long noticeId) {
        this.noticeId = noticeId;
    }

    public String getTitle1() {
        return title1;
    }

    public void setTitle1(String title1) {
        this.title1 = title1;
    }

    public String getTitle2() {
        return title2;
    }

    public void setTitle2(String title2) {
        this.title2 = title2;
    }

    public String getTitle3() {
        return title3;
    }

    public void setTitle3(String title3) {
        this.title3 = title3;
    }

    public String getTitle4() {
        return title4;
    }

    public void setTitle4(String title4) {
        this.title4 = title4;
    }

    public String getContent1() {
        return content1;
    }

    public void setContent1(String content1) {
        this.content1 = content1;
    }

    public String getContent2() {
        return content2;
    }

    public void setContent2(String content2) {
        this.content2 = content2;
    }

    public String getContent3() {
        return content3;
    }

    public void setContent3(String content3) {
        this.content3 = content3;
    }

    public String getContent4() {
        return content4;
    }

    public void setContent4(String content4) {
        this.content4 = content4;
    }

    public boolean isSend() {
        return send;
    }

    public void setSend(boolean send) {
        this.send = send;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public Object[] getTitle() {
        List<String> titles = Lists.newArrayList(this.title1, this.title2, this.title3, this.title4);

        List<String> strs = Lists.newArrayList();
        for (String title : titles) {
            if (!StringUtil.isNullOrTrimEmpty(title))
                strs.add(title);
        }

        return strs.toArray();
    }

    public Object[] getContent() {
        List<String> titles = Lists.newArrayList(this.content1, this.content2, this.content3, this.content4);

        List<String> strs = Lists.newArrayList();
        for (String title : titles) {
            if (!StringUtil.isNullOrTrimEmpty(title))
                strs.add(title);
        }

        return strs.toArray();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
