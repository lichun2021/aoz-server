package com.camelgames.slg.gmtools.impl;

import java.io.File;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.slg.gmtools.service.SLGService;
import com.camelgames.slg.gmtools.service.extraService.ComplementDataService;
import com.camelgames.tools.JsonUtils;

import commontools.ExcelToXml;
import commontools.FileUtil;

@RPCAnnotation
public class ActivityHandler {

  

    @RPCMethodAnnotation(name = "approve_activity", params = "group_id;id", auth = true)
    public boolean approveActivity(int groupId, int activityId) {
        boolean result = ActivityService.instance.approveActivity(groupId, activityId);
        return result;
    }
    //添加活动权重
    @RPCMethodAnnotation(name = "add_activity_weight", params = "typeId;name;weight", auth = true)
    public boolean addActivityWeight(int typeId,String name,int weight) {
        boolean result = ActivityService.instance.insertActivityWeight(1, typeId,name,weight);
        return result;
    }
    //修改加活动权重
    @RPCMethodAnnotation(name = "update_activity_weight", params = "typeId;name;weight", auth = true)
    public boolean updateActivityWeight(int typeId,String name,int weight) {
        boolean result = ActivityService.instance.updateActivityWeight(1, typeId,name,weight);
        return result;
    }
    //显示活动权重
    @RPCMethodAnnotation(name = "getAll_activity_weight", auth = true)
    public Map getAllActivityWeight() {
        List<Map> result = ActivityService.instance.getActivityWeight(1);
        Map ret = new HashMap();
        Collections.sort(result, new Comparator<Map>() {
            @Override
            public int compare(Map w1, Map w2) {
                return new Integer((Integer) w2.get("weight")).compareTo(new Integer((Integer) w1.get("weight")));
            }
        });
        ret.put("result", result);
        return ret;
    }
    
    //删除活动权重
    @RPCMethodAnnotation(name = "remove_activity_weight", params = "typeId", auth = false)
    public Map deleteActivityWeight(int type_id) {
        boolean result = ActivityService.instance.deleteActivityWeight(1,type_id);
        Map ret = new HashMap();
        ret.put("result", result);
        return ret;
    }
    /**
     * 单个活动关联服务器——————活动绑定
     * */
    @RPCMethodAnnotation(name = "save_activity_effect_server", params = "group_id;activity_id;effect_server", auth = true)
    public List<Map> saveActivityServer(int groupId, int activityId, String effectServerIdsStr) throws Exception {
        ActivityService.instance.saveActivityEffectServer(groupId, activityId, effectServerIdsStr);
        List<Integer> list = ActivityService.instance.getActivityEnableEffectServerIds(groupId, activityId);
        List<GameServer> serverList = WorkingGroupManager.instance.getGameServers(groupId);
        List<Map> result = new ArrayList<Map>();
        for (GameServer server : serverList) {
            Map map = new HashMap();
            map.put(GMToolServerProtocol.server_id, server.getGameServerId());
            map.put(GMToolServerProtocol.name, server.getName());
            map.put(GMToolServerProtocol.zone_id, server.getZoneId());
            map.put(GMToolServerProtocol.is_merge_server, server.getRootServerId() > 0 && !server.isRootServer());
            if (list.contains(server.getGameServerId())) {
                map.put(GMToolServerProtocol.selected, true);
            } else {
                map.put(GMToolServerProtocol.selected, false);
            }
            result.add(map);
        }
        return result;

        // boolean result =
        // ActivityService.instance.saveActivityEffectServer(groupId,
        // activityId, effectServerIdsStr);
        // return result;
        // return true;
    }

    /**
     * 多个活动关联服务器
     * */
    @RPCMethodAnnotation(name = "save_activitys_effect_server", params = "group_id;activity_ids;effect_server", auth = true)
    public void saveActivitysServer(int groupId, String activityIds, String effectServerIdsStr)throws Exception{
        String[] ids = activityIds.split(",");
        int activityId;
        for (int i = 0; i < ids.length; i++) {
            activityId=Integer.valueOf(ids[i]);
            saveActivityServer(groupId, activityId, effectServerIdsStr);
        } 
    }
    
    
    
    
    @RPCMethodAnnotation(name = "load_all_server_loop_open_time", params = "group_id;", auth = true)
    public Map loadAllServerlLoopOpenTime(int groupId) throws Exception {
        List<Map> serverLoopOpenTimes = ActivityService.instance.loadAllServerInfo(groupId);
        Map ret = new HashMap();
        ret.put(GMToolServerProtocol.server_loop, serverLoopOpenTimes);
        return ret;
    }

