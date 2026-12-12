package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTopicSimple extends MessageBase implements ArrayView {

    @MessageField(name = "tid")
    public long id;

    @MessageField(name = "il")
    public Boolean isLiked; // 是否赞过

    @MessageField(name = "ln")
    public Integer likeNum; // 被赞次数

    // @MessageField(name = "iul")
    // public Boolean isUnliked; // 是否被踩过
    //
    // @MessageField(name = "uln")
    // public Integer unlikeNum; // 被踩次数

    @MessageField(name = "cn")
    public Integer commentNum; // 评论数量

    @MessageField(name = "lct")
    public Integer lastCommentTime;

    @MessageField(name = "fo")
    public Integer follow; // 1:关注, 0或者nil不关注

    @MessageField(name = "fn")
    public Integer followNum; // 关注数量

    @Override
    public Object getUniqueKey() {
        return id;
    }

}