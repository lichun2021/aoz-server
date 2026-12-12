package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewUnrivaledMonthlyData extends MessageBase {

    @MessageField(name = "u_i", comments = "已使用的道具")
    public List<Integer> useItem;

    @MessageField(name = "c_s", comments = "最终分数")
    public int crewScore;
}
