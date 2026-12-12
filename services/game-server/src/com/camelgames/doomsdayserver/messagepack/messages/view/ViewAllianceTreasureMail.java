package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceTreasureMail extends MessageBase {
    @MessageField(name="h_b", comments="联盟主城的加成gid")
    public int hallBoostGid;
    
    @MessageField(name="f_b", comments="联盟旗帜的加成gid")
    public int flagBoostGid; 
    
    @MessageField(name="g", comments="完成的个人奖励的充值档位")
    public long gold;
    
    @MessageField(name="m", comments="完成的联盟奖励的level")
    public int milestoneLevel;
    
    @MessageField(name = "a_n", comments = "联盟名")
    public String allianceName;
    
    @MessageField(name = "a_s_n", comments = "联盟缩写名")
    public String allianceShortName;
    
    @MessageField(name="t", comments="邮件标题")
    public String title;
    
    @MessageField(name="c", comments="邮件内容")
    public String content;
    
}
