package com.camelgames.slg.gmtools;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.httpclient.util.DateUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.Resource;
import com.camelgames.slg.gmtools.bean.configs.Server;
import com.camelgames.slg.gmtools.bean.configs.authorize.Role;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.JsonUtils;

public class StorageService {
    JdbcTemplate jdbcTemplate;
    List<User> allUsers = new ArrayList<User>();
    List<Role> allRoles = new ArrayList<Role>();
    List<Resource> allResources = new ArrayList<Resource>();
    public static StorageService instance;

    private StorageService() {
        instance = this;
    }

    public void init() {
        // loadData();
    }

    public List<User> getAllUsers() {
        return allUsers;
    }

    public void setAllUsers(List<User> allUsers) {
        this.allUsers = allUsers;
    }

    public List<Role> getAllRoles() {
        return allRoles;
    }

    public void setAllRoles(List<Role> allRoles) {
        this.allRoles = allRoles;
    }

    public User getUser(int id) {
        for (User user : allUsers) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    public User getUserByName(String name) {
        for (User user : allUsers) {
            if (StringUtils.equals(user.getName(), name)) {
                return user;
            }
        }
        return null;
    }

    public Role getRoleByName(String name) {
        for (Role role : allRoles) {
            if (StringUtils.equals(role.getName(), name)) {
                return role;
            }
        }
        return null;
    }

    public Role getRole(int id) {
        for (Role role : allRoles) {
            if (role.getId() == id) {
                return role;
            }
        }
        return null;
    }

    public Resource getResource(int id) {
        for (Resource resource : allResources) {
            if (resource.getId() == id) {
                return resource;
            }
        }
        return null;
    }

    public Resource getResourceByName(String name) {
        for (Resource resource : allResources) {
            if (StringUtils.equals(resource.getName(), name)) {
                return resource;
            }
        }
        return null;
    }

    public <T extends Resource> List<T> getResourceByType(int type) {
        List<T> resources = new ArrayList();
        for (Resource resource : allResources) {
            if (resource.getType() == type) {
                resources.add((T) resource);
            }
        }
        return resources;
    }

    // private void loadData() {
    // jdbcTemplate.query("select id, name, password from user", new
    // ResultSetExtractor() {
    // @Override
    // public Object extractData(ResultSet rs) throws SQLException,
    // DataAccessException {
    // while (rs.next()) {
    // int id = rs.getInt("id");
    // String name = rs.getString("name");
    // String password = rs.getString("password");
    // User user = new User();
    // user.setId(id);
    // user.setName(name);
    // user.setPassword(password);
    // allUsers.add(user);
    // }
    // return allUsers;
    // }
    // });
    //
    // jdbcTemplate.query("select id, name from role", new ResultSetExtractor()
    // {
    // @Override
    // public Object extractData(ResultSet rs) throws SQLException,
    // DataAccessException {
    // while (rs.next()) {
    // int id = rs.getInt("id");
    // String name = rs.getString("name");
    // Role role = new Role();
    // role.setId(id);
    // role.setName(name);
    // allRoles.add(role);
    // }
    // return allRoles;
    // }
    // });
    //
    // jdbcTemplate.query("select user_id, role_id from user_role", new
    // ResultSetExtractor() {
    //
    // @Override
    // public Object extractData(ResultSet rs) throws SQLException,
    // DataAccessException {
    // while (rs.next()) {
    // int userId = rs.getInt("user_id");
    // int roleId = rs.getInt("role_id");
    // User user = getUser(userId);
    // Role role = getRole(roleId);
    // if (user == null || role == null) {
    // continue;
    // }
    // role.getUsers().add(user);
    // user.getRoles().add(role);
    // }
    // return allRoles;
    // }
    // });
    //
    // jdbcTemplate.query("select id, name, data, type, description from resource",
    // new ResultSetExtractor() {
    // @Override
    // public Object extractData(ResultSet rs) throws SQLException,
    // DataAccessException {
    // while (rs.next()) {
    // int id = rs.getInt("id");
    // String name = rs.getString("name");
    // String data = rs.getString("data");
    // int type = rs.getInt("type");
    // String desc = rs.getString("description");
    // Resource resource = null;
    // switch (type) {
    // case Resource.API_RESOURCE:
    // resource = new Api();
    // break;
    // case Resource.PAGE_RESOURCE:
    // case Resource.REPORT_RESOURCE:
    // resource = new Page();
    // break;
    // case Resource.SERVER_RESOURCE:
    // resource = new Server();
    // break;
    // case Resource.SERVERGROUP_RESOURCE:
    // resource = new ServerGroup();
    //
    // break;
    // }
    // resource.setId(id);
    // resource.setName(name);
    // resource.setData(JsonUtils.fromStringToMap(data));
    // resource.setType(type);
    // resource.setDesc(desc);
    // allResources.add(resource);
    // }
    // return allResources;
    // }
    // });
    //
    // jdbcTemplate.query("select resource_id, role_id from role_resource", new
    // ResultSetExtractor() {
    // @Override
    // public Object extractData(ResultSet rs) throws SQLException,
    // DataAccessException {
    // while (rs.next()) {
    // int resourceId = rs.getInt("resource_id");
    // int roleId = rs.getInt("role_id");
    // Role role = getRole(roleId);
    // Resource resource = getResource(resourceId);
    // if (resource != null && role != null) {
    // role.addResource(resource);
    // }
    // allRoles.add(role);
    // }
    // return null;
    // }
    // });
    //
    // }

    // public void removeUser(User user) {
    // jdbcTemplate.update("delete from user where id=?", new Object[] {
    // user.getId() });
    // for (Role role : user.getRoles()) {
    // role.getUsers().remove(user);
    // }
    // jdbcTemplate.update("delete from user_role where user_id=?", new Object[]
    // { user.getId() });
    // this.allUsers.remove(user);
    // }

    public void addUser(User user) {
        jdbcTemplate.update("insert into user (name, password) values(?,?)", new Object[] { user.getName(), user.getPassword() });
        int id = jdbcTemplate.queryForInt("SELECT LAST_INSERT_ID()");
        user.setId(id);
        this.allUsers.add(user);
    }

    public void updateUser(User user) {
        jdbcTemplate.update("update user set name=?, password=? where id=?", new Object[] { user.getName(), user.getPassword(), user.getId() });
    }

    // public void addUserRole(User user, Role role) {
    // jdbcTemplate.update("insert into user_role (user_id, role_id) values(?,?)",
    // new Object[] { user.getId(), role.getId() });
    // role.getUsers().add(user);
    // }
    //
    // public void removeUserRole(User user, Role role) {
    // jdbcTemplate.update("delete from user_role where user_id=? and role_id=?",
    // new Object[] { user.getId(), role.getId() });
    // role.getUsers().remove(user);
    // user.getRoles().remove(role);
    // }

    public void addRole(Role role) {
        jdbcTemplate.update("insert into role (name) values(?)", new Object[] { role.getName() });
        int id = jdbcTemplate.queryForInt("SELECT LAST_INSERT_ID()");
        role.setId(id);
        this.allRoles.add(role);
    }

    public void updateRole(Role role) {
        jdbcTemplate.update("update role set name=? where id=?", new Object[] { role.getId() });
    }

    // public void removeRole(Role role) {
    // jdbcTemplate.update("delete from role where id=?", new Object[] {
    // role.getId() });
    // for (User user : role.getUsers()) {
    // user.getRoles().remove(user);
    // }
    // jdbcTemplate.update("delete from user_role where role_id=?", new Object[]
    // { role.getId() });
    // this.allRoles.remove(role);
    // }

    // public void addRoleResource(Role role, Resource resource) {
    // jdbcTemplate.update("insert into role_resource (role_id, resource_id) values(?,?)",
    // new Object[] { role.getId(), resource.getId() });
    // role.addResource(resource);
    // }

    // public void removeRoleResource(Role role, Resource resource) {
    // jdbcTemplate.update("delete from role_resource where role_id=? and resource_id=?",
    // new Object[] { role.getId(), resource.getId() });
    // role.removeResource(resource);
    // }

    public void addResource(Resource resource) {
        jdbcTemplate.update("insert into resource (name, data, type, description) values(?,?,?,?)", new Object[] { resource.getName(), JsonUtils.toString(resource.getData()), resource.getType(),
                resource.getDesc() });
        int id = jdbcTemplate.queryForInt("SELECT LAST_INSERT_ID()");
        resource.setId(id);
        this.allResources.add(resource);

    }

    public void updateResource(Resource resource) {
        jdbcTemplate.update("update resource set name=?, data=?, description=? where id=?",
                new Object[] { resource.getName(), JsonUtils.toString(resource.getData()), resource.getDesc(), resource.getId() });
    }

    // public void removeResource(Resource resource) {
    // jdbcTemplate.update("delete from resource where id = ?", new Object[] {
    // resource.getId() });
    // this.allResources.remove(resource);
    // final Resource resource1 = resource;
    // jdbcTemplate.query("select distinct role_id from role_resource where resource_id = ?",
    // new Object[] { resource.getId() }, new ResultSetExtractor() {
    // @Override
    // public Object extractData(ResultSet rs) throws SQLException,
    // DataAccessException {
    // while (rs.next()) {
    // int roleId = rs.getInt("role_id");
    // Role role = getRole(roleId);
    // if (role != null) {
    // removeRoleResource(role, resource1);
    // }
    // }
    // return null;
    // }
    // });
    // }

    public List<Integer> getServerIdsFromGMToolServerIds(String serverIdsStrInGMTool) {
        if (StringUtils.isEmpty(serverIdsStrInGMTool)) {
            return new ArrayList();
        }
        String[] ids = serverIdsStrInGMTool.split(GMToolServerProtocol.joinSpliter);
        List<Integer> serverIds = new ArrayList();
        for (int i = 0; i < ids.length; i++) {
            Server server = (Server) StorageService.instance.getResource(Integer.parseInt(ids[i]));
            int serverId = server.getServerId();
            serverIds.add(serverId);
        }
        return serverIds;
    }

    public void addBanAndUnBanUserOperateLog(String operator, String operateType, int banType, String reason, long operateTime, String parName, String parValue, int serverId, int banChatType,
            boolean forever, long endTime) {
        String sql = "insert into ban_user_record (`time`,`operate_type`,`operator_name`,`ban_type`,`reason`,`server_id`,`" + parName
                + "`,`ban_chat_type`,`forever`,`end_time`) values(?,?,?,?,?,?,?,?,?,?)";
        jdbcTemplate.update(sql, new Object[] { operateTime, operateType, operator, banType, reason, serverId, parValue, banChatType, forever, endTime });
    }

    public List<Map> getBanAndUnBanUserOperateLog(String operator, int banType, String parName, String parValue,long startTime, long endTime) {
        String sql = "select * from ban_user_record where ban_type=? ";
        List<Object> valueList = new ArrayList<Object>();
        valueList.add(banType);
        if (!StringUtils.isEmpty(operator)) {
            sql = sql + " and operator_name = ?";
            valueList.add(operator);
        }
        while (parValue.startsWith(",")) {
            parValue.substring(1, parValue.length());
        }
        while (parValue.endsWith(",")) {
            parValue.substring(0, parValue.length() - 1);
        }
        if (!StringUtils.isEmpty(parValue)) {
            String param = "";
            String[] values = parValue.split(",");
            for (int i = 0; i < values.length; i++) {
                if(StringUtils.isEmpty(values[i])){
                    continue;
                }
                if (param.length() > 0) {
                    param = param + ",";
                }
                param = param + "'"+values[i]+"'";
            }
            sql = sql + " and " + parName + " in (" + param + ") ";
            
        }
        if(startTime>0 && endTime>0){
            sql = sql + " and time>="+startTime+" and time<"+endTime+" order by time desc";
        }else{
            sql = sql + "  order by time desc limit 1000";
        }
       
        List<Map> operateLogs = (List<Map>) jdbcTemplate.query(sql, valueList.toArray(), new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {

                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong("id"));
                    log.put(GMToolServerProtocol.time, rs.getLong("time"));
                    log.put(GMToolServerProtocol.method, rs.getString("operate_type"));
                    log.put("operator_name", rs.getString("operator_name"));
                    log.put(GMToolServerProtocol.reason, rs.getString("reason"));
                    log.put(GMToolServerProtocol.server_id, rs.getInt("server_id"));
                    log.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                    log.put(GMToolServerProtocol.user_name, rs.getString("name"));
                    log.put(GMToolServerProtocol.deviceId, rs.getString("device_id"));
                    log.put("authKey", rs.getString("authKey"));
                    log.put("ban_type", rs.getInt("ban_type"));
                    log.put("ban_chat_type", rs.getInt("ban_chat_type"));
                    log.put("ip", rs.getString("ip"));

                    log.put("forever", rs.getInt("forever") == 0 ? false : true);

                    log.put("end_time", rs.getLong("end_time"));

                    logs.add(log);
                }
                return logs;
            }
        });
        LoggerService.debug("get ban log,sql :"+sql+" params="+JsonUtils.toString(valueList)+" size="+operateLogs.size());
        return operateLogs;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

 /*   public void addRequestLog(String user, long time, String ip, String token, String method, String params) {
        String sql = "insert into request_log (`user`,`time`,`ip`,`token`,`method`,`params`) values(?,?,?,?,?,?)";
        if(params != null && params.length() > 4000){
            params =params.substring(0, 4000);
        }
        try{
        jdbcTemplate.update(sql, new Object[] { user, time, ip, token, method, params });
        }catch(Exception e){
            LoggerService.logError("add request log error,input:"+params, e);
        }
    }*/

    public List<Map> getBanAndUnBanUserOperateLog(String user, long time, String method) {
        String sql = "select * from request_log where ROM_UNIXTIME(time,'%y%m%d')=?";

        List<Object> valueList = new ArrayList<Object>();
        valueList.add(DateUtil.formatDate(new Date(time), "yy-MM-dd"));
        if (!StringUtils.isEmpty(user)) {
            sql = sql + " or user = ?";
            valueList.add(user);
        }

        if (!StringUtils.isEmpty(method)) {
            sql = sql + " and method = ?";
            valueList.add(method);
        }

        sql = sql + " order by time desc limit 1000";
        List<Map> operateLogs = (List<Map>) jdbcTemplate.query(sql, valueList.toArray(), new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {

                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong("id"));
                    log.put(GMToolServerProtocol.time, rs.getLong("time"));
                    log.put(GMToolServerProtocol.method, rs.getString("method"));
                    log.put("user", rs.getString("user"));
                    log.put(GMToolServerProtocol.ip, rs.getString("ip"));
                    log.put(GMToolServerProtocol.token, rs.getInt("token"));
                    log.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                    log.put(GMToolServerProtocol.input, rs.getString("params"));
                    logs.add(log);
                }
                return logs;
            }
        });
        return operateLogs;
    }
}
