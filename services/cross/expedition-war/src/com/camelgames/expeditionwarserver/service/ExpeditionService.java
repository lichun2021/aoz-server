package com.camelgames.expeditionwarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatComment;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopic;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentText;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionAlliInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerConfig;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionStar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagAlliance;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUsePrepareSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf.ExpeditionWarActivityGroupConf;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarPrepareAllianceBuff;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarPrepareAllianceSkill;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.WorldExpeditionLoader;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessage;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWar;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWarManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class ExpeditionService {

    public static ExpeditionService instance;

    protected GameStorageManager storageManager;

    public ExpeditionService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ExpeditionUserInfo findExpeditionUser(long userId) {
        if (userId == UserInfo.NPC_USER) {
            ExpeditionUserInfo user = new ExpeditionUserInfo();
            user.setId(UserInfo.NPC_USER);
            return user;
        }
        return this.storageManager.get(ExpeditionUserInfo.class, userId);
    }

    public ExpeditionAlliInfo findExpeditionAlli(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return null;
        return this.storageManager.get(ExpeditionAlliInfo.class, allianceId);
    }

    public List<ExpeditionUserInfo> findExpeditionMemberList(long allianceId) {
        return this.storageManager.query(ExpeditionUserInfo.class, allianceId);
    }

    public void createExpeditionWar(ExpeditionWar war) {
        this.storageManager.create(war);
        WorldExpeditionWarManager.getInstance().refreshWar(war.getId());
        syncWar(war);
    }

    public void updateExpeditionWar(ExpeditionWar war) {
        this.storageManager.update(war);
        WorldExpeditionWarManager.getInstance().refreshWar(war.getId());
        syncWar(war);
    }

    public ExpeditionWar findExpeditionWar(long warId) {
        return this.storageManager.get(ExpeditionWar.class, warId);
    }

    public List<ExpeditionWar> findExpeditionWarList(long activityId, long seasonIdx, ExpeditionWarType warType) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + ExpeditionWar.EntryTableName + " where season_idx=" + seasonIdx + " and war_type=" + warType.id()
                + " and activity_id=" + activityId, ExpeditionWar.class, new Object[] {});
    }

    public ExpeditionUserInfo findExpeditionMember(long allianceId, long userId) {
        List<ExpeditionUserInfo> list = findExpeditionMemberList(allianceId);
        for (ExpeditionUserInfo l : list) {
            if (l.getId() == userId) {
                return l;
            }
        }
        return null;
    }

    public List<Long> findExpeditionMemberIdList(long allianceId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ExpeditionUserInfo.EntryTableName + " where alliance_id=" + allianceId,
                Long.class);
    }

    public void updateExpeditionUser(ExpeditionUserInfo user) {
        if (user.isNpc()) {
            LoggerService.error("update npcuser", new RuntimeException());
            return;
        }
        this.storageManager.update(user);
    }

    public void updateExpeditionAlli(ExpeditionAlliInfo alli) {
        this.storageManager.update(alli);
    }

    public ExpeditionUserInfo findChief(long allianceId) {
        List<ExpeditionUserInfo> chiefs = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + ExpeditionUserInfo.EntryTableName + " where alliance_id=" + allianceId
                + " and alliance_rank=" + ConstantConfig.alliance_member_rank5, ExpeditionUserInfo.class, new Object[] {});
        return chiefs.size() == 1 ? chiefs.get(0) : null;
    }

    public boolean hasBattleTroop(long userId) {
        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(userId);
        for (ExpeditionWarTroop troop : troops) {
            if (troop.getStatus() == TroopStatus.battle)
                return true;
        }
        return false;
    }

    public ExpeditionAlliInfo getMapNodeAlliance(ExpeditionMapNode node) {
        if (node.getUserId() == UserInfo.NO_USER || node.getUserId() == UserInfo.NPC_USER) {
            return null;
        } else {
            return ExpeditionService.instance.findExpeditionAlli(findExpeditionUser(node.getUserId()).getAllianceId());
        }
    }

    public int getUserEffectValue(long userId, TechEffectType effectType) {
        WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        int eff = wu != null && wu.getBuffs().containsKey(effectType.id()) ? wu.getBuffs().get(effectType.id()) : 0;
        eff += ExpeditionBaseNodeService.instance.getWarBuffTech(userId, effectType);
        return eff;
    }

    public void createWar(ExpeditionWarActivityConf actConf) {
        long activityId = actConf.getId();
        RandomElementFactory<Integer> svrFac = new RandomElementFactory<Integer>();
        List<Integer> svrs = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ExpeditionServerConfig.EntryTableName + " where status=1",
                Integer.class);
        for (int svr : svrs) {
            svrFac.add(svr, 1000);
        }
        for (long seasonIdx : actConf.getValidSeasonIdx()) {
        	long clientSeasonIdx = -1;
            List<ExpeditionWar> preInDb = this.findExpeditionWarList(activityId, seasonIdx, ExpeditionWarType.Preseason);
            for (ExpeditionWarActivityGroupConf group : actConf.getGroups()) {
                if (group.getSeasonIdx() != seasonIdx || !group.isSeasonValid()) {
                    continue;
                }
                clientSeasonIdx = group.getClientSeasonIdx();
                boolean hasConfId = false;
                for (ExpeditionWar preWar : preInDb) {
                    if (preWar.getConfId() == group.getConfId()) {
                        hasConfId = true;
                        break;
                    }
                }
                if (hasConfId) {
                    continue;
                }
                List<Integer> servers = Lists.newArrayList(group.getLoopServers());
                Collections.shuffle(servers, new Random(Time.nowLong()));
                for (int i = 0; i < servers.size(); i += group.getLoopNum()) {
                    List<Integer> sub = Lists.newArrayList();
                    for (int j = 0; j < group.getLoopNum(); j++) {
                        sub.add(servers.get(i + j));
                    }
                    ExpeditionWar war = new ExpeditionWar();
                    war.setFightTime(group.getSeasonTime());
                    war.setWarStatus(ExpeditionWarStatus.Wait1);
                    war.setWarType(group.getWarType());
                    war.setBattleServerId(group.getBattleServerId());
                    war.setActivityId(activityId);
                    war.setSeasonIdx(seasonIdx);
                    war.setLoopIdx(group.getLoopIdx());
                    war.setConfId(group.getConfId());
                    war.setClientSeasonIdx(group.getClientSeasonIdx());
                    this.createExpeditionWar(war);

                    for (int serverId : sub) {
                        ExpeditionWarFlagService.instance.tryCreateFlagServer(war, serverId, false);
                        ExpeditionWarFlagService.instance.tryCreateFlagSeason(war, serverId);
                    }

                    if (war.getBattleServerId() == ConstantConfig.server_id) {
                        WorldExpeditionLoader.getInstance().loadWar(war.getId());
                    }
                }

            }
            boolean seasonValid = true;
            for (ExpeditionWarActivityGroupConf group : actConf.getGroups()) {
                if (group.getSeasonIdx() == seasonIdx && !group.isSeasonValid()) {
                    seasonValid = false;
                }
            }
            if (!seasonValid) {// 如果赛季有一轮比赛没有生开启,就不生成半决赛,决赛数据
                continue;
            }
            int semiWarNum = 0;
            long maxRound = 0;
            long maxPrepareTime = 0;
            for (ExpeditionWarActivityGroupConf group : actConf.getGroups()) {
                if (group.getSeasonIdx() == seasonIdx) {
                    maxRound = Math.max(maxRound, group.getLoopIdx());
                    maxPrepareTime = Math.max(maxPrepareTime, group.getSeasonTime());
                    semiWarNum = group.getSemiNum() / 4;
                }
            }
            Assertion.isTrue(semiWarNum > 0, RPCErrorType.ErrorDataError, "semi num error");
            List<ExpeditionWar> semiInDb = this.findExpeditionWarList(activityId, seasonIdx, ExpeditionWarType.Semi);
            if (semiInDb.isEmpty()) {
                for (int i = 1; i <= semiWarNum; i++) {
                    ExpeditionWar semi = new ExpeditionWar();
                    semi.setFightTime(maxPrepareTime + Time.Week * 2);
                    semi.setWarStatus(ExpeditionWarStatus.Wait1);
                    semi.setWarType(ExpeditionWarType.Semi);
                    semi.setBattleServerId(svrFac.get());
                    semi.setActivityId(activityId);
                    semi.setSeasonIdx(seasonIdx);
                    semi.setLoopIdx(maxRound + 1);
                    semi.setClientSeasonIdx(clientSeasonIdx);
                    this.createExpeditionWar(semi);
                }
            }
            List<ExpeditionWar> finalInDb = this.findExpeditionWarList(activityId, seasonIdx, ExpeditionWarType.Finals);
            if (finalInDb.isEmpty()) {
                ExpeditionWar finals = new ExpeditionWar();
                finals.setFightTime(maxPrepareTime + Time.Week * 4);
                finals.setWarStatus(ExpeditionWarStatus.Wait1);
                finals.setWarType(ExpeditionWarType.Finals);
                finals.setBattleServerId(svrFac.get());
                finals.setActivityId(activityId);
                finals.setSeasonIdx(seasonIdx);
                finals.setLoopIdx(maxRound + 2);
                finals.setClientSeasonIdx(clientSeasonIdx);
                this.createExpeditionWar(finals);
            }
        }
    }

    public void syncWar(ExpeditionWar war) {
        List<ExpeditionWarFlagServer> servers = ExpeditionWarFlagService.instance.findFlagServer(war.getId());
        for (ExpeditionWarFlagServer server : servers) {
            RPCEWSyncWar.Response resp = new RPCEWSyncWar.Response();
            resp.warId = war.getId();
            resp.startTime = war.getStartTime();
            resp.endTime = war.getEndTime();
            resp.warType = war.getWarType().id();
            resp.warStatus = war.getWarStatus().id();
            resp.fight1 = war.getFight1();
            resp.fight1End = war.getFight1End();
            resp.fight2 = war.getFight2();
            resp.fight2End = war.getFight2End();
            resp.fight3 = war.getFight3();
            resp.fight3End = war.getFight3End();
            resp.battleServerId = war.getBattleServerId();
            resp.activityId = war.getActivityId();
            resp.seasonIdx = war.getSeasonIdx();
            resp.loopIdx = war.getLoopIdx();
            resp.winServerId = war.getWinServer();
            resp.createTime = war.getCreateTime();
            resp.success = true;
            resp.sid = 0;

            int stage = 0;
            switch (war.getWarStatus()) {
            case Wait2:
                stage = 1;
                break;
            case Wait3:
                stage = 2;
                break;
            case WaitFinish:
                stage = 3;
                break;
            }
            if (stage > 0) {
                resp.stage = stage;
                resp.relamScore = this.queryRealmScore(war.getId(), server.getServerId(), stage);
                resp.alliScore = this.queryAlliScore(war.getId(), server.getServerId(), stage);
                resp.userScore = this.queryUserScore(war.getId(), server.getServerId(), stage);
                resp.allWarTroops = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ExpeditionWarTroop.EntryName + " where war_id=" + war
                        .getId(), Long.class);
            }

            WorldExpeditionMessage msg = new WorldExpeditionMessage(server.getServerId(), resp);
            WorldExpeditionMessageManager.instance.commitToSend(msg);
        }
    }

    public boolean isMinBattleServerId() {
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ExpeditionServerConfig.EntryTableName + " where status=1",
                Integer.class);
        if (servers.isEmpty()) {
            return false;
        }
        int min = GameUtility.min(servers);
        return min == ConstantConfig.server_id;
    }

    public boolean hasNoTroop(long userId) {
        return ExpeditionTroopService.instance.getTroopInfoList(userId).size() == 0;
    }

    public WorldExpeditionWar getCurrentWar(long userId) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user.getJoinWarId() > 0) {
            return WorldExpeditionWarManager.getInstance().getWarRead(user.getJoinWarId());
        }
        return null;
    }

    private long queryRelamScore(long warId, int serverId, String scoreName) {
        long relamScore = 0;
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select server_id, " + scoreName + " as score from " + ExpeditionWarFlagServer.EntryTableName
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
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select alliance_id, " + scoreName + " as score from " + ExpeditionWarFlagAlliance.EntryTableName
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
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select user_id, " + scoreName + " as score from " + ExpeditionWarFlagUser.EntryTableName
                + " where war_id=? and server_id=?", new Object[] { warId, serverId });
        for (Map row : resultMap) {
            long score = ((Number) row.get("score")).longValue();
            long user_id = ((Number) row.get("user_id")).longValue();
            ret.add(user_id);
            ret.add(score);
        }
        return ret;
    }

    public boolean needSync(long userId) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        return user != null && user.getJoinWarId() > 0;
    }

    public void createExpeditionAlli(ExpeditionAlliInfo alli) {
        this.storageManager.create(alli);
    }

    public void createExpeditionUser(ExpeditionUserInfo user) {
        this.storageManager.create(user);
    }

    public void updateAlliUserData(ViewEWEnterData enterData) {
        ViewLegendAlliInfo viewAlli = enterData.viewAlli;
        if (viewAlli != null) {
            ExpeditionAlliInfo alli = ExpeditionService.instance.findExpeditionAlli(viewAlli.id);
            if (alli == null) {
                alli = new ExpeditionAlliInfo();
                alli.fillData(viewAlli);
                createExpeditionAlli(alli);
            } else {
                alli.fillData(viewAlli);
                updateExpeditionAlli(alli);
            }
        }

        ViewLegendUserInfo viewUser = enterData.viewUser;
        if (viewUser != null) {
            ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(viewUser.id);
            if (user == null) {
                user = new ExpeditionUserInfo();
                user.fill(viewUser);
                createExpeditionUser(user);
            } else {
                user.fill(viewUser);
                updateExpeditionUser(user);
            }
        }
    }

    public ExpeditionServerInfo findServerInfo(int serverId) {
        return this.storageManager.get(ExpeditionServerInfo.class, serverId);
    }

    public ExpeditionStar findExpeditionStar(int starId) {
        return this.storageManager.get(ExpeditionStar.class, starId);
    }
    
    public String getKingdomStr(int serverId) {
        ExpeditionServerInfo info = this.findServerInfo(serverId);
        if(info != null) {
        	return info.getId() + "," + info.getKingdomFlag();
        }
        return "";
    }

    public List<ExpeditionStar> findExpeditionStarList(int winServerId) {
        List<ExpeditionStar> list = Lists.newArrayList();
        List<ExpeditionStar> stars = this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + ExpeditionStar.EntryTableName + " where win_server=" + winServerId,
                ExpeditionStar.class, new Object[] {});
        for (ExpeditionStar star : stars) {
            if (star.getWinServer() == winServerId) {
                list.add(star);
            }
        }
        return list;
    }

    public void createStar(ExpeditionStar star) {
        this.storageManager.create(star);
    }

    public void updateStar(ExpeditionStar star) {
        this.storageManager.update(star);
    }

    private Long queryRealmScore(long warId, int serverId, int scoreName) {
        long realmScore = 0;
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select server_id, score" + scoreName + " as score from " + ExpeditionWarFlagServer.EntryTableName
                + " where war_id=? and server_id=?", new Object[] { warId, serverId });
        for (Map row : resultMap) {
            long score = ((Number) row.get("score")).longValue();
            int server_id = ((Number) row.get("server_id")).intValue();
            if (server_id == serverId) {
                realmScore = score;
            }
        }
        return realmScore;
    }

    private List<Long> queryAlliScore(long warId, int serverId, int scoreName) {
        List<Long> ret = Lists.newArrayList();
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select alliance_id, score" + scoreName + " as score from " + ExpeditionWarFlagAlliance.EntryTableName
                + " where war_id=? and server_id=?", new Object[] { warId, serverId });
        for (Map row : resultMap) {
            long score = ((Number) row.get("score")).longValue();
            long alliance_id = ((Number) row.get("alliance_id")).longValue();
            ret.add(alliance_id);
            ret.add(score);
        }
        return ret;
    }

    private List<Long> queryUserScore(long warId, int serverId, int scoreName) {
        List<Long> ret = Lists.newArrayList();
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select user_id, score" + scoreName + " as score from " + ExpeditionWarFlagUser.EntryTableName
                + " where war_id=? and server_id=?", new Object[] { warId, serverId });
        for (Map row : resultMap) {
            long score = ((Number) row.get("score")).longValue();
            long user_id = ((Number) row.get("user_id")).longValue();
            ret.add(user_id);
            ret.add(score);
        }
        return ret;
    }
    
    public void createTopic(BattleChatTopic topic) {
        this.storageManager.create(topic);
    }

    public void updateTopic(BattleChatTopic topic) {
        this.storageManager.update(topic);
    }

    public void deleteTopic(BattleChatTopic topic) {
        this.storageManager.delete(topic);
    }

    public void createComment(BattleChatComment comment) {
        this.storageManager.create(comment);
    }

    public void updateComment(BattleChatComment comment) {
        this.storageManager.update(comment);
    }

    public void deleteComment(BattleChatComment comment) {
        this.storageManager.delete(comment);
    }
    
    public BattleChatTopicContentText createTopicContextText(GameLanguage lan, String text) {
        BattleChatTopicContentText obj = new BattleChatTopicContentText();
        obj.setSendTime(Time.nowInt());
        obj.setText(lan, text);
        obj.setDefaultLan(lan);
        this.create(obj);
        return obj;
    }

    public void create(BattleChatTopicContentText entry) {
        this.storageManager.create(entry);
    }

    public ExpeditionWarPrepareAllianceBuff getExpeditionWarPrepareAllianceBuff(long allianceId, long warId) {
        List<ExpeditionWarPrepareAllianceBuff> allianceBuffs = this.storageManager.query(ExpeditionWarPrepareAllianceBuff.class, allianceId);
        for (ExpeditionWarPrepareAllianceBuff allianceBuff : allianceBuffs) {
            if (allianceBuff.getWarId() == warId) {
                return allianceBuff;
            }
        }
        return null;
    }

    public List<ExpeditionWarPrepareAllianceSkill> getExpeditionWarPrepareAllianceSkill(long allianceId, long warId) {
        List<ExpeditionWarPrepareAllianceSkill> prepareAllianceSkills = Lists.newArrayList();
        List<ExpeditionWarPrepareAllianceSkill> allianceSkills = this.storageManager.query(ExpeditionWarPrepareAllianceSkill.class, allianceId);
        for (ExpeditionWarPrepareAllianceSkill allianceSkill : allianceSkills) {
            if (allianceSkill.getWarId() == warId) {
                prepareAllianceSkills.add(allianceSkill);
            }
        }
        return prepareAllianceSkills;
    }

    public ExpeditionWarPrepareAllianceSkill getExpeditionWarPrepareAllianceSkill(long allianceId, long warId, int skillGid) {
        List<ExpeditionWarPrepareAllianceSkill> allianceSkill = getExpeditionWarPrepareAllianceSkill(allianceId, warId);
        for (ExpeditionWarPrepareAllianceSkill skill : allianceSkill) {
            if (skill.getSkillGid() == skillGid) {
                return skill;
            }
        }
        return null;
    }

    public void create(ExpeditionWarPrepareAllianceBuff entry) {
        this.storageManager.create(entry);
    }

    public void update(ExpeditionWarPrepareAllianceBuff entry) {
        this.storageManager.update(entry);
    }

    public void create(ExpeditionWarPrepareAllianceSkill entry) {
        this.storageManager.create(entry);
    }

    public void update(ExpeditionWarPrepareAllianceSkill entry) {
        this.storageManager.update(entry);
    }

    public void updateExpeditionPrepareAllianceBuff(RPCEWUsePrepareSkill.Request request) {
        if (request.buffType == GameEnums.ExpeditionSyncBuffType.PrepareAllianceBuff.id()) {
            ExpeditionWarPrepareAllianceBuff allianceBuff = getExpeditionWarPrepareAllianceBuff(request.allianceId, request.warId);
            if (Objects.isNull(allianceBuff)) {
                allianceBuff = new ExpeditionWarPrepareAllianceBuff();
                allianceBuff.setAllianceId(request.allianceId);
                allianceBuff.setWarId(request.warId);
                allianceBuff.setPrepareLevel(request.prepareLevel);
                allianceBuff.setBuff(request.prepareBuff);
                allianceBuff.setExpireTime(request.expireTime);
                create(allianceBuff);
            } else {
                if (allianceBuff.getPrepareLevel() < request.prepareLevel) {
                    allianceBuff.setPrepareLevel(request.prepareLevel);
                    allianceBuff.setBuff(request.prepareBuff);
                    allianceBuff.setExpireTime(request.expireTime);
                    update(allianceBuff);
                }
            }
        } else {
            ExpeditionWarPrepareAllianceSkill allianceSkill = getExpeditionWarPrepareAllianceSkill(request.allianceId, request.warId, request.skillGid);
            if (Objects.isNull(allianceSkill)) {
                allianceSkill = new ExpeditionWarPrepareAllianceSkill();
                allianceSkill.setAllianceId(request.allianceId);
                allianceSkill.setWarId(request.warId);
                allianceSkill.setSkillGid(request.skillGid);
                allianceSkill.setSkillBuff(request.prepareBuff);
                allianceSkill.setExpireTime(request.expireTime);
                create(allianceSkill);
            } else {
                long now = Time.nowLong();
                if (now > allianceSkill.getExpireTime()) {
                    allianceSkill.setSkillBuff(request.prepareBuff);
                    allianceSkill.setExpireTime(request.expireTime);
                    update(allianceSkill);
                }
            }
        }
        for (Long userId : request.userIds) {
            ExpeditionArmyService.instance.updateViewEWUserData(userId);
        }
    }

    public ViewEWPrepareSkill createExpeditionWarPrepareSkill(long allianceId, long warId) {
        ViewEWPrepareSkill view = new ViewEWPrepareSkill();
        List<ExpeditionWarPrepareAllianceSkill> allianceSkill = getExpeditionWarPrepareAllianceSkill(allianceId, warId);
        if (!allianceSkill.isEmpty()) {
            ExpeditionWarPrepareAllianceSkill skill = allianceSkill.get(0);
            if (Time.nowLong() < skill.getExpireTime()) {
                view.status = GameEnums.ExpeditionWarPrepareSkillStatus.InUseSkill.id();
                view.skillGid = skill.getSkillGid();
                view.timeLeft = skill.getTimeLeft();
            }
        }
        return view;
    }
}
