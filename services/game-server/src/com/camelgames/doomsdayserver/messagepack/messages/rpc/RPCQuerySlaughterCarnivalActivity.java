package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQuerySlaughterCarnivalActivity {

    @MessageAction(action = RPCAction.querySlaughterCarnivalActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "id") //活动的id
        public long id;

        @MessageField(name = "n_d") //是否有必要传描述和奖励
        public Boolean needDesc;
    }

    @MessageAction(action = RPCAction.querySlaughterCarnivalActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "sl_t") //离活动开始还剩多少秒，如果sl_t <=0，这个字段会不传，表示活动已经开始
        public Integer startLeftTime;

        @MessageField(name = "el_t") //离活动结束还剩多少秒，如果el_t <=0, 这个字段会不传，表示活动已经结束
        public Integer endLeftTime;

        @MessageField(name = "r") //玩家活动排名，如果玩家积分s=0,那么这个字段会不传
        public Integer rank;

        @MessageField(name = "s") //玩家积分，如果s=0,那么请忽略排名数据
        public Long score;

        @MessageField(name = "target")
        public List<ActivityTask> targets; // 奖励

        @MessageField(name = "w_s")
        public List<Integer> woundSoldiers; //受伤的士兵，gid, count, gid, count,......

        //正在治疗的士兵, gid, count, gid, count,......， 如果这个字段值为空，那么可以执行治疗操作
        @MessageField(name = "c_s")
        public List<Integer> cureSoldiers;

        //如果c_s为空，那么这个字段内容被忽略；如果c_s不为空，表示治疗结束剩余的秒数
        @MessageField(name = "c_t")
        public Integer cureLeftTime; //治疗结束

        @MessageField(name = "dsc")
        public String desc; //游戏介绍

        @MessageField(name = "ranks", comments = "当活动已经结束的时候(endLeftTime字段为空)传排行榜数据")
        public List<MessageBase> ranks = Lists.newArrayList();

    }

}
