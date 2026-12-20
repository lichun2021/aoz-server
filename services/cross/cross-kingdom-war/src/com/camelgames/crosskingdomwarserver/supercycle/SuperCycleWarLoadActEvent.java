package com.camelgames.crosskingdomwarserver.supercycle;

import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEvent;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class SuperCycleWarLoadActEvent extends ScheduleEvent {

    public SuperCycleWarLoadActEvent() {
        super(Time.Minute);
    }

    @Override
    public void exec() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
            return;
        try {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
            List<ActivityBaseConf> baseList = this.loadCombineRealmActivity(dbTool);
            for (ActivityBaseConf conf : baseList) {
                Document xmlData = getConfigData(dbTool, conf.getId());
                if (xmlData != null) {
                    conf.setXml(xmlData);
                    SuperCycleActivityConf actConf = new SuperCycleActivityConf(conf);
                    List<Integer> realms = dbTool.getJdbcTemplate().queryForList(
                            "SELECT m.server_id FROM activity_server m WHERE m.activity_id=? AND m.enable=1"
                            + " AND NOT EXISTS (SELECT 1 FROM activity_server s JOIN activity a ON s.activity_id=a.id"
                            + " WHERE s.server_id=m.server_id AND s.enable=1 AND a.id<>m.activity_id AND a.type=1087"
                            + " AND a.status=1 AND a.scrap=0 AND a.begin_time<? AND a.end_time>?)",
                            new Object[]{conf.getId(),conf.getEndTime()*1000L,conf.getBeginTime()*1000L},Integer.class);
                    if (!realms.isEmpty()) SuperCycleWarService.instance.checkWar(actConf, realms);
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error {}", e);
        } finally {
            ScheduleEventManager.instance.submit(new SuperCycleWarLoadActEvent());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private List<ActivityBaseConf> loadCombineRealmActivity(JdbcDBTool dbTool) {
        return (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query("SELECT a.*,d.enable FROM activity a JOIN activity_data d ON d.activity_id=a.id"
                + " WHERE a.type=? AND a.visible=1 AND a.status=1 AND a.scrap=0 AND d.enable=1"
                + " AND a.begin_time<=? AND a.end_time>?", new Object[] { ActivityType.SuperCycle.id(), Time.nowLong(), Time.nowLong() }, new ResultSetExtractor() {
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

    private Document getConfigData(JdbcDBTool dbTool, long activityId) {
        String sql = "select xml_data from activity_data where activity_id=? and enable=1";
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

}
