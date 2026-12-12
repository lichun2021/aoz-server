package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewNewBattlePassTask extends MessageBase {
    /**
     * 任务ID
     */
    @MessageField(name = "id")
    public int id;

    /**
     * 组id
     */
    @MessageField(name = "gid")
    public int groupId;
    
    /**
     * 任务类型type
     */
    @MessageField(name = "r_t")
    public int requireType;

    /**
     * 任务类型gid
     */
    @MessageField(name = "t_g")
    public int targetGid;
    
    /**
     * 任务类型level
     */
    @MessageField(name = "t_l")
    public int targetLevel;
    
    /**
     * 任务完成进度
     */
    @MessageField(name = "pr")
    public int progress;

    /**
     * 任务的目标
     */
    @MessageField(name = "target")
    public int target;

    /**
     * 任务是否完成
     */
    @MessageField(name = "f")
    public boolean finish;
    
    /**
     * 奖励1是否可以领取
     */
    @MessageField(name = "c_r")
    public boolean commonReward;
    /**
     * 奖励2是否可以领取
     */
    @MessageField(name = "s_r")
    public boolean seniorReward;
    
    /**
     * 组标题
     */
    @MessageField(name = "g_t")
    public String groupTitleId;
    /**
     * 任务标题
     */
    @MessageField(name = "t_n")
    public String taskName;
    /**
     * 任务描述
     */
    @MessageField(name = "t_c")
    public String taskContent;
    /**
     * 初级奖励
     */
    @MessageField(name = "c_rd")
    public List<Reward> reward_1;
    /**
     * 高级奖励
     */
    @MessageField(name = "s_rd")
    public List<Reward> reward_2;
}
