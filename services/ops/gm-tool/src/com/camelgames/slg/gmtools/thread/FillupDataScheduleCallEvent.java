package com.camelgames.slg.gmtools.thread;

import java.sql.Types;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import com.camelgames.slg.gmtools.WorkingGroupManager;
/**
 * 执行补足appsflyer_info表数据的任务
 * */
public class FillupDataScheduleCallEvent extends TransactionScheduleCallEvent {
    List<String[]> list;
    public FillupDataScheduleCallEvent(List<String[]> list){
        this.list=list;
    }
    @Override
    public Object exec(){
         String sql="update activity.appsflyer_info set campaign=?, campaign_id=?, country_code=?, advertising_id=? where appsflyer_device_id=?";
         Integer cols=0;
            JdbcTemplate jdbcTemplate=null;
            try {
                jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(WorkingGroupManager.working_root_id);
            } catch (Exception e1) {
                System.out.println("fail of getting jdbcTemplate:"+e1.getMessage());
            }
            int[] argTypes=new int[]{Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR};
            for (String[] cells : list) {
                if(cells[cells.length-1]!=null){
                    try {
                        int c = jdbcTemplate.update(sql, cells, argTypes);
                        if (c > 0) {
                            cols++;
                        }
                    }catch (Exception e){
                        System.out.println("items of fail:"+cells[cells.length-1]+""+e.getMessage());
                    }
                }else{
                    System.out.println("principal is null"); 
                }
            }
        return cols;
    }

    @Override
    public String getName(){
        return null;
    }
    
    

}
