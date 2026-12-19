package com.camelgames.doomsdayserver.rpc.impl.newminigame;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.NewMiniGameUnlockType;
import com.camelgames.doomsdayserver.GameEnums.UnrivaledEmergencyEventStatus;
import com.camelgames.doomsdayserver.GameEnums.UnrivaledEmergencyRewardStatus;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerRecord;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.newminigame.UserNewMiniGame;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledChallenge;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledHero;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivityCrew;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledTalent;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.newminigame.NewMiniGameConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledEmergencyEventAccumulateConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameChallengeConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameChallengeGroupConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf.UnrivaledGameTalentLevelConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyEnhanceLevelConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyItemConf;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingRouter;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCBuyUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCEndUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCEnhanceUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCFinishUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCFinishUnrivaledMonthlyTutorial;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCMarshalUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCPassNewMiniGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCPassUnrivaledChallenge;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCQueryNewMiniGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCQueryUnrivaledChallenge;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCQueryUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCQueryUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCRefreshUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCRewardAccumulateUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCRewardNewMiniGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCRewardUnrivaledChallenge;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCRewardUnrivaledChallengeGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCRewardUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCShareUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCStartNewMiniGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCStartUnrivaledChallenge;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCStartUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCStartUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCUnrivaledGameOperate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCUnrivaledHeroJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCUnrivaledMonthlyCrossRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCUpdateUnrivaledMonthlyCrossData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCUpgradeUnrivaledTalent;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCount;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCrew;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyData;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyStage;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.RecordUnrivaledScoreEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.unrivaledMonthly.UnrivaledMonthlyDBToolManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.hash.Hashing;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RPCAnnotation
public class NewMiniGameHandler {

    @RPCMethodAnnotation
    public RPCRewardNewMiniGame.Response rewardNewMiniGame(RequestContext requestContext, RPCRewardNewMiniGame.Request request) {
        UserInfo user = requestContext.getUser();
        int task = request.task;
        UserNewMiniGame userNewMiniGame = UserNewMiniGameService.instance.getUserNewMineGame(user.getId());
        List<Integer> rewarded = userNewMiniGame.getRewardedTask();
        List<Integer> passed = userNewMiniGame.getPassedTask();
        if (!rewarded.contains(task) && passed.contains(task)) {
            NewMiniGameConf newMiniGameConf = ConfigManager.getInstance().getNewMiniGameConf(task);
            if (newMiniGameConf != null) {
                List<Reward> rewards = newMiniGameConf.getRewardList();
                RewardService.getInstance().giveRewards(user, rewards);
                userNewMiniGame.rewardLevel(task);
                UserNewMiniGameService.instance.update(userNewMiniGame);
            } else {
                LoggerService.error("no newMinigameRewardConf. levelId:" + task);
            }
        } else {
            LoggerService.error("newMiniGame reward error! duplicate reward or not pass.");
        }
        RPCRewardNewMiniGame.Response response = new RPCRewardNewMiniGame.Response();
        response.finished = userNewMiniGame.getFinishedTask();
        response.passed = userNewMiniGame.getPassedTask();
        response.rewarded = userNewMiniGame.getRewardedTask();
        return response;
    }

