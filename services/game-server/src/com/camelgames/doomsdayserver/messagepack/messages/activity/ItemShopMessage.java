package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ItemShopMessage extends MessageBase {

    @MessageField(name = "id")
    public int id;

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "lv")
    public int lv;

    @MessageField(name = "num")
    public int num;

    @MessageField(name = "name")
    public String name;

    @MessageField(name = "dec")
    public String dec;

    @MessageField(name = "as")
    public int activeScore;

    @MessageField(name = "ap")
    public List<Reward> activePoints;

    @MessageField(name = "lb")
    public int limitBuy;

    @MessageField(name = "lt")
    public String lootItems;

    @MessageField(name = "buy")
    public String buy;

    @MessageField(name = "p")
    public List<Reward> price;

    @MessageField(name = "utr")
    public List<String> useTextRandom;

    @MessageField(name = "i_b")
    public List<Reward> itemBuy;
    
    @MessageField(name = "w")
    public List<Integer> weights;

    @MessageField(name = "l_s", comments = "限制积分")
    public Integer limitScore;

    @MessageField(name = "p_s", comments = "页签tab上显示的值,值相同的是一种tab")
    public Integer pageShow;

    @MessageField(name = "n_a", comments = "是否需要显示是新加的物品,true:是,false:否")
    public Boolean isNewAddGoods;


}
