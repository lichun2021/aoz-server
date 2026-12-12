package com.camelgames.legendwarserver.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.LegendWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LegendWarActivityConf.LegendWarActivityGroupConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.legendwar.bean.LegendAlliInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerConfig;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagAlliance;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagServer;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.WorldLegendLoader;
import com.camelgames.legendwarserver.world.WorldLegendMessage;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.legendwarserver.world.WorldLegendWar;
import com.camelgames.legendwarserver.world.WorldLegendWarManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class LegendService {

    public static LegendService instance;

    protected GameStorageManager storageManager;

    public LegendService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public LegendUserInfo findLegendUser(long userId) {
        if (userId == UserInfo.NPC_USER) {
            LegendUserInfo user = new LegendUserInfo();
            user.setId(UserInfo.NPC_USER);
            return user;
        }
        return this.storageManager.get(LegendUserInfo.class, userId);
    }

    public LegendAlliInfo findLegendAlli(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return null;
        return this.storageManager.get(LegendAlliInfo.class, allianceId);
    }

    public List<LegendUserInfo> findLegendMemberList(long allianceId) {
        return this.storageManager.query(LegendUserInfo.class, allianceId);
    }

    public void createLegendWar(LegendWar war) {
        this.storageManager.create(war);
        WorldLegendWarManager.getInstance().refreshWar(war.getId());
        syncWar(war);
    }

    public void updateLegendWar(LegendWar war) {
        this.storageManager.update(war);
        WorldLegendWarManager.getInstance().refreshWar(war.getId());
        syncWar(war);
    }

    public LegendWar findLegendWar(long warId) {
        return this.storageManager.get(LegendWar.class, warId);
    }

    public LegendUserInfo findLegendMember(long allianceId, long userId) {
        List<LegendUserInfo> list = findLegendMemberList(allianceId);
        for (LegendUserInfo l : list) {
            if (l.getId() == userId) {
                return l;
            }
        }
        return null;
    }

    public List<Long> findLegendMemberIdList(long allianceId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + LegendUserInfo.EntryTableName + " where alliance_id=" + allianceId,
                Long.class);
    }

    public void updateLegendUser(LegendUserInfo user) {
        if (user.isNpc()) {
            LoggerService.error("update npcuser", new RuntimeException());
            return;
        }
        this.storageManager.update(user);
    }

    public void updateLegendAlli(LegendAlliInfo alli) {
        this.storageManager.update(alli);
    }

    public LegendUserInfo findChief(long allianceId) {
        List<LegendUserInfo> chiefs = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + LegendUserInfo.EntryTableName + " where alliance_id=" + allianceId
                + " and alliance_rank=" + ConstantConfig.alliance_member_rank5, LegendUserInfo.class, new Object[] {});
        return chiefs.size() == 1 ? chiefs.get(0) : null;
    }

    public boolean hasBattleTroop(long userId) {
        List<LegendWarTroop> troops = LegendTroopService.instance.getTroopInfoList(userId);
        for (LegendWarTroop troop : troops) {
            if (troop.getStatus() == TroopStatus.battle)
                return true;
        }
        return false;
    }

    public LegendAlliInfo getMapNodeAlliance(LegendMapNode node) {
        if (node.getUserId() == UserInfo.NO_USER || node.getUserId() == UserInfo.NPC_USER) {
            return null;
        } else {
            return LegendService.instance.findLegendAlli(findLegendUser(node.getUserId()).getAllianceId());
        }
    }

    public int getUserEffectValue(long userId, TechEffectType effectType) {
        WorldLegendUser wu = WorldLegendUserManager.getInstance().getUserRead(userId);
        return wu != null && wu.getBuffs().containsKey(effectType.id()) ? wu.getBuffs().get(effectType.id()) : 0;
    }

    public void createWar(LegendWarActivityConf actConf) {
        long activityId = actConf.getId();

        int matchedCount = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + LegendWar.EntryTableName + " where activity_id="
                + activityId);
        if (matchedCount > 0) {
            return;
        }

        for (LegendWarActivityGroupConf group : actConf.getGroups()) {
            if (group.getBattleServerId() == 0)
                continue;
            List<Integer> servers = Lists.newArrayList(group.getServers());
            Collections.shuffle(servers, new Random(Time.nowLong()));
            for (int i = 0; i < servers.size(); i += group.getNum()) {
                List<Integer> sub = Lists.newArrayList();
                for (int j = 0; j < group.getNum(); j++) {
                    sub.add(servers.get(i + j));
                }
                int startTime = (int) (actConf.getBase().getBeginTime() + group.getDay() * Time.Day / Time.Second);

                LegendWar war = new LegendWar();
                war.setStatus(LegendWarStatus.Wait1);
                war.setStartTime(startTime);
                war.setEndTime((int) (startTime + Time.Day / Time.Second));
                
                List<Float> fightTime = ConfigManager.getInstance().getLegendWarConstantConf().getFightTime();
                if (fightTime.size() >= 2) {
                    war.setFight1(startTime + (int) (3600 * fightTime.get(0)));
                    war.setFight1End(startTime + (int) (3600 * fightTime.get(1)));
                }
                if (fightTime.size() >= 4) {
                    war.setFight2(startTime + (int) (3600 * fightTime.get(2)));
                    war.setFight2End(startTime + (int) (3600 * fightTime.get(3)));
                }
                if (fightTime.size() >= 6) {
                    war.setFight3(startTime + (int) (3600 * fightTime.get(4)));
                    war.setFight3End(startTime + (int) (3600 * fightTime.get(5)));
                }
                if (fightTime.size() >= 8) {
                    war.setFight4(startTime + (int) (3600 * fightTime.get(6)));
                    war.setFight4End(startTime + (int) (3600 * fightTime.get(7)));
                }
//                
//                war.setFight1(startTime);
//                war.setFight1End(war.getFight1() + GlobalConf.instance.getLegendWarFightTime());
//                war.setFight2(startTime + (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()));
//                war.setFight2End(war.getFight2() + GlobalConf.instance.getLegendWarFightTime());
//                war.setFight3(startTime + 2 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()));
//                war.setFight3End(war.getFight3() + GlobalConf.instance.getLegendWarFightTime());
//                war.setFight4(startTime + 3 * (GlobalConf.instance.getLegendWarFightTime() + GlobalConf.instance.getLegendWarWaitTime()));
//                war.setFight4End(war.getFight4() + GlobalConf.instance.getLegendWarFightTime());
                war.setServers(Lists.newArrayList(sub));
                war.setBattleServerId(group.getBattleServerId());
                war.setActivityId(activityId);
                this.createLegendWar(war);

                for (int serverId : war.getServers()) {
                    LegendWarFlagServer flag = LegendWarFlagService.instance.findFlagServer(war.getId(), serverId);
                    if (flag == null) {
                        flag = new LegendWarFlagServer();
                        flag.setWarId(war.getId());
                        flag.setServerId(serverId);
                        LegendWarFlagService.instance.createFlag(flag);
                    }
                }

                if (war.getBattleServerId() == ConstantConfig.server_id) {
                    WorldLegendLoader.getInstance().loadWar(war.getId());
                }
            }
        }
    }

    public void syncWar(LegendWar war) {
        List<LegendWarFlagServer> servers = LegendWarFlagService.instance.findFlagServer(war.getId());
        for (LegendWarFlagServer server : servers) {
            RPCLWSyncWar.Response resp = new RPCLWSyncWar.Response();
            resp.warId = war.getId();
            resp.startTime = war.getStartTime();
            resp.endTime = war.getEndTime();
            resp.status = war.getStatus().id();
            resp.fight1 = war.getFight1();
            resp.fight1End = war.getFight1End();
            resp.fight2 = war.getFight2();
            resp.fight2End = war.getFight2End();
            resp.fight3 = war.getFight3();
            resp.fight3End = war.getFight3End();
            resp.fight4 = war.getFight4();
            resp.fight4End = war.getFight4End();
            resp.servers = war.getServers();
            resp.battleServerId = war.getBattleServerId();
            resp.activityId = war.getActivityId();

            int stage = 0;
            switch (war.getStatus()) {
            case Wait2:
                stage = 1;
                break;
            case Wait3:
                stage = 2;
                break;
            case Wait4:
                stage = 3;
                break;
            case WaitFinish:
            	if (war.getFight4() > 0) {
                    stage = 4;
                } else {
                    stage = 3;
                }
                break;
            }
            if (stage > 0) {
                String scoreName = "score" + stage;
                resp.stage = stage;
                resp.relamScore = queryRelamScore(war.getId(), server.getServerId(), scoreName);
                resp.alliScore = queryAlliScore(war.getId(), server.getServerId(), scoreName);
                resp.userScore = queryUserScore(war.getId(), server.getServerId(), scoreName);
                resp.allWarTroops = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + LegendWarTroop.EntryName + " where war_id=" + war
                        .getId(), Long.class);
            }
            resp.success = true;
            resp.sid = 0;

            WorldLegendMessage msg = new WorldLegendMessage(server.getServerId(), resp);
            WorldLegendMessageManager.instance.commitToSend(msg);
        }
    }

    public boolean isMinBattleServerId() {
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + LegendServerConfig.EntryTableName + " where status=1",
                Integer.class);
        int min = GameUtility.min(servers);
        return min == ConstantConfig.server_id;
    }

    public int rdmBattleServerId() {
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + LegendServerConfig.EntryTableName + " where status=1",
                Integer.class);
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int serverId : servers) {
            fac.add(serverId, 1000);
        }
        return fac.get();
    }

    public boolean hasNoTroop(long userId) {
        return LegendTroopService.instance.getTroopInfoList(userId).size() == 0;
    }

    public WorldLegendWar getCurrentWar(long userId) {
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (user.getJoinWarId() > 0) {
            return WorldLegendWarManager.getInstance().getWarRead(user.getJoinWarId());
        }
        return null;
    }

    private long queryRelamScore(long warId, int serverId, String scoreName) {
        long relamScore = 0;
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select server_id, " + scoreName + " as score from " + LegendWarFlagServer.EntryTableName
                + " where war_id=? and server_id=?", new Object[] { warId, serverId });
        for (Map row : resultMap) {
            long score = ((Number) row.get("score")).longValue();
            int server_id = ((Number) row.get("server_id")).intValue();
            if (server_id == serverId) {
                relamScore = score;
            }
        }
        return relamScore;
    }

    private List<Long> queryAlliScore(long warId, int serverId, String scoreName) {
        List<Long> ret = Lists.newArrayList();
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select alliance_id, " + scoreName + " as score from " + LegendWarFlagAlliance.EntryTableName
                + " where war_id=? and server_id=?", new Object[] { warId, serverId });
        for (Map row : resultMap) {
            long score = ((Number) row.get("score")).longValue();
            long alliance_id = ((Number) row.get("alliance_id")).longValue();
            ret.add(alliance_id);
            ret.add(score);
        }
        return ret;
    }

    private List<Long> queryUserScore(long warId, int serverId, String scoreName) {
        List<Long> ret = Lists.newArrayList();
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select user_id, " + scoreName + " as score from " + LegendWarFlagUser.EntryTableName
                + " where war_id=? and server_id=?", new Object[] { warId, serverId });
        for (Map row : resultMap) {
            long score = ((Number) row.get("score")).longValue();
            long user_id = ((Number) row.get("user_id")).longValue();
            ret.add(user_id);
            ret.add(score);
        }
        return ret;
    }

    @Deprecated
    public boolean needSync(long userId) { //有可能存在性能问题，用WorldLegendUserManager.joinWar代替
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        return user != null && user.getJoinWarId() > 0;
    }

    public void createLegendAlli(LegendAlliInfo alli) {
        this.storageManager.create(alli);
    }

    public void createLegendUser(LegendUserInfo user) {
        this.storageManager.create(user);
    }

    public void updateAlliUserData(ViewLWEnterData enterData) {
        ViewLegendAlliInfo viewAlli = enterData.viewAlli;
        if (viewAlli != null) {
            LegendAlliInfo alli = LegendService.instance.findLegendAlli(viewAlli.id);
            if (alli == null) {
                alli = new LegendAlliInfo();
                alli.fillData(viewAlli);
                createLegendAlli(alli);
            } else {
                alli.fillData(viewAlli);
                updateLegendAlli(alli);
            }
        }

        ViewLegendUserInfo viewUser = enterData.viewUser;
        if (viewUser != null) {
            LegendUserInfo user = LegendService.instance.findLegendUser(viewUser.id);
            if (user == null) {
                user = new LegendUserInfo();
                user.fill(viewUser);
                createLegendUser(user);
            } else {
                user.fill(viewUser);
                updateLegendUser(user);
            }
        }
    }

}
