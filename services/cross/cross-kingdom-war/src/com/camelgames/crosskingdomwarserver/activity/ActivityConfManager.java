package com.camelgames.crosskingdomwarserver.activity;

import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ActivityConfManager {
    public static ActivityConfManager instance;
//    private List<Integer> types = Lists.newArrayList(ActivityType.Build.id());
    public List<ActivityManager> managerList = new ArrayList<ActivityManager>();
    private ConcurrentHashMap<ActivityType, ActivityManager> managerMap;

    public ActivityConfManager() {
        instance = this;
    }

    public void onBootstrap() {
        try {
            this.loadAllActivity();
        } catch (Throwable e) {
            LoggerService.error("activity conf manager onBootstrap error.", e);
        }
    }

    public void init() {
        managerMap = new ConcurrentHashMap<>();
        for (ActivityManager m : this.managerList) {
            managerMap.put(m.getType(), m);
        }
    }

    public void setManagerList(List<ActivityManager> managerList) {
        this.managerList = managerList;
    }

    public List<ActivityManager> getManagerList() {
        return managerList;
    }

    public List<Integer> getActivitType() {
        List<Integer> ret = Lists.newArrayList();
        for (ActivityManager m : managerList){
            ret.add(m.getType().id());
        }
        return ret;
    }

    public void loadAllActivity() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
            return;
        try {
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
            JdbcDBTool ssoDbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("ssoDbTool");
            List<ActivityBaseConf> baseList = this.loadActivity(dbTool);
            for (ActivityBaseConf baseConf : baseList) {
                if (!baseConf.isValid()) {
                    continue;
                }
                Document xmlData = getConfigData(dbTool, baseConf.getId());
                if (xmlData != null) {
                    baseConf.setXml(xmlData);
                    managerMap.get(baseConf.getType()).addActivityConf(baseConf, dbTool, ssoDbTool);
                }
            }
        } catch (Exception e) {
            LoggerService.error("ActivityConfManager loadAllActivity error", e);
        }
    }

    private List<ActivityBaseConf> loadActivity(JdbcDBTool dbTool) {
        return (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query("select *, 1 as enable from activity where type in (" + StringUtils.join(getActivitType(), ",") + ") and " +
                        "status=1", new Object[] {}, new ResultSetExtractor() {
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
                            LoggerService.debug("Load all activity " + conf.getId());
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
