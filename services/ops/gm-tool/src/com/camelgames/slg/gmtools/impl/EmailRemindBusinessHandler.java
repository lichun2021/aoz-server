package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.RequestContext;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.impl.opmonitor.PageBuilder;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.thread.ScheduleCallEvent;
import com.camelgames.tools.JsonUtils;

import commontools.ReportCommon;
import commontools.UcloudMailSender;


public class EmailRemindBusinessHandler extends ScheduleCallEvent{
    public static int  serverId = 0;
    public static int  i = 0;
    @Override
    public Object exec() {
        openServerRemind();
        return null;
    }

    @Override
    public String getName() {
        return "邮件提醒参考开服数据";
    }
    /**
     * 1.发5封邮件不发了
     * 2.当serverId 换了以后,再重新开服发
     * @return
     * @throws Exception
     */
    public void openServerRemind(){
        Map conditions = new HashMap();
        String title = "hello,警告警告,请查看开服参数数据";
        try {
            Map resultMap = CustomQueryService.instance.query(10305, "", conditions, false);
            int serverIdnow = Integer.valueOf((String)resultMap.get("server_id"));
            if(i ==0){
                serverId = serverIdnow;
            }
            int installs = Integer.valueOf((String)resultMap.get("install"));
            String content ="服务器 "  +
                "serverId:"+resultMap.get("server_id") + "的installs数量为" + installs +
                "麻烦确定开服时间";
            if(installs > 60000){
                Thread.sleep(1000 * 60 );
                i++;
                if(i < 3){
                    UcloudMailSender.getInstance().sendMail(new String[]{"wangjianhua@camel4u.com","zhanglong@camle4u.com"}, null, title, content, "http");
                }
            }
            if(serverId != serverIdnow){
                i = 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
       
       
     
    }
}
