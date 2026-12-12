package com.camelgames.slg.gmtools.thread;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.log.LoggerService;

public class ImportDataEvent extends TransactionScheduleCallEvent {
     int sourceServerId;
     int targetServerid;
    
    public ImportDataEvent(int sourceServerId,int targetSereverId) {
       this.sourceServerId = sourceServerId;
       this.targetServerid = targetSereverId;
       
    }
  
    @Override
    public Object exec() {        
        try {
            long startTime=System.currentTimeMillis();
            LoggerService.debug("insert record source"+sourceServerId+" target="+targetServerid+" start:");
              String sql =" insert into `payment_record` (`user_id`,`payment_channel`,`source_order_id`,`game_order_id`,`currency_ammount`,`mojo`,`free_mojo`,`create_time`,`order_create_time`,`package_activity`,`package_rewards`,`gid`,`source`,`server_id`,`redeem`,`item_mojo`,`type`,`city_level`,`user_level`,`group_id`,`act_name`, `ip`, `device_id`) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, ?, ?);";
            JdbcTemplate sourcejdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(1, sourceServerId);
            List<Object[]> sqls = (List<Object[]>) sourcejdbcTemplate.query("select * from payment_record", new Object[] { }, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Object[]> sqls = new ArrayList();
                    while (rs.next()) {
                        Object[] da = new Object[23];
                        da[0]=rs.getLong("user_id");
                        da[1]=rs.getString("payment_channel");
                        da[2]=rs.getString("source_order_id");
                        da[3]=rs.getString("game_order_id");
                        da[4]=rs.getFloat("currency_ammount");
                        da[5]=rs.getInt("mojo");
                        da[6]=rs.getInt("free_mojo");
                        da[7]=rs.getLong("create_time");
                        da[8]=rs.getLong("order_create_time");
                        da[9]=rs.getLong("package_activity");
                        da[10]=rs.getString("package_rewards");
                        da[11]=rs.getInt("gid");
                        da[12]=rs.getString("source");
                        da[13]=rs.getInt("server_id");
                        da[14]=rs.getInt("redeem");
                        da[15]=rs.getInt("item_mojo");
                        da[16]=rs.getInt("type");
                        da[17]=rs.getInt("city_level");
                        da[18]=rs.getInt("user_level");
                        da[19]=rs.getString("group_id");
                        da[20]=null;
                        da[21]=null;
                        da[22]=null;
                 //       da[20]=rs.getString("act_name");
                 //       da[21]=rs.getString("ip");
                 //       da[22]=rs.getString("device_id");
                        sqls.add(da);
                    }
                    return sqls;
                }
            });
            JdbcTemplate targetJdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(1, targetServerid);
            JdbcTemplate targetReaderJdbcTemplate = CustomQueryGroupManager.instance.getGameServerDataDbTemplate(targetServerid);
            for(Object[] o:sqls){
                String sourceOrderId = (String)o[2];
               int count = targetReaderJdbcTemplate.queryForInt("select count(*) from payment_record where source_order_id=?", new Object[]{sourceOrderId});
               if(count >0){
                   LoggerService.debug("the source_id is exist="+sourceOrderId);
                   continue;
               }
               targetJdbcTemplate.update(sql, o);
            }
            LoggerService.debug("insert record source :"+WorkingGroupManager.instance.getGameServer(1, sourceServerId).getDataDbConfig().getDbUrl()+" target="+WorkingGroupManager.instance.getGameServer(1, targetServerid).getDataDbConfig().getDbUrl());
            LoggerService.debug("insert record source"+sourceServerId+" target="+targetServerid+" finished time:"+(System.currentTimeMillis() - startTime));
        } catch (Exception e) {
         
            LoggerService.logError("insert record source"+sourceServerId+" target="+targetServerid+" error:", e);
        }
        return null;

    }

    public String getName() {
      return "import payment record";
    }

}
