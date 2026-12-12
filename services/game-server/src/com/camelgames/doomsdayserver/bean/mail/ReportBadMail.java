package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailReportBad;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "rb_m")
public class ReportBadMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ReportBad);
    }

    public static transient String EntryTableName = "mail_report_bad";
    private ReportType reportType = ReportType.UserIcon;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.reportType = IdEnum.get(ReportType.class, rs.getInt("report_type"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "report_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.reportType.id() };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public ReportType getReportType() {
        return reportType;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailReportBad ext = new ViewMailReportBad();
        if (reportType == ReportType.UserIcon) {
            ext.report_type = 1;
        } else if (reportType == ReportType.AllianceFlag) {
            ext.report_type = 2;
        } else if (reportType == ReportType.Topic || reportType == ReportType.TopicComment) {
            ext.report_type = 3;
        } else if (reportType == ReportType.UserName) {
            ext.report_type = 4;
        } else if (reportType == ReportType.UserSignature) {
            ext.report_type = 5;
        } else {
            return null;
        }
        return ext;
    }

}