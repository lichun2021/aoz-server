package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailNewLotteryBoxReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "new_lottery_box_reward_mail")
public class NewLotteryBoxRewardMail extends MailBasic {
    private static final long serialVersionUID = 4552123608402297076L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    public static transient String EntryTableName = "mail_new_lottery_box_reward";
    
    static {
        ValidateTypes.add(MailType.newLotteryBoxReward);
    }
    
    private long activityId;
    private long rewardTime;
    private int boxIndex;
    private String titleStr;
    private String contentStr;
    
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.rewardTime = rs.getLong("reward_time");
        this.boxIndex = rs.getInt("box_index");
        this.titleStr = rs.getString("title_str");
        this.contentStr = rs.getString("content_str");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "activity_id", "reward_time", "box_index", "title_str", "content_str"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, GameUtility.convertListToString(reward),
                activityId, rewardTime, boxIndex, titleStr, contentStr };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailNewLotteryBoxReward view = new ViewMailNewLotteryBoxReward();
        view.title = titleStr;
        view.content = contentStr;
        return view;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long id) {
        activityId = id;
    }
    
    public long getRewardTime() {
        return rewardTime;
    }
    
    public void setRewardTime(long time) {
        rewardTime = time;
    }
    
    public int getBoxIndex() {
        return boxIndex;
    }
    
    public void setBoxIndex(int i) {
        boxIndex = i;
    }
    
    public void setTitleStr(String s) {
        titleStr = s;
    }
    
    public void setContentStr(String s) {
        contentStr = s;
    }
}
