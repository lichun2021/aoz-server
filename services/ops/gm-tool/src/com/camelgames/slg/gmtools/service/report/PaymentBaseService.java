package com.camelgames.slg.gmtools.service.report;

import java.util.Map;

import com.camelgames.slg.gmtools.service.CustomQueryService;

/**
 * 付费基础日报
 * */
public class PaymentBaseService {
    final private static int BASE_REPORT_QUERY_ID_1=10181;//付费基础报告1
    final private static int BASE_REPORT_QUERY_ID_2=10181;//付费基础报告2
    final private static int BASE_REPORT_QUERY_ID_3=10181;//付费基础报告3
    final private static int BASE_REPORT_QUERY_ID_4=10181;//付费基础报告4
    final private static int BASE_REPORT_QUERY_ID_5=10181;//付费基础报告5
    final private static int BASE_REPORT_QUERY_ID_6=10181;//付费基础报告6
    final private static int BASE_REPORT_QUERY_ID_7=10181;//付费基础报告7
    final private static int BASE_REPORT_QUERY_ID_8=10181;//付费基础报告8
    
    
    
    public void handle(){
        Map<String, ? extends Object> dataMap = handleData();
        handleView(dataMap);
    }
    public Map<String,? extends Object> handleData(){
        //CustomQueryService.instance.query(BASE_REPORT_QUERY_ID_1, serverId, conditions, false);
        
        
        
        return null;
    }
    public String handleView(Map<String,? extends Object> data){
        
        return null;
    }
    
    
}
