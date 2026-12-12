package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingMailType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingMail;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_group_purchasing")
public class GroupPurchasingMail extends MailBasic {

    private static final long serialVersionUID = 1;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.GroupPurchasing);
    }

    public static transient String EntryTableName = "mail_group_purchasing";

    private GroupPurchasingMailType noticeType = GroupPurchasingMailType.PersonalRank;
    private long activityId;
    private int rankIndex;
    private int score;
    private String titleText;
    private String contentText;
    private int buffGid;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.noticeType = IdEnum.get(GroupPurchasingMailType.class, rs.getInt("notice_type"));
        this.rankIndex = rs.getInt("rank_index");
        this.score = rs.getInt("score");
        this.titleText = rs.getString("title_text");
        this.contentText = rs.getString("content_text");
        this.buffGid = rs.getInt("buff_gid");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content",
                "reward", "activity_id", "notice_type", "rank_index", "score", "title_text", "content_text", "buff_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.activityId,
                this.noticeType.id(), this.rankIndex, this.score, this.titleText, this.contentText, this.buffGid };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewGroupPurchasingMail ext = new ViewGroupPurchasingMail();
        ext.type = this.noticeType.id();
        if (this.noticeType == GroupPurchasingMailType.PersonalRank 
                || this.noticeType == GroupPurchasingMailType.AllianceRank 
                || this.noticeType == GroupPurchasingMailType.ServerRank 
                || this.noticeType == GroupPurchasingMailType.LotteryReward) {
            ext.rank = this.rankIndex;
        }
        if (this.noticeType == GroupPurchasingMailType.PersonalScore) {
            ext.score = this.score;
        }
        if (this.noticeType == GroupPurchasingMailType.AllianceBuff || this.noticeType == GroupPurchasingMailType.ServerBuff) {
            ext.buffGid = this.buffGid;
        }
        ext.title = this.titleText;
        ext.content = this.contentText;
        return ext;
    }

    public GroupPurchasingMailType getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(GroupPurchasingMailType noticeType) {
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

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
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

    public int getBuffGid() {
        return buffGid;
    }

    public void setBuffGid(int buffGid) {
        this.buffGid = buffGid;
    }

}
