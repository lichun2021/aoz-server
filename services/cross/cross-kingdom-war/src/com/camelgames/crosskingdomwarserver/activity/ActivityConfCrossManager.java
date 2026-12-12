package com.camelgames.crosskingdomwarserver.activity;

import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf.ActivityTypeException;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ActivityConfCrossManager {

    public static ActivityConfCrossManager instance;
    private Map<Long, ActivityBaseConf> allConfMap = new ConcurrentHashMap<>(); // 所有活动集合

    public ActivityConfCrossManager() {
        instance = this;
    }

//    public void onBootstrap() {
//    }

    public void loadActivity(CommonActivityCrossManager manager, Object[] types) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
        loadActivityXML(manager, loadBaseConf(types, dbTool), dbTool);
    }

    private List<ActivityBaseConf> loadBaseConf(Object[] aids, JdbcDBTool dbTool) {
        String sql = "SELECT *, 1 AS `enable` FROM activity WHERE `type`= ? AND `status`=1";
        @SuppressWarnings("unchecked")
        List<ActivityBaseConf> baseConfList = (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query(sql, aids,
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<ActivityBaseConf> resList = Lists.newArrayList();
                        while (rs.next()) {
                            long id = rs.getLong("id");
                            String name = rs.getString("name");
                            ActivityBaseConf conf = new ActivityBaseConf();
                            try {
                                conf.processRow(rs);
                            } catch (ActivityTypeException e) {
                                int type = rs.getInt("type");
                                LoggerService.error("load activity error, id={}, can not find activityType={}", id, type);
                                continue;
                            } catch (Exception e) {
                                LoggerService.error("load activity error, id=" + id + " name:" + name, e);
                                continue;
                            }
                            resList.add(conf);
                        }
                        return resList;
                    }
                });
        return baseConfList;
    }

    private void loadActivityXML(CommonActivityCrossManager manager, List<ActivityBaseConf> baseConfList, JdbcDBTool dbTool) {
        Map<Long, ActivityBaseConf> newAllMap = new ConcurrentHashMap<>();
        for (int i = 0; i < baseConfList.size(); i++) {
            ActivityBaseConf baseConf = baseConfList.get(i);
            if (allConfMap.containsKey(baseConf.getId())) {
                if (allConfMap.get(baseConf.getId()).getLastChangeTime() == baseConf.getLastChangeTime()) {
                    newAllMap.put(baseConf.getId(), allConfMap.get(baseConf.getId()));
                    continue;
                }
            }
            Document xmlData = getConfigData(baseConf.getId(), dbTool);
            if (xmlData == null) {
                LoggerService.error("load activity " + baseConf.getId() + " error, remove act config.");
                continue;
            }
            baseConf.setXml(xmlData);
            CommonActivityConf conf = manager.createConf(baseConf);
            conf.setBase(baseConf);
            conf.init();
            manager.addToManager(conf);
            newAllMap.put(baseConf.getId(), baseConf);
            LoggerService.debug("load activity " + baseConf.getId() + " success.");
        }
        allConfMap = newAllMap;
    }

    private Document getConfigData(long activityId, JdbcDBTool dbTool) {
        String sql = "select xml_data from activity_data where activity_id=?";
        String xmlData = (String) dbTool.getJdbcTemplate().query(sql, new Object[]{activityId}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                String xml = null;
                while (rs.next()) {
                    Blob b = rs.getBlob("xml_data");
                    try {
                        xml = new String(b.getBytes(1, (int) b.length()), "utf-8");
                    } catch (Exception e) {
                        LoggerService.error("Convert bolb data to String data error, ", e);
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
