package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewAuctionItem extends MessageBase {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "g")
    public Integer gid;

    @MessageField(name = "l")
    public List<Reward> rewards = Lists.newArrayList();

    @MessageField(name = "b_p")
    public Integer buyoutPrice;

    @MessageField(name = "curr_p")
    public Integer currentPrice; //当前最高价
    
    @MessageField(name = "m_p_t")
    public Integer myPriceType;//自己出价类型 0 未出价 1 当前最高价 2 自己出价被超越

    @MessageField(name = "e_t")
    public Integer endTime;//当前轮结束时间
    
    @MessageField(name = "is_end")
    public Boolean isEndTurn;//是否是最后一轮
    
    @MessageField(name = "min_add")
    public Integer minAdd;//最低加价
    
    @MessageField(name = "floor_price")
    public Integer floorPrice;
    
    @MessageField(name = "r_s")
    public Integer rewardSend;//1 wei已经发奖 0 没有卖出去

}
