package com.camelgames.activityserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.activityserver.bean.ActivityBaseConf;
import com.camelgames.activityserver.bean.CrossRemoteCycleActServer;
import com.camelgames.activityserver.bean.CrossRemoteCycleActServerGroup;
import com.camelgames.activityserver.bean.CrossRemoteCycleActState;
import com.camelgames.activityserver.thread.CheckCrossCycleRankActStatusEvent;
import com.camelgames.activityserver.thread.ScheduleEventManager;
import com.camelgames.storage.mysql.JdbcDBTool;

public class CrossCycleGroupActivityService {
    private static int cross_cycle_group_act_type = 1038;
    private static final int cross_cycle_act_Day = 7;
    private static final int day_time = 3600 * 24;
    private static final int cross_cycle_act_time = cross_cycle_act_Day * day_time;
    private static final int cross_cycle_time = 6 * cross_cycle_act_Day * day_time;
    private static final int group_server_count = 5;
    public static CrossCycleGroupActivityService instance;
    JdbcDBTool dbTool;
    List<ActivityBaseConf> allConfigList = new ArrayList<ActivityBaseConf>();

    public CrossCycleGroupActivityService() {
        instance = this;

    }

    public void init() {
        loadCrossCycleActivity();
        CheckAllActivity();
        ScheduleEventManager.instance.submitatFixedRate(new CheckCrossCycleRankActStatusEvent(), 3600 * 1000, 3600 * 1000);

    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    @SuppressWarnings("unchecked")
    public void loadCrossCycleActivity() {
        String sql = "select * from activity act  where act.scrap = 0 and act.type = " + cross_cycle_group_act_type + " and status =1";
        List<ActivityBaseConf> list = (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<ActivityBaseConf> resList = new ArrayList<ActivityBaseConf>();
                while (rs.next()) {
                    long id = rs.getLong("id");
                    String name = rs.getString("name");
                    ActivityBaseConf conf = new ActivityBaseConf();
                    try {
                        conf.processRow(rs);
                    } catch (Exception e) {
                        LoggerService.logError("load activity error, id=" + id + " name:" + name, e);
                        continue;
                    }
                    if (conf.isValid()) {
                        resList.add(conf);
                    }

                }
                return resList;
            }

        });
        allConfigList = list;

