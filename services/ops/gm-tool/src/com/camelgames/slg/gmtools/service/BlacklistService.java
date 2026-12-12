package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.amazonaws.auth.RSA;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.UserBlacklist;
import com.camelgames.storage.mysql.JdbcDBTool;

public class BlacklistService {
    public static BlacklistService instance;

    public BlacklistService() {
        instance = this;
    }

    public JdbcDBTool getDbTool(int groupId) {
        JdbcTemplate jdbc = null;
        try {
            jdbc = WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(groupId);
        } catch (Exception e) {
            e.printStackTrace();
        }

        JdbcDBTool dbTool = new JdbcDBTool();
        dbTool.setJdbcTemplate(jdbc);
        return dbTool;
    }

    public List<String> getGrayCurrencyList(int groupId) {
        final List<String> ret = new ArrayList<String>();
        getDbTool(groupId).getJdbcTemplate().query("select * from gray_currency", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    ret.add(rs.getString("currency"));
                }
                return ret;
            }
        });
        return ret;
    }

    public void addGrayCurrency(int groupId, String currency) {
        getDbTool(groupId).getJdbcTemplate().update("insert gray_currency (currency) value(?)", new Object[] { currency });
    }

    public void deleteGrayCurrency(int groupId, String currency) {
        getDbTool(groupId).getJdbcTemplate().update("delete from gray_currency where currency = ?", new Object[] { currency });
    }

    public List<UserBlacklist> getBlacklist(int groupId) {
        return getDbTool(groupId).findAll(UserBlacklist.class);
    }

    public boolean isInBlacklist(int groupId, long userId) {
        return getDbTool(groupId).findUniqueBy(UserBlacklist.class, "user_id", userId) != null;
    }

    public void addBlacklist(int groupId, UserBlacklist userBlacklist) {
        getDbTool(groupId).save(userBlacklist);
    }

    public void deleteBlacklist(int groupId, long userId) {
        UserBlacklist userBlacklist = getDbTool(groupId).get(UserBlacklist.class, userId);
        getDbTool(groupId).delete(userBlacklist);
    }
    
    public Map getChargeUserStatusList(int groupId,int serverId,long uid) throws Exception{
        final Map result=new HashMap();
        JdbcTemplate gs = CustomQueryGroupManager.instance.getGameServerDataDbTemplate(serverId);
        String gsSql="select a.id uid,a.name name,b.idfa idfa,b.current_idfa currentIdfa from user_info a,user_idfa b where a.id=? and a.id=b.user_id";
        gs.query(gsSql, new Object[]{uid},new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){
                    result.put("uid", rs.getLong("uid"));
                    result.put("name", rs.getString("name"));
                    result.put("idfa", rs.getString("idfa"));
                    result.put("currentIdfa", rs.getString("currentIdfa"));
                }
                return null;
            }
        });
        //获取总的付费金额
        gs.query("select sum(currency_ammount) currency from payment_record where user_id=?",new Object[]{uid}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){
                    result.put("currency", rs.getFloat("currency")); 
                }
                return null;
            }
        });
        
        //判断是否在黑名单中
        JdbcTemplate activityTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        String sql="select count(*) count from activity.payment_black_list where idfa=?";
        activityTemplate.query(sql, new Object[]{result.get("currentIdfa")},new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){
                    int count=rs.getInt("count");
                    if(count<1){
                        result.put("inBlackList", false);
                    }else{
                        result.put("inBlackList", true);
                    }
                }
                return null;
            }
        });
        return result;
    }

    public void shiftOutBlackList(int groupId,String currentIdfa) throws Exception{
        JdbcTemplate wActivityTemplate = WorkingGroupManager.instance.getActivityDBTemplate(groupId);
        wActivityTemplate.update("delete from payment_black_list where idfa=?",new Object[]{currentIdfa});
    }
    
    public void shiftInBlackList(int groupId,int serverId,long uid) throws Exception{
        JdbcTemplate gs = CustomQueryGroupManager.instance.getGameServerDataDbTemplate(serverId);
        String gsSql="select b.current_idfa currentIdfa from user_info a,user_idfa b where a.id=? and a.id=b.user_id";
        Object currentIdfa = gs.query(gsSql, new Object[]{uid},new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){
                    return rs.getString("currentIdfa");
                }
                return null;
            }
        });
        if(currentIdfa==null){throw new Exception("currentIdfa is not existed");}
        JdbcTemplate wActivityTemplate = WorkingGroupManager.instance.getActivityDBTemplate(groupId);
        wActivityTemplate.update("insert into payment_black_list(idfa) values(?)",new Object[]{currentIdfa});
    }
    public void shiftInBlackList(int groupId,String idfa) throws Exception{
        JdbcTemplate wActivityTemplate = WorkingGroupManager.instance.getActivityDBTemplate(groupId);
        wActivityTemplate.update("insert into payment_black_list(idfa) values(?)",new Object[]{idfa});
    }
    
    public int queryBlackStatus(int groupId,String idfa) throws Exception{
        JdbcTemplate wActivityTemplate = WorkingGroupManager.instance.getActivityDBTemplate(groupId);
        return (Integer)wActivityTemplate.query("select count(*) count from payment_black_list where idfa=?",new Object[]{idfa}, new ResultSetExtractor(){
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                int count=0;
                if(rs.next()){count=rs.getInt("count");}
                return count;
            }
        });
    }
}
