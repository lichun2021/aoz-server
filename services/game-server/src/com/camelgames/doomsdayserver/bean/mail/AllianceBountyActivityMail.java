package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceBounty;
import com.camelgames.doomsdayserver.utils.JsonUtil;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_alliance_bounty_activity")
public class AllianceBountyActivityMail extends MailBasic {

    private static final long serialVersionUID = 9117122608402297075L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    public static transient String EntryTableName = "mail_alliance_bounty_activity";

    static {
        ValidateTypes.add(MailType.AllianceBountyPreview);
        ValidateTypes.add(MailType.AllianceBountyPersonalReward);
        ValidateTypes.add(MailType.AllianceBountyAllianceReward);
        ValidateTypes.add(MailType.AllianceBountyStarRankReward);
        ValidateTypes.add(MailType.AllianceBountyTop10Mail);
    }

    private long activityId;
    private String titleTextId;
    private String contentTextId;
    private String titleText;
    private String contentText;
    private String leftCol;
    private String rightCol;
    private int extValue;
    private Map<String, String> ranks;
    /*
    `title_text_id` varchar(100) NOT NULL DEFAULT '' COMMENT '邮件标题的配置id',
    `content_text_id` varchar(100) NOT NULL DEFAULT '' COMMENT '邮件内容的配置id',
    `ext_value` int NOT NULL DEFAULT '0' COMMENT '排名邮件中的名次，预告邮件中的人数，个人奖励邮件不使用默认为0',
    */
    
    public AllianceBountyActivityMail() {

    }

    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.titleTextId = rs.getString("title_text_id");
        this.contentTextId = rs.getString("content_text_id");
        this.titleText = rs.getString("title_text");
        this.contentText = rs.getString("content_text");
        this.leftCol = rs.getString("left_column");
        this.rightCol = rs.getString("right_column");
        this.extValue = rs.getInt("ext_value");
        this.ranks = JsonUtil.jsonStrToMap(rs.getString("ranks"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content","reward", 
                "activity_id", "title_text_id", "content_text_id", "title_text", "content_text", "left_column", "right_column", "ext_value", "ranks"
                };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, GameUtility.convertListToString(this.reward),
                activityId, titleTextId, contentTextId, titleText, contentText, leftCol, rightCol, extValue, JsonUtils.toString(ranks)
                };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceBounty view = new ViewMailAllianceBounty();
        view.titleId = titleTextId;
        view.contentId = contentTextId;
        view.titleText = titleText;
        view.contentText = contentText;
        view.leftCol = leftCol;
        view.rightCol = rightCol;
        view.extValue = extValue;
        view.names = ranks == null || ranks.isEmpty() ? null : JsonUtils.fromStringToList(ranks.get("names"));
        view.scores = ranks == null || ranks.isEmpty() ? null : JsonUtils.fromStringToList(ranks.get("scores"));
        return view;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
    
    public String getTitleTextId() {
        return titleTextId;
    }
    
    public void setTitleTextId(String id) {
        titleTextId = id;
    }
    
    public String getContentTextId() {
        return contentTextId;
    }
    
    public void setContentTextId(String id) {
        contentTextId = id;
    }
    
    public String getTitleText() {
        return titleText;
    }
    
    public void setTitleText(String s) {
        titleText = s;
    }
    
    public String getContentText() {
        return contentText;
    }
    
    public void setContentText(String s) {
        contentText = s;
    }
    
    public String getLeftColumn() {
        return leftCol;
    }
    
    public void setLeftColumn(String s) {
        leftCol = s;
    }
    
    public String getRightColumn() {
        return rightCol;
    }
    
    public void setRightColumn(String s) {
        rightCol = s;
    }
    
    public int getExtValue() {
        return extValue;
    }
    
    public void setExtValue(int val) {
        extValue = val;
    }
    
    public Map<String, String> getRanks() {
        return ranks;
    }
    
    public void setRanks(Map<String, String> r) {
        ranks = r;
    }
}