    @RPCMethodAnnotation(name = "remove_server_loop_open_time", params = "group_id;server_id", auth = true)
    public void removeServerlLoopOpenTime(int groupId, int serverId) throws Exception {
        ActivityService.instance.removeServerLoopOpenTime(groupId, serverId);
    }

    @RPCMethodAnnotation(name = "update_server_loop_open_time", params = "group_id;server_id;time_stamp", auth = true)
    public void updateServerlLoopOpenTime(int groupId, int serverId, long openTimestamp) throws Exception {
        ActivityService.instance.updateServerLoopOpenTime(groupId, serverId, openTimestamp);
    }

    // **********************************************************************************************

    @RPCMethodAnnotation(name = "create_activity", params = "group_id;activity;uncheck?", auth = true)
    public boolean createActivity(int groupId, String activityStr,boolean uncheck) throws Exception {
        LoggerService.debug("activityStr:" + activityStr);
        Map map = JsonUtils.fromStringToMap(activityStr);
        ActivityInfo activityInfo = new ActivityInfo();
        activityInfo.loadFromMap(map);
        ActivityService.instance.saveActivity(groupId, activityInfo, activityInfo.randomFileName,uncheck);
        return true;
    }

    @RPCMethodAnnotation(name = "update_activity", params = "group_id;activity;uncheck?", auth = true)
    public boolean updateActivity(int groupId, String activityStr,boolean uncheck) throws Exception {
        LoggerService.debug("activityStr:" + activityStr);
        Map map = JsonUtils.fromStringToMap(activityStr);
        ActivityInfo activityInfo = new ActivityInfo();
        activityInfo.loadFromMap(map);
 

        ActivityService.instance.saveActivity(groupId, activityInfo, activityInfo.randomFileName,uncheck);
        return true;
    }

    @RPCMethodAnnotation(name = "scrap_activity", params = "group_id;id", auth = true)
    public boolean scrapActivity(int groupId, int activityId) throws Exception {
         ActivityService.instance.scrapActivity(groupId, activityId);
        return true;
    }
   
    @RPCMethodAnnotation(name = "load_all_activity_brief", params = "group_id;", auth = false)
    public Map getAllActivityBrif(int group_id) throws Exception {
        List<Map> activitis = ActivityService.instance.getAllActivityBrief(group_id);
        Map ret = new HashMap();
        ret.put(GMToolServerProtocol.activity, activitis);
        return ret;
    }
    
