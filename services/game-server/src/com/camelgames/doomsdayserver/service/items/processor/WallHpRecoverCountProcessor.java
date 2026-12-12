package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;

public class WallHpRecoverCountProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        int increaseHp = conf.getEffectValue1() * count;
        WallService.instance.recoverHp(userId, increaseHp);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemWallHpRecoverCount;
    }

}
