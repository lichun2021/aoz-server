package com.camelgames.robot.util;


import com.camelgames.Constants;
import com.camelgames.GameEnum;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Maps;
import com.mchange.v2.c3p0.ComboPooledDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

public enum DBTool implements GameEnum {

    SSO(-1, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_sso", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    Game1(1, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_game1", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    Game6(6, "aoo-dev-db.rwlb.zhangbei.rds.aliyuncs.com", "3307", "doomsday_game6", "aoo_root", "kuxKB4AqXSD09w7yQp8U"),
    ;

    private final int id;
    private final String ip;
    private final String port;
    private final String dbName;
    private final String user;
    private final String password;

    DBTool(int id, String ip, String port, String dbName, String user, String password) {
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

    private static Map<DBTool, JdbcDBTool> dbs = Maps.newHashMap();

    public static void initDbs() throws Exception {
        for (DBTool db : DBTool.values()) {
            String dbUrl = "jdbc:mysql://" + db.ip + ":" + db.port + "/" + db.dbName + "?useSSL=false&useUnicode=true&characterEncoding=utf-8";

            ComboPooledDataSource dataSource = new ComboPooledDataSource();
            dataSource.setPassword(db.password);
            dataSource.setJdbcUrl(dbUrl);
            dataSource.setUser(db.user);
            dataSource.setMaxIdleTime(60);
            int minPoolSize = System.getProperties().containsKey("dist_mysql_min_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_min_pool_size"))
                    : Constants.default_dist_mysql_min_pool_size;
            dataSource.setMinPoolSize(minPoolSize);
            int maxPoolSize = System.getProperties().containsKey("dist_mysql_max_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_max_pool_size"))
                    : Constants.default_dist_mysql_max_pool_size;
            dataSource.setMaxPoolSize(maxPoolSize);
            int initPoolSize = System.getProperties().containsKey("dist_mysql_init_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_init_pool_size"))
                    : Constants.default_dist_mysql_init_pool_size;
            dataSource.setInitialPoolSize(initPoolSize);
            dataSource.setTestConnectionOnCheckin(true);
            dataSource.setDriverClass(Constants.mysql_driver_class);
            dataSource.setIdleConnectionTestPeriod(60);
            dataSource.setAcquireIncrement(2);
            dataSource.setAcquireRetryAttempts(30);
            JdbcDBTool dbTool = new JdbcDBTool();
            JdbcTemplate jdbcTemplate = new JdbcTemplate();
            jdbcTemplate.setDataSource(dataSource);
            dbTool.setJdbcTemplate(new JdbcTemplate(dataSource));

            dbs.put(db, dbTool);
        }
    }

    public static JdbcDBTool getDBTool(DBTool dbTool) {
        return dbs.get(dbTool);
    }

    public static JdbcDBTool getGameServerDBTool(int serverId) {
        if (serverId == 1) {
            return dbs.get(DBTool.Game1);
        }
        return null;
    }

}
