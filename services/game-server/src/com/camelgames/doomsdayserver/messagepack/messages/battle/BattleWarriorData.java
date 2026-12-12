package com.camelgames.doomsdayserver.messagepack.messages.battle;

import java.util.List;
import java.util.Map;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class BattleWarriorData extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "state")
    public long state;
    @MessageField(name = "c_stat")
    public int currentStateIndex;
    @MessageField(name = "x")
    public float x;
    @MessageField(name = "y")
    public float y;
    @MessageField(name = "is_atkd")
    public boolean attacked;
    @MessageField(name = "mov_t")
    public long moveTargetId;
    @MessageField(name = "atk_t")
    public long attackTargetId;
    @MessageField(name = "so")
    public Map<Long, Map<Integer, Double>> soldiers;
    @MessageField(name = "ang_cd")
    public Integer angelCD;
    @MessageField(name = "cur_spid")
    public Integer currentSpellId;
    @MessageField(name = "org_ct")
    public Integer originalCoun;
    @MessageField(name = "atk_buf")
    public List<Long> attackBuff;
    @MessageField(name = "def_buf")
    public List<Long> defenceBuff;
    @MessageField(name = "spells")
    public List<List<Long>> spells;

}
