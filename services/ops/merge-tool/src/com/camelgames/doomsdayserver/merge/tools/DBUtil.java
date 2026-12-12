package com.camelgames.doomsdayserver.merge.tools;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowCallbackHandler;

import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.bean.MergeResource;
import com.camelgames.doomsdayserver.merge.record.ClassRecord;
import com.camelgames.doomsdayserver.merge.record.TableRecord;
import com.camelgames.doomsdayserver.merge.schedule.MysqlBatchSaveEvent;
import com.camelgames.doomsdayserver.merge.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.merge.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.doomsdayserver.merge.service.modifier.AllianceModifier;
import com.camelgames.doomsdayserver.merge.service.modifier.EntryModifier;
import com.camelgames.doomsdayserver.merge.service.modifier.UserModifier;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.MysqlStorageProvider;
import com.camelgames.tools.JsonUtils;

public class DBUtil {

    private static ConcurrentHashMap<String, String> insertSqlMap = new ConcurrentHashMap<String, String>();
    private static ConcurrentHashMap<String, List<String>> columnSqlMap = new ConcurrentHashMap<String, List<String>>();

    public static void batchSave(JdbcDBTool target, List<EntryObject> list) {
        if (list.size() == 0) {
            return;
        }
        if (list.size() == 1) {
            target.save(list.get(0));
        } else {
            EntryObject obj = list.get(0);
            String[] columns = ((SqlObject) obj).getEntryColunms();
            String sql = "insert into " + obj.getEntryTableName() + " (" + StringUtils.join(columns, ",") + ") values" + "(" + StringUtils.join(new String[columns.length], "?,") + "?)";
            for (int i = 1; i < list.size(); ++i) {
                sql += ",(" + StringUtils.join(new String[columns.length], "?,") + "?)";
            }
            List<Object> values = new ArrayList<Object>();
            for (EntryObject entry : list) {
                Object[] vv = ((SqlObject) entry).getEntryColunmValues();
                for (Object v : vv) {
                    values.add(v);
                }
            }
            target.getJdbcTemplate().update(sql, values.toArray());
        }
    }

    private static String getSelectAllSql(Class clasz) {
        String sql = MysqlStorageProvider.getPreparedSqlGet(clasz);
        sql = sql.substring(0, sql.indexOf(" where "));
        return sql;
    }

