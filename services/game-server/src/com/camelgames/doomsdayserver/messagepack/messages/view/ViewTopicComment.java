package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewTopicComment extends MessageBase implements ArrayView {

    @MessageField(name = "cid")
    public long commentId;

    @MessageField(name = "tid")
    public long topicId;

    @MessageField(name = "sender")
    public ViewUserSimple sender;

    @MessageField(name = "c")
    public String content;// 原始内容

    @MessageField(name = "st")
    public int sendTime;

    @MessageField(name = "c2")
    public String content2;// 翻译内容

    @MessageField(name = "at_user")
    public String atUserName;

    @MessageField(name = "f")
    public Integer festival;
    
    @MessageField(name = "gif")
    public Integer gif;
    
    @MessageField(name = "emoji")
    public Integer emoji;

    @MessageField(name = "text_id")
    public long textId;

    @Override
    public Object getUniqueKey() {
        return this.commentId;
    }

}
