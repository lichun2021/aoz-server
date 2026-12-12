package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTeamRacingOption {

    @MessageAction(action = RPCAction.teamRacingOption, comments = "赛车-队伍操作")
    public static class Request extends RequestMessage {
        /**
         * NOTHING(0),//消息默认类型
         * <p>
         * CREATE_TEAM(1), //"o_t = 1 , 创建队伍 v1=队伍名 v2=队伍语言" +
         * <p>
         * APPLY_TEAM(2),//"o_t = 2 , 申请加入队伍 v1=申请用户UID, v2=队伍Id" +
         * <p>
         * DEL_APPLY(3),//"o_t = 3 , 申请者删除自己的申请 v1=队伍ID" +
         * <p>
         * ALLOW_APPLY(4),//"o_t = 4 , 队长允许加入队伍 v1=申请者UID,v2=队伍ID" +
         * <p>
         * DENY_APPLY(5),//"o_t = 5 , 队长拒绝加入队伍 v1=申请者UID,,v2=队伍ID" +
         * <p>
         * TRANSFER_LEADER(6),//"o_t = 6 , 转让队长 v1=新队长UID, ,v2=队伍ID" +
         * <p>
         * KICK_ONE(7),//"o_t = 7 , 踢出队伍 v1=踢出的UID,,v2=队伍ID" +
         * <p>
         * RELEASE_TEAM(8),//"o_t = 8 , 解散队伍" +
         * <p>
         * UPDATE_LANG(9),//"o_t = 9 , 更新队伍名字和语言 v1=新名字(空字符串不处理) , v2=新语言(空字符串不处理)" +
         * <p>
         * IGNORE_REQ(10),//"o_t = 10 , 队长忽略所有请求,,v2=队伍ID" +
         * <p>
         * ONE_LEAVE(11),//"o_t = 11 , 队员离开自己队伍,,v2=队伍ID"
         * <p>
         * SET_LIMIT(12),//"o_t = 12 , 队长设置可以申请队伍的申请限制,v1=限制的车辆color,level(正常显示等级二的数组),v2=队伍ID"
         */

        @MessageField(name = "o_t", comments = "o_t注释见上")
        public Integer opType = 0;

        @MessageField(name = "v1")
        public String value1 = "";

        @MessageField(name = "v2")
        public String value2 = "";

    }

    @MessageAction(action = RPCAction.teamRacingOption)
    public static class Response extends ResponseMessage {

        @MessageField(name = "team", comments = "我创建的队伍/我的队伍状态")
        public ViewTeamRacingTeam team;

        @MessageField(name = "a_t_l", comments = "我的申请队伍列表")
        public List<ViewTeamRacingTeam> applyTeamList;

        /*@MessageField(name = "a_team")
        public List<ViewTeamRacingTeam> applyTeam = Lists.newArrayList();

        @MessageField(name = "t_s", comments = "队伍积分,-1不展示")
        public long teamScore = -1;

        @MessageField(name = "t_r", comments = "队伍排名,-1不展示,客户端不需要加1处理")
        public long teamRank = -1;*/

    }

}
