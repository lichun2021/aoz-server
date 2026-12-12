package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewAlliBattleUpdateDataReplayRecord extends MessageBase {

    @MessageField(name = "act")
    public Integer action;

    @MessageField(name = "troop")
    public ViewAlliBattleTroopRecord troop;

    @MessageField(name = "troops")
    public List<ViewAlliBattleTroopRecord> troops;

    // endBattle的战败者
    @MessageField(name = "losers")
    public List<Long> losers;

    // RemoveMarch 时 代表march.id
    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "tid")
    public Long troopId;

    @MessageField(name = "bid")
    public Long battleId;

    @MessageField(name = "sin")
    public Boolean selfInBattle;

    // marchdata 专用属性
    @MessageField(name = "to")
    public Long toNode;

    @MessageField(name = "from")
    public Long fromNode;

    @MessageField(name = "tot")
    public Integer totalTime;

    @MessageField(name = "user")
    public Long user;

    @MessageField(name = "f_d")
    public List<Integer> soldiers;

    @MessageField(name = "tl")
    public Integer timeLeft;
    
    @MessageField(name = "edt")
    public Integer endMarchTime;

    @MessageField(name = "wdr")
    public Boolean withdraw;

    // marchdata 专用属性

    // ---------------盟战结算专用
    @MessageField(name = "aid")
    public Long winAllianceId;

    // 0: 攻破对方大本营; 1: time out, 占领据点多获胜; 2: time out, 据点一样多，守方胜
    @MessageField(name = "ty")
    public Integer type;

    @MessageField(name = "wp")
    public Integer winPoint; // 进攻方获得点

    @MessageField(name = "lp")
    public Integer losePoint;// 防守方获得点数

    @MessageField(name = "ws")
    public Integer winScore;

    @MessageField(name = "ls")
    public Integer loseScore;
    // ----------------盟战结算专用

    // -------------------- 盟战副本结算
    @MessageField(name = "pve_ut")
    public Integer pveUseTime;

    @MessageField(name = "gr_id")
    public Integer groupId;

    // ----------------盟战结算专用

    // -------buff
    @MessageField(name = "va")
    public Double effectValue; // 新加buff数值

    @MessageField(name = "f")
    public Integer replayFrame;
    



    @MessageField(name = "uid_in_battle", client = false)
    public List<Long> uidInBattle;

    public void copyFrom(ViewAlliBattleUpdataData data) {
        this.action = data.action;
        this.id = data.id;
        this.troopId = data.troopId;
        this.battleId = data.battleId;
        this.selfInBattle = data.selfInBattle;
        this.toNode = data.toNode;
        this.fromNode = data.fromNode;
        this.totalTime = data.totalTime;
        this.timeLeft = data.timeLeft;
        this.endMarchTime = data.endMarchTime;
        this.withdraw = data.withdraw;
        this.winAllianceId = data.winAllianceId;
        this.type = data.type;
        this.winPoint = data.winPoint;
        this.losePoint = data.losePoint;
        this.winScore = data.winScore;
        this.loseScore = data.loseScore;

        if (data.troop != null) {
            this.troop = new ViewAlliBattleTroopRecord();
            this.troop.id = data.troop.id;
            this.troop.user = data.troop.user.userId;
        }

        if (data.troops != null) {
            List<ViewAlliBattleTroopRecord> newTroops = new ArrayList<ViewAlliBattleTroopRecord>();
            for (ViewAlliBattleTroop oldTroop : data.troops) {
                ViewAlliBattleTroopRecord newRecord = new ViewAlliBattleTroopRecord();
                newRecord.id = oldTroop.id;
                newRecord.user = oldTroop.user.userId;
                newTroops.add(newRecord);
            }
            this.troops = newTroops;
        }

        if (data.losers != null) {
            List<Long> users = new ArrayList<Long>();
            for (ViewUserSimple simple : data.losers) {
                users.add(simple.id);
            }
            this.losers = users;
        }
        if (data.pveUseTime != null) {
            this.pveUseTime = data.pveUseTime;
        }

        if (data.groupId != null) {
            this.groupId = data.groupId;
        }

        if (data.effectValue != null) {
            this.effectValue = data.effectValue;
        }

    }

}
