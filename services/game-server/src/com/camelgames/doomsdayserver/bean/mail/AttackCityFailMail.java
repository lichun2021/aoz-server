package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AttackCityFailedType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAttackCityFail;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "acf_m")
public class AttackCityFailMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AttackCityFail);
    }

    public static transient String EntryTableName = "mail_attack_city_fail";

    protected long targetUserId;
    protected long targetCustomIcon;
    protected long targetSystemIcon;
    protected String targetUserName;
    protected long targetAllianceId;
    protected String targetAllianceShortName;
    protected long nodeId;
    protected AttackCityFailedType reason = AttackCityFailedType.Protect;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.targetUserId = rs.getLong("target_user_id");
        this.targetCustomIcon = rs.getLong("target_custom_icon");
        this.targetSystemIcon = rs.getLong("target_system_icon");
        this.targetUserName = rs.getString("target_user_name");
        this.targetAllianceId = rs.getLong("target_alliance_id");
        this.targetAllianceShortName = rs.getString("target_alliance_short_name");
        this.nodeId = rs.getLong("node_id");
        this.reason = IdEnum.get(AttackCityFailedType.class, rs.getInt("reason"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "target_user_id", "target_custom_icon", "target_system_icon",
                "target_user_name", "target_alliance_id", "target_alliance_short_name", "node_id", "reason" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.targetUserId, this.targetCustomIcon, this.targetSystemIcon, this.targetUserName, this.targetAllianceId, this.targetAllianceShortName, this.nodeId, this.reason.id() };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public long getTargetCustomIcon() {
        return targetCustomIcon;
    }

    public void setTargetCustomIcon(long targetCustomIcon) {
        this.targetCustomIcon = targetCustomIcon;
    }

    public long getTargetSystemIcon() {
        return targetSystemIcon;
    }

    public void setTargetSystemIcon(long targetSystemIcon) {
        this.targetSystemIcon = targetSystemIcon;
    }

    public String getTargetUserName() {
        return targetUserName;
    }

    public void setTargetUserName(String targetUserName) {
        this.targetUserName = targetUserName;
    }

    public long getTargetAllianceId() {
        return targetAllianceId;
    }

    public void setTargetAllianceId(long targetAllianceId) {
        this.targetAllianceId = targetAllianceId;
    }

    public String getTargetAllianceShortName() {
        return targetAllianceShortName;
    }

    public void setTargetAllianceShortName(String targetAllianceShortName) {
        this.targetAllianceShortName = targetAllianceShortName;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public AttackCityFailedType getReason() {
        return reason;
    }

    public void setReason(AttackCityFailedType reason) {
        this.reason = reason;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAttackCityFail extData = new ViewMailAttackCityFail();

        ViewUserSimple target = new ViewUserSimple();
        target.id = this.id;
        target.name = this.targetUserName;
        target.icon = this.targetSystemIcon;
        target.customIcon = this.targetCustomIcon;
        target.allianceId = this.targetAllianceId;
        if (this.targetAllianceId != AllianceInfo.NO_ALLIANCE) {
            target.allianceShortName = this.targetAllianceShortName;
        }
        target.x = MapNode.idToX(this.nodeId);
        target.y = MapNode.idToY(this.nodeId);
        extData.target = target;

        extData.reason = this.reason.id();
        return extData;
    }

}
