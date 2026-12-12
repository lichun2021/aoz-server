package com.camelgames.doomsdayserver.messagepack.messages.view.emergency;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewETReport extends MessageBase {
    @MessageField(name = "stg")
    public int stageId;
    @MessageField(name = "n")
    public int nodeId;
    @MessageField(name = "star")
    public int star;
    @MessageField(name = "w", comments = "玩家是否赢了")
    public boolean isWin;
    @MessageField(name = "v", comments = "录像回放ID")
    public long playBackId;
    @MessageField(name = "atk_s")
    public int atkSurvive;
    @MessageField(name = "atk_k")
    public int atkKill;
    @MessageField(name = "atk_w")
    public int atkWound;
    @MessageField(name = "atk_d")
    public int atkDead;
    @MessageField(name = "def_s")
    public int defSurvive;
    @MessageField(name = "def_k")
    public int defKill;
    @MessageField(name = "def_w")
    public int defWound;
    @MessageField(name = "def_d")
    public int defDead;
    @MessageField(name = "item")
    public int itemId;
    @MessageField(name = "t")
    public int timestamp;
}
