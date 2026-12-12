package com.camelgames.survialwarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityServerConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalMatchService;
import com.camelgames.survialwarserver.service.SurvivalService;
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

public class LoadSurvivalWarActivityEvent extends SurvivalScheduleEvent {

    @Override
    public void exec() {
        if (SurvivalService.instance.isMinBattleServerId()) {
            LoggerService.debug("LoadSurvivalWarActivityEvent start...");
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
            // JdbcDBTool ssoDbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("ssoDbTool");
            int now = Time.nowInt();
            List<ActivityBaseConf> baseList = loadSurvivalActivity(dbTool);
            for (ActivityBaseConf conf : baseList) {
                if(now > conf.getBeginTime()- Time.Hour && now < conf.getEndTime()) {
                	Document xmlData = getConfigData(dbTool, conf.getId());
                    if (xmlData != null) {
                        conf.setXml(xmlData);
                        SurvivalWarActivityConf actConf = new SurvivalWarActivityConf(conf);
                        // SurvivalWarService.instance.fillConfMap(actConf);
                        LoggerService.debug("LoadSurvivalWarActivityEvent actId:{}", actConf.getId());
                        @SuppressWarnings("unchecked")
                        List<Integer> serverIds = dbTool.getJdbcTemplate().queryForList("select distinct server_id from activity_server where activity_id=" + actConf.getId() + " and enable=1 and server_id>=0", Integer.class);
                        SurvivalService.instance.createSurvivalAct(actConf, serverIds);
                        SurvivalAct act = SurvivalService.instance.findSurvivalAct(actConf.getId());
                        //第一次初始化活动 第一轮
                        if (act.getInitTime() == 0) {
                            boolean allServerInit = true;
                            for (int serverId : serverIds) {
                                SurvivalActServer svr = SurvivalService.instance.findSurvivalActServer(act.getActId(), serverId);
                                if (svr == null || svr.getInitTime() == 0) {
                                    allServerInit = false;
                                    LoggerService.debug("LoadSurvivalWarActivityEvent server not init serverId:{}", serverId);
                                    break;
                                }
                            }
                            if (allServerInit) {
                                act.setInitTime(Time.nowLong());
                                SurvivalService.instance.update(act);
                            }
                        }
                        //调时阶段结束，并且还没有匹配
                        if (act.inPrepareTime() && act.getMatchTime() < act.getChooseTime() && act.getRound() <= act.getMaxRound()) {
                            SurvivalMatchService.instance.doMatch(act);
                            act.setMatchTime(Time.nowLong());
                            SurvivalService.instance.update(act);
                        }
                        //等待下一轮 重新更新SurvivalAct 重新匹配
                        if (act.afterEndView() && act.getRound() < act.getMaxRound()) {
                            long beginTime = act.getEndviewTime();
                            act.setChooseTime(beginTime);
                            act.setPrepareTime(act.getChooseTime() + actConf.getDays1() * Time.Day);
                            act.setFightTime(act.getPrepareTime() + actConf.getDays2() * Time.Day);
                            act.setFightEndTime(act.getFightTime() + actConf.getDays3() * Time.Day);
                            act.setEndviewTime(act.getFightEndTime() + actConf.getDays4() * Time.Day);
                            act.setRound(Math.min(act.getRound() + 1, act.getMaxRound()));
                            SurvivalService.instance.update(act);
                        }
                    }
                }
                
            }
        }
    }


    private List<ActivityBaseConf> loadSurvivalActivity(JdbcDBTool dbTool) {
        return (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query("select *, 1 as enable from activity where type=? and status=1", new Object[] { ActivityType.SurvivalWar.id() },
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

    public String getId() {
        return this.getClass().getSimpleName();
    }

}
