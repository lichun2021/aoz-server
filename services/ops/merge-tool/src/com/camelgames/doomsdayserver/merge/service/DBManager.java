package com.camelgames.doomsdayserver.merge.service;

import java.beans.PropertyVetoException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.jboss.netty.util.internal.ConcurrentHashMap;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Constants;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.ServerDBNode;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.LoggerService;
import com.mchange.v2.c3p0.ComboPooledDataSource;

public class DBManager {
    public static String activity_name = "activity_server";
    public static String alliancewar_name = "alliancewar_servers";
    public static String legendwar_name = "legend_war_servers";
    public static String kingdomwar_name = "kingdomwar_servers";
    public static String champion_name = "champion_servers";
    public static DBManager instance;
    private ConcurrentHashMap<Integer, ServerDBNode> dbNodeMap = new ConcurrentHashMap<Integer, ServerDBNode>(); // 所有活动集合
    ConcurrentHashMap<Integer, JdbcDBTool> jdbcDBToolMap = new ConcurrentHashMap<Integer, JdbcDBTool>();
    ConcurrentHashMap<String, JdbcDBTool> othersjdbcDBToolMap = new ConcurrentHashMap<String, JdbcDBTool>();//其他数据库集合
    protected JdbcDBTool dbTool;
    public DBManager() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

   /* public void loadDBNode() {
        String dbConfString = getServerDbConfFromActivityDB();
        if (StringUtils.isNotEmpty(dbConfString)) {
            dbConfString = new String(Base64.decodeBase64(dbConfString.getBytes()));
        }
        if (dbConfString != null) {
            List<ServerDBNode> nodes = new ArrayList<ServerDBNode>();
            Map resultMap = JsonUtils.fromStringToMap(dbConfString);
            List<Map> data = (List<Map>) resultMap.get("result");
            List<Map> gameServerData = (List<Map>) data.get(0).get("game_servers");
            for (Map serverDataItem : gameServerData) {
                int id = (Integer) serverDataItem.get("server_id");
                String dbUrl = (String) serverDataItem.get("data_db_url");
                String dbUser = (String) serverDataItem.get("data_db_user");
                String dbPassword = (String) serverDataItem.get("data_db_password");
                ServerDBNode node = new ServerDBNode();
                node.setServerId(id);
                node.setJdbcUrl(dbUrl);
                node.setUser(dbUser);
                node.setPassword(dbPassword);
                nodes.add(node);
            }
            for (ServerDBNode node : nodes) {
                dbNodeMap.put(node.getServerId(), node);
            }
          Map activityMap = (Map)data.get(0).get(activity_name);
          othersjdbcDBToolMap.put(activity_name, createDBNodeJdbcDBTool((String) activityMap.get("data_db_url"),(String) activityMap.get("data_db_user"),(String) activityMap.get("data_db_password")));
          List<Map> otherServerData = (List<Map>) data.get(0).get(alliancewar_name);
          othersjdbcDBToolMap.put(alliancewar_name, createDBNodeJdbcDBTool((String) otherServerData.get(0).get("data_db_url"),(String) otherServerData.get(0).get("data_db_user"),(String) otherServerData.get(0).get("data_db_password")));
          otherServerData = (List<Map>) data.get(0).get(legendwar_name);
          othersjdbcDBToolMap.put(legendwar_name, createDBNodeJdbcDBTool((String) otherServerData.get(0).get("data_db_url"),(String) otherServerData.get(0).get("data_db_user"),(String) otherServerData.get(0).get("data_db_password")));
          otherServerData = (List<Map>) data.get(0).get(kingdomwar_name);
          othersjdbcDBToolMap.put(kingdomwar_name, createDBNodeJdbcDBTool((String) otherServerData.get(0).get("data_db_url"),(String) otherServerData.get(0).get("data_db_user"),(String) otherServerData.get(0).get("data_db_password")));
          otherServerData = (List<Map>) data.get(0).get(champion_name);
          othersjdbcDBToolMap.put(champion_name, createDBNodeJdbcDBTool((String) otherServerData.get(0).get("data_db_url"),(String) otherServerData.get(0).get("data_db_user"),(String) otherServerData.get(0).get("data_db_password")));

        }
    }*/
    
