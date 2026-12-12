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

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;

public class BusinessService {
    private JdbcTemplate businessJdbc;
    public static BusinessService instance = null;

    public BusinessService() {
        instance = this;
    }

    public JdbcTemplate getBusinessJdbc() {
        return businessJdbc;
    }

    public void setBusinessJdbc(JdbcTemplate businessJdbc) {
        this.businessJdbc = businessJdbc;
    }

    public List<Map> getChannelList() {
        return (List<Map>) businessJdbc.query("select * from channel", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.id, rs.getInt("id"));
                    info.put(GMToolServerProtocol.name, rs.getString("name"));
                    info.put("agent", rs.getString("agent"));
                    info.put("rebate",rs.getFloat("rebate"));
                    infos.add(info);
                }
                return infos;
            }
        });
    }

    public void createChannel(String agent,String name,float rebate) {
        boolean isExist = (Boolean) businessJdbc.query("select * from channel where agent=? and name=?", new Object[] { agent, name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return true;
                }
                return false;
            }
        });
        if (!isExist) {
            businessJdbc.update("insert into channel (agent,name,rebate) values(?,?,?)", new Object[] {agent, name,rebate });

        }
    }

    public void updateChannel(int id, String agent, String name,float rebate) {
        businessJdbc.update("update channel set agent=?, name=?,rebate=? where id=?", new Object[] { agent, name,rebate, id });

    }

    public void deleteChannel(String ids) {

        businessJdbc.update("delete from channel  where id in (" + ids + ")", new Object[] {});

    }
    
    public List<Map> getAgentList() {
        return (List<Map>) businessJdbc.query("select * from agent", new Object[] {}, new ResultSetExtractor() {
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

    public void createAgent(String name) {
        boolean isExist = (Boolean) businessJdbc.query("select * from agent where name=?", new Object[] { name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return true;
                }
                return false;
            }
        });
        if (!isExist) {
            businessJdbc.update("insert into agent (name) values(?)", new Object[] { name });

        }
    }

    public void updateAgent(int id, String name) {
        businessJdbc.update("update agent set name=? where id=?", new Object[] { name, id });

    }

    public void deleteAgent(String ids) {

        businessJdbc.update("delete from agent  where id in (" + ids + ")", new Object[] {});

    }
    
    public List<Map> getADTypeList() {
        return (List<Map>) businessJdbc.query("select * from ad_type", new Object[] {}, new ResultSetExtractor() {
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

    public void createADType(String name) {
        boolean isExist = (Boolean) businessJdbc.query("select * from ad_type where name=?", new Object[] { name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return true;
                }
                return false;
            }
        });
        if (!isExist) {
            businessJdbc.update("insert into ad_type (name) values(?)", new Object[] { name });

        }
    }

    public void updateADType(int id, String name) {
        businessJdbc.update("update ad_type set name=? where id=?", new Object[] { name, id });

    }

    public void deleteADType(String ids) {

        businessJdbc.update("delete from ad_type  where id in (" + ids + ")", new Object[] {});

    }
    
    
    public List<Map> queryDataList(int startTime,int endTime) {
        return (List<Map>) businessJdbc.query("select * from bus_data where time >=? and time<? order by pay_rmb/active desc", new Object[] {startTime, endTime}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();     
                    info.put("id",rs.getLong("id"));
                    info.put("business_type",rs.getString("business_type"));
                    info.put("adtype",rs.getString("adtype"));
                    info.put("agent",rs.getString("agent"));
                    info.put("channel",rs.getString("channel"));
                    double pay_rmb = rs.getDouble("pay_rmb");
                    double pay_rmb2= rs.getDouble("pay_rmb2");
                    double pay_usd= rs.getDouble("pay_usd");
                    double rate = rs.getDouble("rate");
               
                    int show_count = rs.getInt("show_count");
                    int click = rs.getInt("click");
                    int active = rs.getInt("active");
                    int lv5 = rs.getInt("lv5");
                    info.put("pay_rmb",pay_rmb);
                    info.put("pay_rmb2",pay_rmb2);
                    info.put("pay_usd",pay_usd);
                    info.put("show",show_count); 
                    info.put("click",click); 
                    info.put("active",active); 
                    info.put("date",rs.getString("date"));
                    info.put("time",rs.getLong("time"));
                    info.put("lv5",lv5); 
                    info.put("rate",rate);
                    double act_cost = active<=0?0d:new BigDecimal(pay_rmb2).divide(new BigDecimal(active), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
                    info.put("act_percent", click<=0?"":new BigDecimal(active).multiply(new BigDecimal(100)).divide(new BigDecimal(click), 2, BigDecimal.ROUND_HALF_EVEN).toString());
                    info.put("act_cost", act_cost);
                    info.put("act_usd_cost", active<=0?"":new BigDecimal(act_cost).divide(new BigDecimal(rate), 2, BigDecimal.ROUND_HALF_EVEN).toString());
                    info.put("click_percent", show_count<=0?"":new BigDecimal(click).multiply(new BigDecimal(100)).divide(new BigDecimal(show_count), 2, BigDecimal.ROUND_HALF_EVEN).toString());
                    info.put("click_cost", click<=0?"":new BigDecimal(pay_rmb).divide(new BigDecimal(click), 2, BigDecimal.ROUND_HALF_EVEN).toString());
                    info.put("lv5_percent", active<=0?"":new BigDecimal(lv5).multiply(new BigDecimal(100)).divide(new BigDecimal(active), 2, BigDecimal.ROUND_HALF_EVEN).toString());
                    info.put("rebate", rs.getDouble("rebate"));

                    infos.add(info);
                }
                return infos;
            }
        });
    }

    public void createBusinessData(String business_type,String adtype,String agent,String channel,double pay_rmb,double pay_rmb2,double pay_usd, int show,int click,int active,String date,long time, int lv5,double rate,double rebate) {
        businessJdbc.update("insert into bus_data  (business_type,adtype,agent,channel,pay_rmb,pay_rmb2,pay_usd,show_count,click,active,date,time,lv5,rate,rebate) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)", new Object[] { business_type,adtype,agent,channel,pay_rmb,pay_rmb2,pay_usd,show,click,active,date,time,lv5,rate,rebate });
    }

    public void updateBusinessData(long id, String business_type,String adtype,String agent,String channel,double pay_rmb,double pay_rmb2,double pay_usd, int show,int click,int active,String date,long time, int lv5,double rate,double rebate) {
        businessJdbc.update("update bus_data set business_type=?,adtype=?,agent=?,channel=?,pay_rmb=?,pay_rmb2=?,pay_usd=?,show_count=?,click=?,active=?,date=?,time=?,lv5=?,rate=?,rebate=? where id=?", new Object[] { business_type,adtype,agent,channel,pay_rmb,pay_rmb2,pay_usd,show,click,active,date,time,lv5,rate,rebate, id });

    }

    public void deleteBusinessData(String ids) {

        businessJdbc.update("delete from bus_data  where id in (" + ids + ")", new Object[] {});

    }
    
    public List<Map> queryADTypeDataList(int startTime,int endTime) {
        
        String sql = "select max(time) time,date,business_type,sum(pay_rmb) pay_rmb,sum(pay_rmb2) pay_rmb2,sum(pay_usd) pay_usd, sum(show_count) show_count, sum(click) click,sum(active) active from bus_data where time >=? and time<?   group by date,business_type";
        return (List<Map>) businessJdbc.query(sql, new Object[] {startTime, endTime}, new ResultSetExtractor() {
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

}
