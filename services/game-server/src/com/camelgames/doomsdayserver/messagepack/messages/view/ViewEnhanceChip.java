package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @Title: ViewEnhanceChip
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.view.ViewEnhanceChip.java
 * @Description: 强化芯片消息
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-09-22
 */
public class ViewEnhanceChip extends MessageBase {

    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "level")
    public Integer level;
}
