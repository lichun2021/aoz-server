package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliancePackagePayment;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_app")
public class AlliancePackagePaymentMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliancePackagePayment);
    }

    public static transient String EntryTableName = "mail_alliance_package_payment";

    private long allianceId;
    private String allianceShortName;
    private String allianceFullName;
    private String packageName;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.allianceFullName = rs.getString("alliance_full_name");
        this.packageName = rs.getString("package_name");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "alliance_short_name", "alliance_full_name", "package_name" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.allianceShortName, this.allianceFullName, this.packageName };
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

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public String getAllianceFullName() {
        return allianceFullName;
    }

    public void setAllianceFullName(String allianceFullName) {
        this.allianceFullName = allianceFullName;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliancePackagePayment extData = new ViewMailAlliancePackagePayment();
        extData.allianceFullName = this.allianceFullName;
        extData.allianceShortName = this.allianceShortName;
        extData.packageName = this.packageName;
        return extData;
    }

}