    @RPCMethodAnnotation
    public RPCStartNewMiniGame.Response startNewMiniGame(RequestContext requestContext, RPCStartNewMiniGame.Request request) {
        UserInfo user = requestContext.getUser();
        int task = request.task;
        UserNewMiniGame userNewMiniGame = UserNewMiniGameService.instance.getUserNewMineGame(user.getId());
        if (task <= 0) {
            // Guide/intro level (e.g. Uncharted_Open StartNewMiniGame(-1)) - tolerate cleanly without error
            RPCStartNewMiniGame.Response response = new RPCStartNewMiniGame.Response();
            response.finished = userNewMiniGame.getFinishedTask();
            response.passed = userNewMiniGame.getPassedTask();
            response.rewarded = userNewMiniGame.getRewardedTask();
            boolean haveNextEvent = UserNewMiniGameService.instance.computeNextUnrivaledEmergencyEventId(user.getId()) > 0;
            UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
            boolean haveFinishEvent = event != null && !event.getEventStatus().isEmpty();
            response.openUnrivaledEvent = haveNextEvent || haveFinishEvent;
            if (response.openUnrivaledEvent) {
                response.eventStatus = UserNewMiniGameService.instance.getUserUnrivaledEmergencyEventStatus(event);
                response.showUnrivaledEventTip = UserNewMiniGameService.instance.canRewardUnrivaledEvent(user.getId());
            }
            response.tips = Lists.newArrayList(UserNewMiniGameService.instance.getThemeLevelIdTips(userNewMiniGame));
            return response;
        }
        NewMiniGameConf newMiniGameConf = ConfigManager.getInstance().getNewMiniGameConf(task);
        Assertion.notNull(newMiniGameConf, RPCErrorType.ErrorDataError, "not have this minigame task conf. id: " + task);
        List<Object> logs = Lists.newArrayList();
        UserNewMiniGameService.instance.checkUnlock(user.getId(), task, logs);
        UserNewMiniGameService.instance.logStart(user.getId(), task, logs);
        List<Integer> finished = userNewMiniGame.getFinishedTask();
        if (!finished.contains(task)) {
            userNewMiniGame.finishLevel(task);
            UserNewMiniGameService.instance.update(userNewMiniGame);
            NewMiniGameConf newMiniGameThemeConf = ConfigManager.getInstance().getNewMiniGameThemeConf(task);
            if (newMiniGameThemeConf != null) {
                userNewMiniGame.addTip(newMiniGameThemeConf.getLevelId());
                UserNewMiniGameService.instance.update(userNewMiniGame);
            }
        }
        UserStageTaskService.instance.recordStageTask(user.getId(), GameEnums.StageTaskType.NewMiniGameLevel, task);
        RPCStartNewMiniGame.Response response = new RPCStartNewMiniGame.Response();
        response.finished = userNewMiniGame.getFinishedTask();
        response.passed = userNewMiniGame.getPassedTask();
        response.rewarded = userNewMiniGame.getRewardedTask();
        boolean haveNextEvent = UserNewMiniGameService.instance.computeNextUnrivaledEmergencyEventId(user.getId()) > 0;
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
        boolean haveFinishEvent = event != null && !event.getEventStatus().isEmpty();
        response.openUnrivaledEvent = haveNextEvent || haveFinishEvent;
        if (response.openUnrivaledEvent) {
            response.eventStatus = UserNewMiniGameService.instance.getUserUnrivaledEmergencyEventStatus(event);
            response.showUnrivaledEventTip = UserNewMiniGameService.instance.canRewardUnrivaledEvent(user.getId());
        }
        response.tips = Lists.newArrayList(UserNewMiniGameService.instance.getThemeLevelIdTips(userNewMiniGame));
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryNewMiniGame.Response queryNewMiniGame(RequestContext requestContext, RPCQueryNewMiniGame.Request request) {
        UserInfo user = requestContext.getUser();
        UserNewMiniGame userNewMiniGame = UserNewMiniGameService.instance.getUserNewMineGame(user.getId());
        RPCQueryNewMiniGame.Response response = new RPCQueryNewMiniGame.Response();
        response.finished = userNewMiniGame.getFinishedTask();
        response.passed = userNewMiniGame.getPassedTask();
        response.rewarded = userNewMiniGame.getRewardedTask();
        boolean haveNextEvent = UserNewMiniGameService.instance.computeNextUnrivaledEmergencyEventId(user.getId()) > 0;
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
        boolean haveFinishEvent = event != null && !event.getEventStatus().isEmpty();
        response.openUnrivaledEvent = haveNextEvent || haveFinishEvent;
        if (response.openUnrivaledEvent) {
            response.eventStatus = UserNewMiniGameService.instance.getUserUnrivaledEmergencyEventStatus(event);
            response.showUnrivaledEventTip = UserNewMiniGameService.instance.canRewardUnrivaledEvent(user.getId());
        }
        UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(user.getId());
        response.historyPowers = Arrays.asList(
                NewMiniGameUnlockType.titanPower.id(), upr.getPet(),
                NewMiniGameUnlockType.equipPower.id(), upr.getEquip(),
                NewMiniGameUnlockType.fighterPower.id(), upr.getFighter()
        );
        response.tips = Lists.newArrayList(UserNewMiniGameService.instance.getThemeLevelIdTips(userNewMiniGame));
        return response;
    }

    @RPCMethodAnnotation
    public RPCPassNewMiniGame.Response passNewMiniGame(RequestContext requestContext, RPCPassNewMiniGame.Request request) {
        UserInfo user = requestContext.getUser();
        int task = request.task;
        NewMiniGameConf newMiniGameConf = ConfigManager.getInstance().getNewMiniGameConf(task);
        Assertion.notNull(newMiniGameConf, RPCErrorType.ErrorDataError, "user %d NewMiniGameConf is null, levelId %d", user.getId(), task);
        UserNewMiniGame userNewMiniGame = UserNewMiniGameService.instance.getUserNewMineGame(user.getId());
        List<Integer> finishedTask = userNewMiniGame.getFinishedTask();
        Assertion.isTrue(finishedTask.contains(task), RPCErrorType.ErrorDataError, "user not finish task, can not pass. userId" + user.getId());
        userNewMiniGame.passLevel(task);
        UserNewMiniGameService.instance.update(userNewMiniGame);
        List<Object> logs = Lists.newArrayList();
        UserNewMiniGameService.instance.checkUnlock(userNewMiniGame, newMiniGameConf.getUnlock(), logs);
        UserNewMiniGameService.instance.logPass(user.getId(), task, logs);
        RPCPassNewMiniGame.Response response = new RPCPassNewMiniGame.Response();
        response.finished = userNewMiniGame.getFinishedTask();
        response.passed = userNewMiniGame.getPassedTask();
        response.rewarded = userNewMiniGame.getRewardedTask();
        CommonResponse.getUpdate(user.getId()).unrivaledGameFinish = UserNewMiniGameService.instance.isGameFinished(user.getId());
        CommonResponse.getUpdate(user.getId()).newMiniGameMaxTask =
                Integer.valueOf(com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.computeNewMiniGameMaxTask(user.getId()));
        com.camelgames.doomsdayserver.gameplay13885.TimeLimitTaskService.instance.onMiniGameLevelPassed(user);
        return response;
    }

    @RPCMethodAnnotation
    public void upgradeTalent(RequestContext context, RPCUpgradeUnrivaledTalent.Request request) {
        UserInfo user = context.getUser();
        List<UserUnrivaledTalent> talents = UserNewMiniGameService.instance.findUserUnrivaledTalent(user.getId());
        UnrivaledGameTalentConf conf = ConfigManager.getInstance().getUnrivaledGameTalentConf(request.id);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "unrivaled talent conf is null! id %d", request.id);
        if (conf.getGroup() > 1) {
            UserUnrivaledTalent lastTalent = null;
            for (UserUnrivaledTalent talent : talents) {
                if (talent.getGroupId() == conf.getGroup() - 1) {
                    lastTalent = talent;
                    break;
                }
            }
            Assertion.isTrue(lastTalent != null && lastTalent.isComplete(), RPCErrorType.ErrorDataError, "user %d unrivaled talent %d does not complete", user.getId(),
                    conf.getGroup() - 1);
        }
        UserUnrivaledTalent t = null;
        for (UserUnrivaledTalent talent : talents) {
            if (talent.getGroupId() == conf.getGroup()) {
                t = talent;
                break;
            }
        }
        if (t == null) {
            t = new UserUnrivaledTalent();
            t.setUserId(user.getId());
            t.setGroupId(conf.getGroup());
            UserNewMiniGameService.instance.create(t);
            talents.add(t);
        }
        Assertion.isTrue(t.getLevels().getOrDefault(request.id, -1) < conf.getMaxLevel(), RPCErrorType.ErrorDataError, "user %d unrivaled talent %d level max", user.getId(),
                request.id);
        int level = t.getLevels().getOrDefault(request.id, -1) + 1;
        t.getLevels().put(request.id, level);
        t.checkComplete();
        UnrivaledGameTalentLevelConf levelConf = conf.getLevelConf(level);
        RewardService.getInstance().pay(user, levelConf.getCost());
        UserNewMiniGameService.instance.update(t);
        CommonResponse.getUpdate(user.getId()).unrivaledTalents = UserNewMiniGameService.instance.getUnrivaledTalent(talents);
    }

    @RPCMethodAnnotation
    public void heroJoin(RequestContext context, RPCUnrivaledHeroJoin.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(request.heroes.size() <= 3, RPCErrorType.ErrorDataError, "user %d use hero size %d error", user.getId(), request.heroes.size());
        List<HeroInfo> heroes = HeroService.instance.getUserHeros(user.getId());
        boolean check = true;
        int errorGid = -1;
        for (int gid : request.heroes) {
            for (HeroInfo hero : heroes) {
                check = false;
                if (hero.getGid() == gid) {
                    check = true;
                    break;
                }
            }
            if (!check) {
                errorGid = gid;
                break;
            }
        }
        Assertion.isTrue(check, RPCErrorType.ErrorDataError, "user %d use hero %d error", user.getId(), errorGid);
        UserUnrivaledHero uh = UserNewMiniGameService.instance.findUserUnrivaledHero(user.getId());
        if (uh == null) {
            uh = new UserUnrivaledHero();
            uh.setUserId(user.getId());
            uh.setHeroGids(request.heroes);
            UserNewMiniGameService.instance.create(uh);
        } else {
            uh.setHeroGids(request.heroes);
            UserNewMiniGameService.instance.update(uh);
        }
        CommonResponse.getUpdate(user.getId()).unrivaledHeroes = new ArrayList<>(uh.getHeroGids());
    }

