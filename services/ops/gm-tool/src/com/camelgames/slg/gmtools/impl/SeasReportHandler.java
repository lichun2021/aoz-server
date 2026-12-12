package com.camelgames.slg.gmtools.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.lang.model.element.VariableElement;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupDbManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.JsonUtils;

@RPCAnnotation
public class SeasReportHandler {
    //获取数据行
    @RPCMethodAnnotation(name="getSeasRecordList",params="key",auth = true)
    public List<Map<String, Object>> getSeasRecordList(int key) throws Exception{
        final List<Map<String, Object>>result=new ArrayList<Map<String, Object>>();
        JdbcTemplate jdbcTemplate=CustomQueryGroupManager.instance.getActivityDbTemplate();
        String sql=getSql(key);
        jdbcTemplate.query(sql, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<String, Object> map=null;
                while(rs.next()){
                    map=new HashMap<String, Object>();
                    map.put("id", rs.getInt("id"));
                    map.put("date", rs.getInt("date"));
                    map.put("platform", rs.getString("platform"));
                    map.put("cost", rs.getDouble("cost"));
                    map.put("date_str", rs.getString("date_str"));
                    result.add(map);
                }
                return null;
            }
        });
        return result;
    }
    
    //添加或者修改
    @RPCMethodAnnotation(name="updateSeasRecord",params="records",auth = true)
    public void updateSeasRecord(String list) throws Exception{
        Connection con=WorkingGroupManager.instance.getActivityDBTemplate(1).getDataSource().getConnection();
        List rowList = JsonUtils.fromStringToList(list);
        boolean flag=con.getAutoCommit();
        if(flag){con.setAutoCommit(false);}
        String sql=null;
        int count=0;
        for (Object object : rowList){
            Map<String, String>map=(Map<String, String>)object;
            if(null==map.get("id")||"undefined".equals(map.get("id"))){//插入
                sql=getSql(2); 
            }else{//更新
                sql=getSql(1);
            }
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.valueOf(StringUtils.isEmpty(map.get("date"))?"0":map.get("date")));
            ps.setString(2, map.get("platform"));
            ps.setDouble(3, Double.valueOf(StringUtils.isEmpty(map.get("cost"))?"0":map.get("cost")));
            ps.setString(4, map.get("date_str"));
            if(null!=map.get("id")&&!"undefined".equals(map.get("id"))){
                ps.setInt(5, Integer.valueOf(map.get("id")));
            }
            try {
                count+=ps.executeUpdate();
                ps.close();
            } catch (Exception e){
                e.printStackTrace();
                con.rollback();
                ps.close();
                con.setAutoCommit(flag);
                con.close();
            }
        }
        
        if(count!=rowList.size()){
            con.rollback();
            con.setAutoCommit(flag);
            con.close();
            throw new Exception("改变条数不符");
        }
        con.commit();
        con.setAutoCommit(flag);
        con.close();
    }
    
    //删除
    @RPCMethodAnnotation(name="deleteSeasRecord",params="record_id;user_name",auth = true)
    public void deleteSeasRecord(int id,String name)throws Exception{
        Connection con=WorkingGroupManager.instance.getActivityDBTemplate(1).getDataSource().getConnection();
        String sql=getSql(3);
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ps.executeUpdate();
        LoggerService.updateLog(name+"delete record id="+id);
    }
    
    private String getSql(int key){
        String sql=null;
        switch(key){
            case 0:
                sql="select * from `appsflyer`.`wao_cn_cost`";
                break;
            case 1:
                sql="update `appsflyer`.`wao_cn_cost` set date=? , platform= ? , cost= ? , date_str=? where id=?";
                break;
            case 2:
                sql="insert `appsflyer`.`wao_cn_cost`(date,platform,cost,date_str) values(?,?,?,?)";
                break;
            case 3:
                sql="delete from `appsflyer`.`wao_cn_cost` where id=?";
                break;
        }
        return sql;
        
    }
}
