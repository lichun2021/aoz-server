package com.camelgames.doomsdayserver.merge.service;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.PushToken;
import com.camelgames.doomsdayserver.bean.StartupShieldConfig;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserTDEndless;
import com.camelgames.doomsdayserver.bean.UserTag;
import com.camelgames.doomsdayserver.bean.UserTdEndlessScore;
import com.camelgames.doomsdayserver.bean.activity.user.UserWorldBossActivity;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoMerge;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.bean.TableObject;
import com.camelgames.doomsdayserver.merge.bean.workingservers.WorkingGroupConfigKeyConstants;
import com.camelgames.doomsdayserver.merge.record.ClassRecord;
import com.camelgames.doomsdayserver.merge.record.TableRecord;
import com.camelgames.doomsdayserver.merge.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.merge.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.merge.service.modifier.AllianceModifier;
import com.camelgames.doomsdayserver.merge.service.modifier.EntryModifier;
import com.camelgames.doomsdayserver.merge.service.modifier.EquipModifer;
import com.camelgames.doomsdayserver.merge.service.modifier.HeroSkillModifer;
import com.camelgames.doomsdayserver.merge.service.modifier.MailModifier;
import com.camelgames.doomsdayserver.merge.service.modifier.UserModifier;
import com.camelgames.doomsdayserver.merge.service.modifier.UserWorldBossActivityModifier;
import com.camelgames.doomsdayserver.merge.tools.DBUtil;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.service.mod.ModUserOnline;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.MysqlStorageProvider;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

public class MergeTask {

    public static final int STATUS_NOT_START = 0;
    public static final int STATUS_PREPARING = 1;
    public static final int STATUS_COPYTABLE = 2;
    public static final int STATUS_SUCCESS = 3;
    public static final int STATUS_FAILED = 4;

    private MergeParams mergeParams;

    private List<ClassRecord> allClasses;
    private List<ClassRecord> waitClassList;
    // private CopyOnWriteArrayList<ClassRecord> finishedClassList;
    private CopyOnWriteArraySet<Class> finishedClassSet;
    UserModifier userModifier;
    AllianceModifier allianceModifier;
    UserWorldBossActivityModifier userWorldBossModifier;
    List<EntryModifier> modifyList;

    private int status = STATUS_NOT_START;

    private String errorMessage = null;
    private Date startTime, endTime;

    public MergeTask(MergeParams mergeParams) {
        this.mergeParams = mergeParams;
        allClasses = new ArrayList<ClassRecord>();
        finishedClassSet = new CopyOnWriteArraySet<Class>();
    }

    public MergeTask() {
        allClasses = new ArrayList<ClassRecord>();
    }

    //    public void addClass(Class classObject, OwnerType ownerType, boolean isArray, boolean clearKey) {
    //        ClassRecord record = new ClassRecord();
    //        record.clasz = classObject;
    //        record.clearKey = clearKey;
    //        record.ownerType = ownerType;
    //        allClasses.add(record);
    //    }

    public void addClass(Class classObject, OwnerType ownerType, boolean isArray, boolean clearKey, List<Class> preClasz, boolean supportBatch) {
        ClassRecord record = new ClassRecord();
        record.clasz = classObject;
        record.clearKey = clearKey;
        record.preClasz = preClasz;
        record.supportBatch = supportBatch;
        record.ownerType = ownerType;

        allClasses.add(record);
    }

    public void addTable(String tableName, OwnerType ownerType, String idColumn, String[] owners, boolean clearKey, boolean supportBatch) {
        TableRecord record = new TableRecord();
        TableObject tabObject = new TableObject();
        tabObject.tableName = tableName;
        tabObject.idColumn = idColumn;
        tabObject.ownerIds = owners;
        record.tableObj = tabObject;
        record.clearKey = clearKey;
        record.supportBatch = supportBatch;
        record.ownerType = ownerType;
        allClasses.add(record);
    }

    private ClassRecord selectClassRecord() {
        for (ClassRecord r : waitClassList) {
            if (r.preClasz == null || r.preClasz.size() == 0) {
                return r;
            } else if (finishedClassSet.containsAll(r.preClasz)) {
                return r;
            }

        }
        return null;
    }

    // private void checkTaskStatus(Map<Future, ClassRecord> futureMap) {
    // List<Future> removeList = new ArrayList<Future>();
    // for (Future f : futureMap.keySet()) {
    // try {
    // f.get(50, TimeUnit.MILLISECONDS);
    // removeList.add(f);
    // } catch (InterruptedException e) {
    // } catch (ExecutionException e) {
    // ClassRecord record = futureMap.get(f);
    // LoggerService.error(record.getClassName() + " process error!", e);
    // this.end(STATUS_FAILED, "处理class " + record.getClassName() + "遇到问题!");
    // } catch (TimeoutException e) {
    // }
    // }
    // for (Future f : removeList) {
    // futureMap.remove(f);
    // }
    // }

    public void exec() {
        start();
        initDataSource();
        checkBeforeMergeNecessary();
        if (isFinished()) {
            releaseDataSource();
            return;
        }
        // 获取被过滤掉的uid
        LoggerService.debug("init modifier start!");
        initFilter();
        LoggerService.debug("init allianceId success!");

        for (ClassRecord record : allClasses) {
            record.userModifier = userModifier;
            record.allianceModifier = allianceModifier;
            record.customModifiers = this.modifyList;
        }
        doPrepare();
        if (isFinished()) {
            this.releaseDataSource();
            return;
        }

        doCopyTable();
        releaseDataSource();
        LoggerService.debug("finished! source {} target {}",
                this.mergeParams.sourceResource.getServerId(), this.mergeParams.targetResource.getServerId());
        if (this.isFinished() && this.status == STATUS_SUCCESS) {
            // update 单点
        }
    }

    private void start() {
        this.status = STATUS_PREPARING;
        this.startTime = new Date();
    }

    private void end(int status, String message) {
        this.status = status;
        this.errorMessage = message;
        this.endTime = new Date();
    }

    private void initDataSource() {
        try {
            mergeParams.sourceResource.getJdbcTool();
            LoggerService.debug("init dbsource success!");
            mergeParams.targetResource.getJdbcTool();
            LoggerService.debug("init dbtarget success!");

        } catch (Exception e) {
            LoggerService.error("init datasource error!", e);
            this.end(STATUS_FAILED, "初始化数据连接错误" + e.toString());
        }
    }

    private void releaseDataSource() {

    }

