package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewTkFinalRank extends MessageBase {

    @MessageField(name = "v_a_s")
    public List<ViewAlliance> viewAlliances;

    public long getMaxScore(){
        long maxScore = 0;
        for(ViewAlliance o : viewAlliances){
            if(o.commnRankScore > maxScore){
                maxScore = o.commnRankScore;
            }
        }

        return maxScore;
    }

}
