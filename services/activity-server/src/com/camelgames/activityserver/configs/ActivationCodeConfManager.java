package com.camelgames.activityserver.configs;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.thread.NamedThreadFactory;
import com.camelgames.tools.ApplicationBeanFactory;

public class ActivationCodeConfManager {
    public static ActivationCodeConfManager instance = new ActivationCodeConfManager();
    private ScheduledExecutorService service;
    private static long reload_activity_time = 300;
    JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
    CopyOnWriteArrayList<ActivationCodeTypeConf> typeConfList = new CopyOnWriteArrayList();
    // 台湾特殊批次激活码
    public static final int taiwan_sell_code = 9999;

    public void start() {
        reloadConf();
        service = Executors.newSingleThreadScheduledExecutor(new NamedThreadFactory("ActivationCodeConfManager"));
        service.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                reloadConf();
            }
        }, reload_activity_time, reload_activity_time, TimeUnit.SECONDS);

    }

    private void reloadConf() {
        try {
            String sql = "select * from code_type";
            List<ActivationCodeTypeConf> list = (List<ActivationCodeTypeConf>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<ActivationCodeTypeConf> resList = new ArrayList<ActivationCodeTypeConf>();
                    while (rs.next()) {
                        ActivationCodeTypeConf conf = new ActivationCodeTypeConf(rs);
                        resList.add(conf);
                    }
                    return resList;
                }
            });
            typeConfList = new CopyOnWriteArrayList<ActivationCodeTypeConf>(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ActivationCodeTypeConf getConfByType(int codeType) {
        for (ActivationCodeTypeConf conf : typeConfList) {
            if (conf.getCodeType() == codeType) {
                return conf;
            }
        }
        return null;
    }

}
