package com.camelgames.doomsdayserver.merge.service.modifier;

import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.storage.EntryObject;

public abstract class EntryModifier {
    
    abstract public void init(MergeParams params);
    abstract public EntryObject before(EntryObject entry);
    abstract public void after(EntryObject entry);	
}