    @RPCMethodAnnotation
    public RPCQueryUnrivaledChallenge.Response queryUnrivaledChallenge(RequestContext requestContext, RPCQueryUnrivaledChallenge.Request request) {
        UserInfo user = requestContext.getUser();
        UserUnrivaledChallenge game = UserNewMiniGameService.instance.getOrCreateUnrivaledChallenge(user.getId());
        RPCQueryUnrivaledChallenge.Response response = new RPCQueryUnrivaledChallenge.Response();
        response.finished = game.getFinishedTask();
        response.passed = game.getPassedTask();
        response.rewarded = game.getRewardedTask();
        response.groupRewarded = game.getGroupRewarded();
        return response;
    }


    @RPCMethodAnnotation
    public RPCStartUnrivaledChallenge.Response startUnrivaledChallenge(RequestContext requestContext, RPCStartUnrivaledChallenge.Request request) {
        UserInfo user = requestContext.getUser();
        int task = request.task;
        UnrivaledGameChallengeConf conf = ConfigManager.getInstance().getUnrivaledGameChallengeConfMap().get(task);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d UnrivaledGameChallengeConf is null, levelId %d", user.getId(), task);
        List<Object> logs = Lists.newArrayList();
        UserNewMiniGameService.instance.checkChallenge(user.getId(), task, logs);
        UserNewMiniGameService.instance.logStartChallenge(user.getId(), conf.getChapterId(), conf.getSectionId(), logs);
        UserUnrivaledChallenge challenge = UserNewMiniGameService.instance.getOrCreateUnrivaledChallenge(user.getId());
        if (!challenge.getFinishedTask().contains(task)) {
            challenge.getFinishedTask().add(task);
            UserNewMiniGameService.instance.update(challenge);
        }
        RPCStartUnrivaledChallenge.Response response = new RPCStartUnrivaledChallenge.Response();
        response.finished = challenge.getFinishedTask();
        response.passed = challenge.getPassedTask();
        response.rewarded = challenge.getRewardedTask();
        response.openUnrivaledEvent = UserNewMiniGameService.instance.computeNextUnrivaledEmergencyEventId(user.getId()) > 0;
        if (response.openUnrivaledEvent) {
            UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
            response.eventStatus = UserNewMiniGameService.instance.getUserUnrivaledEmergencyEventStatus(event);
            response.showUnrivaledEventTip = UserNewMiniGameService.instance.canRewardUnrivaledEvent(user.getId());
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCPassUnrivaledChallenge.Response passUnrivaledChallenge(RequestContext requestContext, RPCPassUnrivaledChallenge.Request request) {
        UserInfo user = requestContext.getUser();
        int task = request.task;
        UnrivaledGameChallengeConf conf = ConfigManager.getInstance().getUnrivaledGameChallengeConfMap().get(task);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d UnrivaledGameChallengeConf is null, levelId %d", user.getId(), task);
        UserUnrivaledChallenge challenge = UserNewMiniGameService.instance.getOrCreateUnrivaledChallenge(user.getId());
        List<Integer> finishedTask = challenge.getFinishedTask();
        Assertion.isTrue(finishedTask.contains(task), RPCErrorType.ErrorDataError, "user not finish task, can not pass. userId" + user.getId());
        challenge.passLevel(task);
        UserNewMiniGameService.instance.update(challenge);
        List<Object> logs = Lists.newArrayList();
        UserNewMiniGameService.instance.checkChallenge(challenge, conf, logs);
        UserNewMiniGameService.instance.logPassChallenge(user.getId(), conf.getChapterId(), conf.getSectionId(), logs);
        RPCPassUnrivaledChallenge.Response response = new RPCPassUnrivaledChallenge.Response();
        response.finished = challenge.getFinishedTask();
        response.passed = challenge.getPassedTask();
        response.rewarded = challenge.getRewardedTask();
        CommonResponse.getUpdate(user.getId()).unrivaledGameFinish = UserNewMiniGameService.instance.isGameFinished(user.getId());
        CommonResponse.getUpdate(user.getId()).newMiniGameMaxTask =
                Integer.valueOf(com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.computeNewMiniGameMaxTask(user.getId()));
        com.camelgames.doomsdayserver.gameplay13885.TimeLimitTaskService.instance.onMiniGameLevelPassed(user);
        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardUnrivaledChallenge.Response rewardUnrivaledChallenge(RequestContext requestContext, RPCRewardUnrivaledChallenge.Request request) {
        UserInfo user = requestContext.getUser();
        UserUnrivaledChallenge challenge = UserNewMiniGameService.instance.getOrCreateUnrivaledChallenge(user.getId());
        List<Integer> rewarded = challenge.getRewardedTask();
        List<Integer> passed = challenge.getPassedTask();
        if (!rewarded.contains(request.task) && passed.contains(request.task)) {
            UnrivaledGameChallengeConf conf = ConfigManager.getInstance().getUnrivaledGameChallengeConfMap().get(request.task);
            if (conf != null) {
                RewardService.getInstance().giveRewards(user, conf.getRewards());
                challenge.rewardLevel(request.task);
                UserNewMiniGameService.instance.update(challenge);
            } else {
                LoggerService.error("no UnrivaledGameChallengeConf. levelId:" + request.task);
            }
        } else {
            LoggerService.error("UnrivaledGameChallengeConf reward error! duplicate reward or not pass.");
        }
        RPCRewardUnrivaledChallenge.Response response = new RPCRewardUnrivaledChallenge.Response();
        response.finished = challenge.getFinishedTask();
        response.passed = challenge.getPassedTask();
        response.rewarded = challenge.getRewardedTask();
        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardUnrivaledChallengeGroup.Response rewardUnrivaledChallengeGroup(RequestContext requestContext, RPCRewardUnrivaledChallengeGroup.Request request) {
        UserInfo user = requestContext.getUser();
        UserUnrivaledChallenge challenge = UserNewMiniGameService.instance.getOrCreateUnrivaledChallenge(user.getId());
        List<Integer> groupRewarded = challenge.getGroupRewarded();
        List<Integer> passed = challenge.getPassedTask();
        Assertion.isFalse(groupRewarded.contains(request.task), RPCErrorType.ErrorDataError, "user %d level %d is rewarded", user.getId(), request.task);
        List<UnrivaledGameChallengeConf> confs = ConfigManager.getInstance().getUnrivaledGameChallengeConfs(request.task);
        Assertion.isTrue(confs != null && confs.size() > 0, RPCErrorType.ErrorDataError, "chapter %d error", request.task);
        for (UnrivaledGameChallengeConf conf : confs) {
            Assertion.isTrue(passed.contains(conf.getLevelId()), RPCErrorType.ErrorDataError, "user %d chapter %d section %d not passed", user.getId(), conf.getChapterId(),
                    conf.getSectionId());
        }
        UnrivaledGameChallengeGroupConf groupConf = ConfigManager.getInstance().getUnrivaledGameChallengeGroupConfMap().get(request.task);
        Assertion.notNull(groupConf, RPCErrorType.ErrorDataError, "chapter %d error", request.task);
        RewardService.getInstance().giveRewards(user, groupConf.getRewards());
        groupRewarded.add(request.task);
        UserNewMiniGameService.instance.update(challenge);
        RPCRewardUnrivaledChallengeGroup.Response response = new RPCRewardUnrivaledChallengeGroup.Response();
        response.groupRewarded = groupRewarded;
        return response;
    }

    @RPCMethodAnnotation
    public void unrivaledGameOperate(RequestContext context, RPCUnrivaledGameOperate.Request request) {
        UserInfo user = context.getUser();
        if (ValveManager.instance.getOpenUnrivaledCheck() > 0) {
            UserNewMiniGameService.instance.unrivaledGameOperate(user, request.operate, request.extData, request.signature);
        }
    }

    @RPCMethodAnnotation
    public RPCRefreshUnrivaledEmergencyEvent.Response refreshUnrivaledEmergencyEvent(RequestContext context, RPCRefreshUnrivaledEmergencyEvent.Request request) {
        UserInfo user = context.getUser();
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.getAndRefreshUserUnrivaledEmergencyEvent(user.getId());
        List<NewMiniGameConf> confs = ConfigManager.getInstance().getNewMiniGameEmergencyEvent();
        Assertion.isTrue(confs.size() > event.getEventStatus().size(), RPCErrorType.ErrorDataError, "all event has been finished.");
        Assertion.isTrue(!Time.isSameDay(event.getLastRefreshTime(), Time.nowLong()), RPCErrorType.ErrorDataError, "user %d has current event, can not refresh.", user.getId());
        int nextEventId = UserNewMiniGameService.instance.computeNextUnrivaledEmergencyEventId(user.getId());
        Assertion.isTrue(nextEventId > 0, RPCErrorType.ErrorDataError, "user %d can not refresh unrivaled emergency event", user.getId());
        long now = Time.nowLong();
        event.setCurrentEventId(nextEventId);
        event.setLastRefreshTime(now);
        UserNewMiniGameService.instance.update(event);
        RPCRefreshUnrivaledEmergencyEvent.Response response = new RPCRefreshUnrivaledEmergencyEvent.Response();
        response.eventStatus = UnrivaledEmergencyEventStatus.Activate.id();
        response.currentEventId = nextEventId;
        response.nextRefreshTime = Time.startOfDay(now + Time.Day);
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryUnrivaledEmergencyEvent.Response queryUnrivaledEmergencyEvent(RequestContext context, RPCQueryUnrivaledEmergencyEvent.Request request) {
        UserInfo user = context.getUser();
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.getAndRefreshUserUnrivaledEmergencyEvent(user.getId());
        RPCQueryUnrivaledEmergencyEvent.Response response = new RPCQueryUnrivaledEmergencyEvent.Response();
        response.eventStatus = UserNewMiniGameService.instance.getUserUnrivaledEmergencyEventStatus(event);
        response.leftCount = event.getLeftCount();
        response.totalCount = UserNewMiniGameService.instance.computeUserTotalCount(user.getId());
        response.allEvents = UserNewMiniGameService.instance.getUserViewUnrivaledEmergencyEvent(event);
        response.allRewards = UserNewMiniGameService.instance.getUserViewUnrivaledEmergencyReward(event);
        if (response.eventStatus == UnrivaledEmergencyEventStatus.WaitingNext.id() ||
                response.eventStatus == UnrivaledEmergencyEventStatus.Activate.id() ||
                response.eventStatus == UnrivaledEmergencyEventStatus.Completed.id()) {
            response.nextRefreshTime = Time.startOfDay(Time.nowLong() + Time.Day);
        }
        if (response.eventStatus == UnrivaledEmergencyEventStatus.Activate.id() || response.eventStatus == UnrivaledEmergencyEventStatus.Completed.id()) {
            response.currentEventId = event.getCurrentEventId();
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCStartUnrivaledEmergencyEvent.Response startUnrivaledEmergencyEvent(RequestContext context, RPCStartUnrivaledEmergencyEvent.Request request) {
        UserInfo user = context.getUser();
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.getAndRefreshUserUnrivaledEmergencyEvent(user.getId());
        Assertion.isTrue(event.getCurrentEventId() != 0 && event.getLeftCount() > 0, RPCErrorType.ErrorDataError, "user %d has no current event, can not finish.", user.getId());
        Assertion.isTrue(Time.isSameDay(event.getLastRefreshTime(), Time.nowLong()),RPCErrorType.ErrorDataError, "user %d need refresh emergency event", user.getId());
        event.setRunning(true);
        event.setLeftCount(event.getLeftCount() - 1);
        UserNewMiniGameService.instance.update(event);
        return new RPCStartUnrivaledEmergencyEvent.Response();
    }

    @RPCMethodAnnotation
    public RPCFinishUnrivaledEmergencyEvent.Response finishUnrivaledEmergencyEvent(RequestContext context, RPCFinishUnrivaledEmergencyEvent.Request request) {
        UserInfo user = context.getUser();
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.getAndRefreshUserUnrivaledEmergencyEvent(user.getId());
        Assertion.isTrue(event.getCurrentEventId() != 0 && event.isRunning(), RPCErrorType.ErrorDataError, "user %d has no current event, can not finish.", user.getId());
        event.finishCurrentEvent();
        event.setRunning(false);
        UserNewMiniGameService.instance.update(event);
        RPCFinishUnrivaledEmergencyEvent.Response response = new RPCFinishUnrivaledEmergencyEvent.Response();
        response.eventStatus = UserNewMiniGameService.instance.getUserUnrivaledEmergencyEventStatus(event);
        response.leftCount = event.getLeftCount();
        response.allEvents = UserNewMiniGameService.instance.getUserViewUnrivaledEmergencyEvent(event);
        response.allRewards = UserNewMiniGameService.instance.getUserViewUnrivaledEmergencyReward(event);
        if (response.eventStatus == UnrivaledEmergencyEventStatus.WaitingNext.id() || response.eventStatus == UnrivaledEmergencyEventStatus.Activate.id()) {
            response.nextRefreshTime = Time.startOfDay(Time.nowLong() + Time.Day);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardUnrivaledEmergencyEvent.Response rewardUnrivaledEmergencyEvent(RequestContext context, RPCRewardUnrivaledEmergencyEvent.Request request) {
        UserInfo user = context.getUser();
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.getAndRefreshUserUnrivaledEmergencyEvent(user.getId());
        List<Reward> rewards = Lists.newArrayList();
        if (request.type == 1) {
            Assertion.isTrue(event.getEventStatus().getOrDefault(request.param, UnrivaledEmergencyRewardStatus.CanNotReward.id()) == UnrivaledEmergencyRewardStatus.CanReward.id(),
                    RPCErrorType.ErrorDataError, "not finish this level");
            Optional<NewMiniGameConf> conf = ConfigManager.getInstance().getNewMiniGameEmergencyEvent().stream().filter(e -> e.getLevelId() == request.param).findFirst();
            Assertion.isTrue(conf.isPresent(), RPCErrorType.ErrorDataError, "not this conf. id: %d", request.param);
            event.rewardCurrentEvent(request.param);
            rewards.addAll(conf.get().getRewardList());
        } else if (request.type == 2) {
            Assertion.isTrue(!event.getEventAccumulateRewardStatus().contains(request.param), RPCErrorType.ErrorDataError, "this event has rewarded. id: %d", request.param);
            UnrivaledEmergencyEventAccumulateConf conf = ConfigManager.getInstance().getUnrivaledEmergencyEventAccumulateConfMap().get(request.param);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "not this conf. id: %d", request.param);
            event.rewardAccumulateEvent(request.param);
            rewards.addAll(conf.getRewards());
        }
        RewardService.getInstance().giveRewards(user, rewards);
        UserNewMiniGameService.instance.update(event);
        RPCRewardUnrivaledEmergencyEvent.Response response = new RPCRewardUnrivaledEmergencyEvent.Response();
        response.showRewards = rewards;
        response.eventStatus = UserNewMiniGameService.instance.getUserUnrivaledEmergencyEventStatus(event);
        response.allEvents = UserNewMiniGameService.instance.getUserViewUnrivaledEmergencyEvent(event);
        response.allRewards = UserNewMiniGameService.instance.getUserViewUnrivaledEmergencyReward(event);
        if (response.eventStatus == UnrivaledEmergencyEventStatus.WaitingNext.id() ||
                response.eventStatus == UnrivaledEmergencyEventStatus.Activate.id() ||
                response.eventStatus == UnrivaledEmergencyEventStatus.Completed.id()) {
            response.nextRefreshTime = Time.startOfDay(Time.nowLong() + Time.Day);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardAccumulateUnrivaledMonthlyActivity.Response rewardAccumulateUnrivaledMonthlyActivity(RequestContext context, RPCRewardAccumulateUnrivaledMonthlyActivity.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid unrivaled monthly activity");
        UserUnrivaledMonthlyActivity userActivity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
        Assertion.notNull(userActivity, RPCErrorType.ErrorDataError, "user has no activity data. userId %d, activityId %d", user.getId(), conf.getId());
        RPCRewardAccumulateUnrivaledMonthlyActivity.Response response = new RPCRewardAccumulateUnrivaledMonthlyActivity.Response();
        if (request.rewardCount != null) {
            Assertion.isTrue(userActivity.getAccumulateScore() >= request.rewardCount, RPCErrorType.ErrorDataError, "reward accumulate monthly activity %d not reach score", conf.getId());
            List<Reward> rewards = conf.getPayRewardMap().get(request.rewardCount);
            if (rewards != null) {
                Assertion.isTrue(!userActivity.isAccumulateRewarded(request.rewardCount), RPCErrorType.ErrorDataError, "duplicate reward accumulate monthly activity %d.", conf.getId());
                RewardService.getInstance().giveRewards(user, rewards);
                userActivity.rewardAccumulate(request.rewardCount);
                UnrivaledMonthlyActivityService.instance.update(userActivity);
                response.showReward = rewards;
            }
        }
        int firstLevel = UnrivaledMonthlyActivityService.instance.getFirstUnrewardLevel(userActivity.getAccumulateRewardLevel(), conf.getPayRewardMap().keySet());
        if (firstLevel > 0) {
            response.totalAccumulateScore = firstLevel;
        } else {
            response.totalAccumulateScore = conf.getMaxPayRewardScore();
        }
        response.accumulateScore = userActivity.getAccumulateScore();
        response.viewAccumulate = UnrivaledMonthlyActivityService.instance.createViewAccumulate(userActivity.getAccumulateScore(), userActivity.getAccumulateRewardLevel(), conf.getPayRewardMap());
        response.tips = UnrivaledMonthlyActivityService.instance.getTips(user.getId(), conf);
        response.grandPrix = conf.getGrandPrix();
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryUnrivaledMonthlyActivity.Response queryUnrivaledMonthlyActivity(RequestContext context, RPCQueryUnrivaledMonthlyActivity.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurViewAct();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid unrivaled monthly activity");
        UserUnrivaledMonthlyActivity userActivity = UnrivaledMonthlyActivityService.instance.queryOrCreateUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
        UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryOrCreateUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
        RPCQueryUnrivaledMonthlyActivity.Response response = new RPCQueryUnrivaledMonthlyActivity.Response();
        response.shows = UnrivaledMonthlyDBToolManager.instance.getUnrivaledMonthlyTop3(conf.getId());
        response.myScore = userActivity.getRankScore();
        List<ViewUnrivaledMonthlyActivityRank> rankList = UnrivaledMonthlyDBToolManager.instance.getUnrivaledMonthlyActivityRanks(conf.getId());
        ViewUserSimple view = UnrivaledMonthlyActivityService.instance.getUserUnrivaledMonthlyRankBoard(rankList, user.getId(), conf.getId());
        response.myRank = view.commonRankIndex;
        response.enhanceLevel = userCrew.getEnhanceLevel();
        response.isHeroUnlock = userCrew.isHero2Unlock();
        response.count = UnrivaledMonthlyActivityService.instance.createViewCount(userActivity, conf);
        response.crew = UnrivaledMonthlyActivityService.instance.createViewCrew(userCrew);
        response.useHeroGids = conf.getHeros().stream().sorted().collect(Collectors.toList());
        response.tips = UnrivaledMonthlyActivityService.instance.getTips(user.getId(), conf);

        int firstLevel = UnrivaledMonthlyActivityService.instance.getFirstUnrewardLevel(userActivity.getAccumulateRewardLevel(), conf.getPayRewardMap().keySet());
        if (firstLevel > 0) {
            response.totalAccumulateScore = firstLevel;
        } else {
            response.totalAccumulateScore = userActivity.getAccumulateScore();
        }
        response.currentAccumulateScore = userActivity.getAccumulateScore();
        if (userActivity.getAccumulateScore() < conf.getMaxPayRewardScore()) {
            response.isRewardComplete = false;
        } else {
            response.isRewardComplete = response.tips.get(0) == 0;
        }
        response.support3Price = conf.getSupport3Price();
        response.rankMinScore = conf.getRankMinScore();
        response.closeEnterTime = conf.getCloseEnterTime();
        response.jump = conf.getJump();
        response.showHeros = conf.getShowHero();
        response.tutorial = AccountExtService.instance.getUnrivaledMonthlyGuide(user.getId());
        UnrivaledMonthlyActivityService.instance.updateItem(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCMarshalUnrivaledMonthlyActivity.Response marshalUnrivaledMonthlyActivity(RequestContext context, RPCMarshalUnrivaledMonthlyActivity.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid unrivaled monthly activity");
        UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
        Assertion.notNull(userCrew, RPCErrorType.ErrorDataError, "user has no unrivaled activity crew. userId %d, activityId %d", user.getId(), conf.getId());
        boolean checkParams = UnrivaledMonthlyActivityService.instance.checkParams(conf.getHeros(), userCrew.isHero2Unlock(), request.hero1Gid, request.hero2Gid, request.hero3Gid, request.hero4Gid);
        Assertion.isTrue(checkParams, RPCErrorType.ErrorDataError, "check params error!");
        UnrivaledMonthlyActivityService.instance.marshalUserUnrivaledMonthlyActivityCrew(userCrew, request.hero1Gid, request.hero2Gid, request.hero3Gid, request.hero4Gid);
        UnrivaledMonthlyActivityService.instance.backFromLevel(user.getId(), conf.getId());
        RPCMarshalUnrivaledMonthlyActivity.Response response = new RPCMarshalUnrivaledMonthlyActivity.Response();
        response.viewCrew = UnrivaledMonthlyActivityService.instance.createViewCrew(userCrew);
        return response;
    }

    @RPCMethodAnnotation
    public RPCBuyUnrivaledMonthlyActivity.Response buyUnrivaledMonthlyActivity(RequestContext context, RPCBuyUnrivaledMonthlyActivity.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid unrivaled monthly activity");
        Assertion.isTrue((Time.nowInt() + conf.getCloseEnterTime()) < conf.getBase().getEndTime(), RPCErrorType.ErrorUnrivaledEnd, "start unrivaled monthly activity is about to close.");
        UserUnrivaledMonthlyActivity activity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
        Assertion.notNull(activity, RPCErrorType.ErrorDataError, "user has no activity data. userId %d, activityId %d", user.getId(), conf.getId());
        UserUnrivaledMonthlyActivityCrew crew = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
        Assertion.notNull(crew, RPCErrorType.ErrorDataError, "user has no unrivaled activity crew. userId %d, activityId %d", user.getId(), conf.getId());
        if (request.type == 1) {
            Assertion.isTrue(!crew.isHero2Unlock(), RPCErrorType.ErrorDataError, "user crew unlock duplicate.");
            RewardService.getInstance().pay(user, GlobalType.itemUnrialedMonthlyCoin.id(), conf.getSupport3Price());
            crew.setHero2Unlock(true);
            UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.BuyExtraPosition, -1 * conf.getSupport3Price(), 0,0, 0);
            UnrivaledMonthlyActivityService.instance.update(crew);
        } else if (request.type == 2) {
            Assertion.isTrue(activity.getBuyCount() < conf.getBuyCount(), RPCErrorType.ErrorDataError, "user reach buy limit");
            int costCount = conf.getBuyCountGold().get(activity.getBuyCount() + 1);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), costCount);
            activity.setBuyCount(activity.getBuyCount() + 1);
            UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.BuyBattleCountUseGold, -1 * costCount, 0,0, 0);
            UnrivaledMonthlyActivityService.instance.update(activity);
        } else if (request.type == 3) {
            int gid = request.gid;
            UnrivaledMonthlyItemConf itemConf = ConfigManager.getInstance().getUnrivaledMonthlyItemConf().get(gid);
            Assertion.isTrue(itemConf != null, RPCErrorType.ErrorDataError, "unrivaled monthly error no item cost conf.");
            Assertion.isTrue(itemConf.canBuy(), RPCErrorType.ErrorDataError, "unrivaled monthly error can not buy item");
            if (request.useGold) {
                List<Integer> goldCost = itemConf.getGold();
                Assertion.isTrue(itemConf.canUseGoldBuy(), RPCErrorType.ErrorDataError, "unrivaled monthly error no item cost conf.");
                Assertion.isTrue(activity.canBuyItemGold(itemConf.getId(), goldCost.size()), RPCErrorType.ErrorDataError, "unrivaled monthly error can not buy item");
                int newCount = activity.buyItemGold(itemConf.getId());
                int cost = goldCost.get(newCount - 1);
                if (cost > 0) {
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), cost);
                }
                RewardService.getInstance().giveReward(user, gid, 1);
                UnrivaledMonthlyActivityService.instance.update(activity);
                UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.BuyActivityItemUseGold, itemConf.getId(), -1 * cost,0, 0);
            } else {
                RewardService.getInstance().pay(user, GlobalType.itemUnrialedMonthlyCoin.id(), itemConf.getPrice());
                RewardService.getInstance().giveReward(user, gid, 1);
                UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.BuyActivityItemUseCoin, itemConf.getId(), 1, -1 * itemConf.getPrice(), 0);
            }
        }
        RPCBuyUnrivaledMonthlyActivity.Response response = new RPCBuyUnrivaledMonthlyActivity.Response();
        response.isHeroUnlock = crew.isHero2Unlock();
        response.viewCount = UnrivaledMonthlyActivityService.instance.createViewCount(activity, conf);
        response.tips = UnrivaledMonthlyActivityService.instance.getTips(user.getId(), conf);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCEnhanceUnrivaledMonthlyActivity.Response enhanceUnrivaledMonthlyActivity(RequestContext context, RPCEnhanceUnrivaledMonthlyActivity.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid unrivaled monthly activity");
        Assertion.isTrue((Time.nowInt() + conf.getCloseEnterTime()) < conf.getBase().getEndTime(), RPCErrorType.ErrorUnrivaledEnd, "start unrivaled monthly activity is about to close.");
        Assertion.notNull(request.enhance, RPCErrorType.ErrorDataError, "enhance unrivaled monthly activity error. no enhance data!");
        RPCEnhanceUnrivaledMonthlyActivity.Response response = new RPCEnhanceUnrivaledMonthlyActivity.Response();
        UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
        Assertion.notNull(userCrew, RPCErrorType.ErrorDataError, "user has no unrivaled activity crew. userId %d, activityId %d", user.getId(), conf.getId());
        if (request.enhance) {
            Map<Integer, UnrivaledMonthlyEnhanceLevelConf> confMap = ConfigManager.getInstance().getUnrivaledMonthlyEnhanceLevelConfMap();
            if (request.useAll != null && request.useAll) {
                ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), GlobalType.itemUnrialedMonthlyCoin.id(), 0);
                Assertion.notNull(itemInfo, RPCErrorType.ErrorDataError, "user has no unrivaled monthly coin.");
                int itemCount = itemInfo.getCount();
                int currentLevel = userCrew.getEnhanceLevel();
                while (true) {
                    UnrivaledMonthlyEnhanceLevelConf levelConf = confMap.get(currentLevel + 1);
                    if (levelConf == null) {
                        break;
                    }
                    if (itemCount >= levelConf.getCost()) {
                        currentLevel += 1;
                        itemCount -= levelConf.getCost();
                    } else {
                        break;
                    }
                }
                if (currentLevel > userCrew.getEnhanceLevel()) {
                    int beforeLevel = userCrew.getEnhanceLevel();
                    int cost = itemInfo.getCount() - itemCount;
                    RewardService.getInstance().pay(user, GlobalType.itemUnrialedMonthlyCoin.id(), cost);
                    userCrew.setEnhanceLevel(currentLevel);
                    UnrivaledMonthlyActivityService.instance.update(userCrew);
                    UnrivaledMonthlyActivityService.instance.backFromLevel(user.getId(), conf.getId());
                    UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.EnhanceUseCoin, -1 * cost, beforeLevel, currentLevel, 0);
                }
            } else {
                int nextLevel = userCrew.getEnhanceLevel() + 1;
                UnrivaledMonthlyEnhanceLevelConf levelConf = ConfigManager.getInstance().getUnrivaledMonthlyEnhanceLevelConfMap().get(nextLevel);
                Assertion.notNull(levelConf, RPCErrorType.ErrorDataError, "enhance unrivaled monthly invalid next level");
                RewardService.getInstance().pay(user, GlobalType.itemUnrialedMonthlyCoin.id(), levelConf.getCost());
                userCrew.setEnhanceLevel(nextLevel);
                UnrivaledMonthlyActivityService.instance.update(userCrew);
                UnrivaledMonthlyActivityService.instance.backFromLevel(user.getId(), conf.getId());
                UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.EnhanceUseCoin, -1 * levelConf.getCost(), nextLevel - 1, nextLevel, 0);
            }
        }
        response.currentLevel = userCrew.getEnhanceLevel();
        response.tips = UnrivaledMonthlyActivityService.instance.getTips(user.getId(), conf);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCStartUnrivaledMonthlyActivity.Response startUnrivaledMonthlyActivity(RequestContext context, RPCStartUnrivaledMonthlyActivity.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid unrivaled monthly activity");
        Assertion.isTrue((Time.nowInt() + conf.getCloseEnterTime()) < conf.getBase().getEndTime(), RPCErrorType.ErrorUnrivaledEnd, "start unrivaled monthly activity is about to close.");
        UserUnrivaledMonthlyActivity activity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
        Assertion.notNull(activity, RPCErrorType.ErrorDataError, "user has no activity data. userId %d, activityId %d", user.getId(), conf.getId());
        String key = UUID.randomUUID().toString().replaceAll("-", "");
        Set<Integer> totalItem = ConfigManager.getInstance().getUnrivaledMonthlyItemConf().keySet();
        boolean checkItem = UnrivaledMonthlyActivityService.instance.checkItems(request.useItem, totalItem);
        boolean checkItemCost = UnrivaledMonthlyActivityService.instance.checkItemCost(user.getId(), request.useItem);
        Assertion.isTrue(checkItem, RPCErrorType.ErrorDataError, "start unrivaled monthly activity item error.");
        Assertion.isTrue(checkItemCost, RPCErrorType.ErrorDataError, "start unrivaled monthly activity item not enough.");
        ViewUnrivaledMonthlyActivityCount viewCount = UnrivaledMonthlyActivityService.instance.createViewCount(activity, conf);
        Assertion.isTrue(viewCount.leftCount > 0, RPCErrorType.ErrorDataError, "have no left count.");
        UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
        Assertion.notNull(userCrew, RPCErrorType.ErrorDataError, "user has no unrivaled activity crew. userId %d, activityId %d", user.getId(), conf.getId());
        boolean checkLevel = UnrivaledMonthlyActivityService.instance.checkLevel(user.getId(), request.levelId, userCrew.getEnhanceLevel());
        Assertion.isTrue(checkLevel, RPCErrorType.ErrorDataError, "level is not monthly activity level. levelId:%d", request.levelId);
        Assertion.isTrue(UnrivaledMonthlyActivityService.instance.checkCrew(userCrew), RPCErrorType.ErrorDataError, "invalid crew info");
        activity.initLevel(request.levelId, request.useItem);
        activity.setMyKey(key);
        UnrivaledMonthlyActivityService.instance.update(activity);
        RPCStartUnrivaledMonthlyActivity.Response response = new RPCStartUnrivaledMonthlyActivity.Response();
        response.key = key;
        ViewUnrivaledMonthlyStage viewStage = new ViewUnrivaledMonthlyStage();
        viewStage.levelId = activity.getLevelId();
        viewStage.initItem = activity.getInitItem();
        viewStage.crew = UnrivaledMonthlyActivityService.instance.createViewCrew(userCrew);
        viewStage.enhanceLevel = userCrew.getEnhanceLevel();
        viewStage.pickRange = conf.getPickRange();
        viewStage.moveSpeed = conf.getMoveSpeed();
        viewStage.historyMaxScore = activity.getRankScore();
        response.stageData = viewStage;
        return response;
    }

    @RPCMethodAnnotation
    public RPCEndUnrivaledMonthlyActivity.Response endUnrivaledMonthlyActivity(RequestContext context, RPCEndUnrivaledMonthlyActivity.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorUnrivaledMonthlyEnd, "no valid unrivaled monthly activity");
        UserUnrivaledMonthlyActivity activity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
        Assertion.notNull(activity, RPCErrorType.ErrorUnrivaledMonthlyEnd, "user has no activity data. userId %d, activityId %d", user.getId(), conf.getId());
        Assertion.isTrue(activity.isInLevel(), RPCErrorType.ErrorTDDataError, "user not in level!");
        Assertion.isTrue(request.key.equals(activity.getMyKey()), RPCErrorType.ErrorTDDataError, "unrivaled monthly activity key error! key:%s, server key:%s", request.key, activity.getMyKey());
        String signature = Hashing.sha256().hashString(request.data, StandardCharsets.UTF_8).toString();
        Assertion.isTrue(signature.equals(request.signature), RPCErrorType.ErrorTDDataError, "unrivaled monthly activity check error! data:%s, signature:%s, server signature:%s", request.data, request.signature, signature);
        UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
        Assertion.notNull(userCrew, RPCErrorType.ErrorDataError, "user has no unrivaled activity crew. userId %d, activityId %d", user.getId(), conf.getId());
        ViewUnrivaledMonthlyData viewData = UnrivaledMonthlyActivityService.instance.fromString(request.data);
        Assertion.isTrue(viewData.crewScore >= 0, RPCErrorType.ErrorDataError, "unrivaled monthly score less than zero");
        if (SystemConfigService.instance.isUnrivaledMonthlyCheatCheck()) {
            int maxScore = conf.getLevelScoreLimit().get(userCrew.getEnhanceLevel());
            if (viewData.crewScore > maxScore) {
                ScheduleEventManager.instance.submitOnCommit(new RecordUnrivaledScoreEvent(0, user.getId(), conf.getId(), viewData.crewScore, maxScore, userCrew.getEnhanceLevel()));
            }
            Assertion.isTrue(viewData.crewScore <= maxScore, "reach score limit.userScore:%d, enhanceLevel:%d", viewData.crewScore, userCrew.getEnhanceLevel());
            LoggerService.debug("check unrivaled Monthly score success. userId:{}, real score:{}, max score: {}", user.getId(), viewData.crewScore, maxScore);
        }
        List<Reward> cost = Lists.newArrayList();
        for (Integer gid : viewData.useItem) {
            cost.add(new Reward(gid, 1));
        }
        if (!activity.getInitItem().isEmpty()) {
            RewardService.getInstance().pay(user, cost);
            if (!cost.isEmpty()) {
                UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.UseItem,
                    cost.size() > 0 ? cost.get(0).getId() : 0, cost.size() > 1 ? cost.get(1).getId() : 0 , cost.size() > 2 ? cost.get(2).getId() : 0, 0);
            }
        }
        if (viewData.crewScore >= activity.getRankScore()) {
            RPCUpdateUnrivaledMonthlyCrossData.Request crossRequest = new RPCUpdateUnrivaledMonthlyCrossData.Request();
            ViewUnrivaledMonthlyActivityRank viewRank = new ViewUnrivaledMonthlyActivityRank();
            viewRank.user = ViewService.instance.createSimplestUserInfoViewForMail(user.getId());
            viewRank.user.commnRankScore = (long)viewData.crewScore;
            viewRank.crew = UnrivaledMonthlyActivityService.instance.createViewCrew(userCrew);
            crossRequest.view = viewRank;
            crossRequest.activityId = conf.getId();
            crossRequest.groupId = conf.getGroupId();
            GroupPurchasingRouter.routeToMinSvr(user.getId(), crossRequest, null);
            activity.setRankScore(viewData.crewScore);
        }
        activity.setLastScore(viewData.crewScore);
        activity.finishLevel();
        UnrivaledMonthlyActivityService.instance.update(activity);
        UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.Battle, userCrew.getHero1Gid(), userCrew.getHero2Gid() ,userCrew.getHero3Gid(), userCrew.getHero4Gid());
        return new RPCEndUnrivaledMonthlyActivity.Response();
    }

