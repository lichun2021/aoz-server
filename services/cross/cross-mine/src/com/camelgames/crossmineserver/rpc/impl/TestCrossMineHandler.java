package com.camelgames.crossmineserver.rpc.impl;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.crossmineserver.bean.CrossMineNodeInfo;
import com.camelgames.crossmineserver.bean.CrossMineServerUserBattle;
import com.camelgames.crossmineserver.bean.MaintainceEventInfo;
import com.camelgames.crossmineserver.rpc.RPCAnnotation;
import com.camelgames.crossmineserver.rpc.RPCMethodAnnotation;
import com.camelgames.crossmineserver.rpc.RequestContext;
import com.camelgames.crossmineserver.schedule.CrossMineScheduleEventManager;
import com.camelgames.crossmineserver.schedule.FinishFarmCrossMineNodeEvent;
import com.camelgames.crossmineserver.schedule.MaintainceHarvestEvent;
import com.camelgames.crossmineserver.schedule.RefreshServerMaintainceEvent;
import com.camelgames.crossmineserver.service.CrossMineService;
import com.camelgames.crossmineserver.service.CrossMineService.ServerCountInfo;
import com.camelgames.crossmineserver.service.ServerMaintainceService;
import com.camelgames.crossmineserver.world.CrossMineNode;
import com.camelgames.crossmineserver.world.CrossMineNodeManager;
import com.camelgames.doomsdayserver.GameEnums.CrossMineMaintainceType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.CrossMineGlobalConf;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerUserBase;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny.Request;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny.Response;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class TestCrossMineHandler {

    @RPCMethodAnnotation
    public RPCTestAny.Response testAny(RequestContext context, RPCTestAny.Request request) throws Exception {
        RPCTestAny.Response response = new RPCTestAny.Response();
        if (!ConstantConfig.is_allow_gm_api) {
            return response;
        }
        switch (request.v2) {
        case "query_server_group":
            testQueryServerGroup(response);
            break;

        case "query_group_info":
            testQueryGroupInfo(request, response);
            break;

        case "set_server_active_user_count":
            testSetServerActiveUserAccount(request, response);
            break;

        case "refresh_map_node":
            testRefreshMapNode(request, response);
            break;
        case "query_user_mine_node":
            testQueryUserMineNode(request, response);
            break;
        case "change_user_mine_node":
            testChangeUserMineNode(request, response);
            break;

        case "query_user_battle":
            testQueryUserBattle(request, response);
            break;
        case "reset_user_battle":
            testResetUserBattle(request, response);
            break;
        case "list_maintaince_event":
            testListMaintainceEvent(request, response);
            break;
        case "add_maintaince_event":
            testAddMaintainceEvent(request, response);
            break;
        case "close_maintaince_event":
            closeMaintainceEvent(request, response);
            break;
        case "set_normal_maintaince_day":
            setNormalMaintainceDay(request, response);
            break;
        case "reset_crossmine_server":
            resetCrossMineServer(request, response);
            break;
        default:
            response.result = "无法识别的测试命令 " + request.v2;
            break;
        }
        return response;
    }

    private boolean canResetCrossMineNode() {
        boolean allow = ConstantConfig.is_allow_gm_api && ConstantConfig.is_allow_test_api;
        if (allow) {
            JdbcDBTool dbTool = CrossMineService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
            List<Map> list = dbTool.getList("select int_value1 from system_conf where name='allow_reset'", new Object[] {});
            if (list.size() == 0) {
                return false;
            } else {
                return ((Integer) list.get(0).get("int_value1")).intValue() == 1;
            }
        } else {
            return false;
        }
    }

    private void resetCrossMineServer(Request request, Response response) {
        if (!StringUtils.equals(request.v1, "reset")) {
            response.result = "请输入正确单词";
        } else if (canResetCrossMineNode()) {
            MaintainceEventInfo event = new MaintainceEventInfo();
            event.setStartTime(Time.nowLong());
            event.setFinishTime(Time.nowLong() + 5 * Time.Minute);
            event.setEventType(CrossMineMaintainceType.TemporaryUpdate.id());
            event.setHarvestFarm(true);
            event.setServerId(-1);
            event.setValid(true);
            event.setMineServerId(ConstantConfig.server_id);
            CrossMineService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().save(event);
            
            new RefreshServerMaintainceEvent().exec();
            List<Integer> serverIds = CrossMineService.instance.findAllServerIds();
            final ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor();
            for (int serverId : serverIds) {
                //使用单独Executor的原因是怕和主线版本有冲突
                service.schedule(new MaintainceHarvestEvent(serverId, 0), 5, TimeUnit.SECONDS);
            }
            service.schedule(new Runnable() {
                @Override
                public void run() {
                    List<Integer> groupIds = CrossMineService.instance.getAllGroupIds();
                    String sql = "delete from " + CrossMineNodeInfo.EntryTableName + " where group_id in (" + StringUtils.join(groupIds, ",") + ")";
                    CrossMineService.instance.getDbTool().executeUpdate(sql, new Object[] {});
                    LoggerService.debug("remove all node for all group {}, ready to close server!", JsonUtils.toString(groupIds));
                    service.schedule(new Runnable() {
                        @Override
                        public void run() {
                            System.exit(1);
                        }
                    }, 5, TimeUnit.SECONDS);
                }
            }, 30, TimeUnit.SECONDS);
            response.resultList = Lists.newArrayList();
            response.resultList.add("生成5分钟临时维护事件，立刻关闭服务器请求处理!");
            response.resultList.add("5秒后开始执行收矿操作!");
            response.resultList.add("30秒后删库跑路!");
            response.resultList.add("35秒后服务器强制挂掉。。。。。!");
        } else {
            response.result = "权限不够, 请联系开发人员";
        }
    }

    private void setNormalMaintainceDay(Request request, Response response) {
        int day = request.v4.intValue();
        if (day < 1 || day > 7) {
            response.result = "每周维护日取值是1-7";
        } else {
            JdbcDBTool dbTool = CrossMineService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
            dbTool.executeUpdate("delete from system_conf where name='maintaince_day'", new Object[] {});
            dbTool.executeUpdate("INSERT INTO system_conf (`name`, `int_value1`) VALUES ('maintaince_day', ?)", new Object[] { day });
            response.result = "每周维护日设置成功，注意有1-2分钟生效时间!";
        }
    }

    private void closeMaintainceEvent(Request request, Response response) {
        int id = request.v4.intValue();
        JdbcDBTool dbTool = CrossMineService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
        MaintainceEventInfo event = dbTool.get(MaintainceEventInfo.class, id);
        if (event == null) {
            response.result = "没有找到 id是 " + id + "的维护事件!";
        } else if (!event.isValid()) {
            response.result = "维护事件 " + id + " 本来就是失效状态，不需要任何操作，状态切换需要1-2分钟才能生效，请耐心等待!";
        } else {
            event.setValid(false);
            dbTool.update(event);
            response.result = "维护事件 " + id + " 已经成功设置为失效，状态切换需要1-2分钟才能生效，请耐心等待!";
        }
    }

    private void testAddMaintainceEvent(Request request, Response response) {
        long startTime = parseDate(request.v1);
        long finishTime = parseDate(request.v3);
        CrossMineMaintainceType maintainceType;        
        try {
            maintainceType = IdEnum.get(CrossMineMaintainceType.class, request.v4.intValue());
        } catch (Exception e) {
            maintainceType = null;
        }
        if (finishTime - startTime < 5 * Time.Minute) {
            response.result = "开始时间和结束时间必须要间隔5分钟!";
        } else if (finishTime - Time.nowLong() < 2 * Time.Minute) {
            response.result = "结束时间必须是当前时间2分钟以后";
        } else if (maintainceType == null) {
            response.result = "维护类型错误!";
        } else {
            MaintainceEventInfo event = new MaintainceEventInfo();
            event.setStartTime(startTime);
            event.setFinishTime(finishTime);
            event.setEventType(maintainceType.id());
            event.setHarvestFarm(request.v5.intValue() == 1);
            event.setServerId(request.v6.intValue());
            event.setValid(true);
            event.setMineServerId(ConstantConfig.server_id);
            CrossMineService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().save(event);
            response.result = "成功添加维护事件，注意相关事件在2分钟之内才能生效";
        }
    }

    private long parseDate(String v1) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(v1).getTime();
        } catch (Exception e) {
            return 0;
        }
    }

    private void testListMaintainceEvent(Request request, Response response) {
        JdbcDBTool dbTool = CrossMineService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
        response.resultList = Lists.newArrayList();
        long now = Time.nowLong();
        List<Integer> servers = CrossMineService.instance.findAllServerIds();
        
        if (servers.size() == 0) {
            response.resultList.add("中心服务器对应的服务器列表为空!");
        } else {
            int day = ServerMaintainceService.instance.getMaintainceDay();
            if (day == 0) {
                response.resultList.add("没有找到每周更新日配置");
            } else if (day < 1 || day > 7) {
                response.resultList.add("每周更新日配置错误，目标取值1-7, 当前取值:" + day);
            } else {
                response.resultList.add("每周的更新日配置为星期" + day);
            }

            List<MaintainceEventInfo> events = dbTool.queryList(
                    "select * from " + MaintainceEventInfo.EntryTableName
                            + " where valid = 1 and ((start_time < ? and finish_time > ?) or (start_time> ? and start_time < ?)) and (server_id=-1 or server_id in ("
                            + StringUtils.join(servers, ",") + ")) and (mine_server_id=?) order by start_time ",
                    MaintainceEventInfo.class, new Object[] { now, now, now, now + 7 * Time.Day, ConstantConfig.server_id });
            response.resultList.add("找到" + events.size() + " 个相关的维护事件!");
            for (MaintainceEventInfo event : events) {
                response.resultList.add(event.toDebugStr());
            }
        }

    }

    private void testResetUserBattle(Request request, Response response) {
        CrossMineServerUserBase userBase = queryForUser(request.v3);
        if (userBase == null) {
            response.result = "没有找到玩家信息";
        } else {
            CrossMineServerUserBattle userBattle = CrossMineService.instance.getOrCreateUserBattle(userBase.getUserId());
            userBattle.clear();
            CrossMineService.instance.updateAndRefreshWorld(userBattle);
            response.result = "玩家被攻击的记录已经重置";
        }
    }

    private void testQueryUserBattle(Request request, Response response) {
        CrossMineServerUserBase userBase = queryForUser(request.v3);
        if (userBase == null) {
            response.result = "没有找到玩家信息";
        } else {
            CrossMineServerUserBattle userBattle = CrossMineService.instance.getOrCreateUserBattle(userBase.getUserId());
            response.resultList = Lists.newArrayList();
            response.resultList.add("玩家被攻击的总次数:" + userBattle.getTotalDefenceCount());
            response.resultList.add("玩家被攻击的记录:" + JsonUtils.toString(userBattle.getDefenceRecord()));
        }        
    }

    private void testChangeUserMineNode(Request request, Response response) {
        CrossMineServerUserBase userBase = queryForUser(request.v3);
        if (userBase == null) {
            response.result = "没有找到玩家信息";
        } else {
            CrossMineServerUserBattle userBattle = CrossMineService.instance.getOrCreateUserBattle(userBase.getUserId());
            if (userBattle.getNodeId() == 0) {
                response.result = "没有找到玩家占矿的信息";
            } else {
                CrossMineNode mineNode = CrossMineNodeManager.getIntance().getMineNodeWrite(userBattle.getNodeId());
                long miningTime = request.v4 * Time.Minute;
                long protectTime = request.v5 * Time.Minute;
                long finishTime = request.v6 * Time.Minute;

                if (miningTime > CrossMineGlobalConf.instance.getMiningTimeInMills() - 5 * Time.Minute) {
                    response.result = "采矿时间必须要小于 (最大采矿时间-5分钟)";
                    return;
                }

                CrossMineNodeInfo mineNodeInfo = CrossMineService.instance.getMineNode(userBattle.getNodeId());
                long now = Time.nowLong();
                mineNodeInfo.setStartTime(now - miningTime);
                mineNodeInfo.setProtectTime(now + protectTime);
                if (finishTime > 0) {
                    mineNodeInfo.setFinishTime(now + finishTime);
                    CrossMineScheduleEventManager.instance
                            .submit(new FinishFarmCrossMineNodeEvent(mineNodeInfo.getUserId(), mineNodeInfo.getId(), mineNodeInfo.getFinishTime()));
                }
                CrossMineService.instance.update(mineNodeInfo);
                CrossMineNodeManager.getIntance().fillData(mineNode, mineNodeInfo);
                mineNode.update();
                
                CrossMineScheduleEventManager.instance
                        .submit(new FinishFarmCrossMineNodeEvent(mineNodeInfo.getUserId(), mineNodeInfo.getId(), mineNodeInfo.getFinishTime()));

                response.resultList = Lists.newArrayList();
                response.resultList.add("成功修改玩家采矿数据，修改后的数据如下");
                response.resultList.add("矿点id: " + mineNode.getId());
                response.resultList.add("矿点区域:" + mineNode.getRegionId());
                response.resultList.add("矿点等级:" + mineNode.getLevel());
                response.resultList.add("矿点开始采集时间: " + simpleDateFormat.format(new Date(mineNode.getStartTime())));
                response.resultList.add("矿点保护截至时间: " + simpleDateFormat.format(new Date(mineNode.getProtectTime())));
                response.resultList.add("矿点采集结束时间: " + simpleDateFormat.format(new Date(mineNode.getFinishTime())));
            }
        }

    }

    private SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private void testQueryUserMineNode(Request request, Response response) {
        CrossMineServerUserBase userBase = queryForUser(request.v3);
        if (userBase == null) {
            response.result = "没有找到玩家信息";
        } else {
            CrossMineServerUserBattle userBattle = CrossMineService.instance.getOrCreateUserBattle(userBase.getUserId());
            if (userBattle.getNodeId() == 0) {
                response.result = "没有找到玩家占矿的信息";
            } else {
                CrossMineNode mineNode = CrossMineNodeManager.getIntance().getMineNodeRead(userBattle.getNodeId());
                response.resultList = Lists.newArrayList();
                response.resultList.add("矿点id: " + mineNode.getId());
                response.resultList.add("矿点区域:" + mineNode.getRegionId());
                response.resultList.add("矿点等级:" + mineNode.getLevel());
                response.resultList.add("矿点开始采集时间: " + simpleDateFormat.format(new Date(mineNode.getStartTime())));
                response.resultList.add("矿点保护截至时间: " + simpleDateFormat.format(new Date(mineNode.getProtectTime())));
                response.resultList.add("矿点采集结束时间: " + simpleDateFormat.format(new Date(mineNode.getFinishTime())));
            }
        }
    }

    private CrossMineServerUserBase queryForUser(String idOrName) {
        JdbcDBTool dbTool = CrossMineService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
        try {
            long id = Long.parseLong(idOrName);
            List<CrossMineServerUserBase> list = dbTool.queryList("select * from " + CrossMineServerUserBase.EntryTableName + " where user_id=?",
                    CrossMineServerUserBase.class, new Object[] { id });
            return list.size() > 0 ? list.get(0) : null;
        } catch (Exception e) {
            List<CrossMineServerUserBase> list = dbTool.queryList("select * from " + CrossMineServerUserBase.EntryTableName + " where name=?",
                    CrossMineServerUserBase.class, new Object[] { idOrName });
            return list.size() > 0 ? list.get(0) : null;
        }
    }

    private void testRefreshMapNode(Request request, Response response) {
        int groupId = Integer.parseInt(request.v1);
        List<Integer> servers = CrossMineService.instance.getGroupServers(groupId);
        if (servers == null) {
            response.result = String.format("本服务器上没有找到 group %d的信息!", groupId);
        } else {
            int count = CrossMineService.instance.computeServerUserCount(servers);
            CrossMineService.instance.refreshMineCount(groupId, servers);
            response.result = String.format("group %d 的活跃用户数是 %d, 已经完成了节点刷新!", groupId, count);
        }
    }

    private void testSetServerActiveUserAccount(Request request, Response response) {
        int serverId = Integer.parseInt(request.v1);
        int count = Integer.parseInt(request.v3);
        int groupId = CrossMineService.instance.getGroupId(serverId);
        if (groupId == 0) {
            response.result = "本服务器上没有找到服务器 " + serverId + "的信息";
        } else {
            CrossMineService.instance.updateServerUserCount(serverId, count);
            response.result = String.format("成功设置服务器 %d的活跃用户数为%d", serverId, count);
        }
    }

    private void testQueryGroupInfo(Request request, Response response) {
        int groupId = Integer.parseInt(request.v1);
        response.resultList = CrossMineNodeManager.getIntance().testQueryGroupInfo(groupId);
    }

    private void testQueryServerGroup(RPCTestAny.Response response) {
        Map<Integer, List<Integer>> groupServerMapping = CrossMineService.instance.testGetServerGroupMapping();
        response.resultList = Lists.newArrayList();
        for (Entry<Integer, List<Integer>> entry : groupServerMapping.entrySet()) {
            int groupId = entry.getKey();
            List<Integer> servers = entry.getValue();
            response.resultList.add("group " + groupId + " 包含的服务器信息如下");
            int totalUserCount = 0;
            for (int serverId : servers) {
                ServerCountInfo info = CrossMineService.instance.getServerUserCountInfo(serverId);
                if (info != null) {
                    response.resultList
                            .add(String.format("服务器 %d 有 %d 名符合条件用户,这个数据来自 %s", serverId, info.getUserCount(),
                                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(info.getUpdateTime()))));
                    totalUserCount += info.getUserCount();
                } else {
                    response.resultList.add(String.format("服务器 %d 暂时没有上报符合条件的用户数目", serverId));
                }
            }
            response.resultList.add(String.format("group %d 总共有 %d 个符合条件的活跃用户", groupId, totalUserCount));
            response.resultList.add("**************************************************");
        }
    }

}
