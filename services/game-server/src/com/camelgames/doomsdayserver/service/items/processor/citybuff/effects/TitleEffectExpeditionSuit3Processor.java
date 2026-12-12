package com.camelgames.doomsdayserver.service.items.processor.citybuff.effects;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsTitleSkinProcessor;
import com.camelgames.tools.Time;

public class TitleEffectExpeditionSuit3Processor extends AbsTitleSkinProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemTitleSuitEffect3;
    }

    @Override
    protected long getExpireTime(int gid, int level, int count, Object... params) {
    	ItemConf itemConf = ItemConfManager.getInstance().getItemConf(GlobalType.itemTitleSuitEffect3.id());
    	ItemLevelConf itemLevelConf = itemConf.getLevelConf(0);
        return itemLevelConf.getDuration() * Time.Second;
    }
}
