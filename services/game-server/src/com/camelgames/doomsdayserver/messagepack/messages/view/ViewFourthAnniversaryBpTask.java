package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewFourthAnniversaryBpTask extends MessageBase implements ArrayView {
    @MessageField(name = "order", comments = "展示顺序")
    public int order;
    @MessageField(name = "id", comments = "任务ID")
    public int id;
    @MessageField(name = "curr_v", comments = "当前任务值")
    public int currVal;
    @MessageField(name = "t", comments = "任务目标值")
    public int target;
    @MessageField(name = "curr_f_c", comments = "当前完成次数")
    public int currFinishCount;
    @MessageField(name = "achieve_c", comments = "可完成次数")
    public int achieveCount;
    @MessageField(name = "s", comments = "奖励积分")
    public int score;
    @MessageField(name = "desc", comments = "任务描述")
    public String desc;
    @MessageField(name = "j_t", comments = "跳转类型")
    public int jumpType;
    @MessageField(name = "j", comments = "跳转")
    public int jump;

    @Override
    public Object getUniqueKey() {
        return id;
    }

}
