package com.camelgames.doomsdayserver.supercycle;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf.SuperCycleTaskConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleMatch;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarAlli;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarRealm;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarUser;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Maps;

public class SuperCycleDbToolManager {

    public static SuperCycleDbToolManager instance = new SuperCycleDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public SuperCycleWarRealm findSuperCycleServer(long warId, int serverId) {
        return findSuperCycleServerMap(warId).get(serverId);
    }

    public Map<Integer, SuperCycleWarRealm> findSuperCycleServerMap(long warId) {
        Map<Integer, SuperCycleWarRealm> ret = Maps.newHashMap();
        List<SuperCycleWarRealm> list = this.getReadDbTool().queryList("select * from " + SuperCycleWarRealm.EntryTableName + " where war_id=" + warId,
                SuperCycleWarRealm.class, new Object[] {});
        for (SuperCycleWarRealm l : list) {
            ret.put(l.getServerId(), l);
        }
        return ret;
    }

    public SuperCycleWarUser findSuperCycleUser(long warId, long userId) {
        List<SuperCycleWarUser> list = this.getReadDbTool().queryList("select * from " + SuperCycleWarUser.EntryTableName + " where war_id=" + warId + " and user_id=" + userId,
                SuperCycleWarUser.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public Map<Long, SuperCycleWarUser> findSuperCycleUserMap(long warId, Collection<Long> userIds) {
        Map<Long, SuperCycleWarUser> map = Maps.newHashMap();
        if (userIds.size() > 0) {
            List<SuperCycleWarUser> cycleUser = this.getReadDbTool().queryList("select * from " + SuperCycleWarUser.EntryTableName + " where war_id=" + warId + " and user_id in (" + GameUtility
                    .convertListToString(userIds) + ")", SuperCycleWarUser.class, new Object[] {});
            for (SuperCycleWarUser cu : cycleUser) {
                map.put(cu.getUserId(), cu);
            }
        }
        return map;
    }

    public void createSuperCycleUser(SuperCycleWarUser user) {
        this.getWriteDbTool().save(user);
    }

    public void updateSuperCycleUser(SuperCycleWarUser user) {
        this.getWriteDbTool().update(user);
    }

    public Map<Long, SuperCycleWarAlli> findSuperCycleAlliMap(long warId, Collection<Long> alliIds) {
        Map<Long, SuperCycleWarAlli> map = Maps.newHashMap();
        if (alliIds.size() > 0) {
            List<SuperCycleWarAlli> cycleUser = this.getReadDbTool().queryList("select * from " + SuperCycleWarAlli.EntryTableName + " where war_id=" + warId + " and alliance_id in (" + GameUtility
                    .convertListToString(alliIds) + ")", SuperCycleWarAlli.class, new Object[] {});
            for (SuperCycleWarAlli cu : cycleUser) {
                map.put(cu.getAllianceId(), cu);
            }
        }
        return map;
    }

    public SuperCycleWarAlli findSuperCycleAlli(long warId, long alliId) {
        List<SuperCycleWarAlli> list = this.getReadDbTool().queryList(
                "select * from " + SuperCycleWarAlli.EntryTableName + " where war_id=" + warId + " and alliance_id = " + alliId, SuperCycleWarAlli.class,
                new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public void createSuperCycleAlli(SuperCycleWarAlli user) {
        this.getWriteDbTool().save(user);
    }

    public void updateSuperCycleAlli(SuperCycleWarAlli user) {
        this.getWriteDbTool().update(user);
    }

    public static final SuperCycleType[] STAGE_BOX_TYPES = new SuperCycleType[] {
            SuperCycleType.power_score,
            SuperCycleType.recruit_score,
            SuperCycleType.farm_score,
            SuperCycleType.npc_score,
            SuperCycleType.kill_score,
            SuperCycleType.carnival1_score
    };

    public static int stageBoxBit(int typeIndex, int tier) {
        return 1 << (typeIndex * 5 + (tier - 1));
    }

    public static String stageBatchKey(int serverId, SuperCycleBatchOperation op) {
        String uuid = op.getUuidStr();
        if (uuid != null && !uuid.isEmpty()) {
            return "u:" + uuid;
        }
        return "s" + serverId + ":id:" + op.getId();
    }

    public static final class StageBatchApplyResult {
        public final boolean realmSpaceWarTicket;
        public final Map<Long, Integer> userUnlockedMasks;
        public final int newlyAppliedCount;
        public final int replayedCount;

        public StageBatchApplyResult(boolean realmSpaceWarTicket, Map<Long, Integer> userUnlockedMasks,
                int newlyAppliedCount, int replayedCount) {
            this.realmSpaceWarTicket = realmSpaceWarTicket;
            this.userUnlockedMasks = userUnlockedMasks;
            this.newlyAppliedCount = newlyAppliedCount;
            this.replayedCount = replayedCount;
        }
    }

    private static final Set<String> ALLOWED_REWARD_FLAGS = Collections.unmodifiableSet(new HashSet<String>(
            Arrays.asList("power_reward", "recruit_reward", "farm_reward", "npc_reward", "kill_reward", "carnival1_reward", "total_reward", "space_war_ticket")));

    public void updateSuperCycleServer(SuperCycleWarRealm server) {
        this.getWriteDbTool().update(server);
    }

    private static long getTaskTarget(SuperCycleTaskConf conf, int tier) {
        switch (tier) {
        case 1: return conf.getTarget1();
        case 2: return conf.getTarget2();
        case 3: return conf.getTarget3();
        case 4: return conf.getTarget4();
        case 5: return conf.getTarget5();
        default: return 0;
        }
    }

    private static boolean isUserBoxOpen(SuperCycleWarUser u, SuperCycleType type, int tier) {
        if (type == SuperCycleType.power_score) {
            return tier == 1 ? u.isPowerBox1() : tier == 2 ? u.isPowerBox2() : tier == 3 ? u.isPowerBox3() : tier == 4 ? u.isPowerBox4() : u.isPowerBox5();
        } else if (type == SuperCycleType.recruit_score) {
            return tier == 1 ? u.isRecruitBox1() : tier == 2 ? u.isRecruitBox2() : tier == 3 ? u.isRecruitBox3() : tier == 4 ? u.isRecruitBox4() : u.isRecruitBox5();
        } else if (type == SuperCycleType.farm_score) {
            return tier == 1 ? u.isFarmBox1() : tier == 2 ? u.isFarmBox2() : tier == 3 ? u.isFarmBox3() : tier == 4 ? u.isFarmBox4() : u.isFarmBox5();
        } else if (type == SuperCycleType.npc_score) {
            return tier == 1 ? u.isNpcBox1() : tier == 2 ? u.isNpcBox2() : tier == 3 ? u.isNpcBox3() : tier == 4 ? u.isNpcBox4() : u.isNpcBox5();
        } else if (type == SuperCycleType.kill_score) {
            return tier == 1 ? u.isKillBox1() : tier == 2 ? u.isKillBox2() : tier == 3 ? u.isKillBox3() : tier == 4 ? u.isKillBox4() : u.isKillBox5();
        } else if (type == SuperCycleType.carnival1_score) {
            return tier == 1 ? u.isCarnival1Box1() : tier == 2 ? u.isCarnival1Box2() : tier == 3 ? u.isCarnival1Box3() : tier == 4 ? u.isCarnival1Box4() : u.isCarnival1Box5();
        }
        return false;
    }

    private static void setUserBoxOpen(SuperCycleWarUser u, SuperCycleType type, int tier, boolean value) {
        if (type == SuperCycleType.power_score) {
            if (tier == 1) u.setPowerBox1(value); else if (tier == 2) u.setPowerBox2(value); else if (tier == 3) u.setPowerBox3(value); else if (tier == 4) u.setPowerBox4(value); else if (tier == 5) u.setPowerBox5(value);
        } else if (type == SuperCycleType.recruit_score) {
            if (tier == 1) u.setRecruitBox1(value); else if (tier == 2) u.setRecruitBox2(value); else if (tier == 3) u.setRecruitBox3(value); else if (tier == 4) u.setRecruitBox4(value); else if (tier == 5) u.setRecruitBox5(value);
        } else if (type == SuperCycleType.farm_score) {
            if (tier == 1) u.setFarmBox1(value); else if (tier == 2) u.setFarmBox2(value); else if (tier == 3) u.setFarmBox3(value); else if (tier == 4) u.setFarmBox4(value); else if (tier == 5) u.setFarmBox5(value);
        } else if (type == SuperCycleType.npc_score) {
            if (tier == 1) u.setNpcBox1(value); else if (tier == 2) u.setNpcBox2(value); else if (tier == 3) u.setNpcBox3(value); else if (tier == 4) u.setNpcBox4(value); else if (tier == 5) u.setNpcBox5(value);
        } else if (type == SuperCycleType.kill_score) {
            if (tier == 1) u.setKillBox1(value); else if (tier == 2) u.setKillBox2(value); else if (tier == 3) u.setKillBox3(value); else if (tier == 4) u.setKillBox4(value); else if (tier == 5) u.setKillBox5(value);
        } else if (type == SuperCycleType.carnival1_score) {
            if (tier == 1) u.setCarnival1Box1(value); else if (tier == 2) u.setCarnival1Box2(value); else if (tier == 3) u.setCarnival1Box3(value); else if (tier == 4) u.setCarnival1Box4(value); else if (tier == 5) u.setCarnival1Box5(value);
        }
    }

    private static int evaluateUnlockedBoxes(SuperCycleWarUser user, Map<SuperCycleType, SuperCycleTaskConf> userConfs) {
        if (userConfs == null || userConfs.isEmpty()) {
            return 0;
        }
        int mask = 0;
        for (int typeIdx = 0; typeIdx < STAGE_BOX_TYPES.length; typeIdx++) {
            SuperCycleType type = STAGE_BOX_TYPES[typeIdx];
            SuperCycleTaskConf conf = userConfs.get(type);
            if (conf == null || !conf.hasValidRewards()) {
                continue;
            }
            long score = user.getStageScore(type);
            for (int tier = 1; tier <= 5; tier++) {
                long target = getTaskTarget(conf, tier);
                if (target > 0 && score >= target && !isUserBoxOpen(user, type, tier)) {
                    setUserBoxOpen(user, type, tier, true);
                    mask |= stageBoxBit(typeIdx, tier);
                }
            }
        }
        return mask;
    }

    private static int b2i(boolean v) {
        return v ? 1 : 0;
    }

    private static final String SQL_UPDATE_REALM_SCORES = "update " + SuperCycleWarRealm.EntryTableName
            + " set power_score=?, recruit_score=?, farm_score=?, npc_score=?, kill_score=?,"
            + " carnival1_score=?, carnival_rob_score=?, carnival_lost_score=?, total_score=? where id=?";

    private static final String SQL_UPDATE_USER_SCORES_AND_BOXES = "update " + SuperCycleWarUser.EntryTableName
            + " set server_id=?, user_name=?,"
            + " power_score=?, recruit_score=?, farm_score=?, npc_score=?, kill_score=?, carnival1_score=?, total_score=?,"
            + " power_box1=GREATEST(COALESCE(power_box1,0),?), power_box2=GREATEST(COALESCE(power_box2,0),?), power_box3=GREATEST(COALESCE(power_box3,0),?), power_box4=GREATEST(COALESCE(power_box4,0),?), power_box5=GREATEST(COALESCE(power_box5,0),?),"
            + " recruit_box1=GREATEST(COALESCE(recruit_box1,0),?), recruit_box2=GREATEST(COALESCE(recruit_box2,0),?), recruit_box3=GREATEST(COALESCE(recruit_box3,0),?), recruit_box4=GREATEST(COALESCE(recruit_box4,0),?), recruit_box5=GREATEST(COALESCE(recruit_box5,0),?),"
            + " farm_box1=GREATEST(COALESCE(farm_box1,0),?), farm_box2=GREATEST(COALESCE(farm_box2,0),?), farm_box3=GREATEST(COALESCE(farm_box3,0),?), farm_box4=GREATEST(COALESCE(farm_box4,0),?), farm_box5=GREATEST(COALESCE(farm_box5,0),?),"
            + " npc_box1=GREATEST(COALESCE(npc_box1,0),?), npc_box2=GREATEST(COALESCE(npc_box2,0),?), npc_box3=GREATEST(COALESCE(npc_box3,0),?), npc_box4=GREATEST(COALESCE(npc_box4,0),?), npc_box5=GREATEST(COALESCE(npc_box5,0),?),"
            + " kill_box1=GREATEST(COALESCE(kill_box1,0),?), kill_box2=GREATEST(COALESCE(kill_box2,0),?), kill_box3=GREATEST(COALESCE(kill_box3,0),?), kill_box4=GREATEST(COALESCE(kill_box4,0),?), kill_box5=GREATEST(COALESCE(kill_box5,0),?),"
            + " carnival1_box1=GREATEST(COALESCE(carnival1_box1,0),?), carnival1_box2=GREATEST(COALESCE(carnival1_box2,0),?), carnival1_box3=GREATEST(COALESCE(carnival1_box3,0),?), carnival1_box4=GREATEST(COALESCE(carnival1_box4,0),?), carnival1_box5=GREATEST(COALESCE(carnival1_box5,0),?)"
            + " where id=?";

    private static final String SQL_UPDATE_ALLI_SCORES = "update " + SuperCycleWarAlli.EntryTableName
            + " set server_id=?, alli_name=?,"
            + " power_score=?, recruit_score=?, farm_score=?, npc_score=?, kill_score=?,"
            + " carnival1_score=?, carnival_rob_score=?, carnival_lost_score=?, total_score=? where id=?";

    /**
     * Atomically and idempotently applies a super-cycle stage batch in a dedicated cross-DB transaction.
     * Serializes concurrent JVMs on (war_id, server_id) via super_cycle_war_realm FOR UPDATE, records
     * per-operation idempotency and unlocked box bitmask in opening_cycle_batch_applied in the same
     * transaction as realm/user/alliance score and box updates, and restores unlocked box masks on replay.
     */
    public StageBatchApplyResult applyStageBatch(long warId, int serverId, List<SuperCycleBatchOperation> batchList,
            Map<Long, Map<SuperCycleType, SuperCycleTaskConf>> localUserTaskConfs) {
        JdbcDBTool writeTool = GameStorageManager.getInstance().getStandaloneCrossKingdomWarDbTool();
        writeTool.beginTransaction();
        try {
            List<SuperCycleWarRealm> realms = writeTool.queryList(
                    "select * from " + SuperCycleWarRealm.EntryTableName + " where war_id=? and server_id=? order by id asc limit 1 for update",
                    SuperCycleWarRealm.class, new Object[] { warId, serverId });
            if (realms.isEmpty()) {
                writeTool.rollbackTransaction();
                return null;
            }
            SuperCycleWarRealm server = realms.get(0);

            Set<Long> userIds = new TreeSet<Long>();
            Set<Long> alliIds = new TreeSet<Long>();
            for (SuperCycleBatchOperation op : batchList) {
                userIds.add(op.getUserId());
                if (op.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
                    alliIds.add(op.getAllianceId());
                }
            }

            Map<Long, SuperCycleWarUser> updateUserMap = new LinkedHashMap<Long, SuperCycleWarUser>();
            if (!userIds.isEmpty()) {
                List<SuperCycleWarUser> lockedUsers = writeTool.queryList(
                        "select * from " + SuperCycleWarUser.EntryTableName + " where war_id=? and user_id in ("
                                + GameUtility.convertListToString(userIds) + ") order by id asc for update",
                        SuperCycleWarUser.class, new Object[] { warId });
                for (SuperCycleWarUser u : lockedUsers) {
                    if (!updateUserMap.containsKey(u.getUserId())) {
                        updateUserMap.put(u.getUserId(), u);
                    }
                }
            }

            Map<Long, SuperCycleWarAlli> updateAlliMap = new LinkedHashMap<Long, SuperCycleWarAlli>();
            if (!alliIds.isEmpty()) {
                List<SuperCycleWarAlli> lockedAllis = writeTool.queryList(
                        "select * from " + SuperCycleWarAlli.EntryTableName + " where war_id=? and alliance_id in ("
                                + GameUtility.convertListToString(alliIds) + ") order by id asc for update",
                        SuperCycleWarAlli.class, new Object[] { warId });
                for (SuperCycleWarAlli a : lockedAllis) {
                    if (!updateAlliMap.containsKey(a.getAllianceId())) {
                        updateAlliMap.put(a.getAllianceId(), a);
                    }
                }
            }

            Map<Long, SuperCycleWarUser> createUserMap = new LinkedHashMap<Long, SuperCycleWarUser>();
            Map<Long, SuperCycleWarAlli> createAlliMap = new LinkedHashMap<Long, SuperCycleWarAlli>();
            Set<Long> dirtyUserIds = new HashSet<Long>();
            Set<Long> dirtyAlliIds = new HashSet<Long>();
            Map<Long, Integer> userUnlockedMasks = new TreeMap<Long, Integer>();
            int newlyApplied = 0;
            int replayed = 0;

            for (SuperCycleBatchOperation o : batchList) {
                String batchKey = stageBatchKey(serverId, o);
                int inserted = writeTool.executeUpdate(
                        "insert ignore into opening_cycle_batch_applied(war_id, batch_key, server_id, batch_id, user_id, unlocked_mask) values(?,?,?,?,?,0)",
                        new Object[] { warId, batchKey, serverId, o.getId(), o.getUserId() });
                if (inserted == 1) {
                    newlyApplied++;
                    server.addBatchOperation(o);
                    LoggerService.debug("super_cycle_batch_event warId={},server={},{}={}+{}+{}+{}+{}+{}+{}+{}", warId, server.getServerId(), server.getTotalScore(),
                            server.getPowerScore(), server.getRecruitScore(), server.getKillScore(), server.getFarmScore(), server.getNpcScore(),
                            server.getCarnival1Score(), server.getCarnivalRobScore(), server.getCarnivalLostScore());

                    SuperCycleWarUser user = updateUserMap.get(o.getUserId());
                    if (user == null) {
                        user = createUserMap.get(o.getUserId());
                        if (user == null) {
                            user = new SuperCycleWarUser();
                            user.setWarId(warId);
                            user.setUserId(o.getUserId());
                            createUserMap.put(user.getUserId(), user);
                        }
                    }
                    user.addBatchOperation(o);
                    dirtyUserIds.add(o.getUserId());
                    LoggerService.debug("super_cycle_batch_event warId={},user={},{}={}+{}+{}+{}+{}+{}", warId, user.getUserId(), user.getTotalScore(),
                            user.getPowerScore(), user.getRecruitScore(), user.getKillScore(), user.getFarmScore(), user.getNpcScore(), user.getCarnival1Score());

                    int opMask = evaluateUnlockedBoxes(user, localUserTaskConfs.get(o.getUserId()));
                    if (opMask != 0) {
                        writeTool.executeUpdate(
                                "update opening_cycle_batch_applied set unlocked_mask=? where war_id=? and batch_key=?",
                                new Object[] { opMask, warId, batchKey });
                        Integer prev = userUnlockedMasks.get(o.getUserId());
                        userUnlockedMasks.put(o.getUserId(), (prev == null ? 0 : prev.intValue()) | opMask);
                    }

                    if (o.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
                        SuperCycleWarAlli alli = updateAlliMap.get(o.getAllianceId());
                        if (alli == null) {
                            alli = createAlliMap.get(o.getAllianceId());
                            if (alli == null) {
                                alli = new SuperCycleWarAlli();
                                alli.setWarId(warId);
                                alli.setAllianceId(o.getAllianceId());
                                createAlliMap.put(o.getAllianceId(), alli);
                            }
                        }
                        alli.addBatchOperation(o);
                        dirtyAlliIds.add(o.getAllianceId());
                        LoggerService.debug("super_cycle_batch_event warId={},alli={},{}={}+{}+{}+{}+{}+{}+{}+{}", warId, alli.getAllianceId(), alli.getTotalScore(),
                                alli.getPowerScore(), alli.getRecruitScore(), alli.getKillScore(), alli.getFarmScore(), alli.getNpcScore(), alli.getCarnival1Score(),
                                alli.getCarnivalRobScore(), alli.getCarnivalLostScore());
                    }
                } else {
                    replayed++;
                    int persistedMask = writeTool.getJdbcTemplate().queryForInt(
                            "select unlocked_mask from opening_cycle_batch_applied where war_id=? and batch_key=?",
                            new Object[] { warId, batchKey });
                    if (persistedMask != 0) {
                        Integer prev = userUnlockedMasks.get(o.getUserId());
                        userUnlockedMasks.put(o.getUserId(), (prev == null ? 0 : prev.intValue()) | persistedMask);
                    }
                }
            }

            if (newlyApplied > 0) {
                writeTool.executeUpdate(SQL_UPDATE_REALM_SCORES, new Object[] {
                        server.getPowerScore(), server.getRecruitScore(), server.getFarmScore(), server.getNpcScore(),
                        server.getKillScore(), server.getCarnival1Score(), server.getCarnivalRobScore(),
                        server.getCarnivalLostScore(), server.getTotalScore(), server.getId()
                });
                for (SuperCycleWarUser c : createUserMap.values()) {
                    writeTool.save(c);
                }
                for (SuperCycleWarUser c : updateUserMap.values()) {
                    if (!dirtyUserIds.contains(c.getUserId())) {
                        continue;
                    }
                    writeTool.executeUpdate(SQL_UPDATE_USER_SCORES_AND_BOXES, new Object[] {
                            c.getServerId(), c.getUserName(),
                            c.getPowerScore(), c.getRecruitScore(), c.getFarmScore(), c.getNpcScore(),
                            c.getKillScore(), c.getCarnival1Score(), c.getTotalScore(),
                            b2i(c.isPowerBox1()), b2i(c.isPowerBox2()), b2i(c.isPowerBox3()), b2i(c.isPowerBox4()), b2i(c.isPowerBox5()),
                            b2i(c.isRecruitBox1()), b2i(c.isRecruitBox2()), b2i(c.isRecruitBox3()), b2i(c.isRecruitBox4()), b2i(c.isRecruitBox5()),
                            b2i(c.isFarmBox1()), b2i(c.isFarmBox2()), b2i(c.isFarmBox3()), b2i(c.isFarmBox4()), b2i(c.isFarmBox5()),
                            b2i(c.isNpcBox1()), b2i(c.isNpcBox2()), b2i(c.isNpcBox3()), b2i(c.isNpcBox4()), b2i(c.isNpcBox5()),
                            b2i(c.isKillBox1()), b2i(c.isKillBox2()), b2i(c.isKillBox3()), b2i(c.isKillBox4()), b2i(c.isKillBox5()),
                            b2i(c.isCarnival1Box1()), b2i(c.isCarnival1Box2()), b2i(c.isCarnival1Box3()), b2i(c.isCarnival1Box4()), b2i(c.isCarnival1Box5()),
                            c.getId()
                    });
                }
                for (SuperCycleWarAlli c : createAlliMap.values()) {
                    writeTool.save(c);
                }
                for (SuperCycleWarAlli c : updateAlliMap.values()) {
                    if (!dirtyAlliIds.contains(c.getAllianceId())) {
                        continue;
                    }
                    writeTool.executeUpdate(SQL_UPDATE_ALLI_SCORES, new Object[] {
                            c.getServerId(), c.getAlliName(),
                            c.getPowerScore(), c.getRecruitScore(), c.getFarmScore(), c.getNpcScore(),
                            c.getKillScore(), c.getCarnival1Score(), c.getCarnivalRobScore(),
                            c.getCarnivalLostScore(), c.getTotalScore(), c.getId()
                    });
                }
            }

            writeTool.commitTransaction();
            return new StageBatchApplyResult(server.isSpaceWarTicket(), userUnlockedMasks, newlyApplied, replayed);
        } catch (Throwable t) {
            try {
                writeTool.rollbackTransaction();
            } catch (Throwable rb) {
                LoggerService.error("rollback super_cycle stage batch failed", rb);
            }
            if (t instanceof RuntimeException) {
                throw (RuntimeException) t;
            }
            throw new RuntimeException(t);
        }
    }

    /**
     * Atomically updates only the settled reward flag columns on super_cycle_war_realm
     * inside a dedicated cross-DB transaction (invoked only after game-DB commit succeeds).
     */
    public void markRealmRewardFlags(long warId, int serverId, List<String> flagColumns) {
        if (flagColumns == null || flagColumns.isEmpty()) {
            return;
        }
        StringBuilder sql = new StringBuilder("update ").append(SuperCycleWarRealm.EntryTableName).append(" set ");
        for (int i = 0; i < flagColumns.size(); i++) {
            String col = flagColumns.get(i);
            if (!ALLOWED_REWARD_FLAGS.contains(col)) {
                throw new IllegalArgumentException("Invalid super_cycle_war_realm reward flag: " + col);
            }
            if (i > 0) {
                sql.append(", ");
            }
            sql.append(col).append("=1");
        }
        sql.append(" where war_id=? and server_id=?");
        JdbcDBTool writeTool = GameStorageManager.getInstance().getStandaloneCrossKingdomWarDbTool();
        writeTool.beginTransaction();
        try {
            writeTool.executeUpdate(sql.toString(), new Object[] { warId, serverId });
            writeTool.commitTransaction();
        } catch (Throwable t) {
            try {
                writeTool.rollbackTransaction();
            } catch (Throwable rb) {
                LoggerService.error("rollback markRealmRewardFlags failed", rb);
            }
            if (t instanceof RuntimeException) {
                throw (RuntimeException) t;
            }
            throw new RuntimeException(t);
        }
    }

    public SuperCycleTime findSuperCycleTime(int serverId) {
        List<SuperCycleTime> list = this.getReadDbTool().queryList("select * from " + SuperCycleTime.EntryTableName + " where server_id=" + serverId, SuperCycleTime.class, new Object[] {});
        for (SuperCycleTime l : list) {
            if (l.getServerId() == serverId) {
                return l;
            }
        }
        return null;
    }

    public void createSuperCycleTime(SuperCycleTime t) {
        this.getWriteDbTool().save(t);
    }

    public void updateSuperCycleTime(SuperCycleTime t) {
        this.getWriteDbTool().update(t);
    }

    public ConcurrentMap<Long, SuperCycleWar> loadSpecifyWars(List<Long> warIds) {
        ConcurrentMap<Long, SuperCycleWar> map = Maps.newConcurrentMap();
        if (!warIds.isEmpty()) {
            List<SuperCycleWar> warList = this.getReadDbTool().queryList("select * from " + SuperCycleWar.EntryTableName + " where id in (" + GameUtility.convertListToString(warIds) + ")",
                    SuperCycleWar.class, new Object[] {});
            for (SuperCycleWar war : warList) {
                map.put(war.getId(), war);
            }

            List<SuperCycleWarRealm> realmList = this.getReadDbTool().queryList("select * from " + SuperCycleWarRealm.EntryTableName + " where war_id in (" + GameUtility.convertListToString(warIds)
                    + ")", SuperCycleWarRealm.class, new Object[] {});
            for (SuperCycleWarRealm realm : realmList) {
                SuperCycleWar war = map.get(realm.getWarId());
                if (war != null) {
                    war.addRealm(realm);
                }
            }
        }
        return map;
    }

    public ConcurrentMap<Long, SuperCycleWar> loadServerWars(int serverId) {
        List<Long> warIds = this.getReadDbTool().getJdbcTemplate()
                .queryForList("select distinct war_id from " + SuperCycleWarRealm.EntryTableName + " where server_id=" + ConstantConfig.server_id, Long.class);
        return SuperCycleDbToolManager.instance.loadSpecifyWars(warIds);
    }

    public SuperCycleMatch findMatch(long weekStartTime, int serverId) {
        List<SuperCycleMatch> list = this.getReadDbTool().queryList("select * from " + SuperCycleMatch.EntryTableName + " where server_id=? and week_start_time=?", SuperCycleMatch.class,
                new Object[] { serverId, weekStartTime });
        return list.isEmpty() ? null : list.get(0);
    }

    public void createMatch(SuperCycleMatch match) {
        this.getWriteDbTool().save(match);
    }
    
}