    private ViewUserSimple buildFallbackUnrivaledUser(long uid, String name, int rankIdx, long score) {
        ViewUserSimple v = null;
        try {
            if (ViewService.instance != null && uid > 0L && uid < 9500000L) {
                v = ViewService.instance.createSimplestUserInfoView(uid);
            }
        } catch (Exception ignored) {
            v = null;
        }
        if (v == null) {
            v = new ViewUserSimple();
            v.id = Long.valueOf(uid);
            v.name = (name != null && !name.isEmpty()) ? name : ("Commander#" + uid);
            v.serverId = Integer.valueOf(ConstantConfig.server_id);
            v.allianceId = Long.valueOf(0L);
            v.allianceShortName = "AOZ";
            v.allianceFullName = "Vanguard";
            v.x = Integer.valueOf(0);
            v.y = Integer.valueOf(0);
        }
        if (v.serverId == null || v.serverId.intValue() <= 0) {
            v.serverId = Integer.valueOf(ConstantConfig.server_id);
        }
        v.commonRankIndex = Integer.valueOf(rankIdx);
        v.commnRankScore = Long.valueOf(score);
        v.rankScore = Integer.valueOf((int) Math.min(Integer.MAX_VALUE, score));
        return v;
    }

    private ViewUnrivaledMonthlyActivityCrew buildFallbackUnrivaledCrew() {
        ViewUnrivaledMonthlyActivityCrew crew = new ViewUnrivaledMonthlyActivityCrew();
        crew.hero2Unlock = Boolean.TRUE;
        crew.hero1Gid = 218103810;
        crew.hero1SkinGid = 0;
        crew.hero2Gid = 218103819;
        crew.hero2SkinGid = 0;
        crew.hero3Gid = 218103811;
        crew.hero3SkinGid = 0;
        crew.hero4Gid = 218103821;
        crew.hero4SkinGid = 0;
        return crew;
    }

