package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewGiveFlowerRecord extends MessageBase implements ArrayView {

    @MessageField(name = "v_u_s")
    public ViewUserSimple viewUserSimple;

    @MessageField(name = "id")
    public long id;

    @MessageField(name = "s_t")
    public long sendTime;

    @MessageField(name = "e_i")
    public int effectId;

    @MessageField(name = "co")
    public int count;

    @MessageField(name = "i_n")
    public Boolean isNew;

    @Override
    public Object getUniqueKey() {
        return this.id;
    }
}
