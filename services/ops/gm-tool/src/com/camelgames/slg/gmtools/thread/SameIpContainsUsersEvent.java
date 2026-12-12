 package com.camelgames.slg.gmtools.thread;

import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


import com.camelgames.slg.gmtools.bean.SameIpContainsUserBean;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import commontools.FreeMarkerManager;
import commontools.ReportCommon;
import commontools.UcloudMailSender;

 public class SameIpContainsUsersEvent  extends TransactionScheduleEvent{
    private static final int queryId = 10688;
    private static final int queryId1 = 10689;
    public  static List<Map> isSendList = Lists.newArrayList();   
    public static SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    public static String dataDay = simpleDateFormat.format(new Date());
    
    /**
     * 获取原始数据
     * @return
     * @throws Exception
     */
    public List<Map> getIpLog() throws Exception{
        String serverId = ReportCommon.getMostNewAndSecond(2); 
        Map contion = Maps.newHashMap();
        contion.put("@@n", "5");
  
        Map mapdau = CustomQueryService.instance.query(queryId,serverId,contion,false);
        List<Map> result  = (List<Map>) ReportCommon.getMapformat(mapdau);
        return result;   
    }
    public List<Map> doseMap() throws UnsupportedEncodingException, Exception{
        String serverId = ReportCommon.getMostNewAndSecond(2); 
        List<Map> resultList = Lists.newArrayList();
        List<Map> dataMaps =getIpLog();
        if(dataMaps.size() == 0){
            return null;
        }else{
            List<SameIpContainsUserBean> sameIpContainsUserBeans = SameIpContainsUserBean.getInstacne().sameIpContainsUserBeans(dataMaps);
            String allianceId = SameIpContainsUserBean.getInstacne().allianceIds(sameIpContainsUserBeans);
            Map contion = new HashMap();
            contion.put("@@sname", allianceId);
            LoggerService.debug("查询参数,联盟id{}",contion.toString());
            if(allianceId.equals("")){
                return resultList;
            }
            Map mapdau = CustomQueryService.instance.query(queryId1,serverId,contion,false);
            List<Map> result  = (List<Map>) ReportCommon.getMapformat(mapdau);
            resultList.addAll(result);
        }
        return resultList;   
    }
    /**
     * @throws Exception 
     * 
     */
    public void sendEmail() throws Exception{
        LoggerService.debug("开始运行监控aoz重复ip监控邮件");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ单一ip重复账号：" + week + " 数据汇总";
        Map map = Maps.newHashMap();
        List<Map> doseMaps =  doseMap();
        LoggerService.debug("获取{},发送的数据,数据的数量{}",doseMaps.toString(),doseMaps.size());
        map.put("samIpMoreAccounts", doseMaps);
        if(doseMaps.size() == 0 ){
            LoggerService.debug("没有新增相同iP多个账号");
            LoggerService.debug("新增相同iP多个账号{},已经存在得数量",isSendList.size());
        }else{
            String emailString  = FreeMarkerManager.getInstance().transform("sameIpMoreAccount.html", map);
            LoggerService.debug("数据准备完步,开始发送AOZ重复聊天邮件");
            //UcloudMailSender.getInstance().sendMail(new String[]{"gaoshan@camel4u.com","jiangwen@camel4u.com"}, null, title, emailString, "http");
            UcloudMailSender.getInstance().sentReportOther(new String[]{"jiangwen@camel4u.com","gaoshan@camel4u.com"},null ,emailString, title);
            LoggerService.debug("AOZ同一个Ip多个账号,发送完毕");
        }
        
 
    }
    @Override
    public Object exec() {
        try {
            sendEmail() ;
         } catch (Exception e) {
             // TODO Auto-generated catch block
              e.printStackTrace();
         }
         return null;
    }

}
