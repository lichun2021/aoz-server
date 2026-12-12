package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewTopic extends MessageBase implements ArrayView {

    @MessageField(name = "tid")
    public long id;

    @MessageField(name = "sender")
    public ViewUserSimple sender;

    @MessageField(name = "t")
    public String title; // 原始标题

    @MessageField(name = "text_id")
    public long textId;
    
    @MessageField(name = "c")
    public String content;// 原始内容

    @MessageField(name = "c2")
    public String content2;// 翻译内容

    @MessageField(name = "st")
    public int sendTime; // 发送时间

    @MessageField(name = "il")
    public boolean isLiked; // 是否赞过

    @MessageField(name = "ln")
    public int likeNum; // 被赞次数

    // @MessageField(name = "iul")
    // public boolean isUnliked; // 是否被踩过
    //
    // @MessageField(name = "uln")
    // public int unlikeNum; // 被踩次数

    @MessageField(name = "cn")
    public int commentNum; // 评论数量

    @MessageField(name = "share")
    public boolean isShare; // true :在世界和个人面板下， false：只在个人面板下

    @MessageField(name = "lct")
    public int lastCommentTime;

    @MessageField(name = "fo")
    public Integer follow; // 1:关注, 0或者nil不关注

    @MessageField(name = "fn")
    public Integer followNum; // 关注数量

    @MessageField(name = "t_t")
    public Integer topicType; // 1. 正常的世界频道聊天 2.抽奖分享 3.战报分享, 4.分享的跨服战战报录像ID

    @MessageField(name = "draw_id")
    public Long drawId;

    @MessageField(name = "abr")
    public Long alliBattleReportId;// 跨服战战斗录像

    @MessageField(name = "ed")
    public MessageBase extData;

    @MessageField(name = "f")
    public Integer festival;

    @MessageField(name = "ti")
    public Integer ticker;
    
    @MessageField(name = "bcs")
    public Integer battleChatSvr;

    @MessageField(name = "bcf")
    public Integer battleChatFollow;
    
    @MessageField(name = "ncm")
    public Integer newCommentNum; // 未读评论数量
    
    @MessageField(name = "gif")
    public Integer gif;

    @MessageField(name = "c_p")
    public Integer cityWarPoint;
    
    @MessageField(name = "p_p_id")
    public Integer presidentPackageId;
    
    @MessageField(name = "pp_st")
    public Integer presidentPackageStatus; // 3己领，2过期，1全领完了，0可领
    
    @MessageField(name = "pp_gid")
    public Integer presidentPackageGid; // 用于区分总统红包和新增荣耀红包
    
    @MessageField(name = "emoji")
    public Integer emoji;
    
    @MessageField(name = "cate")
    public Integer cate;
    
    @Override
    public Object getUniqueKey() {
        return id;
    }

}
