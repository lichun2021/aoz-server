package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewZombieHospital extends MessageBase implements ArrayView {

    @MessageField(name = "wounded")
    public List<Integer> wounded = Lists.newArrayList();
    
    @MessageField(name = "f_max")
    public int fluidMax;//培养液上限

    @Override
    public Object getUniqueKey() {
        return null;
    }

}
