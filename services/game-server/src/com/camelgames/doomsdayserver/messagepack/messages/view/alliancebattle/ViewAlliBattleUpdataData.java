package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewAlliBattleUpdataData extends MessageBase implements Cloneable {

    @MessageField(name = "act")
    public Integer action;

    @MessageField(name = "troop")
    public ViewAlliBattleTroop troop;

    @MessageField(name = "troops")
    public List<ViewAlliBattleTroop> troops;

    // endBattle的战败者
    @MessageField(name = "losers")
    public List<ViewUserSimple> losers;

    @MessageField(name = "atw")
    public Boolean attackWin;

    // RemoveMarch 时 代表march.id
    @MessageField(name = "id")
    public Long id;

    // addmarch 会下发这个字段不下发user
    @MessageField(name = "uid")
    public Long uid;

    @MessageField(name = "tid")
    public Long troopId;

    // removeTroops的合并list
    @MessageField(name = "rtids")
    public List<Long> removeTroops;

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

    @MessageField(name = "edt")
    public Integer endMarchTime;

    @MessageField(name = "user")
    public ViewAlliBattleUser user;

    @MessageField(name = "f_d")
    public List<Integer> soldiers;

    @MessageField(name = "tl")
    public Integer timeLeft;

    @MessageField(name = "wdr")
    public Boolean withdraw;

    @MessageField(name = "buffs")
    public List<Double> buffs;

    // marchdata 专用属性

    // ---------------盟战结算专用
    @MessageField(name = "aid")
    public Long winAllianceId;

    // 0: 攻破对方大本营; 1: time out, 占领据点多获胜; 2: time out, 据点一样多，守方胜
    // 字段也可以表达buffType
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

    // -------------------- 盟战副本结算
    @MessageField(name = "pve_ut")
    public Integer pveUseTime;

    @MessageField(name = "gr_id")
    public Integer groupId;

    // ----------------盟战结算专用

    // ---------------阵亡
    @MessageField(name = "dt")
    public Integer deadType; // 阵亡类型
    // ---------------阵亡

    // -------buff
    @MessageField(name = "va")
    public Double effectValue; // 新加buff数值

    @MessageField(name = "uid_in_battle", client = false)
    public List<Long> uidInBattle;

    // 录像使用
    public long replayMarchUserId;

    public Object clone() {
        try {
            ViewAlliBattleUpdataData cloned = (ViewAlliBattleUpdataData) super.clone();
            return cloned;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    @MessageField(name = "b_wid")
    public long batchSyncWarId;

    @MessageField(name = "b_uids", client = false)
    public List<Long> batchSyncUserIds;

}
