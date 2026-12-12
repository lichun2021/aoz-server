package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewUnrivaledMonthlyActivityCount extends MessageBase {

    @MessageField(name = "f_l_c")
    public int leftCount;

    @MessageField(name = "f_t_c")
    public int totalCount;

    @MessageField(name = "b_c")
    public int buyCount;

    @MessageField(name = "b_t_c")
    public int buyTotalCount;

    @MessageField(name = "b_c_g")
    public List<Integer> buyCostGold;

    @MessageField(name = "i_b_c")
    public List<Integer> itemBuyCount;
}
