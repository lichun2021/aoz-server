package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.io.Serializable;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewStatueSkill extends MessageBase {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "s")
    public Integer state;

    public static class ViewStatueSkillJson implements Serializable {

        private static final long serialVersionUID = 1l;

        @JSONField(name = "v1")
        public Integer gid;
        @JSONField(name = "v2")
        public Integer state;

    }

}
