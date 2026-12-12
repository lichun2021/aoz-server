package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.ForbidWarChat;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.rpc.RPCErrorType;

public class ForbidWarChatService {

    public static ForbidWarChatService instance = new ForbidWarChatService();

    public void createForbid(ForbidWarChat forbid) {
        AccountService.instance.getStorageManager().create(forbid);
    }

    public void updateForbid(ForbidWarChat forbid) {
        AccountService.instance.getStorageManager().update(forbid);
    }

    public ForbidWarChat findForbid(long allianceId, long warId, int warType) {
        List<ForbidWarChat> list = AccountService.instance.getStorageManager().query(ForbidWarChat.class, allianceId);
        for (ForbidWarChat l : list) {
            if (l.getWarId() == warId && l.getWarType() == warType) {
                return l;
            }
        }
        return null;
    }

    public void checkForbid(UserInfo user, Long warId, int warType) {
        Assertion.notNull(warId, RPCErrorType.ErrorDataError, "user %d war finish", user.getId());
        ForbidWarChat forbid = this.findForbid(user.getAllianceId(), warId, warType);
        if (forbid == null || forbid.getWarStatus() == 0) {
            return;
        }
        Assertion.isTrue(AllianceService.instance.isAllianceLeader(user.getId()), RPCErrorType.ErrorForbidWarChat, "user %d not leader", user.getId());
    }

}
