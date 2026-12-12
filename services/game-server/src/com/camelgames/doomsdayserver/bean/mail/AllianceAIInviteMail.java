package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceAIInvite;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_a_ai_i")
public class AllianceAIInviteMail extends MailBasic {


    /**
	 * 
	 */
	private static final long serialVersionUID = -8162846348852249745L;

	public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceAIInvite);
    }

    public static transient String EntryTableName = "mail_alliance_ai_invite";

    private long allianceId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    @Override
    public MessageBase getExtData() {
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
        UserInfo chief = AccountService.instance.getUserInfo(worldAlliance.getChiefId());

        ViewMailAllianceAIInvite extData = new ViewMailAllianceAIInvite();
        extData.allianceId = this.allianceId;
        extData.allianceFullName = worldAlliance.getName();
        extData.allianceShortName = worldAlliance.getShortName();
        extData.allianceIcon = worldAlliance.getAllianceCustomFlagStr();
        extData.allianceLanguage = worldAlliance.getLanguage().id();
        extData.memberCount = worldAlliance.getMemberCount();
        extData.maxMemberCount = AllianceService.instance.getAllianceMemberMaxCount(worldAlliance.getId());
        extData.cheifName = chief.getName();
        extData.alliancePower = worldAlliance.getPower();
        extData.allianceX = MapNode.idToX(chief.getCityNodeId());
        extData.allianceY = MapNode.idToY(chief.getCityNodeId());
        return extData;
    }

    public boolean isValid() {
        if (!WorldAllianceManager.getInstance().hasAlliance(this.allianceId)) {
            return false;
        }

        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
        if (worldAlliance != null) {
            if (!WorldUserManager.getInstance().isLocalUser(worldAlliance.getChiefId())) {
                return false;
            }
            UserInfo chief = AccountService.instance.getUserInfo(worldAlliance.getChiefId());
            if (chief != null)
                return true;
        }
        return false;
    }
}
