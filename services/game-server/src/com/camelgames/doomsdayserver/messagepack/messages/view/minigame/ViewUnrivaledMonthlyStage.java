package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewUnrivaledMonthlyStage extends MessageBase {

    @MessageField(name = "l_i", comments = "关卡id")
    public int levelId;

    @MessageField(name = "e_l", comments = "强化等级")
    public int enhanceLevel;

    @MessageField(name = "cr", comments = "小队gid")
    public ViewUnrivaledMonthlyActivityCrew crew;

    @MessageField(name = "i_i", comments = "初始道具")
    public List<Integer> initItem;

    @MessageField(name = "p_r", comments = "拾取范围")
    public Integer pickRange;

    @MessageField(name = "m_s", comments = "移动速度")
    public Integer moveSpeed;

    @MessageField(name = "h_m_s", comments = "历史最高分数")
    public Integer historyMaxScore;
}
