package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.bean.DecorateChrisTreeState;
import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.DecorateChrisTreeActivityManager;
import com.camelgames.doomsdayserver.service.newPortfolioActivities.DecorateChrisTreeService;

public class DecorateChriTreeActivityStateEvent extends ScheduleEvent {

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

    @Override
    public void exec() {
        List<DecorateChrisTreeActivityConf> confList = DecorateChrisTreeActivityManager.instance.getCurrentActivity();
        for(DecorateChrisTreeActivityConf conf:confList) {
            DecorateChrisTreeState state = DecorateChrisTreeService.instance.getDecorateChrisTreeState(conf.getId());
            if (state == null) {
                state = new DecorateChrisTreeState();
                state.setActivityId(conf.getId());
                DecorateChrisTreeService.instance.create(state);
            }
            if (state.getStartTime() !=conf.getBeginTime() || state.getFinishTime() != conf.getEndTime()) {
                state.setStartTime(conf.getBeginTime());
                state.setFinishTime(conf.getEndTime());
                DecorateChrisTreeService.instance.update(state);
            }
        }
    }
}
