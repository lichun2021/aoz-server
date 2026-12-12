package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.messages.MessageAlias;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

@MessageAlias(name = "MapMarchData")
public class ViewMapMarchTroop extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "ct")
    public ViewMapCity city;
    @MessageField(name = "from_x")
    public Integer fromX;
    @MessageField(name = "from_y")
    public Integer fromY;
    @MessageField(name = "to_x")
    public Integer toX;
    @MessageField(name = "to_y")
    public Integer toY;
    @MessageField(name = "from_u")
    public Long fromUserId;
    @MessageField(name = "from_a")
    public Long fromAllianceId;
    @MessageField(name = "to_u")
    public Long toUserId;
    @MessageField(name = "to_a")
    public Long toAllianceId;
    @MessageField(name = "from_n_t")
    public Integer fromNodeType;
    @MessageField(name = "to_n_t")
    public Integer toNodeType;
    @MessageField(name = "tl")
    public Integer timeleft;
    @MessageField(name = "wd")
    public Boolean withdraw;
    @MessageField(name = "res")
    public Integer resource;
    @MessageField(name = "tot")
    public Integer totalTime;
    @MessageField(name = "m_t")
    public MarchType marchingType;
    @MessageField(name = "f_d")
    public List<Integer> formationData;
    @MessageField(name = "power")
    public Integer power;
    @MessageField(name = "bl_i")
    public List<Double> blackLandIntersection;

    @MessageField(name = "p_n")
    public List<Integer> pathNodes;

    @MessageField(name = "spup")
    public Integer isSpeedup;

    @MessageField(name = "n_s") //nodeSize = 100 * fromNode.width + toNode.width
    public Integer nodeSize;

    @MessageField(name = "ms")
    public Integer marchSkin;
    
    @MessageField(name = "t_s_i")
    public List<Integer> titanSkinInfo;

    @MessageField(name = "f_a_l")
    public Integer fighterAdvanceLevel;

    @MessageField(name = "f_s_g")
    public Integer fighterSkinGid;
    
    @MessageField(name = "item_gids")
    public List<Integer> itemGids;//部队携带道具 暂时只有吃鸡活动使用

    @MessageField(name = "f_ab",
            comments = "满足2个条件中任何一个为真，否则不传数据。条件1： marchingType=attackAllianceNpc 条件2: marchingType=reinforce, to/from节点有一个是联盟旗帜并且联盟开启了领地守卫战")
    public Boolean fightAllianceBoss;

    public static void delayBatchMerge(ViewMapMarchTroop oldTroop, ViewMapMarchTroop newTroop) {
        if (oldTroop.isSpeedup == null || newTroop.isSpeedup == null) { // 如果延迟一秒内要发送的消息有一个不是加速产生的消息,就推全部的数据下去
            oldTroop.isSpeedup = null;
        }
        if (newTroop.city != null) {
            oldTroop.city = newTroop.city;
        }
        if (newTroop.fromX != null) {
            oldTroop.fromX = newTroop.fromX;
        }
        if (newTroop.fromY != null) {
            oldTroop.fromY = newTroop.fromY;
        }
        if (newTroop.toX != null) {
            oldTroop.toX = newTroop.toX;
        }
        if (newTroop.toY != null) {
            oldTroop.toY = newTroop.toY;
        }
        if (newTroop.fromUserId != null) {
            oldTroop.fromUserId = newTroop.fromUserId;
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
        if (newTroop.fromNodeType != null) {
            oldTroop.fromNodeType = newTroop.fromNodeType;
        }
        if (newTroop.toNodeType != null) {
            oldTroop.toNodeType = newTroop.toNodeType;
        }
        if (newTroop.timeleft != null) {
            oldTroop.timeleft = newTroop.timeleft;
        }
        if (newTroop.withdraw != null) {
            oldTroop.withdraw = newTroop.withdraw;
        }
        if (newTroop.resource != null) {
            oldTroop.resource = newTroop.resource;
        }
        if (newTroop.totalTime != null) {
            oldTroop.totalTime = newTroop.totalTime;
        }
        if (newTroop.marchingType != null) {
            oldTroop.marchingType = newTroop.marchingType;
        }
        if (newTroop.formationData != null) {
            oldTroop.formationData = newTroop.formationData;
        }
        if (newTroop.power != null) {
            oldTroop.power = newTroop.power;
        }
        if (newTroop.blackLandIntersection != null) {
            oldTroop.blackLandIntersection = newTroop.blackLandIntersection;
        }
        if (newTroop.isSpeedup != null) {
            oldTroop.isSpeedup = newTroop.isSpeedup;
        }
        if (newTroop.pathNodes != null) {
            oldTroop.pathNodes = newTroop.pathNodes;
        }
        if (newTroop.nodeSize != null) {
            oldTroop.nodeSize = newTroop.nodeSize;
        }
        if (newTroop.marchSkin != null) {
            oldTroop.marchSkin = newTroop.marchSkin;
        }
        if (newTroop.fightAllianceBoss != null) {
            oldTroop.fightAllianceBoss = newTroop.fightAllianceBoss;
        }
    }

}
