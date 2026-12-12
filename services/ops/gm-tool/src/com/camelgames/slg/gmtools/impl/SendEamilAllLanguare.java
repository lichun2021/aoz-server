package com.camelgames.slg.gmtools.impl;

import java.io.File;
import java.util.List;

import javax.print.attribute.Size2DSyntax;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import com.alibaba.fastjson.JSON;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.bean.EamilText;
import com.camelgames.tools.LoggerService;

import commontools.ExcelToList;
import commontools.FileUtil;

public class SendEamilAllLanguare extends HttpServlet{
   
    private static final long serialVersionUID = 4576863229468773660L;
    public static String emailString ="";
    public static EamilText eamilText = null;

    public void doPost(HttpServletRequest request,HttpServletResponse res){  
       try {
           System.out.println("进入了发送");
           if(emailString.length() !=0 ){
               LoggerService.debug("eamilOld",emailString);
               emailString = "";
               LoggerService.debug("eamil已经清理");
           }
           String rewards = request.getParameter("rewards");
           String path = getPath(request,res);
           LoggerService.debug("path", path);
           byte[] aaa = FileUtil.getBytesFromFile(new File(path));
           EamilText lisMaps = ExcelToList.readEamil(aaa);
           lisMaps.getResult().put("rewards", rewards);
           String eamil = lisMaps.jsonResult();
           emailString = eamil;
           eamilText = lisMaps;
           LoggerService.debug("邮件全部语言已经赋值:",emailString);
           System.out.println("-------------------"+emailString);
           
       } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
    }
    }
    
    public String getPath(HttpServletRequest request,HttpServletResponse res){

        String fileName = "";
        String filePath = "";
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
            List<FileItem> formItems = upload.parseRequest(request);
            int size = formItems.size() ;
            String flag = "";
            if (formItems != null && size > 0) {
                for (FileItem item : formItems) {
                    if (!item.isFormField()) {
                         fileName = new File(item.getName()).getName();
                         filePath = "uploadNotAct" + File.separator + fileName;
                         flag = item.getFieldName();
                         File storeFile = new File(filePath);
                         System.out.println(filePath);
                         item.write(storeFile);
                         LoggerService.debug("文件传上结束");
                    }
                }
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
        return filePath;
    }
    public String getEmailString (){
        return this.emailString;
    }
}
