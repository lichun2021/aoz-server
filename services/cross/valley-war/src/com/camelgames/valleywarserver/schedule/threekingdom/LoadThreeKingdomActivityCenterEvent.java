package com.camelgames.valleywarserver.schedule.threekingdom;

import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityServerConf;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.schedule.ScheduleEvent;
import com.camelgames.valleywarserver.schedule.ScheduleEventManager;
import com.camelgames.valleywarserver.service.LoggerService;
import com.camelgames.valleywarserver.service.ValleywarSystemConfigService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomCenterService;
import com.google.common.collect.Lists;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

public class LoadThreeKingdomActivityCenterEvent extends ScheduleEvent {

    public LoadThreeKingdomActivityCenterEvent(int dividendNum) {
        super(Time.Minute / dividendNum );

    }

    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
            JdbcDBTool ssoDbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("ssoDbTool");
            List<ActivityBaseConf> baseList = loadAllianceRaceActivity(dbTool);
            for (ActivityBaseConf conf : baseList) {
                if (!conf.isValid()) {
                    continue;
                }
                Document xmlData = getConfigData(dbTool, conf.getId());
                if (xmlData != null) {
                    conf.setXml(xmlData);
                    ThreeKingdomActivityConf actConf = new ThreeKingdomActivityConf(conf);
                    ThreeKingdomCenterService.instance.fillConfMap(actConf);
                    LoggerService.debug("LoadThreeKingdomActivityEvent ", actConf.getId());
                    @SuppressWarnings("unchecked")
                    List<Integer> serverIds = dbTool.getJdbcTemplate().queryForList("select distinct server_id from activity_server where activity_id=" + actConf.getId()
                            + " and enable=1 and server_id>=0", Integer.class);

                    @SuppressWarnings("unchecked")
                    List<Integer> notMergeServerIds = ssoDbTool.getJdbcTemplate().queryForList("select host_id from server_info where host_id>=0", Integer.class);
                    if (!notMergeServerIds.containsAll(serverIds)) {
                        LoggerService.debug("act {} server merge error", actConf.getId());
                        continue;
                    }

                    if (actConf.getServerGroupMap().size() == 0) {
                        continue;
                    }

                    for (List<Integer> servers : actConf.getServerGroupMap().values()) {
                        /*
                        //TODO:正式的时候要打开
                           if (actConf.getTop60() * servers.size() + actConf.getLast21() != actConf.getAlliSize()) {
                            LoggerService.debug("act {} server num error actConf.getAlliSize() {} actConf.getTop60() {} ,serverIds.size() {}, actConf.getLast21():{}",
                                    actConf.getId(), actConf.getAlliSize(), actConf.getTop60(),actConf.getLast21(), servers.size());
                            break;
                        }*/
                        for (int server : servers) {
                            if (!serverIds.contains(server)) {
                                LoggerService.debug("act {} server error not server {}  ,serverIds.size() {}", actConf.getId(), server, servers.size());
                                break;
                            }
                        }
                    }

                    ThreeKingdomCenterService.instance.createThreeKindomAct(actConf, serverIds);
                }
            }
        } catch (Throwable e) {
            LoggerService.error("load activity db error", e);
        } finally {
            ScheduleEventManager.instance.submit(new LoadThreeKingdomActivityCenterEvent(ValleywarSystemConfigService.instance.getRefreshDebugRadio()));
        }
    }

    @SuppressWarnings("unchecked")
    private List<ActivityBaseConf> loadAllianceRaceActivity(JdbcDBTool dbTool) {
        return (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query("select *, 1 as enable from activity where type=? and status=1", new Object[] { ActivityType.ThreeKingdom.id() },
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<ActivityBaseConf> list = Lists.newArrayList();
                        while (rs.next()) {
                            long id = rs.getLong("id");
                            String name = rs.getString("name");
                            ActivityBaseConf conf = new ActivityBaseConf();
                            try {
                                conf.processRow(rs);
                            } catch (Exception e) {
                                LoggerService.error("load activity error, id=" + id + " name:" + name, e);
                                continue;
                            }
                            list.add(conf);
                        }
                        return list;
                    }
                });
    }

    @SuppressWarnings({ "unused", "unchecked" })
    private List<ActivityServerConf> loadActivityServers(JdbcDBTool dbTool) {
        return (List<ActivityServerConf>) dbTool.getJdbcTemplate().query("select * from activity_server", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<ActivityServerConf> list = Lists.newArrayList();
                while (rs.next()) {
                    ActivityServerConf conf = new ActivityServerConf();
                    try {
                        conf.processRow(rs);
                    } catch (Exception e) {
                        LoggerService.error("load activity server error ", e);
                        continue;
                    }
                    list.add(conf);
                }
                return list;
            }
        });
    }

    private Document getConfigData(JdbcDBTool dbTool, long activityId) {
        String sql = "select xml_data from activity_data where activity_id=?";
        String xmlData = (String) dbTool.getJdbcTemplate().query(sql, new Object[] { activityId }, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                String xml = null;
                while (rs.next()) {
                    Blob b = rs.getBlob("xml_data");
                    try {
                        xml = new String(b.getBytes(1, (int) b.length()), "utf-8");
                    } catch (Exception e) {
                    }
                }
                return xml;
            }
        });
        if (xmlData == null) {
            LoggerService.error("load activity=" + activityId + " get document is null.");
            return null;
        } else {
            try {
                Document document = DocumentHelper.parseText(xmlData);
                return document;
            } catch (DocumentException e) {
                LoggerService.error("load activity=" + activityId + "  from xml to doc error.", e);
            }

        }

        return null;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
