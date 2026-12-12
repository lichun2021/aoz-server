package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailWorldMissionFinished;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_world_mission_finished")
public class WorldMissionFinishedMail extends MailBasic {

    private static final long serialVersionUID = 7502531314221593026L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.WorldMissionFinishedWithReward);
        ValidateTypes.add(MailType.WorldMissionFinishedWithoutReward);
    }

    public static transient String EntryTableName = "mail_world_mission_finished";

    private int gid;
    private int index;
    private double target;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        gid = rs.getInt("gid");
        index = rs.getInt("reward_index");
        target = rs.getDouble("target");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "gid", "reward_index", "target" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), 
                gid, index, target };
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }
    
    public double getTarget() {
        return target;
    }
    
    public void setTarget(double t) {
        target = t;
    }
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailWorldMissionFinished view = new ViewMailWorldMissionFinished();
        view.gid = gid;
        view.index = index;
        view.target = target;
        return view;
    }

}
