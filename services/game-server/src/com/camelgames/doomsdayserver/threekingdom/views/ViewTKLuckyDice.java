package com.camelgames.doomsdayserver.threekingdom.views;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTKLuckyDice extends MessageBase {
    @MessageField(name = "n", comments = "防守的位置标识")
    public Integer nodeId;

    @MessageField(name = "d_gid",comments = "骰子配置gid")
    public Integer diceGid;
    
    @MessageField(name = "dr_uid", comments = "哪个玩家掉落的")
    public Long dropUserId;
    
    @MessageField(name = "dr_time", comments = "掉落时间")
    public Long dropTime; 
    
    @MessageField(name = "op_uid", comments = "打开骰子的玩家id")
    public Long openUserId;

    @MessageField(name = "bu_gids", comments = "buffGid,对应buff配置gid")
    public List<Integer> buffGids;
    
    @MessageField(name = "s_b_gid",comments = "玩家选择的buffgid")
    public Integer selectBuffGid;
    
    @MessageField(name = "r_c", comments = "buff刷新次数")
    public Integer refreshCount;
}
