package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBattlePassReward extends MessageBase {
    /**
     * 奖励编号ID
     */
    @MessageField(name = "id")
    public int id;

    /**
     * 奖励对应的层次，从0开始
     * 
     * 可以保证同一层的奖励需要的积分一定相同
     */
    @MessageField(name = "lv")
    public int level;

    /**
     * 需求的积分
     */
    @MessageField(name = "s")
    public int score;

    /**
     * 是否需要特殊显示的标志位
     */
    @MessageField(name = "s_s")
    public boolean specialShow;

    /**
     * 奖励
     */
    @MessageField(name = "r")
    public List<Reward> rewards;

    /**
     * 是否需要购买BattlePass才能领取
     */
    @MessageField(name = "b_p")
    public boolean battlePass;

    /**
     * 是否已经被领取
     */
    @MessageField(name = "take")
    public boolean take;

}
