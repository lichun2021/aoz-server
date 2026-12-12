package com.camelgames.crosskingdomwarserver.supercarnival;

import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalIndependentActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * 匹配独立跨服激战
 * 
 * 第一个版本是采用配置方式手动匹配
 * 
 * 后续改成基于数据库的数据自动匹配
 */
public class SuperCarnivalIndependentLoadActEvent extends ScheduleEvent {

    public SuperCarnivalIndependentLoadActEvent() {
        super(Time.Minute);
    }

    @Override
    public void exec() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer()) {
            return;
        }
        SuperCarnivalIndependentMatchService.instance.createWeekWars();
        ScheduleEventManager.instance.submit(new SuperCarnivalIndependentLoadActEvent());
    }

    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new SuperCarnivalIndependentLoadActEvent());
        super.onFailed(e);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    /**
     * 基于活动配置生成战斗的实现，已经被废弃
     */
    @Deprecated
    private void createWarByConf() {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
        List<ActivityBaseConf> baseList = this.loadCombineRealmActivity(dbTool);
        List<SuperCarnivalIndependentActivityConf> confList = new ArrayList<SuperCarnivalIndependentActivityConf>();
        for (ActivityBaseConf conf : baseList) {
            Document xmlData = getConfigData(dbTool, conf.getId());
            if (xmlData != null) {
                conf.setXml(xmlData);
                confList.add(new SuperCarnivalIndependentActivityConf(conf));
            }
        }
        if (confList.size() > 1) {
            //设计的时候只支持在同一时刻，只能有一个合法的独立跨服激战活动存在，否则会容易出现冲突或者其他不可预料的事情
            LoggerService.error("find more than 1 valid SuperCarnivalIndependent activity! id1={}, id2={}, count={}", confList.get(0).getId(),
                    confList.get(1).getId(), confList.size());
        } else if (confList.size() > 0) {
            SuperCarnivalIndependentMatchService.instance.checkWar(confList.get(0));
        }
    }

    private List<ActivityBaseConf> loadCombineRealmActivity(JdbcDBTool dbTool) {
        return (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query(
                "select *, 1 as enable from activity where type=? and (? between begin_time and end_time)",
                new Object[] { ActivityType.SuperCarnivalIndependent.id(), Time.nowLong() }, new ResultSetExtractor() {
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
