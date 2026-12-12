package com.camelgames.slg.gmtools.service.extraService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

import org.apache.commons.lang.StringUtils;

import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.slg.gmtools.thread.FillupDataScheduleCallEvent;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;

/**
 * 补足数据库表的数据的service
 * */
public class ComplementDataService {
    public static ComplementDataService instance;
    /**
     * 填补数据库数据
     * */
    public ComplementDataService(){
        instance=this;
    }
    /**
     * @param path：文件路径（装有需要补充到数据库的数据）
     * */
    public boolean fillData(String path){
        File file=new File(path);
        if (!file.exists()){ return false;}
        BufferedReader reader=null;
        String len=null;
        try {
            List<String[]> rList =new ArrayList<String[]>();
            reader=new BufferedReader(new InputStreamReader(new FileInputStream(file)));
            int count=0;
            int cols=0;
            int reallySuccessNum=0;
            String[]cells=null;
            try {
                while((len=reader.readLine())!=null){
                    if(++count==1){
                        cols=len.split(",").length;
                        continue;
                    }
                    cells=new String[cols];
                    String[]spli=len.split(",");
                    for(int i=0;i<cells.length;i++){
                       if(i<spli.length){
                           cells[i]=StringUtils.isEmpty(spli[i])?null:spli[i];
                       }else{
                           cells[i]=null;
                       }
                    }
                    rList.add(cells);
                    if(rList.size()>=1000){
                        Future future = ScheduleEventManager.instance.exeuteCallEvent(new FillupDataScheduleCallEvent(rList))    ;
                         int tcount = (Integer)future.get();
                         reallySuccessNum+=tcount;
                        System.out.println(" successNumber  of Per thousand times: "+tcount);
                        rList.clear();
                    }
                }
              
               if(rList.size()>0){
                   Future future = ScheduleEventManager.instance.exeuteCallEvent(new FillupDataScheduleCallEvent(rList))    ;
                   int tcount = (Integer)future.get();
                   reallySuccessNum+=tcount;
                   System.out.println("number of remaining successes:"+tcount);
                   rList.clear();
               }
               System.out.println("really total number of success:"+reallySuccessNum);
            }finally{
               reader.close();
            }
        }catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }
}
