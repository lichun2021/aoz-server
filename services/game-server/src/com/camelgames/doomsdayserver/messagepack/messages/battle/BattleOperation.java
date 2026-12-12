package com.camelgames.doomsdayserver.messagepack.messages.battle;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * pve中的玩家操作
 * 
 * @author ocean
 *
 */
public class BattleOperation extends MessageBase {
    @MessageField(name = "gid")
    public int startTime;
    @MessageField(name = "x")
    public float x;
    @MessageField(name = "y")
    public float y;
    @MessageField(name = "t")
    public int t;
}
