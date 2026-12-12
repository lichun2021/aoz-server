package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BuildActivityMailType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingMail;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "mail_build_activity_")
public class BuildActivityMail extends MailBasic{
    private static final long serialVersionUID = 1;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.BuildActivity);
    }

    public static transient String EntryTableName = "mail_build_activity";

    private BuildActivityMailType noticeType = BuildActivityMailType.PersonalRank;
    private long activityId;
    private int rankIndex;
    private String titleText;
    private String contentText;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.noticeType = IdEnum.get(BuildActivityMailType.class, rs.getInt("notice_type"));
        this.rankIndex = rs.getInt("rank_index");
        this.titleText = rs.getString("title_text");
        this.contentText = rs.getString("content_text");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content",
                "reward", "activity_id", "notice_type", "rank_index", "title_text", "content_text" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.activityId,
                this.noticeType.id(), this.rankIndex, this.titleText, this.contentText };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewGroupPurchasingMail ext = new ViewGroupPurchasingMail();
        ext.type = this.noticeType.id();
        if (this.noticeType == BuildActivityMailType.PersonalRank) {
            ext.rank = this.rankIndex;
        }
        ext.title = this.titleText;
        ext.content = this.contentText;
        LoggerService.debug("Build activity mail {} {} {}", ext.type, ext.title, ext.content);
        return ext;
    }

    public BuildActivityMailType getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(BuildActivityMailType noticeType) {
        this.noticeType = noticeType;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRankIndex() {
        return rankIndex;
    }

    public void setRankIndex(int rankIndex) {
        this.rankIndex = rankIndex;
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
