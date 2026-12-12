package com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.messages.MessageAlias;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

@MessageAlias(name = "SWMapMarchData")
public class ViewSWMapMarchTroop extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "from")
    public Long from;
    @MessageField(name = "to")
    public Long to;
    @MessageField(name = "from_u")
    public Long fromUserId;
    @MessageField(name = "from_u_n")
    public String fromUserName;
    @MessageField(name = "from_a")
    public Long fromAllianceId;
    @MessageField(name = "to_u")
    public Long toUserId;
    @MessageField(name = "to_a")
    public Long toAllianceId;
    @MessageField(name = "tl")
    public Integer timeleft;
    @MessageField(name = "wd")
    public Boolean withdraw;
    @MessageField(name = "tot")
    public Integer totalTime;
    @MessageField(name = "power")
    public Integer power;
    @MessageField(name = "spup")
    public Integer isSpeedup;
    @MessageField(name = "m_t")
    public MarchType marchingType;
    @MessageField(name = "item_gids")
    public List<Integer> itemGids;//部队携带道具 暂时只有吃鸡活动使用

    public static void delayBatchMerge(ViewSWMapMarchTroop oldTroop, ViewSWMapMarchTroop newTroop) {
        if (oldTroop.isSpeedup == null || newTroop.isSpeedup == null) { // 如果延迟一秒内要发送的消息有一个不是加速产生的消息,就推全部的数据下去
            oldTroop.isSpeedup = null;
        }
        if (newTroop.from != null) {
            oldTroop.from = newTroop.from;
        }
        if (newTroop.to != null) {
            oldTroop.to = newTroop.to;
        }
        if (newTroop.fromUserId != null) {
            oldTroop.fromUserId = newTroop.fromUserId;
        }
        if (newTroop.fromUserName != null) {
            oldTroop.fromUserName = newTroop.fromUserName;
        }
        if (newTroop.fromAllianceId != null) {
            oldTroop.fromAllianceId = newTroop.fromAllianceId;
        }
        if (newTroop.toUserId != null) {
            oldTroop.toUserId = newTroop.toUserId;
        }
        if (newTroop.toAllianceId != null) {
            oldTroop.toAllianceId = newTroop.toAllianceId;
        }
        if (newTroop.timeleft != null) {
            oldTroop.timeleft = newTroop.timeleft;
        }
        if (newTroop.withdraw != null) {
            oldTroop.withdraw = newTroop.withdraw;
        }
        if (newTroop.totalTime != null) {
            oldTroop.totalTime = newTroop.totalTime;
        }
        if (newTroop.power != null) {
            oldTroop.power = newTroop.power;
        }
        if (newTroop.isSpeedup != null) {
            oldTroop.isSpeedup = newTroop.isSpeedup;
        }
        if (newTroop.marchingType != null) {
            oldTroop.marchingType = newTroop.marchingType;
        }
    }
}
