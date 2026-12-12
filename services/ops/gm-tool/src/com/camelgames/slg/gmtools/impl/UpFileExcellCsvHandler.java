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
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethod;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.FileUploadServlet;
import com.camelgames.slg.gmtools.RequestContext;
import com.camelgames.slg.gmtools.service.InterBusinessService;

import commontools.ExcelToList;
import commontools.ExcelToXml;
import commontools.FileUtil;
public class UpFileExcellCsvHandler extends HttpServlet {
    public void doPost(HttpServletRequest request,HttpServletResponse res){
        try {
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
            @SuppressWarnings("unchecked")
            List<FileItem> formItems = upload.parseRequest(request);
            if (formItems != null && formItems.size() > 0) {
                // 迭代表单数据
                for (FileItem item : formItems) {
                    // 处理不在表单中的字段
                    if (!item.isFormField()) {
                        String fileName = new File(item.getName()).getName();
                        String filePath = uploadPath + File.separator + fileName;
                        File storeFile = new File(filePath);
                        // 在控制台输出文件的上传路径
                        System.out.println(filePath);
                        // 保存文件到硬盘
                        item.write(storeFile);
                        if((fileName.toLowerCase().indexOf("Amazon".toLowerCase())==0)){
                            disposeCsv(dispath(filePath));
                        }else {
                            disposeExce(dispath(filePath));
                        }
                        res.getWriter().write("success");
                    }
                }
            }
        } catch (Exception ex) {
            try {
                res.getWriter().write("fails");
            } catch (IOException e) {
                e.printStackTrace();
            }
            request.setAttribute("message",
                    "错误信息: " + ex.getMessage());
        }
        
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
        return pahtFrist;
    }
    /**
     * 处理excell数据
     * @param paht
     * @throws Exception 
     */
    public void disposeExce(String path) throws Exception{
        int count = 0;
     
        try {
            byte[] aaa = FileUtil.getBytesFromFile(new File(path));
            List<Map<String, Object>> lisMaps = (List<Map<String, Object>>) ExcelToList.gen(aaa);
            String sql = "insert into superking_report.record_refundMon " +
            "(pay_date,amount_type,payment_channel,country_code,total_amount,pay_count,refund_count) " +
            "values(?,?,?,?,?,?,?)";
            ArrayList contionds = new ArrayList();
            HashMap map = new HashMap();
            for(int i = 0; i<lisMaps.size(); i++){
                map = (HashMap) lisMaps.get(i);
               Object date =  map.get("Start Date");
               String dateFinsh = forDate((String)date);
               Object amount_type = map.get("Title");
               double money = payMony((String)amount_type);
               String total_amountObect =  (String) map.get("Partner Share");
               System.out.println("Partner Share"+(map.get("Partner Share")).getClass().getSimpleName());
               System.out.println("Quantity"+(map.get("Quantity")).getClass().getSimpleName());
               Double total_amount =Double.parseDouble(total_amountObect);
             
               //int Quantity = (Integer) map.get("Quantity");
               String QuantityObect =  (String) map.get("Quantity");
               int Quantity = Integer.parseInt(QuantityObect);
               contionds.add(dateFinsh);
               contionds.add(money);
               contionds.add("camel_ios");
               contionds.add(map.get("Country Of Sale"));
               contionds.add((total_amount * Quantity));
               if(Quantity > 0){
                   contionds.add(Quantity);
                   contionds.add(0);
               }else {
                   contionds.add(0);
                   contionds.add(Quantity);
               }
               InterBusinessService.instance.insertMon(sql, contionds);
               count++;
               contionds.clear();
            }
        }catch (Exception e) {
            e.printStackTrace();
            System.out.println(count);
        }
    }
    /**
     * 处理csv数据
     * @param path
     */
    public void disposeCsv(String path){
        int count = 0;
        try {
            List<Map<String, Object>> dataList = getCSV(path);
            List<Object> parList = new ArrayList<Object>();
            String sql = "insert into superking_report.record_refundMon " +
                    "(pay_date,amount_type,payment_channel,country_code,total_amount,pay_count,refund_count) " +
                    "values(?,?,?,?,?,?,?)";
            ArrayList contionds = new ArrayList();
            HashMap map = new HashMap();
            for(int i = 0; i<dataList.size(); i++){
                map = (HashMap) dataList.get(i);
               Object date =  map.get("Date");
               String dateFinsh = forDate((String)date);
               Object amount_type = map.get("In-App Item");
               double money = payMony((String)amount_type);
               Object gross_Revenue =map.get("Gross Revenue");
               double gross_money = tokenMoney((String)gross_Revenue);
               Object gross_Revenue2 =map.get("Refunded Revenue");
               double refunded_Revenue = tokenMoney2((String)gross_Revenue2);
               contionds.add(dateFinsh);
               contionds.add(money);
               contionds.add("camel_amazon");
               contionds.add(map.get("Sales Currency Code"));
               contionds.add(map.get("Units Sold"));
               contionds.add(gross_money);
               contionds.add(refunded_Revenue);
               InterBusinessService.instance.insertMon(sql, contionds);
               count++;
               contionds.clear();
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(count);
        }
    
    }
    /**
     * 通过csv导出数据
     * @param file
     * @return
     */
    public List<Map<String, Object>> getCSV(String file){
        String line = null;
        String lineNext = null;
        String lineNextBody = null;
        List<Map<String, Object>> listSummary = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> listDetail = new ArrayList<Map<String, Object>>();
        try {
            BufferedReader reader = new BufferedReader
                    (new FileReader(file));
            reader.readLine();//第一行信息，为标题信息，不用,如果需要，注释掉   
            String splist =  ",(?=([^\"]*\"[^\"]*\")*[^\"]*$)" ;
            while((line=reader.readLine()) != null){
                if(line.equals("Summary")){
                    HashMap<String, Object> hashMap = null;
                    while((lineNext = reader.readLine()) != null){
                        if(lineNext.equals("Detail")){
                            break;
                        }
                        String head[] = lineNext.split(splist);
                        while((line = reader.readLine() )!= ""){
                            int lineNumber = line.length();
                            if(line == null || lineNumber == 0){
                                break;
                            }
                            hashMap = new HashMap<String, Object>();
                            String[] body = line.split(splist);
                            int iBody = body.length;
                            int iHead = head.length;
                            for(int i = 0; i < head.length; i++){
                                if(iHead == iBody){
                                    hashMap.put(head[i], body[i]);
                                }else if(iHead > iBody){
                                    hashMap.put(head[i], body[iBody]);
                                }else{
                                    System.err.print("错误");
                                }
                            }
                            listSummary.add(hashMap);
                        }
                    }
                }else if(line.indexOf(",") != -1){
                    HashMap<String, Object> hashMapDetail = null;
                    String headDetail[] = line.split(splist);
                    while((line = reader.readLine() )!= ""){
                        int lineNumber = line.length();
                        if(line == null || lineNumber == 0){
                            break;
                        }
                        hashMapDetail = new HashMap<String, Object>();
                        String[] body = line.split(splist);
                        int iBody = body.length;
                        int iHead = headDetail.length;
                        for(int i = 0; i < headDetail.length; i++){
                            if(iHead == iBody){
                                hashMapDetail.put(headDetail[i], body[i]);
                            }else if(iHead > iBody){
                                hashMapDetail.put(headDetail[i], body[iBody]);
                            }else{
                                System.err.print("错误");
                            }
                           
                        }
                        listDetail.add(hashMapDetail);
                    }
                }
               
            } 
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return listDetail;
    }
    /**
     * 修改时间格式
     * @param date
     * @return
     * @throws ParseException
     */
    public String forDate(String date) throws ParseException{
        String[] tiemString = date.split("/");
        String datenew = tiemString[2] + "-" + tiemString[0] + "-" + tiemString[1]; 
        return datenew;
        
    }
}
