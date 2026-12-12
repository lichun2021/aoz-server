package com.camelgames.slg.gmtools.impl;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.log.LoggerService;

@RPCAnnotation
public class FileUploadHandler {
    @RPCMethodAnnotation(name = "props_file_upload", params = "file", auth = true)
    public boolean propsFileUpload(String file){
        BufferedOutputStream write=null;
        try{
            String local=this.getClass().getClassLoader().getResource("").getPath();
            //String localPath="E:/data/resource_config.xml";
            String localPath=local.substring(0, local.indexOf("conf/"))+"web/resource_config.xml";
            File file2=new File(localPath);
            LoggerService.debug("文件保存位置："+file2.getAbsolutePath());
            if(!file2.exists()&&file2.isFile()){
                file2.createNewFile();
            }
            write=new BufferedOutputStream(new FileOutputStream(file2,false));
            write.write(file.getBytes("utf-8"));
            write.flush();
        }catch (Exception e) {
            e.printStackTrace();
            return false;
        }finally{
            if(write!=null){
                try {
                    write.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return true;
    }
}
