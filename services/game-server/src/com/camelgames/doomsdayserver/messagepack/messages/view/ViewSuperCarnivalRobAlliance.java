package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuperCarnivalRobAlliance extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "s_name")
    public String shortName;
    @MessageField(name = "name")
    public String name;
    @MessageField(name = "f_i")
    public int flagIcon;
    @MessageField(name = "flag")
    public String flag;
    
    @MessageField(name = "server_id")
    public int serverId;
    @MessageField(name = "rank")
    public int rank;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
    @MessageField(name = "def_a_sn",comments = "被占领状态下才有此值")
    public String defAlliShortName;
    @MessageField(name = "r_s",comments = "此联盟已经掠夺的积分")
    public Long robScore;
    @MessageField(name = "status")
    public Integer buildingStatus;
    @MessageField(name = "w_s_t")
    public Long warStartTime;
    @MessageField(name = "s_a_t", comments = "主殿玩法设置的进攻时间")
    public Long startAttackTime;
    
}