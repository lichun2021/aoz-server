package com.camelgames.doomsdayserver.service.items.processor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.PetStatus;
import com.camelgames.doomsdayserver.bean.Pet;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.PetService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;

public class PetStaminaWaterProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        Pet pet = PetService.instance.getPet(user.getId());
        Assertion.isTrue(pet != null && pet.getStatus() == PetStatus.active, RPCErrorType.ErrorPetXpCardLimit, "user %d pet not active", user.getId());

        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        int grow = conf.getEffectValue1() * count;

        RewardService.getInstance().giveReward(user, GlobalType.petStamina.id(), grow);

        return null;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemPetStaminaWater;
    }

}
