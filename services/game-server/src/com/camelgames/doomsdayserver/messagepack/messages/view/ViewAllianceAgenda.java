package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceAgenda extends MessageBase {
    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "ti")
    public String title;

    @MessageField(name = "c")
    public String content;
    
    @MessageField(name = "ti1")
    public String title1;//翻译后的

    @MessageField(name = "c1")
    public String content1;

    @MessageField(name = "t_l")
    public Integer timeLeft; //倒计时

    @MessageField(name = "i_s")
    public Boolean isNew; //是否已经阅读

    @MessageField(name = "n_off")
    public Boolean needOfflineMsg; //是否需要离线消息
    
    @MessageField(name = "istop")
    public Boolean istop;//是否是置顶日程
}
