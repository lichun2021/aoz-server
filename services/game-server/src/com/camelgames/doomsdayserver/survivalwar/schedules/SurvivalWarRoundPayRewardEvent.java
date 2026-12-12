package com.camelgames.doomsdayserver.survivalwar.schedules;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarPayStageRewardConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarMailManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalActState;
import com.camelgames.doomsdayserver.bean.SurvivalWarUserScore;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

import java.util.List;

public class SurvivalWarRoundPayRewardEvent extends ScheduleEvent {

    private final long activityId;
    private final int roundId;

    public SurvivalWarRoundPayRewardEvent(long activityId, int roundId, long delay) {
        super(delay);
        this.activityId = activityId;
        this.roundId = roundId;
    }

    @Override
    public void exec() {
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getActById(this.activityId);
        if (survivalAct == null || this.roundId > survivalAct.getRound()) {
            LoggerService.debug("SurvivalWarRoundPayRewardEvent activity id {} round {} error", this.activityId, this.roundId);
            return;
        }
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(this.activityId);
        if (activityConf == null) {
            LoggerService.debug("SurvivalWarRoundPayRewardEvent activity id {} round {} activityConf is null", this.activityId, this.roundId);
            return;
        }
        List<SurvivalWarPayStageRewardConf> rewardConfs = ConfigManager.getInstance().getSurvivalWarPayStageRewardConfs();
        if (rewardConfs == null) {
            LoggerService.debug("SurvivalWarRoundPayRewardEvent activity id {} round {} SurvivalWarPayStageRewardConf is null", this.activityId, this.roundId);
            return;
        }
        String[] params = {"activity_id", "round_id", "mail"};
        Object[] values = {survivalAct.getActId(), this.roundId, 0};
        List<SurvivalWarUserScore> swUserScores = SurvivalWarService.instance.getStorageManager().getDbTool().findBy(SurvivalWarUserScore.class, params, values);
        LoggerService.debug("SurvivalWarRoundPayRewardEvent activity id {} round {} swUserScores size {}", this.activityId, this.roundId, swUserScores.size());
        for (SurvivalWarUserScore swUserScore : swUserScores) {
            if (swUserScore.isMail()) {
                continue;
            }
            if (!WorldUserManager.getInstance().isLocalUser(swUserScore.getUserId())) {
                continue;
            }
            List<Reward> rewards = Lists.newArrayList();
            for (SurvivalWarPayStageRewardConf rewardConf : rewardConfs) {
                if (swUserScore.getCoin() <= 0) {
                    // 未付费玩家不补发免费奖励
                    continue;
                }
                if (!ConfigManager.getInstance().checkSWPayStageRewardUnlock(rewardConf.getIndex(), swUserScore.getCoin()) || swUserScore.getStage().contains(rewardConf.getIndex())) {
                    continue;
                }
                swUserScore.addStage(rewardConf.getIndex());
                rewards = RewardUtil.combine(rewards, rewardConf.getRewards());
            }
            swUserScore.setMail(1);
            SurvivalWarService.instance.update(swUserScore);
            if (!rewards.isEmpty()) {
                SurvivalWarMailManager.sendPayRewardMail(swUserScore.getUserId(), rewards, survivalAct.getSeason(), this.roundId, swUserScore.getCoin());
            }
            // SurvivalWarMailManager.sendMail(Lists.newArrayList(swUserScore.getUserId()), GameEnums.SurvivalMailCate.PayReward, Integer.toString(survivalAct.getSeason()), Integer.toString(survivalAct.getRound()), Integer.toString(swUserScore.getCoin()));
        }
        SurvivalActState state = SurvivalWarDbToolManager.instance.findSurvivalWarState(survivalAct.getActId());
        state.addPayStageReward(this.roundId);
        SurvivalWarDbToolManager.instance.getWriteDbTool().update(state);
        LoggerService.debug("SurvivalWarRoundPayRewardEvent activity id {} round id {} send reward finished", this.activityId, this.roundId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.activityId + "_" + this.roundId;
    }

    @Override
    public void onFailed(Throwable e) {
        super.onFailed(e);
    }
}
