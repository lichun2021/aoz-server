package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailHeroLottery;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "h_l_act_mail")
public class HeroLotteryRewardMail extends MailBasic {

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.HeroLotteryReward);
        ValidateTypes.add(MailType.HeroLotteryStageReward);
    }

    public static transient String EntryTableName = "mail_hero_lottery_activity";

    private long activityId;
    private int coin;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.coin = rs.getInt("coin");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "activity_id", "coin"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.activityId, this.coin
        };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailHeroLottery view = null;
        if (mailType.equals(MailType.HeroLotteryReward)) {
            view = new ViewMailHeroLottery();
            view.coin = this.coin;
        }
        return view;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getCoin() {
        return coin;
    }

    public void setCoin(int coin) {
        this.coin = coin;
    }

}
