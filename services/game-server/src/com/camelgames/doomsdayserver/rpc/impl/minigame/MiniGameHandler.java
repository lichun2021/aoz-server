package com.camelgames.doomsdayserver.rpc.impl.minigame;

import java.util.UUID;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.minigame.UserMiniGame;
import com.camelgames.doomsdayserver.bean.oplog.minigame.OperateMiniGameLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameChapterRewardConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame.RPCFightMiniGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame.RPCMiniGameConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame.RPCQueryMiniGamePanel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame.RPCRewardMiniGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame.RPCStartMiniGameFight;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.minigame.UserMiniGameService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

@RPCAnnotation
public class MiniGameHandler {

    @RPCMethodAnnotation
    public RPCMiniGameConfig.Response miniGameConf(RequestContext context, RPCMiniGameConfig.Request request) {

        RPCMiniGameConfig.Response response = new RPCMiniGameConfig.Response();
        MiniGameConf miniGameConf = ConfigManager.getInstance().getMiniGameConf();
        if (!request.md5.equals(miniGameConf.getMd5())) {
            response.miniGameConf = miniGameConf;
            response.md5 = miniGameConf.getMd5();
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryMiniGamePanel.Response queryMiniGamePanel(RequestContext context, RPCQueryMiniGamePanel.Request request) {
        UserInfo user = context.getUser();

        UserMiniGame mg = UserMiniGameService.instance.getUserMineGame(user.getId());
        RPCQueryMiniGamePanel.Response response = new RPCQueryMiniGamePanel.Response();

        response.lvStar = GameUtility.convertMapToIntList(mg.getLvStarMap());
        response.chapterStar = GameUtility.convertMapToIntList(mg.getChapterStar());
        response.tasks = UserMiniGameService.instance.viewTasks(mg);

        return response;
    }

    @RPCMethodAnnotation
    public RPCStartMiniGameFight.Response startMiniGameFight(RequestContext context, RPCStartMiniGameFight.Request request) {
        UserInfo user = context.getUser();

        UserMiniGame mg = UserMiniGameService.instance.getUserMineGame(user.getId());
        MiniGameConf miniGameConf = ConfigManager.getInstance().getMiniGameConf();
        MiniGameLevelConf conf = miniGameConf.getChapterConf(request.lv);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "conf is null");
        if (conf.getFrontLevel() != 0)
            Assertion.isTrue(mg.getLvStarMap().containsKey(conf.getFrontLevel()), RPCErrorType.ErrorDataError, "gid error");
        mg.setFightLvId(request.lv);
        mg.setFightTime(Time.nowInt());
        mg.setKey(UUID.randomUUID().toString().replaceAll("-", ""));
        UserMiniGameService.instance.update(mg);

        RPCStartMiniGameFight.Response response = new RPCStartMiniGameFight.Response();
        response.key = mg.getKey();
        return response;
    }

    @RPCMethodAnnotation
    public RPCFightMiniGame.Response fightMiniGame(RequestContext context, RPCFightMiniGame.Request request) {
        UserInfo user = context.getUser();
        UserMiniGame mg = UserMiniGameService.instance.getUserMineGame(user.getId());
        Assertion.isTrue(request.lv == mg.getFightLvId(), RPCErrorType.ErrorDataError, "gid error");
        Assertion.isTrue(request.key.equals(mg.getKey()), RPCErrorType.ErrorDataError, "key error");
        RPCFightMiniGame.Response response = new RPCFightMiniGame.Response();
        if (request.win) {
            if (!mg.getLvStarMap().containsKey(request.lv)) {
                MiniGameConf miniGameConf = ConfigManager.getInstance().getMiniGameConf();
                MiniGameLevelConf levelConf = miniGameConf.getChapterConf(request.lv);
                RewardService.getInstance().giveRewards(user, levelConf.getRewards());
                response.rewards = levelConf.getRewards();
            }
            UserStageTaskService.instance.recordStageTask(user.getId(), GameEnums.StageTaskType.MiniGameLevel, request.lv);

            // int star = request.star;
            // if (mg.getLvStarMap().containsKey(request.lv)) {
            // star = Math.max(mg.getLvStarMap().get(request.lv), star);
            // }
            mg.putLvStarMap(request.lv, Math.max(mg.getLvStarMap().getOrDefault(request.lv, 0), request.star));
        }
        mg.setFightLvId(0);
        UserMiniGameService.instance.update(mg);
        CommonResponse.getUpdate(user.getId()).miniGameHighLight = UserMiniGameService.instance.getTips(user.getId());

        int cityLv = CityService.instance.getCityLevel(user.getId());
        OperateMiniGameLog log = new OperateMiniGameLog(user.getId(), cityLv, request.lv, request.win, request.star);
        UserMiniGameService.instance.create(log);
        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardMiniGame.Response rewardMiniGame(RequestContext context, RPCRewardMiniGame.Request request) {
        UserInfo user = context.getUser();
        MiniGameConf miniGameConf = ConfigManager.getInstance().getMiniGameConf();
        MiniGameChapterRewardConf rewardConf = miniGameConf.getMiniGameChapterRewardConf(request.boxId);
        Assertion.notNull(rewardConf, RPCErrorType.ErrorDataError, "reward is null");
        UserMiniGame mg = UserMiniGameService.instance.getUserMineGame(user.getId());
        Assertion.isTrue(mg.getChapterStar().get(rewardConf.getChapterId()) >= rewardConf.getStar(), RPCErrorType.ErrorDataError, "star not enough");
        Assertion.isTrue(!mg.getRewardTask().contains(request.boxId), RPCErrorType.ErrorDataError, "reward recived");
        mg.getRewardTask().add(request.boxId);
        UserMiniGameService.instance.update(mg);
        RewardService.getInstance().giveRewards(user, rewardConf.getRewards());
        RPCRewardMiniGame.Response response = new RPCRewardMiniGame.Response();
        response.rewards = rewardConf.getRewards();
        CommonResponse.getUpdate(user.getId()).miniGameHighLight = UserMiniGameService.instance.getTips(user.getId());
        return response;
    }

}