    public void addOtherDBNode(String key,String url,String user,String password){
        othersjdbcDBToolMap.put(key, createDBNodeJdbcDBTool(url,user,password));

    }
    private String getServerDbConfFromActivityDB() {
        String dbConfString = (String) dbTool.getJdbcTemplate().query("select  *  from activity.gs_db_confs order by id desc limit 1", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                String dbconfigData = null;
                if (rs.next()) {
                    dbconfigData = rs.getString("data");
                }
                return dbconfigData;
            }
        });
        LoggerService.debug("load dbConfString {}", dbConfString);
        return dbConfString;
    }
     
    private JdbcDBTool getDBNodeJdbcDBTool(ServerDBNode dbNode) {
        JdbcDBTool jdbcDBTool = jdbcDBToolMap.get(dbNode.getServerId());
        if (jdbcDBTool == null) {           
                LoggerService.info("create jdbc id " + dbNode.getServerId() + ", url " + dbNode.getJdbcUrl());
                 jdbcDBTool =   createDBNodeJdbcDBTool(dbNode.getJdbcUrl(),dbNode.getUser(),dbNode.getPassword());
                 if(jdbcDBTool!= null){
                     jdbcDBToolMap.put(dbNode.getServerId(), jdbcDBTool);
                 }
            
        }
        return jdbcDBTool;
    }

    public void addServerDBNode(ServerDBNode dbNode) {
        if (dbNodeMap.containsKey(dbNode.getServerId())) {
            dbNodeMap.put(dbNode.getServerId(), dbNode);

            JdbcDBTool jdt = getServerJdbcDBTool(dbNode.getServerId());
            if (jdt != null) {
                ((ComboPooledDataSource) jdt.getJdbcTemplate().getDataSource()).close();
            }
            jdbcDBToolMap.remove(dbNode.getServerId());
        } else {
            dbNodeMap.put(dbNode.getServerId(), dbNode);

        }
    }
    public JdbcDBTool getServerJdbcDBTool(int serverId){
        if(jdbcDBToolMap.containsKey(serverId)){
            return jdbcDBToolMap.get(serverId);
        }else{
            ServerDBNode dbNode =  dbNodeMap.get(serverId);
            if (dbNode != null) {
                JdbcDBTool jdt = getDBNodeJdbcDBTool(dbNode);
                jdbcDBToolMap.put(serverId, jdt);
                return jdt;
            }
            return null;
 
        }
    }
    public JdbcDBTool getOtherJdbcDBTool(String name){
        return othersjdbcDBToolMap.get(name);
    }
   
    public JdbcDBTool createDBNodeJdbcDBTool(String url,String user,String password) {
       
            try {                
                ComboPooledDataSource dataSource = new ComboPooledDataSource();
                dataSource.setPassword(password);
                dataSource.setJdbcUrl(url);
                dataSource.setUser(user);
                dataSource.setMaxIdleTime(60);
                int minPoolSize = System.getProperties().containsKey("dist_mysql_min_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_min_pool_size")) : 5;
                dataSource.setMinPoolSize(minPoolSize);
                int maxPoolSize = System.getProperties().containsKey("dist_mysql_max_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_max_pool_size")) : 100;
                dataSource.setMaxPoolSize(maxPoolSize);
                int initPoolSize = System.getProperties().containsKey("dist_mysql_init_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_init_pool_size")) : 10;
                dataSource.setInitialPoolSize(initPoolSize);
                dataSource.setTestConnectionOnCheckin(true);
                dataSource.setDriverClass(Constants.mysql_driver_class);
                dataSource.setIdleConnectionTestPeriod(60);
                dataSource.setAcquireIncrement(2);
                dataSource.setAcquireRetryAttempts(30);
                JdbcDBTool jdbcDBTool = new JdbcDBTool();
                JdbcTemplate jdbcTemplate = new JdbcTemplate();
                jdbcTemplate.setDataSource(dataSource);
                jdbcDBTool.setJdbcTemplate(new JdbcTemplate(dataSource));     
                return jdbcDBTool;
            } catch (PropertyVetoException e) {
                return null;
            }        
    
    }
}
