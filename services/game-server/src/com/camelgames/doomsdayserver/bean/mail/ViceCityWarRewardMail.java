package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailViceCityWarReward;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_v_c_w_r")
public class ViceCityWarRewardMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060531L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ViceCityWarReward);
    }

    public static transient String EntryTableName = "mail_vice_city_war_reward";

    private long allianceId;
    private String allianceFullName;
    private String allianceShortName;
    private boolean win;
    private int score;
    private int occupiedCityGid;
    private String occupiedCityName;


    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
        this.allianceFullName = rs.getString("alliance_full_name");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.win = rs.getBoolean("win");
        this.score = rs.getInt("score");
        this.occupiedCityGid = rs.getInt("occupied_city_gid");
        this.occupiedCityName = rs.getString("occupied_city_name");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "alliance_full_name",
                "alliance_short_name", "win", "score","occupied_city_gid", "occupied_city_name"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.allianceFullName, this.allianceShortName, this.win, this.score,this.occupiedCityGid,this.occupiedCityName };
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

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getAllianceFullName() {
        return allianceFullName;
    }

    public void setAllianceFullName(String allianceFullName) {
        this.allianceFullName = allianceFullName;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }
    
    public int getOccupiedCityGid() {
        return occupiedCityGid;
    }

    public void setOccupiedCityGid(int occupiedCityGid) {
        this.occupiedCityGid = occupiedCityGid;
    }
    
    public String getOccupiedCityName() {
        return occupiedCityName;
    }

    public void setOccupiedCityName(String occupiedCityName) {
        this.occupiedCityName = occupiedCityName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailViceCityWarReward ext = new ViewMailViceCityWarReward();
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
        if (worldAlliance == null) {
            ext.allianceFullName = this.allianceFullName;
            ext.allianceShortName = this.allianceShortName;
        } else {
            ext.allianceFullName = worldAlliance.getName();
            ext.allianceShortName = worldAlliance.getShortName();
        }
        ext.win = this.win;
        ext.score = this.score;
        ext.occupiedCityGid = this.occupiedCityGid;
        return ext;
    }

}
