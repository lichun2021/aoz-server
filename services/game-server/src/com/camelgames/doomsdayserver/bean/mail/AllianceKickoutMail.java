package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailKickout;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_a_k")
public class AllianceKickoutMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceKickout);
    }

    public static transient String EntryTableName = "mail_alliance_kickout";

    private long allianceId;
    private long managerId;
    private int managerRank = ConstantConfig.alliance_member_rank5;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.managerId = rs.getLong("manager_id");
        this.managerRank = rs.getInt("manager_rank");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "manager_id", "manager_rank" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.managerId, this.managerRank };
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

    public long getManagerId() {
        return managerId;
    }

    public void setManagerId(long managerId) {
        this.managerId = managerId;
    }

    public int getManagerRank() {
        return managerRank;
    }

    public void setManagerRank(int managerRank) {
        this.managerRank = managerRank;
    }

    @Override
    public MessageBase getExtData() {
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);

        ViewMailKickout extData = new ViewMailKickout();
        extData.allianceFullName = worldAlliance.getName();
        extData.allianceShortName = worldAlliance.getShortName();
        return extData;
    }

    public boolean isValid() {
        if (!WorldUserManager.getInstance().isLocalUser(this.managerId)) {
            return false;
        }
        if (!WorldAllianceManager.getInstance().hasAlliance(this.allianceId)) {
            return false;
        }
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
        WorldUser member = WorldUserManager.getInstance().getUserRead(this.managerId);
        return worldAlliance != null && member != null;
    }
}