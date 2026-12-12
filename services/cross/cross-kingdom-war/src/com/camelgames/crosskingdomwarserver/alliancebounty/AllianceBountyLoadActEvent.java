package com.camelgames.crosskingdomwarserver.alliancebounty;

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
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AllianceBountyLoadActEvent extends ScheduleEvent {
    
    public AllianceBountyLoadActEvent() {
        super(Time.Minute * 5);
    }

    @Override
    public void exec() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
            return;
        try {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
            List<ActivityBaseConf> baseList = this.loadActivity(dbTool);
            for (ActivityBaseConf conf : baseList) {
                Document xmlData = getConfigData(dbTool, conf.getId());
                if (xmlData != null) {
                    conf.setXml(xmlData);
                    AllianceBountyActivityConf actConf = new AllianceBountyActivityConf();
                    actConf.setBase(conf);
                    actConf.init();
                    AllianceBountyMatchService.instnace.checkMatch(actConf);
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error {}", e);
        } finally {
            ScheduleEventManager.instance.submit(new AllianceBountyLoadActEvent());
        }
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    @SuppressWarnings("unchecked")
    private List<ActivityBaseConf> loadActivity(JdbcDBTool dbTool) {
        return (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query("select *, 1 as enable from activity where type=?", new Object[] { ActivityType.AllianceBounty.id() }, new ResultSetExtractor() {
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
}
