package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewCrossMineNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCAdjustMineNode {
    @MessageAction(action = RPCAction.cmAdjustMineNode)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id") //节点id
        public long id;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers;

        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "effects", client = false) //服务器和服务器之间通讯字段，客户端不需要设置
        public List<Integer> effects;

        @MessageField(name = "titan_b_i", client = false, comments = "进攻方泰坦的技能数据")
        public List<Integer> titanBattleInfo;

        @MessageField(name = "titan_s_i", client = false, comments = "进攻方泰坦的皮肤数据")
        public List<Integer> titanSkinInfo;
        
        @MessageField(name = "a_b_i", client = false, comments = "进攻方军备信息")
        public List<Integer> armamentBattleInfo;

        @MessageField(name = "fighter_t", client = false, comments = "进攻方飞行单位加成")
        public List<Integer> fighterTech;

        @MessageField(name = "fighter_b_i", client = false, comments = "进攻方飞行单位技能")
        public List<Integer> fighterBattleInfo;

        @MessageField(name = "user", client = false) //进攻玩家的个人信息
        public ViewUserSimple user;

        @MessageField(name = "pop", client = false) //进攻士兵的人口
        public Integer soldierPop;

        @MessageField(name = "power", client = false) //进攻士兵的战斗力
        public Integer power;
        @MessageField(name = "f_a_l")
        public Integer fighterAdvanceLevel;

        @MessageField(name = "fighter_s_g", client = false)
        public Integer fighterSkinGid;

    }

    @MessageAction(action = RPCAction.cmAdjustMineNode)
    public static class Response extends CrossResponseMessage {
        /**
         * 返回结果 0：调整失败
         * 
         * 返回结果1： 调整成功
         * 
         */
        @MessageField(name = "result")
        public int adjustResult;

        /**
         * 只有在adjustResult=0的时候有效
         * 
         * 0 ： 目标正在战斗，请稍后重试
         * 
         * 2 ： 节点目标用户已经改变，请刷新重试
         */
        @MessageField(name = "fail_type")
        public Integer adjustFaildedType;

        /**
         * 操作完成以后的节点信息
         */
        @MessageField(name = "node")
        public ViewCrossMineNode node;

    }

}
