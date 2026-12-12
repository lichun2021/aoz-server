package com.camelgames.slg.gmtools.impl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.swing.Spring;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.springframework.aop.ThrowsAdvice;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethod;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.FileUploadServlet;
import com.camelgames.slg.gmtools.RequestContext;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.AozOverseasReportService;
import com.camelgames.slg.gmtools.service.InterBusinessService;
import com.camelgames.slg.gmtools.service.WaoOverseasReportService;
import com.camelgames.superkingserver.utils.Time;
import com.camelgames.tools.ServerUtility;
import com.sun.corba.se.impl.resolver.SplitLocalResolverImpl;
import com.sun.swing.internal.plaf.synth.resources.synth;

import commontools.ExcelToList;
import commontools.ExcelToXml;
import commontools.FileUtil;
@SuppressWarnings("serial")//aoz
public class WaoOverseasCostImportvHandler extends HttpServlet implements Runnable{
    static boolean isRunning=false;
    static ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
   // static int  frequency = 1;
    int number  = 0;
    int number2 = 0;
    public int getNumber() {
        return number;
    }
    public void setNumber(int number) {
        this.number = number;
    }
    public int getNumber2() {
        return number2;
    }
    public void setNumber2(int number2) {
        this.number2 = number2;
    }
    
    public  void doPost(HttpServletRequest request,HttpServletResponse res){             
        try {
             if(isRunning){
                 return;
             }
             isRunning = true;
            request.setCharacterEncoding("utf-8");  //设置编码  
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);
            upload.setHeaderEncoding("UTF-8"); 
            factory.setSizeThreshold(1024 * 20);
            String uploadPath = Constants.getFileUploadPath();
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdir();
            }
            // 解析请求的内容提取文件数据
            List<FileItem> formItems = upload.parseRequest(request);
            String fileName = "";
            String filePath = "";
            int size = formItems.size() ;
            @SuppressWarnings("unused")
            String flag = "";
            
