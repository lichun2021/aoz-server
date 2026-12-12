package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.messagepack.messages.CommonResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDonate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCEndUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCMarshalUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCStartUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetAllianceRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWGetAllianceRecordRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryAlliRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWQueryUserRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCreate;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdate;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWAllianceRecord;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Response extends UserCommand {

    public final Logger log = LoggerFactory.getLogger(this.getClass());
    public static final Object LOCK = new Object();

    private RequestMessage requestMessage;
    private ResponseMessage responseMessage;
    ActorRef userRef;
    String rpcName = "NULL RPC NAME";

    public RequestMessage getRequestMessage() {
        return requestMessage;
    }

    public ResponseMessage getResponseMessage() {
        return responseMessage;
    }

    public ActorRef getUserRef() {
        return userRef;
    }

    public Response(ResponseMessage msg, ActorRef userRef) {
        this.responseMessage = msg;
        this.userRef = userRef;
    }

    public Response(RequestMessage msg, ActorRef userRef) {
        this.requestMessage = msg;
        this.userRef = userRef;
    }

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData data) {
        handler(this, data);
    }

    private void handler(Response response, UserData user) {
        int sid = 0;
        if (response.getResponseMessage() != null) {
            if (response.getResponseMessage() instanceof RPCLogin.Response) {
                RPCLogin.Response responseMessage = (RPCLogin.Response) response.getResponseMessage();
                user.getTcp().setToken(responseMessage.token);
                user.setViewUser(responseMessage.commonResponse.all);
                if (user.getViewUser() != null && user.getViewUser().actExItems != null) {
                    Optional<ActivityExhibitionItem> activityExhibitionItem = user.getViewUser().actExItems.stream().filter(act -> act.type == GameEnums.ActivityType.SurvivalWar.id()).findFirst();
                    if (activityExhibitionItem.isPresent()) {
                        user.setSwSeasonId(activityExhibitionItem.get().swSeasonId);
                        user.setSwRoundId(activityExhibitionItem.get().swRoundId);
                    }
                }
                // for (ActivityExhibitionItem actExItem : responseMessage.commonResponse.all.actExItems) {
                //     if (actExItem.type == GameEnums.ActivityType.SurvivalWar.id()) {
                //        
                //     }
                // }
                // List<ViewBuilding> buildings = data.getViewUser().buildings;
                // log.info("RPCLogin.Response=1-" + responseMessage.token);
            } else if (response.getResponseMessage() instanceof RPCDonate.Response) {
                // ooo
                // log.info("RPCDonate.Response=2");
            } else if (response.getResponseMessage() instanceof RPCVoidResponse) {
                System.err.println("RPCVoidResponse :" + response.getResponseMessage().toString());
            } else if (response.getResponseMessage() instanceof RPCSWQueryInfo.Response) {
                // RPCSWQueryInfo.Response responseMessage = (RPCSWQueryInfo.Response)response.getResponseMessage();
                // System.err.println("RPCSWQueryInfo.Response :");
            } else if (response.getResponseMessage() instanceof RPCSWJoin.Response) {
                RPCSWJoin.Response responseMessage = (RPCSWJoin.Response) response.getResponseMessage();
                user.setViewSWUpdateUserData(responseMessage.userData);
            } else if (response.getResponseMessage() instanceof RPCSWEnterWildMap.Response) {
                RPCSWEnterWildMap.Response responseMessage = (RPCSWEnterWildMap.Response) response.getResponseMessage();
                user.setSwTroop(responseMessage.troops);
            } else if (response.getResponseMessage() instanceof RPCSWStartMarch.Response) {
                RPCSWStartMarch.Response responseMessage = (RPCSWStartMarch.Response) response.getResponseMessage();
                // System.err.println("RPCSWStartMarch.Response :" + responseMessage.toString());
            } else if (response.getResponseMessage() instanceof RPCSWQueryAlliRank.Response) {

            } else if (response.getResponseMessage() instanceof RPCSWQueryUserRank.Response) {

            } else if (response.getResponseMessage() instanceof RPCSWGetAllianceRecord.Response) {
                RPCSWGetAllianceRecord.Response responseMessage = (RPCSWGetAllianceRecord.Response) response.getResponseMessage();
                List<ViewSWAllianceRecord> record = responseMessage.records.stream()
                        .sorted(Comparator.comparingLong(r -> r.warId)).collect(Collectors.toList());
                if (!record.isEmpty()) {
                    user.setSwWarId(record.get(record.size() - 1).warId);
                }
            } else if (response.getResponseMessage() instanceof RPCSWGetAllianceRecordRank.Response) {

                // } else if (response.getResponseMessage() instanceof RPCSWSyncBattleField.Response) {
                //
                // } else if (response.getResponseMessage() instanceof RPCSWSyncMapData.Response) {
                //     if (response.getResponseMessage().sid == 0) {
                //         // 这种是其他协议带回来的或者是服务器定时器发的协议
                //         System.err.println("drop :" + response.getResponseMessage().toString());
                //         return;
                //     }
            } else if (response.getResponseMessage() instanceof RPCMarshalUnrivaledMonthlyActivity.Response) {

            } else if (response.getResponseMessage() instanceof RPCEndUnrivaledMonthlyActivity.Response) {

            } else if (response.getResponseMessage() instanceof RPCStartUnrivaledMonthlyActivity.Response) {
                RPCStartUnrivaledMonthlyActivity.Response responseMessage = (RPCStartUnrivaledMonthlyActivity.Response)response.getResponseMessage();
                user.setUnrivaledStartKey(responseMessage.key);
            } else if (response.getResponseMessage().sid != null) {
                if (user.getTcp().sidMap.get(UserUseItem.class).contains(response.getResponseMessage().sid)) {
                    System.err.println("unhand response:" + response.getResponseMessage().toString());
                } else {
                    // System.err.println("drop RPCSWUpdateUserData:" + response.getResponseMessage().toString());
                    return;
                }
            } else {
                // if (response.getResponseMessage() instanceof RPCWorldStageChanged.Response
                // 不需要处理的消息都丢弃
                // System.err.println("drop :" + response.getResponseMessage().toString());
                return;
            }
            Integer ssid = response.getResponseMessage().sid;
            sid = ssid == null ? 0 : ssid;
            rpcName = RPCAction.get(response.getResponseMessage().getAction()).name();
        } else {
            sid = response.getRequestMessage().commonRequest.sid;
            rpcName = RPCAction.get(response.getResponseMessage().getAction()).name();
        }
        updateCommonResponse(user, response.getResponseMessage().commonResponse);
        user.getTcp().addResponseSid(sid);
        // log.info(rpcName + " sid=" + sid);
        if (user.getTcp().isResponseComplete()) {
            // 此玩家的请求全部返回
            user.getTcp().removeSid(sid);
            user.getTcp().removeResponseSid(sid);
            ResponseToSys toSys = new ResponseToSys(user.getId());
            if (response.getResponseMessage() instanceof RPCVoidResponse) {
                RPCAction action = RPCAction.get(((RPCVoidResponse) response.getResponseMessage()).getAction());
                switch (action) {
                    case buildingOperation: {
                        if (user.hasNextRequest()) {
                            toSys.setHasNextRequest(true);
                        }
                        break;
                    }
                }
            }
            user.getSysRef().tell(toSys, user.getSelf());
            log.info("user " + user.getId() + " response complete");
        }
    }

    private void updateCommonResponse(UserData user, CommonResponseMessage commonResponse) {
        all(user, commonResponse);
        create(user, commonResponse);
        update(user, commonResponse);
    }

    private void all(UserData user, CommonResponseMessage commonResponse) {
        ViewUser all = commonResponse.all;
        if (all == null) {
            return;
        }
        if (all.buildings != null && !all.buildings.isEmpty()) {
            user.getViewUser().buildings = all.buildings;
            log.info("update CommonResponse all.buildings={}, after buildings={}", all.buildings, user.getViewUser().buildings);
        }
        if (all.troops != null && !all.troops.isEmpty()) {
            user.getViewUser().troops = all.troops;
            log.info("update CommonResponse all.troops={}, after troops={}", all.troops, user.getViewUser().troops);
        }
    }

    private void create(UserData user, CommonResponseMessage commonResponse) {
        ViewCreate create = commonResponse.create;
        if (create == null) {
            return;
        }
        if (create.buildings != null && !create.buildings.isEmpty()) {
            user.getViewUser().buildings.addAll(create.buildings);
            log.info("update CommonResponse all.buildings={}, after buildings={}", create.buildings, user.getViewUser().buildings);
        }
        if (create.troops != null && !create.troops.isEmpty()) {
            if (user.getViewUser().troops == null) {
                user.getViewUser().troops = create.troops;
            } else {
                user.getViewUser().troops.addAll(create.troops);
            }
            log.info("update CommonResponse all.troops={}, after troops={}", create.troops, user.getViewUser().troops);
        }
    }

    private void update(UserData user, CommonResponseMessage commonResponse) {
        ViewUpdate update = commonResponse.update;
        if (update == null) {
            return;
        }
        if (update.buildings != null) {
            for (ViewBuilding building : update.buildings) {
                for (ViewBuilding userBuilding : user.getViewUser().buildings) {
                    if (userBuilding.id == building.id) {
                        userBuilding.level = building.level;
                        userBuilding.status = building.status;
                        userBuilding.position = building.position;
                    }
                }
            }
            log.info("update CommonResponse all={}, after buildings={}", update.buildings, user.getViewUser().buildings);
        }
        if (update.troops != null) {
            if (user.getViewUser().troops == null) {
                user.getViewUser().troops = update.troops;
            } else {
                ArrayList<ViewTroop> copy = Lists.newArrayList(update.troops);
                for (ViewTroop userTroop : user.getViewUser().troops) {
                    for (ViewTroop troop : update.troops) {
                        if (troop.id == userTroop.id) {
                            userTroop.status = troop.status;
                            userTroop.marchType = troop.marchType;
                            userTroop.scene = troop.scene;
                            copy.remove(troop);
                        }
                    }
                }
                if (!copy.isEmpty()) {
                    user.getViewUser().troops.addAll(copy);
                }
            }
            // for (ViewTroop troop : update.troops) {
            //     for (ViewTroop userTroop : user.getViewUser().troops) {
            //         if (userTroop.id == troop.id) {
            //             // 目前用不到 先不更了
            //             userTroop.status = troop.status;
            //             userTroop.marchType = troop.marchType;
            //             userTroop.scene = troop.scene;
            //         }
            //     }
            // }
            log.info("update CommonResponse all={}, after buildings={}", update.buildings, user.getViewUser().buildings);
        }
    }

    @Override
    public Reply reply(String message) {
        if (responseMessage != null) {
            return new Reply(this.getClass(), rpcName + "-" + this.responseMessage.toString());
        } else {
            return new Reply(this.getClass(), rpcName + "-" + this.requestMessage.toString());
        }
    }
}
