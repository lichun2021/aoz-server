package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliancePopularityReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_alli_popula")
public class AlliancePopularityMail extends MailBasic {

    private static final long serialVersionUID = -1884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliancePopularity);
        ValidateTypes.add(MailType.AllianceSeasonPopularity);
    }

    public static transient String EntryTableName = "mail_alliance_popularity";

    private long allianceId;
    private String allianceFullName;
    private String allianceShortName;
    private int month;
    private int seasonId;
	private int popularity;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
        this.allianceFullName = rs.getString("alliance_full_name");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.month = rs.getInt("month");
        this.seasonId = rs.getInt("season_id");
        this.popularity = rs.getInt("popularity");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "alliance_full_name", "alliance_short_name", "month", "season_id", "popularity" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.allianceFullName, this.allianceShortName, this.month , this.seasonId, this.popularity};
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
    
    public int getMonth() {
		return month;
	}

	public void setMonth(int month) {
		this.month = month;
	}

    public int getSeasonId() {
        return seasonId;
    }

    public void setSeasonId(int seasonId) {
        this.seasonId = seasonId;
    }

	public int getPopularity() {
		return popularity;
	}

	public void setPopularity(int popularity) {
		this.popularity = popularity;
	}


    @Override
    public MessageBase getExtData() {
        ViewMailAlliancePopularityReward ext = new ViewMailAlliancePopularityReward();
        ext.fullName = this.allianceFullName;
        ext.shortName = this.allianceShortName;
        if (this.mailType.equals(MailType.AlliancePopularity)) {
            ext.month = this.month;
        } else if (this.mailType.equals(MailType.AllianceSeasonPopularity)) {
            ext.seasonId = this.seasonId;
        }
        ext.popularity = this.popularity;
        return ext;
    }

}