    @SuppressWarnings("null")
    @RPCMethodAnnotation(name = "load_all_activity_brief_customization", params = "group_id;", auth = false)
    public Map getAllActivityBrifCustomizaition(int group_id) throws Exception {
        List<Map> activitis = ActivityService.instance.getAllActivityBrief(group_id);
        List<Map> activitisWait = new LinkedList<Map>();
        List<Map> activitisWas = new LinkedList<Map>();
        List<Map> activitisNow = new LinkedList<Map>();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Map> result = new ArrayList<Map>();
        List<Map> actName = new ArrayList<Map>();
        String[] typeCode = {"1002","1003","1004","1005","1006","1007","1008","1009","1010","1012","1013","1014","1015","1016","1017",
                             "1018","1019","1020","1021","1022","1023","1024","1025","1026","1027","1028","1029","1030","1031","1032",
                             "1033","1034","1035","1036","1037","1038","1039","1040","1041","1042","1043","1044","1045","1046",
                             "1047","1048","1049","1050","1051","1052","1053","1054","1055","1056","1057","1058"};
        String[] typeName = {"大循环活动","支付活动","资源田产产出增益","矿点采集产出增益","打怪经验增益","资源田收获额外产出","矿点采集额外产出","打怪额外掉落",
                "累计充值","道具抽奖","道具兑换","邀请活动","转盘活动","世界BOSS","文本活动","远古遗迹额外掉落","每日登录奖励","访问NPC活动","热卖活动","消耗活动",
                "水怪活动","累计消耗","堡垒争霸赛","拉霸抽奖","开服活动","个人杀怪","跨服杀敌","问答活动","玩家活跃积分","成长基金","许愿池","循环充值","循环消耗",
                "蛮荒大陆","定制礼包","跨服大循环","合服活动","藏宝图宝藏","不显示奖池抽奖","气泡问答","造兵额外奖励","开服战力活动","控制资源","春节年兽",
                "社交需求分享图片","新远征玩法","定制礼包2","用户召回","多档任务","调查问卷","彩虹币活动","神秘商店","连续充值","玩家故事","王国祷告日","首充礼包"};
        for(int i =0 ;i<typeCode.length;i++){
            HashMap map = new HashMap();
            String key = typeCode[i];
            String value = typeName[i];
            map.put("type_", key);
            map.put("typeName", value);
            actName.add(map);
        }
     
        for(int i = 0;i <activitis.size();i++ ){
            Map map = activitis.get(i);
            int type =  (Integer) map.get("type");
            String flag = " ";
            long startTiemTem = (Long) map.get("begin_time");
            long endTimeTem = (Long) map.get("end_time");
            String starTtime = simpleDateFormat.format(new Date(startTiemTem));
            String endTime = simpleDateFormat.format(new Date(endTimeTem));
            long currentTime = (System.currentTimeMillis());
            if(currentTime > endTimeTem){
                flag = "was";
            }else if(currentTime < startTiemTem){
                flag = "wait";
            }else if((currentTime > startTiemTem) && (currentTime < endTimeTem)){
                flag = "now";
            }
            for(int j = 0 ;j < actName.size();j ++){
                Map map2 = actName.get(j);
                String type_ = (String) map2.get(String.valueOf("type_"));
                String typName = (String) map2.get(String.valueOf("typeName"));
                if(type == Integer.valueOf(type_) ){
                    map.put("type_", type_);
                    map.put("typeName", typName);
                    map.put("startTimeForMat", starTtime);
                    map.put("endTimeForMat", endTime);
                    map.put("flag", flag);
                }
            }
            
        }
        int countwas =0;
        int countwait = 0;
        int countnow = 0;
        
        for(int i = 0;i < activitis.size();i ++){
            Map map2 = activitis.get(i);
            String flagNew = (String) map2.get("flag");
            if(flagNew.equals("was")){
                activitisWas.add(map2);
                countwas ++;
            }else if(flagNew.equals("wait")){
                activitisWait.add(map2);
                countwait ++;
            }else if(flagNew.equals("now")){
                activitisNow.add(map2);
                countnow ++;
            }
        }
        System.out.println("countwas:" + countwas +"/n"
                + "countwait" + countwait + "/n"
                + "countnow" + countnow);
        Map ret = new HashMap();
        ret.put("activityAll", activitis);
        ret.put("activityWas", activitisWas);
        ret.put("activityWait", activitisWait);
        ret.put("activityNow", activitisNow);
      
        return ret;
    }

    @RPCMethodAnnotation(name = "load_all_activity_by_server", params = "group_id;server_id;", auth = false)
    public Map getActivityByServerId(int groupId, int serverId) throws Exception {
        List<Integer> activitis = ActivityService.instance.getActivityIdsByEnableServerId(groupId, serverId);
        Map ret = new HashMap();
        ret.put(GMToolServerProtocol.activity, activitis);
        return ret;
    }

    @RPCMethodAnnotation(name = "save_server_activity", params = "group_id;server_id;activities;", auth = true)
    public void saveServerActivity(int groupId, int serverId, Integer[] activities) throws Exception {
        ActivityService.instance.saveServerEffectActivity(groupId, serverId, activities);
    }
    @RPCMethodAnnotation(name = "load_activity_by_id", params = "group_id;id", auth = false)
    public Map getActivityById(int groupId, int activityId) throws Exception {
        Map ret = new HashMap();
        // Map activityMap = ActivityService.instance.getActivityById(groupId,
        // activityId);
        // List<Map> activityRules =
        // ActivityService.instance.getActivityRuleByActivityId(groupId,
        // activityId);
        // List<Map> giftPackages =
        // ActivityService.instance.getActivityGiftPackageByActivityId(groupId,
        // activityId);
        // ret.put(GMToolServerProtocol.activity, activityMap);
        // ret.put(GMToolServerProtocol.rule, activityRules);
        // ret.put(GMToolServerProtocol.gift_package, giftPackages);
        return ret;
    }

    @RPCMethodAnnotation(name = "load_activity_effect_server", params = "group_id;activity_id", auth = true)
    public Map loadActivityServer(int groupId, int activityId, String effectServerIdsStr) throws Exception {
        List<Integer> list = ActivityService.instance.getActivityEnableEffectServerIds(groupId, activityId);

        Map result = new HashMap();
        result.put("list", list);
        return result;
    }

