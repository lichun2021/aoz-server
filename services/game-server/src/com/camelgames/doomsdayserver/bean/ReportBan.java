package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "report_b")
public class ReportBan extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "report_ban";

    private long id;
    private long reportId;
    private ReportType reportType = ReportType.Topic;
    private long banTime = Time.nowLong();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.reportId = rs.getLong("report_id");
        this.reportType = IdEnum.get(ReportType.class, rs.getInt("report_type"));
        this.banTime = rs.getLong("ban_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "report_id", "report_type", "ban_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.reportId, this.reportType.id(), this.banTime };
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
        return new String[] { "report_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.reportId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public long getReportId() {
        return reportId;
    }

    public ReportType getReportType() {
        return reportType;
    }

    public long getBanTime() {
        return banTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setReportId(long reportId) {
        this.reportId = reportId;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    public void setBanTime(long banTime) {
        this.banTime = banTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
