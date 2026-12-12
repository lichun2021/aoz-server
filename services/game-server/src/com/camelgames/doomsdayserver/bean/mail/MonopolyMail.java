package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.MonopolyMailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMonopolyMail;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "mail_monopoly")
public class MonopolyMail extends MailBasic {
    private static final long serialVersionUID = 1;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.MonopolyActivity);
    }

    public static transient String EntryTableName = "mail_monopoly";

    private MonopolyMailType noticeType = MonopolyMailType.Settle;

    private long activityId;
    private String titleText;
    private String contentText;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.noticeType = IdEnum.get(MonopolyMailType.class, rs.getInt("notice_type"));
        this.titleText = rs.getString("title_text");
        this.contentText = rs.getString("content_text");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content",
                "reward", "activity_id", "notice_type", "title_text", "content_text" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.activityId,
                this.noticeType.id(), this.titleText, this.contentText };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMonopolyMail ext = new ViewMonopolyMail();
        ext.type = this.noticeType.id();
        ext.title = this.titleText;
        ext.content = this.contentText;
        return ext;
    }

    public MonopolyMailType getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(MonopolyMailType noticeType) {
        this.noticeType = noticeType;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public String getTitleText() {
        return titleText;
    }

    public void setTitleText(String titleText) {
        this.titleText = titleText;
    }

    public String getContentText() {
        return contentText;
    }

    public void setContentText(String contentText) {
        this.contentText = contentText;
    }
}
