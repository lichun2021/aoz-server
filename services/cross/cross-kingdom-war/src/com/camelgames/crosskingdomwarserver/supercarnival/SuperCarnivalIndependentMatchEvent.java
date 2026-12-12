package com.camelgames.crosskingdomwarserver.supercarnival;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.apache.commons.lang.StringUtils;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEvent;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalMatch;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

public class SuperCarnivalIndependentMatchEvent extends ScheduleEvent {

    public SuperCarnivalIndependentMatchEvent() {
        super(Time.Minute * 10);
    }

    @Override
    public void exec() {
        if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
            return;
        try {
            setGroupId();
        } catch (Exception e) {
            LoggerService.error("setGroupId error", e);
        } finally {
            ScheduleEventManager.instance.submit(new SuperCarnivalIndependentMatchEvent());
        }
    }

    public void setGroupId() {
        LoggerService.debug("match_super_carnival start ...");
        long now = Time.nowLong();
        long weekStartTime = SpaceWarTimeManager.monday(now);
        if (now < weekStartTime + 3 * Time.Day + Time.Hour * 2) { // 周四上午十点前不检查匹配数据
            LoggerService.debug("match_supercycle time invalid ...");
            return;
        }
        // 对groupId进行分组
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<SuperCarnivalMatch> matchList = dbTool.queryList("select * from " + SuperCarnivalMatch.EntryTableName + " where week_start_time=" + weekStartTime,
                SuperCarnivalMatch.class, new Object[] {});
        if (matchList.size() == 0) {
            return;
        }
        for (SuperCarnivalMatch match : matchList) {
            if (!StringUtils.isEmpty(match.getGroupId())) { //已经做过匹配了
                LoggerService.debug("match_supercarnival server {} group id not empty {}", match.getServerId(), match.getGroupId());
                return;
            }
        }

        Collections.sort(matchList, new Comparator<SuperCarnivalMatch>() {
            @Override
            public int compare(SuperCarnivalMatch svr1, SuperCarnivalMatch svr2) {
                if (svr1.getTopUserPowerSum() == svr2.getTopUserPowerSum()) {
                    return Integer.compare(svr1.getServerId(), svr2.getServerId());
                } else {
                    return Long.compare(svr2.getTopUserPowerSum(), svr1.getTopUserPowerSum());
                }
            }
        });

        for (SuperCarnivalMatch match : matchList) {
            LoggerService.debug("match_supercarnival order: {} ", match.getServerId());
        }

        List<SuperCarnivalMatch[]> matchGroup = new ArrayList<SuperCarnivalMatch[]>(); //已经分好的组
        List<SuperCarnivalMatch> noMatchList = new ArrayList<>(); //没有找到匹配的服务器
        Set<Integer> matchIds = new HashSet<>();
        for (int i = 0; i < matchList.size(); i++) {
            SuperCarnivalMatch server1 = matchList.get(i);
            if (matchIds.contains(server1.getServerId())) {
                continue;
            }
            boolean find = false;
            for (int j = i + 1; j < matchList.size(); j++) {
                SuperCarnivalMatch server2 = matchList.get(j);
                if (matchIds.contains(server2.getServerId())) {
                    continue;
                }
                if (server1.getLastFightServer() != server2.getServerId()) {
                    matchGroup.add(new SuperCarnivalMatch[] { server1, server2 });
                    matchIds.add(server1.getServerId());
                    matchIds.add(server2.getServerId());
                    find = true;
                    break;
                }
            }
            if (!find) {
                noMatchList.add(server1);
            }
        }

        if (noMatchList.size() == 1) { //没有匹配上
            LoggerService.debug("match_supercarnival server {} has no opponent!", noMatchList.get(0));
        } else if (noMatchList.size() == 2) {
            if (matchGroup.size() == 0) { //比较极端的情况，连续两次匹配只有两个服务器，那么即使打过也只能强制匹配
                matchGroup.add(new SuperCarnivalMatch[]{noMatchList.get(0), noMatchList.get(1)});
            } else { //把最后剩的两个上一轮交手的服务器和前面一组互相匹配
                SuperCarnivalMatch [] lastMatch = matchGroup.remove(matchGroup.size() - 1);
                matchGroup.add(new SuperCarnivalMatch[]{lastMatch[0], noMatchList.get(0)});
                matchGroup.add(new SuperCarnivalMatch[] { lastMatch[1], noMatchList.get(1) });
            }
        }

        matchGroup.forEach(group -> {
            String uuid = UUID.randomUUID().toString();
            group[0].setGroupId(uuid);
            group[1].setGroupId(uuid);
            LoggerService.debug("match_supercarnival success {} , {}, {}", group[0].getServerId(), group[1].getServerId(), uuid);
            dbTool.update(group[0]);
            dbTool.update(group[1]);
        });
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
