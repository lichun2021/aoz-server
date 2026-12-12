package com.camelgames.doomsdayserver.service;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class LoginChannelService {

    public static LoginChannelService instance = new LoginChannelService();

    public boolean isTaiQiChannel(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null) {
            return true;
        }
        return StringUtils.equals("camel_google_taiqi", user.getLoginChannel());
    }

}
