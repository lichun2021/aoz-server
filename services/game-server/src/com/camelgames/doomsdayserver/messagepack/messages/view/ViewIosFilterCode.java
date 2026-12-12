package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewIosFilterCode extends MessageBase {

    @MessageField(name = "f_c")
    public List<String> filterCodes = Lists.newArrayList();

    public void addFilter(String filterStr) {
        if (filterCodes.contains(filterStr))
            return;
        filterCodes.add(filterStr);
    }

}
