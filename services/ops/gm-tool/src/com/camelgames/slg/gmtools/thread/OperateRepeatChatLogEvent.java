 package com.camelgames.slg.gmtools.thread;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import com.amazonaws.services.apigateway.model.Op;
import com.camelgames.slg.gmtools.bean.OperateRepeatChatLogBean;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.simba.athena.shaded.apache.log4j.Logger;

import commontools.FreeMarkerManager;
import commontools.ReportCommon;
import commontools.UcloudMailSender;
import freemarker.template.TemplateException;

 /**
  * 用于判断是否小号拉人等
  * @author zl
  * @date 2020-5-8
  */
public class OperateRepeatChatLogEvent extends TransactionScheduleEvent{
    private static final int queryId = 10632;//重复聊天
    public  static List<Map> isSendList = Lists.newArrayList();
    
    public static SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    public static String dataDay = simpleDateFormat.format(new Date());
    
    /**
     * 获取原始数据
     * @return
     * @throws Exception
     */
    public List<Map> getChatLog() throws Exception{
        String serverId = ReportCommon.getMostNewAndSecond(2);
       Map contion = ReportCommon.getDatehour();
////      
////        contion.put("@@date1", "2020-05-08 16");
////        contion.put("@@date2", "2020-05-08 17");
/*////      */ 
       // Map contion = Maps.newHashMap();
        //contion.put("@@date1", "2020-07-09 7");
       // contion.put("@@date2", "2020-07-10 9");
        contion.put("@@number", "5");
        Map mapdau = CustomQueryService.instance.query(queryId,serverId,contion,false);
        List<Map> result  = (List<Map>) ReportCommon.getMapformat(mapdau);
        return result;   
    }
    /**
     * 处理数据逻辑
     * @return
     * @throws Exception 
     * @throws UnsupportedEncodingException 
     */
    public List<Map> doseMap() throws UnsupportedEncodingException, Exception{
        List<Map> resultList = Lists.newArrayList();
        List<Map> dataMaps =getChatLog();
        if(dataMaps.size() == 0){
            return null;
        }else{
            List<OperateRepeatChatLogBean> ops = OperateRepeatChatLogBean.getInstacne().operateRepeatChatLogBeans(dataMaps);
            OperateRepeatChatLogBean.getInstacne().getUserId(ops);
            for(OperateRepeatChatLogBean op :ops){
                List<Map> baseInfo = op.getAllianceInfo();
                for(Map map: baseInfo){
                    String text = op.getText();
                    if(text.length() > 5){
                        map.put("text", op.getText());
                        map.put("md5", op.getMd5());
                        if(isSendList.contains(map)){
                            continue;
                        }else{
                            isSendList.add(map);
                            resultList.add(map);
                        }
                    }
                }
            }  
        }
        return resultList;   
    }
    /**
     * @throws Exception 
     * 
     */
    public void sendEmail() throws Exception{
        LoggerService.debug("开始运行监控aoz重复聊天邮件");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ重复聊天：" + week + " 数据汇总";
        Map map = Maps.newHashMap();
        List<Map> doseMaps =  doseMap();
        map.put("operate", doseMaps);
        if(doseMaps.size() == 0 ){
            LoggerService.debug("没有新增重复聊天");
            LoggerService.debug("{},已经存在得数量",isSendList.size());
        }else{
            String emailString  = FreeMarkerManager.getInstance().transform("oprChatLog.html", map);
            LoggerService.debug("数据准备完步,开始发送AOZ重复聊天邮件");
           // UcloudMailSender.getInstance().sendMail(new String[]{"jiangwen@camel4u.com","gaoshan@camel4u.com"}, null, title, emailString, "http");
            UcloudMailSender.getInstance().sentReportOther(new String[]{"jiangwen@camel4u.com","gaoshan@camel4u.com"},null ,emailString, title);
            LoggerService.debug("AOZ重复聊天邮件,发送完毕");
        }
        String dataNew = simpleDateFormat.format(new Date());
        if(!dataNew.equals(dataDay)){
            isSendList.clear();
            LoggerService.debug("isSendList已经清除,时间为{},清除的时的数量为{}",dataNew,isSendList.size());
            dataDay = dataNew;
        }
 
    }
    @Override
    public Object exec() {
            try {
                sendEmail() ;
            } catch (UnsupportedEncodingException e) {
                // TODO Auto-generated catch block
                 e.printStackTrace();
            } catch (Exception e) {
                // TODO Auto-generated catch block
                 e.printStackTrace();
            }
         return null;
    }
}
