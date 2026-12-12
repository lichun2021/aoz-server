package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceRelation;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_relation")
public class AllianceRelationMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceRelation);
    }

    public static transient String EntryTableName = "mail_alliance_relation";

    private long allianceId;
    private long allianceA;
    private long allianceB;
    private int relation;
    private int oldRelation = AllianceRelationType.neutral.id();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.allianceA = rs.getLong("alliance_a");
        this.allianceB = rs.getLong("alliance_b");
        this.relation = rs.getInt("relation");
        this.oldRelation = rs.getInt("old_relation");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "alliance_a", "alliance_b", "relation", "old_relation" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.allianceA, this.allianceB, this.relation, this.oldRelation };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        WorldAlliance a = WorldAllianceManager.getInstance().getAllianceRead(this.allianceA);
        WorldAlliance b = WorldAllianceManager.getInstance().getAllianceRead(this.allianceB);

        ViewMailAllianceRelation ext = new ViewMailAllianceRelation();
        if (this.allianceId == this.allianceA) {
            ext.allianceShortName = b.getShortName();
            ext.allianceFullName = b.getName();
        } else if (this.allianceId == this.allianceB) {
            ext.allianceShortName = a.getShortName();
            ext.allianceFullName = a.getName();
        }

        if (this.relation == AllianceRelationType.family.id()) {
            ext.category = 1;
        } else if (this.relation == AllianceRelationType.ally.id()) {
            ext.category = 2;
        } else if (this.relation == AllianceRelationType.enemy.id()) {
            ext.category = this.allianceId == this.allianceA ? 3 : 4;
        } else if (this.relation == AllianceRelationType.neutral.id()) {
            if (this.oldRelation == AllianceRelationType.neutral.id()) { // 为了兼容老数据做的处理，以前只有同盟关系解除时，才会发邮件
                ext.category = this.allianceId == this.allianceA ? 5 : 6;
            } else {
                if (this.oldRelation == AllianceRelationType.ally.id()) {
                    ext.category = 7;
                } else if (this.oldRelation == AllianceRelationType.family.id()) {
                    ext.category = this.allianceId == this.allianceA ? 5 : 6;
                } else if (this.oldRelation == AllianceRelationType.enemy.id()) {
                    ext.category = this.allianceId == this.allianceA ? 8 : 9;
                }
            }
        }

        ext.relation = this.relation;
        return ext;
    }

    @Override
    public boolean isValid() {
        if (!WorldUserManager.getInstance().isLocalUser(this.userId)) {
            return false;
        }
        if (!WorldAllianceManager.getInstance().hasAlliance(this.allianceA)) {
            return false;
        }
        if (!WorldAllianceManager.getInstance().hasAlliance(this.allianceB)) {
            return false;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.userId);
        if (worldUser == null || !worldUser.hasAlliance())
            return false;
        if (this.allianceId != this.allianceA && this.allianceId != this.allianceB)
            return false;

        WorldAlliance a = WorldAllianceManager.getInstance().getAllianceRead(this.allianceA);
        WorldAlliance b = WorldAllianceManager.getInstance().getAllianceRead(this.allianceB);
        return a != null && b != null;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getAllianceA() {
        return allianceA;
    }

    public long getAllianceB() {
        return allianceB;
    }

    public int getRelation() {
        return relation;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setAllianceA(long allianceA) {
        this.allianceA = allianceA;
    }

    public void setAllianceB(long allianceB) {
        this.allianceB = allianceB;
    }

    public void setRelation(int relation) {
        this.relation = relation;
    }

    public int getOldRelation() {
        return oldRelation;
    }

    public void setOldRelation(int oldRelation) {
        this.oldRelation = oldRelation;
    }

}