    @RPCMethodAnnotation
    public RPCUnrivaledMonthlyCrossRankBoard.Response unrivaledMonthlyRankBoard(RequestContext context, RPCUnrivaledMonthlyCrossRankBoard.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurViewAct();
        RPCUnrivaledMonthlyCrossRankBoard.Response response = new RPCUnrivaledMonthlyCrossRankBoard.Response();
        if (conf == null) {
            long[] simUids = new long[] { 9601001L, 9601002L, 9601003L, 9601004L, 9601005L };
            String[] simNames = new String[] { "Vanguard_Alpha", "Iron_Reaper", "Solar_Pulse", "Apex_Sniper", "Crimson_Wolf" };
            long[] simScores = new long[] { 18500L, 15200L, 12800L, 9600L, 6400L };
            List<ViewUnrivaledMonthlyActivityRank> rankList = Lists.newArrayList();
            for (int i = 0; i < simUids.length; i++) {
                ViewUnrivaledMonthlyActivityRank row = new ViewUnrivaledMonthlyActivityRank();
                row.user = buildFallbackUnrivaledUser(simUids[i], simNames[i], i + 1, simScores[i]);
                row.crew = buildFallbackUnrivaledCrew();
                rankList.add(row);
            }
            ViewUserSimple selfView = buildFallbackUnrivaledUser(user.getId(), user.getName(), simUids.length + 1, 3200L);
            ViewUnrivaledMonthlyActivityRank selfRow = new ViewUnrivaledMonthlyActivityRank();
            selfRow.user = selfView;
            selfRow.crew = buildFallbackUnrivaledCrew();
            rankList.add(selfRow);
            response.rank = rankList;
            response.userRank = selfView;

            int[][] tiers = new int[][] {
                { 1, 1, 1000, 10, 5 },
                { 2, 3, 600, 6, 3 },
                { 4, 10, 350, 4, 2 },
                { 11, 50, 150, 2, 1 }
            };
            List<ViewUnrivaledMonthlyActivityRankReward> rewards = Lists.newArrayList();
            for (int[] t : tiers) {
                ViewUnrivaledMonthlyActivityRankReward rr = new ViewUnrivaledMonthlyActivityRankReward();
                rr.beginIndex = t[0];
                rr.endIndex = t[1];
                rr.rewards = Lists.newArrayList(
                        new Reward(GlobalType.freeMojo.id(), 0, t[2]),
                        new Reward(67240179, 0, t[3]),
                        new Reward(67240142, 1, t[4]));
                rewards.add(rr);
            }
            response.reward = rewards;
            return response;
        }
        List<ViewUnrivaledMonthlyActivityRank> ranks = UnrivaledMonthlyDBToolManager.instance.getUnrivaledMonthlyActivityRanks(conf.getId());
        response.rank = ranks.subList(0, Math.min(ranks.size(), 100));
        response.userRank = UnrivaledMonthlyActivityService.instance.getUserUnrivaledMonthlyRankBoard(ranks, user.getId(), conf.getId());
        response.reward = conf.toViewRankReward();
        return response;
    }

    @RPCMethodAnnotation
    public void shareUnrivaledMonthlyActivity(RequestContext context, RPCShareUnrivaledMonthlyActivity.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid unrivaled monthly activity");
        Assertion.notNull(request.shareToWorld, RPCErrorType.ErrorDataError, "share unrivaled monthly activity data error.");
        UserUnrivaledMonthlyActivity userActivity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
        Assertion.notNull(userActivity, RPCErrorType.ErrorDataError, "user has no activity data");
        Assertion.isTrue(userActivity.getLastScore() > 0, RPCErrorType.ErrorDataError, "score should larger than zero.");
        if (request.shareToWorld) {
            UnrivaledMonthlyActivityService.instance.shareToWorld(user, userActivity.getLastScore());
        } else {
            UnrivaledMonthlyActivityService.instance.shareToAlliance(user, userActivity.getLastScore());
        }
    }

    @RPCMethodAnnotation
    public void finishUnrivaledMonthlyTutorial(RequestContext context, RPCFinishUnrivaledMonthlyTutorial.Request request) {
        UserInfo user = context.getUser();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf != null) {
            UnrivaledMonthlyActivityService.instance.finishTutorial(user);
        }
    }

}