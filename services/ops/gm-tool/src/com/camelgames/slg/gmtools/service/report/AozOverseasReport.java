package com.camelgames.slg.gmtools.service.report;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.commons.httpclient.util.DateUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.ParseException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.apache.poi.ss.formula.functions.Count;
import org.apache.xmlbeans.impl.xb.xsdschema.TotalDigitsDocument.TotalDigits;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.jdbc.core.JdbcTemplate;

import com.amazonaws.services.support.model.CaseCreationLimitExceededException;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.AozOverseasReportService;
import com.camelgames.slg.gmtools.service.query.QueryData;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.TextTemplateWrapper;
import com.simba.athena.shaded.apache.log4j.Logger;

import commontools.ReportCommon;
import commontools.StringTool;
import commontools.UcloudMailSender;

public class AozOverseasReport {

    private static String html4=null;
    private JdbcTemplate reportJdbc;
    public int working_root_id = 1;
    public AozOverseasReport(JdbcTemplate reportJdbc) {
        this.reportJdbc = reportJdbc;
    }

    /*********************************************************************************************************************
     *** 
     *** 报表1
     *** 
     *** 
     ************************************************************************************************************************/
    private BigDecimal getBigDecimal(Object obj) {
        if (obj == null) {
            return new BigDecimal(0);
        } else if (obj instanceof String && StringUtils.isEmpty((String) obj)) {
            return new BigDecimal("0");
        }
        return new BigDecimal(obj.toString());
    }
    //getSheet1EveryDayCostTotalplatform
    public List<Map> getTotalStatDate(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataLast = AozOverseasReportService.instance.getSheet1EveryDayCostTotalNext();//getSheet1EveryDayCostTotal
        List<Map> dataFirst = AozOverseasReportService.instance.getSheet1EveryDayCostTotal();
        List<Map> dataSecond = AozOverseasReportService.instance.getSheet1EveryDayCostTotalNextTotal();
      
        List<Map> result = new ArrayList<Map>();
        for(int i = 0;i<dataFirst.size();i++){
            Map map1 = dataFirst.get(i);
            HashMap resultMap = new HashMap();
            String date1 = (String) map1.get("install_date");
            result.add(map1);
            for(int j = 0;j<dataSecond.size();j++){
                Map map2 = dataSecond.get(j);
                String date2 = (String) map2.get("install_date1");
                String mediaSource = (String)map2.get("install_date");
                if(date1.equals(date2)){
                    result.add(map2);
                }
                for(int k = 0;k < dataLast.size();k++){
                    Map map3 = dataLast.get(k);
                    String date3= (String) map3.get("install_date1"); 
                    String mediaSource2= (String)map3.get("media_source");
                    if(date3.equals(date2) && mediaSource2.equals(mediaSource) && date1.equals(date2)){
                        result.add(map3);
                    }
                }
            }
        }
      /*  List<Map> resultSort = new ArrayList<Map>();
        for(int i = 0; i < result.size();i++){
            Map map = result.get(i);
            String instal_date = (String) map.get("install_date");
            int flag = instal_date.indexOf("-");
            if(flag > 0){
                resultSort.add(map);
            }
            for(int j = 0;j<result.size();j++){
                Map map2 = result.get(j);
                String install_date2 = "";
                if(map2.get("install_date1") != null){
                    install_date2 = (String) map2.get("install_date1");
                   // int installs = (Integer) map2.get("installs");
                    if(instal_date.equals(install_date2)){
                        
                    }
                }
            }
        }*/
        return result;
    }
    
    
    
