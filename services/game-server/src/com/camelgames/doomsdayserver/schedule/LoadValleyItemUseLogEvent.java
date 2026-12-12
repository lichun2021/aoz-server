package com.camelgames.doomsdayserver.schedule;

public class LoadValleyItemUseLogEvent extends ScheduleEvent {

    long userId;
    long warId;
    int nodeId;
    int itemId;

    public LoadValleyItemUseLogEvent(long userId, long warId, int nodeId, int itemId) {
        super(0);
        this.userId = userId;
        this.warId = warId;
        this.nodeId = nodeId;
        this.itemId = itemId;

    }

    @Override
    public void exec() {
//        if (!Bootstrap.isStarted()) {
//            return;
//        }
//        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
//        if (act == null) {
//            return;
//        }
//        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
//        OperateValleyItemUseLog op = new OperateValleyItemUseLog();
//        ValleyUserInfo userInfo = ValleyWarDbToolManager.instance.findUser(userId);
//        if (userInfo == null) {
//            return;
//        }
//        op.setUid(userId);
//        op.setUserId(userId);
//        op.setName(userInfo.getName());
//        op.setCityLevel(userInfo.getCityLevel());
//        op.setGid(itemId);
//        op.setLevel(itemLv);
//        op.setNodeId(nodeId);
//        op.setDateId(dateId);
//        op.setLastTime(Time.nowInt());
//        op.setCurrentPay(PaymentService.instance.getPayTotalDouble(AccountService.instance.getUserInfo(op.getUserId())));
//
//        long targetUserId = 0;
//        if (this.warId > 0) {
//            op.setFtype("进攻");
//            op.setWarId(this.warId);
//            op.setCount(-1);
//            ValleyWarNode node = ValleyWarDbToolManager.instance.findValleyWarNode(this.warId, this.nodeId);
//            if (node == null) {
//                return;
//            }
//            targetUserId = node.getUserId();
//        } else if (this.warId == 0) {
//            op.setFtype("防守");
//            op.setCount(-1);
//            ValleyFormation fa = ValleyWarDbToolManager.instance.findFormation(userInfo.getAllianceId(), act.getActId(), nodeId);
//            if (fa == null) {
//                return;
//            }
//            targetUserId = fa.getUserId();
//        } else {
//            op.setFtype("撤回");
//            op.setCount(1);
//            ValleyFormation fa = ValleyWarDbToolManager.instance.findFormation(userInfo.getAllianceId(), act.getActId(), nodeId);
//            if (fa == null) {
//                return;
//            }
//            targetUserId = fa.getUserId();
//
//        }
//        ValleyUserInfo targetUser = ValleyWarDbToolManager.instance.findUser(targetUserId);
//        if (targetUser != null) {
//            op.setTargetUserId(targetUser.getId());
//            op.setTargetUserName(targetUser.getName());
//            op.setTargetUserCityLv(targetUser.getCityLevel());
//        }
//
//        ValleyWarService.instance.create(op);

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
