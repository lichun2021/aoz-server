package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewPackageGift extends MessageBase {
    
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "send_u")
    public ViewUserSimple sendUser;
    @MessageField(name = "s_a")
    public int sendAction;//发放行为
    @MessageField(name = "s_t")
    public long sendTime;//发放时间
    @MessageField(name = "r_t")
    public long rewardTime;//领取时间
    @MessageField(name = "an")
    public int anonymousSendGift;//1是匿名 0 不是
    @MessageField(name = "p_n")
    public String packageName;
    @MessageField(name = "rewards")
    public List<Reward> rewards;
    @MessageField(name = "layer")
    public int layer;
    @MessageField(name = "e_d", comments = "到期时间长度,单位:秒")
    public long expirationDurationSeconds;

    @MessageField(name = "o_o_d", comments = "是否为过去的数据:true:过期(24-48);false:可以领取(<24)")
    public boolean outOfDateFlag;
}
