package com.camelgames.royalwarserver.service;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStagePassOut;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf.RoyalWarGroupConf;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarPassOut;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.RoyalWarAirdropConf;
import com.camelgames.doomsdayserver.configs.RoyalWarConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConstantConf;
import com.camelgames.doomsdayserver.configs.RoyalWarStageConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalAlliInfo;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalServerConfig;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarAirdrop;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagServer;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarInspire;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarJoinLog;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarScoreFlag;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarUserWatch;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWEnterData;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWFieldScore;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWRank;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUserBattleField;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarBuff;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.schedule.RoyalFinishCityBuffEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.world.WorldRoyalAlliance;
import com.camelgames.royalwarserver.world.WorldRoyalAllianceManager;
import com.camelgames.royalwarserver.world.WorldRoyalLoader;
import com.camelgames.royalwarserver.world.WorldRoyalMessage;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWar;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class RoyalService {
    public static RoyalService instance;
    protected GameStorageManager storageManager;

    public RoyalService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public boolean isMinBattleServerId() {
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + RoyalServerConfig.EntryTableName + " where status=1",
                Integer.class);
        int min = GameUtility.min(servers);
        return min == ConstantConfig.server_id;
    }

    public void createWar(RoyalWarActivityConf actConf) {
        if (hadCreateWar(actConf.getId())) {
            return;
        }
        RoyalWarConstantConf conf = ConfigManager.getInstance().getRoyalWarConstantConf();
        if (conf == null) {
            LoggerService.error("RoyalService createWar RoyalWarConstantConf null");
            return;
        }
        List<Integer> fightTime = conf.getFightTime();
        int fight1Time = fightTime.isEmpty() ? 5 : fightTime.get(0);
        int fight2Time = fightTime.size() < 2 ? 13 : fightTime.get(1);
        int fight3Time = fightTime.size() < 3 ? 21 : fightTime.get(2);
        List<RoyalWarStageConf> stageConfs = ConfigManager.getInstance().getRoyalWarStageConfs();
        int stage1Time = stageConfs.get(0).getStageDuration();
        int stage2Time = stageConfs.get(1).getStageDuration();
        int stage3Time = stageConfs.get(2).getStageDuration();

        for (RoyalWarGroupConf group : actConf.getGroupConfs()) {
            if (group.getBattleServerId() == 0) {
                continue;
            }

            int time = actConf.getBase().getBeginTime();
            RoyalWar war = new RoyalWar();
            war.setPreviewTime(time);
            time = (int) (time + actConf.getShowHours() * Time.Hour / Time.Second);
            war.setStartTime(time);
            war.setFight1S1((int) (time + fight1Time * Time.Hour / Time.Second));
            war.setFight1S2(war.getFight1S1() + stage1Time);
            war.setFight1S3(war.getFight1S2() + stage2Time);
            war.setFight1End(war.getFight1S3() + stage3Time);

            war.setFight2S1((int) (time + fight2Time * Time.Hour / Time.Second));
            war.setFight2S2(war.getFight2S1() + stage1Time);
            war.setFight2S3(war.getFight2S2() + stage2Time);
            war.setFight2End(war.getFight2S3() + stage3Time);

            war.setFight3S1((int) (time + fight3Time * Time.Hour / Time.Second));
            war.setFight3S2(war.getFight3S1() + stage1Time);
            war.setFight3S3(war.getFight3S2() + stage2Time);
            war.setFight3End(war.getFight3S3() + stage3Time);
            time = (int) (time + Time.Day / Time.Second);
            war.setEndTime(time);
            time = (int) (time + actConf.getResultHours() * Time.Hour / Time.Second);
            war.setEndviewTime(time);
            List<Integer> allServers = Lists.newArrayList();
            List<List<Integer>> servers = Lists.newArrayList();
            for (int i = 1; i <= 4; i++) {
                servers.add(group.getServerIds().get(i));
                allServers.addAll(group.getServerIds().get(i));
            }
            war.setServers(servers);
            war.setBattleServerId(group.getBattleServerId());
            war.setActivityId(actConf.getId());
            war.setStatus(RoyalWarStatus.Wait1);
            this.createRoyalWar(war);
            for (int serverId : allServers) {
                RoyalWarScoreFlag flag = RoyalWarFlagService.instance.findFlagServer(war.getId(), serverId);
                if (flag == null) {
                    flag = new RoyalWarFlagServer();
                    flag.setWarId(war.getId());
                    flag.setServerId(serverId);
                    RoyalWarFlagService.instance.createFlag(flag);
                }
            }
            if (war.getBattleServerId() == ConstantConfig.server_id) {
                WorldRoyalLoader.getInstance().loadWar(war.getId());
            }
        }
    }

    public boolean hadCreateWar(long activityId) {
        return storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + RoyalWar.EntryTableName + " where activity_id=" + activityId) > 0;
    }

    public void createRoyalWar(RoyalWar war) {
        this.storageManager.create(war);
//        WorldRoyalWarManager.getInstance().refreshWar(war.getId());
//        syncWar(war, false);
    }

    public RoyalWar findRoyalWar(long warId) {
        return this.storageManager.get(RoyalWar.class, warId);
    }

    public RoyalUserInfo findRoyalUser(long userId) {
        if (userId == UserInfo.NPC_USER) {
            RoyalUserInfo user = new RoyalUserInfo();
            user.setId(UserInfo.NPC_USER);
            return user;
        }
        return this.storageManager.get(RoyalUserInfo.class, userId);
    }

    /**
     * 刷玩家晋级状态
     */
    public List<RoyalWarFlagUser> refreshFlagUser(RoyalWar war, int battleField, RoyalWarStatus expireStatus) {
        List<RoyalWarFlagUser> list = Lists.newArrayList();
        RoyalWarStatus status = war.getStatus();
        int upRank = RoyalWarStatus.UpRankMap().getOrDefault(status, 0);
        if (upRank == 0) {
            LoggerService.error("RoyalService refreshFlagUser upRank = 0 status {}", status);
            return list;
        }
        long upScore = RoyalWarStatus.UpScoreMap().getOrDefault(status, 0l);
        if (upScore == 0) {
            LoggerService.error("RoyalService refreshFlagUser upScore = 0 status {}", status);
            return list;
        }
        RoyalWarStagePassOut passValue = RoyalWarStagePassOut.UpJoinMap.get(status);
        if (passValue == null) {
            LoggerService.error("RoyalService refreshFlagUser passValue = null status {}", status);
            return list;
        }
        String scoreName = RoyalWarStatus.UpScoreMap.getOrDefault(status, "");
        if (scoreName.isEmpty()) {
            LoggerService.error("RoyalService refreshFlagUser scoreName isEmpty status {}", status);
            return list;
        }
        String fightPass = RoyalWarStatus.FightPassMap.getOrDefault(status, "");

        String sql = "select user_id, " + scoreName + " as score from " + RoyalWarFlagUser.EntryTableName + " where war_id = " + war.getId() + " and battle_field="
                + battleField + " and " + fightPass + " >= " + passValue.id() + " order by score desc";
        LoggerService.debug("RoyalService refreshFlagUser sql {}", sql);

        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList(sql, new Object[] {});
        int rank = 1;
        for (Map<?, ?> row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long s = ((Number) row.get("score")).longValue();
            RoyalWarFlagUser flag = RoyalWarFlagService.instance.findFlagUser(userId, war.getId());
            if (flag == null) {
                continue;
            }
            long score = flag.getStatusScore(expireStatus);
//            LoggerService.debug("RoyalService refreshFlagUser user {} score {} s {} upScore {} rank {} upRank {}", userId, score, s, upScore, rank, upRank);
            if (score < upScore) {
                createPassOut(flag, expireStatus, rank, upRank, 0);
            } else {
                // 晋级
                if (rank <= upRank) {
                    flag.setPassOutStatus(status);
                    createPassOut(flag, expireStatus, rank, upRank, 1);
                    List<RoyalWarBuff> buffs = RoyalBuffService.instance.findBuffs(war.getId(), userId);
                    boolean hasProtect = false;
                    for (RoyalWarBuff buff : buffs) {
                        if (buff.isExpired()) {
                            RoyalBuffService.instance.deleteBuff(buff, false);
                            RoyalScheduleEventManager.instance.cancelFuture(RoyalFinishCityBuffEvent.getEventId(buff.getWarId(), buff.getUserId(), buff.getGid()));
                        } else {
                            buff.setStatus(war.getStatus());
                            RoyalBuffService.instance.updateBuff(buff);
                            if (buff.getGid() == GlobalType.itemRWProtect.id()) {
                            	hasProtect = true;
                            }
                        }
                            
                    }
                    if (!hasProtect) {
                        int protectTime = RoyalWarStatus.protectTimeMap().getOrDefault(status, 0);
                        RoyalBuffService.instance.initShield(flag.getWarId(), flag.getUserId(), protectTime * Time.Second);
                    }
                } else {
                    createPassOut(flag, expireStatus, rank, upRank, 0);
                }
            }

            RoyalWarFlagService.instance.updateFlag(flag);

            WorldRoyalUserManager.getInstance().refreshUser(userId);
            RoyalArmyService.instance.updateViewRWUserData(flag.getUserId());

            rank++;

            list.add(flag);
        }
        return list;
    }

    public void createPassOut(RoyalWarFlagUser flag, RoyalWarStatus status, int userRank, int upLimit, int upState) {
        RoyalWarPassOut p = new RoyalWarPassOut();
        p.setUserId(flag.getUserId());
        p.setServerId(flag.getServerId());
        p.setStatus(status);
        p.setUserScore(flag.getStatusScore(status));
        p.setUserRank(userRank);
        p.setUpLimit(upLimit);
        p.setUpState(upState);
        this.storageManager.create(p);
    }

    public boolean hasBattleTroop(long userId) {
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getTroopInfoList(userId);
        for (RoyalWarTroop troop : troops) {
            if (troop.getStatus() == TroopStatus.battle)
                return true;
        }
        return false;
    }

    public void updateRoyalWar(RoyalWar war, boolean isWarUpdate) {
        this.storageManager.update(war);
        WorldRoyalWarManager.getInstance().refreshWar(war.getId());
        syncWar(war, isWarUpdate);
    }

    public void syncWar(RoyalWar war, boolean isWarUpdate) {
        List<RoyalWarFlagServer> servers = RoyalWarFlagService.instance.findFlagServer(war.getId());
        Map<Integer, Map<Long, List<Long>>> userMultimap = getUserScoreAndRank(war.getId(), war.getStatus());

        for (RoyalWarFlagServer server : servers) {
            RPCRWSyncWar.Response resp = new RPCRWSyncWar.Response();
            resp.warId = war.getId();
            resp.startTime = war.getStartTime();
            resp.endTime = war.getEndTime();
            resp.status = war.getStatus().id();
            resp.fight1S1 = war.getFight1S1();
            resp.fight1S2 = war.getFight1S2();
            resp.fight1S3 = war.getFight1S3();
            resp.fight1End = war.getFight1End();

            resp.fight2S1 = war.getFight2S1();
            resp.fight2S2 = war.getFight2S2();
            resp.fight2S3 = war.getFight2S3();
            resp.fight2End = war.getFight2End();

            resp.fight3S1 = war.getFight3S1();
            resp.fight3S2 = war.getFight3S2();
            resp.fight3S3 = war.getFight3S3();
            resp.fight3End = war.getFight3End();

            resp.servers = war.getServers();
            resp.battleServerId = war.getBattleServerId();
            resp.activityId = war.getActivityId();
            resp.success = true;
            resp.sid = 0;
            resp.stageSwitch = isWarUpdate ? 1 : 0;
            if (RoyalWarStatus.needRWEndTip(war.getStatus()) && isWarUpdate) {
                // 个人信息
                for (int field : userMultimap.keySet()) {
                    Map<Long, List<Long>> fieldScore = userMultimap.get(field);
                    ViewRWFieldScore view = new ViewRWFieldScore();
                    view.field = field;
                    for (long userId : fieldScore.keySet()) {
                        List<Long> scoreAndRank = fieldScore.get(userId);
                        if (scoreAndRank.get(0) != server.getServerId()) {
                            continue;
                        }
                        List<Long> userList = Lists.newArrayList();
                        userList.add(userId);
                        userList.add(scoreAndRank.get(1));
                        userList.add(scoreAndRank.get(2));
                        userList.add(scoreAndRank.get(3));
                        view.userScoreAndRank.addAll(userList);
                    }
                    resp.fieldScores.add(view);
                }
                
            }
            if(resp.stageSwitch == 1) {
            	resp.allWarTroops = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + RoyalWarTroop.EntryName + " where war_id=" + war
                        .getId(), Long.class);
            }

            WorldRoyalMessage msg = new WorldRoyalMessage(server.getServerId(), resp);
            WorldRoyalMessageManager.instance.commitToSend(msg);
        }
    }

    /**
     * 取上一阶段preStatus的分数、排名来显示弹板 但晋级情况是根据本阶段 status
     *
     * @param warId
     * @param status
     * @return
     */
    private Map<Integer, Map<Long, List<Long>>> getUserScoreAndRank(long warId, RoyalWarStatus status) {
        RoyalWarStatus preStatus = IdEnum.get(RoyalWarStatus.class, Math.max(status.id() - 1, 0));
        Map<Integer, Map<Long, List<Long>>> userMultimap = Maps.newHashMap();
        // 个人信息
        String fightPass = RoyalWarStatus.FightPassMap.getOrDefault(preStatus, "");
        String scoreName = RoyalWarStatus.UpScoreMap.getOrDefault(status, "");
        LoggerService.debug("RoyalService getUserScoreAndRank warId {} status {} preStatus {} fightPass {} scoreName {}", warId, status, preStatus, fightPass, scoreName);
        if (scoreName.isEmpty() || fightPass.isEmpty()) {
            return userMultimap;
        }
        RoyalWarStagePassOut passValue = RoyalWarStagePassOut.PreJoinMap.getOrDefault(preStatus, RoyalWarStagePassOut.NotJoin);
        List<Integer> fields = RoyalWarStatus.RefreshBattleField().getOrDefault(preStatus, Lists.newArrayList());
        LoggerService.debug("RoyalService getUserScoreAndRank warId {} status {} preStatus {} fields {}", warId, status, preStatus, fields);
        for (int field : fields) {
            long rank = 1;
            Map<Long, List<Long>> map = userMultimap.computeIfAbsent(field, m -> Maps.newHashMap());
            String sql = "select user_id, " + scoreName + " as score from " + RoyalWarFlagUser.EntryTableName + " where war_id = "
                    + warId + " and battle_field=" + field + " and " + fightPass + " >= " + passValue.id() + " order by score desc";
            List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList(sql, new Object[] {});
            LoggerService.debug("RoyalService getUserScoreAndRank result {} sql {}", resultMap.size(), sql);
            for (Map row : resultMap) {
                long userId = ((Number) row.get("user_id")).longValue();
                if (map.containsKey(userId)) {
                    continue;
                }
                RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(userId, warId);
                List<Long> result = map.computeIfAbsent(userId, k -> Lists.newArrayList());
                result.add((long) flagUser.getServerId());
                result.add(flagUser.getStatusScore(preStatus));
                result.add(rank);
                result.add((long) flagUser.getUpState(status));
                rank++;
            }
        }
        return userMultimap;
    }
    
    public RoyalAlliInfo findRoyalAlli(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return null;
        return this.storageManager.get(RoyalAlliInfo.class, allianceId);
    }
    
    public List<Long> findRoyalMemberIdList(long allianceId) {
        WorldRoyalAlliance worldAlli = WorldRoyalAllianceManager.getInstance().getAllianceRead(allianceId);
        return worldAlli == null ? Lists.newArrayList() : worldAlli.getMemberIds();
    }
    
    public List<RoyalUserInfo> findRoyaleMemberList(long allianceId) {
        return this.storageManager.query(RoyalUserInfo.class, allianceId);
    }

    public void updateAlliUserData(ViewRWEnterData enterData) {
        ViewLegendAlliInfo viewAlli = enterData.viewAlli;
        if (viewAlli != null) {
            RoyalAlliInfo alli = RoyalService.instance.findRoyalAlli(viewAlli.id);
            if (alli == null) {
                alli = new RoyalAlliInfo();
                alli.fillData(viewAlli);
                createRoyalAlli(alli);
            } else {
                alli.fillData(viewAlli);
                updateRoyalAlli(alli);
            }
            WorldRoyalAllianceManager.getInstance().refreshAlliance(viewAlli.id);
        }

        ViewLegendUserInfo viewUser = enterData.viewUser;
        if (viewUser != null) {
            RoyalUserInfo user = RoyalService.instance.findRoyalUser(viewUser.id);
            if (user == null) {
                user = new RoyalUserInfo();
                user.fill(viewUser, enterData.warId);
                createRoyalUser(user);
            } else {
                user.fill(viewUser, enterData.warId);
                updateRoyalUser(user);
            }
        }
    }

    public void createRoyalAlli(RoyalAlliInfo alli) {
        this.storageManager.create(alli);
    }

    public void updateRoyalAlli(RoyalAlliInfo alli) {
        this.storageManager.update(alli);
    }

    public void createRoyalUser(RoyalUserInfo user) {
        this.storageManager.create(user);
        WorldRoyalUserManager.getInstance().refreshUser(user.getId());
    }

    public void updateRoyalUser(RoyalUserInfo user) {
        if (user.isNpc()) {
            LoggerService.error("update npcuser", new RuntimeException());
            return;
        }
        this.storageManager.update(user);
        WorldRoyalUserManager.getInstance().refreshUser(user.getId());
    }

    public WorldRoyalWar getCurrentWar(long userId) {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        if (user.getJoinWarId() > 0) {
            return WorldRoyalWarManager.getInstance().getWarRead(user.getJoinWarId());
        }
        return null;
    }
    
    public int getUserEffectValue(long userId, TechEffectType effectType) {
        WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(userId);
        return wu != null && wu.getBuffs().containsKey(effectType.id()) ? wu.getBuffs().get(effectType.id()) : 0;
    }

    public List<RoyalWarUserWatch> findUserWatchesByWarId(long warId) {
        return this.getStorageManager().getMysqlStorageProvider().getDbTool().queryList("select * from " + RoyalWarUserWatch.EntryTableName + " where war_id=" + warId, RoyalWarUserWatch.class,
                new Object[] {});
    }

    public void delete(RoyalWarUserWatch watch) {
        this.storageManager.delete(watch);
    }

    public RoyalWarUserWatch findUserWatch(long userId, long warId) {
        List<RoyalWarUserWatch> watches = this.storageManager.query(RoyalWarUserWatch.class, userId);
        for (RoyalWarUserWatch watch : watches) {
            if (watch.getWarId() == warId) {
                return watch;
            }
        }
        return null;
    }

    public List<RoyalWarUserWatch> findUserWatches(long warId, int battleField) {
        List<RoyalWarUserWatch> watches = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from "
                + RoyalWarUserWatch.EntryTableName + " where war_id=? and battle_field=?", RoyalWarUserWatch.class, new Object[] { warId, battleField });
        return watches;
    }

    public RoyalWarUserWatch addToWatch(long userId, long warId, int battleField) {
        LoggerService.debug("RoyalWar addToWatch user {} war {} battleField {}", userId, warId, battleField);
        RoyalWarUserWatch watch = findUserWatch(userId, warId);
        if (watch == null) {
            watch = new RoyalWarUserWatch();
            watch.setUserId(userId);
            watch.setWarId(warId);
            watch.setBattleField(battleField);
            create(watch);
        } else {
            watch.setBattleField(battleField);
            update(watch);
        }
        WorldRoyalUserManager.getInstance().refreshUser(userId);
        return watch;
    }

    public void addToWatch(RoyalWarUserWatch watch, int battleField) {
        LoggerService.debug("RoyalWar addToWatch user {} warId {} still watch from {} to {}", watch.getUserId(), watch.getWarId(), watch.getBattleField(), battleField);
        if (watch == null) {
            return;
        }
        watch.setBattleField(battleField);
        update(watch);
        WorldRoyalUserManager.getInstance().refreshUser(watch.getUserId());
    }

    public void create(RoyalWarUserWatch watch) {
        this.storageManager.create(watch);
    }

    public void update(RoyalWarUserWatch watch) {
        this.storageManager.update(watch);
    }

    public void create(RoyalWarInspire inspire) {
        this.storageManager.create(inspire);
    }

    public void update(RoyalWarInspire inspire) {
        this.storageManager.update(inspire);
    }
    
    public void createAirdrop(RoyalWarAirdrop airdrop) {
        this.storageManager.create(airdrop);
    }

    public void updateAirdrop(RoyalWarAirdrop airdrop) {
        this.storageManager.update(airdrop);
    }
    
    public List<RoyalWarAirdrop> getAirdrops(long userId, long warId, int battleStatus) {
    	List<RoyalWarAirdrop> airdrops = this.storageManager.query(RoyalWarAirdrop.class, userId);
    	List<RoyalWarAirdrop> result = Lists.newArrayList();
    	for(RoyalWarAirdrop airdrop : airdrops) {
    		if(airdrop.getWarId() == warId && airdrop.getBattleStatus() == battleStatus) {
    			result.add(airdrop);
    		}
    	}
    	return result;
    }
    
    public RoyalWarAirdrop getAirdrop(long userId, long warId, int battleStatus, int gid, int level,int idx) {
    	List<RoyalWarAirdrop> airdrops = getAirdrops(userId, warId, battleStatus);
    	for(RoyalWarAirdrop airdrop : airdrops) {
    		if(airdrop.getGid() == gid && airdrop.getLevel() == level && airdrop.getIdx() == idx)
    			return airdrop;
    	}
    	return null;
    }

    public RoyalWarInspire getOrCreateInspire(long userId, long warId) {
        List<RoyalWarInspire> inspires = this.storageManager.query(RoyalWarInspire.class, userId);
        RoyalWarInspire inspire = null;
        for (RoyalWarInspire i : inspires) {
            if (i.getWarId() == warId) {
                inspire = i;
            }
        }
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        if (inspire == null) {
            inspire = new RoyalWarInspire();
            inspire.setWarId(warId);
            inspire.setUserId(userId);
            inspire.setEffects(RoyalWarConfManager.getInstance().inspireInitLv());
            inspire.setStatus(war.getStatus());
            this.create(inspire);
        }
        return inspire;
    }

    public void checkInspireCount(WorldRoyalWar war, RoyalWarInspire inspire) {
        RoyalWarStatus lastStatus = inspire.getStatus();
        RoyalWarStatus status = war.getStatus();
        if (status.id() > lastStatus.id()) {
            inspire.setInspireCount(0);
            if ((lastStatus.id() < RoyalWarStatus.Wait2.id() && status.id() >= RoyalWarStatus.Wait2.id()) ||
                    (lastStatus.id() < RoyalWarStatus.Wait3.id() && status.id() >= RoyalWarStatus.Wait3.id())) {
                inspire.setInspireTotalCount(0);
                inspire.setEffects(RoyalWarConfManager.getInstance().inspireInitLv());
            }
            inspire.setStatus(status);
        }
        this.update(inspire);
    }

    public ViewRWUserBattleField createViewUserBattleField(long userId, long warId) {
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        RoyalWar royalWar = RoyalService.instance.findRoyalWar(warId);
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        if (war == null || royalWar == null || user == null) {
            return null;
        }
        ViewRWUserBattleField view = new ViewRWUserBattleField();
        view.curStatus = royalWar.getStatus().id();
        view.curStartTime = royalWar.getCurRWStartTime(royalWar.getStatus());
        view.curEndTime = royalWar.getCurRWEndtime(royalWar.getStatus());
        Ranking ranking = war.getRanking(user.getJoinBattleField());
        LoggerService.debug("RoyalWar createViewUserBattleField user {}, war {}, battleField {}", userId, warId, user.getJoinBattleField());
        if (ranking != null && ranking.hasRanking(user.getId())) {
            RankUnit unit = ranking.findById(user.getId());
            LoggerService.debug("RoyalWar createViewUserBattleField user {} rank size {} score {} rank {}", userId, ranking.size(),
                    unit.getScore(), unit.getIndex());
            if (unit.getScore() > 0) {
                view.score = unit.getScore();
                view.rank = unit.getIndex() + 1;
            }
        }
        return view;
    }

    public ViewRWRank getTotalRank(WorldRoyalWar war, long userId) {
        Ranking rank = war.getScoreRank();
        return toRankView(rank, userId, 100);
    }

    public ViewRWRank getBattleFieldRank(WorldRoyalWar war, int battleField, long userId) {
        Ranking rank = war.getRanking(battleField);
        return toRankView(rank, userId, 100);
    }

    private ViewRWRank toRankView(Ranking rank, long userId, int limit) {
        ViewRWRank rankView = new ViewRWRank();
        if (rank == null) {
            return rankView;
        }
        List<RankUnit> units = rank.topN(limit);
        for (RankUnit unit : units) {
            long uid = unit.getId();
            long score = unit.getScore();
            if (score == 0) {
                break;
            }
            int idx = unit.getIndex() + 1;
            ViewUserSimple view = toUserRankView(uid, idx, score);
            if (view != null) {
                rankView.ranks.add(view);
            }
        }
        RankUnit myUnit = rank.findById(userId);
        if (myUnit.getScore() > 0) {
            rankView.myRank = toUserRankView(userId, myUnit.getIndex() + 1, myUnit.getScore());
        }
        return rankView;
    }

    private ViewUserSimple toUserRankView(long userId, int idx, long score) {
        WorldRoyalUser userInfo = WorldRoyalUserManager.getInstance().getUserRead(userId);
        if (userInfo != null) {
            ViewUserSimple view = new ViewUserSimple();
            view.id = userId;
            view.name = userInfo.getName();
            view.icon = userInfo.getSystemIcon();
            view.customIcon = userInfo.getCustomIcon();
            view.iconBox = userInfo.getIconBox();
            view.serverId = userInfo.getServerId();
            if (userInfo.hasAlliance()) {
                WorldRoyalAlliance alliInfo = WorldRoyalAllianceManager.getInstance().getAllianceRead(userInfo.getAllianceId());
                if (alliInfo != null) {
                    view.allianceId = alliInfo.getId();
                    view.allianceFullName = alliInfo.getName();
                    view.allianceShortName = alliInfo.getShortName();
                }
            }
            view.commnRankScore = score;
            view.commonRankIndex = idx;
            return view;
        }
        return null;
    }
    
    public RoyalUserInfo findChief(long allianceId) {
        List<RoyalUserInfo> chiefs = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + RoyalUserInfo.EntryTableName + " where alliance_id=" + allianceId
                + " and alliance_rank=" + ConstantConfig.alliance_member_rank5, RoyalUserInfo.class, new Object[] {});
        return chiefs.size() == 1 ? chiefs.get(0) : null;
    }

	public List<RoyalWarAirdrop> initAirDrops(long userId, long warId, int battleStatus, List<Integer> battleEffects) {
		LoggerService.debug("initAirDrops userId:{},warId:{},battleStatus:{},battleEffects{}",userId,warId,battleStatus,battleEffects);
		WorldRoyalWar worldRoyalWar = WorldRoyalWarManager.getInstance().getWarRead(warId);
		int fightStage = worldRoyalWar.getFightStage();
		RoyalWarStageConf stageConf = null;
		List<RoyalWarStageConf> stageConfs = ConfigManager.getInstance().getRoyalWarStageConfs();
		for(RoyalWarStageConf conf : stageConfs) {
			if(conf.getStage() == fightStage) {
				stageConf = conf;
				break;
			}
		}
		if(stageConf == null)
			return null;
		List<RoyalWarAirdrop> airdrops = Lists.newArrayList();
		List<RoyalWarAirdropConf> airdropConfs = ConfigManager.getInstance().getRoyalWarAirdropConfMap().get(fightStage);
		
		Map<Integer, Integer> effectMap = GameUtility.convertIntListToMap(battleEffects);
		int midAttack = effectMap.get(TechEffectType.battleAttackMiddle.id()) != null?effectMap.get(TechEffectType.battleAttackMiddle.id()):0;
		int backAttack = effectMap.get(TechEffectType.battleAttackBack.id()) != null?effectMap.get(TechEffectType.battleAttackBack.id()):0;
		List<RoyalWarAirdropConf> confs = Lists.newArrayList();
        confs.add(chooseConfig(airdropConfs, midAttack, backAttack, 1));
        confs.add(chooseConfig(airdropConfs, midAttack, backAttack, 2));
		
		int count = stageConf.getAirdropTime().size();
		for(int i = 0; i < count; i++) {
            for (RoyalWarAirdropConf airdropConf : confs) {
                RoyalWarAirdrop airdrop = new RoyalWarAirdrop();
                airdrop.setUserId(userId);
                airdrop.setWarId(warId);
                airdrop.setBattleField(battleStatus);
                airdrop.setStage(fightStage);
                airdrop.setLevel(airdropConf.getLv());
                airdrop.setGid(airdropConf.getGid());
                airdrop.setIdx(i);
                airdrop.setEffect(airdropConf.getEffect());
                if (airdropConf.getPrice() > 0) {
                    airdrop.setOriginPrice(airdropConf.getPrice());
                    RandomElementFactory<Integer> fac = new RandomElementFactory<>();
                    for (int j = 0; j < airdropConf.getDiscount().size(); j += 2) {
                        fac.add(airdropConf.getDiscount().get(j), airdropConf.getDiscount().get(j+1));
                    }
                    int discount = fac.get();
                    airdrop.setDiscount(discount);
                    int price = (int)(airdropConf.getPrice() * discount * 0.01f);
                    airdrop.setPrice(price);

                }
                RoyalService.instance.createAirdrop(airdrop);
                airdrops.add(airdrop);
            }
		}
		return airdrops;
	}

    private RoyalWarAirdropConf chooseConfig(List<RoyalWarAirdropConf> airdropConfs, int midAttack, int backAttack, int index) {
        RoyalWarAirdropConf chooseConf = null;
        for (RoyalWarAirdropConf conf : airdropConfs) {
            if (conf.getIndex() != index) {
                continue;
            }
            if (conf.getGid() == GlobalType.royalAirdropFreeGid.id()) {
                chooseConf = conf;
                break;
            } else if (conf.getGid() == GlobalType.royalAirdropMidGid.id()) {
                if(midAttack > backAttack)
                    chooseConf = conf;
            } else if(conf.getGid() == GlobalType.royalAirdropBackGid.id()){
                if(midAttack <= backAttack)
                    chooseConf = conf;
            }
        }
        return chooseConf;
    }

    public RoyalWarJoinLog getOrCreateLog(long warId, int status) {
        List<RoyalWarJoinLog> logs = this.storageManager.getMysqlStorageProvider().getDbTool().findBy(RoyalWarJoinLog.class, new String[] { "war_id", "status" },
                new Object[] { warId, status });
        RoyalWarJoinLog log = logs.stream().findFirst().orElse(null);
        if (log == null) {
            log = new RoyalWarJoinLog();
            log.setWarId(warId);
            log.setStatus(status);
            this.storageManager.getMysqlStorageProvider().getDbTool().save(log);
        }
        return log;
    }

    public void updateByDdtool(RoyalWarJoinLog log) {
        this.storageManager.getMysqlStorageProvider().getDbTool().update(log);
    }

}
