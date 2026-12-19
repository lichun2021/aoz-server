package com.camelgames.doomsdayserver.service.newminigame;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.NewMiniGameLevelType;
import com.camelgames.doomsdayserver.GameEnums.NewMiniGameUnlockType;
import com.camelgames.doomsdayserver.GameEnums.UnrivaledEmergencyEventStatus;
import com.camelgames.doomsdayserver.GameEnums.UnrivaledEmergencyRewardStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDailyTask;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerRecord;
import com.camelgames.doomsdayserver.bean.newminigame.UserNewMiniGame;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledChallenge;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledHero;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledTalent;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.HeroConf;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.doomsdayserver.configs.newminigame.NewMiniGameConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledEmergencyEventAccumulateConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameChallengeConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf.UnrivaledGameTalentLevelConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGlobalConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUnrivaledEmergencyReward;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MD5;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

;

public class UserNewMiniGameService {
    public static UserNewMiniGameService instance;
    private GameStorageManager storageManager;

    public UserNewMiniGameService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserNewMiniGame newMinigame) {
        this.getStorageManager().create(newMinigame);
    }

    public UserNewMiniGame getUserNewMineGame(long userId) {
        UserNewMiniGame userNewMiniGame = getStorageManager().getCross(UserNewMiniGame.class, userId);
        if (userNewMiniGame == null) {
            userNewMiniGame = new UserNewMiniGame();
            userNewMiniGame.setUserId(userId);
            create(userNewMiniGame);
        }
        return userNewMiniGame;
    }

    public void update(UserNewMiniGame newMinigame) {
        this.getStorageManager().update(newMinigame);
    }

    public UserNewMiniGame findUserNewMiniGame(long userId) {
        return this.storageManager.getCross(UserNewMiniGame.class, userId);
    }

    public List<UserUnrivaledTalent> findUserUnrivaledTalent(long userId) {
        return this.storageManager.query(UserUnrivaledTalent.class, userId);
    }

    public UserUnrivaledTalent findUserUnrivaledTalent(long userId, int groupId) {
        List<UserUnrivaledTalent> talents = findUserUnrivaledTalent(userId);
        for (UserUnrivaledTalent talent : talents) {
            if (talent.getGroupId() == groupId) {
                return talent;
            }
        }
        return null;
    }

    public void paySuccess(long userId, int talentId) {
        int resolvedId = com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.resolveSuperTalentId(talentId);
        UnrivaledGameTalentConf talentConf = ConfigManager.getInstance().getUnrivaledGameTalentConf(resolvedId);
        Assertion.notNull(talentConf, "user %d pay unrivaled talent %d error", userId, resolvedId);
        UserUnrivaledTalent talent = findUserUnrivaledTalent(userId, talentConf.getGroup());
        if (talent != null) {
            Assertion.isFalse(talent.getLevels().containsKey(resolvedId), "user %d unrivaled talent %d already paid", userId, resolvedId);
        } else {
            talent = new UserUnrivaledTalent();
            talent.setUserId(userId);
            talent.setGroupId(talentConf.getGroup());
            create(talent);
        }
        talent.getLevels().put(resolvedId, 0);
        talent.checkComplete();
        update(talent);
    }

    /**
     * Idempotent safe variant used by Phase 5 sandbox UnchartedTalent(62) purchases.
     */
    public void paySuccessSafe(long userId, int talentId) {
        int resolvedId = com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.resolveSuperTalentId(talentId);
        UnrivaledGameTalentConf talentConf = ConfigManager.getInstance().getUnrivaledGameTalentConf(resolvedId);
        int groupId = (talentConf != null) ? talentConf.getGroup() : 0;
        UserUnrivaledTalent talent = findUserUnrivaledTalent(userId, groupId);
        if (talent == null) {
            talent = new UserUnrivaledTalent();
            talent.setUserId(userId);
            talent.setGroupId(groupId);
            create(talent);
        }
        if (!talent.getLevels().containsKey(resolvedId)) {
            talent.getLevels().put(resolvedId, 0);
            talent.checkComplete();
            update(talent);
        }
    }

    public void refundTalent(long userId, int talentId) {
        UnrivaledGameTalentConf talentConf = ConfigManager.getInstance().getUnrivaledGameTalentConf(talentId);
        if (talentConf == null) {
            return;
        }
        UserUnrivaledTalent talent = findUserUnrivaledTalent(userId, talentConf.getGroup());
        if (talent == null) {
            return;
        }
        if (talent.getLevels().containsKey(talentId)) {
            talent.getLevels().remove(talentId);
            update(talent);
        }
    }

    public void create(UserUnrivaledTalent talent) {
        this.storageManager.create(talent);
    }

    public void update(UserUnrivaledTalent talent) {
        this.storageManager.update(talent);
    }

    public List<Integer> getUnrivaledTalent(long userId) {
        List<UserUnrivaledTalent> talents = findUserUnrivaledTalent(userId);
        return getUnrivaledTalent(talents);
    }

    public List<Integer> getUnrivaledTalent(List<UserUnrivaledTalent> talents) {
        List<Integer> levels = new ArrayList<>();
        for (UserUnrivaledTalent talent : talents) {
            for (Entry<Integer, Integer> entry : talent.getLevels().entrySet()) {
                levels.add(entry.getKey());
                levels.add(entry.getValue());
            }
        }
        return levels;
    }

    public UserUnrivaledHero findUserUnrivaledHero(long userId) {
        return this.storageManager.getCross(UserUnrivaledHero.class, userId);
    }

    public void create(UserUnrivaledHero hero) {
        this.storageManager.create(hero);
    }

    public void update(UserUnrivaledHero hero) {
        this.storageManager.update(hero);
    }

    public List<Integer> getUserUnrivaledHero(long userId) {
        UserUnrivaledHero hero = findUserUnrivaledHero(userId);
        if (hero == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(hero.getHeroGids());
    }

    public UserUnrivaledChallenge findUnrivaledChallenge(long userId) {
        return getStorageManager().getCross(UserUnrivaledChallenge.class, userId);
    }

    public UserUnrivaledChallenge getOrCreateUnrivaledChallenge(long userId) {
        UserUnrivaledChallenge game = findUnrivaledChallenge(userId);
        if (game == null) {
            game = new UserUnrivaledChallenge();
            game.setUserId(userId);
            create(game);
        }
        return game;
    }

    public void create(UserUnrivaledChallenge challenge) {
        this.storageManager.create(challenge);
    }

    public void update(UserUnrivaledChallenge challenge) {
        this.storageManager.update(challenge);
    }

    public int getTalentPoint(long userId) {
        UserUnrivaledChallenge challenge = findUnrivaledChallenge(userId);
        if (challenge == null) {
            return 0;
        }
        return challenge.getTalentPoint();
    }

    public UserUnrivaledEmergencyEvent findUserUnrivaledEmergencyEvent(long userId) {
        return getStorageManager().getCross(UserUnrivaledEmergencyEvent.class, userId);
    }

    public UserUnrivaledEmergencyEvent getAndRefreshUserUnrivaledEmergencyEvent(long userId) {
        UserUnrivaledEmergencyEvent event = findUserUnrivaledEmergencyEvent(userId);
        int resetLeftCount = ConfigManager.getInstance().getUnrivaledGlobalConf().getRadioQuestTimesReset();
        if (event == null) {
            event = new UserUnrivaledEmergencyEvent();
            event.setUserId(userId);
            event.setCurrentEventId(0);
            event.setLastRefreshTime(0);
            event.setLeftCount(resetLeftCount);
            event.setLastCountResetTime(Time.nowLong());
            event.setRunning(false);
            create(event);
        } else if (!Time.isSameDay(event.getLastCountResetTime(), Time.nowLong())) {
            event.setLeftCount(resetLeftCount);
            event.setLastCountResetTime(Time.nowLong());
            update(event);
        }
        return event;
    }

    public void create(UserUnrivaledEmergencyEvent event) {
        this.storageManager.create(event);
    }

    public void update(UserUnrivaledEmergencyEvent event) {
        this.storageManager.update(event);
    }

    /**
     * 是否完成标记，普通关卡第8关未完成返回1，全部关卡未完成返回2，全部完成返回0
     * @param userId
     * @return
     */
    public int isGameFinished(long userId) {
        UserNewMiniGame game = findUserNewMiniGame(userId);
        if (game == null) {
            return 1;
        }
        if (!game.getPassedTask().contains(8)) {
            return 1;
        }
        boolean finish = true;
        List<NewMiniGameConf> confs = ConfigManager.getInstance().getNewMiniGameConf().stream().filter(e -> e.getType() == NewMiniGameLevelType.Normal.id() || e.getType() == NewMiniGameLevelType.Boss.id()).collect(Collectors.toList());
        for (NewMiniGameConf conf : confs) {
            if (!game.getPassedTask().contains(conf.getLevelId())) {
                finish = false;
                break;
            }
        }
        if (finish) {
            UserUnrivaledChallenge uGame = findUnrivaledChallenge(userId);
            if (uGame != null) {
                Map<Integer, UnrivaledGameChallengeConf> uConfs = ConfigManager.getInstance().getUnrivaledGameChallengeConfMap();
                for (int levelId : uConfs.keySet()) {
                    if (!uGame.getPassedTask().contains(levelId)) {
                        finish = false;
                        break;
                    }
                }
            } else {
                finish = false;
            }
        }
        return finish ? 0 : 2;
    }

    public void checkChallenge(UserNewMiniGame game, UnrivaledGameChallengeConf conf, List<Object> logs) {
        long userId = game.getUserId();
        List<Integer> heroGids = getUserUnrivaledHero(userId);
        List<HeroInfo> heroes = HeroService.instance.getUserHeros(userId);
        for (List<String> unlock : conf.getUnlock()) {
            checkChallenge(game, unlock, heroGids, heroes, logs);
        }
    }

    public void checkChallenge(long userId, int levelId, List<Object> logs) {
        UserUnrivaledChallenge challenge = getOrCreateUnrivaledChallenge(userId);
        UserNewMiniGame game = getUserNewMineGame(userId);
        UnrivaledGameChallengeConf conf = ConfigManager.getInstance().getUnrivaledGameChallengeConfMap().get(levelId);
        List<Integer> heroGids = getUserUnrivaledHero(userId);
        List<HeroInfo> heroes = HeroService.instance.getUserHeros(userId);
//        if (conf.getSectionId() > 1) {
//            int lastLevel = UnrivaledGameChallengeConf.getLevel(conf.getChapterId(), conf.getSectionId() - 1);
//            Assertion.isTrue(challenge.getPassedTask().contains(lastLevel), RPCErrorType.ErrorDataError, "user %d challenge %d_%d not finish", userId, conf.getChapterId(),
//                    conf.getSectionId() - 1);
//        } else if (conf.getChapterId() > 1) {
//            int lastChapterId = conf.getChapterId() - 1;
//            int lastSectionId = ConfigManager.getInstance().getUnrivaledChallengeChapterLevelCount(lastChapterId);
//            int lastLevel = UnrivaledGameChallengeConf.getLevel(lastChapterId, lastSectionId);
//            Assertion.isTrue(challenge.getPassedTask().contains(lastLevel), RPCErrorType.ErrorDataError, "user %d challenge %d_%d not finish", userId, lastChapterId, lastSectionId);
//        }
        for (List<String> unlock : conf.getUnlock()) {
            Assertion.isTrue(checkChallenge(game, unlock, heroGids, heroes, logs), RPCErrorType.ErrorDataError, "user %d new mini game chapId %d stageId %d unlockConf check error, unlock cond: %s.", userId, conf.getChapterId(), conf.getSectionId(), unlock.toString());
        }
    }

    public boolean checkChallenge(UserNewMiniGame game, List<String> unlock, List<Integer> heroGids, List<HeroInfo> heroes, List<Object> logs) {
        long userId = game.getUserId();
        int type = Integer.valueOf(unlock.get(0));
        boolean isUnlock = false;
        if (type == 0) {
            // 关卡判断
            int stageType = Integer.valueOf(unlock.get(1));
            if (stageType == 0) {
                // 普通关卡
                int stageId = Integer.valueOf(unlock.get(2));
                isUnlock = game.getPassedTask().contains(stageId);
                // Assertion.isTrue(game.getPassedTask().contains(stageId), RPCErrorType.ErrorDataError, "user %d new game %d not finish", userId, stageId);
            } else {
                String[] stage = unlock.get(2).split("_");
                int stageId = UnrivaledGameChallengeConf.getLevel(Integer.valueOf(stage[0]), Integer.valueOf(stage[1]));
                isUnlock = game.getPassedTask().contains(stageId);
                // Assertion.isTrue(game.getPassedTask().contains(stageId), RPCErrorType.ErrorDataError, "user %d challenge %d not finish", userId, stageId);
            }
        } else if (type == 1) {
            // 主城等级
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            int cityLevel = Integer.valueOf(unlock.get(1)) - 1;
            isUnlock = wu.getCityLevel() >= cityLevel;
            // Assertion.isTrue(wu.getCityLevel() >= cityLevel, RPCErrorType.ErrorDataError, "user %d city level %d need %d", userId, wu.getCityLevel(), cityLevel);
        } else if (type == 2) {
            // 上阵$0个$1星以上$2品质副官
            int count = 0;
            int need = Integer.valueOf(unlock.get(1));
            int star = Integer.valueOf(unlock.get(2));
            int stage = Integer.valueOf(unlock.get(3));
            int rank = Integer.valueOf(unlock.get(4));
            for (int gid : heroGids) {
                for (HeroInfo hero : heroes) {
                    if (hero.getGid() == gid) {
                        if (star == 0 || hero.getStar() > star || (hero.getStar() == star && hero.getStarStage() >= stage)) {
                            HeroConf heroConf = HeroConfManager.instance.getHeroConf(gid);
                            if (heroConf.getRank() >= rank) {
                                count++;
                            }
                        }
                        break;
                    }
                }
            }
            isUnlock = count >= need;
            // Assertion.isTrue(count >= need, RPCErrorType.ErrorDataError, "user %d use hero %d need %d", userId, count, need);
        } else if (type == 3) {
            int count = 0;
            int need = Integer.valueOf(unlock.get(1));
            int star = Integer.valueOf(unlock.get(2));
            int stage = Integer.valueOf(unlock.get(3));
            int heroType = Integer.valueOf(unlock.get(4));
            for (int gid : heroGids) {
                for (HeroInfo hero : heroes) {
                    if (hero.getGid() == gid) {
                        if (star == 0 || hero.getStar() > star || (hero.getStar() == star && hero.getStarStage() >= stage)) {
                            HeroConf heroConf = HeroConfManager.instance.getHeroConf(gid);
                            if (heroConf.getType() == heroType) {
                                count++;
                            }
                        }
                        break;
                    }
                }
            }
            isUnlock = count >= need;
            // Assertion.isTrue(count >= need, RPCErrorType.ErrorDataError, "user %d use hero %d need %d", userId, count, need);
        } else if (type == 4) {
            int star = Integer.valueOf(unlock.get(1));
            int stage = Integer.valueOf(unlock.get(2));
            int heroGid = Integer.valueOf(unlock.get(3));
            Assertion.isTrue(heroGids.contains(heroGid), RPCErrorType.ErrorDataError, "user %d need use hero %d", userId, heroGid);
            HeroInfo hero = null;
            for (HeroInfo h : heroes) {
                if (h.getGid() == heroGid && h.getStar() > star || (h.getStar() == star && h.getStarStage() >= stage)) {
                    hero = h;
                    break;
                }
            }
            isUnlock = hero != null;
            // Assertion.notNull(hero, RPCErrorType.ErrorDataError, "user %d need use hero %d star %d", userId, heroGid, star);
        } else if (type == NewMiniGameUnlockType.titanPower.id()) {
            int powerConf = Integer.valueOf(unlock.get(1));
            UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
            Assertion.notNull(upr, RPCErrorType.ErrorDataError, "user %d titan power %d need %d", userId, 0, powerConf);
            int power = upr.getPet();
            isUnlock = power >= powerConf;
            // Assertion.isTrue(power >= powerConf, RPCErrorType.ErrorDataError, "user %d titan power %d need %d", userId, power, powerConf);
            if (logs != null) { logs.addAll(Arrays.asList(type, power)); }
        } else if (type == NewMiniGameUnlockType.equipPower.id()) {
            int powerConf = Integer.valueOf(unlock.get(1));
            UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
            Assertion.notNull(upr, RPCErrorType.ErrorDataError, "user %d titan power %d need %d", userId, 0, powerConf);
            int power = upr.getEquip();
            isUnlock = power >= powerConf;
            // Assertion.isTrue(power >= powerConf, RPCErrorType.ErrorDataError, "user %d equip power %d need %d", userId, power, powerConf);
            if (logs != null) { logs.addAll(Arrays.asList(type, power)); }
        } else if (type == NewMiniGameUnlockType.fighterPower.id()) {
            int powerConf = Integer.valueOf(unlock.get(1));
            UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
            Assertion.notNull(upr, RPCErrorType.ErrorDataError, "user %d titan power %d need %d", userId, 0, powerConf);
            int power = upr.getFighter();
            isUnlock = power >= powerConf;
            // Assertion.isTrue(power >= powerConf, RPCErrorType.ErrorDataError, "user %d fighter power %d need %d", userId, power, powerConf);
            if (logs != null) { logs.addAll(Arrays.asList(type, power)); }
        }
        return isUnlock;
    }

    public void testResetTalent(long userId, int groupId, RPCTestAny.Response response) {
        resetTalent(userId, groupId);
        response.result = "操作成功";
    }

    public void resetTalent(long userId, int groupId) {
        List<UserUnrivaledTalent> talents = findUserUnrivaledTalent(userId);
        List<Reward> rewards = new ArrayList<>();
        for (UserUnrivaledTalent talent : talents) {
            if (groupId == -1 || groupId == talent.getGroupId()) {
                if (talent.getGroupId() > 0) {
                    Map<Integer, Integer> levels = talent.getLevels();
                    for (int gid : levels.keySet()) {
                        int level = levels.get(gid);
                        UnrivaledGameTalentConf talentConf = ConfigManager.getInstance().getUnrivaledGameTalentConf(gid);
                        List<UnrivaledGameTalentLevelConf> levelConfs = talentConf.getLevelConfs();
                        for (int i = 0; i < level; i++) {
                            UnrivaledGameTalentLevelConf levelConf = levelConfs.get(i);
                            rewards = RewardUtil.combine(rewards, levelConf.getCost());
                        }
                    }
                }
                talent.getLevels().clear();
                talent.setComplete(false);
                update(talent);
            }
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RewardService.getInstance().giveRewards(user, rewards);
    }

    public void unrivaledGameOperate(UserInfo user, int operate, String extData, String signature) {
        Map m = JsonUtils.fromStringToMap(extData);
        Map recordHeroInfo = (Map) m.get("RecordHeroInfo");
        int levelId = (int) recordHeroInfo.get("LevelId");
        if (levelId == -1) {
            // 新手关卡不校验
            return;
        }

        // 校验signature
        String sign = MD5.Encoder(extData + user.getToken());
        if (!signature.equalsIgnoreCase(sign)) {
            throw RPCExceptions.error(RPCErrorType.ErrorTokenInvalid);
        }

        Map heroes = (Map) recordHeroInfo.get("HeroInfos");
        UnrivaledCheaterDetectService.instance.checkHeroes(user.getId(), heroes);
        Map skills = (Map) recordHeroInfo.get("SkillInfos");
        UnrivaledCheaterDetectService.instance.checkSkills(user.getId(), skills);
        double hp = (double) recordHeroInfo.get("Hp");
        int totalHp = (int) recordHeroInfo.get("TotalHp");
        UnrivaledCheaterDetectService.instance.checkHp(user, hp, totalHp);
    }

    public int getUserUnrivaledEmergencyEventStatus(UserUnrivaledEmergencyEvent event) {
        List<NewMiniGameConf> confs = ConfigManager.getInstance().getNewMiniGameEmergencyEvent();
        int eventStatus = 0;
        if (Time.isSameDay(event.getLastRefreshTime(), Time.nowLong())) {
            if (event.currentFinished()) {
                int rewardStatus = event.getEventStatus().get(event.getCurrentEventId());
                if (confs.size() <= event.getEventStatus().size()) {
                    eventStatus = UnrivaledEmergencyEventStatus.AllFinished.id();
                } else if (rewardStatus == UnrivaledEmergencyRewardStatus.CanReward.id()) {
                    eventStatus = UnrivaledEmergencyEventStatus.Completed.id();
                } else {
                    eventStatus = UnrivaledEmergencyEventStatus.WaitingNext.id();
                }
            } else {
                eventStatus = UnrivaledEmergencyEventStatus.Activate.id();
            }
        } else {
            if (confs.size() <= event.getEventStatus().size()) {
                eventStatus = UnrivaledEmergencyEventStatus.AllFinished.id();
            } else {
                eventStatus = UnrivaledEmergencyEventStatus.HaveEvent.id();
            }
        }
        return eventStatus;
    }

    public List<ViewUnrivaledEmergencyEvent> getUserViewUnrivaledEmergencyEvent(UserUnrivaledEmergencyEvent event) {
        List<NewMiniGameConf> confs = ConfigManager.getInstance().getNewMiniGameEmergencyEvent();
        Map<Integer, Integer> status = event.getEventStatus();
        List<ViewUnrivaledEmergencyEvent> views = Lists.newArrayList();
        for (NewMiniGameConf conf : confs) {
            ViewUnrivaledEmergencyEvent view = new ViewUnrivaledEmergencyEvent();
            view.eventId = conf.getLevelId();
            if (status.containsKey(conf.getLevelId())) {
                view.status = status.get(conf.getLevelId());
            } else {
                view.status = UnrivaledEmergencyRewardStatus.CanNotReward.id();
            }
            views.add(view);
        }
        return views;
    }

    public List<ViewUnrivaledEmergencyReward> getUserViewUnrivaledEmergencyReward(UserUnrivaledEmergencyEvent event) {
        Collection<UnrivaledEmergencyEventAccumulateConf> accumulateConfs = ConfigManager.getInstance().getUnrivaledEmergencyEventAccumulateConfMap().values();
        Map<Integer, Integer> status = event.getEventStatus();
        Set<Integer> rewardStatus = event.getEventAccumulateRewardStatus();
        List<ViewUnrivaledEmergencyReward> accumulateViews = Lists.newArrayList();
        for (UnrivaledEmergencyEventAccumulateConf accumulateConf : accumulateConfs) {
            ViewUnrivaledEmergencyReward view = new ViewUnrivaledEmergencyReward();
            view.finishEventCount = accumulateConf.getNum();
            if (rewardStatus.contains(accumulateConf.getNum())) {
                view.status = UnrivaledEmergencyRewardStatus.HaveRewarded.id();
            } else {
                if (status.values().size() >= accumulateConf.getNum()) {
                    view.status = UnrivaledEmergencyRewardStatus.CanReward.id();
                } else {
                    view.status = UnrivaledEmergencyRewardStatus.CanNotReward.id();
                }
            }
            accumulateViews.add(view);
        }
        return accumulateViews;
    }

    public int computeNextUnrivaledEmergencyEventId(long userId) {
        int nextEmergencyEvent = 0;
        List<NewMiniGameConf> confs = ConfigManager.getInstance().getNewMiniGameEmergencyEvent();
        WorldUser worldUser = WorldUserManager.getInstance().get(userId);
        UserNewMiniGame miniGame = getUserNewMineGame(userId);
        UserUnrivaledEmergencyEvent event = getAndRefreshUserUnrivaledEmergencyEvent(userId);
        Map<Integer, Integer> options = Maps.newHashMap();
        for (NewMiniGameConf conf : confs) {
            List<NewMiniGameConf.UnlockConf> unlockConfs = conf.getUnlock();
            boolean fulfill = true;
            for (NewMiniGameConf.UnlockConf unlockConf : unlockConfs) {
                if (unlockConf.getType() == NewMiniGameUnlockType.passSpecialLevel.id()) {
                    if (!event.getEventStatus().containsKey(unlockConf.getParam())) {
                        fulfill = false;
                        break;
                    }
                } else if (unlockConf.getType() == NewMiniGameUnlockType.cityReachLevel.id()) {
                    if (worldUser.getCityLevel() + 1 < unlockConf.getParam()) {
                        fulfill = false;
                        break;
                    }
                } else if (unlockConf.getType() == NewMiniGameUnlockType.finishBeforeLevel.id()) {
                    if (!miniGame.getFinishedTask().contains(unlockConf.getParam())) {
                        fulfill = false;
                        break;
                    }
                }
            }
            if (fulfill && !event.getEventStatus().containsKey(conf.getLevelId())) {
                options.put(conf.getLevelId(), conf.getRefreshRate());
            }
        }
        if (!options.isEmpty()) {
            int totalWeight = options.values().stream().mapToInt(Integer::intValue).sum();
            Random random = new Random(Time.nowLong());
            int n = random.nextInt(totalWeight);
            int weightSum = 0;
            for (Map.Entry<Integer, Integer> entry : options.entrySet()) {
                weightSum += entry.getValue();
                if (n < weightSum) {
                    nextEmergencyEvent = entry.getKey();
                    break;
                }
            }
        }
        return nextEmergencyEvent;
    }

    public int computeUserTotalCount(long userId) {
        UnrivaledGlobalConf globalConf = ConfigManager.getInstance().getUnrivaledGlobalConf();
        UserDailyTask dailyTask = UserDailyTaskService.instance.findById(UserDailyTask.class, userId);
        int scoreGearCount = UserDailyTaskService.instance.computeRewardScoreGearCount(dailyTask.getIndexList());
        int extraCount = 0;
        for (Integer integer : globalConf.getRadioQuestTimesGet()) {
            if (scoreGearCount >= integer) {
                extraCount += 1;
            }
        }
        return globalConf.getRadioQuestTimesReset() + extraCount;
    }

    public void processUnrivaledEmergencyEventAddTimes(long userId, int oldScoreCount, int newScoreCount) {
        UnrivaledGlobalConf conf = ConfigManager.getInstance().getUnrivaledGlobalConf();
        for (Integer integer : conf.getRadioQuestTimesGet()) {
            if (oldScoreCount < integer && newScoreCount >= integer) {
                UserUnrivaledEmergencyEvent event = getAndRefreshUserUnrivaledEmergencyEvent(userId);
                event.setLeftCount(event.getLeftCount() + 1);
                update(event);
            }
        }
    }

    public boolean canRewardUnrivaledEvent(long userId) {
        UserUnrivaledEmergencyEvent event = getAndRefreshUserUnrivaledEmergencyEvent(userId);
        List<ViewUnrivaledEmergencyReward> accumulateRewards = getUserViewUnrivaledEmergencyReward(event);
        return event.getEventStatus().values().contains(UnrivaledEmergencyRewardStatus.CanReward.id()) ||
                accumulateRewards.stream().filter(e -> e.status == UnrivaledEmergencyRewardStatus.CanReward.id()).findAny().isPresent();
    }

    public void logStart(long userId, int levelId, List<Object> params) {
        if (params == null || params.isEmpty()) {
            return;
        }
        log("new_mini_game_start", userId, levelId, 0, params.toArray());
    }

    public void logPass(long userId, int levelId, List<Object> params) {
        if (params == null || params.isEmpty()) {
            return;
        }
        log("new_mini_game_pass", userId, levelId, 0, params.toArray());
    }

    public void logStartChallenge(long userId, int chapterId, int sectionId, List<Object> params) {
        if (params == null || params.isEmpty()) {
            return;
        }
        log("new_mini_game_start_challenge", userId, chapterId, sectionId, params.toArray());
    }

    public void logPassChallenge(long userId, int chapterId, int sectionId, List<Object> params) {
        if (params == null || params.isEmpty()) {
            return;
        }
        log("new_mini_game_pass_challenge", userId, chapterId, sectionId, params.toArray());
    }

    public void log(String logName, long userId, int levelId1, int levelId2, Object... params) {
        try {
            List<Integer> value1 = Arrays.stream(params)
                    .map(Integer.class::cast)
                    .collect(Collectors.toList());
            RewardLog log = new RewardLog(0, levelId1, levelId2, GameUtility.convertListToString(value1));
            log.setLogName(logName);
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add {} user {} levelId1 {} levelId2 {}.", logName, userId, levelId1, levelId2);
        }
    }

    public Set<Integer> getThemeLevelIdTips(UserNewMiniGame userNewMiniGame) {
        Set<Integer> showLevelIdTips = Sets.newHashSet();
        for (Integer themeId : userNewMiniGame.getTips()) {
            NewMiniGameConf newMiniGameThemeConf = ConfigManager.getInstance().getNewMiniGameConf(themeId);
            if (newMiniGameThemeConf != null) {
                showLevelIdTips.add(newMiniGameThemeConf.getLevelId());
                for (NewMiniGameConf.UnlockConf unlockConf : newMiniGameThemeConf.getUnlock()) {
                    if (!checkUnlock(userNewMiniGame, unlockConf)) {
                        showLevelIdTips.remove(newMiniGameThemeConf.getLevelId());
                        break;
                    }
                }
            }
        }
        if (!showLevelIdTips.isEmpty()) {
            userNewMiniGame.getTips().removeAll(showLevelIdTips);
            UserNewMiniGameService.instance.update(userNewMiniGame);
        }
        return showLevelIdTips;
    }

    public void checkUnlock(UserNewMiniGame userNewMiniGame, List<NewMiniGameConf.UnlockConf> unlockConfs, List<Object> logs) {
        for (NewMiniGameConf.UnlockConf unlockConf : unlockConfs) {
            checkUnlock(userNewMiniGame, unlockConf, logs);
        }
    }

    public void checkUnlock(long userId, int levelId, List<Object> logs) {
        NewMiniGameConf newMiniGameConf = ConfigManager.getInstance().getNewMiniGameConf(levelId);
        if (newMiniGameConf != null) {
            UserNewMiniGame userNewMiniGame = UserNewMiniGameService.instance.getUserNewMineGame(userId);
            List<NewMiniGameConf.UnlockConf> unlockConfs = newMiniGameConf.getUnlock();
            for (NewMiniGameConf.UnlockConf unlockConf : unlockConfs) {
                Assertion.isTrue(checkUnlock(userNewMiniGame, unlockConf, logs), RPCErrorType.ErrorDataError, "user %d new mini game levelId %d unlockConf check error.", userId, levelId);
                // if (unlockConf.getType() == NewMiniGameUnlockType.finishBeforeLevel.id()) {
                //     List<Integer> finished = userNewMiniGame.getFinishedTask();
                //     Assertion.isTrue(finished.contains(unlockConf.getParam()), RPCErrorType.ErrorDataError, "not finish before level!");
                // } else if (unlockConf.getType() == NewMiniGameUnlockType.cityReachLevel.id()) {
                //     WorldUser worldUser = WorldUserManager.getInstance().get(userId);
                //     Assertion.isTrue(worldUser.getCityLevel() + 1 >= unlockConf.getParam(), RPCErrorType.ErrorDataError, "not reach city level!");
                // } else if (unlockConf.getType() == NewMiniGameUnlockType.passSpecialLevel.id()) {
                //     List<Integer> passed = userNewMiniGame.getPassedTask();
                //     Assertion.isTrue(passed.contains(unlockConf.getParam()), RPCErrorType.ErrorDataError, "not pass special level!");
                // } else if (unlockConf.getType() == NewMiniGameUnlockType.titanPower.id()) {
                //     UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
                //     Assertion.notNull(upr, RPCErrorType.ErrorDataError, "user %d titan power %d need %d", userId, 0, unlockConf.getParam());
                //     int power = upr.getPet();
                //     Assertion.isTrue(power >= unlockConf.getParam(), RPCErrorType.ErrorDataError, "user %d titan power %d need %d", userId, power, unlockConf.getParam());
                // } else if (unlockConf.getType() == NewMiniGameUnlockType.equipPower.id()) {
                //     UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
                //     Assertion.notNull(upr, RPCErrorType.ErrorDataError, "user %d titan power %d need %d", userId, 0, unlockConf.getParam());
                //     int power = upr.getEquip();
                //     Assertion.isTrue(power >= unlockConf.getParam(), RPCErrorType.ErrorDataError, "user %d equip power %d need %d", userId, power, unlockConf.getParam());
                // } else if (unlockConf.getType() == NewMiniGameUnlockType.fighterPower.id()) {
                //     UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
                //     Assertion.notNull(upr, RPCErrorType.ErrorDataError, "user %d titan power %d need %d", userId, 0, unlockConf.getParam());
                //     int power = upr.getFighter();
                //     Assertion.isTrue(power >= unlockConf.getParam(), RPCErrorType.ErrorDataError, "user %d fighter power %d need %d", userId, power, unlockConf.getParam());
                // }
            }
        }
    }

    private boolean checkUnlock(UserNewMiniGame userNewMiniGame, NewMiniGameConf.UnlockConf unlockConf) {
        return checkUnlock(userNewMiniGame, unlockConf, null);
    }

    private boolean checkUnlock(UserNewMiniGame userNewMiniGame, NewMiniGameConf.UnlockConf unlockConf, List<Object> logs) {
        boolean isUnlock = false;
        if (userNewMiniGame == null || unlockConf == null) {
            return isUnlock;
        }
        long userId = userNewMiniGame.getUserId();
        if (userId <= 0l) {
            return isUnlock;
        }
        if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.finishBeforeLevel.id()) {
            if (unlockConf.getParam() <= 0) {
                // Allow legacy/existing accounts that skipped prelude stage -1 to start stage 1 seamlessly
                isUnlock = true;
            } else {
                List<Integer> finished = userNewMiniGame.getFinishedTask();
                isUnlock = finished.contains(unlockConf.getParam());
            }
        } else if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.cityReachLevel.id()) {
            WorldUser worldUser = WorldUserManager.getInstance().get(userId);
            isUnlock = worldUser.getCityLevel() + 1 >= unlockConf.getParam();
        } else if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.passSpecialLevel.id()) {
            List<Integer> passed = userNewMiniGame.getPassedTask();
            isUnlock = passed.contains(unlockConf.getParam());
        } else if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.titanPower.id()) {
            UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
            isUnlock = upr != null && upr.getPet() >= unlockConf.getParam();
            if (logs != null) { logs.addAll(Arrays.asList(unlockConf.getType(), upr.getPet())); };
        } else if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.equipPower.id()) {
            UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
            isUnlock = upr != null && upr.getEquip() >= unlockConf.getParam();
            if (logs != null) { logs.addAll(Arrays.asList(unlockConf.getType(), upr.getEquip())); };
        } else if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.fighterPower.id()) {
            UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
            isUnlock = upr != null && upr.getFighter() >= unlockConf.getParam();
            if (logs != null) { logs.addAll(Arrays.asList(unlockConf.getType(), upr.getFighter())); };
        }
        return isUnlock;
    }

}
