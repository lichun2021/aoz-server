package com.camelgames.crosskingdomwarserver.alliancebounty;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBountyServer;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.google.common.collect.Lists;

public class AllianceBountyMatchService {
    public static AllianceBountyMatchService instnace = new AllianceBountyMatchService();
    JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
    
    public void onBootstrap() {
        ScheduleEventManager.instance.submit(new AllianceBountyLoadActEvent());
    }
    
    private void create(CrossAllianceBountyServer server) {
        SpaceWarService.instance.getStorageManager().create(server);
    }
    
    public void checkMatch(AllianceBountyActivityConf actConf) {
        if (actConf == null) {
            return;
        }
        if (!actConf.isValid()) {
            return;
        }
        long activityId = actConf.getBase().getId();
        boolean noMatch = dbTool.getJdbcTemplate().queryForInt("select count(*) from " + CrossAllianceBountyServer.EntryTableName + " where activity_id=" + activityId) == 0;
        if (!noMatch) {
            return;
        }
        JdbcDBTool activityDBTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
//        select s.server_id from activity_server s, server_loop_open_time t where s.enable=1 and s.server_id=t.server_id and s.activity_id=? ORDER BY s.server_id;
        String sql = "select s.server_id from activity_server s, server_loop_open_time t where s.enable=1 and s.server_id=t.server_id and s.activity_id=? ORDER BY s.server_id;";
        List<Integer> ids = Lists.newArrayList();
        activityDBTool.getJdbcTemplate().query(sql, new Object[] { activityId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    ids.add(rs.getInt("server_id"));
                }
                return null;
            }
        });
        int matchServerNumber = actConf.getMatchServerNumber();
        for (int i = 0; i < ids.size(); i = i + matchServerNumber) {
            List<Integer> group = Lists.newArrayList();
            for (int j = 0; j < matchServerNumber; j++) {
                if (i + j >= ids.size()) {
                    break;
                }
                group.add(ids.get(i + j));
            }
            matchServer(activityId, group);
        }
        
    }
    
    private void matchServer(long activityId, List<Integer> serverGroup) {
        CrossAllianceBountyServer server = new CrossAllianceBountyServer();
        server.setActivityId(activityId);
        server.setServerGroup(serverGroup);
        create(server);
    }
}
