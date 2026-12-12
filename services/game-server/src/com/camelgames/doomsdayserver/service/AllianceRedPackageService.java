package com.camelgames.doomsdayserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.AllianceRedPackage;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNotifyNewRedPackage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRedPackageInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRedPackageInfo.ViewRedPackageUser;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class AllianceRedPackageService {

    public static AllianceRedPackageService instance;

    public AllianceRedPackageService() {
        instance = this;
    }

    public void create(AllianceRedPackage redPackage) {
        GameStorageManager.getInstance().create(redPackage);
    }

    public void delete(AllianceRedPackage redPackage) {
        GameStorageManager.getInstance().delete(redPackage);
    }

    public void update(AllianceRedPackage redPackage) {
        GameStorageManager.getInstance().update(redPackage);
    }

    public AllianceRedPackage getAllianceRedPackage(long id) {
        return GameStorageManager.getInstance().get(AllianceRedPackage.class, id);
    }

    public ViewRedPackageInfo giveRedPackageReward(UserInfo user, long packageId, long packageUserId) {
        MapNodeManager.getInstance().lockUser(packageUserId);

        AllianceRedPackage redPackage = getAllianceRedPackage(packageId);
        Assertion.notNull(redPackage, RPCErrorType.ErrorDataError, "red package not exists");
        Assertion.isTrue(!redPackage.isExpire() && !redPackage.isInvalid(), RPCErrorType.ErrorRedPacakgeExpire, "red package ErrorRedPacakgeExpire");
        Assertion.isTrue(redPackage.hasLeft(), RPCErrorType.ErrorRedPacakgeNoLeft, "red package ErrorRedPacakgeNoLeft");
        Assertion.isTrue(!redPackage.hasGot(user.getId()), RPCErrorType.ErrorRedPacakgeGot, "red package ErrorRedPacakgeGot");

        int mojo = (int) redPackage.giveMojo(user.getId());
        if (mojo >= 0) {
            RewardService.getInstance().giveReward(user, GlobalType.freeMojo.id(), mojo);
        }
        this.update(redPackage);
        AllianceChat chatMsg = ChatService.instance.addAllianceGetRedPackage(user, redPackage);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        findAndSendNewNotice(user.getAllianceId(), user.getId(), redPackage.getId());// -1是为了忽略当前条
        RequestContext.addRewardLogExtData("alliance_id", String.valueOf(user.getAllianceId()));
        return getRedPackageInfo(user, packageId);
    }

    public ViewRedPackageInfo getRedPackageInfo(UserInfo user, long packageId) {
        AllianceRedPackage redPackage = getAllianceRedPackage(packageId);
        Assertion.notNull(redPackage, RPCErrorType.ErrorDataError, "red package not exists");
        Assertion.isTrue(user.getAllianceId() == redPackage.getAllianceId(), RPCErrorType.ErrorDataError, "user alliance is not equal red pacage alliance");
        ViewRedPackageInfo redPackageInfo = new ViewRedPackageInfo();
        redPackageInfo.gotCount = redPackage.getGotCount();
        redPackageInfo.totalCount = redPackage.getTotalCount();
        redPackageInfo.user = ViewService.instance.createSimplestUserInfoView(user.getId());
        redPackageInfo.totalMojo = redPackage.getTotalMojo();
        redPackageInfo.gotUsers = new ArrayList<ViewRedPackageUser>();
        for (int i = 0; i < redPackage.getData().size() / 3; i++) {
            int mojo = redPackage.getData().get(i * 3).intValue();
            long userId = redPackage.getData().get(i * 3 + 1);
            int time = redPackage.getData().get(i * 3 + 2).intValue();
            ViewRedPackageUser gotUser = new ViewRedPackageUser();
            if (userId <= 0 || !WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            ViewUserSimple userSimple = ViewService.instance.createSimplestUserInfoView(userId);
            gotUser.allianceShortName = userSimple.allianceShortName;
            gotUser.mojo = mojo;
            gotUser.time = time;
            gotUser.userId = userId;
            gotUser.icon = userSimple.icon;
            gotUser.customIcon = userSimple.customIcon;
            gotUser.userName = userSimple.name;
            redPackageInfo.gotUsers.add(gotUser);
        }
        return redPackageInfo;
    }

    public void sendRedPackage(UserInfo user, int gid, int level, int count, int mojo, String message) {
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "no alliance user can not share red package");
        Assertion.isTrue(count >= GlobalConf.instance.getRedPackageMinCount(), RPCErrorType.ErrorDataError, "red pacage count can't be smaller than min count");
        Assertion.isTrue(mojo >= count, RPCErrorType.ErrorDataError, "mojo can't be smaller than red pacage count");
        Assertion.isTrue(message.length() <= 500, RPCErrorType.ErrorDataError, "red pacakge message is too long");
        message = BadWordManager.instance.removeInvalidWords(user.getId(), message);
        RewardService.getInstance().pay(user, gid, 1, level);
        RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), mojo, false);
        AllianceRedPackage redPackage = new AllianceRedPackage();
        redPackage.setAllianceId(user.getAllianceId());
        redPackage.setUserId(user.getId());
        redPackage.setMessage(message);
        redPackage.setFinishTime(Time.nowInt() + GlobalConf.instance.getRedPackageTime());
        long x = (long) (Math.max(0.1 * mojo / count, 1));
        List<Long> data = new ArrayList<Long>();
        for (int i = 0; i < count; i++) {
            data.add((long) x);
            data.add(0l);
            data.add(0l);
            mojo -= x;
        }
        while (mojo > 0) {
            long y = (long) (Math.max(Math.random() * 0.3 * mojo / count, 1));
            int index = (int) (Math.random() * (data.size() / 3));
            data.set(index * 3, data.get(index * 3) + y);
            mojo -= y;
        }
        redPackage.setData(data);
        this.create(redPackage);

        AllianceChat chatMsg = ChatService.instance.addAllianceRedPackage(user, redPackage);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        findAndSendNewNotice(user.getAllianceId(), user.getId(), -1);
        redPackage.setChatId(chatMsg.getId());
        this.update(redPackage);
        RequestContext.addRewardLogExtData("alliance_id", String.valueOf(user.getAllianceId()));
        RequestContext.addRewardLogExtData("package_id", String.valueOf(redPackage.getId()));
        OfflineMsgODManager.tryPushRedPackageSendMsg(user.getAllianceId());
    }

    public void findAndSendNewNotice(long allianceId, final long userId, long exceptPackageId) {
        AllianceRedPackage redPackage = (AllianceRedPackage) GameStorageManager.getInstance().getDbTool().getJdbcTemplate().query(
                "select * from " + AllianceRedPackage.EntryTableName + " where alliance_id =? and finish_time>? and id <> ? and  data not like '%" + userId + "%' order by id ",
                new Object[] { allianceId, Time.nowInt(), exceptPackageId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                        while (rs.next()) {
                            AllianceRedPackage redPackage = new AllianceRedPackage();
                            redPackage.processRow(rs);
                            if (!redPackage.hasGot(userId) && redPackage.hasLeft()) {
                                return redPackage;
                            }
                        }
                        return null;
                    }
                });

        if (redPackage != null) {
            RPCNotifyNewRedPackage.Response response = new RPCNotifyNewRedPackage.Response();
            ViewService.instance.fillResponseMessage(response);
            response.packageId = redPackage.getId();
            response.message = redPackage.getMessage();
            response.user = ViewService.instance.createSimplestUserInfoView(redPackage.getUserId());
            WorldMessageManager.instance.send(userId, response);
        }

    }
}
