package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "alliance_ai_invite")
public class AllianceAIInviteLogInfo extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = -21526112305776254L;

    public static final String EntryTableName = "alliance_ai_invite_log";

    long id;
    long allianceId;
    int preMemberNum;
    int preScore;
    Set<Long> languageInvites = Sets.newHashSet();
    Set<Long> languageJoins = Sets.newHashSet();
    Set<Long> otherInvites = Sets.newHashSet();
    Set<Long> otherJoins = Sets.newHashSet();
    int inviteTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        allianceId = rs.getLong("alliance_id");
        preMemberNum = rs.getInt("pre_member_num");
        preScore = rs.getInt("pre_score");
        languageInvites = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("language_invites"), Long.class));
        languageJoins = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("language_joins"), Long.class));
        otherInvites = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("other_invites"), Long.class));
        otherJoins = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("other_joins"), Long.class));
        inviteTime = rs.getInt("invite_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "pre_member_num", "pre_score", "language_invites", "language_joins", "other_invites", "other_joins", "invite_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, preMemberNum, preScore, GameUtility.convertListToString(languageInvites), GameUtility.convertListToString(languageJoins),
                GameUtility.convertListToString(otherInvites),GameUtility.convertListToString(otherJoins), inviteTime };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { allianceId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getPreMemberNum() {
        return preMemberNum;
    }

    public void setPreMemberNum(int preMemberNum) {
        this.preMemberNum = preMemberNum;
    }

    public int getPreScore() {
        return preScore;
    }

    public void setPreScore(int preScore) {
        this.preScore = preScore;
    }

    public Set<Long> getLanguageInvites() {
        return languageInvites;
    }

    public void setLanguageInvites(Set<Long> languageInvites) {
        this.languageInvites = languageInvites;
    }

    public Set<Long> getLanguageJoins() {
        return languageJoins;
    }

    public void setLanguageJoins(Set<Long> languageJoins) {
        this.languageJoins = languageJoins;
    }

    public Set<Long> getOtherInvites() {
        return otherInvites;
    }

    public void setOtherInvites(Set<Long> otherInvites) {
        this.otherInvites = otherInvites;
    }

    public Set<Long> getOtherJoins() {
        return otherJoins;
    }

    public void setOtherJoins(Set<Long> otherJoins) {
        this.otherJoins = otherJoins;
    }

    public int getInviteTime() {
        return inviteTime;
    }

    public void setInviteTime(int inviteTime) {
        this.inviteTime = inviteTime;
    }

}
