package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailSolider extends MessageBase {

    @MessageField(name = "id")
    public Integer id; // 士兵GID

    @MessageField(name = "s")
    public Integer survival; // 存活

    @MessageField(name = "d")
    public Integer death; // 死亡

    @MessageField(name = "i")
    public Integer injury; // 受伤

    @MessageField(name = "k")
    public Integer kill; // 杀

    @MessageField(name = "kp")
    public Integer killPop; // 击杀人口

    public ViewMailSolider() {
        this.id = 0;
        this.survival = 0;
        this.death = 0;
        this.injury = 0;
        this.kill = 0;
        this.killPop = 0;
    }

    public ViewMailSolider(int id) {
        this.id = id;
        this.survival = 0;
        this.death = 0;
        this.injury = 0;
        this.kill = 0;
        this.killPop = 0;
    }

}
