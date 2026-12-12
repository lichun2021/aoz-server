package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewInfTDGame extends MessageBase {

    @MessageField(name = "w")
    public int wave;

    @MessageField(name = "w_d")
    public List<ViewInfTDWave> waveDatas;

    @MessageField(name = "e_i")
    public List<Integer> entranceIndex;

    @MessageField(name = "item")
    public List<Reward> items;

    @MessageField(name = "t_d")
    public List<Integer> towerData;

    @MessageField(name = "m")
    public Integer money;

    @MessageField(name = "h")
    public Integer hp;

    @MessageField(name = "s")
    public Integer score;

    @MessageField(name = "r")
    public List<Reward> rewards; //过关以后默认可以选择的奖励

    @MessageField(name = "r_r")
    public List<Reward> refreshRewards; //刷新一次以后的奖励，注意如果极端情况导致刷新没有变化的时候，这个字段为空

    @MessageField(name = "r_cost")
    public Integer refreshRewardCost; //刷新的钻石数
    
    @MessageField(name = "b_item")
    public List<Reward> bornItems;

    @MessageField(name = "ps",comments = "顺序：buildingPower,techPower,heroPower,eqipPower")
    public List<Integer> powers;
}
