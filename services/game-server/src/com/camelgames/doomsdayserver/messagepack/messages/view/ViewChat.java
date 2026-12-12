package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewChat extends MessageBase implements ArrayView {

    @MessageField(name = "cid")
    public long id;

    @MessageField(name = "sender")
    public ViewUserSimple sender;

    @MessageField(name = "msg")
    public String message; // 原始内容

    @MessageField(name = "msg2")
    public String message2;// 翻译内容

    @MessageField(name = "time")
    public int sendTime;

    @MessageField(name = "aid")
    public Long allianceId;

    @MessageField(name = "tid", comments = "组队聊天的队伍Id")
    public Long teamId;

    @MessageField(name = "ed")
    public MessageBase extData;

    @MessageField(name = "t")
    public int type;

    @MessageField(name = "at_user")
    public String atUserName;

    @MessageField(name = "draw_id")
    public Long drawId;

    @MessageField(name = "abr")
    public Long alliBattleReportId;// 跨服战战斗录像

    @MessageField(name = "f")
    public Integer festival;

    @MessageField(name = "rp_st")
    public Integer redPackageStatus; // 3己领，2过期，1全领完了，0可领

    @MessageField(name = "rp_id")
    public Long redPackageId; // 红包id

    @MessageField(name = "s")
    public String sharePos;
    
    @MessageField(name = "abct")
    public Integer alliBattleCommandType;

    @MessageField(name = "gif")
    public Integer gif;

    @MessageField(name = "c_p")
    public Integer cityWarPoint;
    
    @MessageField(name = "emoji")
    public Integer emoji;
    
    @Override
    public Object getUniqueKey() {
        return id;
    }

    public boolean isCk() {
        return this.type == ViewChatType.CrossKingdomWarMessage.id() || this.type == ViewChatType.CrossKingdomWarMessageShare.id();
    }

}
