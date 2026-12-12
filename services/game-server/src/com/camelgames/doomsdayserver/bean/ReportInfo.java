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

@CacheAnnotation(prefix = "report_i")
public class ReportInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "report_info";

    private long id;
    private long userId; // 举报人
    private long reportId;
    private ReportType reportType; // 举报功能: 0 帖子， 1:评论 2:联盟聊天 3:私信 4:联盟组聊, 5:头像
                                   // ,
    // 6:联盟旗帜
    private long reportedUserId; // 被举报的玩家ID
    private int reportTime = Time.nowInt();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.reportId = rs.getLong("report_id");
        this.reportType = IdEnum.get(ReportType.class, rs.getInt("report_type"));
        this.reportedUserId = rs.getLong("reported_user_id");
        this.reportTime = rs.getInt("report_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "report_id", "report_type", "reported_user_id", "report_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.reportId, this.reportType.id(), this.reportedUserId, this.reportTime };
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
        return new String[] { "user_id" };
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
        return new long[] { userId };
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

    public long getUserId() {
        return userId;
    }

    public long getReportId() {
        return reportId;
    }

    public ReportType getReportType() {
        return reportType;
    }

    public long getReportedUserId() {
        return reportedUserId;
    }

    public int getReportTime() {
        return reportTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setReportId(long reportId) {
        this.reportId = reportId;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    public void setReportedUserId(long reportedUserId) {
        this.reportedUserId = reportedUserId;
    }

    public void setReportTime(int reportTime) {
        this.reportTime = reportTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}