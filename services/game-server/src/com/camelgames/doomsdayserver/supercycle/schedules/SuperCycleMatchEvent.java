package com.camelgames.doomsdayserver.supercycle.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDbToolManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercycle.SuperCycleDbToolManager;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleMatch;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.Map;

public class SuperCycleMatchEvent extends ScheduleEvent {

    /**
     * 每周周四周五周六周日同步匹配参考数据,方便运营进行时空分组,仅作为参考数据,不涉及到任何匹配相关的业务逻辑
     */
    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        if (!SuperCycleService.instance.isCloseOldCycleGroupAct()) {
            return;
        }
        long now = Time.nowLong();
        long weekStartTime = SpaceWarTimeManager.monday(now);
        if (now < weekStartTime + 3 * Time.Day) { // 周四不检查匹配数据
            return;
        }

        SuperCycleMatch match = SuperCycleDbToolManager.instance.findMatch(weekStartTime, ConstantConfig.server_id);
        if (match != null) {
            return;
        }
        SpaceServerExt ext = SpaceWarDataManager.instance.findServerExt(ConstantConfig.server_id);
        if (ext == null) {
            return;
        }

        JdbcDBTool gsTool = GameStorageManager.getInstance().getDbTool();

        match = new SuperCycleMatch();
        match.setServerId(ConstantConfig.server_id);
        match.setWeekStartTime(weekStartTime);

        List<Map> alliPowerRows = gsTool.getList(
                "select u.alliance_id as k, sum(s.troop+s.building+s.academy_tech+s.defence+s.equip+s.pure+s.pet+s.badge+s.hero+s.zombie_gene + s.decorate) as v from " +
                        "user_info u, user_power_stat s where u.id=s.user_id and u.alliance_id>0 group by u.alliance_id order by v desc limit 3",
                new Object[]{});
        long top3Power = 0l;
        for (Map row : alliPowerRows) {
            top3Power += ((Number) row.get("v")).longValue();
        }
        if (alliPowerRows.size() > 0) {
            top3Power /= alliPowerRows.size();
        }
        match.setTop3AlliPowerAveg(top3Power);

        List<Map> userPowerRows = gsTool.getList(
                "select a.user_id as k, a.troop+a.building+a.academy_tech+a.defence+a.equip+a.pure+a.pet+a.badge+a.hero+a.zombie_gene+a.decorate as v from " +
                        "user_power_stat a order by v desc limit 10",
                new Object[]{});
        long top10Power = 0l;
        for (Map row : userPowerRows) {
            top10Power += ((Number) row.get("v")).longValue();
        }
        if (userPowerRows.size() > 0) {
            top10Power /= userPowerRows.size();
        }
        match.setTop10UserPowerAveg(top10Power);

        if (alliPowerRows.size() > 0) {
            match.setTop1AlliPower(((Number) alliPowerRows.get(0).get("v")).longValue());
        }

        int activeTime = (Time.nowInt() - 3600 * 24 * 8);
        List<Map> castleLvlRows = gsTool.getList("select b.level, count(1) as cnt from user_building b, user_info u where b.gid=16842755 and b.user_id=u.id and u.last_sync_time>" + activeTime
                + " group by b.level", new Object[] {});
        for (Map row : castleLvlRows) {
            int lvl = ((Number) row.get("level")).intValue() + 1;
            int cnt = ((Number) row.get("cnt")).intValue();
            if (26 <= lvl && lvl <= 29) {
                match.setLvl26_29(match.getLvl26_29() + cnt);
            } else if (30 <= lvl && lvl <= 33) {
                match.setLvl30_33(match.getLvl30_33() + cnt);
            } else if (34 <= lvl && lvl <= 35) {
                match.setLvl34_35(match.getLvl34_35() + cnt);
            } else if(36 <= lvl && lvl <= 38) {
            	match.setLvl36_38(match.getLvl36_38() + cnt);
            } else if(39 <= lvl && lvl <= 41) {
                match.setLvl39_41(match.getLvl39_41() + cnt);
            }
        }
        match.setWinCount(ext.getWinCount());
        match.setLoseCount(ext.getLoseCount());
        match.setWinnerRate(((float) ext.getWinRate()) / 100);

        List<Map> lastFightRows = SpaceWarDbToolManager.instance.getReadDbTool().getList("select case when attack_server_id=" + ConstantConfig.server_id
                + " then defend_server_id else attack_server_id end as svr from " + SpaceWar.EntryTableName + " where attack_server_id=" + ConstantConfig.server_id + " or defend_server_id="
                + ConstantConfig.server_id + " order by week_start desc limit 4", new Object[] {});
        if (lastFightRows.size() >= 1) {
            match.setLastFight1(((Number) lastFightRows.get(0).get("svr")).intValue());
        }
        if (lastFightRows.size() >= 2) {
            match.setLastFight2(((Number) lastFightRows.get(1).get("svr")).intValue());
        }
        if (lastFightRows.size() >= 3) {
            match.setLastFight3(((Number) lastFightRows.get(2).get("svr")).intValue());
        }
        if (lastFightRows.size() >= 4) {
            match.setLastFight4(((Number) lastFightRows.get(3).get("svr")).intValue());
        }
//        match.calcScore();
        SuperCycleDbToolManager.instance.createMatch(match);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
