package com.camelgames.doomsdayserver.merge.service.modifier;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.bean.UserTech;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.storage.EntryObject;

public class EquipModifer extends EntryModifier {
    ConcurrentHashMap<Long, Long> equipIdMap = new ConcurrentHashMap<Long, Long>();
    private long lastequipId = 0;

    
    @Override
    public EntryObject before(EntryObject entry) {
        if(entry ==null){
            return null;
        }
        if (entry instanceof EquipInfo) {
            lastequipId = ((EquipInfo) entry).getId();
        } else if (entry instanceof UserTech) {
            List<Long> equips = ((UserTech) entry).getWears();
            for (int i = 0; i < equips.size(); i++) {
                if (equipIdMap.containsKey(equips.get(i))) {
                    equips.set(i, equipIdMap.get(equips.get(i)));                 
                }
            }
            ((UserTech) entry).setWears(equips);
        }
        return entry;
    }

    @Override
    public void after(EntryObject entry) {
        if (lastequipId > 0 && entry instanceof EquipInfo) {
            equipIdMap.put(lastequipId, ((EquipInfo) entry).getId());
            lastequipId = 0;
        }

    }

    @Override
    public void init(MergeParams params) {
        // TODO Auto-generated method stub
        
    }

}
