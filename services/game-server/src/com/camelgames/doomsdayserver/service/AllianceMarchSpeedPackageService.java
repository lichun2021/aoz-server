package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.AllianceMarchSpeedPackage;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNotifyNewMarchSpeedPackage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMarchSpeedPackageInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMarchSpeedPackageInfo.ViewMarchSpeedPackageUser;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class AllianceMarchSpeedPackageService {

    public static AllianceMarchSpeedPackageService instance;

    public AllianceMarchSpeedPackageService() {
        instance = this;
    }

    public void create(AllianceMarchSpeedPackage marchSpeedPackage) {
        GameStorageManager.getInstance().create(marchSpeedPackage);
    }

    public void delete(AllianceMarchSpeedPackage marchSpeedPackage) {
        GameStorageManager.getInstance().delete(marchSpeedPackage);
    }

    public void update(AllianceMarchSpeedPackage marchSpeedPackage) {
        GameStorageManager.getInstance().update(marchSpeedPackage);
    }

    public AllianceMarchSpeedPackage getAllianceMarchSpeedPackage(long id) {
        return GameStorageManager.getInstance().get(AllianceMarchSpeedPackage.class, id);
    }

    public ViewMarchSpeedPackageInfo giveMarchSpeedPackageReward(UserInfo user, long packageId, long packageUserId) {
        MapNodeManager.getInstance().lockUser(packageUserId);

        AllianceMarchSpeedPackage marchSpeedPackage = getAllianceMarchSpeedPackage(packageId);
        Assertion.notNull(marchSpeedPackage, RPCErrorType.ErrorDataError, "marchSpeed package not exists");
        Assertion.isTrue(!marchSpeedPackage.isExpire() && !marchSpeedPackage.isInvalid(), RPCErrorType.ErrorRedPacakgeExpire, "marchSpeed package ErrorMarchSpeedPacakgeExpire");
        Assertion.isTrue(marchSpeedPackage.hasLeft(), RPCErrorType.ErrorRedPacakgeNoLeft, "marchSpeed package ErrorMarchSpeedPacakgeNoLeft");
        Assertion.isTrue(!marchSpeedPackage.hasGot(user.getId()), RPCErrorType.ErrorRedPacakgeGot, "marchSpeed package ErrorMarchSpeedPacakgeGot");
        
        Reward reward = marchSpeedPackage.randomReward();
        
        RewardService.getInstance().giveReward(user, reward);
        marchSpeedPackage.setLeftCount(marchSpeedPackage.getLeftCount() - 1);
        marchSpeedPackage.addData(user.getId(),reward,Time.nowInt());
        
        this.update(marchSpeedPackage);
        ViewChatType chatType = getGiveChatType(marchSpeedPackage.getPackageGid());
        AllianceChat chatMsg = ChatService.instance.addAllianceGetMarchSpeedPackage(user, marchSpeedPackage, chatType);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        findAndSendNewNotice(user.getAllianceId(), user.getId(), marchSpeedPackage.getId());// -1是为了忽略当前条
        RequestContext.addRewardLogExtData("alliance_id", String.valueOf(user.getAllianceId()));
        return getMarchSpeedPackageInfo(user, packageId);
    }

    public ViewMarchSpeedPackageInfo getMarchSpeedPackageInfo(UserInfo user, long packageId) {
        AllianceMarchSpeedPackage marchSpeedPackage = getAllianceMarchSpeedPackage(packageId);
        Assertion.notNull(marchSpeedPackage, RPCErrorType.ErrorDataError, "marchSpeed package not exists");
        Assertion.isTrue(user.getAllianceId() == marchSpeedPackage.getAllianceId(), RPCErrorType.ErrorDataError, "user alliance is not equal marchSpeedPackage alliance");
        ViewMarchSpeedPackageInfo marchSpeedPackageInfo = new ViewMarchSpeedPackageInfo();
        marchSpeedPackageInfo.gotCount = marchSpeedPackage.getTotalCount() - marchSpeedPackage.getLeftCount();
        marchSpeedPackageInfo.totalCount = marchSpeedPackage.getTotalCount();
        marchSpeedPackageInfo.user = ViewService.instance.createSimplestUserInfoView(user.getId());
        marchSpeedPackageInfo.gotUsers = new ArrayList<ViewMarchSpeedPackageInfo.ViewMarchSpeedPackageUser>();
        for (int i = 0; i < marchSpeedPackage.getData().size() / 5; i++) {
            long userId = marchSpeedPackage.getData().get(i * 5);
            int gid = marchSpeedPackage.getData().get(i * 5 + 1).intValue();
            int level = marchSpeedPackage.getData().get(i * 5 + 2).intValue();
            int count = marchSpeedPackage.getData().get(i * 5 + 3).intValue();
            int time = marchSpeedPackage.getData().get(i * 5 + 4).intValue();
            
            ViewMarchSpeedPackageUser gotUser = new ViewMarchSpeedPackageUser();
            if (userId <= 0 || !WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            ViewUserSimple userSimple = ViewService.instance.createSimplestUserInfoView(userId);
            gotUser.allianceShortName = userSimple.allianceShortName;
            gotUser.time = time;
            gotUser.userId = userId;
            gotUser.icon = userSimple.icon;
            gotUser.customIcon = userSimple.customIcon;
            gotUser.userName = userSimple.name;
            gotUser.reward = new Reward(gid, level, count);
            marchSpeedPackageInfo.gotUsers.add(gotUser);
        }
        return marchSpeedPackageInfo;
    }

    public void sendMarchSpeedPackage(UserInfo user, int gid, int level, int count, String message) {
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "no alliance user can not share marchSpeed package");
        Assertion.isTrue(message.length() <= 500, RPCErrorType.ErrorDataError, "marchSpeed pacakge message is too long");
        message = BadWordManager.instance.removeInvalidWords(user.getId(), message);
        RewardService.getInstance().pay(user, gid, 1, level);
        AllianceMarchSpeedPackage marchSpeedPackage = new AllianceMarchSpeedPackage();
        marchSpeedPackage.setAllianceId(user.getAllianceId());
        marchSpeedPackage.setUserId(user.getId());
        marchSpeedPackage.setMessage(message);
        marchSpeedPackage.setFinishTime(Time.nowInt() + GlobalConf.instance.getMarchSpeedPackageTime());
        
        ItemLevelConf itemLevelConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
        marchSpeedPackage.setPackageGid(gid);
        marchSpeedPackage.setPackageLevel(level);
        marchSpeedPackage.setLeftCount(itemLevelConf.getEffectValue1());
        
        this.create(marchSpeedPackage);

        ViewChatType chatType = getSendChatType(gid);
        AllianceChat chatMsg = ChatService.instance.addAllianceMarchSpeedPackage(user, marchSpeedPackage,chatType);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        findAndSendNewNotice(user.getAllianceId(), user.getId(), -1);
        marchSpeedPackage.setChatId(chatMsg.getId());
        this.update(marchSpeedPackage);
        RequestContext.addRewardLogExtData("alliance_id", String.valueOf(user.getAllianceId()));
        RequestContext.addRewardLogExtData("marchSpeed_package_id", String.valueOf(marchSpeedPackage.getId()));
        OfflineMsgODManager.tryPushMarchSpeedPackageSendMsg(user.getAllianceId());
    }

    public void findAndSendNewNotice(long allianceId, final long userId, long exceptPackageId) {
        AllianceMarchSpeedPackage marchSpeedPackage = (AllianceMarchSpeedPackage) GameStorageManager.getInstance().getDbTool().getJdbcTemplate().query(
                "select * from " + AllianceMarchSpeedPackage.EntryTableName + " where alliance_id =? and finish_time>? and id <> ? and  data not like '%" + userId + "%' order by id ",
                new Object[] { allianceId, Time.nowInt(), exceptPackageId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                        while (rs.next()) {
                            AllianceMarchSpeedPackage marchSpeedPackage = new AllianceMarchSpeedPackage();
                            marchSpeedPackage.processRow(rs);
                            if (!marchSpeedPackage.hasGot(userId) && marchSpeedPackage.hasLeft()) {
                                return marchSpeedPackage;
                            }
                        }
                        return null;
                    }
                });

        if (marchSpeedPackage != null) {
            RPCNotifyNewMarchSpeedPackage.Response response = new RPCNotifyNewMarchSpeedPackage.Response();
            ViewService.instance.fillResponseMessage(response);
            response.packageId = marchSpeedPackage.getId();
            response.message = marchSpeedPackage.getMessage();
            response.user = ViewService.instance.createSimplestUserInfoView(marchSpeedPackage.getUserId());
            response.gid = marchSpeedPackage.getPackageGid();
            WorldMessageManager.instance.send(userId, response);
        }

    }
    
    public ViewChatType getSendChatType(int gid){
        GlobalType type = IdEnum.get(GlobalType.class, gid);
        switch (type) {
        case AllianceMarchSpeedGift:
            return ViewChatType.AllianceMarchSpeedPacakage;
        case AllianceMoveCityGift:
            return ViewChatType.AllianceMoveCityPacakage;
        case AllianceExpeditionGift:
            return ViewChatType.AllianceExpeditionGift;
        case AllianceCarnivalGift:
            return ViewChatType.AllianceCarnivalGift;
        case AllianceSpaceGift:
            return ViewChatType.AllianceSpaceGift;
        case AllianceLegendWarGift:
            return ViewChatType.AllianceLegendWarGift;
        case AllianceChrisTreeGift:
            return ViewChatType.AllianceChrisTreeGift;
        case AllianceInCityGift:
            return ViewChatType.AllianceInCityGift;
        case AllianceValleyWarGift:
            return ViewChatType.AllianceValleyWarGift;
        case AllianceValleyWarGift1:
            return ViewChatType.AllianceValleyWarGift1;
        case  AllianceTkWarGift:
            return ViewChatType.AllianceTkWarGift;
        case  AllianceTkWarGift2:
            return ViewChatType.AllianceTkWarGift2;
        case AllianceRWGift:
            return ViewChatType.AllianceRWGift;
        case AllianceSWGift1:
            return ViewChatType.AllianceSWGift;
            case AllianceUnrivaledMonthlyGift:
                return ViewChatType.UnrivaledMonthlyGift;
        default:
            return null;
        }
    }
    
    public ViewChatType getGiveChatType(int gid){
        GlobalType type = IdEnum.get(GlobalType.class, gid);
        switch (type) {
        case AllianceMarchSpeedGift:
            return ViewChatType.AlliancGeteMarchSpeedPacakage;
        case AllianceMoveCityGift:
            return ViewChatType.AlliancGetMoveCityPacakage;
        case AllianceExpeditionGift:
            return ViewChatType.AllianceGetExpeditionGift;
        case AllianceCarnivalGift:
            return ViewChatType.AllianceGetCarnivalGift;
        case AllianceSpaceGift:
            return ViewChatType.AllianceGetSpaceGift;
        case AllianceLegendWarGift:
            return ViewChatType.AllianceGetLegendWarGift;
        case AllianceChrisTreeGift:
            return ViewChatType.AllianceGetChrisTreeGift;
        case AllianceInCityGift:
            return ViewChatType.AllianceGetInCityGift;
        case AllianceValleyWarGift:
            return ViewChatType.AllianceGetValleyWarGift;
        case AllianceValleyWarGift1:
        	return ViewChatType.AllianceGetValleyWarGift1;
        case AllianceTkWarGift:
           return ViewChatType.AllianceGetTkWarGift;
        case AllianceTkWarGift2:
            return ViewChatType.AllianceGetTkWarGift2;
        case AllianceRWGift:
            return ViewChatType.AllianceGetRWGift;
        case AllianceSWGift1:
            return ViewChatType.AllianceGetSWGift;
            case AllianceUnrivaledMonthlyGift:
                return ViewChatType.UnrivaledMonthlyGetGift;
        default:
            return null;
        }
    }
}
