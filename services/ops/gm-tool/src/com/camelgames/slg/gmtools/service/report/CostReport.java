package com.camelgames.slg.gmtools.service.report;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.report.iface.MapDescComparator;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;
import commontools.DateUtil;
import commontools.FreeMarkerManager;
import commontools.UcloudMailSender;

/**AOZ花费报表*/
public class CostReport {
    private static final String MAIL_TITLE="AOZ_CN花费报表：{{date}} 数据汇总";
    
    private static final int MARKET_AUTO_COST_CN_1=10425;
    private static final int MARKET_AUTO_COST_CN_2=10426;
    
    private static CostReport instance=new CostReport();
    
    private CostReport(){}
    
    public static CostReport getInstance(){
        return instance;
    }
    
    public void handle(String resourceId){
        ScheduleEventManager.instance.submitReportTask(new CostReportTask(resourceId));
    }
    
    static class CostReportTask implements Runnable{
        String resourceId;
        public CostReportTask(String resourceId){
            this.resourceId=resourceId;
        }
        
        @Override
        public void run() {
            LoggerService.info("start report {}",resourceId==null?MAIL_TITLE:resourceId);
            boolean isUnfinished=true;
            while(isUnfinished){
                Long next_stat_time=(Long)CustomQueryService.instance.getReportJdbc().query("select next_stat_time from report_item where id =34", new ResultSetExtractor(){
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException,DataAccessException {
                        if(rs.next())return rs.getLong("next_stat_time");
                            return null;
                        }
                    });
                    long now=System.currentTimeMillis(),start=(next_stat_time==null?0L:next_stat_time.longValue())*1000;
                    isUnfinished=now>=start;
                    LoggerService.info("check snapshot status id=34 next_stat_time is {} ,now is {}", start,now);
                    try {
                        if(isUnfinished)Thread.sleep(1000*60*10);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
            }
            
            try{
                Map<String,Object> dataMap=new HashMap<String,Object>();
                List<Map<String,String>> data10425=CustomQueryService.instance.queryList(MARKET_AUTO_COST_CN_1, "", new HashMap<String,Object>());
                List<Map<String,String>> data10426=CustomQueryService.instance.queryList(MARKET_AUTO_COST_CN_2, "",new HashMap<String,Object>());
                Collections.sort(data10425, new MapDescComparator("install_date",DateUtil.getInstance().getFormat("yyyy-MM-dd", null),1));
                dataMap.put("table1", data10425);
                dataMap.put("table2", data10426);
                String html=FreeMarkerManager.getInstance().transform("report/aoz_cost_cn.html", dataMap);
                UcloudMailSender.getInstance().sendMail(
                        new String[]{"yilv@camel4u.com","yezhen@camel4u.com","wangfengjuan@camel4u.com","shaxue@camel4u.com","bujian@camel4u.com","yangqi@camel4u.com","yangjing@camel4u.com","shangjiashuo@camel4u.com"},
                        new String[]{"baochaofan@camel4u.com"}, 
                        MAIL_TITLE.replace("{{date}}", DateUtil.getInstance().getlastDate("yyyy年MM月dd日  E", Locale.CHINESE,-1)), 
                        html,"http");
                
                if(resourceId!=null){
                    LoggerService.debug("start save report ....    resourceId={}", resourceId);
                    new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),CustomQueryService.instance.getReportJdbc())).start();
                }
            }catch(Exception e){
                LoggerService.logError("report  error", e);
            }
        }
    }
    
}
