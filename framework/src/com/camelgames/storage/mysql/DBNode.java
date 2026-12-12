package com.camelgames.storage.mysql;

import java.beans.PropertyVetoException;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.spy.memcached.AddrUtil;
import net.spy.memcached.MemcachedClient;

import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import redis.clients.jedis.Jedis;

import com.camelgames.Constants;
import com.camelgames.storage.MemcachedConnectionFactory;
import com.camelgames.tools.LoggerService;
import com.mchange.v2.c3p0.ComboPooledDataSource;

public class DBNode {
    String id;
    String jdbcUrl;
    String memcachedUrl;
    String redisUrl;
    String user;
    String password;
    String dbGroup;
    int dataCount;
    JdbcDBTool jdbcDBTool;
    MemcachedClient memcachedClient;
    Jedis redisClient;
    long lastRedisConnectTime;
    public static Map<String, DBNode> dbNodeMap = new ConcurrentHashMap<String, DBNode>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public void setJdbcUrl(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getDataCount() {
        return dataCount;
    }

    public JdbcDBTool getDBTool() {
        synchronized (dbNodeMap) {
            if (jdbcDBTool == null) {
                for (DBNode node : dbNodeMap.values()) {
                    if (StringUtils.equals(node.getId(), id)) {
                        continue;
                    }
                    boolean isSameJDBC = StringUtils.equals(((DBNode) node).user, user) && StringUtils.equals(((DBNode) node).password, password)
                            && StringUtils.equals(((DBNode) node).jdbcUrl, jdbcUrl);

                    if (isSameJDBC) {
                        jdbcDBTool = node.jdbcDBTool;
                        LoggerService.debug("copy {} jdbc {} to {}, ", node.id, node.jdbcDBTool, id);
                        break;
                    }
                }
            }
            if (jdbcDBTool == null) {
                try {
                    LoggerService.debug("create jdbc id {}, url {}", jdbcUrl);
                    ComboPooledDataSource dataSource = new ComboPooledDataSource();
                    dataSource.setPassword(password);
                    dataSource.setJdbcUrl(jdbcUrl);
                    dataSource.setUser(user);
                    int minPoolSize = System.getProperties().containsKey("dist_mysql_min_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_min_pool_size"))
                            : Constants.default_dist_mysql_min_pool_size;
                    dataSource.setMinPoolSize(minPoolSize);
                    int maxPoolSize = System.getProperties().containsKey("dist_mysql_max_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_max_pool_size"))
                            : Constants.default_dist_mysql_max_pool_size;
                    dataSource.setMaxPoolSize(maxPoolSize);
                    int initPoolSize = System.getProperties().containsKey("dist_mysql_init_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_init_pool_size"))
                            : Constants.default_dist_mysql_init_pool_size;
                    dataSource.setInitialPoolSize(initPoolSize);

                    dataSource.setDriverClass(Constants.mysql_driver_class);
                    dataSource.setIdleConnectionTestPeriod(60);
                    dataSource.setAcquireIncrement(5);
                    dataSource.setAcquireRetryAttempts(30);
                    jdbcDBTool = new JdbcDBTool();
                    JdbcTemplate jdbcTemplate = new JdbcTemplate();
                    jdbcTemplate.setDataSource(dataSource);
                    jdbcDBTool.setJdbcTemplate(new JdbcTemplate(dataSource));
                } catch (PropertyVetoException e) {
                    return null;
                }
            }
            return jdbcDBTool;
        }
    }

    synchronized public MemcachedClient getMemcachedClient() {
        if (memcachedClient == null) {
            try {
                memcachedClient = new MemcachedClient(new MemcachedConnectionFactory(), AddrUtil.getAddresses(memcachedUrl));
            } catch (IOException e) {
                LoggerService.error("create memcached client", e);
            }
        }
        return memcachedClient;
    }

    synchronized public Jedis getRedisClient() {
        if (redisClient == null) {
            String[] configStr = redisUrl.split(":");
            redisClient = new Jedis(configStr[0], Integer.parseInt(configStr[1]), Constants.redis_timeout);
        }
        if (!redisClient.isConnected() && lastRedisConnectTime + 60000 < System.currentTimeMillis()) {
            redisClient.connect();
            lastRedisConnectTime = System.currentTimeMillis();
            if (!redisClient.isConnected()) {
                return null;
            }
        }
        return redisClient;
    }

    public void release() {
        if (jdbcDBTool != null) {
            ((ComboPooledDataSource) jdbcDBTool.getJdbcTemplate().getDataSource()).close();
        }
        if (memcachedClient != null) {
            memcachedClient.shutdown();
        }
    }

    public void setDataCount(int dataCount) {
        this.dataCount = dataCount;
    }

    @Override
    public boolean equals(Object anObject) {
        if (anObject instanceof DBNode) {
            String id1 = ((DBNode) anObject).id;
            String user1 = ((DBNode) anObject).user;
            String password1 = ((DBNode) anObject).password;
            String jdbcUrl1 = ((DBNode) anObject).jdbcUrl;
            String redisUrl1 = ((DBNode) anObject).redisUrl;
            String memUrl1 = ((DBNode) anObject).memcachedUrl;
            String dbGroup1 = ((DBNode) anObject).dbGroup;
            return StringUtils.equals(id1, id) && StringUtils.equals(user1, user) && StringUtils.equals(password1, password) && StringUtils.equals(jdbcUrl1, jdbcUrl)
                    && StringUtils.equals(memUrl1, memcachedUrl) && StringUtils.equals(redisUrl1, redisUrl) && StringUtils.equals(dbGroup1, dbGroup);
        } else {
            return false;
        }
    }

    public String getDbGroup() {
        return dbGroup;
    }

    public void setDbGroup(String dbGroup) {
        this.dbGroup = dbGroup;
    }

    public String getMemcachedUrl() {
        return memcachedUrl;
    }

    public void setMemcachedUrl(String memcachedUrl) {
        this.memcachedUrl = memcachedUrl;
    }

    public String getRedisUrl() {
        return redisUrl;
    }

    public void setRedisUrl(String redisUrl) {
        this.redisUrl = redisUrl;
    }
}
