package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewZombiePetSkill extends MessageBase implements ArrayView {

    @MessageField(name = "gid", comments = "技能gid")
    public Integer gid;

    @MessageField(name = "p_gid", comments = "宝宝的gid")
    public Integer petGid;

    @MessageField(name = "lv", comments = "技能等级")
    public Integer level;

    @MessageField(name = "s", comments = "技能的状态,0表示被动技能，1表示可以使用，2表示cd状态")
    public Integer status;

    @MessageField(name = "ft", comments = "当status=2(cd状态)的时候有效，表示cd的结束时间,其余状态直接忽略")
    public Integer finishTime;

    @Override
    public Object getUniqueKey() {
        return gid + "_" + petGid;
    }

}
