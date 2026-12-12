package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingRequest;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamUserSimple;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewUpdate extends ViewUser {

    @MessageField(name = "t_r_r_o", comments = "客户端更新team信息,添加:true,此时同步设置下字段,删除:false,无下面字段设置值")
    public Boolean teamRacingTeamOption;

    @MessageField(name = "t_r_t", comments = "用于通知客户端更新team的对象")
    public ViewTeamRacingTeam viewTeamRacingTeam;

    @MessageField(name = "t_r_a_u_l", comments = "申请我的队伍的组队申请列表,用于推送")
    public List<ViewTeamUserSimple> applyMyTeamUsers;

    @MessageField(name = "t_r_m_a_l", comments = "我的组队申请列表,用于推送")
    public List<ViewTeamRacingRequest> myApplyLists;

    @MessageField(name = "g_f_t", comments = "送花推送")
    public List<ViewGiveFlowerTicker> giveFlowerTicker;
}
