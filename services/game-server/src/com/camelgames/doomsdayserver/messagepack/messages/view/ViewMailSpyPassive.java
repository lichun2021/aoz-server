package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMailSpyPassive extends MessageBase {

    /**
     * 攻击者详细信息
     */
    @MessageField(name = "atk")
    public ViewUserSimple attacker;

    /**
     * 被侦察者被动侦查科技等级
     */
    @MessageField(name = "asl")
    public int attackerSpyLvl;

    /**
     * 被侦察区域的类型，如玩家主城，营地1，营地2等
     */
    @MessageField(name = "gid")
    public long spyNodeGid;

    @MessageField(name = "x")
    public Integer x;

    @MessageField(name = "y")
    public Integer y;

}
