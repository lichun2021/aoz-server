package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleUpdataUserData extends MessageBase {

    @MessageField(name = "brs")
    public List<ViewMail> battleReports; // 战报邮件

    @MessageField(name = "chats")
    public List<ViewChat> chats; // 聊天

    @MessageField(name = "spy_result")
    public List<ViewMail> spyResult; // 聊天

    @MessageField(name = "army")
    public List<Integer> army; // 空闲的士兵

    @MessageField(name = "wd")
    public List<Integer> wounded;// 伤兵

    @MessageField(name = "trm")
    public List<Integer> treatment;// 正在治疗的士兵

    @MessageField(name = "tr_t")
    public Integer treatmentTime; // 治疗剩余时间

    @MessageField(name = "v_tr")
    public ViewAlliBattleUserTroop usertroops;

    @MessageField(name = "blt")
    public Integer battleLeftTime; // 距离战斗开始时间 ,负数代表还有多少时间开始,正数代表还有多少时间结束

    @MessageField(name = "p_sc")
    public Integer personalScore; // 个人积分

    @MessageField(name = "t_sc")
    public Integer teamScore; // 团队积分

    @MessageField(name = "k_sc")
    public Integer killScore;// 杀敌积分

    @MessageField(name = "bhm")
    public Integer backHomeMojo; // 0:免费 100:付费

}
