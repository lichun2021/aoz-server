package com.camelgames.doomsdayserver.raid.schedule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.configs.AllianceWarConnectionConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.raid.npcmove.AllPaths;
import com.camelgames.doomsdayserver.raid.npcmove.Graph;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class NpcPathsMakeEvent extends ScheduleEvent {

    public NpcPathsMakeEvent(long delay) {
        super(delay);
    }

    @Override
    public void exec() {
        // 初始化联盟副本的怪物行动路径
        Map<Integer, AllianceWarMapConf> confMap = ConfigManager.getInstance().getAllianceWarConfMap();
        long startTime = Time.nowLong();
        for (AllianceWarMapConf mapConf : confMap.values()) {
            LoggerService.debug("make mapConf path mapIndex:{}", mapConf.rootId);
            if (mapConf.isNpc()) {
                Map<Integer, List<List<Integer>>> pathsMap = new HashMap<Integer, List<List<Integer>>>();
                Graph g = new Graph(mapConf.getNodes().size());
                // 将node规范化从0开始
                for (AllianceWarConnectionConf connectConf : mapConf.getAllianceWarConnections()) {
                    g.addEdge(connectConf.getRightId() - 1, connectConf.getLeftId() - 1);
                }

                int attackerHeader = mapConf.getLeftHeader().id;
                for (AllianceWarNodeConf nodeConf : mapConf.nodeConfList) {
                    // 节点从id 转变为从0开始的序数
                    AllPaths allPaths = new AllPaths(g, nodeConf.id - 1, attackerHeader - 1);
                    List<List<Integer>> paths = allPaths.getValue();
                    List<List<Integer>> newPahts = new ArrayList<List<Integer>>();
                    for (List<Integer> p1 : paths) {
                        List<Integer> nodeList = new ArrayList<Integer>();
                        for (Integer p : p1) {
                            nodeList.add(p + 1);
                        }
                        newPahts.add(nodeList);
                    }

                    Collections.sort(newPahts, new Comparator<List<Integer>>() {

                        @Override
                        public int compare(List<Integer> o1, List<Integer> o2) {
                            return o1.size() - o2.size();
                        }

                    });

                    pathsMap.put(nodeConf.id, newPahts);
                }

                LoggerService.debug("parse map paths {}", mapConf.rootId);
                mapConf.setNodeAttackerHeaderPaths(pathsMap);
            }
        }
        LoggerService.debug("init alliance raid map paths use time:{}ms", Time.nowLong() - startTime);
    }

    @Override
    public void onFailed(Throwable e) {
        // ScheduleEventManager.instance.submit(new NpcPathsMakeEvent(Time.Second * 30));
    }
}
