package com.camelgames.doomsdayserver.messagepack.messages.view.actcollectionfornewuser;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewActCollectionSubConf extends MessageBase {
    @MessageField(name="t", comments = "标题")
    public String tile;


    @MessageField(name = "aid", comments = "活动id")
    public long id;

    @MessageField(name = "icon", comments = "活动icon")
    public String icon;


    @MessageField(name="rwds", comments = "子任务对应奖励")
    public List<Reward> rwds;

    @MessageField(name= "s_t", comments = "活动开始时间戳:服务器时间的秒值,没有此值标识活动不再启动中")
    public Integer startTimeSec;

    @MessageField(name= "e_t", comments = "活动结束时间戳:服务器时间的秒值,没有此值标识活动不再启动中")
    public Integer endTimeSec;


    @MessageField(name = "ty", comments = "活动类型")
    public Integer type;

    @MessageField(name = "s", comments = "完成状态")
    public Integer state;

    @MessageField(name= "m_c_l", comments = "主城限制等级")
    public int minCityLv;

    @MessageField(name="s_a_r_p", comments = "具体子任务的红点:0:没有,1:有")
    public Integer subActRedPoint;

}
