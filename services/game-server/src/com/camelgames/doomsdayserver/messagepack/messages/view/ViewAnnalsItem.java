package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * 年报内容项
 */
public class ViewAnnalsItem extends MessageBase {
    @MessageField(name = "order")
    public Integer order;
    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "title")
    public String title;
    @MessageField(name = "text")
    public String text;
    @MessageField(name = "v0")
    public String v0;
    @MessageField(name = "v1")
    public String v1;
    @MessageField(name = "v2")
    public String v2;
    @MessageField(name = "v3")
    public String v3;
    @MessageField(name = "v4")
    public String v4;
    @MessageField(name = "v5")
    public String v5;
    @MessageField(name = "ext0")
    public String ext0;
    @MessageField(name = "ext1")
    public String ext1;
    @MessageField(name = "ext2")
    public String ext2;
}
