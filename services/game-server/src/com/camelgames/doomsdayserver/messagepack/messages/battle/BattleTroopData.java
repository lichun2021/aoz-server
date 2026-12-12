package com.camelgames.doomsdayserver.messagepack.messages.battle;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

import java.util.ArrayList;
import java.util.List;

public class BattleTroopData extends MessageBase implements Cloneable {

    @MessageField(name = "tid")
    public long troopId;
    @MessageField(name = "u_v")
    public ViewUserSimple userView;
    @MessageField(name = "uid")
    public Long userId;
    @MessageField(name = "aid")
    public Integer armyId;
    @MessageField(name = "asid")
    public Long armySourceId;
    @MessageField(name = "ar_t")
    public long arriveTime;
    @MessageField(name = "ar_f")
    public int arriveFrame;
    @MessageField(name = "is_att")
    public Boolean isAttack;

    @MessageField(name = "warrs")
    public List<BattleTroopWarriorData> warriors = new ArrayList<BattleTroopWarriorData>();

    public boolean speedupData = false;

    /**
     * 用于内部战斗引擎演算
     */
    public double population = 0;

    public BattleTroopData getCopyForBattleEngine() { //Java版本战斗引擎使用的copy
        try {
            BattleTroopData copy = (BattleTroopData) super.clone();
            copy.warriors = new ArrayList<>();
            for (BattleTroopWarriorData w : this.warriors) {
                copy.warriors.add(w.getCopyForBattleEngine());
            }
            if (this.userView != null) {
                copy.userView = this.userView.getCopyForBattleEngine();
            }
            return copy;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