    private static String getClassSelectOwnerSql(ClassRecord record, List<Long> ownerIds) {
        Class clazz = record.clasz;
        
        String ids = "";
        for (Long id : ownerIds) {
            if (ids.length() == 0) {
                ids = id.toString();
            } else {
                ids += "," + id;
            }

        }
        if(StringUtils.equals(clazz.getName(),"MailCo")){
            return " select * from MailCo where user_id in ("+ids+") and can_reward =1";
        }
        String[] fields = MysqlStorageProvider.getOwnerFields(clazz);
        if (fields == null) {
            LoggerService.debug(clazz.getName() + " owner is null............");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("select * from ").append(EntryObject.getEntryObjectTableName(clazz)).append(" where ");
        int i = 0;
        for (String field : fields) {
            if (i++ == 1) {
                sb.append("or ");
            }
            sb.append(field).append(" in ").append("(" + ids + ")").append(" ");
        }
       
        return sb.toString();
    }

    private static String getTableSelectOwnerSql(TableRecord record, List<Long> ownerIds) {

        String ids = "";
        for (Long id : ownerIds) {
            if (ids.length() == 0) {
                ids = id.toString();
            } else {
                ids += "," + id;
            }

        }
        String[] fields = record.tableObj.ownerIds;
        StringBuilder sb = new StringBuilder();
        sb.append("select * from ").append(record.tableObj.tableName).append(" where ");
        int i = 0;
        for (String field : fields) {
            if (i++ == 1) {
                sb.append("or ");
            }
            sb.append(field).append(" in ").append("(" + ids + ")").append(" ");
        }
        return sb.toString();
    }

    final static Map<String, String> preparedSqlMapInsert = new ConcurrentHashMap<String, String>();

    public static String getPreparedSqlInsert(EntryObject entry) {
        String sql = preparedSqlMapInsert.get(entry.getEntryTableName());
        if (sql == null) {
            String[] columns = ((SqlObject) entry).getEntryColunms();

            sql = "insert into " + entry.getEntryTableName() + " (" + StringUtils.join(columns, ",") + ") values(" + StringUtils.join(new String[columns.length], "?,") + "?)";
            preparedSqlMapInsert.put(entry.getEntryTableName(), sql);
        }
        return sql;
    }

    public static <T extends EntryObject> T save(JdbcTemplate jdbcTemplate, T obj) {
        String sql = getPreparedSqlInsert(obj);
        long oldId = obj.getEntryObjectId();

        jdbcTemplate.update(sql, ((SqlObject) obj).getEntryColunmValues());
        if (oldId == 0) {
            long id = (Long) jdbcTemplate.queryForLong("SELECT LAST_INSERT_ID()");
            obj.setEntryObjectId(id);
        }
        return (T) obj;
    }

    public static void copyRecordBatch(final MergeParams params, final ClassRecord record) {
        while (!record.finished) {
            if (record instanceof TableRecord) {
                copyMysqlTable(params, (TableRecord) record);
            } else {
                copyClassRecord(params, record);
            }
        }
        LoggerService.debug("copy record {} process end.", record.getClassName());
    }

    public static int getRowCount(JdbcDBTool source, Class<? extends EntryObject> clasz) {
        EntryObject obj = null;
        try {
            obj = clasz.getConstructor(new Class[0]).newInstance(new Object[0]);
        } catch (Exception e) {
            // impossible
        }
        SqlObject sqlObj = (SqlObject) obj;
        String primaryKey = sqlObj.getEntryObjectIdColunm().replaceAll('"' + "", "");
        String sql = "select count(" + primaryKey + ") from " + obj.getEntryTableName();
        return source.getJdbcTemplate().queryForInt(sql);
    }

    public static int getRowCount(JdbcDBTool source, TableRecord record) {
        String tableName = record.tableObj.tableName;
        String idName = record.tableObj.idColumn;
        if (StringUtils.isEmpty(idName)) {
            idName = "*";
        }
        String sql = "select count(" + idName + ") from " + tableName;
        // if(record.userIdFilter!=null){
        // GlobalUserFilterModifiier mod=
        // (GlobalUserFilterModifiier)record.userIdFilter;
        // if(mod.isUserIdEntry(record.getClassName())){
        // if(record.tableObj.ownerIds!= null &&
        // record.tableObj.ownerIds.length>0){
        // for(String oid:record.tableObj.ownerIds){
        // String asss= "a."+oid+"="+
        // }
        // }
        // sql = "select count(a." + idName + ") from " + tableName
        // +" a,"+record.tableObj.transUserTable+" b where "
        // }
        // }
        return source.getJdbcTemplate().queryForInt(sql);
    }

    public static int getRowCount(JdbcDBTool source, ClassRecord classRecord) {
        if (classRecord instanceof TableRecord) {
            return getRowCount(source, (TableRecord) classRecord);
        } else {
            return getRowCount(source, classRecord.clasz);
        }

    }

    static public void copyClassRecord(MergeParams param, final ClassRecord record) {
        final Class clasz = record.clasz;
        while (!record.finished) {
            final List<EntryObject> batchList = new ArrayList<EntryObject>();
            String sql = "";
            int processCount = 0;
            long startTime = System.currentTimeMillis();
            UserModifier userIdFilter = (UserModifier) record.userModifier;
            if (record.ownerType == OwnerType.User) {
                List<Long> processList = userIdFilter.getUserIds(record.processCount.get(), record.getbatchSize());
                if (processList.size() == 0) {
                	try {
                		Thread.sleep(2000);
                	}catch(Exception e) {
                		
                	}
                    return;
                }
                sql = getClassSelectOwnerSql(record, processList);
                processCount = processList.size();
            } else if (record.ownerType == OwnerType.Alliance) {
                List<Long> processList = ((AllianceModifier) record.allianceModifier).getAllianceIds(record.processCount.get(), record.getbatchSize());
                if (processList.size() == 0) {
                	try {
                		Thread.sleep(2000);
                	}catch(Exception e) {
                		
                	}
                    return;
                }
                sql = getClassSelectOwnerSql(record, processList);
                processCount = processList.size();
            } else {
                sql = getSelectAllSql(clasz) + " limit " + record.processCount.get() + "," + record.getbatchSize();
            }

            param.sourceResource.getJdbcTool().getJdbcTemplate().query(sql, new Object[] {}, new RowCallbackHandler() {
                @Override
                public void processRow(ResultSet rs) throws SQLException {
                    try {
                        if (Thread.interrupted()) {
                            throw new InterruptedException();
                        }
                        SqlObject sqlObject = (SqlObject) clasz.getConstructor(new Class[] {}).newInstance(new Object[] {});
                        sqlObject.processRow(rs);
                        EntryObject entry = (EntryObject) sqlObject;
                        batchList.add(entry);

                    } catch (Exception e) {
                        LoggerService.error("db get failed", e);
                        throw new RuntimeException(e);
                    }
                }
            });
            if (processCount == 0) {
                processCount = batchList.size();
            }

            record.processCount.addAndGet(processCount);
            LoggerService.debug(record.getClassName() + "  readTime={}, totalProcessCount={}, processCount={}", System.currentTimeMillis() - startTime,
                    record.processCount.intValue(), processCount);

            if (processCount == 0) { //可以理解为已经读完了所有数据，这个时候应该等待了
                try {
                    Thread.sleep(10000);
                } catch (Exception e) {

                }
            }
            if (record.supportBatch) {
                addToBatchSavePool(new SaveClassBatchEvent(param, record, batchList, processCount));
            } else {
                Future<?> future = ScheduleEventManager.instance.addSingleTask(record.getClassName(), new SaveClassTransEvent(param, record, batchList, processCount));
                try {
                    future.get();
                    LoggerService.debug("one single task finished:" + record.getClassName());
                } catch (InterruptedException e) {
                    LoggerService.debug("single task get future data interrupted error:" + record.getClassName());
                } catch (ExecutionException e) {
                    LoggerService.debug("single task get future data error:", e);
                }
            }

            batchList.clear();
            if (record.targetCount.intValue() >= record.totalCount.intValue()) {
                record.finished = true;
                LoggerService.debug("record finished: :" + record.getClassName());
            }
        }
    }

    static class SaveClassBatchEvent extends ScheduleEvent {
        MergeParams params;
        ClassRecord record;
        Exception exception;
        List<EntryObject> batchList = new ArrayList<EntryObject>();
        int count = 0;

        public SaveClassBatchEvent(MergeParams params, final ClassRecord record, final List<EntryObject> batchList, int count) {
            this.params = params;
            this.record = record;
            this.batchList.addAll(batchList);
            this.count = count;
        }

        @Override
        public void exec() {
            try {
                long startTime = System.currentTimeMillis();
                if (batchList.size() > 0) {
                    List<EntryObject> saveList = new ArrayList<EntryObject>();
                    for (EntryObject entry : batchList) {
                        if (record.userModifier != null) {
                            entry = record.userModifier.before(entry);
                            if (entry == null) {
                                continue;
                            }
                        }
                        if (record.allianceModifier != null) {
                            entry = record.allianceModifier.before(entry);
                        }
                        if (record.customModifiers != null) {
                            for (EntryModifier modifier : record.customModifiers) {
                                  entry = modifier.before(entry);
                            }

                            if (entry == null) {
                                continue;
                            }
                        }
                        if (record.clearKey) {
                            entry.setEntryObjectId(0);
                        }
                        saveList.add(entry);
                    }
                    long saveStartTime = System.currentTimeMillis();
                    int batchCount = 10000;
                    if (saveList.size() > batchCount) {
                        for (int startIndex = 0; startIndex < saveList.size(); startIndex += batchCount) {
                            batchSave(params.targetResource.getJdbcTool(), saveList.subList(startIndex, Math.min(saveList.size(), startIndex + batchCount)));
                        }
                        LoggerService.debug("copy table " + record.getClassName() + " data time={} save time={} saveList size={} split data",
                                saveStartTime - startTime, System.currentTimeMillis() - saveStartTime, saveList.size());
                    } else {
                        batchSave(params.targetResource.getJdbcTool(), saveList);
                        LoggerService.debug("copy table " + record.getClassName() + " data time={} save time={} saveList size={}", saveStartTime - startTime,
                                System.currentTimeMillis() - saveStartTime, saveList.size());
                    }
                }
                record.targetCount.getAndAdd(count);
                LoggerService.debug(record.getClassName() + "  " + record.targetCount + "/" + record.totalCount);
                if (record.targetCount.intValue() >= record.totalCount.intValue()) {
                    record.finished = true;
                }
            } catch (Exception e) {
                LoggerService.error("copy table " + record.getClassName() + " error", e);
                record.finished = true;
            }

        }

    }

    static class SaveClassTransEvent extends ScheduleEvent {
        MergeParams params;
        ClassRecord record;
        Exception exception;
        List<EntryObject> batchList = new ArrayList<EntryObject>();
        int count = 0;
        public boolean finished = false;

        public SaveClassTransEvent(MergeParams params, final ClassRecord record, final List<EntryObject> batchList, int count) {
            this.params = params;
            this.record = record;
            this.batchList.addAll(batchList);
            this.count = count;

        }

        @Override
        public void exec() {
            long startTime = System.currentTimeMillis();
            JdbcDBTool jdbcDBTool = params.targetResource.getJdbcTool();
            try {
                jdbcDBTool.beginTransaction();
                int cCount = 0;
                LoggerService.debug("start SaveClassTransEvent info={} , batchObjectCount={}, count={}", record.toString(), batchList.size(), count);
                if (batchList.size() > 0) {
                    for (EntryObject entry : batchList) {
                        if (record.userModifier != null) {
                            entry = record.userModifier.before(entry);
                            if (entry == null) {
                                continue;
                            }
                        }
                        if (record.allianceModifier != null) {
                            entry = record.allianceModifier.before(entry);
                            if (entry == null) {
                                continue;
                            }
                        }
                        if (record.customModifiers != null) {
                            for (EntryModifier modifier : record.customModifiers) {                               
                                entry = modifier.before(entry);
                                if (entry == null) {
                                    continue;
                                }
                            }
                        }
                        if (entry == null) {
                            continue;
                        }
                        if (record.clearKey) {
                            entry.setEntryObjectId(0);
                        }

                        save(jdbcDBTool.getJdbcTemplate(), entry);
                        if (record.userModifier != null) {
                            record.userModifier.after(entry);
                        }
                        if (record.allianceModifier != null) {
                            record.allianceModifier.after(entry);
                        }
                        if (record.customModifiers != null) {
                            for (EntryModifier modifier : record.customModifiers) {
                                modifier.after(entry);
                            }
                        }
                        cCount++;
                        LoggerService.debug("current merge " + record.getClassName() + " count=" + (record.targetCount.get() + cCount));
                    }
                }
                jdbcDBTool.commitTransaction();
                record.targetCount.getAndAdd(count);
                LoggerService.debug("copy table " + record.getClassName() + " trans save time={}", System.currentTimeMillis() - startTime);
                LoggerService.debug(record.getClassName() + "  " + record.targetCount + "/" + record.totalCount);
                if (record.targetCount.intValue() >= record.totalCount.intValue()) {
                    record.finished = true;
                }
            } catch (Exception e) {
                LoggerService.error("copy table " + record.getClassName() + " error", e);
                jdbcDBTool.rollbackTransaction();
                record.finished = true;
            }
            finished = true;

        }

    }

    public static void addToBatchSavePool(ScheduleEvent event) {
        ScheduleEventManager.instance.exeuteSqlEventWithComplate(event);
        // LoggerService.debug("-----pool info:{}",
        // ThreadPoolManager.getInstance().getBoundInfo());
    }

    /********************************************************************************
     * 直接复制数据库表
     * *******************************************************************************/

    public static List<String> getColumns(MergeResource resource, String tableName) {
        if (columnSqlMap.containsKey(tableName)) {
            return columnSqlMap.get(tableName);
        }

        List<String> clist = (List<String>) resource.getJdbcTool().getJdbcTemplate().query(
                "select * from information_schema.columns where table_schema='" + resource.getDBName() + "' and table_name ='" + tableName + "'", new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<String> list = new ArrayList<String>();
                        while (rs.next()) {
                            list.add(rs.getString("column_name"));
                        }
                        return list;
                    }
                });
        LoggerService.debug("select * from information_schema.columns where table_schema='" + resource.getDBName() + "' and table_name ='" + tableName + "'     " + JsonUtils.toString(clist));
        columnSqlMap.put(tableName, clist);
        return clist;
    }

    private static Map<String, Object> getTableValuesMap(final TableRecord record, ResultSet rs, List<String> columns) throws SQLException {
        Map<String, Object> map = new HashMap<String, Object>();
        for (String cName : columns) {
            if (record.clearKey && StringUtils.equals(cName, record.tableObj.idColumn)) {
                continue;
            }
            map.put(cName, rs.getObject(cName));
        }
        return map;
    }

    private static Object[] getTableValueArray(String sourceName, final TableRecord record, ResultSet rs, List<String> columns) throws SQLException {

        List<Object> vList = new ArrayList<Object>();
        for (int i = 0; i < columns.size(); i++) {
            String columnName = columns.get(i);
            if (record.clearKey && StringUtils.equals(columnName, record.tableObj.idColumn)) {
                continue;
            }
            if (record.ownerType == OwnerType.User) {
                if (record.tableObj.isOwnerColumn(columnName)) {
                    if (!record.userModifier.isValidUserId((rs.getLong(columnName)))) {
                        return null;
                    }
                }
            }
            vList.add(rs.getObject(columnName));

        }
        return vList.toArray();
    }

    public static void batchSave(JdbcDBTool target, String sql, List<Object[]> valueList) {
        if (valueList.size() == 0) {
            return;
        }
        for (Object[] values : valueList) {
            target.getJdbcTemplate().update(sql, values);
        }
    }

    public static String getInsertTableSql(TableRecord record, List<String> columns) {
        if (insertSqlMap.containsKey(record.getClassName())) {
            return insertSqlMap.get(record.getClassName());
        }
        String sql = "insert into " + record.getClassName() + " ";
        String nameStr = "";
        String valueStr = "";
        for (String cName : columns) {
            if (record.clearKey && StringUtils.equals(cName, record.tableObj.idColumn)) {
                continue;
            }
            if (nameStr.length() == 0) {
                nameStr = cName;
                valueStr = "?";
            } else {
                nameStr += "," + cName;
                valueStr += ",?";
            }
        }
        sql = sql + "(" + nameStr + ") values (" + valueStr + ")";
        insertSqlMap.put(record.getClassName(), sql);
        return sql;
    }

    public static String getSelectTableSql(TableRecord record, List<String> columns) {

        String nameStr = "";
        for (String cName : columns) {
            if (record.clearKey && StringUtils.equals(cName, record.tableObj.idColumn)) {
                continue;
            }
            if (nameStr.length() == 0) {
                nameStr = cName;
            } else {
                nameStr += "," + cName;
            }
        }
        String sql = "select " + nameStr + " from " + record.getClassName() + " ";
        return sql;
    }

    public static void copyMysqlTable(final MergeParams params, final TableRecord record) {
        while (!record.finished) {
            final AtomicInteger totalCount = new AtomicInteger();
            final List<Object[]> batchList = new ArrayList<Object[]>();
            final List<String> columns = getColumns(params.sourceResource, record.getClassName());
            String findSql = "";
            UserModifier userIdFilter = (UserModifier) record.userModifier;
            int processCount = 0;
            if (record.ownerType == OwnerType.User) {
                List<Long> processList = userIdFilter.getUserIds(record.processCount.get(), record.getbatchSize());
                if (processList.size() == 0) {
                    return;
                }
                findSql = getTableSelectOwnerSql(record, processList);
                processCount = processList.size();
            } else if (record.ownerType == OwnerType.Alliance) {
                List<Long> processList = record.allianceModifier.getAllianceIds(record.processCount.get(), record.getbatchSize());
                if (processList.size() == 0) {
                    return;
                }
                findSql = getTableSelectOwnerSql(record, processList);
                processCount = processList.size();
            } else {
                findSql = "select * from " + record.getClassName() + " limit " + record.processCount.get() + "," + record.getbatchSize();
            }
            final String sql = getInsertTableSql(record, columns);
            params.sourceResource.getJdbcTool().getJdbcTemplate().query(findSql, new Object[] {}, new RowCallbackHandler() {
                @Override
                public void processRow(ResultSet rs) throws SQLException {
                    try {
                        if (Thread.interrupted()) {
                            throw new InterruptedException();
                        }
                        Object[] value = getTableValueArray(params.sourceResource.getSourceName(), record, rs, columns);
                        if (value != null) {
                            batchList.add(value);
                        }

                    } catch (Exception e) {
                        LoggerService.error("db get failed", e);
                        throw new RuntimeException(e);
                    }
                    totalCount.addAndGet(1);
                }
            });
            if (processCount == 0) {
                processCount = totalCount.intValue();
            }
            record.processCount.addAndGet(processCount);
            addToBatchSavePool(new MysqlBatchSaveEvent(params.targetResource.getJdbcTool(), record, sql, batchList, processCount));
            if (record.targetCount.intValue() >= record.totalCount.intValue()) {
                record.finished = true;
            }
        }
    }

}
