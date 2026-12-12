package com.camelgames.slg.gmtools;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.Tuple;
import redis.clients.jedis.exceptions.JedisConnectionException;

import com.camelgames.slg.gmtools.alert.SmsAlert;
import com.camelgames.slg.gmtools.bean.configs.Server;

public class ResourceMonitor {
    public class MonitorItem {
        public int serverId;
        public int alertMojo;
        public int alertTopMojo;
        public int alertStone;
        public int alertTopStone;
        public int sampleCount;
        public String phoneNumber;
        Jedis client;
        public Set<Tuple> mojoSet;
        public Set<Tuple> stoneSet;
    }

    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    int interval = 300;
    JdbcTemplate jdbcTemplate;
    public static ResourceMonitor instance;
    SmsAlert alert;
    List<MonitorItem> monitorItems = new ArrayList<MonitorItem>();

    public ResourceMonitor() {
        instance = this;
    }

    public void init() {
        loadConfig();

        executor.scheduleWithFixedDelay(new Runnable() {

            @Override
            public void run() {
                // synchronized (monitorItems)
                {
                    for (MonitorItem monitorItem : monitorItems) {
                        Server server = (Server) StorageService.instance.getResource(monitorItem.serverId);
                        try {

                            monitorItem.mojoSet = monitorItem.client.zrevrangeWithScores("mojo_monitor", 0, monitorItem.sampleCount - 1);
                            monitorItem.stoneSet = monitorItem.client.zrevrangeWithScores("stone_monitor", 0, monitorItem.sampleCount - 1);
                            int mojoTotal = 0;
                            int stoneTotal = 0;
                            int mojoTop = 0;
                            int stoneTop = 0;
                            long mojoTopUserId = 0;
                            long stoneTopUserId = 0;
                            if (monitorItem.mojoSet != null) {
                                for (Tuple tuple : monitorItem.mojoSet) {
                                    mojoTotal += tuple.getScore();
                                    if (tuple.getScore() > mojoTop) {
                                        mojoTop = (int) tuple.getScore();
                                        mojoTopUserId = Long.parseLong(tuple.getElement());
                                    }
                                }
                            }
                            if (monitorItem.stoneSet != null) {
                                for (Tuple tuple : monitorItem.stoneSet) {
                                    stoneTotal += tuple.getScore();
                                    if (tuple.getScore() > stoneTop) {
                                        stoneTop = (int) tuple.getScore();
                                        stoneTopUserId = Long.parseLong(tuple.getElement());
                                    }
                                }
                            }
                            if (!StringUtils.isEmpty(monitorItem.phoneNumber)) {
                                if (monitorItem.alertMojo > 0 && mojoTotal / monitorItem.sampleCount > monitorItem.alertMojo) {
                                    try {
                                        alert.alert(monitorItem.phoneNumber, server.getName() + " abnormal mojo, average of top " + monitorItem.sampleCount + " is " + mojoTotal
                                                / monitorItem.sampleCount);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                                if (monitorItem.alertStone > 0 && stoneTotal / monitorItem.sampleCount > monitorItem.alertStone) {
                                    try {
                                        alert.alert(monitorItem.phoneNumber, server.getName() + " abnormal stone, average of top " + monitorItem.sampleCount + " is " + stoneTotal
                                                / monitorItem.sampleCount);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                                if (monitorItem.alertTopMojo > 0 && mojoTop > monitorItem.alertTopMojo) {
                                    try {
                                        alert.alert(monitorItem.phoneNumber, server.getName() + " abnormal mojo, top 1 is " + mojoTop + ", id is " + mojoTopUserId);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                                if (monitorItem.alertTopStone > 0 && stoneTop > monitorItem.alertTopStone) {
                                    try {
                                        alert.alert(monitorItem.phoneNumber, server.getName() + " abnormal stone, top 1 is " + stoneTop + ", id is " + stoneTopUserId);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                        } catch (JedisConnectionException e) {
                            monitorItem.client = new Jedis(server.getRedisUrl().split(":")[0], Integer.parseInt(server.getRedisUrl().split(":")[1]), 10000);
                            monitorItem.client.connect();
                            e.printStackTrace();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }, 0, interval, TimeUnit.SECONDS);
    }

    private void loadConfig() {
        for (MonitorItem item : monitorItems) {
            if (item.client.isConnected()) {
                item.client.disconnect();
            }
        }
        monitorItems.clear();
        jdbcTemplate.query("select server_id, alert_mojo, alert_stone, alert_top_mojo, alert_top_stone, sms_phone_number, sample_count from resource_monitor", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    MonitorItem item = new MonitorItem();
                    item.serverId = rs.getInt("server_id");
                    item.alertMojo = rs.getInt("alert_mojo");
                    item.alertStone = rs.getInt("alert_stone");
                    item.alertTopMojo = rs.getInt("alert_top_mojo");
                    item.alertTopStone = rs.getInt("alert_top_stone");
                    item.phoneNumber = rs.getString("sms_phone_number");
                    item.sampleCount = rs.getInt("sample_count");
                    Server server = (Server) StorageService.instance.getResource(item.serverId);
                    item.client = new Jedis(server.getRedisUrl().split(":")[0], Integer.parseInt(server.getRedisUrl().split(":")[1]), 10000);
                    item.client.connect();
                    monitorItems.add(item);
                }
                return null;
            }
        });
    }

    public void addMonitorItem(MonitorItem item) {
        jdbcTemplate.update("insert resource_monitor(server_id, sample_count, alert_mojo, alert_stone, alert_top_mojo, alert_top_stone, sms_phone_number) value(?,?,?,?,?,?,?)", new Object[] {
                item.serverId, item.sampleCount, item.alertMojo, item.alertStone, item.alertTopMojo, item.alertTopStone, item.phoneNumber });
        loadConfig();
    }

    public void saveConfig() {
        for (MonitorItem item : monitorItems) {
            if (item.client.isConnected()) {
                item.client.disconnect();
            }
            jdbcTemplate.update("update resource_monitor set sample_count=?, alert_mojo=?, alert_stone=?, alert_top_mojo=?, alert_top_stone=?, sms_phone_number=?  where server_id=? ", new Object[] {
                    item.sampleCount, item.alertMojo, item.alertStone, item.alertTopMojo, item.alertTopStone, item.phoneNumber, item.serverId });
            item.client.connect();
        }

    }

    public List<MonitorItem> getMonitorItems() {
        return monitorItems;
    }

    public void setMonitorItems(List<MonitorItem> monitorItems) {
        this.monitorItems = monitorItems;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public SmsAlert getAlert() {
        return alert;
    }

    public void setAlert(SmsAlert alert) {
        this.alert = alert;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

}
