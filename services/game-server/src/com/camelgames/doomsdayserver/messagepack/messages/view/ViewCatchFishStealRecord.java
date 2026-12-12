package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
/**
 * 偷鱼的记录
 * 
 * 
 * @author liming
 * @date   2022-06-16 11:46
 */
public class ViewCatchFishStealRecord extends MessageBase {

    @MessageField(name = "sid", comments = "对方服务器ID")
    public int serverId;
    @MessageField(name = "n", comments = "对方角色名")
    public String name;
    @MessageField(name = "a_s_n", comments = "对方联盟缩写名")
    public String alliShortName;
    @MessageField(name = "a_n", comments = "联盟名字")
    public String allianceName;
    @MessageField(name = "s", comments = "被偷的积分")
    public int score;
    @MessageField(name = "f_n", comments = "被偷鱼的数量")
    public int fishNum;
    @MessageField(name = "t", comments = "偷鱼时间")
    public long time;
}
