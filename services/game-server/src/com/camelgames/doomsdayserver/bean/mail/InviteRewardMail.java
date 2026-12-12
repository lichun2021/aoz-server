package com.camelgames.doomsdayserver.bean.mail;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.msgpack.util.json.JSONUnpacker;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailInviteReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "i_r_m")
public class InviteRewardMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.InviteRewardMail);
    }

    public static transient String EntryTableName = "mail_invite_reward";

    private int rewardType = 0; // 0邀请个数奖励， 1升级奖励， 2充值奖励

    private ViewUserSimple inviteeView;
    private int value1;
    private int value2;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        try {
            String str = rs.getString("invitee");
            if (!StringUtils.isEmpty(str)) {
                JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("invitee").getBytes()));
                inviteeView = unpacker.read(ViewUserSimple.class);
            }
        } catch (Exception e) {
            LoggerService.error("parse InviteRewardMail failed", e);
        }
        this.rewardType = rs.getInt("reward_type");
        this.value1 = rs.getInt("value1");
        this.value2 = rs.getInt("value2");

    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "invitee", "value1", "value2", "reward_type" };
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                inviteeView == null ? null : inviteeView.toString(), value1, value2, rewardType };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public MessageBase getExtData() {
        ViewMailInviteReward reward = new ViewMailInviteReward();
        reward.invitee = inviteeView;
        reward.type = rewardType;
        reward.value1 = value1;
        reward.value2 = value2;
        return reward;
    }

    @Override
    public boolean isValid() {
        return true;
    }

    public int getRewardType() {
        return rewardType;
    }

    public void setRewardType(int rewardType) {
        this.rewardType = rewardType;
    }

    public ViewUserSimple getInviteeView() {
        return inviteeView;
    }

    public void setInviteeView(ViewUserSimple inviteeView) {
        this.inviteeView = inviteeView;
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
}
