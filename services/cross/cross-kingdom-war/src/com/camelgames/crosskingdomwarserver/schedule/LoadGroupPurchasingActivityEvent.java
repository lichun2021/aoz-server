package com.camelgames.crosskingdomwarserver.schedule;

import com.camelgames.crosskingdomwarserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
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

public class LoadGroupPurchasingActivityEvent extends ScheduleEvent {

    public LoadGroupPurchasingActivityEvent() {
        super(Time.Minute);
    }
    
    @Override
    public void exec() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
            return;
        try {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
            JdbcDBTool ssoDbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("ssoDbTool");
            List<ActivityBaseConf> baseList = this.loadActivity(dbTool);
            
            for (ActivityBaseConf baseConf : baseList) {
                if (baseConf.isFinished()) {
                    continue;
                }
                Document xmlData = getConfigData(dbTool, baseConf.getId());
                if (xmlData != null) {
                    baseConf.setXml(xmlData);
                    GroupPurchasingActivityConf conf = new GroupPurchasingActivityConf();
                    conf.setBase(baseConf);
                    conf.init();
                    GroupPurchasingService.instance.fillConfMap(conf);
                    @SuppressWarnings("unchecked")
                    List<Integer> serverIds = dbTool.getJdbcTemplate().queryForList("select distinct server_id from activity_server where activity_id=" + conf.getBase().getId()
                            + " and enable=1 and server_id>=0", Integer.class);

                    @SuppressWarnings("unchecked")
                    List<Integer> notMergeServerIds = ssoDbTool.getJdbcTemplate().queryForList("select host_id from server_info where host_id>=0", Integer.class);
                    if (!notMergeServerIds.containsAll(serverIds)) {
                        LoggerService.debug("act {} server merge error", conf.getBase().getId());
                        continue;
                    }

                    if (conf.getServerGroupMap().size() == 0) {
                        continue;
                    }
                    
                    GroupPurchasingService.instance.createGroupPurchasing(conf, serverIds);
                }
            }
            
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error {}", e);
        } finally {
            ScheduleEventManager.instance.submit(new LoadGroupPurchasingActivityEvent());
        }
    }
    
    @SuppressWarnings("unchecked")
    private List<ActivityBaseConf> loadActivity(JdbcDBTool dbTool) {
        return (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query("select *, 1 as enable from activity where type=? and status=1", new Object[] { ActivityType.GroupPurchasing.id() },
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
