package com.camelgames.slg.gmtools.service;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.transaction.annotation.Transactional;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.Activity.ActivityAllInfo;
import com.camelgames.slg.gmtools.bean.Activity.ActivityData;
import com.camelgames.slg.gmtools.bean.Activity.ActivityEffect;
import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.Zone;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.activity.ActivityChecker;
import com.camelgames.slg.gmtools.service.activity.ActivityCheckerFactory;
import com.camelgames.slg.gmtools.service.activity.LoginRewardActivityChecker;
import commontools.ExcelToXml;
import commontools.FileUtil;
import commontools.XMLUtil;

@Transactional
public class ActivityService {

    public static ActivityService instance;//AOZ
    private String lastUpdateServerDBConf = null;

    public ActivityService() {
        instance = this;
    }

    public List<Map> getAllActivityBrief(int workingGroupId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<Map> list = (List) jdbcTemplate.query(ConstantsSql.get_all_activity_brief, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    ActivityInfo activityBase = new ActivityInfo();
                    activityBase.serverStatus = rs.getString("server_status") == null ? false : true;
                    activityBase.processRow(rs);
                    list.add(activityBase.toMap());
                }
                return list;
            }
        });
        return list;
    }

    public ActivityData getActivityData(JdbcTemplate jdbcTemplate, int activityId) throws Exception {
        ActivityData data = (ActivityData) jdbcTemplate.query(ConstantsSql.get_activity_data_by_activity_id, new Object[] { activityId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                ActivityData data = null;
                while (rs.next()) {
                    data = new ActivityData();
                    data.processRow(rs);
                }
                return data;
            }
        });
        return data;
    }

    public ActivityInfo getActivityById(int workingGroupId, int activityId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        ActivityInfo activity = (ActivityInfo) jdbcTemplate.query(ConstantsSql.get_activity_by_activity_id, new Object[] { activityId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                ActivityInfo activityInfo = null;
                while (rs.next()) {
                    activityInfo = new ActivityInfo();
                    activityInfo.processRow(rs);
                }
                return activityInfo;
            }
        });

        return activity;
    }

    public ActivityData getActivityDataByActId(int workingGroupId, int activityId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        ActivityData data = (ActivityData) jdbcTemplate.query(ConstantsSql.get_activity_data_by_activity_id, new Object[] { activityId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                ActivityData data = null;
                while (rs.next()) {
                    data = new ActivityData();
                    data.processRow(rs);
                }
                return data;
            }
        });

        return data;
    }

    @Transactional
    protected void insertActivityData(JdbcTemplate jdbcTemplate, ActivityData data) {
        jdbcTemplate.update(ConstantsSql.insert_activity_data, new Object[] { data.getActivityId(), data.getXmlData(), data.getLastChangeTime() });
    }

    private void loadPropertyFromFileData(ActivityInfo activity, byte[] activityExcel) throws Exception {
        String xml = ExcelToXml.gen(activityExcel);
        Document document = XMLUtil.parseStringToDocument(xml);
        activity.loadProperty(document);
    }

    public boolean saveActivity(int workingGroupId, ActivityInfo activity, String randomFileName, boolean unCheck) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);

        synchronized (ActivityService.instance) {
            String xml = null;
            if (!StringUtils.isEmpty(randomFileName)) {
                String path = Constants.getFileUploadPath() + File.separator + randomFileName;
                LoggerService.logError("---------------------------" + randomFileName, new Object[] {});
                byte[] data = FileUtil.getBytesFromFile(new File(path));
                xml = ExcelToXml.gen(data);
                if (StringUtils.isEmpty(xml)) {
                    throw new Exception("parse to xml error.");
                }
                Document document = XMLUtil.parseStringToDocument(xml);
                activity.loadProperty(document);
                if (!unCheck) {
                    ActivityChecker checker = ActivityCheckerFactory.getChecker(activity.type);
                    if (checker != null) {
                        checker.check(workingGroupId, activity, document);
                    }
                }
            }

            activity.lastChangeTime = System.currentTimeMillis();
            if (activity.id <= 0) {
                activity.id = insertActivity(jdbcTemplate, activity);
                if (activity.id <= 0) {
                    return false;
                }
            } else {
                if (!updateActivity(jdbcTemplate, activity)) {
                    return false;
                }

            }

            if (xml != null) {
                ActivityData data = this.getActivityData(jdbcTemplate, activity.id);
                if (data == null) {
                    data = new ActivityData();
                    data.setActivityId(activity.id);
                    data.setXmlData(xml);
                    data.setLastChangeTime(System.currentTimeMillis());
                    this.insertActivityData(jdbcTemplate, data);
                } else {

                    data = new ActivityData();
                    data.setActivityId(activity.id);
                    data.setXmlData(xml);
                    data.setLastChangeTime(System.currentTimeMillis());
                    this.updateActivityData(jdbcTemplate, data);
                }
            }
            return true;
        }
    }

    public boolean approveActivity(int workingGroupId, int activityId) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            jdbcTemplate.update(ConstantsSql.approve_activity, new Object[] { System.currentTimeMillis(), activityId });
            return true;
        } catch (Exception e) {
            return false;
        }

    }

    @Transactional
    protected int insertActivity(JdbcTemplate jdbcTemplate, ActivityInfo activityBase) {
        try {
            jdbcTemplate.update(ConstantsSql.insert_activity, new Object[] { activityBase.type, activityBase.name, activityBase.beginTime, activityBase.endTime, 0, activityBase.visible,
                    activityBase.index, activityBase.fileName, activityBase.randomFileName, activityBase.previewTime, activityBase.endviewTime, activityBase.lastChangeTime,
                    activityBase.notice ? 1 : 0,activityBase.recommend, activityBase.recommend_begin_time,activityBase.recommend_end_time});
            return (Integer) jdbcTemplate.queryForInt(ConstantsSql.get_last_insert_id);
        } catch (Exception e) {
            LoggerService.logError("create activity error", e);
            return GMToolServerProtocol.empty_id;
        }
    }
    //添加活动权重
    public  boolean insertActivityWeight(int groupId,int typeId,String name,int weight) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
            String insertSql = "insert into `activity`.`activity_type_weight`  (`type_id`,`name`,`weight`) VALUES (?,?,?)";
            jdbcTemplate.update(insertSql, new Object[] { typeId,name,weight} );
        } catch (Exception e) {
            LoggerService.logError("create activity error", e);
            return false;
        }
        return true;
    }
    //修改活动权重
    public  boolean updateActivityWeight(int groupId,int typeId,String name,int weight) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
            String insertSql = "update `activity`.`activity_type_weight` set name = ? , weight=? where type_id = ?";
            jdbcTemplate.update(insertSql, new Object[] { name,weight,typeId} );
        } catch (Exception e) {
            LoggerService.logError("create activity error", e);
            return false;
        }
        return true;
    }
    //删除权重
    public  boolean deleteActivityWeight(int groupId,int typeId) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
            String insertSql = "delete from `activity`.`activity_type_weight`  where type_id = ?";
            jdbcTemplate.update(insertSql, new Object[] { typeId} );
        } catch (Exception e) {
            LoggerService.logError("create activity error", e);
            return false;
        }
        return true;
    }
    //显示活动权重
    public  List<Map> getActivityWeight(int groupId) {
        List<Map> list = null;
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
            String insertSql = "select * from  `activity`.`activity_type_weight`";
            list = (List) jdbcTemplate.query(insertSql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Map> list = new ArrayList<Map>();
                    while (rs.next()) {
                        Map openTimeInfo = new HashMap();
                        int type_id = rs.getInt("type_id");
                        String name = rs.getString("name");
                        int weight = rs.getInt("weight");
                        openTimeInfo.put("type_id", type_id);
                        openTimeInfo.put("name", name);
                        openTimeInfo.put("weight", weight);
                        list.add(openTimeInfo);
                    }
                    return list;
                }
            });
        } catch (Exception e) {
            LoggerService.logError("create activity error", e);
        }
        return list;
    }
    protected boolean updateActivity(JdbcTemplate jdbcTemplate, ActivityInfo activityBase) {
        try {
            // "update activity set  name = ?,begin_time = ?,end_time = ?,status = 0,visible = ?, ind = ?, file_name = ?,random_file_name=? where id = ? "
            jdbcTemplate.update(ConstantsSql.update_activity, new Object[] { activityBase.name, activityBase.beginTime, activityBase.endTime, activityBase.visible, activityBase.index,
                    activityBase.fileName, activityBase.randomFileName, activityBase.previewTime, activityBase.endviewTime, System.currentTimeMillis(), activityBase.notice ? 1 : 0,activityBase.recommend, activityBase.recommend_begin_time,activityBase.recommend_end_time, activityBase.id });
            return true;
        } catch (Exception e) {
            LoggerService.logError("update activity error", e);
            return false;
        }
    }

    protected void updateActivityData(JdbcTemplate jdbcTemplate, ActivityData data) {
        jdbcTemplate.update(ConstantsSql.update_activity_data, new Object[] { data.getXmlData(), data.getLastChangeTime(), data.getActivityId() });
        return;
    }

    protected void deleteActivityData(JdbcTemplate jdbcTemplate, int activityId) {
        jdbcTemplate.update(ConstantsSql.delete_activity_data, new Object[] { activityId });
        return;
    }

    public void saveActivityEffectServer(int workingGroupId, int activityId, String serverIdsStr) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<ActivityEffect> servers = getActivityEffectServers(jdbcTemplate, activityId);
        List<Integer> oldIds = new ArrayList<Integer>();
        for (ActivityEffect server : servers) {
            oldIds.add(server.getServerId());
        }
        List<Integer> newIds = new ArrayList<Integer>();
        String[] idsArray = serverIdsStr.split(",");
        for (String id : idsArray) {
            if (!StringUtils.isEmpty(id)) {
                newIds.add(Integer.parseInt(id));
            }

        }

        for (Integer serverid : newIds) {
            if (!oldIds.contains(serverid)) {
                this.createActivityEffect(jdbcTemplate, activityId, serverid);
            } else {
                this.updateActivityEffectEnable(jdbcTemplate, activityId, serverid, 1);
            }

        }
        for (Integer serverid : oldIds) {
            if (!newIds.contains(serverid)) {
                this.updateActivityEffectEnable(jdbcTemplate, activityId, serverid, 0);
            }

        }
    }

    public void saveServerEffectActivity(int workingGroupId, int serverId, Integer[] activities) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<ActivityEffect> activitys = this.getServerActivitys(jdbcTemplate, serverId);
        List<Integer> oldIds = new ArrayList<Integer>();
        for (ActivityEffect server : activitys) {
            oldIds.add(server.getActivityId());
        }
        List<Integer> newIds = new ArrayList<Integer>();
        for (Integer id : activities) {
            newIds.add(id);
        }
        for (Integer actid : newIds) {
            if (!oldIds.contains(actid)) {
                this.createActivityEffect(jdbcTemplate, actid, serverId);
            } else {
                this.updateActivityEffectEnable(jdbcTemplate, actid, serverId, 1);
            }

        }
        for (Integer actid : oldIds) {
            if (!newIds.contains(actid)) {
                this.updateActivityEffectEnable(jdbcTemplate, actid, serverId, 0);
            }

        }
    }

    private void createActivityEffect(JdbcTemplate jdbcTemplate, int activityId, int serverId) {
        jdbcTemplate.update(ConstantsSql.create_activity_effect, new Object[] { activityId, serverId, 1 });
    }

    private void updateActivityEffectEnable(JdbcTemplate jdbcTemplate, int activityId, int serverId, int enable) {
        jdbcTemplate.update(ConstantsSql.update_activity_effect_enable, new Object[] { enable, activityId, serverId });
    }

    private void deleteActivityEffect(JdbcTemplate jdbcTemplate, int activityId, int serverId) {
        jdbcTemplate.update(ConstantsSql.delete_activity_effect, new Object[] { activityId, serverId });
    }

    public List<Integer> getActivityEffectServerIds(int workingGroupId, int activityId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        return getActivityEffectServerIds(jdbcTemplate, activityId);
    }

    public List<Integer> getActivityEnableEffectServerIds(int workingGroupId, int activityId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        return getActivityEnableEffectServerIds(jdbcTemplate, activityId);
    }

    private List<Integer> getActivityEffectServerIds(JdbcTemplate jdbcTemplate, int activityId) {
        List<ActivityEffect> list = getActivityEffectServers(jdbcTemplate, activityId);
        List<Integer> oldIds = new ArrayList<Integer>();
        for (ActivityEffect effect : list) {
            oldIds.add(effect.getServerId());
        }
        return oldIds;
    }

    private List<Integer> getActivityEnableEffectServerIds(JdbcTemplate jdbcTemplate, int activityId) {
        List<ActivityEffect> list = getActivityEffectServers(jdbcTemplate, activityId);
        List<Integer> oldIds = new ArrayList<Integer>();
        for (ActivityEffect effect : list) {
            if (effect.getEnable() == 1) {
                oldIds.add(effect.getServerId());
            }
        }
        return oldIds;
    }

    protected List<ActivityEffect> getActivityEffectServers(JdbcTemplate jdbcTemplate, int activityId) {

        List<ActivityEffect> list = (List) jdbcTemplate.query(ConstantsSql.get_activity_effect_servers, new Object[] { activityId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<ActivityEffect> list = new ArrayList<ActivityEffect>();
                while (rs.next()) {
                    ActivityEffect effect = new ActivityEffect();
                    effect.processRow(rs);
                    list.add(effect);
                }
                return list;
            }
        });
        return list;
    }

    protected List<ActivityEffect> getServerActivitys(JdbcTemplate jdbcTemplate, int serverId) {

        List<ActivityEffect> list = (List) jdbcTemplate.query(ConstantsSql.get_server_effect_activitys, new Object[] { serverId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<ActivityEffect> list = new ArrayList<ActivityEffect>();
                while (rs.next()) {
                    ActivityEffect effect = new ActivityEffect();
                    effect.processRow(rs);
                    list.add(effect);
                }
                return list;
            }
        });
        return list;
    }

    public List<Integer> getActivityIdsByServerId(int groupId, int serverId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        List<ActivityEffect> effectList = getServerActivitys(jdbcTemplate, serverId);
        List<Integer> result = new ArrayList<Integer>();
        for (ActivityEffect eff : effectList) {
            result.add(eff.getActivityId());

        }
        return result;
    }

    public List<Integer> getActivityIdsByEnableServerId(int groupId, int serverId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        List<ActivityEffect> effectList = getServerActivitys(jdbcTemplate, serverId);
        List<Integer> result = new ArrayList<Integer>();
        for (ActivityEffect eff : effectList) {
            if (eff.getEnable() == 1) {
                result.add(eff.getActivityId());
            }
        }
        return result;
    }

    public List<Map> loadServerLoopOpenTime(int groupId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        List<Map> list = (List) jdbcTemplate.query(ConstantsSql.load_all_server_loop_open_time, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    Map openTimeInfo = new HashMap();
                    int serverId = rs.getInt("server_id");
                    long openTime = rs.getLong("open_time");
                    openTimeInfo.put(GMToolServerProtocol.server_id, serverId);
                    openTimeInfo.put(GMToolServerProtocol.time_stamp, openTime);

                    list.add(openTimeInfo);
                }
                return list;
            }
        });
        for(int i = 0;i < list.size(); i++){
            Map serverMap = list.get(i);
            long timestamp = (Long) serverMap.get("time_stamp");
            int serverid = (Integer) serverMap.get("server_id");
            String time = simpleDateFormat.format(new Date(timestamp));
            long timeT = 0;
            Long nowDays = System.currentTimeMillis();
            Date timeCurrentDate = null;
            timeT = (System.currentTimeMillis() - timestamp ) / (1000*3600*24);
            String timeSesult = String.valueOf(timeT);
            serverMap.put("server_id", serverid);
            serverMap.put("server_startTime", time);
            serverMap.put("server_timeT", timeSesult);
        }
        for (Map openTimeInfo : list) {
            int serverId = (Integer) openTimeInfo.get(GMToolServerProtocol.server_id);

            String serverName = "";
            String zoneName = "";
            GameServer gs = WorkingGroupManager.instance.getGameServer(groupId, serverId);

            if (gs != null) {
                int zoneId = gs.getZoneId();
                Zone zone = WorkingGroupManager.instance.getZone(groupId, zoneId);
                serverName = gs.getName();
                zoneName = zone.getName();
            }
            openTimeInfo.put(GMToolServerProtocol.server_name, serverName);
            openTimeInfo.put(GMToolServerProtocol.zone_name, zoneName);
        }

        return list;
    }
    
    
    /**
     * 得到需要告警检查的条件
     * @param serverId
     * @return
     * @throws Exception
     */
    public String queryActivityIdAlarm(int type,String platform) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
        String getActivityId = "";
        if(type == 5){
            getActivityId = "SELECT max(a.timel),a.planNumber,type FROM `gmtool`.`activety_alram` a where type = ? and platform = '"+platform+"'";
        }else{
            getActivityId = "SELECT max(a.timel),a.planNumber,type FROM `gmtool`.`activety_alram` a where type = ?";  
        }
      
        final Map openTimeInfo = new HashMap();
        Map list = (Map) jdbcTemplate.query(getActivityId, new Object[] {type}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
               // Map openTimeInfo = new HashMap();
                while (rs.next()) {
                    long time = rs.getLong("max(a.timel)");
                    String activityId = rs.getString("planNumber");
                    int type = rs.getInt("type");
                    openTimeInfo.put("time", time);
                    openTimeInfo.put("activityId", activityId);
                    openTimeInfo.put("type", activityId);
                }
                return openTimeInfo;
            }
        });
        String activityid = (String) openTimeInfo.get("activityId");
        return activityid;
    }
    
    /**
     * 得到需要告警检查的条件
     * @param serverId
     * @return
     * @throws Exception
     */
    public String queryActivityIdAlarm(int type) throws Exception {
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        String getActivityId = "";
        if(type == 5){
            
        }else{
            getActivityId = "SELECT max(a.timel),a.planNumber,type FROM `gmtool`.`activety_alram` a where type = ?";  
        }
        final Map openTimeInfo = new HashMap();
        Map list = (Map) jdbcTemplate.query(getActivityId, new Object[] {type}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
               // Map openTimeInfo = new HashMap();
                while (rs.next()) {
                    long time = rs.getLong("max(a.timel)");
                    String activityId = rs.getString("planNumber");
                    int type = rs.getInt("type");
                    openTimeInfo.put("time", time);
                    openTimeInfo.put("activityId", activityId);
                    openTimeInfo.put("type", activityId);
                }
                return openTimeInfo;
            }
        });
        String activityid = (String) openTimeInfo.get("activityId");
        return activityid;
    }
    /**
     * 得到新服上面的活动
     * @param serverId
     * @return
     * @throws Exception
     */
    public List<Map> queryActivityOnNewServer(int serverId,String activilyAlarmString) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
        String[] actid = activilyAlarmString.split(",");
        String getActivityId = "select a.id,asr.server_id,a.type,asr.`enable` from activity a ," +
        		"activity_server asr where a.id  = asr.activity_id  and asr.server_id =?  and asr.activity_id in ("+activilyAlarmString+");";
        List<Map> list = (List<Map>) jdbcTemplate.query(getActivityId, new Object[] {serverId}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    Map openTimeInfo = new HashMap();
                    int id = rs.getInt("id");
                    int serverId = rs.getInt("server_id");
                    int enable = rs.getInt("enable");
                    openTimeInfo.put("id", id);
                    openTimeInfo.put("serverId", serverId);
                    openTimeInfo.put("enable", enable);
                    list.add(openTimeInfo);
                }
                return list;
            }
        });
        return list;
    }
    
    /**
     * 得到当天0点到当年时间提前5分钟激活率
     * @param serverId
     * @return
     * @throws Exception
     */
    public Map queryLoginUser() throws Exception {
        //JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        Map result = new HashMap<String,Object>();
        DecimalFormat df = new DecimalFormat("#.000");
        String loginUserSql = "select  count(1) as loginUser from `advertiser`.appsflyer_info_new where user_id != -1 and install_time > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 0 MINUTE) and  install_time < DATE_SUB((DATE_FORMAT(DATE_ADD(NOW(),INTERVAL 8 hour), '%Y-%m-%d %H:%i:%S' )),INTERVAL 5 MINUTE);";
        String allUserSql= "select  count(1) as allUser from `advertiser`.appsflyer_info_new where  install_time > DATE_SUB((DATE_FORMAT(NOW(), '%Y-%m-%d')),INTERVAL 0 MINUTE) and  install_time < DATE_SUB((DATE_FORMAT(DATE_ADD(NOW(),INTERVAL 8 hour), '%Y-%m-%d %H:%i:%S' )),INTERVAL 5 MINUTE)";
        Integer loginUser = (Integer) jdbcTemplate.query(loginUserSql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                int time = 0;
                while (rs.next()) {
                    time  = rs.getInt("loginUser");
                }
               
                return time;
            }
        });
        Integer allUser = (Integer) jdbcTemplate.query(allUserSql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                int time = 0;
                while (rs.next()) {
                    time  = rs.getInt("allUser");
                }
               
                return time;
            }
        });
        
        double login = Double.valueOf(loginUser)/Double.valueOf(allUser) * 100;
        String loginPre =df.format(login)  + "%";
        result.put("loginUser", loginUser);
        result.put("allUser", allUser);
        result.put("result",loginPre);
        return result;
    }
    /**
     * 得到五级率告警
     * @param serverId
     * @return
     * @throws Exception
     */
    public Map alrarmLevel5UniqueUser(String platform, String type) throws Exception {
       // JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        Map result = new HashMap<String,Object>();
        String sql = "";
        if(type.equals("all")){
            sql = ConstantsSql.fiveRankAlarm + ";";//全量
        }else{
            sql = ConstantsSql.fiveRankAlarm + " and a.media_source <> 'Organic';"; //买量
        }
        DecimalFormat df = new DecimalFormat("#.000");
        Map loginUser = (Map) jdbcTemplate.query(sql, new Object[] {platform}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map openTimeInfo = new HashMap();
                while (rs.next()) {
                    String result  = rs.getString("result");
                    int lv5Users = rs.getInt("lv5Users");
                    int allUsers = rs.getInt("allUsers");
                    openTimeInfo.put("result", result);
                    openTimeInfo.put("lv5Users", lv5Users);
                    openTimeInfo.put("allUsers", allUsers);
                }
                return openTimeInfo;
            }
        });
        return loginUser;
    }
    
    
    
    /**
     * 新增突变告警
     * @param serverId
     * @return
     * @throws Exception
     */
    public Map addUserSuddenAlarmService(int n) throws Exception {
        //JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        Map result = new HashMap<String,Object>();
        DecimalFormat df = new DecimalFormat("#.000");
        String firstaddUserSql = "select count(1) from `aoz_sso`.`user_account` a where a.register_time  > (UNIX_TIMESTAMP(NOW()) - "+n+" * 60) *1000 and  a.register_time < UNIX_TIMESTAMP(NOW()) *1000;";
        String secondaddUserSql= "select count(1) from `aoz_sso`.`user_account` a where a.register_time  > (UNIX_TIMESTAMP(NOW()) - "+2*n+" * 60) * 1000 and  a.register_time < (UNIX_TIMESTAMP(NOW())-"+n+" * 60) *1000;";
        LoggerService.debug("用户突变告警第1次执行sql:"+firstaddUserSql);
        LoggerService.debug("用户突变告警第2次执行sql:"+secondaddUserSql);
        Integer firstaddUser = (Integer) jdbcTemplate.query(firstaddUserSql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                int time = 0;
                while (rs.next()) {
                    time  = rs.getInt("count(1)");
                }
               
                return time;
            }
        });
        Integer secondaddUser = (Integer) jdbcTemplate.query(secondaddUserSql, new Object[] {}, new ResultSetExtractor() {
            @Override
        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                int time = 0;
                while (rs.next()) {
                    time  = rs.getInt("count(1)");
                }
               
                return time;
            }
        });
        
        double login = Double.valueOf(secondaddUser)/Double.valueOf(firstaddUser) * 100;
        String loginPre =df.format(login)  + "%";
        result.put("firstaddUser", firstaddUser);
        result.put("secondaddUser", secondaddUser);
        result.put("result",loginPre);
        return result;
    }
    /**
     * 付费突变告警-google
     * @param serverId
     * @return
     * @throws Exception
     */
    public Map addpaySuddenAlarmGoogelService(String type) throws Exception {
      //  JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        Map result = new HashMap<String,Object>();
        DecimalFormat df = new DecimalFormat("#.000");
        //String firstaddUserSql = "select ROUND(sum(amount),3) as amount from `payment`.`success_record` a where a.create_time  > (UNIX_TIMESTAMP(NOW()) - "+n+" * 60) *1000 and  a.create_time < UNIX_TIMESTAMP(NOW()) *1000 and payment_channel = ? GROUP BY payment_channel;";
        //String secondaddUserSql= "select ROUND(sum(amount),3) as amount from `payment`.`success_record` a where a.create_time  > (UNIX_TIMESTAMP(NOW()) - "+2 * n+" * 60) *1000 and  a.create_time < (UNIX_TIMESTAMP(NOW()) -"+n+"* 60) * 1000 and payment_channel = ? GROUP BY payment_channel";
        String firstaddUserSql = "select ROUND(sum(amount),3) as amount from `payment`.`success_record` a " 
            + " where a.create_time  > (UNIX_TIMESTAMP(NOW()) - 60 * 60) *1000  " 
            + "and  a.create_time < UNIX_TIMESTAMP(NOW()) *1000 and payment_channel = ? GROUP BY payment_channel;";
        String secondaddUserSql = "select ROUND(sum(amount) /24 ,3) as amount from `payment`.`success_record` a " 
            + " where a.create_time  > (UNIX_TIMESTAMP(NOW()) - 60 * 60 *24) *1000  " 
            + "and  a.create_time < UNIX_TIMESTAMP(NOW()) *1000 and payment_channel = ? GROUP BY payment_channel;";
        Double firstaddUser = (Double) jdbcTemplate.query(firstaddUserSql, new Object[] {type}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                double time = 0;
                while (rs.next()) {
                    time  = rs.getInt("amount");
                }
               
                return time;
            }
        });
        Double secondaddUser = (Double) jdbcTemplate.query(secondaddUserSql, new Object[] {type}, new ResultSetExtractor() {
            @Override
        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                double time = 0;
                while (rs.next()) {
                    time  = rs.getInt("amount");
                }
               
                return time;
            }
        });
        
        double login = Double.valueOf(secondaddUser)/Double.valueOf(firstaddUser) * 100;
        String loginPre =df.format(login)  + "%";
        result.put("firstaddPay", firstaddUser);
        result.put("secondaddPay", secondaddUser);
        result.put("result",loginPre);
        return result;
    }
    public void removeServerLoopOpenTime(int groupId, int serverId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        jdbcTemplate.update(ConstantsSql.remove_server_loop_open_time, new Object[] { serverId });
    }

    public void updateServerLoopOpenTime(int groupId, int serverId, long openTimestamp) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        Boolean isExist = (Boolean) jdbcTemplate.query(ConstantsSql.search_server_loop_open_time, new Object[] { serverId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return true;
                }
                return false;
            }
        });
        if (isExist) {
            if (openTimestamp <= 0) {
                jdbcTemplate.update(ConstantsSql.remove_server_loop_open_time, new Object[] { serverId });

            } else {
                jdbcTemplate.update(ConstantsSql.update_server_loop_open_time, new Object[] { openTimestamp, serverId });

            }
        } else {
            jdbcTemplate.update(ConstantsSql.add_server_loop_open_time, new Object[] { serverId, openTimestamp });
        }
    }

    public List<Map> loadAllServerAndLoopOpenTime(int groupId) throws Exception {
        List<GameServer> serverList = WorkingGroupManager.instance.getGameServers(groupId);
        List<Map> result = new ArrayList<Map>();
        Map<Integer, Map> serverMap = new HashMap<Integer, Map>();
        for (GameServer server : serverList) {
            Map map = new HashMap();
            map.put(GMToolServerProtocol.server_id, server.getGameServerId());
            map.put(GMToolServerProtocol.server_name, server.getName());
            map.put(GMToolServerProtocol.zone_id, server.getZoneId());
            result.add(map);
            serverMap.put(server.getGameServerId(), map);
        }

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);

        List<Map> list = (List) jdbcTemplate.query(ConstantsSql.load_all_server_loop_open_time, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {

                    Map openTimeInfo = new HashMap();
                    int serverId = rs.getInt("server_id");
                    long openTime = rs.getLong("open_time");

                    openTimeInfo.put(GMToolServerProtocol.server_id, serverId);
                    openTimeInfo.put(GMToolServerProtocol.time_stamp, openTime);

                    list.add(openTimeInfo);
                }
                return list;
            }
        });

        for (Map openTimeInfo : list) {
            int serverId = (Integer) openTimeInfo.get(GMToolServerProtocol.server_id);
            if (serverMap.containsKey(serverId)) {
                serverMap.get(serverId).putAll(openTimeInfo);
            }

        }
        serverMap.clear();
        return result;
    }
    
    public List<Map> loadAllServerInfo(int groupId) throws Exception {       

       final Map<Integer,Map>  ssoServerInfoMap = new HashMap<Integer,Map>();
        JdbcTemplate ssojdbc = CustomQueryGroupManager.instance.getSsoDbTemplate();
        List<Map> serverInfoList= (List<Map>) ssojdbc.query("select server_info.id,server_info.name,is_cn_group as server_type,status, zone_id,zone_config.name as zone_name from server_info,zone_config where server_info.zone_id=zone_config.id  order by id", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> serverInfoList=new ArrayList<Map>();
                while (rs.next()) {
                   Map dm= new HashMap();
                   dm.put("server_id",rs.getInt("id"));
                   dm.put("server_name",rs.getString("name"));
                   dm.put("server_type",rs.getString("server_type"));
                   dm.put("status",rs.getString("status"));
                   dm.put("zone_id",rs.getString("zone_id")); 
                   dm.put("zone_name",rs.getString("zone_name")); 
                 //  dm.put("merge",rs.getInt("merge_server_id")>0);
                   serverInfoList.add(dm);
                   ssoServerInfoMap.put(rs.getInt("id"), dm);
                }
                return serverInfoList;
            }
        });
     List<GameServer> serverList = WorkingGroupManager.instance.getGameServers(groupId);     
        
        for (GameServer server : serverList) {           
            if(ssoServerInfoMap.containsKey(server.getGameServerId())){
                ssoServerInfoMap.get(server.getGameServerId()).put(GMToolServerProtocol.server_name, server.getName());
            }       
        }
        
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        
        jdbcTemplate.query(ConstantsSql.load_all_server_loop_open_time, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
              
                while (rs.next()) {
                    int serverId = rs.getInt("server_id");
                    long openTime = rs.getLong("open_time");
                    if(ssoServerInfoMap.containsKey(serverId)){
                        ssoServerInfoMap.get(serverId).put(GMToolServerProtocol.time_stamp, openTime);
                    }                  
                }
                return null;
            }
        });

