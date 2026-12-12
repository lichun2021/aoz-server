package com.camelgames.doomsdayserver.service.items.processor.box;

import com.camelgames.doomsdayserver.configs.GlobalType;

/**
 * @ClassName FireworksCardProcessor
 * @BelongPackage com.camelgames.doomsdayserver.service.items.processor.box
 * @Description: 烟花卡道具使用后处理逻辑
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/6/20
 * @Version V1.1.0
 */
public class FireworksCardProcessor extends AbsBoxProcessor{
    @Override
    public GlobalType type() {
        return GlobalType.fireworksCard;
    }
}