    @RPCMethodAnnotation(name = "get_activity_from_excel", params = "file;randomFileName", auth = true)
    public Map getActivityBaseDataFromExcel(String file, String randomFileName) throws Exception {

        String path = Constants.getFileUploadPath() + File.separator + randomFileName;
        byte[] data = FileUtil.getBytesFromFile(new File(path));
        String xml = ExcelToXml.gen(data);
        if (StringUtils.isEmpty(xml)) {
            throw new Exception("parse to xml error.");
        }
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("name", "name");
        result.put("desc", "desc");
        result.put("file_name", randomFileName);
        result.put("file", file);
        return result;
    }


    @RPCMethodAnnotation(name = "get_bad_words", params = "group_id;keyword", auth = true)
    public Map getBadWord(int groupId, String keyword) throws Exception {
        List<Map> list = SLGService.instance.getBadWord(groupId, keyword);
        Map result = new HashMap();
        result.put("list", list);
        return result;
    }

    @RPCMethodAnnotation(name = "del_bad_word", params = "group_id;id", auth = true)
    public Map deleteBadWord(int groupId, int id) throws Exception {
        SLGService.instance.deleteBadWord(groupId, id);
        return new HashMap();     
    }
    @RPCMethodAnnotation(name = "add_bad_word", params = "group_id;word", auth = true)
    public Map addBadWord(int groupId, String word) throws Exception {
        SLGService.instance.addBadWord(groupId, word);
        return new HashMap(); 
    }
    
    /**
     * 补足数据库表的数据的接口
     * */
    @RPCMethodAnnotation(name = "complementData",auth = true)
    public boolean approveActivity(){
        boolean result = ComplementDataService.instance.fillData("/data/superking_gmtool_test/csv/total.csv");
        return result;
    }
    
    /**
     * 服务器去除活动
     * */
    @RPCMethodAnnotation(name = "dislodgeActivities",params = "group_id;server_ids;activities",auth = true)
    public void serversDislodgeActivities(int groupId, int[] serverIds, Integer[] activities) throws Exception{
        ActivityService.instance.dislodgeServerEffectActivity(groupId,serverIds,activities);
    }
    
    /**信任设备开关*/
    @RPCMethodAnnotation(name="trustServer",params="group_id;server_id",auth=true)
    public void trustNewServer(int workingGroupId,int serverId) throws Exception{
        ActivityService.instance.serverTrustDevice(workingGroupId,serverId);
    }
    
    /**
     * @throws Exception */
    @RPCMethodAnnotation(name="insertServerId",params="group_id;server_id",auth=true)
    public void insertCNAndTaiQi(int workingGroupId,int serverId) throws Exception{
        ActivityService.instance.insertCNAndTaiQi(workingGroupId,serverId);//国服和泰奇
        ActivityService.instance.insertCN(workingGroupId, serverId);//只适用国服
    }
    /**获取特别id的礼包配置*/
    @RPCMethodAnnotation(name="get_activity_excell",params="startId;endId",auth=false)
    public void getAcativityExcell(int startId,int endId) throws Exception{
       try {
           JdbcTemplate activiJdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
           String newServerBundle = "select id,name,from_unixtime(begin_time/1000,'%Y-%m-%d') time, file_name,random_file_name from activity.activity where type=1003 and id >= ? and id <= ?";
           List<Map> list  = (List) activiJdbcTemplate.query(newServerBundle, new Object[] {startId,endId}, new ResultSetExtractor() {
               @Override
               public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                   List<Map> list = new ArrayList<Map>();
                   String pathString  = Constants.getFileUploadPath() + File.separator ;
                   while (rs.next()) {
                       int id = rs.getInt("id");
                       String name = rs.getString("name");
                       String time = rs.getString("time");
                       String fileName = rs.getString("file_name");
                       String randomFileNname = rs.getString("random_file_name");
                       if(new File(pathString+randomFileNname).exists()){
                           try {
                            FileUtil.copyFileContent(pathString+randomFileNname, "/data/uploadTemp/"+id+"_"+name+".xlsx", false);
                            LoggerService.debug("开始下载文件{},{},{},{},{},{}",id,name,time,fileName,randomFileNname,1);
                        } catch (IOException e) {
                            LoggerService.debug("开始下载文件出错{},{},{},{},{},{}",id,name,time,fileName,randomFileNname,2);
                             e.printStackTrace();
                        }
                       }else{
                           LoggerService.debug("开始下载文件没有{},{},{},{},{},{},{}",id,name,time,fileName,randomFileNname,0);
                       }
                   }
                   return null;
               }
           });
       } catch (Exception e) {
           LoggerService.logError("r", e);
       }
    }
 
}
