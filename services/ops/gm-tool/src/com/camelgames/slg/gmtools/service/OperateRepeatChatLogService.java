 package com.camelgames.slg.gmtools.service;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.amazonaws.services.apigateway.model.Op;
import com.camelgames.slg.gmtools.bean.OperateRepeatChatLogBean;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import commontools.FreeMarkerManager;
import commontools.ReportCommon;
import commontools.UcloudMailSender;
import freemarker.template.TemplateException;

 /**
  * 用于判断是否小号拉人等
  * @author zl
  * @date 2020-5-8
  */
public class OperateRepeatChatLogService {
    private static final int queryId = 10632;
    private List<Map> isSendList = Lists.newArrayList();
    
    /**
     * 获取原始数据
     * @return
     * @throws Exception
     */
    public List<Map> getChatLog() throws Exception{
        String serverId = ReportCommon.getMostNewAndSecond(2);
        Map contion = ReportCommon.getDatehour();
       // Map contion = Maps.newHashMap();
        contion.put("@@date1", "2020-05-08 16");
        contion.put("@@date2", "2020-05-08 17");
        contion.put("@@number", 5);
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
            List<OperateRepeatChatLogBean> ops = OperateRepeatChatLogBean.getInstacne()
            .operateRepeatChatLogBeans(dataMaps);
            for(OperateRepeatChatLogBean op :ops){
                List<Map> baseInfo = op.getAllianceInfo();
                for(Map map: baseInfo){
                    if(op.getText().length() > 0){
                        map.put("text", op.getText());
                        map.put("md5", op.getMd5());
                    }
                    if(isSendList.contains(map)){
                        continue;
                    }else{
                        isSendList.add(map);
                        resultList.add(map);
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
    public String sendEmail() throws Exception{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ重复聊天：" + week + " 数据汇总";
        Map map = Maps.newHashMap();
        map.put("operate", doseMap());
        String emailString  = FreeMarkerManager.getInstance().transform("oprChatLog.html", map);
        LoggerService.debug("数据准备完步,开始AOZ重复聊天邮件");
        UcloudMailSender.getInstance().sendMail(new String[]{"jiangwen@camle4u.com","gaoshan@camel4u.com"}, null, title, emailString, "http");
        return emailString;
    }
}
