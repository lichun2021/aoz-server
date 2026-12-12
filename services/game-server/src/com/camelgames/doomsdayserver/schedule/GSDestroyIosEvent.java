package com.camelgames.doomsdayserver.schedule;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.DestroyIosState;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.messages.internalrpc.RPCSSODestroyIos;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

import java.util.List;

/**
 * UID=XXXX被销毁的账号找回逻辑(不涉及到玩家关键数据的信息回滚):
 *
 * 1.游戏服执行sql
 *
 * update user_info set destroy_ios_time=0, destroy_ios_state=0 where id=XXXX;
 *
 * 2.单点执行sql
 *
 * delete from destroy_ios_leave_log where destroy_user_id=XXXX;
 *
 * delete from destroy_ios_return_log where destroy_user_id=XXXX;
 *
 */
public class GSDestroyIosEvent extends ScheduleEvent{

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        int destroyTime = Time.nowInt() - GlobalConf.instance.getDestroyIosTimeDay15();

        // 时空,激战情况下飞到其他服不会处理销号逻辑
        List<Long> userIds = dbTool.getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where destroy_ios_state=" + DestroyIosState.WaitDestroy.id()
                + " and destroy_ios_time>0 and destroy_ios_time<" + destroyTime + " and jumped_crosswar=0", Long.class);
        if (userIds.isEmpty()) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userIds.get(0));
        user.setName("Commander" + user.getId());
        user.setDestroyIosState(DestroyIosState.FinishDestroy);
        user.setDestroyIosTime(0);
        AccountService.instance.updateOnly(user);

        UserIcon icon = UserIconService.instance.findUserIcon(user.getId());
        icon.setSystemIcon(UserIcon.SYS_ICON);
        icon.setCustomIcon(UserIcon.NO_ICON);
        UserIconService.instance.update(icon);

        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        ext.setSignature("");
        AccountExtService.instance.update(ext);

        long cityNodeId = user.getCityNodeId();
        if (MapNodeManager.getInstance().isCityNode(user.getId(), cityNodeId)) {
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(cityNodeId);
            addDestroyIosCityNodeLog(user.getId(), cityNodeId);
            node.delete();
            LoggerService.debug("clear destroy_ios user {} node {}", user.getId(), cityNodeId);
        }

        dbTool.executeUpdate("delete from " + TopicInfo.EntryTableName + " where user_id=" + user.getId(), new Object[] {});
        dbTool.executeUpdate("delete from " + TopicCommentText.EntryTableName + " where user_id=" + user.getId(), new Object[] {});

        // 通知单点
        RPCSSODestroyIos.Request destroyReq = new RPCSSODestroyIos.Request();
        destroyReq.destroyUserId = user.getId();
        RPCSSODestroyIos.Response destroyRsp = SSOService.instance.callSSO(destroyReq, RPCSSODestroyIos.Response.class);
        Assertion.isTrue(destroyRsp.destroyUserId == user.getId(), "user {} destroy ios call sso error", user.getId());
    }

    public void addDestroyIosCityNodeLog(long userId, long nodeId) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(nodeId));
            log.setLogName("destroy_ios");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add addDestroyIosCityNodeLog error");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
