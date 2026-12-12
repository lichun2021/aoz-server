package com.camelgames.doomsdayserver.service.items.processor.box;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ArmamentDetailsConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.rpc.RPCErrorType;

public class ItemArmamentExchangeProcessor extends AbsBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.armamentExchangeBox;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
    	 UserInfo user = AccountService.instance.getUserInfo(userId);
         int exchangeGid = Integer.parseInt(params[0].toString());
         
         ArmamentDetailsConf conf = ConfigManager.getInstance().getArmamentDetailsConfMap().get(exchangeGid);
         
         Assertion.isTrue(conf != null , RPCErrorType.ErrorDataError, "user %d ItemArmamentExchangeProcessor conf is null gid %d", user.getId(),exchangeGid);
         
         ArmamentService.instance.addArmament(userId, exchangeGid, false);
         
         boolean change = ArmamentService.instance.checkArmamentSlots(userId);
         
         int result = change ? 2 : 1;//1是放入军备库  2是自动装备

         return result;
    }

}
