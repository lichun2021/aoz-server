package com.camelgames.slg.gmtools.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.plaf.basic.BasicScrollPaneUI.HSBChangeListener;

import org.apache.commons.io.filefilter.TrueFileFilter;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.util.TempFile;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.amazonaws.util.json.JSONObject;
import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.ViewService;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.authorize.AuthorizeConfigManager;
import com.camelgames.slg.gmtools.bean.configs.authorize.Page;
import com.camelgames.slg.gmtools.bean.configs.authorize.Role;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.tools.JsonUtils;
import com.sun.corba.se.spi.orbutil.fsm.Guard.Result;

@RPCAnnotation
public class AuthorityLimitsManagerHandler {
    AuthorizeConfigManager iAuthorizeConfigManager = new AuthorizeConfigManager();
    /**
     * 显示特定用户下的page页面
     * @return
     */
    @RPCMethodAnnotation(name = "getpage",auth = true)
    public List<Map> getAllUser() {
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        List<Map> pageList = null;
        if (AuthorizeConfigManager.instance.isSuperUser(user)) {
            Map hashMap = AuthorizeConfigManager.instance.getSuperUserView(user);
           // System.out.println(hashMap.toString());
            pageList = (List<Map>) hashMap.get("page");
        }else{
            pageList = AuthorizeConfigManager.instance.getUserPagesView(user);
        }
        return pageList;
    }
    //添加或者修改
    @RPCMethodAnnotation(name="updatePage",params="records",auth = true)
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
            ps.setString(1, map.get("name"));
            ps.setString(2, map.get("category"));
            ps.setString(3, map.get("clazz"));
            ps.setString(4, map.get("description"));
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
        iAuthorizeConfigManager.init();
        con.setAutoCommit(flag);
        con.close();
    }
    //删除
    @RPCMethodAnnotation(name="deletePage",params="record_id;user_name",auth = true)
    public void deleteSeasRecord(int id,String name)throws Exception{
        Connection con=WorkingGroupManager.instance.getActivityDBTemplate(1).getDataSource().getConnection();
        String sql=getSql(3);
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ps.executeUpdate();
        iAuthorizeConfigManager.init();
        LoggerService.updateLog(name+" delete page id="+id);
    }
    //新增角色
    @RPCMethodAnnotation(name="updateRole",params="list;selectList;id",auth = true)
    public String updateRole(String list,String selectList,int id) throws Exception{
         AuthorizeHandler authorizeHandler = new AuthorizeHandler();
         Role role = AuthorizeConfigManager.instance.getRole(id);
         if(role == null ){
           Map hasMap = authorizeHandler.addRole(selectList); 
           iAuthorizeConfigManager.init();
           return "修改成功";
         }else{
             List<Map> maps = authorizeHandler.modifyRole(id, selectList);
             iAuthorizeConfigManager.init();
             return "添加成功";
         }          
    }
    //删除角色
    @RPCMethodAnnotation(name="deleteRole",params="record_id;user_name",auth = true)
    public String deleteRole(int record_id,String user_name) throws Exception{
         AuthorizeHandler authorizeHandler = new AuthorizeHandler();
         authorizeHandler.removeRole(record_id);
         iAuthorizeConfigManager.init();
         return "删除成功";
    }
    //显示所有角色相关信息并且重启缓存
    @RPCMethodAnnotation(name="get_all_role_init",auth = true)
    public List<Map> getAllRoleInit() throws Exception{
         AuthorizeHandler authorizeHandler = new AuthorizeHandler();
         List<Map> roleInfMaps = authorizeHandler.getAllRole();
         iAuthorizeConfigManager.init();
         return roleInfMaps;
    }
    //显示所有角色的中文名字
    @RPCMethodAnnotation(name="showRoleName",auth = true)
    public List<Map<String, Object>> showRoleName() throws Exception{
        final List<Map<String, Object>>result=new ArrayList<Map<String, Object>>();
        JdbcTemplate jdbcTemplate=CustomQueryGroupManager.instance.getActivityDbTemplate();
        String sql="select * from `superking-gmtool`.`role`";
        jdbcTemplate.query(sql, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<String, Object> map=null;
                while(rs.next()){
                    map=new HashMap<String, Object>();
                   // map.put("id", rs.getInt("id"));
                    map.put("name", rs.getString("name"));
                    result.add(map);
                }
                return null;
            }
        });
        return result;
    }
    
    //显示查询名字
    @RPCMethodAnnotation(name="showQueryName",auth = false)
    public Map<String, Object> showQueryName() throws Exception{
        final List<Map<String, Object>>result=new ArrayList<Map<String, Object>>();
        final List<Map<String, Object>>resultCat=new ArrayList<Map<String, Object>>();
        JdbcTemplate jdbcTemplate=CustomQueryGroupManager.instance.getActivityDbTemplate();
        String sql="select id, name,category from `superking-gmtool`.`custom_query_sql` order by category";
        jdbcTemplate.query(sql, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<String, Object> map=null;
                while(rs.next()){
                    map=new HashMap<String, Object>();
                    map.put("id", rs.getInt("id"));
                    map.put("name", rs.getString("name"));
                    map.put("category", rs.getString("category"));
                    result.add(map);
                }
                return null;
            }
        });
        
        String sqlcount="select category from `superking-gmtool`.`custom_query_sql` group by category";
        jdbcTemplate.query(sqlcount, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<String, Object> map=null;
                while(rs.next()){
                    map=new HashMap<String, Object>();
                    map.put("category", rs.getString("category"));
                    resultCat.add(map);
                }
                return null;
            }
        });
        Map hash = new HashMap();
        hash.put("result", result);
        hash.put("resultCat", resultCat);
        return hash;
    }
    
    //显示查询名字
    @RPCMethodAnnotation(name="showServerName",auth = false)
    public Map<String, Object> showServerName() throws Exception{
        final List<Map<String, Object>>result=new ArrayList<Map<String, Object>>();
        JdbcTemplate jdbcTemplate=CustomQueryGroupManager.instance.getActivityDbTemplate();
        Map<String, Object> mapServerName = new HashMap<String, Object>();
        String sql="select *  from `superking-gmtool`.`working_group` ORDER BY id desc LIMIT 1";
        jdbcTemplate.query(sql, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<String, Object> map=null;
                while(rs.next()){
                    map=new HashMap<String, Object>();
                    map.put("id", rs.getInt("id"));
                    map.put("time", rs.getString("time"));
                    map.put("data", rs.getString("data"));
                    result.add(map);
                }
                return null;
            }
        });
        mapServerName = (Map<String, Object>) (result.get(0));
        String data = (String) mapServerName.get("data");
        Map jData = JsonUtils.fromStringToMap(data);
        List<Map> resultDataList = (List<Map>) jData.get("result");
        Map resultMap  = null;
        for(int i = 0; i < resultDataList.size(); i++){
              resultMap = resultDataList.get(i);
        }
        List<Map> zones = (List<Map>) resultMap.get("zones");
        List<Map> gameServer = (List<Map>) resultMap.get("game_servers");
        Map resulMap = new HashMap();
        resulMap.put("zones", zones);
        resulMap.put("gameServer", gameServer);
        return resulMap;
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    private String getSql(int key){
        String sql=null;
        switch(key){
            case 0:
                sql="select * from `appsflyer`.`wao_cn_cost`";
                break;
            case 1:
                sql="update `superking-gmtool`.`page` set name=? , category= ? , clazz= ? , description=? where id=?";
                break;
            case 2:
                sql="insert into `superking-gmtool`.`page`(name,category,clazz,description) values(?,?,?,?)";
                break;
            case 3:
                sql="delete from `superking-gmtool`.`page` where id=?";
                break;
        }
        return sql;
        
    }
}
