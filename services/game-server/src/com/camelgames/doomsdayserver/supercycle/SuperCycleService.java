package com.camelgames.doomsdayserver.supercycle;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.schedules.SuperCycleBatchOperationEvent;
import com.camelgames.doomsdayserver.supercycle.schedules.SuperCycleLoadEvent;
import com.camelgames.doomsdayserver.supercycle.schedules.SuperCycleMatchEvent;
import com.camelgames.doomsdayserver.supercycle.schedules.SuperCycleSyncActEvent;
import com.camelgames.doomsdayserver.supercycle.schedules.SuperCycleTicketEvent;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 
 * 整体设计思路:
 * 
 * 1.积分 :每当玩家积分发生变动后,写入游戏服数据库SuperCycleWarBatchOperation中,
 * 游戏服通过每秒钟SuperCycleWarBatchOperationEvent写入到中心库SuperCycleWarFlagServer,SuperCycleWarFlagUser
 * 防止中心库dbTool数量不够用,采用单线程的方式来处理
 * 
 * 2.奖励 :游戏服通过定时轮询去发奖
 * 
 * 3.排行榜:中心库不存储user, alli,
 * server数据,因为更新起来太麻烦,消耗数据库性能,查询排行榜的时候直接取游戏服的dbtool就行了(同一场战斗跨服的服务器数量有限)
 *
 * 4.更新时:中心库必须用最大配置跑一周,看性能消耗,防止出现类似跑马数据库性能不足down了的情况
 * 
 * 
 */
public class SuperCycleService {

    public static long getSuperCycleInitTime() {
        return Time.getYYYYMMDDTime("2020-12-14");
    }

    public static SuperCycleService instance = new SuperCycleService();

    /**
     * 加载本服所有的warId(一年25条数据)
     */
    private ConcurrentMap<Long, SuperCycleWar> currentServerWarMap = Maps.newConcurrentMap();
    private SuperCycleTime cycleTime = null;

