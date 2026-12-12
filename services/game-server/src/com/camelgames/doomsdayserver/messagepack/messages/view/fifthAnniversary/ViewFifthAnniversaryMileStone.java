package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewFifthAnniversaryMileStone extends MessageBase {

    @MessageField(name = "c_l")
    public Integer currentLevel;

    @MessageField(name = "c_n")
    public Integer currentNum;

    @MessageField(name = "b_n")
    public int buyNum;

    @MessageField(name = "v_t")
    public List<ViewFifthAnniversaryMileStoneTask> viewTasks;
}
