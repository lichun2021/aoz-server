package com.camelgames.royalwarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.google.common.collect.Lists;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class LoadRoyalWarActivityEvent extends RoyalScheduleEvent {

    @Override
    public void exec() {
        LoggerService.debug("LoadRoyalWarActivityEvent start before...");
        if (RoyalService.instance.isMinBattleServerId()) {
            LoggerService.debug("LoadRoyalWarActivityEvent start...");
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
            List<ActivityBaseConf> baseList = loadAllianceRaceActivity(dbTool);
            for (ActivityBaseConf conf : baseList) {
                if (!conf.isValid()) {
                    continue;
                }
                Document xmlData = getConfigData(dbTool, conf.getId());
                if (xmlData != null) {
                    conf.setXml(xmlData);
                    RoyalWarActivityConf actConf = new RoyalWarActivityConf(conf);
                    RoyalService.instance.createWar(actConf);
//                    RoyalService.instance.createRWExploreAct(actConf);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private List<ActivityBaseConf> loadAllianceRaceActivity(JdbcDBTool dbTool) {
        return (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query("select *, 1 as enable from activity where type=? and status=1",
                new Object[] { ActivityType.RoyalWar.id() }, new ResultSetExtractor() {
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