    public void onBootstrap() {
        loadInitData();
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCycleBatchOperationEvent(), 0, Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCycleLoadEvent(), Time.Second * 10, Time.Second * 10);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCycleMatchEvent(), Time.Minute * 5, Time.Minute * 5);

        //AOZ丧尸暴动和大循环没有关联
        //ScheduleEventManager.instance.submitWithFixedDelay(new SuperCycleAllianceBossStateEvent(), Time.Second * 30, Time.Second * 30);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCycleTicketEvent(), Time.Second * 5, Time.Second * 5);
    }

    public void loadInitData() {
        this.currentServerWarMap = SuperCycleDbToolManager.instance.loadServerWars(ConstantConfig.server_id);
        cycleTime = SuperCycleDbToolManager.instance.findSuperCycleTime(ConstantConfig.server_id);
        if (cycleTime != null && cycleTime.getNextTime() + Time.Week < Time.nowLong()) {
            cycleTime.setNextTime(cycleTime.getNextTime() + Time.Week * 2);
            SuperCycleDbToolManager.instance.updateSuperCycleTime(cycleTime);
        }

        for (SuperCycleWar war : currentServerWarMap.values()) {
            SuperCycleSyncActEvent.submitEvent(war);
        }
        SuperCycleManager.instance.loadInitData();
    }

    public SuperCycleTime getCycleTime() {
        return cycleTime;
    }

    public SuperCycleWar getPreviousWar() {
        for (int i = 1; i <= 5; i++) {
            SuperCycleWar w = getWarByWeekStartTime(Time.mondayOfCurrentWeek(Time.nowLong()) - i * Time.Week);
            if (w != null) {
                return w;
            }
        }
        return null;
    }

    public SuperCycleWar getCurrentWar() {
        long weekStartTime = Time.mondayOfCurrentWeek(Time.nowLong());
        return getWarByWeekStartTime(weekStartTime);
    }

    public SuperCycleWar getNextWar() {
        long weekStartTime = Time.mondayOfCurrentWeek(Time.nowLong()) + Time.Week;
        return getWarByWeekStartTime(weekStartTime);
    }

    public SuperCycleWar getPreWeekWar() {
        long weekStartTime = Time.mondayOfCurrentWeek(Time.nowLong()) - Time.Week;
        SuperCycleWar war =  getWarByWeekStartTime(weekStartTime);
        if (war == null) {
            return null;
        }
        SuperCycleGroup group = SuperCycleGroup.getGroup(war);
        if (group == SuperCycleGroup.CarnivalWar || group == SuperCycleGroup.SpaceWar) {
            return war;
        } else {
            return null;
        }
    }

    private SuperCycleWar getWarByWeekStartTime(long weekStartTime) {
        SuperCycleWar resultWar = null;
        for (SuperCycleWar war : this.currentServerWarMap.values()) {
            if (war.getWeekStartTime() == weekStartTime && war.getRealmMap().containsKey(ConstantConfig.server_id)
                    && war.periodConfig()!=null) {
                if (resultWar == null || war.getId() > resultWar.getId()) {
                    resultWar = war;
                }
            }
        }
        return resultWar;
    }

    public Map<Long, SuperCycleWar> resolveServerWars(Collection<Long> warIds) {
        Map<Long, SuperCycleWar> result = Maps.newHashMap();
        if (warIds == null || warIds.isEmpty()) {
            return result;
        }
        List<Long> missing = Lists.newArrayList();
        for (Long warId : warIds) {
            if (warId == null || warId <= 0) {
                continue;
            }
            SuperCycleWar cached = this.currentServerWarMap.get(warId);
            if (cached != null) {
                if (cached.getRealmMap().containsKey(ConstantConfig.server_id)) {
                    result.put(warId, cached);
                }
            } else {
                missing.add(warId);
            }
        }
        if (!missing.isEmpty()) {
            ConcurrentMap<Long, SuperCycleWar> fetched = SuperCycleDbToolManager.instance.loadSpecifyWars(missing);
            for (Long warId : missing) {
                SuperCycleWar war = fetched.get(warId);
                if (war != null && war.getRealmMap().containsKey(ConstantConfig.server_id)) {
                    SuperCycleWar existing = this.currentServerWarMap.putIfAbsent(warId, war);
                    result.put(warId, existing != null ? existing : war);
                }
            }
        }
        return result;
    }

    public static enum SuperCycleType implements GameEnum {

        power_score(1), recruit_score(2), farm_score(4), npc_score(5), kill_score(3), 
        carnival1_score(6),carnival_rob_score(7),carnival_lost_score(8);

        static {
            IdEnum.check(SuperCycleType.class);
        }

        private final int id;

        private SuperCycleType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SuperCycleReward implements GameEnum {

        Stage(1), User(2), Alli(3), Realm(4);

        static {
            IdEnum.check(SuperCycleReward.class);
        }

        private final int id;

        private SuperCycleReward(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SuperCycleGroup implements GameEnum {

        NormalWar(200), // 普通本服大循环
        SpaceWar(300), // 时空+跨服大循环
        CarnivalWar(400), // 跨服激战+跨服大循环

        ;

        static {
            IdEnum.check(SuperCycleGroup.class);
        }

        private final int id;

        private SuperCycleGroup(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static SuperCycleGroup getGroup(SuperCycleWar war) {
            if (war.getCarnival1StartTime() > 0) {
                return CarnivalWar;
            }
            if (war.getRealmMap().size() > 1) {
                return SpaceWar;
            }
            return NormalWar;
        }

    }

    /**
     * 这坨代码是神一样的存在,别问,问就 _(´ཀ`」 ∠)_
     * 
     * 更新时间 UpdateTime=2019-11-19
     * 
     * 统一时空时间 CycleTime=2019-12-02
     * 
     * nextTime 分为以下四种情况: 2019-11-25, 2019-12-02, 2019-12-09, 2019-12-16
     * 
     */
    public boolean giveUpOldCycleGroupAct(long nextTime) {
        LoggerService.debug("giveUpOldCycleGroupAct enter");
        if (isCloseOldCycleGroupAct()) {
            return true;
        }
        if (ConstantConfig.server_id == 0) {
            return false;
        }
        if (SuperCycleActivityManager.instance.getCurAct() == null) { //只有在服务器勾选了对应的活动
            LoggerService.debug("giveUpOldCycleGroupAct 1");
            return false;
        }
        // 开服12周以后,不修改本服最强王者活动
        long serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (serverOpenTime + GlobalConf.instance.getFirstSuperCycleWeek() * Time.Week >= nextTime) {
            LoggerService.debug("giveUpOldCycleGroupAct 2, serverOpenTime={}, week={}, nextTime={}", serverOpenTime,
                    GlobalConf.instance.getFirstSuperCycleWeek(), nextTime);
            return false;
        }
        long abs = Math.abs((nextTime - getSuperCycleInitTime()) / Time.Week % 2);
        SuperCycleTime sct = new SuperCycleTime();
        sct.setServerId(ConstantConfig.server_id);
        if (abs == 0) {
            sct.setNextTime(nextTime);
            sct.setAdjustRewardTime(1);
        } else {
            sct.setNextTime(nextTime + Time.Week);
            sct.setAdjustRewardTime(0);
        }
        SuperCycleDbToolManager.instance.createSuperCycleTime(sct);
        this.cycleTime = sct;
        LoggerService.debug("giveUpOldCycleGroupAct haha");
        return true;
    }

    public boolean isCloseOldCycleGroupAct() {
        return this.cycleTime != null;
    }

    public int getSuperCycleState() {
        SuperCycleWar war = getCurrentWar();
        if (war == null) {
            war = this.getNextWar();
        }
        return getSuperCycleState(war);
    }

    public int getSuperCycleState(SuperCycleWar war) {
        SuperCycleGroup groupType = SuperCycleGroup.NormalWar;
        if (war != null) {
            groupType = SuperCycleGroup.getGroup(war);
        }
        if (groupType == SuperCycleGroup.SpaceWar) {
            return 1;
        }
        if (groupType == SuperCycleGroup.CarnivalWar) {
            return 2;
        }
        return 0;
    }

    /**
     * 获取最近一次结束的跨服大循环的对象
     * 
     * @return
     */
    public SuperCycleWar getLastWar() {
        SuperCycleWar lastWar = null;
        long now = Time.nowLong();
        for (SuperCycleWar war : this.currentServerWarMap.values()) {
            if (war.getMaxEndTime() < now) {
                if (lastWar == null || lastWar.getId() < war.getId()) {
                    lastWar = war;
                }
            }
        }
        return lastWar;

    }

    /**
     * 参考:时空-无主之地周期计算.xlsx
     */
    public static void main(String[] args) {
        for (int j = 0; j < 1000; j++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 14; i++) {
                long t = getSuperCycleInitTime() - Time.Week + i * Time.Day + Time.Week * 2 * j;
                sb.append(new SimpleDateFormat("yyyy-MM-dd").format(new Date(t)) + "\t");
            }
            System.out.println(sb.toString());
        }
    }

}
