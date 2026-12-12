package commontools;

import java.beans.PropertyVetoException;

import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import com.camelgames.slg.gmtools.bean.configs.Server;
import com.mchange.v2.c3p0.ComboPooledDataSource;

public class ServerConnectTool {
    // private JdbcTemplate jdbcTemplate;
    private Server server;
    private static final String jdbc_driver_class_path = "com.mysql.jdbc.Driver";

    public ServerConnectTool(Server server) {
        this.server = server;
    }

    public String getServerHttpUrl() {
        return server.getHttpUrl();
    }

    public JdbcTemplate getDbJdbcTemplate() throws PropertyVetoException {
        if (!StringUtils.isEmpty(server.getDBUrl()) && !StringUtils.isEmpty(server.getDBUser()) && !StringUtils.isEmpty(server.getDBUser())) {
            return initJdbcTemplate(server.getDBUrl(), server.getDBUser(), server.getDBPassword());
        } else {
            return null;
        }
    }
    
    public JdbcTemplate getLogDbJdbcTemplate() throws PropertyVetoException {
        if (!StringUtils.isEmpty(server.getLogDBUrl()) && !StringUtils.isEmpty(server.getLogDBUser()) && !StringUtils.isEmpty(server.getLogDBUser())) {
            return initJdbcTemplate(server.getLogDBUrl(), server.getLogDBUser(), server.getLogDBPassword());
        } else {
            return null;
        }
    }

    protected JdbcTemplate initJdbcTemplate(String dbUrl, String userName, String password) throws PropertyVetoException {
        JdbcTemplate jdbcTemplate = new JdbcTemplate();
        DataSourceTransactionManager txManager = new DataSourceTransactionManager();
        ComboPooledDataSource dataSource = new ComboPooledDataSource();
        dataSource.setDriverClass(jdbc_driver_class_path);
        dataSource.setUser(userName);
        dataSource.setPassword(password);
        dataSource.setJdbcUrl(dbUrl);
        dataSource.setMaxPoolSize(1);
        dataSource.setMinPoolSize(1);
        dataSource.setInitialPoolSize(1);
        txManager.setDataSource(dataSource);
        jdbcTemplate.setDataSource(dataSource);
        return jdbcTemplate;
    }
}
