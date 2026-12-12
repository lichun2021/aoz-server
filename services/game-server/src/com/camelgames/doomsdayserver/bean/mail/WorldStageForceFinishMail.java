package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailWorldStageForceFinish;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_world_stage_force_finished_")
public class WorldStageForceFinishMail extends MailBasic {

    private static final long serialVersionUID = 7502531314221593026L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.WorldStageForceFinish);
    }

    public static transient String EntryTableName = "mail_world_stage_force_finish";

    private int stageLevel;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        stageLevel = rs.getInt("stage_level");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "stage_level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), stageLevel };
    }

    public int getStageLevel() {
        return stageLevel;
    }

    public void setStageLevel(int stageLevel) {
        this.stageLevel = stageLevel;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailWorldStageForceFinish view = new ViewMailWorldStageForceFinish();
        view.stageLevel = stageLevel;
        return view;
    }

}
