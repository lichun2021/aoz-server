package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewCrossMineNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRobMineNode {
    @MessageAction(action = RPCAction.cmRobMineNode)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id") //节点id
        public long id;

        @MessageField(name = "userid") //节点所属的用户id
        public long targetUserId;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers;

        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "effects") //服务器和服务器之间通讯字段，客户端不需要设置
        public List<Integer> effects;

        @MessageField(name = "titan_b_i", client = false, comments = "进攻方泰坦的技能数据")
        public List<Integer> titanBattleInfo;

        @MessageField(name = "titan_s_i", client = false, comments = "进攻方泰坦的皮肤信息")
        public List<Integer> titanSkinInfo;
        
        @MessageField(name = "a_b_i", client = false, comments = "进攻方军备信息")
        public List<Integer> armamentBattleInfo;

        @MessageField(name = "fighter_t", client = false, comments = "进攻方飞行单位加成")
        public List<Integer> fighterTech;

        @MessageField(name = "fighter_b_i", client = false, comments = "进攻方飞行单位技能")
        public List<Integer> fighterBattleInfo;

        @MessageField(name = "fighter_a_l", client = false)
        public Integer fighterAdvanceLevel;

        @MessageField(name = "fighter_s_g", client = false)
        public Integer fighterSkinGid;

        @MessageField(name = "user", client = false) //进攻玩家的个人信息
        public ViewUserSimple user;

        @MessageField(name = "pop", client = false) //进攻士兵的人口
        public Integer soldierPop;

        @MessageField(name = "power", client = false) //进攻士兵的战斗力
        public Integer power;
    }

    @MessageAction(action = RPCAction.cmRobMineNode)
    public static class Response extends CrossResponseMessage {
        /**
         * 战斗结果 0： 战斗没有发生，玩家和对手是同一个联盟
         * 
         * 战斗结果1： 占领成功
         * 
         * 战斗结果2: 占领失败
         */
        @MessageField(name = "result")
        public int battleResult;

        /**
         * 只有在battleResult=0的时候有效
         * 
         * 0 ： 目标正在战斗，请稍后重试
         * 
         * 1 ： 无法攻击在保护期的目标
         * 
         * 2 ： 节点目标用户已经改变，请稍后再试
         * 
         * 3 : 目标用户和玩家属于同一个联盟，无法攻击
         * 
         * 4 : 玩家当日被多次攻击，无法被掠夺
         * 
         * 5 : 玩家当日被自己多次攻击，无法被掠夺
         */
        @MessageField(name = "fail_type")
        public Integer battleFaildedType;

        //抢夺的矿石数量
        @MessageField(name = "resource")
        public int robResource;

        /**
         * 操作完成以后的节点信息
         */
        @MessageField(name = "node")
        public ViewCrossMineNode node;

        /**
         * 战斗录像，只有在battleResult>0的时候有效
         */
        @MessageField(name = "battle")
        public BattleData battle;

        @MessageField(name = "att_pre_node_id", client = false)
        public long attackPreNodeId;

        @MessageField(name = "defender_message", client = false)
        public Boolean defenderMessage;

        public boolean isDefenderMessage() {
            return defenderMessage != null && defenderMessage.booleanValue();
        }

        public Response copy() {
            Response response = new Response();
            response.battleResult = battleResult;
            response.battleFaildedType = battleFaildedType;
            response.robResource = robResource;
            response.node = node;
            response.battle = battle;
            response.attackPreNodeId = attackPreNodeId;
            response.defenderMessage = defenderMessage;
            return response;
        }

    }

}
