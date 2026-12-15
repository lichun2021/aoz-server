package com.camelgames.doomsdayserver.service.minigame;

import com.camelgames.doomsdayserver.GameEnums.MiniTipState;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.TutorialInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.minigame.UserMiniGame;
import com.camelgames.doomsdayserver.bean.oplog.minigame.OperateMiniGameLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameChapterRewardConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewMiniGameTask;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.TutorialService;
import com.google.common.collect.Lists;

import java.util.List;


public class UserMiniGameService {

    public static UserMiniGameService instance = new UserMiniGameService();

    public GameStorageManager getStorageManager() {
        return AccountService.instance.getStorageManager();
    }

    public void create(OperateMiniGameLog mg) {
        this.getStorageManager().create(mg);
    }

    public UserMiniGame getUserMineGame(long userId) {
        return this.getStorageManager().getCross(UserMiniGame.class, userId);
    }

    public void update(UserMiniGame mg) {
        this.getStorageManager().update(mg);
    }

    public void create(UserMiniGame mg) {
        this.getStorageManager().create(mg);
    }

    public void processLogin(UserInfo user) {
        UserMiniGame mg = getUserMineGame(user.getId());
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        boolean newCond = userInfoExt == null || userInfoExt.getTutorialIndex() > 0;
        if (mg == null) {
            mg = new UserMiniGame();
            mg.setUserId(user.getId());
            mg.setGameType(newCond ? 1 : 0);
            this.create(mg);
        } else if (newCond && mg.getGameType() <= 0) {
            mg.setGameType(1);
            this.update(mg);
        }
    }

    public List<ViewMiniGameTask> viewTasks(UserMiniGame mg) {

        List<ViewMiniGameTask> tasks = Lists.newArrayList();
        MiniGameConf miniGameConf = ConfigManager.getInstance().getMiniGameConf();
        miniGameConf.getRewardConfList().forEach(conf -> {
            ViewMiniGameTask view = new ViewMiniGameTask();
            view.boxId = conf.getBoxId();
            if (mg.getRewardTask().contains(conf.getBoxId())) {
                view.status = 2;
            } else if (mg.getChapterStar().containsKey(conf.getChapterId())) {
                if (mg.getChapterStar().get(conf.getChapterId()) >= conf.getStar()) {
                    view.status = 1;
                } else {
                    view.status = 0;
                }
            } else {
                view.status = 0;
            }
            tasks.add(view);
        });
        return tasks;
    }

    public int getTips(long userId) {
        UserMiniGame mg = getUserMineGame(userId);
        if (mg == null) {
            return MiniTipState.None.id();
        }

        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
        if(userInfoExt == null || userInfoExt.getTutorialIndex() == 0){
            return MiniTipState.None.id();
        }

        TutorialInfo tutorial = TutorialService.instance.findById(userId);
        if (tutorial == null || !tutorial.getStep().contains(GlobalConf.instance.getMiniGameTipsUnlock())) {
            return MiniTipState.NoPassGuide.id();
        }

        MiniGameConf miniGameConf = ConfigManager.getInstance().getMiniGameConf();


        for (ViewMiniGameTask view : viewTasks(mg)) {
            if (view.status == 1) {
                return MiniTipState.HasReward.id();
            }
        }
        List<MiniGameChapterRewardConf> confs = miniGameConf.getRewardConfList();
        for (MiniGameChapterRewardConf conf : confs) {
            if (!mg.getRewardTask().contains(conf.getBoxId()) && mg.getChapterStar().containsKey(conf.getChapterId()) && mg.getChapterStar().get(conf.getChapterId()) >= conf.getStar()) {
                return MiniTipState.HasReward.id();
            }
        }

         int cityLv = CityService.instance.getCityLevel(userId);
        for (MiniGameLevelConf conf : miniGameConf.getLevelConfList()) {
            if (cityLv >= conf.getUnlock() && conf.getType() == mg.getGameType() && !mg.getLvStarMap().containsKey(conf.getLevelId())) {
                return MiniTipState.HasLevelOpen.id();
            }
        }
        return MiniTipState.None.id();
    }

}
