package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.bean.DecorateChrisTreeState;
import com.camelgames.doomsdayserver.service.newPortfolioActivities.DecorateChrisTreeService;
import com.camelgames.tools.Time;

public class FinishDecorateChriTreeActivityEvent extends ScheduleEvent {


    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

    @Override
    public void exec() {
        List<DecorateChrisTreeState> stateList = DecorateChrisTreeService.instance.getDecorateChrisTreeState();
        for(DecorateChrisTreeState state:stateList) {
           if (Time.nowInt() > state.getFinishTime() && state.getSendMailTime() == 0) {
               DecorateChrisTreeService.instance.finishActivity(state);
            } 
        }  
    }
}
