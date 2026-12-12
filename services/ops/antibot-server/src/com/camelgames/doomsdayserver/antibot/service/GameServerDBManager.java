package com.camelgames.doomsdayserver.antibot.service;

import com.camelgames.Constants;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.ServerDBNode;
import com.camelgames.tools.JsonUtils;
import com.mchange.v2.c3p0.ComboPooledDataSource;
import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.beans.PropertyVetoException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GameServerDBManager {
    Map<Integer, JdbcDBTool> jdbcDBToolMap = new ConcurrentHashMap<>();
    Map<Integer, ServerDBNode> dbNodeMap = new ConcurrentHashMap<Integer, ServerDBNode>();

    private String lastUpdateServerDBConf;
    public void loadDBNode(JdbcTemplate activityDBTemplate) {
        String dbConfString = getServerDbConfFromActivityDB(activityDBTemplate);
        if (StringUtils.isNotEmpty(dbConfString)) {
            dbConfString = new String(Base64.getDecoder().decode(dbConfString));
        }
        if (dbConfString != null && !StringUtils.equals(lastUpdateServerDBConf, dbConfString)) {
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
                if (dbNodeMap.containsKey(node.getServerId())) {
                    ServerDBNode existedNode = dbNodeMap.get(node.getServerId());
                    if (!existedNode.equalConfig(node)) {
                        releaseDBNodeJdbcDBTool(existedNode);
                        dbNodeMap.put(node.getServerId(), node);
                    }
                } else {
                    dbNodeMap.put(node.getServerId(), node);
                }
            }
            lastUpdateServerDBConf = dbConfString;
        }
    }

    private void releaseDBNodeJdbcDBTool(ServerDBNode dbNode) {
        if (jdbcDBToolMap.containsKey(dbNode.getServerId())) {
            JdbcDBTool dbTool = getDBNodeJdbcDBTool(dbNode);
            if (dbTool != null) {
                DataSource dataSource = dbTool.getJdbcTemplate().getDataSource();
                if (dataSource instanceof  ComboPooledDataSource) {
                    ((ComboPooledDataSource) dataSource).close();
                } else {
                    LoggerService.error("unsupport dataSource! serverId={}, class={}", dbNode.getServerId(), dataSource.getClass().toString());
                }
            }
        }
    }

    private JdbcDBTool getDBNodeJdbcDBTool(ServerDBNode dbNode) {
        JdbcDBTool jdbcDBTool = jdbcDBToolMap.get(dbNode.getServerId());
        if (jdbcDBTool == null) {
            try {
                ComboPooledDataSource dataSource = getComboPooledDataSource(dbNode);
                jdbcDBTool = new JdbcDBTool();
                JdbcTemplate jdbcTemplate = new JdbcTemplate();
                jdbcTemplate.setDataSource(dataSource);
                jdbcDBTool.setJdbcTemplate(new JdbcTemplate(dataSource));
                jdbcDBToolMap.put(dbNode.getServerId(), jdbcDBTool);
            } catch (PropertyVetoException e) {
                return null;
            }
        }
        return jdbcDBTool;
    }

    private static ComboPooledDataSource getComboPooledDataSource(ServerDBNode dbNode) throws PropertyVetoException {
        ComboPooledDataSource dataSource = new ComboPooledDataSource();
        dataSource.setPassword(dbNode.getPassword());
        dataSource.setJdbcUrl(dbNode.getJdbcUrl());
        dataSource.setUser(dbNode.getUser());
        dataSource.setMaxIdleTime(60);
        dataSource.setMinPoolSize(1);
        dataSource.setMaxPoolSize(3);
        dataSource.setInitialPoolSize(1);
        dataSource.setTestConnectionOnCheckin(true);
        dataSource.setDriverClass(Constants.mysql_driver_class);
        dataSource.setIdleConnectionTestPeriod(60);
        dataSource.setAcquireRetryAttempts(30);
        return dataSource;
    }

    private String getServerDbConfFromActivityDB(JdbcTemplate activityDBTemplate) {
        String dbConfString = (String) activityDBTemplate.query("select  *  from gs_db_confs order by id desc limit 1", new Object[] {}, rs -> {
            String dbconfigData = null;
            if (rs.next()) {
                dbconfigData = rs.getString("data");
            }
            return dbconfigData;
        });
        return dbConfString;
    }

    public JdbcDBTool getDbToolByServerId(int serverId) {
        ServerDBNode node = dbNodeMap.get(serverId);
        if (node == null) {
            return null;
        } else {
            JdbcDBTool dbTool = getDBNodeJdbcDBTool(node);
            return dbTool;
        }
    }
}