            if (formItems != null && size > 0) {
                // 迭代表单数据
                for (FileItem item : formItems) {
                    // 处理不在表单中的字段
                    if (!item.isFormField()) {
                         fileName = new File(item.getName()).getName();
                         filePath = uploadPath + File.separator + fileName;
                         flag = item.getFieldName();
                         File storeFile = new File(filePath);
                        // 在控制台输出文件的上传路径
                        System.out.println(filePath);
                        // 保存文件到硬盘
                        item.write(storeFile);
                        //disposeExce(dispath(filePath));
                       
                    }
                }
               
            }
            byte[] aaa = FileUtil.getBytesFromFile(new File(filePath));
            List<Map> lisMaps = ExcelToList.waoOverseasCostImport(aaa);
            ArrayList contionds = new ArrayList();
            HashMap map = new HashMap();
            if(flag.equals("excel")){
                String result = exeCuete(lisMaps,1);
                if(result.equals("Insert success")){  
                    res.getWriter().write("success");//插入完成
                    jugeTaskIsExecute();
                }
            }else if(flag.equals("excelBetch")){
                int num = 0;
                for(int i = 0; i<lisMaps.size(); i++){
                   map = (HashMap) lisMaps.get(i);
                   Object date =  map.get("Date");
                   String dateFinsh = forDate((String)date);
                   String platform = (String) map.get("platform");
                   String mediaSource = (String) map.get("MediaSource");
                   String agency = (String) map.get("Agency");
                   String country = (String) map.get("Country");
                   String cost = (String) map.get("Cost");
                   double costupdate = Double.valueOf(cost);
                   Map resultMap =  InterBusinessService.instance.queryResult(dateFinsh, platform,mediaSource,agency,country);
                   int mapNum = resultMap.size();
                   Long id = (Long) resultMap.get("id");
                   Double costFormDouble = (Double) resultMap.get("cost");
                   if(mapNum != 0){
                       InterBusinessService.instance.updateBusinessInterDataBetch(costupdate, id,costFormDouble);
                   }else{
                       LoggerService.logError("没有要找到的数据", new Exception());
                   }
                   if(i % 100 ==0){
                       LoggerService.debug("共修改"+i+" 条数据");
                   }
                   num = num + i;
                   contionds.clear();
                }
                LoggerService.debug("修改完成,共修改了"+num+" 条数据");
            }
       } catch (Exception ex) {
            try {
                res.getWriter().write("fails");
            } catch (IOException e) {
                e.printStackTrace();
            }
            ex.printStackTrace();
            request.setAttribute("message",
                    "错误信息: " + ex.getMessage());
        }finally{
            isRunning =false;
        }
        
    }
    
    
    /**
     * 判断快照是否执行完成
     * @return
     */
    static boolean countFlag = false ;
    int count = 0;
    boolean flage = false;
    boolean runnableFlag = false;
    public void  sqlIsFinshed(){
        Thread thread  = new Thread(new WaoOverseasCostImportvHandler());
        thread.start();
        LoggerService.debug("线程" + thread.getName() + "已经开始运行");
        if(runnableFlag){
            thread.interrupt(); 
            LoggerService.debug("线程" + thread.getName()  + "中断");
        }
    }
    @Override
    public void run() {
        try {
            LoggerService.debug("已经进入测试快照的方法");
            while(!runnableFlag){
                loadConfig();
                count++;
                Thread.sleep(1000 * 5);
                LoggerService.debug("第"+count+"次开始检查数据");
            }
         } catch (Exception e) {
             e.printStackTrace();
         }finally{
             if(flage){
                 number = 0;
                 number2 = 0;
                 runnableFlag = false;
             }
         }
    }
    public boolean loadConfig(){
        int count1 = AozOverseasReportService.instance.markeDailReportConunt();
        if(count % 2 == 0){
            number = count1;
        }else{
            number2 = count1;
        }
        if(number2 != 0 && number != 0){//54.203.118.245:96/api/ 
           if(number2 == number ){
                LoggerService.debug("快照跑完,总过数据:"+ number +"条");
                LoggerService.debug(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "运行:54.203.118.245:9622", "/api/AozOverseasReport");
                ServerUtility.call("54.203.118.245:6644", "/api/AozOverseasReport");
                LoggerService.debug("快照跑完,邮件已经发送");
                runnableFlag = true;
                flage = true;
                return true;
           }else{
                   LoggerService.debug("快照没有跑跑完,目前已经跑了:"+ number +"条");
               }
        }
        return false;
        
    }
    /**
     * 判断快照是否执行,执行几次当天之内
     * @return
     */
    long tempCurrenTime = 0L;
    public void jugeTaskIsExecute(){
        int  frequency = 1;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String currentDate = simpleDateFormat.format(new Date());
        String inserSql = "insert into `business-report`.`snapshoot` " +      
            "(startTime,nextTime,name,frequency,date) " +
            "values(?,?,?,?,?)";
        String updateSql = "update `business-report`.`snapshoot` "+ 
            "set startTime = ? nextTime = ? frequency = ? where date = ?";
       // String selectSq = "select count(1) from `business-report`.`snapshoot` where date = " +"'"+currentDate+"'";
      //  int count = InterBusinessService.instance.queryCurrentDayIsDate(selectSq);
        LoggerService.debug(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) +"开始运行快照");
        callSever("54.213.220.22:8815", true);//开始跑快照
        ArrayList contionds = new ArrayList();
        contionds.add(System.currentTimeMillis());
        contionds.add(System.currentTimeMillis());
        contionds.add("market_daily_report");
        contionds.add(frequency);
        contionds.add(currentDate);
        InterBusinessService.instance.insertMonSSo(inserSql, contionds);
        LoggerService.debug("快照正在运行插入标志数据"+contionds.toString());
        tempCurrenTime = System.currentTimeMillis();
        sqlIsFinshed();
        LoggerService.debug(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "快照开始运行");
        
    }
    public String callSever(String url,boolean ifParms){
        SimpleDateFormat f1 = new SimpleDateFormat("yyyyMMdd");
        Map paramMap = new   HashMap();
        String result = "";
        if(ifParms == true){
            LoggerService.debug(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) +"开始跑快照");
            result = ServerUtility.call(url, "/statreport?id=8&ctype=1&cstartDate="+f1.format(new Date(System.currentTimeMillis()))+"&cendDate=" +f1.format(new Date(System.currentTimeMillis())));
        }else{
           // result = ServerUtility.call(url, "/api/WaoOverseasReport");
        }
        return result;
    }
    /**
     * 执行sql
     * @param result
     * @param flag 1是添加,2是修改
     * @throws ParseException 
     */
    public String exeCuete(List<Map> result ,int flag) throws ParseException{
        ArrayList contionds = new ArrayList();
        HashMap map = new HashMap();
        int num = 0;
        String sql = ""; 
        switch (flag) {
        case 1:
            sql = "insert into `business-report`.`bus_data_Int` " +      
            "(date,platform,mediaSource,agency,country,cost,time,installs,rate,lv5_count,login) " +
            "values(?,?,?,?,?,?,?,?,?,?,?)"; 
            break;
        case 2:
            break;
        }
        for(int i = 0; i<result.size(); i++){
            map = (HashMap) result.get(i);
            Object date =  map.get("Date");
            String dateFinsh = forDate((String)date);
            String platform = (String) map.get("platform");
            String mediaSource = (String) map.get("MediaSource");
            String agency = (String) map.get("Agency");
            String country = (String) map.get("Country");
            String cost = (String) map.get("Cost");
            double costupdate = Double.valueOf(cost);
            int login = Integer.valueOf((String)map.get("login"));
            int time = time(dateFinsh);
            String installs = (String) map.get("Installs");
            String rate = (String) map.get("rate");
            int lv5_count = Integer.valueOf((String) map.get("level5"));
            contionds.add(dateFinsh);
            contionds.add(platform);
            contionds.add(mediaSource);
            contionds.add(agency);
            contionds.add(country);
            contionds.add(cost);
            contionds.add(time);
            contionds.add(Integer.valueOf(installs));
            contionds.add(rate);
            contionds.add(lv5_count);
            contionds.add(login);
            if(flag == 1){
                InterBusinessService.instance.insertMonSSo(sql, contionds);
                if(i % 100 ==0){
                    LoggerService.debug("插入bus_data_Int表"+i+" 条数据");
                }else if(i == result.size()-1){
                   LoggerService.debug(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) +"插入完成,共插入bus_data_Int表"+ (i + 1)+" 条数据");
                }  
            }else{
                Map resultMap =  InterBusinessService.instance.queryResult(dateFinsh, platform,mediaSource,agency,country);
                int mapNum = resultMap.size();
                Long id = (Long) resultMap.get("id");
                Double costFormDouble = (Double) resultMap.get("cost");
                if(mapNum != 0){
                    InterBusinessService.instance.updateBusinessInterDataBetch(costupdate, id,costFormDouble);
                }else{
                    LoggerService.logError("没有要找到的数据", new Exception());
                }
                if(i % 100 ==0){
                    LoggerService.debug("共修改"+i+" 条数据");
                }
                num = num + i; 
                LoggerService.debug("修改完成,共修改了"+num+" 条数据");
            }
            contionds.clear();
         }
        if(flag == 1){
            return "Insert success";
        }else{
            return "upDate success";
        }
    }
    
    /**
     * 定时器,每天
     */
    public void timeFrequeery(){
        Time time = new Time();
    }
    /**
     * 处理带有引号，逗号的数
     * @param money1
     * @return
     */
    public double tokenMoney2(String money1){
        double s = 0.00;
        String money = (((money1.replace("\"", "")).replace(",", "")).replace("(", "")).replace(")", "");
        s = Double.parseDouble(money);
        return s;
    }
    /**
     * 处理带有引号，逗号的数
     * @param money1
     * @return
     */
    public double tokenMoney(String money1){
        double s = 0.00;
        String money = (money1.replace("\"", "")).replace(",", "");
        s = Double.parseDouble(money);
        return s;
    }
    /**
     * 处理金钱
     * @param money
     * @return
     */
    public double payMony(String money){
        double s = 0.00;
        if((money.indexOf(" USD")) !=-1){
            String string =money.replaceAll(" USD", "");
            s = Double.parseDouble(string);
        }
        return s;
        
    }
    /**
     * 时间转换时间戳
     * @return
     * @throws ParseException 
     */
    public int time(String s) {
        boolean convertSuccess=true;
        int ts  = 0;
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date date = simpleDateFormat.parse(s);
            simpleDateFormat.setLenient(false);
            Long time = date.getTime() /1000;
            ts = time.intValue() ;
        } catch (Exception e) {
            e.printStackTrace();
            convertSuccess=false;
            // TODO: handle exception
        }
        return ts;
       
    }
    /**
     * 处理路径
     * @param path
     * @return
     */
    public String dispath(String path){
        String [] pathSplitStrings = path.split("\\\\");
        String pahtFrist = pathSplitStrings[0];
        for(int i = 1; i<pathSplitStrings.length;i++){
            pahtFrist = pahtFrist + "\\\\" +pathSplitStrings[i];
            
        }
        LoggerService.debug("上传路径:"+path );
        return pahtFrist;
    }
    
  
    /**
     * 修改时间格式
     * @param date
     * @return
     * @throws ParseException
     */
    public String forDate(String date) throws ParseException{
        String[] tiemString = date.split("/");
        String datenew = "";
        if(tiemString[1].length() == 2){
            datenew = tiemString[2] + "-" + tiemString[0] + "-" + tiemString[1]; 
        }else {
            datenew = tiemString[2] + "-" +  tiemString[0] + "-" +"0"+ tiemString[1]; 
        }
        String[] spilit = datenew.split("-");
        if(spilit[0].length() == 4){
            return datenew;
        }else{
            return "20"+datenew;
        }
       
        
    }
}
