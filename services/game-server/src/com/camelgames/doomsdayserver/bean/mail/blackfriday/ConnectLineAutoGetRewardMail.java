package com.camelgames.doomsdayserver.bean.mail.blackfriday;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_b_f_c_l_")
public class ConnectLineAutoGetRewardMail extends MailBasic {


    private static final long serialVersionUID = 3155844676381400310L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ConnectLineAutoGetReward);
        ValidateTypes.add(MailType.CatchFishConnectLineAutoGetReward);
    }

    public static transient String EntryTableName = "mail_connect_line_auto_get_reward";

    private long activityId; // 活动ID
    private int value1;
    private int value2;
    private int value3;
    private int value4;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.activityId = rs.getLong("activity_id");
        this.value1 = rs.getInt("value1");
        this.value2 = rs.getInt("value2");
        this.value3 = rs.getInt("value3");
        this.value4 = rs.getInt("value4");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "activity_id", "value1", "value2", "value3", "value4"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.activityId, this.value1, this.value2, this.value3, this.value4};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getValue1() {
        return value1;
    }

    public void setValue1(int value1) {
        this.value1 = value1;
    }

    public int getValue2() {
        return value2;
    }

    public void setValue2(int value2) {
        this.value2 = value2;
    }

    public int getValue3() {
        return value3;
    }

    public void setValue3(int value3) {
        this.value3 = value3;
    }

    public int getValue4() {
        return value4;
    }

    public void setValue4(int value4) {
        this.value4 = value4;
    }

    @Override
    public MessageBase getExtData() {
        ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getActivity(this.activityId);
        if (actConf != null && actConf.getMailExtConf() != null) {
            return actConf.getMailExtConf();
        }
        return null;
    }

}
