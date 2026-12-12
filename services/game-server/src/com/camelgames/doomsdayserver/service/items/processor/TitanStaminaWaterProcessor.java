package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class TitanStaminaWaterProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        int type = Integer.parseInt(params[0].toString());
        Titan titan = TitanService.instance.getTitan(userId, type);
        
        Assertion.isTrue(titan != null && titan.getStatus() == TitanStatus.active, RPCErrorType.ErrorPetXpCardLimit, "user %d titan not active", user.getId());
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        int grow = conf.getEffectValue1() * count;  
        
        TitanLog titanLog = new TitanLog();
        titanLog.setBeforeStamina(titan.getStamina());
        titan.setStamina(titan.getStamina() + grow);
        titanLog.setAfterStamina(titan.getStamina());
        
        titanLog.setName("titan_add_stamina");
        titanLog.setUserId(user.getId());
        titanLog.setGid(titan.getGid());
        titanLog.setType(titan.getType());
        titanLog.setOperateTime(Time.nowInt());
        TitanService.instance.createTitanLog(titanLog);
        
        TitanService.instance.updateTitan(titan);
        
        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemTitanStaminaWater;
    }

}
