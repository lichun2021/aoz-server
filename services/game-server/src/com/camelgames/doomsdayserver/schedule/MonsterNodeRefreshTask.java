package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

/**
 * 这个类被设计用来刷新所有地图上的怪物节点 这个类主要用做测试，正式版的需求暂时用不上
 * 
 * @author ocean
 *
 */
public class MonsterNodeRefreshTask extends ScheduleEvent {
    private long refreshStartTime;
    private List<Integer> monsterGids;

    public MonsterNodeRefreshTask(long refreshStartTime, long delay, List<Integer> gids) {
        super(delay);
        this.refreshStartTime = refreshStartTime;
        this.monsterGids = new ArrayList<Integer>();
        if (gids != null) {
            monsterGids.addAll(gids);
        }
        LoggerService.debug("create monster node refresh task delay:{}, gid={}", delay, JsonUtils.toString(monsterGids));
    }

    @Override
    public void exec() {
        LoggerService.debug("monster node refresh task ");
        // 删除所有的空闲怪物节点
        // 将所有空闲资源节点1000个一组,分成n个任务
        long startTime = Time.nowLong();
        JdbcDBTool tool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        //        List<Integer> normalResourceGids = GlobalType.getAllNormalResourceGids();
        //        String sql = "select * from " + ResourceNodeInfo.EntryTable + " where gid in (" + StringUtils.join(normalResourceGids, ",") + ")  and create_time <= ? limit 200";
        //        List<ResourceNodeInfo> nodes = tool.queryList(sql, ResourceNodeInfo.class, new Object[] { Time.startOfDay(Time.nowLong()) });

        String sql = "";
        if (monsterGids != null && monsterGids.size() > 0) {
            sql = "select * from " + new NpcNodeInfo().getEntryTableName() + " where gid in (" + StringUtils.join(monsterGids, ",")
                    + ") and create_time <= ? limit 2000";
        } else {
            sql = "select * from " + new NpcNodeInfo().getEntryTableName() + " where create_time <= ? limit 2000";
        }
        List<NpcNodeInfo> nodes = tool.queryList(sql, NpcNodeInfo.class, new Object[] { refreshStartTime });
        List<Long> nodeList = new ArrayList<Long>();
        for (NpcNodeInfo nodeInfo : nodes) {
            nodeList.add(nodeInfo.getNodeId());
        }
        MapNodeManager.getInstance().lockNodes(nodeList.toArray(new Long[0]));
        List<Long> nodesInBattle = new ArrayList<Long>();
        for (NpcNodeInfo nodeInfo : nodes) {
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeInfo.getNodeId());
            // 战斗中的节点不做处理
            if (node.isInBattle()) {
                nodesInBattle.add(node.getId());
                LoggerService.debug("refresh node:{} is in battle:{}", node.getId(), node.getBattleId());
                continue;
            }
            node.delete();
            FarmService.instance.getStorageManager().delete(nodeInfo);
        }
        // 然后执行增加操作,否则会有10分钟大地图是空的
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                WorldMapRegionManager.instance.refreshRandomNode();
            }
        });

        if (nodes.size() == 0) {
            LoggerService.debug("monster node refresh complete useTime:{}", Time.nowLong() - refreshStartTime);
        } else {
            long delay = nodes.size() > nodesInBattle.size() ? Time.Second : 10 * Time.Second;
            ScheduleEventManager.instance.submit(new MonsterNodeRefreshTask(refreshStartTime, delay, this.monsterGids));
        }
        LoggerService.debug("MonsterNodeRefreshTask userTime:{},node:{}", Time.nowLong() - startTime, nodes.size());
    }

    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new MonsterNodeRefreshTask(refreshStartTime, Time.Second * 30, this.monsterGids));
    }
}
