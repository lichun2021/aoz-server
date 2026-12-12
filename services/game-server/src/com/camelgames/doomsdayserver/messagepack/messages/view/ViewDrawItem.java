package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewDrawItem extends MessageBase {

    @MessageField(name = "id")
    public Integer id;

    @MessageField(name = "g")
    public Integer gid;

    @MessageField(name = "l")
    public Integer level;

    @MessageField(name = "c")
    public Integer count;

    @MessageField(name = "t")
    public Integer take; // 1:已抽取 0:未抽取

    @MessageField(name = "p")
    public Integer pos;

    @MessageField(name = "s")
    public Integer step;

    @MessageField(name = "cr")
    public Integer critRate; // 暴击倍率

    @MessageField(name = "special")
    public Boolean special; // 是否是大奖

    @MessageField(name = "i_c")
    public Reward itemCost; //抽取这个奖项消耗的道具，注意只有在自动抽奖的时候才会返回
}
