package com.camelgames.robot.fsm2.util;


import com.camelgames.Constants;
import com.camelgames.GameEnum;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Maps;
import com.mchange.v2.c3p0.ComboPooledDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

public enum DatabaManager implements GameEnum {

    CROSS_KINGDOM_WAR(-2, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_cross_kingdom_war", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    SSO(-1, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_sso", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    GAME1(1, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_game1", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    GAME2(2, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_game2", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    GAME6(6, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_game6", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    GAME7(7, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_game7", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    GAME20(20, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_game20", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    GAME228(228, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_game228", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    // local_sso(-2, 写ip连不上"192.160.29.42", "3306", "doomsday_sso", "root", "root"), 
    LOCAL_CROSS_KINGDOM_WAR(-1002, "localhost", "3306", "doomsday_cross_kingdom_war", "root", "root"),
    LOCAL_SSO(-1001, "localhost", "3306", "doomsday_sso", "root", "root"),
    LOCAL_GAME1(1001, "localhost", "3306", "doomsday_game1", "root", "root"),
    ;

    private final int id;
    private final String ip;
    private final String port;
    private final String dbName;
    private final String user;
    private final String password;

    DatabaManager(int id, String ip, String port, String dbName, String user, String password) {
        this.id = id;
        this.ip = ip;
        this.port = port;
        this.dbName = dbName;
        this.user = user;
        this.password = password;
    }


    @Override
    public int id() {
        return this.id;
    }

    private static Map<DatabaManager, JdbcDBTool> dbs = Maps.newHashMap();

    private static final int DIST_MYSQL_MIN_POOL_SIZE = get("dist_mysql_min_pool_size", Constants.default_dist_mysql_min_pool_size);
    private static final int DIST_MYSQL_MAX_POOL_SIZE = get("dist_mysql_max_pool_size", Constants.default_dist_mysql_max_pool_size);
    private static final int DIST_MYSQL_INIT_POOL_SIZE = get("dist_mysql_init_pool_size", Constants.default_dist_mysql_init_pool_size);

    private static int get(String name, int v) {
        return System.getProperties().containsKey(name) ? Integer.parseInt(System.getProperty(name)) : v;
    }

    public static void init() throws Exception {
        for (DatabaManager db : DatabaManager.values()) {
            String dbUrl = "jdbc:mysql://" + db.ip + ":" + db.port + "/" + db.dbName + "?useSSL=false&useUnicode=true&characterEncoding=utf-8";
            ComboPooledDataSource dataSource = new ComboPooledDataSource();
            dataSource.setPassword(db.password);
            dataSource.setJdbcUrl(dbUrl);
            dataSource.setUser(db.user);
            dataSource.setMaxIdleTime(60);
            dataSource.setMinPoolSize(DIST_MYSQL_MIN_POOL_SIZE);
            dataSource.setMaxPoolSize(DIST_MYSQL_MAX_POOL_SIZE);
            dataSource.setInitialPoolSize(DIST_MYSQL_INIT_POOL_SIZE);
            dataSource.setTestConnectionOnCheckin(true);
            dataSource.setDriverClass(Constants.mysql_driver_class);
            dataSource.setIdleConnectionTestPeriod(60);
            dataSource.setAcquireIncrement(2);
            dataSource.setAcquireRetryAttempts(30);
            JdbcDBTool dbTool = new JdbcDBTool();
            dbTool.setJdbcTemplate(new JdbcTemplate(dataSource));
            dbs.put(db, dbTool);
        }
    }

    private static JdbcDBTool getDBTool(DatabaManager databaManager) {
        return dbs.get(databaManager);
    }

    public static JdbcDBTool getGameServerDBTool(int serverId) {
        if (serverId == 1) {
            return dbs.get(DatabaManager.GAME1);
        }
        return null;
    }

    public static JdbcDBTool getDBTool(int serverId, boolean isLocal) {
        if (serverId == -2) {
            return !isLocal ? getDBTool(CROSS_KINGDOM_WAR) : getDBTool(LOCAL_CROSS_KINGDOM_WAR);
        }
        if (serverId == -1) {
            return !isLocal ? getDBTool(SSO) : getDBTool(LOCAL_SSO);
        }
        if (serverId == 1) {
            return !isLocal ? getDBTool(GAME1) : getDBTool(LOCAL_GAME1);
        }
        if (serverId == 2) {
            return getDBTool(GAME2);
        }
        if (serverId == 6) {
            return getDBTool(GAME6);
        }
        if (serverId == 7) {
            return getDBTool(GAME7);
        }
        if (serverId == 20) {
            return getDBTool(GAME20);
        }
        if (serverId == 228) {
            return getDBTool(GAME228);
        }
        return null;
    }
}
