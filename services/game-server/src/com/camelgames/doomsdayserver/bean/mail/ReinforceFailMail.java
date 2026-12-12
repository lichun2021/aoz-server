package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.ReinforceFailType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailReinforceFail;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "reinf_m")
public class ReinforceFailMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ReinforceFail);
    }

    public static transient String EntryTableName = "mail_reinforce_fail";

    protected long targetUserId;
    protected long targetCustomIcon;
    protected long targetSystemIcon;
    protected String targetUserName;
    protected long targetAllianceId;
    protected String targetAllianceShortName;
    protected long nodeId;
    protected ReinforceFailType reason = ReinforceFailType.NoEmbassy;
    protected Map<Integer, Integer> solider = Maps.newHashMap();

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
        this.reason = IdEnum.get(ReinforceFailType.class, rs.getInt("reason"));
        this.solider = GameUtility.parseTypeCountStringToMap(rs.getString("solider"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "target_user_id", "target_custom_icon", "target_system_icon",
                "target_user_name", "target_alliance_id", "target_alliance_short_name", "node_id", "reason", "solider" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.targetUserId, this.targetCustomIcon, this.targetSystemIcon, this.targetUserName, this.targetAllianceId, this.targetAllianceShortName, this.nodeId, this.reason.id(),
                GameUtility.parseTypeCountMapToString(this.solider) };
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

    public ReinforceFailType getReason() {
        return reason;
    }

    public void setReason(ReinforceFailType reason) {
        this.reason = reason;
    }

    public Map<Integer, Integer> getSolider() {
        return solider;
    }

    public void setSolider(Map<Integer, Integer> solider) {
        this.solider = solider;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailReinforceFail extData = new ViewMailReinforceFail();

        ViewUserSimple target = new ViewUserSimple();
        target.id = this.targetUserId;
        target.name = this.targetUserName;
        target.icon = this.targetSystemIcon;
        target.customIcon = this.targetCustomIcon;
        target.allianceId = this.targetAllianceId;
        if (this.targetAllianceId != AllianceInfo.NO_ALLIANCE)
            target.allianceShortName = this.targetAllianceShortName;
        target.x = MapNode.idToX(this.nodeId);
        target.y = MapNode.idToY(this.nodeId);

        extData.target = target;
        extData.solider = GameUtility.convertMapToIntList(this.solider);
        extData.reason = this.reason.id();
        return extData;
    }

}
