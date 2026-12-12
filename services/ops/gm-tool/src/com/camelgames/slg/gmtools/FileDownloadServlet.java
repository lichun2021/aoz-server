package com.camelgames.slg.gmtools;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import com.camelgames.slg.gmtools.log.LoggerService;

public class FileDownloadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    protected void doGet( HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String fileName = request.getParameter("file");
        boolean isDownloadDir = request.getParameter("download_dir")==null?false:Boolean.valueOf(request.getParameter("download_dir"));
        String fileType = "xls/xlsm";
        response.setContentType(fileType);
        response.setContentType("xlsm/x-msdownload");
        String agent=request.getHeader("user-agent").toLowerCase();
        String downName=null;
        final String []arr=new String[]{""}; 
        LoggerService.info("start query file_name,fileName is "+fileName);
        try {
           CustomQueryGroupManager.instance.getActivityDbTemplate().query("SELECT file_name FROM activity where random_file_name=?",new Object[]{fileName}, new ResultSetExtractor(){
               @Override
               public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                   if(rs.next()) arr[0]=rs.getString("file_name");
                   return null;
               }});
        }catch (Exception e) {
           e.printStackTrace();
        }
        
        downName=StringUtils.isEmpty(arr[0])?fileName:arr[0];
        LoggerService.info("query file_name is "+downName);
        if(agent.contains("msie")||agent.contains("trident")){
            downName=URLEncoder.encode(downName, "UTF-8");
        }else{
            downName=new String(downName.getBytes("UTF-8"),"ISO-8859-1");
        }
        response.setHeader("Content-disposition","attachment; filename="+downName);
        
        String fileDir =  isDownloadDir?Constants.getFileDownloadPath():Constants.getFileUploadPath();
        File my_file = new File( fileDir + File.separator + fileName);
        
        // This should send the file to browser
        OutputStream out = response.getOutputStream();
        FileInputStream in = new FileInputStream(my_file);
        byte[] buffer = new byte[4096];
        int length;
        while ((length = in.read(buffer)) > 0){
           out.write(buffer, 0, length);
        }
        in.close();
        out.flush();
    }
}