package com.camelgames.slg.gmtools;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Properties;

import org.springframework.jdbc.core.JdbcTemplate;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.simba.athena.amazonaws.auth.BasicSessionCredentials;
import com.simba.athena.jdbc.DataSource;

public class AthenaJDBCManager {
    public static AthenaJDBCManager instance = null;
    String awsAccessKeyId = "REDACTED_AWS_ACCESS_KEY_ID";
    String awsScretAccessKey = "REDACTED_AWS_SECRET_ACCESS_KEY";
    String s3OutputLocation = "s3://aws-athena-query-results-848575739643-us-west-2/";
    String logPath = "/data/log/";
    String logLevel = "6";
    String region = "us-west-2";
    private static String driverClass = "com.simba.athena.jdbc.Driver";
    private JdbcTemplate jdbcTemplate = null;

    public AthenaJDBCManager() {
        if (instance == null)
            instance = this;
    }

    private Connection connectViaDM() throws Exception {
        String connectUrl = "jdbc:awsathena://athena." + region + ".amazonaws.com:443;";
        Connection connection = null;
        Class.forName(driverClass);
        Properties info = new Properties();
        info.put("UID", awsAccessKeyId);
        info.put("PWD", awsScretAccessKey);
        info.put("S3OutputLocation", s3OutputLocation);
        info.put("LogPath", logPath);
        info.put("LogLevel", logLevel);
        connection = DriverManager.getConnection(connectUrl, info);
        return connection;
    }

    public JdbcTemplate getJdbcTemplate() throws Exception {
        if (this.jdbcTemplate == null) {
            String connectUrl = "jdbc:awsathena://athena." + region + ".amazonaws.com:443;UID=" + awsAccessKeyId + ";PWD=" + awsScretAccessKey + ";S3OutputLocation=" + s3OutputLocation + ";LogPath="
                    + logPath + ";LogLevel=" + logLevel + ";";
            Class.forName(driverClass);
            DataSource dataSource = new com.simba.athena.jdbc.DataSource();
            dataSource.setURL(connectUrl);
            jdbcTemplate = new JdbcTemplate(dataSource);
        }
        return jdbcTemplate;
    }

    public void testQuery(String sql) {
        Connection conn = null;
        Statement statement = null;
        try {
            Class.forName(driverClass);
            conn = connectViaDM();

            statement = conn.createStatement();
            ResultSet rs = statement.executeQuery(sql);
            while (rs.next()) {
                String name = rs.getString("tab_name");
                System.out.println("Name: " + name);
            }
            rs.close();
            conn.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (statement != null)
                    statement.close();
            } catch (Exception ex) {
            }
            try {
                if (conn != null)
                    conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        System.out.println("Finished connectivity test.");
    }

    public class CustomSessionCredentialsProvider implements AWSCredentialsProvider {
        private BasicSessionCredentials m_credentials;

        public CustomSessionCredentialsProvider(String awsAccessKey, String awsSecretKey, String sessionToken) {
            m_credentials = new BasicSessionCredentials(awsAccessKey, awsSecretKey, sessionToken);
        }

        @Override
        public AWSCredentials getCredentials() {
            return m_credentials;
        }

        @Override
        public void refresh() {
        }
    }

    public static void main(String[] args){
        AthenaJDBCManager manager = new AthenaJDBCManager();
       // manager.testQuery("show tables in helloworld");
        try {
            JdbcTemplate dbTool = manager.getJdbcTemplate();
            List<String> warIds = dbTool.queryForList("show tables in helloworld", String.class);
            for(String n:warIds){
                System.out.println(n);
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
    }

    public void setAwsAccessKeyId(String awsAccessKeyId) {
        this.awsAccessKeyId = awsAccessKeyId;
    }

    public void setAwsScretAccessKey(String awsScretAccessKey) {
        this.awsScretAccessKey = awsScretAccessKey;
    }

    public void setS3OutputLocation(String s3OutputLocation) {
        this.s3OutputLocation = s3OutputLocation;
    }

    public void setLogPath(String logPath) {
        this.logPath = logPath;
    }

    public void setLogLevel(String logLevel) {
        this.logLevel = logLevel;
    }

    public void setRegion(String region) {
        this.region = region;
    }
    
}
