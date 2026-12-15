package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTimeLimitGroupTask extends MessageBase {

    public static class ViewTimeLimitTask extends MessageBase {
        @MessageField(name = "c_c")
        public int currentCount;

        @MessageField(name = "r_s")
        public int rewardStatus; // 1=进行中, 2=已完成, 3=已领奖

        @MessageField(name = "t_c")
        public int targetCount;

        @MessageField(name = "t_i")
        public int taskId;
    }

    @MessageField(name = "c_t")
    public long createTime;

    @MessageField(name = "r_s")
    public int rewardStatus; // 1=进行中, 2=已完成, 3=已领奖

    @MessageField(name = "t_t")
    public int taskType; // 1=泰坦计划, 2=解救蕾拉, 3=救治蕾拉

    @MessageField(name = "t_l")
    public List<ViewTimeLimitTask> tasks = new ArrayList<ViewTimeLimitTask>();
}
