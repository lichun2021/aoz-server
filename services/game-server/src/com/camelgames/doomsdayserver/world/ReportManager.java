package com.camelgames.doomsdayserver.world;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.doomsdayserver.bean.ReportBan;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.code.yanf4j.util.ConcurrentHashSet;

public class ReportManager {

    public static ReportManager instance = new ReportManager();

    private ReportManager() {

    }

    private ConcurrentHashMap<ReportType, ConcurrentHashSet<Long>> reportMap = new ConcurrentHashMap<ReportType, ConcurrentHashSet<Long>>();

    public void onBootstrap() {
        loadFromDb();
    }

    @SuppressWarnings("rawtypes")
    public void loadFromDb() {
        ConcurrentHashMap<ReportType, ConcurrentHashSet<Long>> map = new ConcurrentHashMap<ReportType, ConcurrentHashSet<Long>>();

        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        List<Map> resultMap = dbTool.getList("select report_id, report_type from " + ReportBan.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            long reportId = ((Number) row.get("report_id")).longValue();
            ReportType reportType = IdEnum.get(ReportType.class, ((Number) row.get("report_type")).intValue());

            ConcurrentHashSet<Long> set = map.get(reportType);
            if (set == null) {
                set = new ConcurrentHashSet<Long>();
                map.put(reportType, set);
            }
            set.add(reportId);
        }

        this.reportMap = map;
    }

    public synchronized void addReport(ReportType reportType, long reportId) {
        ConcurrentHashSet<Long> set = reportMap.get(reportType);
        if (set == null) {
            set = new ConcurrentHashSet<Long>();
            reportMap.put(reportType, set);
        }
        set.add(reportId);
    }

    public synchronized void removeReport(ReportType reportType, long reportId) {
        ConcurrentHashSet<Long> set = reportMap.get(reportType);
        if (set != null) {
            set.remove(reportId);
        }
    }

    public boolean isReport(ReportType reportType, long reportId) {
        return reportMap.containsKey(reportType) && reportMap.get(reportType).contains(reportId);
    }

}