    public List<Map> getTotalStatDateFace(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataLast = AozOverseasReportService.instance.getSheet1EveryDayCostTotalNext_faceBook_agency_platform();//getSheet1EveryDayCostTotal
        List<Map> dataFirst = AozOverseasReportService.instance.getSheet1EveryDayCostTotalNext_faceBook();
        List<Map> dataSecond = AozOverseasReportService.instance.getSheet1EveryDayCostTotalNext_faceBook_agency();
      
        List<Map> result = new ArrayList<Map>();
        for(int i = 0;i<dataFirst.size();i++){
            Map map1 = dataFirst.get(i);
            HashMap resultMap = new HashMap();
            String date1 = (String) map1.get("install_date");
            result.add(map1);
            for(int j = 0;j<dataSecond.size();j++){
                Map map2 = dataSecond.get(j);
                String date2 = (String) map2.get("install_date1");
                String mediaSource = (String)map2.get("install_date");
                if(date1.equals(date2)){
                    result.add(map2);
                }
                for(int k = 0;k < dataLast.size();k++){
                    Map map3 = dataLast.get(k);
                    String date3= (String) map3.get("install_date1"); 
                    String mediaSource2= (String)map3.get("agency");
                    if(date3.equals(date2) && mediaSource2.equals(mediaSource) && date1.equals(date2)){
                        result.add(map3);
                    }
                }
            }
        }
      /*  List<Map> resultSort = new ArrayList<Map>();
        for(int i = 0; i < result.size();i++){
            Map map = result.get(i);
            String instal_date = (String) map.get("install_date");
            int flag = instal_date.indexOf("-");
            if(flag > 0){
                resultSort.add(map);
            }
            for(int j = 0;j<result.size();j++){
                Map map2 = result.get(j);
                String install_date2 = "";
                if(map2.get("install_date1") != null){
                    install_date2 = (String) map2.get("install_date1");
                   // int installs = (Integer) map2.get("installs");
                    if(instal_date.equals(install_date2)){
                        
                    }
                }
            }
        }*/
        return result;
    }
    public List<Map> getTotalStatDate_1(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataFirst = AozOverseasReportService.instance.getSheet1_1EveryDayCostTotal();
        List<Map> dataFouth = AozOverseasReportService.instance.getSheet1_1_EveryDayCostTotalplatform();
        List<Map> result = new ArrayList<Map>();
        for(int i = 0;i<dataFirst.size();i++){
            Map map1 = dataFirst.get(i);
            String date1 = (String) map1.get("install_date");
            result.add(map1);
            for(int j = 0;j<dataFouth.size();j++){
                Map map2 = dataFouth.get(j);
                String date2 = (String) map2.get("install_date1");
                if(date1.equals(date2)){
                    result.add(map2);
                }
               
            }
        }
        
        return result;
    }
    /**
     * sheet2 ROI回收1
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getTotalStatDate1(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rio();
       
        List<Map> result = new ArrayList<Map>();
        
        
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        double rev_45ayT = 0.00;
        double rev_60ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Roi_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Roi_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Roi_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Roi_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Roi_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Roi_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Roi_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Roi_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Roi_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Roi_day30a"));
            double rev_45ay = Double.valueOf((String) map.get("Roi_day45a"));
            double rev_60ay = Double.valueOf((String) map.get("Roi_day60a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;  
            rev_45ayT +=  rev_45ay;   
            rev_60ayT +=  rev_60ay;
        }
       /* HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Roi_day1a",  (rev_1dayT));
        mapTolta.put("Roi_day2a",  rev_2dayT);
        mapTolta.put("Roi_day3a",  rev_3dayT);
        mapTolta.put("Roi_day4a",  rev_4dayT);
        mapTolta.put("Roi_day5a",  rev_5dayT);
        mapTolta.put("Roi_day6a",  rev_6dayT);
        mapTolta.put("Roi_day7a",  rev_7dayT);
        mapTolta.put("Roi_day14a",  rev_14dayT);
        mapTolta.put("Roi_day20a",  rev_20dayT);
        mapTolta.put("Roi_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Roi_day") ){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =getNumberPrecent(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }else if(key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }
                
            }
        }
        return dataOrigin;
        
    }
    /**
     * 近30日整体roi(安卓)
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    
    public List<Map> getTotalStatDate1_Android(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rio_Android();
       
        List<Map> result = new ArrayList<Map>();
        
        
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        double rev_45ayT = 0.00;
        double rev_60ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Roi_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Roi_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Roi_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Roi_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Roi_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Roi_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Roi_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Roi_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Roi_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Roi_day30a"));
            double rev_45ay = Double.valueOf((String) map.get("Roi_day45a"));
            double rev_60ay = Double.valueOf((String) map.get("Roi_day60a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;
            rev_45ayT +=  rev_45ay;
            rev_60ayT +=  rev_60ay;
        }
       /* HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Roi_day1a",  (rev_1dayT));
        mapTolta.put("Roi_day2a",  rev_2dayT);
        mapTolta.put("Roi_day3a",  rev_3dayT);
        mapTolta.put("Roi_day4a",  rev_4dayT);
        mapTolta.put("Roi_day5a",  rev_5dayT);
        mapTolta.put("Roi_day6a",  rev_6dayT);
        mapTolta.put("Roi_day7a",  rev_7dayT);
        mapTolta.put("Roi_day14a",  rev_14dayT);
        mapTolta.put("Roi_day20a",  rev_20dayT);
        mapTolta.put("Roi_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Roi_day") ){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =getNumberPrecent(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }else if(key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }
                
            }
        }
        return dataOrigin;
        
    }
    /**
     * 近30日整体roi(ios)
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getTotalStatDate1_ios(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rio_ios();
       
        List<Map> result = new ArrayList<Map>();
        
        
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        double rev_45ayT = 0.00;
        double rev_60ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Roi_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Roi_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Roi_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Roi_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Roi_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Roi_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Roi_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Roi_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Roi_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Roi_day30a"));
            double rev_45ay = Double.valueOf((String) map.get("Roi_day45a"));
            double rev_60ay = Double.valueOf((String) map.get("Roi_day60a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;
            rev_45ayT +=  rev_45ay; 
            rev_60ayT +=  rev_60ay;
        }
       /* HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Roi_day1a",  (rev_1dayT));
        mapTolta.put("Roi_day2a",  rev_2dayT);
        mapTolta.put("Roi_day3a",  rev_3dayT);
        mapTolta.put("Roi_day4a",  rev_4dayT);
        mapTolta.put("Roi_day5a",  rev_5dayT);
        mapTolta.put("Roi_day6a",  rev_6dayT);
        mapTolta.put("Roi_day7a",  rev_7dayT);
        mapTolta.put("Roi_day14a",  rev_14dayT);
        mapTolta.put("Roi_day20a",  rev_20dayT);
        mapTolta.put("Roi_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Roi_day") ){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =getNumberPrecent(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }else if(key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }
                
            }
        }
        return dataOrigin;
        
    }
    
    
    public List<Map> getTotalStatDate1_CostbigerZero(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rio_bigger();
       
        List<Map> result = new ArrayList<Map>();
        
        
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        double rev_45ayT = 0.00;
        double rev_60ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Roi_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Roi_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Roi_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Roi_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Roi_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Roi_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Roi_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Roi_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Roi_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Roi_day30a"));
            double rev_45ay = Double.valueOf((String) map.get("Roi_day45a"));
            double rev_60ay = Double.valueOf((String) map.get("Roi_day60a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;   
            rev_45ayT +=  rev_45ay;
            rev_60ayT +=  rev_60ay;
        }
        /*
        HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Roi_day1a",  (rev_1dayT));
        mapTolta.put("Roi_day2a",  rev_2dayT);
        mapTolta.put("Roi_day3a",  rev_3dayT);
        mapTolta.put("Roi_day4a",  rev_4dayT);
        mapTolta.put("Roi_day5a",  rev_5dayT);
        mapTolta.put("Roi_day6a",  rev_6dayT);
        mapTolta.put("Roi_day7a",  rev_7dayT);
        mapTolta.put("Roi_day14a",  rev_14dayT);
        mapTolta.put("Roi_day20a",  rev_20dayT);
        mapTolta.put("Roi_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);
        */
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Roi_day") ){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =getNumberPrecent(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }else if(key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }
            }
        }
        return dataOrigin;
        
    }
    

    /**
     * 
     * 近30日买量roi(Android)
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getTotalStatDate1_CostbigerZero_Android(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rio_bigger_Android();
       
        List<Map> result = new ArrayList<Map>();
        
        
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        double rev_45ayT = 0.00;
        double rev_60ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Roi_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Roi_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Roi_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Roi_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Roi_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Roi_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Roi_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Roi_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Roi_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Roi_day30a"));
            double rev_45ay = Double.valueOf((String) map.get("Roi_day45a"));
            double rev_60ay = Double.valueOf((String) map.get("Roi_day60a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;  
            rev_45ayT +=  rev_45ay; 
            rev_60ayT +=  rev_60ay;
        }
        /*
        HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Roi_day1a",  (rev_1dayT));
        mapTolta.put("Roi_day2a",  rev_2dayT);
        mapTolta.put("Roi_day3a",  rev_3dayT);
        mapTolta.put("Roi_day4a",  rev_4dayT);
        mapTolta.put("Roi_day5a",  rev_5dayT);
        mapTolta.put("Roi_day6a",  rev_6dayT);
        mapTolta.put("Roi_day7a",  rev_7dayT);
        mapTolta.put("Roi_day14a",  rev_14dayT);
        mapTolta.put("Roi_day20a",  rev_20dayT);
        mapTolta.put("Roi_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);
        */
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Roi_day") ){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =getNumberPrecent(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }else if(key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }
                
            }
        }
        return dataOrigin;
        
    }
    
    /**
     * 
     * 近30日买量roi(ios)
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getTotalStatDate1_CostbigerZero_ios(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rio_bigger_ios();
       
        List<Map> result = new ArrayList<Map>();
        
        
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        double rev_45ayT = 0.00;
        double rev_60ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Roi_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Roi_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Roi_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Roi_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Roi_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Roi_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Roi_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Roi_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Roi_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Roi_day30a"));
            double rev_45ay = Double.valueOf((String) map.get("Roi_day45a"));
            double rev_60ay = Double.valueOf((String) map.get("Roi_day60a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay; 
            rev_45ayT +=  rev_45ay;
            rev_60ayT +=  rev_60ay;
        }
        /*
        HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Roi_day1a",  (rev_1dayT));
        mapTolta.put("Roi_day2a",  rev_2dayT);
        mapTolta.put("Roi_day3a",  rev_3dayT);
        mapTolta.put("Roi_day4a",  rev_4dayT);
        mapTolta.put("Roi_day5a",  rev_5dayT);
        mapTolta.put("Roi_day6a",  rev_6dayT);
        mapTolta.put("Roi_day7a",  rev_7dayT);
        mapTolta.put("Roi_day14a",  rev_14dayT);
        mapTolta.put("Roi_day20a",  rev_20dayT);
        mapTolta.put("Roi_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);
        */
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Roi_day") ){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =getNumberPrecent(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }else if(key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =(getNubmerFormatTwo(valueString)) ;
                    map.put(key, value);
                }
                
            }
        }
        return dataOrigin;
        
    }
    
    
    
    public List<Map> getTotalStatDate1_1(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rev();
        List<Map> result = new ArrayList<Map>();
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Rev_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Rev_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Rev_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Rev_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Rev_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Rev_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Rev_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Rev_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Rev_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Rev_day30a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;        
        }
        /*HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Rev_day1a",  (rev_1dayT));
        mapTolta.put("Rev_day2a",  rev_2dayT);
        mapTolta.put("Rev_day3a",  rev_3dayT);
        mapTolta.put("Rev_day4a",  rev_4dayT);
        mapTolta.put("Rev_day5a",  rev_5dayT);
        mapTolta.put("Rev_day6a",  rev_6dayT);
        mapTolta.put("Rev_day7a",  rev_7dayT);
        mapTolta.put("Rev_day14a",  rev_14dayT);
        mapTolta.put("Rev_day20a",  rev_20dayT);
        mapTolta.put("Rev_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Rev_day")  || key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value = getNubmerFormatTwo(valueString)  ;
                    map.put(key, value);
                }
                
            }
        }
        LinkedList<Map> reusltFinshed = new LinkedList<Map>();
        for(int i = 0 ;i < dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            HashMap map2 = new HashMap();
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                String value = (String) entry.getValue();
                if(value.indexOf(".") == -1){//没有找到
                    map2.put(key, value);
                }else{
                    map2.put(key, getNumebrPointTwo(value));
                }
            }
            reusltFinshed.add(map2);
        }
        return reusltFinshed;
        
    }
    
    
    public List<Map> getTotalStatDate1_1_Android(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rev_Android();
       
        List<Map> result = new ArrayList<Map>();
        
        
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Rev_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Rev_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Rev_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Rev_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Rev_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Rev_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Rev_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Rev_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Rev_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Rev_day30a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;        
        }
        /*HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Rev_day1a",  (rev_1dayT));
        mapTolta.put("Rev_day2a",  rev_2dayT);
        mapTolta.put("Rev_day3a",  rev_3dayT);
        mapTolta.put("Rev_day4a",  rev_4dayT);
        mapTolta.put("Rev_day5a",  rev_5dayT);
        mapTolta.put("Rev_day6a",  rev_6dayT);
        mapTolta.put("Rev_day7a",  rev_7dayT);
        mapTolta.put("Rev_day14a",  rev_14dayT);
        mapTolta.put("Rev_day20a",  rev_20dayT);
        mapTolta.put("Rev_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Rev_day")  || key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value = getNubmerFormatTwo(valueString)  ;
                    map.put(key, value);
                }
                
            }
        }
        LinkedList<Map> reusltFinshed = new LinkedList<Map>();
        for(int i = 0 ;i < dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            HashMap map2 = new HashMap();
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                String value = (String) entry.getValue();
                if(value.indexOf(".") == -1){//没有找到
                    map2.put(key, value);
                }else{
                    map2.put(key, getNumebrPointTwo(value));
                }
            }
            reusltFinshed.add(map2);
        }
        return reusltFinshed;
        
    }
    
    public List<Map> getTotalStatDate1_1_ios(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rev_ios();
       
        List<Map> result = new ArrayList<Map>();
        
        
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Rev_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Rev_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Rev_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Rev_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Rev_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Rev_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Rev_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Rev_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Rev_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Rev_day30a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;        
        }
        /*HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Rev_day1a",  (rev_1dayT));
        mapTolta.put("Rev_day2a",  rev_2dayT);
        mapTolta.put("Rev_day3a",  rev_3dayT);
        mapTolta.put("Rev_day4a",  rev_4dayT);
        mapTolta.put("Rev_day5a",  rev_5dayT);
        mapTolta.put("Rev_day6a",  rev_6dayT);
        mapTolta.put("Rev_day7a",  rev_7dayT);
        mapTolta.put("Rev_day14a",  rev_14dayT);
        mapTolta.put("Rev_day20a",  rev_20dayT);
        mapTolta.put("Rev_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Rev_day")  || key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value = getNubmerFormatTwo(valueString)  ;
                    map.put(key, value);
                }
                
            }
        }
        LinkedList<Map> reusltFinshed = new LinkedList<Map>();
        for(int i = 0 ;i < dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            HashMap map2 = new HashMap();
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                String value = (String) entry.getValue();
                if(value.indexOf(".") == -1){//没有找到
                    map2.put(key, value);
                }else{
                    map2.put(key, getNumebrPointTwo(value));
                }
            }
            reusltFinshed.add(map2);
        }
        return reusltFinshed;
        
    }
    
    
    
    public List<Map> getTotalStatDate1_1_filtterMed_Android(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rev_filtterMed_Android();
        List<Map> result = new ArrayList<Map>();
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Rev_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Rev_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Rev_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Rev_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Rev_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Rev_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Rev_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Rev_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Rev_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Rev_day30a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;        
        }
        /*HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Rev_day1a",  (rev_1dayT));
        mapTolta.put("Rev_day2a",  rev_2dayT);
        mapTolta.put("Rev_day3a",  rev_3dayT);
        mapTolta.put("Rev_day4a",  rev_4dayT);
        mapTolta.put("Rev_day5a",  rev_5dayT);
        mapTolta.put("Rev_day6a",  rev_6dayT);
        mapTolta.put("Rev_day7a",  rev_7dayT);
        mapTolta.put("Rev_day14a",  rev_14dayT);
        mapTolta.put("Rev_day20a",  rev_20dayT);
        mapTolta.put("Rev_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Rev_day")  || key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value = getNubmerFormatTwo(valueString)  ;
                    map.put(key, value);
                }
                
            }
        }
        LinkedList<Map> reusltFinshed = new LinkedList<Map>();
        for(int i = 0 ;i < dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            HashMap map2 = new HashMap();
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                String value = (String) entry.getValue();
                if(value.indexOf(".") == -1){//没有找到
                    map2.put(key, value);
                }else{
                    map2.put(key, getNumebrPointTwo(value));
                }
            }
            reusltFinshed.add(map2);
        }
        return reusltFinshed;
        
    }
    public List<Map> getTotalStatDate1_1_filtterMed_ios(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rev_filtterMed_ios();
        List<Map> result = new ArrayList<Map>();
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Rev_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Rev_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Rev_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Rev_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Rev_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Rev_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Rev_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Rev_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Rev_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Rev_day30a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;        
        }
        /*HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Rev_day1a",  (rev_1dayT));
        mapTolta.put("Rev_day2a",  rev_2dayT);
        mapTolta.put("Rev_day3a",  rev_3dayT);
        mapTolta.put("Rev_day4a",  rev_4dayT);
        mapTolta.put("Rev_day5a",  rev_5dayT);
        mapTolta.put("Rev_day6a",  rev_6dayT);
        mapTolta.put("Rev_day7a",  rev_7dayT);
        mapTolta.put("Rev_day14a",  rev_14dayT);
        mapTolta.put("Rev_day20a",  rev_20dayT);
        mapTolta.put("Rev_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Rev_day")  || key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value = getNubmerFormatTwo(valueString)  ;
                    map.put(key, value);
                }
                
            }
        }
        
        LinkedList<Map> reusltFinshed = new LinkedList<Map>();
        for(int i = 0 ;i < dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            HashMap map2 = new HashMap();
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                String value = (String) entry.getValue();
                if(value.indexOf(".") == -1){//没有找到
                    map2.put(key, value);
                }else{
                    map2.put(key, getNumebrPointTwo(value));
                }
            }
            reusltFinshed.add(map2);
        }
        return reusltFinshed;
        
    }
    public List<Map> getTotalStatDate1_1_filtterMed(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet2Rev_filtterMed();
        List<Map> result = new ArrayList<Map>();
        double totalT = 0.00;
        double rev_1dayT = 0.00;
        double rev_2dayT = 0.00;
        double rev_3dayT = 0.00;
        double rev_4dayT = 0.00;
        double rev_5dayT = 0.00;
        double rev_6dayT = 0.00;
        double rev_7dayT = 0.00;
        double rev_14dayT = 0.00;
        double rev_20dayT = 0.00;
        double rev_30ayT = 0.00;
        for(int i = 0;i < dataOrigin.size(); i++){
            Map map = dataOrigin.get(i);
            double total = Double.valueOf(getNubmerFormatTwo((String) map.get("total_cost")));
            double rev_1day = Double.valueOf((String) map.get("Rev_day1a"));
            double rev_2day = Double.valueOf((String) map.get("Rev_day2a"));
            double rev_3day = Double.valueOf((String) map.get("Rev_day3a"));
            double rev_4day = Double.valueOf((String) map.get("Rev_day4a"));
            double rev_5day = Double.valueOf((String) map.get("Rev_day5a"));
            double rev_6day = Double.valueOf((String) map.get("Rev_day6a"));
            double rev_7day = Double.valueOf((String) map.get("Rev_day7a"));
            double rev_14day = Double.valueOf((String) map.get("Rev_day14a"));
            double rev_20day = Double.valueOf((String) map.get("Rev_day20a"));
            double rev_30ay = Double.valueOf((String) map.get("Rev_day30a"));
            totalT += total;
            rev_1dayT +=  rev_1day;
            rev_2dayT +=  rev_2day;
            rev_3dayT += rev_3day;
            rev_4dayT += rev_4day;
            rev_5dayT += rev_5day;
            rev_6dayT += rev_6day;
            rev_7dayT += rev_7day;
            rev_14dayT += rev_14day;
            rev_20dayT += rev_20day;
            rev_30ayT +=  rev_30ay;        
        }
        /*HashMap mapTolta = new HashMap();
        mapTolta.put("install_date", "总计");
        mapTolta.put("total_cost",  (totalT));
        mapTolta.put("Rev_day1a",  (rev_1dayT));
        mapTolta.put("Rev_day2a",  rev_2dayT);
        mapTolta.put("Rev_day3a",  rev_3dayT);
        mapTolta.put("Rev_day4a",  rev_4dayT);
        mapTolta.put("Rev_day5a",  rev_5dayT);
        mapTolta.put("Rev_day6a",  rev_6dayT);
        mapTolta.put("Rev_day7a",  rev_7dayT);
        mapTolta.put("Rev_day14a",  rev_14dayT);
        mapTolta.put("Rev_day20a",  rev_20dayT);
        mapTolta.put("Rev_day30a", rev_30ayT);
        dataOrigin.add(mapTolta);*/
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Rev_day")  || key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value = getNubmerFormatTwo(valueString)  ;
                    map.put(key, value);
                }
                
            }
        }
        LinkedList<Map> reusltFinshed = new LinkedList<Map>();
        for(int i = 0 ;i < dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            HashMap map2 = new HashMap();
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                String value = (String) entry.getValue();
                if(value.indexOf(".") == -1){//没有找到
                    map2.put(key, value);
                }else{
                    map2.put(key, getNumebrPointTwo(value));
                }
            }
            reusltFinshed.add(map2);
        }
        return reusltFinshed;
        
    }
    
    
    
    
    
    
    
    
    
    
    
    /**
     * sheet3 ROI回收2-累计收入
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<String> getAllDate(){
        List<String> allDate = AozOverseasReportService.instance.getAlldates();
        return allDate;
    }
    public List<Map> getTotalStatDate3(Date currentDate, boolean isCamel) throws Exception{
        List<String> allDate = AozOverseasReportService.instance.getAlldates();
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet3Rio();
        for(int i = 0;i<dataOrigin.size();i++){
            Map<String,Object> map = dataOrigin.get(i);
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                if(key.contains("Rev_day") || key.equals("total_cost")){
                    String valueString =String.valueOf(entry.getValue()) ;
                    String value =getNubmerFormatTwo(valueString) ;
                    map.put(key, value);
                }
                
            }
        }
        List<Map> result = new ArrayList<Map>();
       
        for(int i = 0;i<dataOrigin.size();i++){
            Map hashMap = new HashMap();
            int count = 0;
            Map<String,Object> map = dataOrigin.get(i);
            String install_date = (String) map.get("install_date");
            String M = (String) map.get("M");
            double total = Double.valueOf((String) map.get("total_cost"));
            String Rev_day1a = (String) map.get("Rev_day1a");
            String Rev_day2a = (String) map.get("Rev_day2a");
            String Rev_day3a = (String) map.get("Rev_day3a");
            String Rev_day5a = (String) map.get("Rev_day5a");
            String Rev_day7a = (String) map.get("Rev_day7a");
            String Rev_day14a = (String) map.get("Rev_day14a");
            String Rev_day20a = (String) map.get("Rev_day20a");
            String Rev_day30a =  (String) map.get("Rev_day30a");
            String total_cost =  (String) map.get("total_cost");
            for(Map.Entry<String, Object> entry : map.entrySet()){
                String key = entry.getKey();
                String value = (String) entry.getValue();
                if(key.contains("Rev_day")){
                    double vaueDoube = Double.valueOf(value);
                    double vaule0 = Double.valueOf(0);
                    if( vaueDoube==vaule0){
                       count = count +1;
                    
                    }
                   
                }
            }
            if(count == 0){
                result.add(map);
            }else{
                switch (count) {
                case 1:
                    hashMap.put("M",M);
                    hashMap.put("install_date",install_date);
                    hashMap.put("total_cost",total_cost);
                    hashMap.put("Rev_day1a","");
                    hashMap.put("Rev_day2a",getNubmerFormatTwo(Rev_day1a));
                    hashMap.put("Rev_day3a",getNubmerFormatTwo(Rev_day2a));
                    hashMap.put("Rev_day5a",getNubmerFormatTwo(Rev_day3a));
                    hashMap.put("Rev_day7a",getNubmerFormatTwo(Rev_day5a));
                    hashMap.put("Rev_day14a",getNubmerFormatTwo(Rev_day7a));
                    hashMap.put("Rev_day20a",getNubmerFormatTwo(Rev_day14a));
                    hashMap.put("Rev_day30a",getNubmerFormatTwo(Rev_day20a));
                    result.add(hashMap);
                    break;
                case 2:
                    hashMap.put("M",M);
                    hashMap.put("install_date",install_date);
                    hashMap.put("total_cost",total_cost);
                    hashMap.put("Rev_day1a","");
                    hashMap.put("Rev_day2a","");
                    hashMap.put("Rev_day3a",getNubmerFormatTwo(Rev_day1a));
                    hashMap.put("Rev_day5a",getNubmerFormatTwo(Rev_day2a));
                    hashMap.put("Rev_day7a",getNubmerFormatTwo(Rev_day3a));
                    hashMap.put("Rev_day14a",getNubmerFormatTwo(Rev_day5a));
                    hashMap.put("Rev_day20a",getNubmerFormatTwo(Rev_day7a));
                    hashMap.put("Rev_day30a",getNubmerFormatTwo(Rev_day14a)); 
                    result.add(hashMap);
                    break;
                case 3:
                    hashMap.put("M",M);
                    hashMap.put("install_date",install_date);
                    hashMap.put("total_cost",total_cost);
                    hashMap.put("Rev_day1a","");
                    hashMap.put("Rev_day2a","");
                    hashMap.put("Rev_day3a","");
                    hashMap.put("Rev_day5a",getNubmerFormatTwo(Rev_day1a));
                    hashMap.put("Rev_day7a",getNubmerFormatTwo(Rev_day2a));
                    hashMap.put("Rev_day14a",getNubmerFormatTwo(Rev_day3a));
                    hashMap.put("Rev_day20a",getNubmerFormatTwo(Rev_day5a));
                    hashMap.put("Rev_day30a",getNubmerFormatTwo(Rev_day7a)); 
                    result.add(hashMap);
                    break; 
                case 4:
                    hashMap.put("M",M);
                    hashMap.put("install_date",install_date);
                    hashMap.put("total_cost",total_cost);
                    hashMap.put("Rev_day1a","");
                    hashMap.put("Rev_day2a","");
                    hashMap.put("Rev_day3a","");
                    hashMap.put("Rev_day5a","");
                    hashMap.put("Rev_day7a",getNubmerFormatTwo(Rev_day1a));
                    hashMap.put("Rev_day14a",getNubmerFormatTwo(Rev_day2a));
                    hashMap.put("Rev_day20a",getNubmerFormatTwo(Rev_day3a));
                    hashMap.put("Rev_day30a",getNubmerFormatTwo(Rev_day7a));
                    break; 
                case 5:
                    hashMap.put("M",M);
                    hashMap.put("install_date",install_date);
                    hashMap.put("total_cost",total_cost);
                    hashMap.put("Rev_day1a","");
                    hashMap.put("Rev_day2a","");
                    hashMap.put("Rev_day3a","");
                    hashMap.put("Rev_day5a","");
                    hashMap.put("Rev_day7a","");
                    hashMap.put("Rev_day14a",getNubmerFormatTwo(Rev_day1a));
                    hashMap.put("Rev_day20a",getNubmerFormatTwo(Rev_day2a));
                    hashMap.put("Rev_day30a",getNubmerFormatTwo(Rev_day3a));
                    result.add(hashMap);
                    break; 
                case 6:
                    hashMap.put("M",M);
                    hashMap.put("install_date",install_date);
                    hashMap.put("total_cost",total_cost);
                    hashMap.put("Rev_day1a","");
                    hashMap.put("Rev_day2a","");
                    hashMap.put("Rev_day3a","");
                    hashMap.put("Rev_day5a","");
                    hashMap.put("Rev_day7a","");
                    hashMap.put("Rev_day14a","");
                    hashMap.put("Rev_day20a","");
                    hashMap.put("Rev_day30a",getNubmerFormatTwo(Rev_day1a));
                    break; 
                case 7:
                    hashMap.put("M",M);
                    hashMap.put("install_date",install_date);
                    hashMap.put("total_cost",total_cost);
                    hashMap.put("Rev_day1a","");
                    hashMap.put("Rev_day2a","");
                    hashMap.put("Rev_day3a","");
                    hashMap.put("Rev_day5a","");
                    hashMap.put("Rev_day7a","");
                    hashMap.put("Rev_day14a","");
                    hashMap.put("Rev_day20a","");
                    hashMap.put("Rev_day30a","");
                    result.add(hashMap);
                    break; 
                }
            }
        }
        
        
        
        
        
        
       /* for(int i = 0;i<dataOrigin.size();i++){
            int count =0;
            boolean flag =false;
            Map hashMap = new HashMap();
            Map<String,Object> map = dataOrigin.get(i);
            String intall_date = (String) map.get("install_date");
            for(int j = 0;j<8;j++){
                String rerev_day =  "Rev_day" + j;
                //String inStall_dateIn = allDate.get(j);
                if(!hashMap.containsKey("M")){
                    hashMap.put("M",(String) map.get("M") );
                    hashMap.put("install_date", (String) map.get("install_date"));
                    hashMap.put("cost", (String) map.get("total_cost"));
                }
                if(flag = false){
                    for(Map.Entry<String, Object> entry : map.entrySet()){
                        String key = entry.getKey();
                        String value = (String) entry.getValue();
                        if(key.contains("Rev_day")){
                            double vaueDoube = Double.valueOf(value);
                            double vaule0 = Double.valueOf(0);
                            if( vaueDoube==vaule0){
                                count = count +1;
                               flag = true;
                            }
                           
                        }
                        
                    }
                }
                
                for(Map.Entry<String, Object> entry : map.entrySet()){
                    String key = entry.getKey();
                    String value = (String) entry.getValue();
                    if(key.contains("Rev_day")){
                        if(key.equals(rerev_day)){//allDate.get(j)
                            if(j<count){
                                hashMap.put("ROI("+ j+")", " ");
                            }else{
                                hashMap.put("ROI("+ j+")", getNumberPrecent(value));
                            }
                          
                        }
                    }
                   
                }
                
                
            }
            result.add(hashMap);
        }*/
        return result;
        
    }
    public List<String> getSheet4Dates(Date currentDate, boolean isCamel){
        List<String> sheet4date = AozOverseasReportService.instance.getSheet4getDates();
        return sheet4date;
    }
    /**
     * sheet4 每日梯度-（用分国家分渠道安装的数做出来）
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getTotalStatDate4(Date currentDate, boolean isCamel) throws Exception{
        
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet4ChannelCountryInstalls();
        List<Map> dataOriginCountryTotal = AozOverseasReportService.instance.getSheet4ChannelCountryInstallsTotalCountry();
        List<Map> dataOriginCountryTotalFinshed = AozOverseasReportService.instance.getSheet4ChannelCountryInstallsTotalFinsh();
        List<String> sheet4date = AozOverseasReportService.instance.getSheet4getDates();
        List<Map> dataOriginTotal = AozOverseasReportService.instance.getSheet4ChannelCountryInstallsTotal();
      
        List<Map> result = new ArrayList<Map>();
        List<Map> resultTotal = new ArrayList<Map>();
        int installsTotal = 0; 
        for(int i = 0; i < dataOrigin.size(); i++){
            Map dauMap = new HashMap(); 
            Map map = dataOrigin.get(i);
            String platform = (String) map.get("platform");
            String media_source = (String) map.get("media_source");
            String country = (String) map.get("country");
            String installs = (String) map.get("installs");
            String install_date = (String)map.get("install_date");
            for(int j = 0;j < dataOrigin.size();j++){
                Map map2 = dataOrigin.get(j);
                String platformIn = (String) map2.get("platform");
                String media_sourceIn = (String) map2.get("media_source");
                String countryIn = (String) map2.get("country");
                String installsIn = (String) map2.get("installs");
                String install_dateIn = (String)map2.get("install_date");
                if(country.equals(countryIn) && media_source.equals(media_sourceIn) && platform.equals(platformIn)){
                    if(dauMap.containsKey("country")){
                        dauMap.put("installs_"+ install_dateIn, installsIn); 
                    }else{
                        dauMap.put("country", country);
                        dauMap.put("media_source", media_source);
                        dauMap.put("platform", platform); 
                        dauMap.put("installs_"+ install_dateIn, installsIn); 
                    }
                }
            }
            result.add(dauMap);
        }
        
        for(int i = 0; i < dataOriginCountryTotal.size(); i++){
            Map dauMap = new HashMap(); 
            Map map = dataOriginCountryTotal.get(i);
            String country = (String) map.get("country");
            String installs = (String) map.get("installs");
            String install_date = (String)map.get("install_date");
            for(int j = 0;j < dataOriginCountryTotal.size();j++){
                Map map2 = dataOriginCountryTotal.get(j);
                String countryIn = (String) map2.get("country");
                String installsIn = (String) map2.get("installs");
                String install_dateIn = (String)map2.get("install_date");
                if(country.equals(countryIn)){
                    if(dauMap.containsKey("country")){
                        dauMap.put("installs_"+ install_dateIn, installsIn); 
                    }else{
                        dauMap.put("country", country+"汇总");
                        dauMap.put("media_source", "/");
                        dauMap.put("platform", "/"); 
                        dauMap.put("installs_"+ install_dateIn, installsIn); 
                    }
                }
            }
            resultTotal.add(dauMap);
        }
        
        
        
        List<Map> temp = new LinkedList<Map>();
        List<Map> tempTotal = new LinkedList<Map>();
        List<Map> resultData = new LinkedList<Map>();
        List<Map> resultDataTemp = new LinkedList<Map>();
        for(int i=0;i<result.size();i++){
            if(!temp.contains(result.get(i))){  
                temp.add(result.get(i));  
            }    
        }
        for(int i=0;i<resultTotal.size();i++){
            if(!tempTotal.contains(resultTotal.get(i))){  
                tempTotal.add(resultTotal.get(i));  
            }    
        }
        for(int i = 0;i < tempTotal.size();i++){
            Map map = tempTotal.get(i);
            String country = (String) map.get("country");
            for(int j = 0;j<dataOriginCountryTotalFinshed.size();j++){
                Map map2  = dataOriginCountryTotalFinshed.get(j);
                
                String countryInString = (String) map2.get("country") ;
                String installTotal = (String) map2.get("installs");
                if (country.contains(countryInString)) {
                    map.put("installs_total", installTotal);
                }
            }
        }
        
        for(int i =0;i<temp.size();i++){
            Map<String,Object> map = temp.get(i);
            for(int j=0;j < sheet4date.size();j ++){
                String sheet4 = sheet4date.get(j);
                int count =0;
                for(Map.Entry<String, Object> entry : map.entrySet()){
                    String key = entry.getKey();
                    if(key.contains("installs_2")){
                        if(key.contains(sheet4)){
                            count ++;
                        }
                    }
                    
                   
                } 
                if(count == 0){
                    map.put("installs_" + sheet4, "");
                }
            }
        }
       
        int count = 0;
        boolean flag = true;
        for(int i=0;i<tempTotal.size();i++){
            Map map = tempTotal.get(i);
            String country  = (String) map.get("country");
            String totalFlag = "";
            if(resultData.size() != 0){
                Map totalFlagMap = resultData.get(resultData.size() - 1);
                totalFlag = (String) totalFlagMap.get("country");
                flag =true;
            }
            for(int j = 0; j<temp.size();j++){
                Map map2 = temp.get(j);
                String countryIn = (String)map2.get("country");
                if(country.contains(countryIn)){
                    if(!resultData.contains(map2)){
                        resultData.add(map2); 
                    }
                   
                }else {
                    if(!resultData.contains(map) && !resultData.contains(map2)){
                        resultData.add(map);
                        break;
                    }
                   
                }
            }
        }
        resultData.add(tempTotal.get(tempTotal.size()-1));
        /**
         * 增加每天总和
         */
        for(int i = 0;i <temp.size();i++){
            Map map = temp.get(i);
            String platform = (String) map.get("platform");
            String media_source = (String) map.get("media_source");
            String country = (String) map.get("country");
            for(int j =0;j<dataOriginTotal.size();j++){
                Map map2 = dataOriginTotal.get(j);
                String platformIn = (String) map2.get("platform");
                String media_sourceIn = (String) map2.get("media_source");
                String countryIn = (String) map2.get("country");
                String total = (String)map2.get("totalDaySInstalls");
                if(country.equals(countryIn) && media_source.equals(media_sourceIn) && platform.equals(platformIn)){
                    map.put("installs_total", total);
                }
            }
        }
        LinkedList<Map> resultSort = new LinkedList<Map>();
        for(int i = 0;i < dataOriginCountryTotalFinshed.size();i++){
            Map map = dataOriginCountryTotalFinshed.get(i);
            String country = (String) map.get("country");
            for(int j = 0; j < resultData.size(); j++){
                Map map2 = resultData.get(j);
                String country2 = (String) map2.get("country");
                if(country2.contains(country)){
                    resultSort.add(map2);
                }
                
            }
        }
        //resultData
        return resultSort;
    }
    public List<String> getTotalStatDate5Dates(){
        List<String> dataOrigin = AozOverseasReportService.instance.getSheet5dataOriginResultDates();
        return dataOrigin;
    }
    public List<Map> getTotalStatDate5(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOrigin = AozOverseasReportService.instance.getSheet5dataOriginResult();
        List<Map> dataOriginTotal = AozOverseasReportService.instance.getSheet5dataOriginTotal();
        List<Map> result = new ArrayList<Map>();
        for(int i = 0;i<dataOrigin.size();i++){
            Map dauMap = new HashMap();
            Map dauMapAnroid = new HashMap();
            Map dauMapIos = new HashMap();
            Map map = dataOrigin.get(i);
            String install_date = (String) map.get("install_date");
            String platForm = (String) map.get("platform");
            String country_tier =(String) map.get("country_tier");
            //梯度分类的安装数量
            for(int j = 0;j<dataOrigin.size();j++){
                Map map2 = dataOrigin.get(j);
                String install_dateIn = (String) map2.get("install_date");
                String platFormIn = (String) map2.get("platform");
                String country_tierIn =(String) map2.get("country_tier");
                //梯度分类的安装数量
                String country_tierTotalInstanceIn =(String) map2.get("totalInstalls_a");
                //具体安卓或者ios的安装数量
                String country_tierPlatFormInstanceIn = (String) map2.get("totalInstalls_b");
                //梯度分类的百分比
                String installsOFPIn = (String) map2.get("installsOFP");
                //具体安卓或者ios的安装数量百分比
                String installsOfPlatformIn = (String) map2.get("installsOfPlatform");
                if(country_tier.equals(country_tierIn)){
                    dauMap.put("server", "海外服");
                    dauMap.put("country_tier", country_tier);
                    dauMap.put("instance_"+install_dateIn, country_tierTotalInstanceIn);
                    dauMap.put("instancePre_"+install_dateIn,getNumberPrecent(installsOFPIn));
                    if(platFormIn.toLowerCase().contains("android")){
                        dauMapAnroid.put("server", "海外服");
                        dauMapAnroid.put("country_tier", platFormIn);
                        dauMapAnroid.put("instance_"+install_dateIn, country_tierPlatFormInstanceIn);
                        dauMapAnroid.put("instancePre_"+install_dateIn, getNumberPrecent(installsOfPlatformIn));
                    }else if(platFormIn.toLowerCase().contains("ios")){
                        dauMapIos.put("server", "海外服");
                        dauMapIos.put("country_tier", platFormIn);
                        dauMapIos.put("instance_"+install_dateIn, country_tierPlatFormInstanceIn);
                        dauMapIos.put("instancePre_"+install_dateIn, getNumberPrecent(installsOfPlatformIn));
                    }
                }
              
            }
            
            result.add(dauMap);
            result.add(dauMapAnroid);
            result.add(dauMapIos);
        }
        List<Map> temp = new LinkedList<Map>();
        for(int i=0;i<result.size();i++){
            if(!temp.contains(result.get(i))){  
                temp.add(result.get(i));  
            }    
        }
        HashMap mapTotal = new HashMap();
        for(int i =0;i < dataOriginTotal.size();i++){
            Map map = dataOriginTotal.get(i);
            String install_date = (String) map.get("install_date");
            String totalInstance = (String) map.get("totalInstalls");
            mapTotal.put("server", "汇总");
            mapTotal.put("country_tier", "/");
            mapTotal.put("instance_"+install_date, totalInstance);
            mapTotal.put("instancePre_"+install_date, "100%");
            
        }
        temp.add(mapTotal);
        
        return temp;
        
    }
    
    
    public List<Map> getTotalStatDate5_1(Date currentDate, boolean isCamel) throws Exception{
        List<Map> dataOriginTier = AozOverseasReportService.instance.getSheet5__1Tier();
        List<Map> dataOriginPlatForm = AozOverseasReportService.instance.getSheet5__1PlatForm();
        List<Map> dataOriginDay = AozOverseasReportService.instance.getSheet5__1Day();
        List<Map> result = new ArrayList<Map>();
        int count =0;
        int countplat=0;
        for(int i = 0;i<dataOriginTier.size();i++){
            Map dauMap = new HashMap();
            Map dauMapAnroid = new HashMap();
            Map dauMapIos = new HashMap();
            Map map = dataOriginTier.get(i);
            String country_tier = (String) map.get("country_tier");
            String intall_date = (String) map.get("install_date");
            String lv5Pre = (String) map.get("lv5Pre");
            for(int j = count;j<dataOriginTier.size();j++){
                Map map3 = dataOriginTier.get(j);
                String country_tierIn = (String) map3.get("country_tier");
                String intall_dateIn = (String) map3.get("install_date");
                String lv5PreIN = (String) map3.get("lv5Pre");
                if(country_tier.equals(country_tierIn)){
                    dauMap.put("server", "海外服");
                    dauMap.put("country_tier", country_tier);
                    dauMap.put("lv5pre_"+intall_dateIn, getNumberPrecent(lv5PreIN));
                    //break;
                }
            }
            for(int j =countplat;j<dataOriginPlatForm.size();j++){
                Map map2 = dataOriginPlatForm.get(j);
                String country_tierdoubleIn = (String) map2.get("country_tier");
                String intall_dateIn = (String) map2.get("install_date");
                String platForm = (String) map2.get("platform");
                String lv5PreIn = (String) map2.get("lv5Pre");
                if(country_tier.equals(country_tierdoubleIn)){
                    if(platForm.toLowerCase().contains("android")){
                        dauMapAnroid.put("server", "海外服");
                        dauMapAnroid.put("country_tier", platForm);
                        dauMapAnroid.put("lv5pre_"+intall_dateIn, getNumberPrecent(lv5PreIn));
                    }else if(platForm.toLowerCase().contains("ios")){
                        dauMapIos.put("server", "海外服");
                        dauMapIos.put("country_tier", platForm);
                        dauMapIos.put("lv5pre_"+intall_dateIn, getNumberPrecent(lv5PreIn));
                       // break;
                    }
                }
            }
            result.add(dauMap);
            result.add(dauMapAnroid);
            result.add(dauMapIos);
        }
        List<Map> temp = new LinkedList<Map>();
        for(int i=0;i<result.size();i++){
            if(!temp.contains(result.get(i))){  
                temp.add(result.get(i));  
            }    
        }
       
        Map<String,Object> map = temp.get(0);
        HashMap totalHashMap = new HashMap();
        for(Map.Entry<String, Object> entry : map.entrySet()){
            String key = entry.getKey();
            for(int i = 0;i<dataOriginDay.size();i++){
                Map map2 = dataOriginDay.get(i);
                String installString = (String) map2.get("install_date");
                String lv5Pre = (String) map2.get("lv5Pre");
                if(key.contains(installString)){
                    totalHashMap.put(key, getNumberPrecent(lv5Pre));
                }
            }
        }
        totalHashMap.put("server", "总共");
        totalHashMap.put("country_tier", "/");
        temp.add(totalHashMap);
        
        return temp;
        
    }
    
    
    public List<Map> getTotalStatDateMonth(Date currentDate, boolean isCamel) throws Exception{
        List<Map> data = AozOverseasReportService.instance.getWaoSeasMonthG();
        List<Map> dataTotal = AozOverseasReportService.instance.getWaoSeasMonthTotal();
        List<Map> dataPlatFormToatl = AozOverseasReportService.instance.getWaoSeasMonthPlatformTotal();
        List<Map> dataSort = AozOverseasReportService.instance.getWaoSeasMonthSort();
        List<Map> result = new ArrayList<Map>();
        for(int i = 0;i<dataTotal.size();i++){
            Map map1 = dataTotal.get(i);
            String media_source = (String) map1.get("media_source");
            result.add(map1);
            for(int j = 0;j<=dataPlatFormToatl.size();j++){
                Map map2 = dataPlatFormToatl.get(0);
                String media_source2 = (String) map2.get("media_source1");
                String platForm = (String)map2.get("platform");     
                if(media_source2.equals(media_source)){
                    if(!result.contains(map2)){
                        result.add(map2); 
                        dataPlatFormToatl.remove(map2);
                    }    
                }
               for(int k = 0;k < data.size();k++){
                   Map map3 = data.get(k);
                   String media_source3 = (String) map3.get("media_source1");
                   String platForm2 = (String)map3.get("platform");
                   if(media_source3.equals(media_source) && platForm.equals(platForm2)){
                       if(!result.contains(map3)){
                          // k=0;
                           result.add(map3);
                        //   data.remove(map3);
                           
                       } 
                   }
               }
            }
        }
        List<Map> resultFinshList = new LinkedList<Map>();
        for(int i = 0; i < result.size();i++){
            Map mapResult = new HashMap();
            Map map = result.get(i);
            int size = map.size();
            String utc_insta = "";
            String flag = "";
            if(size == 2){
                resultFinshList.add(map);
            }else if(size == 4){
                resultFinshList.add(map);
            }else{
                utc_insta = (String) map.get("utc8_install_ym");
                flag = utc_insta.substring(4,6);
                mapResult.put("platform",  map.get("platform"));
                mapResult.put("media_source1",  map.get("media_source1"));
                mapResult.put("utc8_install_ym",  map.get("utc8_install_ym"));
                mapResult.put("media_source",  map.get("media_source"));
                mapResult.put("cost",  map.get("cost"));
                switch (Integer.valueOf(flag)) {
                case 1:
                    resultFinshList.add(map);
                    break;
                case 2:
                    mapResult.put("m1Pre", map.get("m0Pre"));
                    mapResult.put("m2Pre", map.get("m1Pre"));
                    mapResult.put("m3Pre", map.get("m2Pre"));
                    mapResult.put("m4Pre", map.get("m3Pre"));
                    mapResult.put("m5Pre", map.get("m4Pre"));
                    mapResult.put("m6Pre", map.get("m5Pre"));
                    mapResult.put("m7Pre", map.get("m6Pre"));
                    mapResult.put("m8Pre", map.get("m7Pre"));
                    mapResult.put("m9Pre", map.get("m8Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 3:
                    mapResult.put("m2Pre", map.get("m0Pre"));
                    mapResult.put("m3Pre", map.get("m1Pre"));
                    mapResult.put("m4Pre", map.get("m2Pre"));
                    mapResult.put("m5Pre", map.get("m3Pre"));
                    mapResult.put("m6Pre", map.get("m4Pre"));
                    mapResult.put("m7Pre", map.get("m5Pre"));
                    mapResult.put("m8Pre", map.get("m6Pre"));
                    mapResult.put("m9Pre", map.get("m7Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 4:
                    mapResult.put("m3Pre", map.get("m0Pre"));
                    mapResult.put("m4Pre", map.get("m1Pre"));
                    mapResult.put("m5Pre", map.get("m2Pre"));
                    mapResult.put("m6Pre", map.get("m3Pre"));
                    mapResult.put("m7Pre", map.get("m4Pre"));
                    mapResult.put("m8Pre", map.get("m5Pre"));
                    mapResult.put("m9Pre", map.get("m6Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 5:
                    mapResult.put("m4Pre", map.get("m0Pre"));
                    mapResult.put("m5Pre", map.get("m1Pre"));
                    mapResult.put("m6Pre", map.get("m2Pre"));
                    mapResult.put("m7Pre", map.get("m3Pre"));
                    mapResult.put("m8Pre", map.get("m4Pre"));
                    mapResult.put("m9Pre", map.get("m5Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 6:
                    mapResult.put("m5Pre", map.get("m0Pre"));
                    mapResult.put("m6Pre", map.get("m1Pre"));
                    mapResult.put("m7Pre", map.get("m2Pre"));
                    mapResult.put("m8Pre", map.get("m3Pre"));
                    mapResult.put("m9Pre", map.get("m4Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 7:
                    mapResult.put("m6Pre", map.get("m0Pre"));
                    mapResult.put("m7Pre", map.get("m1Pre"));
                    mapResult.put("m8Pre", map.get("m2Pre"));
                    mapResult.put("m9Pre", map.get("m3Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 8:
                    mapResult.put("m7Pre", map.get("m0Pre"));
                    mapResult.put("m8Pre", map.get("m1Pre"));
                    mapResult.put("m9Pre", map.get("m2Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 9:
                    mapResult.put("m8Pre", map.get("m0Pre"));
                    mapResult.put("m9Pre", map.get("m1Pre"));
                    resultFinshList.add(mapResult);
                    break;
                default:
                    mapResult.put("m9Pre", map.get("m0Pre"));
                    resultFinshList.add(mapResult);
                    break;
                }
            }
            
        }
        
        
        return resultFinshList;
    }
    
    
    
    public List<Map> getTotalStatDateMonthSheet2(Date currentDate, boolean isCamel) throws Exception{
        List<Map> data = AozOverseasReportService.instance.getWaoSeasMonthG();
        List<Map> dataTotal = AozOverseasReportService.instance.getWaoSeasMonthGSHEET2();
        List<Map> dataPlatFormToatl = AozOverseasReportService.instance.getWaoSeasMonthGPSHEET2();
        List<Map> result = new ArrayList<Map>();
        for(int i = 0;i<dataTotal.size();i++){
            Map map1 = dataTotal.get(i);
            String media_source = (String) map1.get("media_source");
            result.add(map1);
            for(int j = 0;j<=dataPlatFormToatl.size();j++){
                Map map2 = dataPlatFormToatl.get(0);
                String media_source2 = (String) map2.get("media_source1");
                String platForm = (String)map2.get("platform");     
                if(media_source2.equals(media_source)){
                    if(!result.contains(map2)){
                        result.add(map2); 
                        dataPlatFormToatl.remove(map2);
                    }    
                }
               for(int k = 0;k < data.size();k++){
                   Map map3 = data.get(k);
                   String media_source3 = (String) map3.get("media_source1");
                   String platForm2 = (String)map3.get("platform");
                   if(media_source3.equals(media_source) && platForm.equals(platForm2)){
                       if(!result.contains(map3)){
                           result.add(map3);
                       } 
                   }
               }
            }
        }
        
        List<Map> resultFinshList = new LinkedList<Map>();
        for(int i = 0; i < result.size();i++){
            Map mapResult = new HashMap();
            Map map = result.get(i);
            int size = map.size();
            String utc_insta = "";
            String flag = "";
            if(size == 13){
                resultFinshList.add(map);
            }else if(size == 15){
                resultFinshList.add(map);
            }else{
                utc_insta = (String) map.get("utc8_install_ym");
                flag = utc_insta.substring(4,6);
                mapResult.put("platform",  map.get("platform"));
                mapResult.put("media_source1",  map.get("media_source1"));
                mapResult.put("utc8_install_ym",  map.get("utc8_install_ym"));
                mapResult.put("media_source",  map.get("media_source"));
                mapResult.put("cost",  map.get("cost"));
                switch (Integer.valueOf(flag)) {
                case 1:
                    resultFinshList.add(map);
                    break;
                case 2:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    mapResult.put("m2Pre", map.get("m2Pre"));
                    mapResult.put("m3Pre", map.get("m3Pre"));
                    mapResult.put("m4Pre", map.get("m4Pre"));
                    mapResult.put("m5Pre", map.get("m5Pre"));
                    mapResult.put("m6Pre", map.get("m6Pre"));
                    mapResult.put("m7Pre", map.get("m7Pre"));
                    mapResult.put("m8Pre", map.get("m8Pre"));
                    mapResult.put("m9Pre", map.get("m9Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 3:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    mapResult.put("m2Pre", map.get("m2Pre"));
                    mapResult.put("m3Pre", map.get("m3Pre"));
                    mapResult.put("m4Pre", map.get("m4Pre"));
                    mapResult.put("m5Pre", map.get("m5Pre"));
                    mapResult.put("m6Pre", map.get("m6Pre"));
                    mapResult.put("m7Pre", map.get("m7Pre"));
                    mapResult.put("m8Pre", map.get("m8Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 4:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    mapResult.put("m2Pre", map.get("m2Pre"));
                    mapResult.put("m3Pre", map.get("m3Pre"));
                    mapResult.put("m4Pre", map.get("m4Pre"));
                    mapResult.put("m5Pre", map.get("m5Pre"));
                    mapResult.put("m6Pre", map.get("m6Pre"));
                    mapResult.put("m7Pre", map.get("m7Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 5:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    mapResult.put("m2Pre", map.get("m2Pre"));
                    mapResult.put("m3Pre", map.get("m3Pre"));
                    mapResult.put("m4Pre", map.get("m4Pre"));
                    mapResult.put("m5Pre", map.get("m5Pre"));
                    mapResult.put("m6Pre", map.get("m6Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 6:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    mapResult.put("m2Pre", map.get("m2Pre"));
                    mapResult.put("m3Pre", map.get("m3Pre"));
                    mapResult.put("m4Pre", map.get("m4Pre"));
                    mapResult.put("m5Pre", map.get("m5Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 7:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    mapResult.put("m2Pre", map.get("m2Pre"));
                    mapResult.put("m3Pre", map.get("m3Pre"));
                    mapResult.put("m4Pre", map.get("m4Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 8:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    mapResult.put("m2Pre", map.get("m2Pre"));
                    mapResult.put("m3Pre", map.get("m3Pre"));
                    resultFinshList.add(mapResult);
                    break;
                case 9:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    mapResult.put("m2Pre", map.get("m2Pre"));
                    resultFinshList.add(mapResult);
                    break;
                default:
                    mapResult.put("m0Pre", map.get("m0Pre"));
                    mapResult.put("m1Pre", map.get("m1Pre"));
                    resultFinshList.add(mapResult);
                    break;
                }
            }
            
        }
        
        
        return resultFinshList;
    }
    /**
     * 小数变成百分数，并保留2位小数
     * @param map
     * @param parentKey
     * @param key
     * @param value
     */
    private String getNumberPrecent(String obj) {
        if ((obj != null) && (obj !="") &&(obj != "")) {
            BigDecimal bigdec = new BigDecimal(obj).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
            String string = String.valueOf(bigdec);
            return string + "%";
        } 
        return null;
       
    }
    /**
     * 保留三位小数
     */
    public String getNubmerFormatTwo(String Object){
        if(Object == null || Object ==""){
            return null;
        }
        double d = Double.valueOf(Object);
        double reulst = (double)Math.round(d*10000)/10000;
        String resultString = String.valueOf(reulst);
        return resultString;
        
    }
    /**
     * 保留三位小数
     */
    public Double getNumebrPointThree(String Object){
        if(Object == null || Object ==""){
            return Double.valueOf(Object);
        }
        double f = Double.valueOf(Object);
        BigDecimal bg = new BigDecimal(f);
        double f1 = bg.setScale(3, BigDecimal.ROUND_HALF_UP).doubleValue();
        return f1;
    }
    
    public Double getNumebrPointTwo(String Object){
        if(Object == null || Object ==""){
            return Double.valueOf(Object);
        }
        double f = Double.valueOf(Object);
        BigDecimal bg = new BigDecimal(f);
        double f1 = bg.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
        return f1;
    }
    /**
     * 判断两个map是否是同一个map
     * @param map
     * @param map2
     * @return
     */
    public boolean isBooleanSameMap(Map map,Map map2){
        return false;
        
    }
    //"近3日花费（细分渠道）:
    public List<Map> getTotalStatDate_new(Date currentDate, boolean isCamel) throws Exception{
        Map detail = CustomQueryService.instance.query(10413,"", new HashMap(),false);
        Map total_day = CustomQueryService.instance.query(10415,"", new HashMap(),false);
        Map total_meidia = CustomQueryService.instance.query(10416,"", new HashMap(),false);
        List<Map> mapdetailList = (List<Map>) ReportCommon.getMapformat(detail);
        List<Map> mapdetailTotalList = (List<Map>) ReportCommon.getMapformat(total_day);
        List<Map> mapdetailTotalMeidiaList = (List<Map>) ReportCommon.getMapformat(total_meidia);
        System.out.println(mapdetailList);
        List<String> dateList = ReportCommon.dateCurrent(3);
        List<Map> result = new ArrayList<Map>();
        for(String date:dateList){
            for(Map map : mapdetailTotalList){
                String dateString = (String) map.get("install_date");
                if(StringUtils.equals(date, dateString)){
                    if(!result.contains(map)){
                        map.put("install_date1", dateString);
                        result.add(map);  
                    }
                    for(Map map1 : mapdetailTotalMeidiaList){
                        String dateString1 = (String) map1.get("install_date");
                        String media_source1 = (String) map1.get("media_source");
                        if(StringUtils.equals(dateString, dateString1) && StringUtils.equals(date, dateString1) ){
                            if(!result.contains(map1)){
                                map1.put("install_date1", media_source1);
                                result.add(map1);
                            }
                            for(Map map2 : mapdetailList){
                                String media_source2 = (String) map2.get("media_source");
                                String dateString2 = (String) map2.get("install_date");
                                if(StringUtils.equals(media_source2, media_source1)&& StringUtils.equals(dateString, dateString2)){
                                    map2.put("install_date1", (String) map2.get("platform"));
                                    result.add(map2);
                                }
                            }
                            
                        }
                    }
                }
            }
        }
        System.out.println(result.toString());
        return result;
    } 
    
    public List<Map> getTotalStatDate_1_new(Date currentDate, boolean isCamel) throws Exception{
        Map detail_platform = CustomQueryService.instance.query(10414,"", new HashMap(),false);
        Map total_day = CustomQueryService.instance.query(10415,"", new HashMap(),false);
        List<Map> mapdetailList = (List<Map>) ReportCommon.getMapformat(detail_platform);
        List<Map> mapdetailTotalList = (List<Map>) ReportCommon.getMapformat(total_day);
        List<Map> result = new ArrayList<Map>();
        for(Map map : mapdetailTotalList){
            String dateString = (String) map.get("install_date");
            if(!result.contains(map)){
                map.put("install_date1", dateString);
                result.add(map);  
            }
            for(Map map1 : mapdetailList){
                String dateString1 = (String) map1.get("install_date");
                String platform = (String) map1.get("platform");
                if(StringUtils.equals(dateString, dateString1) ){
                    if(!result.contains(map1)){
                        map1.put("install_date1", platform);
                        result.add(map1);
                    }
                }
            }
        }
        System.out.println(result);
        return result;
    }
    
    
    public List<Map> getTotalStatDateFace_new(Date currentDate, boolean isCamel) throws Exception{
        Map total_day = CustomQueryService.instance.query(10419,"", new HashMap(),false);
        Map total_agency = CustomQueryService.instance.query(10420,"", new HashMap(),false);
        Map detail = CustomQueryService.instance.query(10412,"", new HashMap(),false);
        List<Map> totalDayList = (List<Map>) ReportCommon.getMapformat(total_day);
        List<Map> totalAgencyList = (List<Map>) ReportCommon.getMapformat(total_agency);
        List<Map> detailList = (List<Map>) ReportCommon.getMapformat(detail);
        List<Map> result = new ArrayList<Map>();
        for(Map map : totalDayList){
            String dateString = (String) map.get("install_date");
            if(!result.contains(map)){
                map.put("install_date1", dateString);
                result.add(map);  
            }
            for(Map map1 : totalAgencyList){
                String dateString1 = (String) map1.get("install_date");
                String agency1 = (String) map1.get("agency");
                if(StringUtils.equals(dateString, dateString1) ){
                    if(!result.contains(map1)){
                        map1.put("install_date1", agency1);
                        result.add(map1);
                    }
                    for(Map map2 : detailList){
                        String install_date2 = (String) map2.get("install_date");
                        String agency2 = (String) map2.get("agency");
                        if(StringUtils.equals(agency1, agency2)&& StringUtils.equals(install_date2, dateString)){
                            if(!result.contains(map2)){
                                map2.put("install_date1", (String) map2.get("platform"));
                                result.add(map2);
                            }
                        }
                    }
                }
               
                
            }
        }
        return result;
        
    }
    public void createReport(Date currentDate) throws Exception {
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();

        Map pageData = new HashMap();
        
        List<Map> ltvTable1_new = this.getTotalStatDate_new(currentDate, true);//
        pageData.put("LTVTable1", ltvTable1_new);
        LoggerService.debug("近3日花费（细分渠道）:数据完成");
        
        List<Map> ltvTableface_new = this.getTotalStatDateFace_new(currentDate, true);
        pageData.put("ltvTableface", ltvTableface_new);
        LoggerService.debug("近3日花费（faceBook）:数据完成");
        
        List<Map> ltvTable1_1_new = this.getTotalStatDate_1_new(currentDate, true);//加一列
        pageData.put("LTVTable1_1", ltvTable1_1_new);
        LoggerService.debug("近7日花费:数据完成");
        
        /*List<Map> ltvTable1 = this.getTotalStatDate(currentDate, true);//
        pageData.put("LTVTable1", ltvTable1);
        LoggerService.debug("近3日花费（细分渠道）:数据完成");
        
        
        List<Map> ltvTable1_1 = this.getTotalStatDate_1(currentDate, true);//加一列
        pageData.put("LTVTable1_1", ltvTable1_1);
        LoggerService.debug("近7日花费:数据完成");

        List<Map> ltvTableface = this.getTotalStatDateFace(currentDate, true);
        pageData.put("ltvTableface", ltvTableface);
        LoggerService.debug("近3日花费（faceBook）:数据完成");*/
        
        List<Map> ltvTable2 = this.getTotalStatDate1(currentDate, true);
        pageData.put("LTVTable2", ltvTable2);
        LoggerService.debug("近30日整体roi:数据完成");
        List<Map> ltvTable2_Android = this.getTotalStatDate1_Android(currentDate, true);
        pageData.put("LTVTable2_Android", ltvTable2_Android);
        LoggerService.debug("近30日整体roi(Android):数据完成");
        List<Map> ltvTable2_ios = this.getTotalStatDate1_ios(currentDate, true);
        pageData.put("LTVTable2_ios", ltvTable2_ios);
        LoggerService.debug("近30日整体roi(ios):数据完成");
        
        
        List<Map> ltvTable2_bigger = this.getTotalStatDate1_CostbigerZero(currentDate, true); 
        pageData.put("ltvTable2_bigger", ltvTable2_bigger);
        LoggerService.debug("近30日买量roi:数据完成");
        List<Map> ltvTable2_bigger_Android = this.getTotalStatDate1_CostbigerZero_Android(currentDate, true); 
        pageData.put("ltvTable2_bigger_Android", ltvTable2_bigger_Android);
        LoggerService.debug("近30日买量roi:数据完成(Android)");
        List<Map> ltvTable2_bigger_ios = this.getTotalStatDate1_CostbigerZero_ios(currentDate, true); 
        pageData.put("ltvTable2_bigger_ios", ltvTable2_bigger_ios);
        LoggerService.debug("近30日买量roi:数据完成(ios)");
        
        
        List<Map> ltvTable2_1 = this.getTotalStatDate1_1(currentDate, true);
        pageData.put("LTVTable2_1", ltvTable2_1);
        LoggerService.debug("近30日整体LTV:数据完成");
        List<Map> ltvTable2_1_Android = this.getTotalStatDate1_1_Android(currentDate, true);
        pageData.put("LTVTable2_1_Android", ltvTable2_1_Android);
        LoggerService.debug("近30日整体LTV:数据完成(Android)");
        List<Map> ltvTable2_1_ios = this.getTotalStatDate1_1_ios(currentDate, true);
        pageData.put("LTVTable2_1_ios", ltvTable2_1_ios);
        LoggerService.debug("近30日整体LTV:数据完成(ios)");
        List<String> date = this.getAllDate();
        pageData.put("date",date);
        List<Map> ltvTable2_1__filtterMed = this.getTotalStatDate1_1_filtterMed(currentDate, true);
        pageData.put("LTVTable2_1_filtterMed", ltvTable2_1__filtterMed);
        LoggerService.debug("近30日买量ltv:数据完成");
        List<Map> ltvTable2_1_filtterMed_Android = this.getTotalStatDate1_1_filtterMed_Android(currentDate, true);
        pageData.put("LTVTable2_1_filtterMed_Android", ltvTable2_1_filtterMed_Android);
        LoggerService.debug("近30日买量ltv:数据完成(Android)");
        List<Map> ltvTable2_1_filtterMed_ios = this.getTotalStatDate1_1_filtterMed_ios(currentDate, true);
        pageData.put("LTVTable2_1_filtterMed_ios", ltvTable2_1_filtterMed_ios);
        LoggerService.debug("近30日买量ltv:数据完成(ios)");
        
        
        List<Map> ltvTable4 = this.getTotalStatDate4(currentDate, true);
        pageData.put("LTVTable4", ltvTable4);
        LoggerService.debug("近7日前五个国家明细:数据完成");
        List<String> ltvTable4Date = this.getSheet4Dates(currentDate, true);
        pageData.put("ltvTable4Date", ltvTable4Date);
       
        
        
        List<Map> ltvTable5 = this.getTotalStatDate5(currentDate, true);
        pageData.put("LTVTable5", ltvTable5);
        LoggerService.debug("近7日海外服梯度安装率:数据完成");
        List<String> ltvTable5Dates = this.getTotalStatDate5Dates();
        pageData.put("ltvTable5Dates", ltvTable5Dates);
        List<Map> ltvTable5_1 = this.getTotalStatDate5_1(currentDate, true);
        pageData.put("LTVTable5_1", ltvTable5_1);
        LoggerService.debug("近7日海外服梯度安装率:数据完成");
        LoggerService.debug("全部数据准备完成");
        
        String html = templateWrapper.transform("aozOverseasReport.html", pageData);
        LoggerService.debug("网页渲染完成");
        String htm2 = htmlColor(html);
        System.out.println(""+htm2);
        if (html == null) {
            throw new Exception("report stat error,trans html is null");

        }
        LoggerService.debug("开始发送邮件");
        String userName = Constants.getOverSeaRec(); 
      //  String userName = "chenying@camel4u.com;shaxue@camel4u.com;wangjianhua@camel4u.com;yangjing@camel4u.com";
       
        
       // sentHttpemail("zhanglong@camel4u.com;wangshiyuan@camel4u.com",htm2);
        // sentHttpemail("zhanglong@camel4u.com",htm2);
       // sentHttpemail("zhanglong@camel4u.com",htm2);
        sentHttpemail(userName,htm2);
        LoggerService.debug("chenying,sunyang,shaxue,wangjianhua:邮件发送完毕");
        LoggerService.debug("邮件发送完毕");
    }

    public String htmlColor(String html) throws Exception{
        Document doc = Jsoup.parse(html);
        Elements table1s = doc.getElementsByClass("hovertable_3oROI"); //近30日整体roi
        Iterator<Element> monitorIters = table1s.iterator();
        while(monitorIters.hasNext()){
            Element monitor = monitorIters.next();
            createColor(monitor,14,200,120,240,100);
        }
        
        Elements table2s = doc.getElementsByClass("hovertableroi(Android)"); //近30日整体roi(Android)
        Iterator<Element> monitorIter1s = table2s.iterator();
        while(monitorIter1s.hasNext()){
            Element monitor = monitorIter1s.next();
            createColor(monitor,14,200,120,240,100);
        }
        
        Elements table3s = doc.getElementsByClass("hovertableZroi(ios)"); //近30日整体roi(Android)
        Iterator<Element> monitorIter2s = table3s.iterator();
        while(monitorIter2s.hasNext()){
            Element monitor = monitorIter2s.next();
            createColor(monitor,14,200,120,240,100);
        }
        
        Elements table4s = doc.getElementsByClass("hovertableMroi"); //近30日整体roi(Android)
        Iterator<Element> monitorIter3s = table4s.iterator();
        while(monitorIter3s.hasNext()){
            Element monitor = monitorIter3s.next();
            createColor(monitor,14,200,120,240,100);
        }

        Elements table5s = doc.getElementsByClass("hovertableMroi(Android)"); //近30日整体roi(Android)
        Iterator<Element> monitorIter4s = table5s.iterator();
        while(monitorIter4s.hasNext()){
            Element monitor = monitorIter4s.next();
            createColor(monitor,14,200,120,240,100);
        }
        
        Elements table6s = doc.getElementsByClass("hovertableMroi(ios)"); //近30日整体roi(Android)
        Iterator<Element> monitorIter5s = table6s.iterator();
        while(monitorIter5s.hasNext()){
            Element monitor = monitorIter5s.next();
            createColor(monitor,14,200,120,240,100);
        }
        
        Elements table7s = doc.getElementsByClass("hovertableZLTV"); //近30日整体roi(Android)
        Iterator<Element> monitorIter6s = table7s.iterator();
        while(monitorIter6s.hasNext()){
            Element monitor = monitorIter6s.next();
            createColor(monitor,12,200,120,240,100);
        }
        
        Elements table8s = doc.getElementsByClass("hovertableZLTV(Android)"); //近30日整体roi(Android)
        Iterator<Element> monitorIter7s = table8s.iterator();
        while(monitorIter7s.hasNext()){
            Element monitor = monitorIter7s.next();
            createColor(monitor,12,200,120,240,100);
        }
        
        Elements table9s = doc.getElementsByClass("hovertaZbleLTV(ios)"); //近30日整体roi(Android)
        Iterator<Element> monitorIter8s = table9s.iterator();
        while(monitorIter8s.hasNext()){
            Element monitor = monitorIter8s.next();
            createColor(monitor,12,200,120,240,100);
        }
        
        Elements table10s = doc.getElementsByClass("hovertableLTV"); //近30日整体roi(Android)
        Iterator<Element> monitorIter9s = table10s.iterator();
        while(monitorIter9s.hasNext()){
            Element monitor = monitorIter9s.next();
            createColor(monitor,12,200,120,240,100);
        }
        
        Elements table11s = doc.getElementsByClass("hovertableLTV(Android)"); //近30日整体roi(Android)
        Iterator<Element> monitorIter10s = table11s.iterator();
        while(monitorIter10s.hasNext()){
            Element monitor = monitorIter10s.next();
            createColor(monitor,12,200,120,240,100);
        }
        
        Elements table12s = doc.getElementsByClass("hovertableLTV(ios)"); //近30日整体roi(Android)
        Iterator<Element> monitorIter11s = table12s.iterator();
        while(monitorIter11s.hasNext()){
            Element monitor = monitorIter11s.next();
            createColor(monitor,12,200,120,240,100);
        }
        return html = doc.outerHtml();
    }
    /**
     * 添加色阶
     * @param table 哪个表
     * @param number 列的个数
     * @param rgbBiggerStart    大于中间的rgb的范围的最大色
     * @param rgbBiggerEnd      大于中间的rgb的范围的最小色
     * @param rgbSmallerStart   小于中间的rgb的范围的最小色
     * @param rgbSmalllerEnd    小于中间的rgb的范围的最小色
     */
    private void createColor(Element table,int number,int rgbBiggerStart,int rgbBiggerEnd,int rgbSmallerStart,int rgbSmalllerEnd) {
        String regString = "^[0-9]*$";
        Pattern pattern = Pattern.compile(regString);
        for(int i = 0;i < number;i++){
           Elements eds = table.getElementsByClass("C_"+i);
           String value = ""; //去掉eds的0.00%
           String edOne = String.valueOf(eds.get(0).text());// 用于粗糙判断是哪列
           int num = edOne.length();
           int count = 0;
           if(edOne.indexOf("-") == -1 ){//排除日期
               String[] others = new String[]{"0.00","0.0","0"};
               for(int j = 0;j < eds.size(); j++){//去掉列中的0
                   value = eds.get(j).text().trim();
                   if(value.indexOf("%") == -1){//不包含百分号
                       if(StringTool.equalseOthers(value,others)){
                           eds.remove(j);
                       }
                   }else{
                       value = value.substring(0,value.indexOf("%"));
                       if(StringTool.equalseOthers(value,others)){
                           eds.remove(j);
                       } 
                   }

               }
            //给排序
            Collections.sort(eds, new Comparator<Element>(){
            @Override
            public int compare(Element o1, Element o2) {
                String one = o1.text().trim();
                String two = o2.text().trim();
                if(one.indexOf(",") != -1){
                    one = one.replaceAll(",", "");
                }
                if(two.indexOf(",") != -1){
                    two =two.replaceAll(",", "");
                }
                if(one.contains("%")){
                    one=one.substring(0,one.indexOf("%"));
                    }
                if(two.contains("%")){
                    two=two.substring(0,two.indexOf("%"));
                    }
                if(one.contains("$")){
                    one=one.substring(one.indexOf("$")+1,one.length());
                }
                if(two.contains("$")){
                    two=two.substring(two.indexOf("$")+1,two.length());
                }
                float f1=Float.valueOf("".equals(one)?"0":one);
                float f2=Float.valueOf("".equals(two)?"0":two);
                return f1-f2 < 0? 1 : (f1-f2 == 0? 0 : -1);
            }
           });
            
            
           LinkedList<String> edsRemoveZero = new LinkedList<String>();
           //去掉0
           for(int j = 0; j <eds.size();j++){
               String midTdString = eds.get(j).text();
               if(midTdString.contains("%")){
                   if(midTdString.indexOf(",") != -1){
                       midTdString = midTdString.replaceAll(",", "");
                   }
                   midTdString = midTdString.substring(0,midTdString.indexOf("%"));
                   
               }
               if(midTdString.contains("$")){
                   if(midTdString.indexOf(",") != -1){
                       midTdString = midTdString.replaceAll(",", "");
                   }
                   midTdString = midTdString.substring(midTdString.indexOf("$") + 1,midTdString.length());
               }
               if(!midTdString.contains("0")){
                   if(midTdString.indexOf(",") != -1){
                       midTdString = midTdString.replaceAll(",", "");
                   }
                   edsRemoveZero.add(midTdString);
               }
           }
           int tdsNum = edsRemoveZero.size();
           int middle = tdsNum / 2;
           String midTdString = eds.get(middle).text();
           if(midTdString.contains("%")){
               if(midTdString.indexOf(",") != -1){
                   midTdString = midTdString.replaceAll(",", "");
               }
               midTdString = midTdString.substring(0,midTdString.indexOf("%"));
           }else if(midTdString.contains("$")){
               if(midTdString.indexOf(",") != -1){
                   midTdString = midTdString.replaceAll(",", "");
               }
               midTdString = midTdString.substring(midTdString.indexOf("$") + 1,midTdString.length());
           }else{
               if(midTdString.indexOf(",") != -1){
                   midTdString = midTdString.replaceAll(",", "");
               }
           }
           float midTd =Float.valueOf(midTdString);
           int maxStep = 0;
           int minStep = 0;
           for(int j = 0; j < eds.size();j++ ){
               String crurenTdString = eds.get(j).text();
               if(crurenTdString.contains("%")){
                   if(crurenTdString.indexOf(",") != -1){
                       crurenTdString = crurenTdString.replaceAll(",", "");
                   }
                   crurenTdString = crurenTdString.substring(0,crurenTdString.indexOf("%"));
               }else if(crurenTdString.contains("$")){
                   if(crurenTdString.indexOf(",") != -1){
                       crurenTdString = crurenTdString.replaceAll(",", "");
                   }
                   crurenTdString = crurenTdString.substring(crurenTdString.indexOf("$")+1,crurenTdString.length());
               }else{
                   if(crurenTdString.indexOf(",") != -1){
                       crurenTdString = crurenTdString.replaceAll(",", "");
                   }
               }
               float current =  Float.valueOf(crurenTdString);
               if(current >= midTd){
                   maxStep++;
               }else{
                   minStep++;
               }
           }
           int color = 0;
           int colorYello = 255;
           int colorBigger = 0;
           int colorSmall = 0;
           boolean flag = true;
           for(Element td:eds){
               String currentText = td.text().trim();
               if(currentText.contains("%")){
                   if(currentText.indexOf(",") != -1){
                       currentText = currentText.replaceAll(",", "");
                   }
                   currentText = currentText.substring(0,currentText.indexOf("%"));
               }else if(currentText.contains("$")){
                   if(currentText.indexOf(",") != -1){
                       currentText = currentText.replaceAll(",", "");
                   }
                   currentText = currentText.substring(currentText.indexOf("%") + 1,currentText.length());
               } else{
                   if(currentText.indexOf(",") != -1){
                       currentText = currentText.replaceAll(",", "");
                   } 
               }
               float currentValue = Float.valueOf("".equals(currentText)?"0":currentText);
               if(currentValue==0){
                   continue;
                   }
               if(currentValue >= midTd){
                   int g = (int) 255/maxStep;
                   colorBigger = colorBigger + (color + g);
                   td.attr("style", "background-color: rgb("+rgbBiggerStart+","+ colorBigger +","+rgbBiggerEnd+");");
                   continue;
               }else{
                   int g = (int) 255/minStep;
                   if(flag){
                       colorSmall = (colorYello - g) ;
                       flag = false;
                   }else{
                       colorSmall = colorSmall -g;
                   }
                   td.attr("style", "background-color: rgb(" +(colorSmall)+","+rgbSmallerStart+" ,"+rgbSmalllerEnd+");");
                   continue;
               }
           }
        }
      }
    }

    public void sentReportMail(String[] targetMail, String content) {
        String title = "AOZ海外花费报表：" + DateUtil.formatDate(new Date());

        /*
         * MailSender mail = new MailSender(); mail.init();
         * mail.setFrom("<liuhaiming@camel4u.com>");
         * mail.setUser("liuhaiming@camel4u.com");
         * mail.setPassword("lhm123456"); mail.setTls(true); mail.setPort(465);
         * mail.setSmtpHost("smtp.exmail.qq.com"); mail.send(targetMail, null,
         * title, content);
         */
        for (String email : targetMail) {
            UcloudMailSender.getInstance().send(email, title, content);
        }

    }
    public void sentHttpemail(String username,String html) throws ParseException, IOException{
        
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ海外花费报表：" + week + " 数据汇总";
        final String url = "http://api.sendcloud.net/apiv2/mail/send";
        final String apiUser = "postmaster@littleempire.sendcloud.org";
        final String apiKey = "jQBfXkpSgPhX0oKH";
        final String rcpt_to = username;

        String subject = title;

        HttpPost httpPost = new HttpPost(url);
        HttpClient httpClient = new DefaultHttpClient();

        List<NameValuePair> params = new ArrayList<NameValuePair>();
        params.add(new BasicNameValuePair("apiUser", apiUser));
        params.add(new BasicNameValuePair("apiKey", apiKey));
        params.add(new BasicNameValuePair("to", rcpt_to));
        params.add(new BasicNameValuePair("from", "postmaster@littleempire.sendcloud.org"));
        params.add(new BasicNameValuePair("fromName", "Camel Game Report"));
        params.add(new BasicNameValuePair("subject", subject));
        params.add(new BasicNameValuePair("html", html));
        httpPost.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));
        HttpResponse response = httpClient.execute(httpPost);

        // 处理响应
        if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
            // 正常返回, 解析返回数据
            System.out.println(EntityUtils.toString(response.getEntity()));
        } else {
            System.err.println("error");
        }
    }
    public void sentReportMailMany(List<String> address, List<String> addressCopyTo,String content) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ海外Z花费报表：" + week + " 数据汇总";
       
        LoggerService.debug("report  report send mail to 多人发送" );
        UcloudMailSender.getInstance().sendMany(address, addressCopyTo, title, content);
        LoggerService.debug("report  report send mail to 发送完成" );

    }
    public void sentReportMailMany(List<String> address, String content) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ海外花费报表：" + week + " 数据汇总";
       
        LoggerService.debug("report  report send mail to 多人发送" );
        UcloudMailSender.getInstance().sendMany(address, title, content);
        LoggerService.debug("report  report send mail to 发送完成" );

    }
    public void sentReportMailManyMounth(List<String> address, String content) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ海外花费月报报表：" + week + " 数据汇总";
       
        LoggerService.debug("AOZ海外花费月报报表report  report send mail to 多人发送" );
        UcloudMailSender.getInstance().sendMany(address, title, content);
        LoggerService.debug("AOZ海外花费月报报表report  report send mail to 发送完成" );

    }
    public static void main(String[] args) {
        System.out.println("adsfsd(T)".contains("(C)"));
    }


}
