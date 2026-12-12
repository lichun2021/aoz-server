package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSpeedUpSlaughterCarnival {

    @MessageAction(action = RPCAction.speedUpSlaughterCarnival)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", required = true) //活动的id
        public Long id;

        @MessageField(name = "um")
        public boolean useMojo;
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "c")
        public int count;
        
        @MessageField(name = "sui")
        public List<Integer> speedUpItems; // gid,level,count
    }

    @MessageAction(action = RPCAction.speedUpSlaughterCarnival)
    public static class Response extends ResponseMessage {
        //正在治疗的士兵, gid, count, gid, count,......， 如果这个字段值为空，那么可以执行治疗操作
        @MessageField(name = "c_s")
        public List<Integer> cureSoldiers;

        //如果c_s为空，那么这个字段内容被忽略；如果c_s不为空，表示治疗结束剩余的秒数
        @MessageField(name = "c_t")
        public Integer cureLeftTime; //治疗结束
    }

}
