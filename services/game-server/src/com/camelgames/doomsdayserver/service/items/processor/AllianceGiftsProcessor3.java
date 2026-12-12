package com.camelgames.doomsdayserver.service.items.processor;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.UserPackageGiftType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.UserPackageGiftService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public final class AllianceGiftsProcessor3 extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user must have alliance");
        
        List<Reward> rewards = Lists.newArrayList();
        List<Integer> list = GameUtility.convertStringToList(lvlConf.getEffectValue2().replace(";", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 2) {
            Reward reward = new Reward(list.get(index), 0, list.get(index + 1));
            rewards.add(reward);
        }
        if(user.hasAlliance()){
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
            for (AllianceMember member : members) {
                for (int i = 0; i < count; i++) {
                    UserPackageGiftService.instance.createPackageGift(user.getId(),UserPackageGiftType.UseItem,member.getUserId(),AccountExtService.instance.getAnonymousSendPackageGift(user.getId()),rewards,String.valueOf(gid),level);
                }
            }
        }
        return rewards;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemAllianceGifts3;
    }

}
