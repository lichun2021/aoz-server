package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserBindIDCard;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUserIdCardCheck;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.utils.IdentityCheckUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.internalrpc.RPCSSOCheckUserBindIDCard;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

public class UserBindIDCardService {
    public static UserBindIDCardService instance;
    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserBindIDCardService() {
        instance = this;
    }

    public UserBindIDCard getOrCreateUserBindIDCard(long userId) {
        UserBindIDCard bindCard = getUserBindIDCard(userId);
        if (bindCard == null) {
            bindCard = new UserBindIDCard();
            bindCard.setId(userId);
            createBindIDCard(bindCard);
        }
        return bindCard;
    }

    public UserBindIDCard getUserBindIDCard(long userId) {
        UserBindIDCard bindCard = storageManager.getCross(UserBindIDCard.class, userId);
        return bindCard;
    }

    private void createBindIDCard(UserBindIDCard bindCard) {
        storageManager.create(bindCard);
    }

    public void update(UserBindIDCard bindCard) {
        storageManager.update(bindCard);
    }

    
    public void checkAndSetBind(UserInfo user, int status, String pi) {
        if (status > 0) {
            UserBindIDCard bindCard = this.getUserBindIDCard(user.getId());
            if (bindCard != null && bindCard.getBind() != status) {
                bindCard.setBind(status);
                this.update(bindCard);

                CommonResponse.getUpdate(user.getId()).bindIdCardShowPanel = this.showUserBindIDCardPanel(user.getId());
            }
        }
        if (!Strings.isNullOrEmpty(pi) && user != null && user.isLocalUser() && Strings.isNullOrEmpty(user.getPi())) {
            user.setPi(pi);
            AccountService.instance.updateOnly(user);

            WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
            worldUser.setPi(user.getPi());
            worldUser.update();
        }
    }

    public void processLogin(UserInfo user) {
        if (user.isShowBindIDCardPanelClient()) {
            this.getOrCreateUserBindIDCard(user.getId());
        }
    }

    public float getResourceReduceRate(UserInfo user, int buildingGid) {
        if (GlobalType.isCityMagicCrystalOre(buildingGid)) {
            return 0f;
        }
        if (user.isShowBindIDCardPanelClient()) {
            List<Integer> gainList = GlobalConf.instance.getBindIDCardTimeLimit();
            if (gainList.size() > 0) {
                UserBindIDCard bindCard = this.getUserBindIDCard(user.getId());
                if (bindCard == null) {
                    return 0f;
                }
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
                int onlineTime = worldUser == null ? 0 : worldUser.getDayOnlineTime();
                if (onlineTime > 0 && bindCard.getBind() != UserBindIDCard.status_old) {
                    int timeHour = (onlineTime) / (3600);
                    if (timeHour > gainList.get(0)) {
                        float value = gainList.get(1) / ConstantConfig.base_percent_value;
                        if (value > 1f) {
                            value = 1f;
                        }
                        return value;
                    }
                }
            }
        }
        return 0f;
    }

    public int showUserBindIDCardPanel(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (Strings.isNullOrEmpty(ValveManager.instance.getBindIdCardUrl())) {
            return 0;
        }
        int cityLvl = CityService.instance.getCityLevel(user.getId());
        if (cityLvl >= ValveManager.instance.getIdentityAuthLvl() && user.isShowBindIDCardPanelClient()) {
            UserBindIDCard bindCard = this.getUserBindIDCard(user.getId());
            if (bindCard == null || bindCard.getBind() != UserBindIDCard.status_old) {
                return 1;
            }
        }
        return 0;
    }
    
    public RPCUserIdCardCheck.Response bindIDCardNumber(UserInfo userInfo, String name, String idCardNumber) {
        RPCUserIdCardCheck.Response response = new RPCUserIdCardCheck.Response();
        if (!IdentityCheckUtil.isValidatedAllIdcard(idCardNumber)) {
            LoggerService.debug("user " + userInfo.getId() + " bind IDCard from sso server number " + idCardNumber + " name " + name + "  error: invalid card number");
            response.status = RPCErrorType.ErrorIdCardNumberErr.id();
            return response;
        }
        UserBindIDCard bindCard = this.getOrCreateUserBindIDCard(userInfo.getId());
        if (!GameUtility.isIntTimeSameDate(bindCard.getBindTime(), Time.nowInt())) {
            bindCard.setCount(0);
        }
        if (bindCard.getCount() >= GlobalConf.instance.getIDCardBindDailyLimit()) {
            response.status = RPCErrorType.ErrorIdCardDailyLimit.id();
        } else {

            bindCard.setCardNumber(idCardNumber);
            bindCard.setName(name);
            RPCSSOCheckUserBindIDCard.Request request = new RPCSSOCheckUserBindIDCard.Request();
            request.userId = userInfo.getId();
            request.name = name;
            request.cardNumber = idCardNumber;
            try {
                RPCSSOCheckUserBindIDCard.Response ssoResponse = SSOService.instance.callSSO(request, RPCSSOCheckUserBindIDCard.Response.class);
                if (ssoResponse.success) {
                    bindCard.setBind(ssoResponse.status);
                    bindCard.setCheck(true);
                    bindCard.setBindTime(Time.nowInt());
                    bindCard.setCount(bindCard.getCount() + 1);
                    UserBindIDCardService.instance.update(bindCard);
                    response.status = 0;
                    CommonResponse.getMessage(userInfo.getId()).getUpdate().userInfo = ViewService.instance.createUserInfoView(userInfo.getId());
                    CommonResponse.getUpdate(userInfo.getId()).bindIdCardShowPanel = this.showUserBindIDCardPanel(userInfo.getId());
                }
            } catch (RPCError e) {
                LoggerService.debug("user " + userInfo.getId() + " bind IDCard from sso server number " + idCardNumber + " name " + name + "  error:" + e.getCode());
                if (e.getCode() == RPCErrorType.ErrorIdCardInUsed.id() || e.getCode() == RPCErrorType.ErrorIdCardNameNotMatch.id()) {
                    bindCard.setBindTime(Time.nowInt());
                    bindCard.setCount(bindCard.getCount() + 1);
                    UserBindIDCardService.instance.update(bindCard);
                    response.status = e.getCode();
                } else {
                    throw e;
                }
            }
        }
        return response;
    }

}
