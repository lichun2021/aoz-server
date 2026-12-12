package com.camelgames.doomsdayserver.bean.items;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDiamond;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "diamond_i")
public class DiamondInfo extends AbsItem {

    private static final long serialVersionUID = -6884505732644060516L;

    public final transient String EntryTableName = "diamond_info";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public ViewDiamond toView() {
        ViewDiamond diamond = new ViewDiamond();
        diamond.id = this.id;
        diamond.gid = this.gid;
        diamond.level = this.level;
        diamond.count = this.count;
        return diamond;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
