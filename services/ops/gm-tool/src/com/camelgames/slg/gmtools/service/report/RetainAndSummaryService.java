package com.camelgames.slg.gmtools.service.report;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.jdbc.core.JdbcTemplate;
import com.alibaba.fastjson.JSON;
import com.camelgames.slg.gmtools.impl.CustomQueryHandler;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.TextTemplateWrapper;

public class RetainAndSummaryService {
    private JdbcTemplate reportJdbcTemplate;
    private static TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
    public static RetainAndSummaryService instance;
    static{
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
    }
    public RetainAndSummaryService(){if(null==instance){instance=this;}}
    
    //手动执行接口
    public void getResult(String resourceId){
        LoggerService.debug("ltv report start......    resourceId={}", resourceId);
        String html=getHtml();
        new Stat1(null).sentReportMail(new String[] {"baochaofan@camel4u.com"}, html,"【War and Order】ltv及留存报告");
        if(resourceId!=null){
            LoggerService.debug("start save report ....    resourceId={}", resourceId);
            new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),reportJdbcTemplate)).start();
        }
        LoggerService.debug("end ltv report ....");
    }
    //自动执行接口
    public void getResult_auto(final String resourceId){
        LoggerService.debug("ltv report auto start......    resourceId={}", resourceId);
        new Thread(new Runnable(){
            @Override
            public void run() {
                getResult(resourceId);
            }
        }).start();
    }
    
    public String getHtml(){
        Map<String,Object> data=new HashMap();
        LoggerService.info("start ltv report ....");
        Map<String, List<Map>> data1 = this.queryLTV(data);
        LoggerService.info("start summary report ....");
        Map<String, Object> data2 = this.querySummary(data);
        Map dataMap=new LinkedHashMap();
        dataMap.put("userback", data2.get("userback"));//留存率
        dataMap.put("LTVTable2", data1.get("LTVTable2"));//分服LTV统计-海外用户
        dataMap.put("retainedTable2", data1.get("retainedTable2"));//分服留存数据-国外渠道
        
        LoggerService.info("start history report ....");
        synthetiseHistoryRecovery(data2);
        dataMap.put("historyData", data2.get("historyData"));//历史回收数据/当日数据
        
        LoggerService.info("start synthetise report ....");
        synthetiseRecoveryContrast(data1);
        dataMap.put("LTVTable1", data1.get("LTVTable1"));
        dataMap.put("recoveryContrast", data1.get("recoveryContrast"));//历史回收对比
        dataMap.put("LTVTable3", data1.get("LTVTable3"));
        dataMap.put("LTVTable4", data1.get("LTVTable4"));
        dataMap.put("retainedTable3", data1.get("retainedTable3"));
        dataMap.put("retainedTable4", data1.get("retainedTable4"));
        dataMap.put("retainedTable1", data1.get("retainedTable1"));
        
        LoggerService.info("start filter report ....");
        filterData(dataMap);
        
        
        //TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        //templateWrapper.setTemplateDiretoryPath("E:\\WorkSpaces\\eclipse\\wao_win32\\GmToolServerFor_SLG\\web\\WEB-INF\\template");
        //templateWrapper.init();
        String html=templateWrapper.transform("report/retain_summary_report.html", dataMap); 
        LoggerService.info("start color report ....");
        html=parseHtml(html);
        //FileUtils.writeAllText("F:\\test\\report\\retain_summary_report.html", html, Charset.forName("utf-8"));
        return html;
    }
    
    //ltv和留存查询
    public Map<String,List<Map>> queryLTV(Map result){
        Date currentDate=new Date();
        Map<String,List<Map>> dataMap=null;
        try {
//          dataMap=JSON.parseObject(FileUtils.readAllText("F:\\test\\report\\ltv.json", Charset.forName("utf-8")), new TypeReference<Map<String,List<Map>>>(){});
            dataMap=new Stat2(null).createReport_new(currentDate);
            //FileUtils.writeAllText("F:\\test\\report\\ltv.json", JSON.toString(map), Charset.forName("utf-8"));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dataMap;
    }
    //汇总查询
    public Map<String,Object> querySummary(Map result){
        Date currentDate=new Date();
        Map<String,Object> dataMap=null;
        try {
            dataMap=new Stat1(null).createReportData(currentDate);
            //FileUtils.writeAllText("F:\\test\\report\\summary.json", JSON.toString(data), Charset.forName("utf-8"));
//            dataMap=JSON.parseObject(FileUtils.readAllText("F:\\test\\report\\summary.json", Charset.forName("utf-8")),new TypeReference<Map<String,Object>>(){});  
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dataMap;
    }
    
    //合并历史回收数据
    public void synthetiseHistoryRecovery(Map<String,Object> data){
        Map<String,Object> map=(Map<String,Object>)data.get("historyData");
        List<Map> serverList=(List<Map>)map.get("serverList");
        CustomQueryHandler handler=new CustomQueryHandler();
        try {
            List<Map> data832=wrap(handler.queryReport(832, JSON.toJSONString(new HashMap()), null, false, false));
            //FileUtils.writeAllText("F:\\test\\report\\832.json", JSON.toJSONString(data832), Charset.forName("utf-8"));
//            List<Map> data832=JSON.parseArray(FileUtils.readAllText("F:\\test\\report\\832.json", Charset.forName("utf-8")), Map.class);
            for(Map map1:serverList){
                for(Map map2:data832){
                    if(map1.get("server_name").toString().equals(map2.get("server_id").toString())){ map1.put("avg_currency", map2.get("avg_currency"));}
                }
                map1.put("avg",Float.toString(Float.valueOf(map1.get("pay_amount").toString().replaceAll(",", ""))/Integer.valueOf(map1.get("days").toString().replaceAll(",", ""))));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //合成服务器整体回收对比表格
    public void synthetiseRecoveryContrast(Map<String,List<Map>> data){
            List<Map>deleted=new ArrayList<Map>();
            List<Map> list =data.get("LTVTable1");
            CustomQueryHandler handler=new CustomQueryHandler();
            try {
                List<Map> data1043 = wrap(handler.queryReport(1043, JSON.toJSONString(new HashMap()), null, false, false));
//                FileUtils.writeAllText("F:\\test\\report\\1043.json", JSON.toJSONString(data1043), Charset.forName("utf-8"));
                List<Map> data1042 = wrap(handler.queryReport(1042, JSON.toJSONString(new HashMap()), null, false, false));
//                FileUtils.writeAllText("F:\\test\\report\\1042.json", JSON.toJSONString(data1042), Charset.forName("utf-8"));
//                List<Map> data1043=wrap(JSON.parseObject(FileUtils.readAllText("F:\\test\\report\\1043.json", Charset.forName("utf-8")), new TypeReference<Map<String,List<Object>>>(){}));
//                List<Map> data1042=wrap(JSON.parseObject(FileUtils.readAllText("F:\\test\\report\\1042.json", Charset.forName("utf-8")), new TypeReference<Map<String,List<Object>>>(){}));
                //合并data1043与data1042
                for(Map map:data1043){
                    for(Map map1:data1042){
                        if(Integer.valueOf(map.get("server_id").toString()).intValue()==Integer.valueOf(map1.get("server_id").toString()).intValue()){
                            map.put("yesterday_dau", map1.get("dau"));
                            map.put("yesterday_currency", map1.get("currency"));
                            break;
                        }
                    }
                }
                //合并data1043与LTVTable1
                for(Map map:data1043){
                    for(Map map1:list){
                        if(Integer.valueOf(map.get("server_id").toString().trim()).intValue()==Integer.valueOf(map1.get("server_id").toString().trim()).intValue()){
                            map.put("days", map1.get("days"));
                            map.put("ltv1", map1.get("ltv1"));
                            map.put("ltv2", map1.get("ltv2"));
                            map.put("ltv3", map1.get("ltv3"));
                            map.put("ltv4", map1.get("ltv4"));
                            map.put("ltv5", map1.get("ltv5"));
                            map.put("ltv6", map1.get("ltv6"));
                            map.put("ltv7", map1.get("ltv7"));
                            map.put("ltv15", map1.get("ltv15"));
                            map.put("ltv30", map1.get("ltv30"));
                            map.put("ltv60", map1.get("ltv60"));
                            map.put("ltv90", map1.get("ltv90"));
                            map.put("ltv120", map1.get("ltv120"));
                            break;
                        }
                    }
                }
                //剔除被合掉的服务器
                for(Map map:data1043){
                    if(null==map.get("days")){deleted.add(map);}
                }
                for(Map map:deleted){data1043.remove(map);}
                data.put("recoveryContrast", data1043);
                
            } catch (Exception e) {
                e.printStackTrace();
            }
    }
    
    //数据筛选分类
    public void filterData(Map dataMap){
        //分服ltv统计-全部
        List<Map> LTVTable1=(List<Map>)dataMap.get("LTVTable1");
        dataMap.put("LTVTable2_all", LTVTable1);
        
        //分服ltv统计-海外用户筛选
        List<Map> LTVTable2=(List<Map>)dataMap.get("LTVTable2");
        List<Map>LTVTable2_us=new ArrayList<Map>();
        for(Map map:LTVTable2){
            if(Integer.valueOf(map.get("days").toString())<32){
                if("".equals(map.get("type").toString().trim())){
                    LTVTable2_us.add(map);
                }
            }
        }
        dataMap.put("LTVTable2_us", LTVTable2_us);
        //分服ltv统计-国内用户筛选
        List<Map> LTVTable3=(List<Map>)dataMap.get("LTVTable3");
        List<Map>LTVTable2_cn=new ArrayList<Map>();
        for(Map map:LTVTable3){
            if(Integer.valueOf(map.get("days").toString())<32){
                if(map.get("type").toString().trim().toUpperCase().contains("CN")){
                  LTVTable2_cn.add(map);
              }
            }
        }
        dataMap.put("LTVTable2_cn", LTVTable2_cn);
        
        
        //分服ltv统计-泰奇用户筛选
        List<Map> LTVTable4=(List<Map>)dataMap.get("LTVTable4");
        List<Map>LTVTable2_taiqi=new ArrayList<Map>();
        for(Map map:LTVTable4){
            if(Integer.valueOf(map.get("days").toString())<32){
                if(map.get("type").toString().trim().toUpperCase().contains("T")){
                    LTVTable2_taiqi.add(map);
              }
            }
        }
        dataMap.put("LTVTable2_taiqi", LTVTable2_taiqi);
        
        //分服留存数据筛选-全部
        List<Map> retainedTable1=(List<Map>)dataMap.get("retainedTable1");
        dataMap.put("retainedTable2_all", retainedTable1);
        
        //分服留存数据筛选-海外
        List<Map> retainedTable2=(List<Map>)dataMap.get("retainedTable2");
        List<Map>retainedTable2_us=new ArrayList<Map>();
        for(Map map:retainedTable2){
            if(Integer.valueOf(map.get("days").toString())<=32){
                if("".equals(map.get("type").toString().trim())){
                    retainedTable2_us.add(map);
                }
            }
        }
        dataMap.put("retainedTable2_us", retainedTable2_us);
        //分服留存数据筛选-国内
        List<Map> retainedTable3=(List<Map>)dataMap.get("retainedTable3");
        List<Map>retainedTable2_cn=new ArrayList<Map>();
        for(Map map:retainedTable3){
            if(Integer.valueOf(map.get("days").toString())<=32){
                if(map.get("type").toString().trim().toUpperCase().contains("CN")){
                    retainedTable2_cn.add(map);
                }
            }
        }
        dataMap.put("retainedTable2_cn", retainedTable2_cn);
        //分服留存数据筛选-泰奇
        List<Map> retainedTable4=(List<Map>)dataMap.get("retainedTable4");
        List<Map>retainedTable2_taiqi=new ArrayList<Map>();
        for(Map map:retainedTable4){
            if(Integer.valueOf(map.get("days").toString())<=32){
                if(map.get("type").toString().trim().toUpperCase().contains("T")){
                    retainedTable2_taiqi.add(map);
                }
            }
        }
        dataMap.put("retainedTable2_taiqi", retainedTable2_taiqi);
        
        
        //历史回收数据分类筛选
        Map<String,Object> historyData=(Map<String,Object>)dataMap.get("historyData");
        List<Map>serverList=(List<Map>)historyData.get("serverList");
        List<Map>serverList_us=new ArrayList<Map>();
        List<Map>serverList_cn=new ArrayList<Map>();
        List<Map>serverList_taiqi=new ArrayList<Map>();
        historyData.put("serverList_us", serverList_us);
        historyData.put("serverList_cn", serverList_cn);
        historyData.put("serverList_taiqi", serverList_taiqi);
        for(Map map:serverList){
            if("".equals(map.get("server_type").toString().trim())){
                serverList_us.add(map);
            }else if(map.get("server_type").toString().trim().contains("CN")){
                serverList_cn.add(map);
            }else{
                serverList_taiqi.add(map);
            }
        }
        //服务器整体回收对比筛选分类
        List<Map> recoveryContrast=(List<Map>)dataMap.get("recoveryContrast");
        List<Map>recoveryContrast_us=new ArrayList<Map>();
        List<Map>recoveryContrast_cn=new ArrayList<Map>();
        List<Map>recoveryContrast_taiqi=new ArrayList<Map>();
        dataMap.put("recoveryContrast_us", recoveryContrast_us);
        dataMap.put("recoveryContrast_cn", recoveryContrast_cn);
        dataMap.put("recoveryContrast_taiqi", recoveryContrast_taiqi);
        for(Map map:recoveryContrast){
            if("国际".equals(map.get("server_type").toString().trim())){
                recoveryContrast_us.add(map);
            }else if(map.get("server_type").toString().trim().contains("国内")){
                recoveryContrast_cn.add(map);
            }else{
                recoveryContrast_taiqi.add(map);
            }
        }
    }
    
    //封装数据
    public List<Map> wrap(Map data){
        List<Map> result=new ArrayList<Map>();
        List<String> columns=(List<String>)data.get("column");
        List<List<String>> data1=(List<List<String>>)data.get("data");
        for(List<String> li:data1){
            Map map=new HashMap();
            for(int i=0;i<columns.size();i++){
                map.put(columns.get(i), li.get(i));
            }
            result.add(map);
        }
        return result;
    }
    
    //解析html
    public String parseHtml(String html){
        if(html==null){ return null;}
        Document doc = Jsoup.parse(html);
        //给分服ltv统计表格添加色阶
        Elements ltv_tables = doc.getElementsByClass("ltv-js");
        for(Element table:ltv_tables){
            createColorGradation(table,new int[]{5,6,7,8,9,10,11,12,13,14,15,16});
        }
        //给分服留存数据表格添加色阶
        Elements retain_tables = doc.getElementsByClass("retain-js");
        for(Element table:retain_tables){
            createColorGradation(table,new int[]{5,6,7,8,9,10,11,12,13,14});
        }
        //给历史回收数据表格添加色阶
        Elements history_recovery_tables = doc.getElementsByClass("history-recovery-js");
        for(Element table:history_recovery_tables){
            createColorGradation(table,new int[]{6,9,13});
        }
        //给服务器整体回收对比表格添加色阶
        Elements recovery_contrast_tables = doc.getElementsByClass("recovery-contrast-js");
        for(Element table:recovery_contrast_tables){
            createColorGradation(table,new int[]{4,5,6,7,8,9,10,12,13,14,15,16,17,18,19,20,21,22,23});
        }
        
        
        
        return html=doc.outerHtml();
    }
    
    //添加色阶
    public void createColorGradation(Element table,int[]columns){
        for(int column:columns){
            //排序
            Elements tds = table.getElementsByClass("column_"+column);
            Collections.sort(tds, new Comparator<Element>(){
                @Override
                public int compare(Element o1, Element o2) {
                    String text1=o1.text().trim();
                    String text2=o2.text().trim();
                    if(text1.contains("%")){text1=text1.substring(0,text1.indexOf("%"));}
                    if(text2.contains("%")){text2=text2.substring(0,text2.indexOf("%"));}
                    
                    if(text1.contains("$")){
                        text1=text1.substring(text1.indexOf("$")+1).trim();
                    }
                    if(text2.contains("$")){
                        text2=text2.substring(text2.indexOf("$")+1).trim();
                    }
                    
                    if(text1.contains(",")){text1=text1.replaceAll(",", "");}
                    if(text2.contains(",")){text2=text2.replaceAll(",", "");}
                    float f1=0,f2=0;
                    try{
                        f1=Float.valueOf("".equals(text1)?"0":text1);
                        f2=Float.valueOf("".equals(text2)?"0":text2);
                    }catch(Exception e){
                        System.out.println(text1+"|"+text2);
                    }
                    
                    
                    return f1-f2<0?1:(f1-f2==0?0:-1);
                }
            });
            //排除空值或者0值对象
            Elements deleted=new Elements();
            for(Element td:tds){
                String text=td.text().trim();
                text=text.contains("%")?text.substring(0,text.indexOf("%")):text;
                text=text.contains("$")?text.substring(text.indexOf("$")+1).trim():text;
                text=text.contains(",")?text.replaceAll(",", ""):text;
                
                if("".equals(text.trim())){
                    deleted.add(td);
                }else if(0==Float.valueOf(text.trim()).floatValue()){
                    deleted.add(td);
                }
            }
            for(Element td:deleted){tds.remove(td);}
            //计算色阶
            if(tds.size()==1){tds.get(0).attr("style", "background-color: rgb(255, 0, 150); ");return;}else if(tds.size()<1){return;}
            String maxText=tds.get(0).text().trim();
            maxText=maxText.contains("%")?maxText.substring(0, maxText.indexOf("%")):maxText;
            maxText=maxText.contains("$")?maxText.substring(maxText.indexOf("$")+1).trim():maxText;
            maxText=maxText.contains(",")?maxText.replaceAll(",", ""):maxText;
            
            if("".equals(maxText)){continue;}
            float maxValue=Float.valueOf(maxText);
            
            float minValue=0;
            int minIndex=0;
            for(int i=tds.size()-1;i>=0;i--){
                String text=tds.get(i).text().trim();
                if(text.contains("%")){text=text.substring(0,text.indexOf("%"));}
                if(text.contains("$")){text=text.substring(text.indexOf("$")+1).trim();}
                if(text.contains(",")){text=text.replaceAll(",", "");}
                
                if(!"".equals(text)){minValue=Float.valueOf(text);break;}
                ++minIndex;
            }
            
            
            String mediumText=tds.get((tds.size()-minIndex)/2).text().trim();
            if(mediumText.contains("%")){mediumText=mediumText.substring(0,mediumText.indexOf("%"));}
            if(mediumText.contains("$")){mediumText=mediumText.substring(mediumText.indexOf("$")+1).trim();}
            if(mediumText.contains(",")){mediumText=mediumText.replaceAll(",", "");}
            
            float mediumValue=Float.valueOf(mediumText);
            
            
            for(Element td:tds){
                String currentText=td.text().trim();
                if(currentText.contains("%")){currentText=currentText.substring(0,currentText.indexOf("%"));}
                if(currentText.contains("$")){currentText=currentText.substring(currentText.indexOf("$")+1).trim();}
                if(currentText.contains(",")){currentText=currentText.replaceAll(",", "");}
                
                float currentValue=Float.valueOf("".equals(currentText)?"0":currentText);
                if(currentValue==0){continue;}
                
                if(currentValue>mediumValue){
                    int g=(int)((currentValue-mediumValue)*(255/(maxValue-mediumValue))*0.85);
                    td.attr("style", "background-color: rgb(255, "+(int)((255-g)*0.85)+", 150); ");continue;
                }else if(currentValue==mediumValue){
                    td.attr("style", "background-color: rgb("+(int)(255*0.95)+", "+(int)(255*0.95)+", 160); ");continue;
                }else{
                    int r=(int)((currentValue-minValue)*(255/(mediumValue-minValue))*0.85);
                    td.attr("style", "background-color: rgb("+(r)+", "+((int)(255*0.85))+",150); ");continue;
                }
            }
        }
    }
    
    
    
    public void setReportJdbcTemplate(JdbcTemplate reportJdbcTemplate) {
        this.reportJdbcTemplate = reportJdbcTemplate;
    }
    public static void main(String[]args){
        RetainAndSummaryService service=new RetainAndSummaryService();
        service.getHtml();
        
    }
}
