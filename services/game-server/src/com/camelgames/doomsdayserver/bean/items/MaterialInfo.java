package com.camelgames.doomsdayserver.bean.items;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMaterial;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "material_i")
public class MaterialInfo extends AbsItem {

    private static final long serialVersionUID = -6884505732644060526L;

    public final transient String EntryTableName = "material_info";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public ViewMaterial toView() {
        ViewMaterial equip = new ViewMaterial();
        equip.id = this.id;
        equip.gid = this.gid;
        equip.rank = this.level;
        equip.count = this.count;
        return equip;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
