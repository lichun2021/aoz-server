package com.camelgames.slg.gmtools.service;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.rowset.SqlRowSet;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.JsonUtils;

public class InterBusinessService {
    private JdbcTemplate businessJdbc;
    public static InterBusinessService instance = null;
    private JdbcTemplate jdbcTemp;
    public InterBusinessService() {
        instance = this;
    }

    
    public JdbcTemplate getJdbcTemp() {
        return jdbcTemp;
    }


    public void setJdbcTemp(JdbcTemplate jdbcTemp) {
        this.jdbcTemp = jdbcTemp;
    }


    public JdbcTemplate getBusinessJdbc() {
        return businessJdbc;
    }

    public void setBusinessJdbc(JdbcTemplate businessJdbc) {
        this.businessJdbc = businessJdbc;
    }
    /**
     * 查询快照当天是否跑了
     * @param sql
     * @return
     */
    public int queryCurrentDayIsDate(String sql){
        SqlRowSet s=jdbcTemp.queryForRowSet(sql);
        int count = 0;
        if(s.next()){
            count  = s.getInt("count(1)");
        }
        return count;
    }
    public void updateSnapshoot(String sql,long start,long endTime,int frequency,String currentDate) {
        jdbcTemp.update(sql, new Object[] {start, endTime,frequency,currentDate});
        LoggerService.debug("更新当天快照 :" +  currentDate + "第"+frequency+"执行" + "最后时间:"+endTime);

    }
    public List<Map> getMediaSourceList() {
        return (List<Map>) jdbcTemp.query("select * from `business-report`.`mediaSource`", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.id, rs.getInt("id"));
                    info.put("name", rs.getString("name"));
                    info.put("agent", rs.getString("agent"));
                    //info.put("rebate",rs.getFloat("rebate"));
                    infos.add(info);
                }
                return infos;
            }
        });
    }

    public int createMediaSource(String agent,String name) {
        int updat= 0;
        boolean isExist = (Boolean) jdbcTemp.query("select * from `business-report`.`mediaSource` where agent=? and name=?", new Object[] { agent, name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return true;
                }
                return false;
            }
        });
        if (!isExist) {
            updat = 
                jdbcTemp.update("insert into `business-report`.`mediaSource` (agent,name) values(?,?)", new Object[] {agent, name});

        }
        return updat;
    }

    public void updateMediaSource(int id, String agent, String name) {
        jdbcTemp.update("update `business-report`.`mediaSource` set agent=?, name=? where id=?", new Object[] { agent, name, id });

    }

    public void deleteMediaSource(String ids) {

        jdbcTemp.update("delete from `business-report`.`mediaSource`  where id in (" + ids + ")", new Object[] {});

    }
    
    public List<Map> getAgentIntList() {
        return (List<Map>) jdbcTemp.query("select * from `business-report`.`agent_Int`", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.id, rs.getInt("id"));
                    info.put(GMToolServerProtocol.name, rs.getString("name"));

                    infos.add(info);
                }
                return infos;
            }
        });
    }
    
    public List<Map> getAgentIntOne(String name) {
        return (List<Map>) jdbcTemp.query("select * from `business-report`.`mediaSource` where name = ?", new Object[] {name}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.id, rs.getInt("id"));
                    info.put(GMToolServerProtocol.name, rs.getString("name"));
                    info.put("agent", rs.getString("agent"));

                    infos.add(info);
                }
                return infos;
            }
        });
    }

    public void createAgentInt(String name) {
        boolean isExist = (Boolean) businessJdbc.query("select * from `business-report`.`agent_Int` where name=?", new Object[] { name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return true;
                }
                return false;
            }
        });
        if (!isExist) {
            jdbcTemp.update("insert into `business-report`.`agent_Int` (name) values(?)", new Object[] { name });

        }
    }

    public void updateAgentInt(int id, String name) {
        jdbcTemp.update("update `business-report`.`agent_Int` set name=? where id=?", new Object[] { name, id });

    }

    public void deleteAgentInt(String ids) {

        jdbcTemp.update("delete from `business-report`.`agent_Int`  where id in (" + ids + ")", new Object[] {});

    }
    
    

    
    public List<Map> queryDataInterList(int startTime,int endTime) {
        return (List<Map>) jdbcTemp.query("select * from `business-report`.`bus_data_Int` where time >=? and time<? ", new Object[] {startTime, endTime}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();     
                    info.put("id",rs.getLong("id"));
                    info.put("date",rs.getString("date"));
                    info.put("platform",rs.getString("platform"));
                    info.put("mediaSource",rs.getString("mediaSource"));
                    info.put("agency",rs.getString("agency"));
                    info.put("country",rs.getString("country"));
                    double cost = rs.getDouble("cost");
                    info.put("cost",cost);
                    info.put("time",rs.getString("time"));
                    info.put("rate",rs.getString("rate"));
                    infos.add(info);
                }
                return infos;
            }
        });
    }

    public void createBusinessInterData(String date,String platform,String mediaSource,String agency,String country,double cost,long time, double rate) {
        jdbcTemp.update("insert into `business-report`.`bus_data_Int`  (date,platform,mediaSource,agency,country,cost,time,rate) values(?,?,?,?,?,?,?,?)", new Object[] { date,platform,mediaSource,agency,country,cost,time,rate });
    }
    
    public void insertMon(String sql,ArrayList condition) {
        businessJdbc.update(sql, condition.toArray());
    }
    public void insertMonSSo(String sql,ArrayList condition) {
        jdbcTemp.update(sql, condition.toArray());
        LoggerService.debug("插入得数据:" + condition.toString());
    }
    public void updateBusinessInterData(String date,String platform,String mediaSource,String agency,String country,double cost,long time, double rate,int id) {
        jdbcTemp.update("update `business-report`.`bus_data_Int` set date=?,platform=?,mediaSource=?,agency=?,country=?,cost=?,time=?,rate=? where id=?", new Object[] { date,platform,mediaSource,agency,country,cost,time,rate, id});

    }
    public void updateBusinessInterDataBetch(double cost ,long id,double coustFormet) {
        jdbcTemp.update("update `business-report`.`bus_data_Int` set cost=? where id=?", new Object[] {cost, id});
        LoggerService.debug("修改id:"+id + "的花费,由"+coustFormet +":更改为"+cost);

    }
    public Map queryResult(String date ,String platform ,String mediaSource,String agency,String country){
        String sql = "select * from `business-report`.`bus_data_Int` where date = ? and platform = ? and mediaSource = ? and agency = ? and country = ?";
        return (Map) jdbcTemp.query(sql, new Object[] {date, platform,mediaSource,agency,country}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map info = new HashMap(); 
                while (rs.next()) {
                       
                    info.put("id",rs.getLong("id"));
                    info.put("date",rs.getString("date"));
                    info.put("platform",rs.getString("platform"));
                    info.put("mediaSource",rs.getString("mediaSource"));
                    info.put("agency",rs.getString("agency"));
                    info.put("country",rs.getString("country"));
                    double cost = rs.getDouble("cost");
                    info.put("cost",cost);
                    info.put("time",rs.getString("time"));
                    info.put("rate",rs.getString("rate"));
                  
                }
                return info;
               
            }
        });
    
    }
    /**
     * 批量修改花费
     */
    public void updateBusinessCoist(List<Map> maps){
        int num = 0;
        for(int i=0;i<maps.size();i++){
            double cost = 0.00;
            int id = 0;
            jdbcTemp.update("update `business-report`.`bus_data_Int` set cost=? where id=?", new Object[] { cost,id});
            num = num + i;
            LoggerService.debug("修改数据,把id为" + id+"的数据的花费修改为" + cost);
        }
        LoggerService.debug("此次修改,共修改了" + num + "条数据");
    }

    public void deleteBusinessInterData(String id) {

        jdbcTemp.update("delete from `business-report`.`bus_data_Int`  where id in (" + id + ")", new Object[] {});
        LoggerService.debug("删除数据,把id为" + id+"的数据删除" );

    }

    public void deleteBusinessInterDateFor(String date) {
        jdbcTemp.update("delete from `business-report`.`bus_data_Int`  where date =(" + date + ")", new Object[] {});
        LoggerService.debug("删除数据,把id为" + date+"的数据删除" );

    }
    public List<Map> queryADTypeDataList(int startTime,int endTime) {
        
        String sql = "select max(time) time,date,business_type,sum(pay_rmb) pay_rmb,sum(pay_rmb2) pay_rmb2,sum(pay_usd) pay_usd, sum(show_count) show_count, sum(click) click,sum(active) active from `business-report`.`bus_data` where time >=? and time<?   group by date,business_type";
        return (List<Map>) jdbcTemp.query(sql, new Object[] {startTime, endTime}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();     
                   
                    info.put("business_type",rs.getString("business_type"));
                  
                    double pay_rmb = rs.getDouble("pay_rmb");
                    double pay_rmb2= rs.getDouble("pay_rmb2");
                    double pay_usd= rs.getDouble("pay_usd");
                    int show_count = rs.getInt("show_count");
                    int click = rs.getInt("click");
                    int active = rs.getInt("active");
                    info.put("pay_rmb",pay_rmb);
                    info.put("pay_rmb2",pay_rmb2);
                    info.put("pay_usd",pay_usd);
                    info.put("show",show_count); 
                    info.put("click",click); 
                    info.put("active",active); 
                    info.put("date",rs.getString("date"));     
                    info.put("time",rs.getString("time")); 
                    info.put("act_cost", active<=0?"":new BigDecimal(pay_usd).divide(new BigDecimal(active), 2, BigDecimal.ROUND_HALF_EVEN).toString());
                    infos.add(info);
                }
                return infos;
            }
        });
    }
    
    //

}