/*         jdbcTemplate.query("select * from server_open_plunder;", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                   int serverId = rs.getInt("server_id");
                   if(ssoServerInfoMap.containsKey(serverId)){
                       ssoServerInfoMap.get(serverId).put("plunder",true);
                   }
                }
                return null;
            }
        });
         
         jdbcTemplate.query("select * from server_trust_device;", new Object[] {}, new ResultSetExtractor() {
             @Override
             public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                 while (rs.next()) {
                     int serverId = rs.getInt("server_id");
                     if(ssoServerInfoMap.containsKey(serverId)){
                         ssoServerInfoMap.get(serverId).put("trust_device",true);
                     }                 
                 }
                 return null;
             }
         });
         
         jdbcTemplate.query("select * from server_aimsg;", new Object[] {}, new ResultSetExtractor() {
             @Override
             public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                 while (rs.next()) {
                     int serverId = rs.getInt("server_id");
                     if(ssoServerInfoMap.containsKey(serverId)){
                         ssoServerInfoMap.get(serverId).put("aimsg",true);
                     }                 
                 }
                 return null;
             }
         });
         
         jdbcTemplate.query("select * from multi_client;", new Object[] {}, new ResultSetExtractor() {
             @Override
             public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                 while (rs.next()) {
                     int serverId = rs.getInt("server_id");
                     if(ssoServerInfoMap.containsKey(serverId)){
                         ssoServerInfoMap.get(serverId).put("multi_client",true);
                     }                 
                 }
                 return null;
             }
         });
         
         jdbcTemplate.query("select * from wao_func;", new Object[] {}, new ResultSetExtractor() {
             @Override
             public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                 while (rs.next()) {
                     int serverId = rs.getInt("server_id");
                     if(ssoServerInfoMap.containsKey(serverId)){
                         ssoServerInfoMap.get(serverId).put("wao_func",true);
                     }                 
                 }
                 return null;
             }
         });

         ssoServerInfoMap.clear();
        ssoServerInfoMap.clear();*/
        return serverInfoList;
    }

    public List<ActivityInfo> getLastPayment(int workingGroupId, long time, int type) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<ActivityInfo> list = (List) jdbcTemplate.query("select  *  from activity where begin_time>=(select max(begin_time) from activity where type=? and begin_time<?) and type=? ",
                new Object[] { type, time, type }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<ActivityInfo> list = new ArrayList<ActivityInfo>();
                        while (rs.next()) {
                            ActivityInfo activityBase = new ActivityInfo();
                            activityBase.processRow(rs);
                            list.add(activityBase);
                        }
                        return list;
                    }
                });
        return list;
    }

    public List<Map> getServerOpenTimeList(int groupId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);

        List<Map> list = (List) jdbcTemplate.query(ConstantsSql.load_all_server_loop_open_time, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {

                    Map openTimeInfo = new HashMap();
                    int serverId = rs.getInt("server_id");
                    long openTime = rs.getLong("open_time");

                    openTimeInfo.put(GMToolServerProtocol.server_id, serverId);
                    openTimeInfo.put(GMToolServerProtocol.time_stamp, openTime);

                    list.add(openTimeInfo);
                }
                return list; 
            }
        });
        for(int i=0;i<list.size();i++){
            Map serverMap = list.get(i);
            int serverId = (Integer) serverMap.get("server_id");         
            GameServer server = WorkingGroupManager.instance.getGameServer(WorkingGroupManager.working_root_id, serverId);
            if(server == null){
                list.remove(i);
                i--;
            }
    }              
        return list;
    }

    public void updateGSDBConfig(String dbConfigStr) {
        try {
            if (StringUtils.isEmpty(dbConfigStr)) {
                LoggerService.logError("update server dbconfigs dbconfigs data error dbconfig is null ", new Object[] {});
                return;
            }
            if (lastUpdateServerDBConf == null) {
                String oldDbConfigStr = getLastDBConfigFromDB();
                if (!StringUtils.isEmpty(oldDbConfigStr)) {
                    oldDbConfigStr = new String(Base64.decodeBase64(oldDbConfigStr.getBytes()));
                }
                lastUpdateServerDBConf = oldDbConfigStr;
                LoggerService.debug("update server dbconfigs new conf =" + dbConfigStr + " ol conf=" + oldDbConfigStr);

            }
            String newConfigStr = Base64.encodeBase64String(dbConfigStr.getBytes());

            if (StringUtils.equals(lastUpdateServerDBConf, newConfigStr)) {
                return;
            }
            // LoggerService.debug("update server dbconfigs laseddata + "+lastUpdateServerDBConf);
            LoggerService.debug("update server dbconfigs newddata + " + newConfigStr);

            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(WorkingGroupManager.working_root_id);

            if (!StringUtils.isEmpty(newConfigStr)) {
                jdbcTemplate.update("insert gs_db_confs  (`time`, `data`) values (?,?) ", new Object[] { System.currentTimeMillis() / 1000, "aaaaa" });
                jdbcTemplate.update("insert gs_db_confs  (`id`,`time`, `data`) values (0,123,'aaaaaaaaa') ");
                lastUpdateServerDBConf = newConfigStr;
                LoggerService.debug("update server dbconfigs success ");

            } else {
                LoggerService.logError("update server dbconfigs error,new conf after decode is null ", new Object[] {});

            }

        } catch (Exception e) {
            LoggerService.logError("update server dbconfigs data error ", e);
        }

    }

    public String getLastDBConfigFromDB() {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(WorkingGroupManager.working_root_id);
            String dbConfigStr = (String) jdbcTemplate.query("select  *  from gs_db_confs order by id desc limit 1", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    String dbconfigData = null;
                    if (rs.next()) {
                        Blob b = rs.getBlob("data");
                        if (b != null) {
                            try {
                                dbconfigData = new String(b.getBytes(1, (int) b.length()), "utf-8");
                            } catch (UnsupportedEncodingException e) {
                                // TODO Auto-generated catch block
                                e.printStackTrace();
                            }
                        }
                    }
                    return dbconfigData;
                }
            });

            return dbConfigStr;
        } catch (Exception e) {
            LoggerService.logError("load server dbconfigs data error ", e);
            return null;
        }
    }

    public void scrapActivity(int workingGroupId, int actId) throws Exception {
        ActivityInfo actInfo = getActivityById(workingGroupId, actId);
        if (actInfo == null) {
            throw new Exception("activity " + actId + " is  not exist");
        }

        if (actInfo.endTime > System.currentTimeMillis() || actInfo.endviewTime > System.currentTimeMillis()) {
            throw new Exception("activity " + actId + " is  unfinished.");
        }

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<Integer> effectServerIds = getActivityEnableEffectServerIds(jdbcTemplate, actId);
        if (effectServerIds.size() > 0) {
            throw new Exception("activity " + actId + " is  effect servers.");
        }
        jdbcTemplate.update("update activity set scrap = 1 where id=? ", new Object[] { actId });

    }

    public List<ActivityAllInfo> getActivityItemValidActReaderData(int workingGroupId, int[] types, long checkTime) throws Exception {
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();

        String type_sql = "";
        for (int type : types) {
            if (type_sql.length() > 0) {
                type_sql = type_sql + " or ";
            }
            type_sql = type_sql + " type= " + type;
        }
        String sql = "select act.*,act_data.xml_data  from activity act, activity_data act_data where act.id=act_data.activity_id  and act.scrap=0 and (" + type_sql + ") and act.end_time>"
                + checkTime;

        List<ActivityAllInfo> dataList = (List<ActivityAllInfo>) jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<ActivityAllInfo> dataList = new ArrayList<ActivityAllInfo>();
                while (rs.next()) {
                    ActivityAllInfo info = new ActivityAllInfo();
                    ActivityInfo data = new ActivityInfo();
                    data.processRow(rs);
                    info.actInfo = data;
                    Blob b = rs.getBlob("xml_data");
                    if (b != null) {
                        String value = null;
                        try {
                            value = new String(b.getBytes(1, (int) b.length()), "utf-8");
                        } catch (UnsupportedEncodingException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                        info.xmlData = value;
                    }

                    dataList.add(info);
                }
                return dataList;
            }
        });
        return dataList;
    }
    /**
     * 去除活动
     * */
    public void dislodgeServerEffectActivity(int workingGroupId, int[]serverIds, Integer[] activities) throws Exception{
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        for (Integer serverId : serverIds){
            for (Integer actid : activities){
                this.updateActivityEffectEnable(jdbcTemplate, actid, serverId, 0);
            }
        }
    } 
    /**信任设备开关,掠夺上限*/
    public void serverTrustDevice(int workingGroupId,int server_id) throws Exception{
        JdbcTemplate jdbcTemplate =WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        //jdbcTemplate.update("INSERT INTO `server_trust_device` (`server_id`, `trust_time`) VALUES (?, '86400000')", new Object[]{server_id});
        jdbcTemplate.update("INSERT INTO `server_open_plunder` (`server_id`) VALUES (?)", new Object[]{server_id});
    }
    
    /***/
    public void insertCNAndTaiQi(int workingGroupId, int serverId) throws Exception {
        JdbcTemplate jdbcTemplate =WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        jdbcTemplate.update("INSERT INTO `activity`.`server_aimsg` (`server_id`, `api_url`) VALUES (?, 'http://10.1.4.188:9000/validate');", new Object[]{serverId});
    }
    
    public void insertCN(int workingGroupId, int serverId) throws Exception {
        //String sql1="INSERT INTO `multi_client` (`filter_code`, `server_id`) VALUES ('/sdcard/Android/data/com.qihoo.magic', ?)";
        //String sql2="INSERT INTO `multi_client` (`filter_code`, `server_id`) VALUES ('/sdcard/Android/data/com.youtang.youtang_private_space_multi', ?)";
        String sql3="INSERT INTO `wao_func` (`server_id`, `bindfarm_func`, `bindfarm_reduce_lvl`, `bindfarm_reduce_rate`, `bindfarm_forbid_lvl`, `bindfarm_tip_lvls`, `bindfarm_cell_unbind`, `cn_hide_gc`) VALUES (?, '1', '9', '50', '14', '5,7,9,11,14', '2', '1')";
        GameServer server = WorkingGroupManager.instance.getGameServer(workingGroupId, serverId);
        int type=server.getGameServerType();
        boolean isCN=1==type?true:false;
        if(isCN){
            JdbcTemplate jdbcTemplate =WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            Connection con = jdbcTemplate.getDataSource().getConnection();
            boolean flag=con.getAutoCommit();
            if(flag){con.setAutoCommit(false);}
            //PreparedStatement ps1 = con.prepareStatement(sql1);
            //ps1.setInt(1, serverId);
           // PreparedStatement ps2 = con.prepareStatement(sql2);
            //ps2.setInt(1, serverId);
            PreparedStatement ps3 = con.prepareStatement(sql3);
            ps3.setInt(1, serverId);
            try {
               //int i1=ps1.executeUpdate(); 
               //int i2=ps2.executeUpdate();
               int i3=ps3.executeUpdate();
               //if(i1<1||i2<1||i3<1){con.rollback();con.setAutoCommit(flag);con.close();}
               if(i3<1){con.rollback();con.setAutoCommit(flag);con.close();}
               con.commit();
               con.setAutoCommit(flag);
               con.close();
            } catch (Exception e) {
                con.rollback();
                con.setAutoCommit(flag);
                con.close();
                throw e;
            }
        }   
    }
    //添加业务告警擦书
    public  boolean insertAlarmParams(String planNumber,int type,String platform) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
            String insertSql = "insert into `gmtool`.`activety_alram`  (`timel`,`planNumber`,`type`,`platfrom`) VALUES (?,?,?,?)";
            jdbcTemplate.update(insertSql, new Object[] { System.currentTimeMillis(),planNumber,type,platform} );
        } catch (Exception e) {
            LoggerService.logError("create activity error", e);
            return false;
        }
        return true;
    }
    //修改告警参数
    public  boolean updateAlarmParams(String planNumber,String platfrom,int type,int id) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
            String insertSql = "update `gmtool`.`activety_alram` set planNumber = ? , timel=?,platform=? where type = ? and id = ?";
            jdbcTemplate.update(insertSql, new Object[] { planNumber,System.currentTimeMillis(),platfrom,type,id} );
        } catch (Exception e) {
            LoggerService.logError("修改 alarmparams error", e);
            return false;
        }
        return true;
    }
    
    public  boolean updateAlarmParams_temp(String planNumber) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
            String insertSql = "insert into `bad_word`  (`word`) VALUES (?)";
            jdbcTemplate.update(insertSql, new Object[] { planNumber} );
        } catch (Exception e) {
            LoggerService.logError("修改 alarmparams error", e);
            return false;
        }
        return true;
    }
    //删除权重
    public  boolean deleteAlarmParams(int groupId,int typeId) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
            String insertSql = "delete from `gmtool`.`activety_alram`  where id = ?";
            jdbcTemplate.update(insertSql, new Object[] { typeId} );
        } catch (Exception e) {
            LoggerService.logError("create activity error", e);
            return false;
        }
        return true;
    }
    //显示活动权重
    public  List<Map> getAlarmParams(int groupId) {
        List<Map> list = null;
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
            String insertSql = "select * from `gmtool`.`activety_alram`;";
            list = (List) jdbcTemplate.query(insertSql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Map> list = new ArrayList<Map>();
                    while (rs.next()) {
                        Map openTimeInfo = new HashMap();
                        int id = rs.getInt("id");
                        long timel = rs.getLong("timel");
                        int type = rs.getInt("type");
                        String planNumber = rs.getString("planNumber");
                        String platformplatform = rs.getString("platform");
                        openTimeInfo.put("id", id);
                        openTimeInfo.put("timel", timel);
                        openTimeInfo.put("type", type);
                        openTimeInfo.put("planNumber", planNumber);
                        openTimeInfo.put("platform", platformplatform);
                        list.add(openTimeInfo);
                    }
                    return list;
                }
            });
        } catch (Exception e) {
            LoggerService.logError("create activity error", e);
        }
        return list;
    }
        
  //获取服务器bundle
    public  List<Map> getNewServerBundlet() {
        List<Map> list = null;
        try {
            JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getSsoDbTemplate();
            String newServerBundle = "SELECT host_id ,bundle_group from server_info where `status` =1 and zone_id = 1 ORDER BY id desc LIMIT 2;";
            list = (List) jdbcTemplate.query(newServerBundle, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Map> list = new ArrayList<Map>();
                    while (rs.next()) {
                        Map openTimeInfo = new HashMap();
                        int id = rs.getInt("host_id");
                        int bundleGrounp = rs.getInt("bundle_group");
                        openTimeInfo.put("host_id", id);
                        openTimeInfo.put("bundle_group", bundleGrounp);
                        list.add(openTimeInfo);
                    }
                    return list;
                }
            });
        } catch (Exception e) {
            LoggerService.logError("get budleGroup  error", e);
        }
        return list;
    }
}
