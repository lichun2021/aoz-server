package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHotSaleItem extends MessageBase {
    @MessageField(name = "id")
    public Long activityId;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "level")
    public Integer level;
    @MessageField(name = "c")
    public Integer count;
    @MessageField(name = "lt")
    public Integer leftTime;
    @MessageField(name = "mc")
    public Integer maxCount;
    @MessageField(name = "bc")
    public Integer boughtCount;
    @MessageField(name = "op")
    public Integer originalPrice;
    @MessageField(name = "p")
    public Integer price;
    @MessageField(name = "iid")
    public Integer itemId;
    @MessageField(name = "min_l")
    public Integer minLvl;
    @MessageField(name = "max_l")
    public Integer maxLvl;
    @MessageField(name = "sp_i")
    public Integer specialItem;//0是普通热卖商品  1是特殊热卖商品

}
