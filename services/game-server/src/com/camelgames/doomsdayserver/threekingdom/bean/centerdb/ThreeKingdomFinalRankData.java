package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "three_kingdom_his_finsl_rank_")
public class ThreeKingdomFinalRankData extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_final_his_rank";

    protected long id;
    protected long allianceId;
    protected String name;
    protected String shortName;
    protected String flag;
    protected long power;
    protected int serverId;
    protected int memberCount;
    protected int commonRankIndex;
    protected long commnRankScore;
    protected int serverGroupId;
    protected long actId;
    protected int period;
    protected int finalGroupId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alli_id");
        this.name = rs.getString("name");
        this.shortName = rs.getString("short_name");
        this.flag = rs.getString("flag");
        this.power = rs.getLong("power");
        this.serverId = rs.getInt("server_id");
        this.memberCount = rs.getInt("member_count");
        this.commnRankScore = rs.getLong("common_score");
        this.commonRankIndex = rs.getInt("common_index");
        this.serverGroupId = rs.getInt("server_group_id");
        this.actId = rs.getInt("act_id");
        this.period = rs.getInt("period");
        this.finalGroupId = rs.getInt("final_group_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alli_id","name", "short_name", "flag",
                "power", "server_id", "member_count", "common_index", "common_score", "server_group_id", "act_id", "period" ,"final_group_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.name, this.shortName,  this.flag,
                 this.power, this.serverId,  this.memberCount, this.commonRankIndex,this.commnRankScore,  this.serverGroupId, this.actId, this.period, this.finalGroupId};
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
        return new String[] { "alli_id" };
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
        return new long[] { this.allianceId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }



    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }



    public long getPower() {
        return power;
    }

    public void setPower(long power) {
        this.power = power;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }



    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public int getCommonRankIndex() {
        return commonRankIndex;
    }

    public void setCommonRankIndex(int commonRankIndex) {
        this.commonRankIndex = commonRankIndex;
    }

    public long getCommnRankScore() {
        return commnRankScore;
    }

    public int getFinalGroupId() {
        return finalGroupId;
    }

    public void setFinalGroupId(int finalGroupId) {
        this.finalGroupId = finalGroupId;
    }

    public void setCommnRankScore(long commnRankScore) {
        this.commnRankScore = commnRankScore;
    }

    public int getServerGroupId() {
        return serverGroupId;
    }

    public void setServerGroupId(int serverGroupId) {
        this.serverGroupId = serverGroupId;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getPeriod() {
        return period;
    }

    public void setPeriod(int period) {
        this.period = period;
    }



    public ViewAlliance toView(){
        ViewAlliance view = new ViewAlliance();
        view.id = this.allianceId;
        view.serverId = this.serverId;
        view.shortName = this.shortName;
        view.name = this.name;
        view.commnRankScore = this.commnRankScore;
        view.memberCount = this.memberCount;
        view.power = this.power;
        view.flag = this.flag;
        return view;
    }

    public ThreeKingdomFinalRankData copyFromView(ViewAlliance view){

        this.setAllianceId(view.id);
        this.setShortName(view.shortName);
        this.setFinalGroupId(view.crossWarScore);
        this.setServerId(view.serverId);
        this.setName(view.name);
        this.setCommnRankScore(view.commnRankScore);
        this.setMemberCount(view.memberCount);
        this.setPower( power);
        this.setFlag(view.flag);
        return this;
    }
}
