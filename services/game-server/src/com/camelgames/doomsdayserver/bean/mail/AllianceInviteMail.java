package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceInvite;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_a_i")
public class AllianceInviteMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceInvite);
    }

    public static transient String EntryTableName = "mail_alliance_invite";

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
    public ViewUserSimple getSenderInfo() {
        if (!WorldAllianceManager.getInstance().hasAlliance(this.allianceId)) {
            return null;
        }

        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
        if (worldAlliance == null)
            return null;

        if (!WorldUserManager.getInstance().isLocalUser(worldAlliance.getChiefId())) {
            return null;
        }

        UserInfo chief = AccountService.instance.getUserInfo(worldAlliance.getChiefId());
        if (chief == null)
            return null;

        if (!WorldUserManager.getInstance().isLocalUser(sender)) {
            return null;
        }

        ViewUserSimple view = ViewService.instance.createSimplestUserInfoView(sender);
        if (view == null)
            return null;
        view.allianceFullName = worldAlliance.getName();
        view.allianceShortName = worldAlliance.getShortName();
        view.allianceX = MapNode.idToX(chief.getCityNodeId());
        view.allianceY = MapNode.idToY(chief.getCityNodeId());
        return view;
    }

    @Override
    public MessageBase getExtData() {
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
        UserInfo chief = AccountService.instance.getUserInfo(worldAlliance.getChiefId());

        ViewMailAllianceInvite extData = new ViewMailAllianceInvite();
        extData.allianceIcon = worldAlliance.getAllianceCustomFlagStr();
        extData.allianceLanguage = worldAlliance.getLanguage().id();
        extData.memberCount = worldAlliance.getMemberCount();
        extData.maxMemberCount = AllianceService.instance.getAllianceMemberMaxCount(worldAlliance.getId());
        extData.cheifName = chief.getName();
        extData.alliancePower = worldAlliance.getPower();
        return extData;
    }

    public boolean isValid() {
        if (!WorldUserManager.getInstance().isLocalUser(this.sender)) {
            return false;
        }
        if (!WorldAllianceManager.getInstance().hasAlliance(this.allianceId)) {
            return false;
        }
        WorldUser senderInfo = WorldUserManager.getInstance().getUserRead(this.sender);
        if (senderInfo == null || !senderInfo.hasAlliance()) {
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