    private void initFilter() {
        userModifier = new UserModifier();
        allianceModifier = new AllianceModifier();
        try {
            userModifier.init(mergeParams);
        } catch (Exception e) {
            LoggerService.error("UserModifier init error!", e);
            this.end(STATUS_FAILED, "UserModifier初始化失败" + e.toString());
        }
        allianceModifier.init(mergeParams);

        modifyList = new ArrayList<EntryModifier>();
        userWorldBossModifier = new UserWorldBossActivityModifier();
        modifyList.add(new EquipModifer());
        modifyList.add(new MailModifier());
        modifyList.add(new HeroSkillModifer());
        modifyList.add(userWorldBossModifier);
        for (EntryModifier modifier : modifyList) {
            modifier.init(mergeParams);
        }
    }

    private void clearUserData() {
        ClassRecord currentRecord = null;
        try {
            List<Long> inTargetUserIds = this.userModifier.getMergeUsers();
            LoggerService.debug(" start clear target server userData usercount=" + inTargetUserIds.size() + " uid:" + JsonUtils.toString(inTargetUserIds));
            if (inTargetUserIds.size() > 0) {
                String idStr = MergeServiceManager.JoinListToString(inTargetUserIds, ",");
                for (ClassRecord classRecord : allClasses) {
                    LoggerService.debug("clear target server userData start class=" + classRecord.getClassName());
                    long startTime = Time.nowLong();
                    currentRecord = classRecord;
                    StringBuilder sb = new StringBuilder();
                    if (classRecord instanceof TableRecord) {
                        if (classRecord.ownerType == OwnerType.User) {
                            TableRecord tableRecord = (TableRecord) classRecord;
                            //临时注释掉,避免错删支付记录，如果合服失败可手动查询
                            //select min(id) from payment_record where game_order_id in( select game_order_id from(select game_order_id, count(*) c from payment_record group by game_order_id) a where c>1)  group by game_order_id                        	 
                            if (!StringUtils.equals(tableRecord.tableObj.tableName, "payment_record")) {
                                sb.append("delete  from ").append(tableRecord.tableObj.tableName).append(" where ");
                                int i = 0;
                                for (String field : tableRecord.tableObj.ownerIds) {
                                    if (i++ == 1) {
                                        sb.append("or ");
                                    }
                                    sb.append(field).append(" in (").append(idStr).append(") ");
                                }
                            }
                        } else {
                            continue;
                        }
                    } else {
                        if (classRecord.clasz == PushToken.class) {
                            PushToken pt = new PushToken();
                            sb.append("delete from " + pt.getEntryTableName() + " where " + pt.getSqlOwnerFields()[0] + " in (").append(idStr).append(") ");
                        } else if (classRecord.clasz != null && classRecord.clasz == AllianceMember.class) {
                            sb.append("delete from alliance_member where user_id in (").append(idStr).append(") ");
                        } else if (classRecord.ownerType == OwnerType.User) {
                            String[] fields = MysqlStorageProvider.getOwnerFields(classRecord.clasz);
                            sb.append("delete  from ").append(EntryObject.getEntryObjectTableName(classRecord.clasz)).append(" where ");
                            int i = 0;
                            for (String field : fields) {
                                if (i++ == 1) {
                                    sb.append("or ");
                                }
                                sb.append(field).append(" in (").append(idStr).append(") ");
                            }
                        }
                    }
                    if (sb.length() > 0) {
                        int count = this.mergeParams.targetResource.getJdbcTool().executeUpdate(sb.toString(), new Object[] {});
                        LoggerService.debug(" clear target server userData, time=" + (Time.nowLong() - startTime) + " table:+" + classRecord.getClassName()
                                + " count=" + count);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("clear target server userData error! class=" + currentRecord == null ? "" : currentRecord.getClassName(), e);
            this.end(STATUS_FAILED, "数据库表结构检查错误!class=" + currentRecord == null ? "" : currentRecord.getClassName());
        }

    }
    private void clearAllianceData() {
        ClassRecord currentRecord = null;
        try {
            List<Long> inTargetAllianceIds =this.allianceModifier.getAllianceList();
            LoggerService.debug(" start clear target server allianceData alliancecount=" + inTargetAllianceIds.size() + " uid:" + JsonUtils.toString(inTargetAllianceIds));
            if (inTargetAllianceIds.size() > 0) {
                String allianceIdStr = MergeServiceManager.instance.JoinListToString(inTargetAllianceIds, ",");
                for (ClassRecord classRecord : allClasses) {
                    if(classRecord instanceof TableRecord){
                        continue;
                    }
                    LoggerService.debug("clear target server allianceData start class=" + classRecord.getClassName());
                    long startTime = Time.nowLong();
                    currentRecord = classRecord;
                    StringBuilder sb = new StringBuilder();
                    if (classRecord.ownerType == OwnerType.Alliance) {
                        String[] fields = MysqlStorageProvider.getOwnerFields(classRecord.clasz);
                        sb.append("delete  from ").append(EntryObject.getEntryObjectTableName(classRecord.clasz)).append(" where ");
                        int i = 0;
                        for (String field : fields) {
                            if (i++ == 1) {
                                sb.append("or ");
                            }
                            sb.append(field).append(" in (").append(allianceIdStr).append(") ");
                        }
                    }
                    if (sb.length() > 0) {
                        int count = this.mergeParams.targetResource.getJdbcTool().executeUpdate(sb.toString(), new Object[] {});
                        LoggerService.debug(" clear target server allianceData, time=" + (Time.nowLong() - startTime) + " table:+" + classRecord.getClassName() + " count=" + count);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("clear target server allianceData error! class=" + currentRecord == null ? "" : currentRecord.getClassName(), e);
            this.end(STATUS_FAILED, "数据库表结构检查错误!class=" + currentRecord == null ? "" : currentRecord.getClassName());
        }

    }

    private String getSqlObjectIdColumn(Class clazz) {
        try {
            EntryObject obj = (EntryObject) clazz.getConstructor(new Class[0]).newInstance(new Object[0]);
            return ((SqlObject) obj).getEntryObjectIdColunm();
        } catch (Exception e) {
            LoggerService.error(clazz.getName() + "没有实现无参数构造方法，也许要问题，需要请开发人员确认一下", e);
            return null;
        }
    }
    private void checkDuplicatedId() {
        if (isFinished()) {
            return;
        }
        ClassRecord currentRecord = null;
        try {
            for (ClassRecord classRecord : allClasses) {
                if(classRecord instanceof TableRecord){
                    continue;
                }
                if (!(classRecord.ownerType == OwnerType.None)) { //只有非user_id或者alliance_id的表才会有id冲突的可能性
                    continue;
                }
                if (classRecord.clearKey) { //自动重置主键的类不存在id冲突可能
                    continue;
                }
                LoggerService.debug("check duplicatedId  class=" + classRecord.getClassName());
                long startTime = Time.nowLong();
                currentRecord = classRecord;
                String idColumn = getSqlObjectIdColumn(classRecord.clasz);
                String sql = "select " + idColumn + " from " + EntryObject.getEntryObjectTableName(classRecord.clasz);
                Set<String> sourceIdSets = getClassIdSet(mergeParams.sourceResource.getJdbcTool().getJdbcTemplate(), idColumn, sql);
                Set<String> targetIdSets = getClassIdSet(mergeParams.targetResource.getJdbcTool().getJdbcTemplate(), idColumn, sql);
                for (String id : sourceIdSets) {
                    if (targetIdSets.contains(id)) {
                        LoggerService.error(
                                "check duplicated id error!duplicated id= " + id + " class=" + (currentRecord == null ? "" : currentRecord.getClassName()));
                        this.end(STATUS_FAILED, "发现有重复ID的数据表 class=" + currentRecord.getClassName() + ",id=" + id);
                        return;
                    }
                }
                LoggerService.debug(
                        " finish check duplicated ids, time=" + (Time.nowLong() - startTime) + " table:+" + classRecord.getClassName());
            }
        } catch (Exception e) {
            LoggerService.error("check duplicated id error!class=" + currentRecord == null ? "" : currentRecord.getClassName(), e);
            this.end(STATUS_FAILED, "数据库检查重复ID错误!class=" + currentRecord == null ? "" : currentRecord.getClassName());
        }
    }

    private Set<String> getClassIdSet(JdbcTemplate jdbcTemplate, final String idColumn, String sql) {
        final Set<String> idSet = new HashSet<>();
        jdbcTemplate.query(sql, new ResultSetExtractor() {
            
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    idSet.add(rs.getObject(idColumn).toString());
                }
                return null;
            }
        });
        return idSet;
    }
    /**
     * 对目标数据库结构进行合法性检查 获取源数据库的表行数，以便估算进度
     */
    private void doPrepare() {
        this.status = STATUS_PREPARING;
        clearUserData();
        clearAllianceData();
        checkDuplicatedId();
        if (isFinished()) {
            return;
        }
        ClassRecord currentRecord = null;
        try {
            for (ClassRecord classRecord : allClasses) {
                currentRecord = classRecord;
                if (classRecord instanceof TableRecord) {

                } else {
                    // 这个主要是校验target库的对应表结构是否合法，不合法会直接报错
                    this.mergeParams.targetResource.getJdbcTool().get(currentRecord.clasz, 0);
                }
            }
        } catch (Exception e) {
            LoggerService.error("target table structure check error! class=" + currentRecord.getClassName(), e);
            this.end(STATUS_FAILED, "数据库表结构检查错误!class=" + currentRecord.getClassName());
        }

        try {
            for (ClassRecord classRecord : allClasses) {
                currentRecord = classRecord;
                classRecord.totalCount = new AtomicInteger();
                int count = 0;
                if (currentRecord.ownerType == OwnerType.User) {
                    count = userModifier.getUserCount();

                } else if (currentRecord.ownerType == OwnerType.Alliance) {
                    count = allianceModifier.getAllianceCount();
                } else {

                    count = DBUtil.getRowCount(this.mergeParams.sourceResource.getJdbcTool(), classRecord);
                }
                LoggerService.debug("get source   class=" + classRecord.getClassName() + ",count=" + count);
                classRecord.totalCount.addAndGet(count);

            }
        } catch (Exception e) {
            LoggerService.error("get table row count error!class=" + currentRecord.getClassName(), e);
            this.end(STATUS_FAILED, "获取数据库表行数错误!class=" + currentRecord.getClassName());
        }
    }

    private void copySingleTable(ClassRecord record) {
        try {
            LoggerService.debug("start " + record.getClassName());
            record.startTime = new Date();
            record.success = false;
            record.processCount = new AtomicInteger();
            record.targetCount = new AtomicInteger();
            DBUtil.copyRecordBatch(mergeParams, record);
            if (Thread.interrupted()) {
                LoggerService.debug("copy class " + record.getClassName() + " is interrupted!");
                record.endTime = new Date();
                record.success = false;
                return;
            }

            finishedClassSet.add(record.clasz);
            LoggerService.debug("end " + record.getClassName());
            record.endTime = new Date();
            record.success = true;
        } catch (RuntimeException e) {
            LoggerService.error("copy class " + record.getClassName() + " error!", e);
            throw e;
        }
    }

    protected void doCopyTable() {
        this.status = STATUS_COPYTABLE;
        Map<Future, ClassRecord> futureMap = new HashMap<Future, ClassRecord>();
        waitClassList = new ArrayList<ClassRecord>(allClasses);
        while (futureMap.size() + waitClassList.size() > 0) {
            checkTaskStatus(futureMap);
            if (this.isFinished()) {
                break;
            }
            final ClassRecord record = selectClassRecord();
            if (record == null) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {

                }
                continue;
            }
            Future future = ScheduleEventManager.instance.exeuteEventWithComplate(new CopyClassRecordEvent(record));
            LoggerService.debug(" add new table running table:" + record.getClassName());
            waitClassList.remove(record);
            futureMap.put(future, record);
        }

        LoggerService.debug("table copy finished...");
        if (!isFinished()) {
            if (waitClassList.size() != 0) {
                StringBuilder sb = new StringBuilder();
                for (ClassRecord r : waitClassList) {
                    sb.append(r.getClassName()).append(",");
                }
                this.end(STATUS_FAILED, sb.toString() + " not finished!");
                LoggerService.debug("table copy end not finished:" + sb.toString() + " not finished!");
            } else {
                if (finishedClassSet.size() == this.allClasses.size()) {
                    boolean isFinished= true;
                    for (ClassRecord r : allClasses) {
                        if(!r.finished){
                            isFinished=false;
                        }
                    }
                   if(!isFinished){
                        this.end(STATUS_FAILED, " not finished!");
                        LoggerService.error("merge all class end. the finished is false");
                   
                   }else{
                        processTargetAllianceBuilding();
                        processTargetCityNode();
                        clearKingdomOfficer();
                        clearViceCityInfo();
                        clearTargetUserTag();
                        clearTdEndlessScore();
                        clearUserWorldBossHistory();
                        initTargetMergeTime();
                        processActivityDB();
                        processAlliBattleDB();
                        processSpaceWarDB();
                        processAlliVsDB();
                        processSsoUser();
                        processModUser();
                    //    processUserSyncSysMail();
                        processSurvialWarDB();
                        processKingdomInfoMerge();
                        this.end(STATUS_SUCCESS, " merge finished!");
                    }
                }

            }
        }
    }

    private void clearUserWorldBossHistory() {
        JdbcDBTool dbTool = mergeParams.targetResource.getJdbcTool();
        Map<Integer, Integer> typeNumberMap = this.userWorldBossModifier.getTargetTypeNumberMap();
        for (Entry<Integer, Integer> entry : typeNumberMap.entrySet()) {
            int activityType = entry.getKey();
            int num = entry.getValue();
            dbTool.executeUpdate("delete from " + UserWorldBossActivity.EntryTableName + " where activity_type=? and num<>?",
                    new Object[] { activityType, num });
            LoggerService.debug("delete UserWorldBossActivity type={} num<>{} ", activityType, num);
        }
    }

    private void clearTdEndlessScore() {
        JdbcDBTool dbTool = mergeParams.targetResource.getJdbcTool();
        //清除所有周排名的领奖记录
        dbTool.executeUpdate("update " + UserTDEndless.EntryTableName + " set weekrank_reward=0 ", new Object[] {});

        //删除本周以前的所有历史记录
        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        weekStartTime -= 24 * 3600; //这个主要是考虑测试服务器的时差问题
        dbTool.executeUpdate("delete from " + new UserTdEndlessScore().getEntryTableName() + " where week_start_time < ?", new Object[] { weekStartTime });
    }

    private void checkTaskStatus(Map<Future, ClassRecord> futureMap) {
        List<Future> removeList = new ArrayList<Future>();
        for (Future f : futureMap.keySet()) {
            try {
                f.get(100, TimeUnit.MILLISECONDS);
                removeList.add(f);
                ClassRecord record = futureMap.get(f);
                LoggerService.debug("table finished add to finishedList2 record :" + record.getClassName());
            } catch (InterruptedException e) {
            } catch (ExecutionException e) {
                ClassRecord record = futureMap.get(f);
                LoggerService.error(record.getClassName() + " process error!", e);
                this.end(STATUS_FAILED, "处理class " + record.getClassName() + "遇到问题!");
            } catch (TimeoutException e) {
            }
        }
        for (Future f : removeList) {
            if (!futureMap.get(f).finished) {
                futureMap.get(f).finished = true;
            }
            futureMap.remove(f);
        }
    }

    private String getStatusStr() {
        return getStrByStatus(this.status);
    }


    private String getStrByStatus(int status) {
        switch (status) {
        case STATUS_NOT_START:
            return "未开始";
        case STATUS_PREPARING:
            return "准备阶段";
        case STATUS_COPYTABLE:
            return "数据库拷贝";
        case STATUS_FAILED:
            return "合服失败";
        case STATUS_SUCCESS:
            return "合服成功";
        }
        return "未定义状态";
    }

    /**
     * 通过map形式返回当前任务的状态
     * 
     * @return
     */
    public Map getStatusMap(boolean detail) {
        Map m = new HashMap();
        m.put("task_status", getStatusStr());
        if (this.startTime != null) {
            m.put("start_time", startTime.toString());
        }
        if (isFinished()) {
            m.put("end_time", endTime.toString());
            if (this.status == STATUS_FAILED) {
                m.put("msg", this.errorMessage);
            }
        }

        if (this.status != STATUS_NOT_START) {
            List<Map> classDatas = new ArrayList<Map>();
            int totalRow = 0, processRow = 0, targetRow = 0;
            for (ClassRecord r : this.allClasses) {
                if (r.finished && !detail) {
                    continue;
                }
                Map recordMap = new HashMap();
                totalRow += r.totalCount.intValue();
                recordMap.put("total_row", r.totalCount.intValue());
                processRow += r.processCount.intValue();
                recordMap.put("process_row", r.processCount.intValue());
                targetRow += r.targetCount.intValue();
                recordMap.put("target_row", r.targetCount.intValue());
                recordMap.put("class", r.getClassName());
                recordMap.put("finished", r.finished);
                classDatas.add(recordMap);
            }
            m.put("classes", classDatas);
            m.put("total_row", totalRow);
            m.put("process_row", processRow);
            m.put("target_row", targetRow);
        }
        return m;
    }

    public boolean isFinished() {
        return this.status == STATUS_FAILED || this.status == STATUS_SUCCESS;
    }

    public String getAllClassRecordStr() {
        StringBuilder sb = new StringBuilder();
        for (ClassRecord record : allClasses) {
            sb.append(record.toString());
            sb.append("\n");
        }
        return sb.toString();
    }

    public String getAllClassRecordDebugStr() {
        StringBuilder sb = new StringBuilder();
        for (ClassRecord record : allClasses) {
            if (record.clasz != null) {
                sb.append(record.toDebugString());
                sb.append("\n");
            }
        }
        sb.append("\n");
        return sb.toString();
    }

    public class CopyClassRecordEvent extends ScheduleEvent {
        ClassRecord record;

        public CopyClassRecordEvent(ClassRecord record) {
            this.record = record;

        }

        @Override
        public void exec() {
            try {
                LoggerService.debug("start " + record.getClassName());
                record.startTime = new Date();
                record.success = false;
                record.processCount = new AtomicInteger();
                record.targetCount = new AtomicInteger();
                DBUtil.copyRecordBatch(mergeParams, record);
                if (Thread.interrupted()) {
                    LoggerService.debug("copy class " + record.getClassName() + " is interrupted!");
                    record.endTime = new Date();
                    record.success = false;
                    record.finished = true;
                    return;
                }
                finishedClassSet.add(record.clasz);
                LoggerService.debug("end " + record.getClassName());
                record.endTime = new Date();
                record.finished = true;
                if (record.targetCount.get() > record.totalCount.get()) {
                    record.success = true;
                }

            } catch (RuntimeException e) {
                LoggerService.error("copy class " + record.getClassName() + " error!", e);
                throw e;
            }

        }

    }

    public void processKingdomInfoMerge() {
        List<KingdomInfo> kings = mergeParams.sourceResource.getJdbcTool().queryList("select * from " + KingdomInfo.EntryTableName, KingdomInfo.class,
                new Object[] {});
        for (KingdomInfo king : kings) {
            if (king.isCrossWar()) {
                continue;
            }
            KingdomInfoMerge merge = new KingdomInfoMerge();
            merge.setKingId(king.getKingId());
            merge.setKingTime(king.getKingTime());
            merge.setMergeServerId(mergeParams.sourceResource.getServerId());
            mergeParams.targetResource.getJdbcTool().save(merge);
        }
    }

    /**
     * 处理联盟建筑
     */
    public void processTargetAllianceBuilding() {
        Map<Long, Integer> alliFlagNumMap = Maps.newHashMap();
        Map<Long, Integer> alliFlagScoreMap = Maps.newHashMap();
        JdbcDBTool dbTool = mergeParams.targetResource.getJdbcTool();
        List<Map> resultMap = dbTool.getList("select alliance_id as a, count(1) as c from " + new AllianceBuildingInfo().getEntryTableName() + " where gid=" + GlobalType.mapAllianceFlag.getId()
                + " group by alliance_id", new Object[] {});
        for (Map resultItem : resultMap) {
            long id = (Long) resultItem.get("a");
            long count = (Long) resultItem.get("c");

            alliFlagNumMap.put(id, (int) count);

            int score = 0;
            for (int i = 0; i < count; i++) {
                score += Math.min(4000, 100 + 30 * i) * 5;
            }
            alliFlagScoreMap.put(id, score);
        }
        List<Long> destoryAllis = dbTool.getJdbcTemplate().queryForList("select alliance_id from " + AllianceBuildingInfo.EntryTableName + " where gid=" + GlobalType.mapAllianceCity
                        .getId() + " and demolished=0", Long.class);
        for (long allianceId : destoryAllis) {
            int score = 1200;
            if (alliFlagScoreMap.containsKey(allianceId)) {
                score += alliFlagScoreMap.get(allianceId);
            }
            alliFlagScoreMap.put(allianceId, score);
        }
        LoggerService.debug("process target alliance flag num   : " + JsonUtils.toString(alliFlagNumMap));
        LoggerService.debug("process target alliance flag score : " + JsonUtils.toString(alliFlagNumMap));
        for (Entry<Long, Integer> ent : alliFlagScoreMap.entrySet()) {
            dbTool.executeUpdate("update " + AllianceInfo.EntryTableName + " set score=score+? where id=?", new Object[] { ent.getValue(), ent.getKey() });
        }
        long now = Time.nowLong();
        dbTool.executeUpdate("update " + AllianceInfo.EntryTableName + " set flag_init_time=?, flag_next_time=0 where id>0;", new Object[] { now });
        dbTool.executeUpdate("delete from " + new AllianceBuildingInfo().getEntryTableName() + " where gid=? and id>0;", new Object[] { GlobalType.mapAllianceFlag.id() });
        dbTool.executeUpdate("update " + new AllianceBuildingInfo().getEntryTableName() + " set demolished=1 where id>0;", new Object[] {});
        List<Long> times = dbTool.getJdbcTemplate().queryForList("select long_value1 from system_conf where `name` = 'server_merge_time';", Long.class);
        if (times.size() > 0) {
            dbTool.executeUpdate("update system_conf set long_value1=? where `name`= 'server_merge_time';", new Object[] { now });
        } else {
            dbTool.executeUpdate("insert into system_conf (`name`, `long_value1`) VALUES ('server_merge_time', ?);", new Object[] { now });
        }
    }

    /**
     * 处理玩家主城
     */
    public void processTargetCityNode() {
        JdbcDBTool dbTool = mergeParams.targetResource.getJdbcTool();
        dbTool.executeUpdate("update " + UserInfo.EntryTableName + " set city_node=-1 where id>0;", new Object[] {});
    }

    public void clearKingdomOfficer() {
        JdbcDBTool dbTool = mergeParams.targetResource.getJdbcTool();
        dbTool.executeUpdate("update kingdom_war set last_kingdom_info=0 where id=0;", new Object[] {});
        dbTool.executeUpdate("delete from city_buff where gid=" + GlobalType.itemTitlePresident.id() + ";", new Object[] {});
    }

    public void clearViceCityInfo() {
        JdbcDBTool dbTool = mergeParams.targetResource.getJdbcTool();
        dbTool.executeUpdate("delete from vice_city_war where id > 0", new Object[] {});
        dbTool.executeUpdate("delete from vice_city_chief", new Object[] {});
        dbTool.executeUpdate("delete from city_buff where gid=" + GlobalType.itemTitleGovernor.id() + ";", new Object[] {});
    }

    public void clearTargetUserTag() {
        JdbcDBTool dbTool = mergeParams.targetResource.getJdbcTool();
        dbTool.executeUpdate("delete from " + UserTag.EntryTableName + " where id > 0", new Object[] {});
    }

    public void initTargetMergeTime() {
        JdbcDBTool dbTool = mergeParams.targetResource.getJdbcTool();
        int count = dbTool.getJdbcTemplate().queryForInt("select count(1) from system_conf where name='server_merge_time'");
        if (count == 0) {
            dbTool.executeUpdate("insert into system_conf (name, long_value1, string_value1, int_value1, text_value1) values ('server_merge_time', " + Time.nowLong() + ", '', 0, '')", new Object[] {});
        } else {
            dbTool.executeUpdate("update system_conf set long_value1=" + Time.nowLong() + " where name='server_merge_time'", new Object[] {});
        }

        StartupShieldConfig config = new StartupShieldConfig();
        config.setCreateTime(Time.nowLong());
        config.setValid(true);
        config.setDuration(6 * Time.Hour);
        dbTool.save(config);
//        dbTool.executeUpdate("update system_conf set int_value1=? where name='shield_update_time'", new Object[] {3600001});
      

    }

    private void processActivityDB() {
        LoggerService.debug("update activity info start...");
        JdbcDBTool dbTool = DBManager.instance.getOtherJdbcDBTool(WorkingGroupConfigKeyConstants.activityServer);
        if (dbTool != null) {
            dbTool.executeUpdate("delete from server_open_cross_kingdom_war where server_id=" + mergeParams.sourceResource.getServerId(), new Object[] {});
            dbTool.executeUpdate("delete from server_open_cross_kingdom_war where server_id=" + mergeParams.targetResource.getServerId(), new Object[] {});
            dbTool.executeUpdate("delete from server_open_space_war where server_id=" + mergeParams.sourceResource.getServerId(), new Object[] {});
            dbTool.executeUpdate("delete from server_open_space_war where server_id=" + mergeParams.targetResource.getServerId(), new Object[] {});
            dbTool.executeUpdate("update ban_user set server_id=" + mergeParams.targetResource.getServerId() + " where id>0 and server_id=" + mergeParams.sourceResource.getServerId(),
                    new Object[] {});
            LoggerService.debug("update activity info end...");
        }else{
            LoggerService.debug("update activity info  dbtool is null ");
        }
    }

    private void processAlliBattleDB() {
        LoggerService.debug("update alliance war info start...");
        JdbcDBTool dbTool = DBManager.instance.getOtherJdbcDBTool(WorkingGroupConfigKeyConstants.alliancewarServers);
        if (dbTool != null) {
            dbTool.executeUpdate("update cross_alliance set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0",
                    new Object[] {});
            dbTool.executeUpdate("update cross_user set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0",
                    new Object[] {});
            dbTool.executeUpdate("update alli_battle set attack_server_id=" + mergeParams.targetResource.getServerId() + " where attack_server_id=" + mergeParams.sourceResource.getServerId()
                    + " and id>0", new Object[] {});
            dbTool.executeUpdate("update alli_battle set defend_server_id=" + mergeParams.targetResource.getServerId() + " where defend_server_id=" + mergeParams.sourceResource.getServerId()
                    + " and id>0", new Object[] {});
            LoggerService.debug("update alliance war info end...");
        }else{
            LoggerService.debug("update alliance war info dbtool is null...");
        }
    }

    private void processSpaceWarDB() {
        LoggerService.debug("update space war info start...");
        JdbcDBTool dbTool = DBManager.instance.getOtherJdbcDBTool(WorkingGroupConfigKeyConstants.kingdomwarServers);
        if (dbTool != null) {
            dbTool.executeUpdate("update space_alliance set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
                    new Object[] {});
            dbTool.executeUpdate("update space_user set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
                    new Object[] {});
            //            dbTool.executeUpdate("update legend_alli_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
            //                    new Object[] {});
            //            dbTool.executeUpdate("update legend_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
            //                    new Object[] {});
            //            dbTool.executeUpdate("update expedition_alli_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
            //                    new Object[] {});
            //            dbTool.executeUpdate("update expedition_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
            //                    new Object[] {});
            //            dbTool.executeUpdate("update cross_kingdom_server_ext set open_cross_war=0, pool='' where id=" + mergeParams.sourceResource.getServerId(), new Object[] {});
            //            dbTool.executeUpdate("update cross_kingdom_server_ext set open_cross_war=0, pool='' where id=" + mergeParams.targetResource.getServerId(), new Object[] {});
            dbTool.executeUpdate("update space_server_ext set open=0, pool='' where id=" + mergeParams.sourceResource.getServerId(), new Object[] {});
            dbTool.executeUpdate("update space_server_ext set open=0, pool='' where id=" + mergeParams.targetResource.getServerId(), new Object[] {});
            dbTool.executeUpdate("delete from revenge_war where (atk_svr=" + mergeParams.sourceResource.getServerId() + " or def_svr=" + mergeParams.sourceResource.getServerId() + ") and id>0",
                    new Object[] {});
            dbTool.executeUpdate("delete from revenge_war where (atk_svr=" + mergeParams.targetResource.getServerId() + " or def_svr=" + mergeParams.targetResource.getServerId() + ") and id>0",
                    new Object[] {});
            dbTool.executeUpdate("delete from revenge_enemy where (atk_svr=" + mergeParams.sourceResource.getServerId() + " or def_svr=" + mergeParams.sourceResource.getServerId() + ") and id>0",
                    new Object[] {});
            dbTool.executeUpdate("delete from revenge_enemy where (atk_svr=" + mergeParams.targetResource.getServerId() + " or def_svr=" + mergeParams.targetResource.getServerId() + ") and id>0",
                    new Object[] {});

            dbTool.executeUpdate("update cross_star_alli_rank set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() + " and id>0;", new Object[] {});
            dbTool.executeUpdate("update cross_star_user_rank set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() + " and id>0;", new Object[] {});

            // 修改远征竞猜
            dbTool.executeUpdate("update expedition_war_bet set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() + " and ret_flag =0;", new Object[] {});
            // 修改团购活动用户联盟信息
            dbTool.executeUpdate("update group_purchasing_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() + " and id>0;", new Object[] {});
            dbTool.executeUpdate("update group_purchasing_alli_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() + " and id>0;", new Object[] {});
            //修改gvg 远征蛮荒活动 userinfo
            dbTool.executeUpdate("update valley_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update three_kingdom_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update legend_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update expedition_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update royal_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            LoggerService.debug("update space war info end...");
        }else{
            LoggerService.debug(" update space war info dbtool is null ...");
        }
    }

    private void processAlliVsDB() {
        LoggerService.debug("update AlliVs info start...");
//        JdbcDBTool dbTool = DBManager.instance.getOtherJdbcDBTool(WorkingGroupConfigKeyConstants.championServers);
//        if (dbTool != null) {
//            dbTool.executeUpdate("update allivs_alliance set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
//                    new Object[] {});
//            dbTool.executeUpdate("update allivs_user set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
//                    new Object[] {});
//            dbTool.executeUpdate("update allivs_troop set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
//                    new Object[] {});
//            dbTool.executeUpdate("update allivs_team set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
//                    new Object[] {});
//            dbTool.executeUpdate("update allivs_round_result set server_id=" + mergeParams.targetResource.getServerId() + " where server_id=" + mergeParams.sourceResource.getServerId() + " and id>0;",
//                    new Object[] {});
//            dbTool.executeUpdate("update allivs_round set attack_server_id=" + mergeParams.targetResource.getServerId() + " where attack_server_id=" + mergeParams.sourceResource.getServerId()
//                    + " and id>0;", new Object[] {});
//            dbTool.executeUpdate("update allivs_round set defend_server_id=" + mergeParams.targetResource.getServerId() + " where defend_server_id=" + mergeParams.sourceResource.getServerId()
//                    + " and id>0;", new Object[] {});
//            LoggerService.debug("update AlliVs info end...");
//        }else{
//            LoggerService.debug("update AlliVs info dbTool is null");
//        }
    }

    private List<Long> getAllUserIdFromSSO(int serverId) {
        JdbcDBTool dbTool = DBManager.instance.getDbTool();
      
        List<Long> uids = (List<Long>) dbTool.getJdbcTemplate().query("select id from user_account where server_id=" + serverId, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException {
                List<Long> uids = new ArrayList<Long>();
                while (rs.next()) {
                    uids.add(rs.getLong("id"));
                }
                return uids;
            }
        });
      return uids;      
    }

    @SuppressWarnings({ "unchecked" })
    private void processSsoUser() {
        LoggerService.debug("update sso user info start...");
        JdbcDBTool dbTool = DBManager.instance.getDbTool();
        if (dbTool != null) {           
            LoggerService.debug("update sso alliance info start...");
            int count = dbTool.executeUpdate("update alliance_info set server_id =? where server_id=? and id>0;",
                    new Object[] {mergeParams.targetResource.getServerId(),mergeParams.sourceResource.getServerId()});
            LoggerService.debug("update sso alliance info end count="+count);
            dbTool.executeUpdate("UPDATE `server_info` SET `king_name`='', `kingdom_name`='', `kingdom_flag`=0 , `merge_server_id`=? WHERE `id`=?",
                    new Object[] {mergeParams.targetResource.getServerId(),mergeParams.sourceResource.getServerId()});
            //设置第二次合服的server的mergerserverId
            try {
                List<Integer> oldMergeServer = getServerIdByMergerId(mergeParams.sourceResource.getServerId());
                if (oldMergeServer.size() > 0) {
                    for (int val : oldMergeServer) {
                        dbTool.executeUpdate("UPDATE `server_info` SET `king_name`='', `kingdom_name`='', `kingdom_flag`=0 , `merge_server_id`=? WHERE `id`=?",
                                new Object[] { mergeParams.targetResource.getServerId(), val });
                        LoggerService
                                .debug("update sso server info set old merge server id=" + val + " newMergeServer=" + mergeParams.targetResource.getServerId());
                    }
                }
            } catch (Exception e) {
                LoggerService.error("update sso server info set old merge server  error", e);
            }
            dbTool.executeUpdate("UPDATE `server_info` SET `king_name`='', `kingdom_name`='', `kingdom_flag`=0 WHERE `id`=?",
                    new Object[] { mergeParams.targetResource.getServerId()});
           
            //           try{
            //            List<Integer> typeList = getAllMergeServerTypes();
            //            LoggerService.debug("update sso server info new Types ="+StringUtils.join(typeList, ",")); 
            //                dbTool.executeUpdate("UPDATE `server_info` SET blend_types=?  WHERE `id`=?",
            //                    new Object[] {StringUtils.join(typeList, ","), mergeParams.targetResource.getServerId()});
            //           }catch(Exception e){
            //               //LoggerService.debug("update sso server info blend_types error",e);
            //                LoggerService.error("update sso server info blend_types error", e);
            //            }
            //不直接用一条update语句的原因是担心update会锁单点表
           List<Long> allUseridList = getAllUserIdFromSSO(mergeParams.sourceResource.getServerId());
            int batchCount = 100;
            int realCount = 0;
            for (int startIndex = 0; startIndex < allUseridList.size(); startIndex += batchCount) {
                int endIndex = Math.min(allUseridList.size(), startIndex + batchCount);
                List<Long> subUserIdList = allUseridList.subList(startIndex, endIndex);
                if (subUserIdList.size() == 0) {
                    continue;
                }
                String userIds = StringUtils.join(subUserIdList, ",");
                String sql = "update user_account set server_id = ? where id in (" + userIds + ")";
                int c = dbTool.executeUpdate(sql, new Object[] { mergeParams.targetResource.getServerId() });
                realCount += c;

                StringBuilder mergeHistorySqlBuilder = new StringBuilder(
                        "INSERT INTO `user_merge_history` (`user_id`, `from_server_id`, `to_server_id`, `merge_time`) VALUES ");
                int fromServerId = mergeParams.sourceResource.getServerId();
                int toServerId = mergeParams.targetResource.getServerId();
                long timeNow = System.currentTimeMillis();
                for (long userId : subUserIdList) {
                    mergeHistorySqlBuilder.append("(").append(userId).append(",").append(fromServerId).append(",").append(toServerId).append(",")
                            .append(timeNow).append("),");
                }
                String mergeHistorySql = mergeHistorySqlBuilder.substring(0, mergeHistorySqlBuilder.length() - 1); //去掉最后的,号
                dbTool.getJdbcTemplate().execute(mergeHistorySql);
            }
            LoggerService.debug("update sso user info end count=" + realCount + ", sourceCount=" + allUseridList.size());
            dealMergeInfoForDataGroup(dbTool);
            LoggerService.debug("update sso server info end");
        }
    }

    //    @SuppressWarnings("unchecked")
    //    private List<Integer> getAllMergeServerTypes() {
    //        LoggerService.debug("get server info start...");
    //        JdbcDBTool dbTool = DBManager.instance.getDbTool();
    //        List<Integer> typeInts = null;
    //        if (dbTool != null) {
    //            typeInts = (List<Integer>)dbTool.getJdbcTemplate().query("select * from server_info where id =? or id=?",new Object[]{mergeParams.sourceResource.getServerId(),mergeParams.targetResource.getServerId()}, new ResultSetExtractor() {
    //                        @Override
    //                        public Object extractData(ResultSet rs) throws SQLException {
    //                            List<Integer> typeInts = new ArrayList<Integer>();
    //                            while (rs.next()) {
    //                      int type =rs.getInt("is_cn_group");
    //                      if(!typeInts.contains(type)){
    //                                    typeInts.add(type);
    //                                }
    //                                String types = rs.getString("blend_types");
    //                      if(!StringUtils.isEmpty(types)){
    //                        List<Integer> l=GameUtility.convertStringToList(types, Integer.class);  
    //                         for(Integer t:l){
    //                             if(!typeInts.contains(t)){
    //                                            typeInts.add(t);
    //                                        }
    //                             
    //                         } 
    //                                    }
    //                                }
    //                            return typeInts;
    //                        }
    //               
    //                    });
    //           
    //        }
    //        return typeInts;
    //    }
    private void processModUser() {
        LoggerService.debug("update mode user info start...");
        JdbcDBTool dbTool = DBManager.instance.getOtherJdbcDBTool(WorkingGroupConfigKeyConstants.activityServer);
        if (dbTool != null) {
            List<Long> modeUserIds = dbTool.getJdbcTemplate().queryForList("select user_id from " + ModUserOnline.EntryTableName + " where server_id=" + mergeParams.sourceResource.getServerId(),
                    Long.class);
            for (long modUserId : modeUserIds) {
                ModUserOnline modOnline = dbTool.get(ModUserOnline.class, modUserId);
                if (modOnline != null) {
                    modOnline.setServerId(mergeParams.targetResource.getServerId());
                    modOnline.getSimple().serverId = mergeParams.targetResource.getServerId();
                    dbTool.update(modOnline);
                }
            }
            LoggerService.debug("update mode user info end...");
        } else {
            LoggerService.debug("update mode user info  dbtool is null ");
        }
    }

 private List<Integer> getServerIdByMergerId(int mergeServerId){
     JdbcDBTool dbTool = DBManager.instance.getDbTool();
        return (List<Integer>) dbTool.getJdbcTemplate().query("select id from `server_info` where merge_server_id =? and merge_server_id>0",
                new Object[] { mergeServerId }, new ResultSetExtractor() {
         @Override
         public Object extractData(ResultSet rs) throws SQLException {
             List<Integer> ids = new ArrayList<Integer>();
             while (rs.next()) {
              int id =rs.getInt("id");
              ids.add(id);
                 }
             return ids;
         }

     });
     
 }
    private void processUserSyncSysMail() {
        LoggerService.debug("update user sys mail sync start...");
        mergeParams.targetResource.getJdbcTool().executeUpdate("update mail_system_sync set max_sys_mail_id=(select max(sys_mail_id) from broadcast_mail) where id>0 and max_sys_mail_id > (select max(sys_mail_id) from broadcast_mail);", new Object[] {});
        LoggerService.debug("update user sys mail sync end...");
      
    }

    protected void processSurvialWarDB() {
        LoggerService.debug("update survial war info start...");
        JdbcDBTool dbTool = DBManager.instance.getOtherJdbcDBTool(WorkingGroupConfigKeyConstants.kingdomwarServers);
        if (dbTool != null) {
        	dbTool.executeUpdate("update survival_alli_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update survival_war_flag_alliance set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update survival_war_flag_user set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update survival_war_user_ladder set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update survival_user_info set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});
            dbTool.executeUpdate("update survival_war_alli_ladder set server_id=" + mergeParams.targetResource.getServerId() + " where server_id="
                    + mergeParams.sourceResource.getServerId() , new Object[] {});

            Map<Long, String> topAllianceMap = new HashMap<>();
            List<Map> tarResultMap =
                    dbTool.getList("select act_id, top_alliances as t from " +  SurvivalActServer.EntryTableName + " where server_id=" + mergeParams.targetResource.getServerId()
            , new Object[] {});
		    for (Map resultItem : tarResultMap) {
                long actId = (long) resultItem.get("act_id");
		        String topAlliances = (String)resultItem.get("t");
                topAllianceMap.put(actId, topAlliances);
		    }
		    LoggerService.debug("update survial_act_server target serverId:{},topAlli:{}",mergeParams.targetResource.getServerId(), topAllianceMap);
		    List<Map> sorResultMap = dbTool.getList("select act_id, top_alliances as t from " +  SurvivalActServer.EntryTableName + " where server_id=" + mergeParams.sourceResource.getServerId() 
            , new Object[] {});
		    for (Map resultItem : sorResultMap) {
                long actId = (long) resultItem.get("act_id");
                if (!topAllianceMap.containsKey(actId)) {
                    continue;
                }
		        String topAlliances = (String)resultItem.get("t");
                String topAllianceStr = topAllianceMap.get(actId);
                topAlliances = topAlliances + "," + topAllianceStr;
                topAllianceMap.put(actId, topAlliances);
		    }
		    LoggerService.debug("update survial_act_server source serverId:{},mergetopAlli:{}",mergeParams.targetResource.getServerId(), topAllianceMap);
            for (Entry<Long, String> entry : topAllianceMap.entrySet()) {
                long actId = entry.getKey();
                String topAllianceStr = entry.getValue();
                dbTool.executeUpdate("update survival_act_server set top_alliances=? where act_id=? and server_id=?", new Object[] {topAllianceStr, actId, mergeParams.targetResource.getServerId()});
            }
            dbTool.executeUpdate("delete from survival_act_server where server_id=" + mergeParams.sourceResource.getServerId(), new Object[] {});
            
            LoggerService.debug("update survial war info end...");
        } else {
            LoggerService.debug(" update survial war info dbtool is null ...");
        }
    }

    //为数据组添加需要的信息,不应影响合服
    private void dealMergeInfoForDataGroup(JdbcDBTool dbTool) {
    	//增加合服后 单点mergeserver_info, mergeserver_summary 两个表处理
        try {
            String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
           int isExist  = dbTool.getJdbcTemplate().queryForInt("select count(id) from mergeserver_info where from_server=? and receive_server=? and merge_date=?", new Object[] {mergeParams.sourceResource.getServerId(),mergeParams.targetResource.getServerId(),dateStr});
            if(isExist == 0) {
                dbTool.executeUpdate("insert into  mergeserver_info  (from_server,receive_server,merge_date) values (?,?,?)", new Object[] { mergeParams.sourceResource.getServerId(), mergeParams.targetResource.getServerId(),dateStr });  
            }
            Map map = (Map)dbTool.getJdbcTemplate().query("select * from mergeserver_summary where server_id=? and  merge_date =?",new Object[]{mergeParams.targetResource.getServerId(), dateStr}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException {                      
                    if (rs.next()) {
                        Map map = new HashMap();
                        map.put("id", rs.getLong("id"));
                        map.put("server_id", rs.getLong("server_id"));
                        map.put("merge_date", rs.getString("merge_date"));
                        map.put("merge_from_server", rs.getString("merge_from_server"));
                       return map;
                    }else {
                    	return null;
                    }
                }
            });
            if(map == null) {
                dbTool.executeUpdate("insert into  mergeserver_summary (server_id, merge_from_server, merge_date) values (?,?,?)", new Object[] { mergeParams.targetResource.getServerId(), (mergeParams.sourceResource.getServerId()+";"+mergeParams.targetResource.getServerId()),dateStr });     
                
            }else {
                String fromServerStr = ((String)map.get("merge_from_server"));
               String[] servers = fromServerStr.split(";");
               List<String> list = Arrays.asList(servers);
                if(!list.contains(String.valueOf(mergeParams.sourceResource.getServerId()))) {
                    fromServerStr = fromServerStr+";"+mergeParams.sourceResource.getServerId();
                }
                if(!list.contains(String.valueOf(mergeParams.targetResource.getServerId()))) {
                    fromServerStr = fromServerStr+";"+mergeParams.targetResource.getServerId();
                }
                dbTool.executeUpdate("update  mergeserver_summary set server_id =?, merge_from_server=? where id=?", new Object[] { mergeParams.targetResource.getServerId(), fromServerStr,map.get("id") });     
            }
            LoggerService.debug("update sso mergeserver_info mergeserver_summary end ");  
        }catch(Throwable e) {
            LoggerService.debug("update sso mergeserver_info mergeserver_summary error ", e);   
        }
	}
    
    private void checkBeforeMergeNecessary() {
        @SuppressWarnings("unchecked")
        List<String[]> servers  = (List<String[]>) DBManager.instance.getDbTool().getJdbcTemplate().query("select s.id,h.ip,h.http_port from server_info s left join host_info h on s.host_id=h.id where s.id=? or s.id=?", new Object[] { mergeParams.sourceResource.getServerId(),
                    mergeParams.targetResource.getServerId() }, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException {
                            List<String[]> servers = new ArrayList<String[]>();
                            while (rs.next()) {
                                servers.add(new String[] {String.valueOf(rs.getInt("id")),rs.getString("ip")+":"+rs.getInt("http_port") });                                                               
                            }
                            return servers;
                        }

                    });
        if(servers.size()<2) {
            errorMessage="检测合并服务器数量错误:"+JsonUtils.toString(servers);
            this.end(STATUS_FAILED, "检测合并服务器数量错误:"+JsonUtils.toString(servers));
            return;
        }
        for(String[] server:servers) {
        boolean isStop = false;
        RPCCheckServerStatus.Request request = new RPCCheckServerStatus.Request();
        try {
         GameUtility.call(server[1], request, RPCCheckServerStatus.Response.class);
        }catch(RPCError error) {
            if(error.getCode()==RPCErrorType.ErrorHttpConnectionError.id()) {
                isStop = true;
            }
        }
          if(!isStop) {
              this.end(STATUS_FAILED, " 服务器"+server[0]+"未停止");
              return;
           
          }
        }
       
    }
}
