package com.camelgames.slg.gmtools.service.query;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import org.apache.commons.lang.StringUtils;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.thread.CustomSqlQueryEvent;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.JsonUtils;
import commontools.CSVUtil;

public class CustomDataQuery extends Thread{

    List<Future> futureList = new ArrayList<Future>();
    Map<Future, SQLQueryEvent> taskList = new HashMap<Future, SQLQueryEvent>();
    Map<Integer,List<Integer>> finishedMap = new HashMap<Integer,List<Integer>>();
    int days = 110;//从1月到4月20号
    List<Integer> dateList = new ArrayList<Integer>();
    
    String sql = "select user_id, timestamp, 0 as yun_type, value1 as message from request_log_@@date where name='createTopic' union "
    + "select user_id, timestamp, 1 as yun_type, value1 as message from request_log_@@date where name='commentTopic' and value3=72002 union "
    + "select user_id, timestamp, 1 as yun_type, value2 as message from request_log_@@date where name='commentTopic' and value4=72002 union "
    + "select user_id, timestamp, 2 as yun_type, value3 as message from request_log_@@date where name='sendAllianceChatMessage' and value2=70001 union "
    + "select user_id, timestamp, 2 as yun_type, value4 as message from request_log_@@date where name='sendAllianceChatMessage' and value3=70001 union "
    + "select user_id, timestamp, 3 as yun_type, value1 as message from request_log_@@date where name='sendAllianceGroup' union "
    + "select user_id, timestamp, 4 as yun_type, value3 as message from request_log_@@date where name='singleChat';";
    
    
    public void run(){
        try{
        readLog();
        SimpleDateFormat standardFormat = new SimpleDateFormat("yyMMdd");
        Date date =standardFormat.parse("180101");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        for(int i=0;i<days;i++){
            calendar.add(Calendar.DATE, 1);
            dateList.add(Integer.parseInt(standardFormat.format(calendar.getTime())));
   
        }
     
        startServerBatchQueryChart();
        }catch(Exception e){
           LoggerService.logError("start custom query error...........", e); 
            
        }   
        
        
        
        
        
    }
    
 

    
    private void startServerBatchQueryChart(){

        List<GameServer> servers = CustomQueryGroupManager.instance.getQueryGroup().getGameServers();
        for (GameServer server : servers) {
           
            if(server == null || server.getGameServerType()==0 || isFinisled(server.getGameServerId())){
                continue;
            }
            for(int i=0;i<dateList.size();i++){
                if(!isFinisled(server.getGameServerId(),dateList.get(i))){
                  try{  
                   CustomSqlQueryEvent event = new CustomSqlQueryEvent(server.getGameServerId(), dateList.get(i), sql);
                   Future future = ScheduleEventManager.instance.exeuteCallEvent(event);
                   Boolean value =(Boolean)future.get();
                   addFinishedLog(server.getGameServerId(),dateList.get(i));
                  }catch(Exception e){
                      LoggerService.logError("date query error2,server="+server.getGameServerId()+" date="+dateList.get(i), e);
                      
                  }
                }
                
            }
 
        }

    }
  
    private Boolean readLog(){       
        String filePath = Constants.getFileDownloadPath()+"/custom_quer.txt";
        if(new File(filePath).exists()){
        String text = FileUtils.readAllText(filePath);
        if(StringUtils.isEmpty(text)){
            this.finishedMap =(Map<Integer,List<Integer>>) JsonUtils.fromStringToMap(text);
            
        }else{
            LoggerService.logError("load customData query log error,text is null",new Object[]{});
            
        }
      
        }
        return new File(filePath).exists();
        
    }
    private void addFinishedLog(int serverId,int date) throws IOException{
        if(!finishedMap.containsKey(serverId)){
            List<Integer> dateList = new ArrayList<Integer>();
            finishedMap.put(serverId, dateList);
        }
        finishedMap.get(serverId).add(date);
        FileUtils.writeAllText("custom_query.txt", JsonUtils.toString(finishedMap));
        
    }
    private boolean isFinisled(int serverId){
      return  finishedMap.containsKey(serverId)&& finishedMap.get(serverId).size()>=days;
        
    }
    
    private boolean isFinisled(int serverId,int date) {
        if(finishedMap.containsKey(serverId) && finishedMap.get(serverId).contains(date)){
            return true;
        }
          return false; 
      }
public static void main(String[] args) throws ParseException{
//    List<Integer> dateList = new ArrayList<Integer>();
//    SimpleDateFormat standardFormat = new SimpleDateFormat("yyMMdd");
//    Date date =standardFormat.parse("180101");
//    Calendar calendar = Calendar.getInstance();
//    calendar.setTime(date);
//    for(int i=0;i<110;i++){
//        calendar.add(Calendar.DATE, 1);
//        dateList.add(Integer.parseInt(standardFormat.format(calendar.getTime())));
//
//    }
    try {
        String value = "%5Bff0000%5D+Max+%0A+%E8%B0%81%E4%B8%BB%E6%B2%89%E6%B5%AE%0A+%E5%BC%BA%E5%8A%BF%E6%8B%9B%E4%BA%BA+%0A%E5%85%A5%E7%9B%9F%E4%B8%80%E5%91%A8+%E6%8D%90%E7%8C%AE%E7%AC%AC%E4%B8%80%0A+%EE%90%9F%EE%90%9F%F0%9F%91%8F%F0%9F%91%8F%E5%A5%96%E5%8A%B150%E5%9D%97%E9%92%B1%F0%9F%91%8F%F0%9F%91%8F%EE%90%9F%EE%90%9F%0A+%E6%8D%90%E7%8C%AE%E7%AC%AC%E4%BA%8C%F0%9F%91%86%F0%9F%91%86+%E6%8D%90%E7%8C%AE%E7%AC%AC%E4%B8%89%0A%E5%A5%96%E5%8A%B120%E5%9D%97%E9%92%B1%F0%9F%91%88%F0%9F%91%89%E5%A5%96%E5%8A%B110%E5%9D%97%E9%9";
        System.out.println(value.lastIndexOf("%")+"    "+ value.length());
        if(value.lastIndexOf("%")>value.length()-3){
            value =  value.substring(0, value.lastIndexOf("%"));
        }
        System.out.println(value);
        System.out.println(URLDecoder.decode(value,"utf-8"));
    } catch (UnsupportedEncodingException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
    }
}
}
