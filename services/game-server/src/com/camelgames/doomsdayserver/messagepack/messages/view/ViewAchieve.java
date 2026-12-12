package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewAchieve extends MessageBase {

    @MessageField(name = "g")
    public int gid;

    @MessageField(name = "ra")
    public int rank;

    @MessageField(name = "ta")
    public int tag;

    @MessageField(name = "w_s")
    public int wearStar;

    /**
     * t,p 拼描述
     */
    @MessageField(name = "t")
    public Integer type;

    @MessageField(name = "p")
    public Long param;

    /**
     * c/m 拼进度
     */
    @MessageField(name = "c")
    public Long cur;

    @MessageField(name = "m")
    public Long max;

    @MessageField(name = "c_c")
    public Long curCount;

    @MessageField(name = "t_c")
    public Long tarCount;

    @MessageField(name = "s")
    public int star;

    @MessageField(name = "r")
    public List<Reward> rewards;

    @MessageField(name = "w")
    public int wear; // 1:穿 0:未穿

    @MessageField(name = "sh")
    public Boolean show; // 是否展示

}
