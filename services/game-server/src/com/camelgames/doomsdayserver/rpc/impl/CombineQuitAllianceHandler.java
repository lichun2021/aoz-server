package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmUnactiveUserQuitAlliance;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AllianceGroupService;
import com.camelgames.doomsdayserver.service.UserDonateLogService;
import com.camelgames.doomsdayserver.service.UserPrayerDonateLogService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.jdbc.core.RowCallbackHandler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@RPCAnnotation
public class CombineQuitAllianceHandler {
    private static long nextRecallTime = 0;
    
    @RPCMethodAnnotation(auth = false)
    public RPCGmUnactiveUserQuitAlliance.Response gmUnactiveUserQuitAlliance(RequestContext context, RPCGmUnactiveUserQuitAlliance.Request request) {
        long now = System.currentTimeMillis();
        RPCGmUnactiveUserQuitAlliance.Response response = new RPCGmUnactiveUserQuitAlliance.Response();
        synchronized (CombineQuitAllianceHandler.class) {
            if (now < nextRecallTime) {
                response.msg = "[Server:" + ConstantConfig.server_id + "]" + "有老的退出联盟指令正在执行，麻烦耐心等待 " + (int) ((nextRecallTime - now) / 1000) + "秒!";
                return response;
            }
        }
        
        Map<Long, Long> result = Maps.newHashMap();
        String sql = "SELECT id, alliance_id FROM user_info WHERE alliance_id > 0 and last_sync_time < UNIX_TIMESTAMP(NOW()) - 3600 * 24 * 60 * 3 "
                + "and id not IN (SELECT DISTINCT(p.user_id) FROM payment_record p) and id not IN (SELECT DISTINCT(ub.user_id) FROM user_bind_channel ub) "
                + "and id IN (SELECT DISTINCT(b.user_id) FROM user_building b WHERE b.gid = 16842755 AND b.level <= 9);";
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        dbTool.getJdbcTemplate().query(sql, new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                long id = rs.getLong("id");
                long allianceId = rs.getLong("alliance_id");
                if (id > 1 && allianceId > 0) {
                    result.put(id, allianceId);
                }
            }
        });
        List<Long> userIds = Lists.newArrayList();
        for (Entry<Long, Long> entry : result.entrySet()) {
            long userId = entry.getKey();
            long allianceId = entry.getValue();
            AllianceMember member = AllianceService.instance.getAllianceMember(allianceId, userId);
            if (member == null || member.getRank() == ConstantConfig.alliance_member_rank5) {
                continue;
            }
            userIds.add(userId);
        }
        if (userIds.size() == 0) {
            response.msg = "[Server:" + ConstantConfig.server_id + "]" + "操作已经完成，可以执行后续合服流程!";
            return response;
        }
        
        long maxRandomTime = 10 * Time.Second;
        long cdTime = maxRandomTime + 5 * Time.Second;
        nextRecallTime = now + cdTime;
        for (final long userId : userIds) {
            ScheduleEventManager.instance.submit(new ScheduleEvent((long) (Math.random() * (maxRandomTime)) + Time.Second) {

                @Override
                public void exec() {
                    long allianceId = result.get(userId);
                    AllianceMember member = AllianceService.instance.getAllianceMember(allianceId, userId);
                    if (member == null) {
                        return;
                    }
                    AllianceService.instance.leaveAlliance(member);
                    UserDonateLogService.instance.leaveAlliance(allianceId, userId);
                    UserPrayerDonateLogService.instance.leaveAlliance(allianceId, userId);
                    AllianceGroupService.instance.leaveAlliance(allianceId, userId);
                }
                
                @Override
                public String getId() {
                    return "gmUnactiveUserQuitAlliance" + userId;
                }
                
            });
        }
        
        response.msg = "[Server:" + ConstantConfig.server_id + "]" + "有" + userIds.size() + " 用户需要退出联盟， 预计需要" + (int) (cdTime / Time.Second) + " 秒，请耐心等待！";
        return response;
    }
}
