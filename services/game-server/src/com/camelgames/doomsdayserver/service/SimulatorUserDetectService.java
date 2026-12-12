package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.SimulatorUserLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCAction;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Interner;
import com.google.common.collect.Interners;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class SimulatorUserDetectService {
    public static SimulatorUserDetectService instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;
    private ConcurrentHashMap<Long, SimulatorUserRecord> records = new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String, Integer> ipCount = new ConcurrentHashMap<>(); // 相同ip次数
    private static ConcurrentHashMap<String, Boolean> ipSimulators = new ConcurrentHashMap<>(); // 使用模拟器的ip

    private static Interner<String> pool = Interners.newWeakInterner();

    public SimulatorUserDetectService() {
        instance = this;
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    reset();
                }
            }
        }, Time.Day, Time.Day);
    }

    private void confirmUser(long userId, int count, String ip) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);

        int cityLevel = user.getCityLevel();
        float paidAmount = PaymentService.instance.getPaidAmount(userId);
        boolean forbidden = false;
        String forbiddenStatus = "";

        if (ValveManager.instance.getCheckSimulatorUser() == 2) {
            if (cityLevel >= 20) {
                forbiddenStatus = "没有进行自动封禁，玩家等级高";
            } else if (paidAmount >= 20) {
                forbiddenStatus = "没有进行自动封禁,付费大于20";
            }
            else {
                forbidden = true;
                forbiddenStatus = "自动封禁";
            }
        } else {
            forbiddenStatus = "没有打开自动封禁开关";
        }
        if (forbidden) {
            BanService.instance.addGlobalBanForBot(userId, user.getFromServerId(), "疑似使用模拟器,重复创建账号次数:" + count);
        }
        RewardLog log = new RewardLog(cityLevel, count, paidAmount > 0 ? 1 : 0, forbiddenStatus, String.valueOf(paidAmount), ip);
        log.setLogName("simulator_user_detect");
        RequestContext.addRewardLog(userId, log);
        LoggerService.debug("find simulator client user! ip={} user={}, cityLevel={}, paid={}, count={}", ip, userId, cityLevel, paidAmount, count);
    }


    public void onBootstrap() {
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {
            @Override
            public void exec() {
                JdbcDBTool dbTool = OperateLogService.instance.getStorageManager().getDbTool();
                List<SimulatorUserLog> logs = dbTool.queryList("select * from simulator_user_log where log_time<" + (Time.nowInt() - 2 * Time.DailyTime)  +
                        " and confirm_time=0 limit 100;", SimulatorUserLog.class, new Object[] {});
                if (logs.size() > 0) {
                    List<Long> confirmIds = new ArrayList<>();
                    List<Long> deleteIds = new ArrayList<>();
                    for (SimulatorUserLog log : logs) {
                        if (WorldUserManager.getInstance().isLocalUser(log.getId())) {
                            confirmIds.add(log.getId());
                            confirmUser(log.getId(), log.getCount(), log.getIp());
                        } else {
                            deleteIds.add(log.getId());
                        }
                    }
                    if (confirmIds.size() > 0) {
                        dbTool.getJdbcTemplate().execute("update simulator_user_log set confirm_time=" + Time.nowInt() + " where id in (" + GameUtility.convertListToString(confirmIds) + ")");
                    }
                    if (deleteIds.size() > 0) {
                        dbTool.getJdbcTemplate().execute("delete from simulator_user_log where id in (" + GameUtility.convertListToString(deleteIds) + ")");
                    }
                }
            }

            @Override
            public String getId() {
                return SimulatorUserDetectService.class.getSimpleName();
            }
        }, Time.Minute * 10, Time.Minute * 10);
    }

    public void reset() {
        records.clear();
        ipCount.clear();
        ipSimulators.clear();
        LoggerService.debug("SimulatorUserDetectService clear all records!");
    }

    public void checkUserRequest(UserInfo user, RequestMessage req, String ip) {
        int now = Time.nowInt();
        if (now - user.getCreateTime() >= Time.DailyTime) {
            // 只对新号做检查
            return;
        }
        int action = req.getAction();
        if (action == RPCAction.useSkill.id()) {
            RPCUseSkill.Request rpc = (RPCUseSkill.Request) req;
            if (rpc.gid == SkillType.RichHarvest.id()) {
                SimulatorUserRecord record = records.computeIfAbsent(user.getId(), k -> new SimulatorUserRecord(user.getId()));
                record.startLog(req, ip);
            }
        } else if (action == RPCAction.getRecommendServer.id()) {
            if (!records.containsKey(user.getId())) {
                return;
            }
            SimulatorUserRecord record = records.get(user.getId());
            synchronized (pool.intern(ip)) {
                if (record.check(req, ip)) {
                    ipCount.putIfAbsent(ip, 0);
                    int count = ipCount.compute(ip, (k, v) -> v + 1);
                    if (ipSimulators.getOrDefault(ip, false)) {
                        findSimulator(user.getId());
                    } else {
                        if (count >= 3) {
                            ipSimulators.put(ip, true);
                            for (SimulatorUserRecord r : records.values()) {
                                if (r.ip.equals(ip)) {
                                    findSimulator(r.userId);
                                }
                            }
                        }
                    }
                } else {
                    records.remove(user.getId());
                }
            }

        }
    }


    private void findSimulator(long userId) {
        SimulatorUserRecord record = records.get(userId);
        if (record.checked) {
            return;
        }
        record.checked = true;
        SimulatorUserLog log = AccountService.instance.findLog(userId);
        if (log == null) {
            log = new SimulatorUserLog();
            log.setId(userId);
            log.setLogTime(Time.nowInt());
            log.setCount(ipCount.get(record.ip));
            log.setIp(record.ip);
            AccountService.instance.create(log);
        }
    }

    static class Request {
        int action;
        long timestamp;
    }

    static class SimulatorUserRecord {
        long userId;
        LinkedList<Request> requests = new LinkedList<>();
        String ip;
        boolean checked;

        public SimulatorUserRecord(long userId) {
            this.userId = userId;
        }

        public void startLog(RequestMessage req, String ip) {
            this.ip = ip;
            Request request = new Request();
            request.action = req.getAction();
            request.timestamp = Time.nowLong();
            requests.add(request);
        }

        public boolean check(RequestMessage req, String ip) {
            this.ip = ip;
            Request lastRequest = requests.getLast();
            Request request = new Request();
            request.action = req.getAction();
            request.timestamp = Time.nowLong();
            requests.add(request);
            long now = Time.nowLong();
            if (lastRequest.action == RPCAction.useSkill.id() && now - lastRequest.timestamp <= 5 * Time.Minute) { // 5分钟之前有一次丰收技能，疑似模拟器
                return true;
            }
            return false;
        }

    }

}