        LoggerService.debug("load all activity finished size=" + allConfigList.size());

    }

    @SuppressWarnings("unchecked")
    public List<CrossRemoteCycleActState> getActStates(long actId) {
        String sql = "select * from " + CrossRemoteCycleActState.EntryTableName + " where activity_id=?";
        List<CrossRemoteCycleActState> list = (List<CrossRemoteCycleActState>) dbTool.getJdbcTemplate().query(sql, new Object[] { actId }, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<CrossRemoteCycleActState> resList = new ArrayList<CrossRemoteCycleActState>();
                while (rs.next()) {

                    CrossRemoteCycleActState conf = new CrossRemoteCycleActState();
                    try {
                        conf.processRow(rs);
                    } catch (Exception e) {
                        LoggerService.logError("load CrossRemoteCycleActState error", e);
                        continue;
                    }
                    resList.add(conf);

                }
                return resList;
            }

        });

        return list;
    }

    public List<CrossRemoteCycleActServer> getActServers(CrossRemoteCycleActState state) {
        String sql = "select * from " + CrossRemoteCycleActServer.EntryTableName + " where activity_id=? and num = ? and state_id=?";
        @SuppressWarnings("unchecked")
        List<CrossRemoteCycleActServer> list = (List<CrossRemoteCycleActServer>) dbTool.getJdbcTemplate().query(sql, new Object[] { state.getActivityId(), state.getNum(), state.getId() },
                new ResultSetExtractor() {

                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<CrossRemoteCycleActServer> resList = new ArrayList<CrossRemoteCycleActServer>();
                        while (rs.next()) {

                            CrossRemoteCycleActServer conf = new CrossRemoteCycleActServer();
                            try {
                                conf.processRow(rs);
                            } catch (Exception e) {
                                LoggerService.logError("load CrossRemoteCycleActServer error", e);
                                continue;
                            }
                            resList.add(conf);

                        }
                        return resList;
                    }

                });

        return list;
    }

    public void CheckAllActivity() {
        for (ActivityBaseConf conf : this.allConfigList) {

            checkCrossCycleActivityStatus(conf);

        }

    }

    private void checkCrossCycleActivityStatus(ActivityBaseConf conf) {
        int beginTime = conf.getBeginTime();
        int monday = this.getMondayTime(beginTime);
        List<CrossRemoteCycleActState> stateList = getActStates(conf.getId());
        checkAndUpdateCrossCycleActivityStatus(conf, 0, stateList, monday);
        checkAndUpdateCrossCycleActivityStatus(conf, 1, stateList, monday);
    }

    private void checkAndUpdateCrossCycleActivityStatus(ActivityBaseConf conf, int cycleType, List<CrossRemoteCycleActState> stateList, int baseTime) {
        CrossRemoteCycleActState state = null;
        for (CrossRemoteCycleActState st : stateList) {
            if (st.getCycleType() == cycleType) {
                state = st;
            }
        }
        if (state == null) {
            state = new CrossRemoteCycleActState();
            state.setBaseTime(baseTime + (cycleType * cross_cycle_act_time));
            state.setStartTime(state.getBaseTime());
            state.setActivityId(conf.getId());
            state.setCycleType(cycleType);
            this.dbTool.save(state);
        }
        int currentTimeInt = (int) (System.currentTimeMillis() / 1000);
        int startTime = getMondayTime(state.getStartTime());
        // 初始或结束后一天生成下一周期
        if (state.getBaseTime() == startTime || currentTimeInt > startTime + cross_cycle_act_time + day_time) {
            state.setStatus(CrossRemoteCycleActState.init_status);
            state.setNum(state.getNum() + 1);
            while (state.getStartTime() <= currentTimeInt) {
                state.setStartTime(getMondayTime(state.getStartTime()) + cross_cycle_time);
            }
            dbTool.update(state);
        } else if (currentTimeInt < startTime && state.getStatus() == CrossRemoteCycleActState.init_status) {
            int lastTime = startTime - 6 * cross_cycle_act_time;
            // initgroup
            if (currentTimeInt > startTime - cross_cycle_act_time) {
                initGroup(state);
                state.setStatus(CrossRemoteCycleActState.group_status);
                dbTool.update(state);
            }

        }

    }

    private void initGroup(CrossRemoteCycleActState state) {
        List<CrossRemoteCycleActServer> serverList = getActServers(state);
        Collections.sort(serverList, new Comparator<CrossRemoteCycleActServer>() {
            @Override
            public int compare(CrossRemoteCycleActServer server1, CrossRemoteCycleActServer server2) {
                return new Integer(server1.getServer()).compareTo(new Integer(server1.getServer()));
            }
        });
        List<CrossRemoteCycleActServer> groupServers = new ArrayList<CrossRemoteCycleActServer>();
        for (int i = 0; i < serverList.size(); i++) {
            groupServers.add(serverList.get(i));
            if (groupServers.size() == group_server_count) {
                CrossRemoteCycleActServerGroup group = new CrossRemoteCycleActServerGroup();
                group.setActivityId(state.getActivityId());
                group.setNum(state.getNum());
                group.setStateId(state.getId());
                this.dbTool.save(group);
                for (CrossRemoteCycleActServer s : groupServers) {
                    s.setGroup(group.getId());
                    this.dbTool.update(s);
                }
                groupServers.clear();
            }
        }
    }

    private int getMondayTime(int time) {
        Calendar ca = java.util.GregorianCalendar.getInstance();
        long longtime = time;
        ca.setTimeInMillis(longtime * 1000);
        if (ca.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
            ca.add(Calendar.DATE, -1);
        }

        ca.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        return (int) (ca.getTimeInMillis() / 1000) / (24 * 3600) * (24 * 3600);
    }

}
