package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.io.Serializable;
import java.util.List;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStatueBuff.ViewStatueBuffJson;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStatueSkill.ViewStatueSkillJson;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewStatue extends MessageBase implements ArrayView {

    @MessageField(name = "st")
    public Integer soliderType;
    @MessageField(name = "s")
    public Integer state; // 0:未激活 1:激活
    @MessageField(name = "tp")
    public Integer totalPower;
    @MessageField(name = "buff")
    public List<ViewStatueBuff> buffs = Lists.newArrayList();
    @MessageField(name = "skill")
    public List<ViewStatueSkill> skills = Lists.newArrayList();
    @MessageField(name = "tl")
    public Integer totalLvl;

    @Override
    public Object getUniqueKey() {
        return soliderType;
    }

    public static class ViewStatueJson implements Serializable {

        private static final long serialVersionUID = 1l;

        @JSONField(name = "v1")
        public Integer soliderType;
        @JSONField(name = "v2")
        public Integer state; // 0:未激活 1:激活
        @JSONField(name = "v3")
        public Integer totalPower;
        @JSONField(name = "v4")
        public List<ViewStatueBuffJson> buffs = Lists.newArrayList();
        @JSONField(name = "v5")
        public List<ViewStatueSkillJson> skills = Lists.newArrayList();
        @JSONField(name = "v6")
        public Integer totalLvl;

    }

}
