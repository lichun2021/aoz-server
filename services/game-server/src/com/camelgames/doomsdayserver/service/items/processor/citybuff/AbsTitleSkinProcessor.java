package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public abstract class AbsTitleSkinProcessor extends AbsSkinProcessor {

    @Override
    protected boolean isTargetGid(int gid) {
        return GlobalType.isTitleSkin(gid);
    }

    @Override
    protected void onUsed(UserInfo user) {
        CityService.instance.refreshUserEffects(user);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (ext != null) {
            if (!ext.isSkinRemind()) {
                ext.setSkinRemind(true);
                AccountExtService.instance.update(ext);
            }
        }
        CommonResponse.getUpdate(user.getId()).skinRemind = true;
        MapNodeManager.getInstance().syncCityNodeView(user);
        CityService.instance.syncEnterWildMap(user.getId());
    }
}
