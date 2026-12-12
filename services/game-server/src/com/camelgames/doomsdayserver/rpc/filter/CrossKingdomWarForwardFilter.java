package com.camelgames.doomsdayserver.rpc.filter;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingOperationType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingOperation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingProduce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarLogin;
import com.camelgames.doomsdayserver.rpc.RPCFilter;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.HashSet;
import java.util.List;

public class CrossKingdomWarForwardFilter implements RPCFilter {
    static HashSet<RPCAction> forwardActions = new HashSet<RPCAction>();
    static {
        forwardActions.add(RPCAction.syncMapData);
        forwardActions.add(RPCAction.unSyncMapData);
        forwardActions.add(RPCAction.startMarch);
        forwardActions.add(RPCAction.watchBattle);
        forwardActions.add(RPCAction.unwatchBattle);
        forwardActions.add(RPCAction.moveCity);
        forwardActions.add(RPCAction.recallMarch);
        forwardActions.add(RPCAction.dismissRally);
        forwardActions.add(RPCAction.speedUpMarch);
        forwardActions.add(RPCAction.sendBackReinforce);
        forwardActions.add(RPCAction.sendBackRally);
        forwardActions.add(RPCAction.retreatBattle);
        forwardActions.add(RPCAction.getReinforceTroop);
        forwardActions.add(RPCAction.getKingdomWarDefendTroops);
        forwardActions.add(RPCAction.getMarchTroopInfo);
        forwardActions.add(RPCAction.getNpcInfo);
        forwardActions.add(RPCAction.useSkill);
        forwardActions.add(RPCAction.findNode);
        forwardActions.add(RPCAction.sync);
        forwardActions.add(RPCAction.useItem);
        forwardActions.add(RPCAction.useItemOneKey);
        forwardActions.add(RPCAction.useSkill);
        forwardActions.add(RPCAction.getFarmInfo);
        forwardActions.add(RPCAction.getSimpleFarmInfo);
        forwardActions.add(RPCAction.upgradeUserTech);
        forwardActions.add(RPCAction.resetUserTech);
        forwardActions.add(RPCAction.wearEquip);
        forwardActions.add(RPCAction.unwearEquip);
        forwardActions.add(RPCAction.recallUndead);
        forwardActions.add(RPCAction.getMarchDistance);
        forwardActions.add(RPCAction.useHeroXpCard);
        forwardActions.add(RPCAction.resetHero);
        forwardActions.add(RPCAction.starUpHero);
        forwardActions.add(RPCAction.studyHeroSkill);
        forwardActions.add(RPCAction.upgradeHeroSkill);
        forwardActions.add(RPCAction.forgetHeroSkill);
        forwardActions.add(RPCAction.queryHighEnergeOreDetails);
        forwardActions.add(RPCAction.changeSkin);
        forwardActions.add(RPCAction.healZombieHospitalArmy);
        forwardActions.add(RPCAction.useZombiePetSkill);
        forwardActions.add(RPCAction.useHeroSkill);
        forwardActions.add(RPCAction.upgradeHeroSuperAttribute);
        forwardActions.add(RPCAction.substituteHeroSuperAttribute);
        forwardActions.add(RPCAction.starUpHero);
        forwardActions.add(RPCAction.superCarnivalWarHospitalHarvest);
        forwardActions.add(RPCAction.superCarnivalWarHospitalHeal);
        forwardActions.add(RPCAction.superCarnivalWarHospitalSpeedup);
        forwardActions.add(RPCAction.STWarHospitalHeal);
        forwardActions.add(RPCAction.getAllianceCarnivalDefendTroops);
        forwardActions.add(RPCAction.dismissSoldier);
    }

    @Override
    public void before(RequestContext context) {
        if (isNeedForward(context)) {
            forwardRequest(context, isNeedDrop(context));
        }
    }

    public void forwardRequest(RequestContext context, boolean dropReqeust) {
        //        211服7581647飞到64服,时空时间:3.31~4.1
        //
        //        211服使用三秒回城日志:
        //        000003- {"uid":7581647,"t":4,"ty":0,"name":"useSkill","id":0,"params":{"gid":83886363,"commReq":{"cv":201,"token":"bbc5e9eb-a94d-4ac1-a297-72b6f0b19fb1558","sid":1198},"action":73013},"ts":1554076803756}
        //        000003- uid=null, method=useSkill, request={"gid":83886363,"commReq":{"cv":201,"token":"bbc5e9eb-a94d-4ac1-a297-72b6f0b19fb1558","sid":1198},"action":73013}, output=Response {"br":false,"commResp":{"srv_t":1554076803},"succ":false,"err":205,"action":73013,"err_t":0,"sid":1198}
        //        000022- {"uid":7581647,"t":1913,"ty":0,"name":"useSkill","id":0,"params":{"gid":83886363,"commReq":{"cv":201,"token":"bbc5e9eb-a94d-4ac1-a297-72b6f0b19fb1558","sid":1201},"action":73013},"ts":1554076822158}
        //        000022- uid=null, method=useSkill, request={"gid":83886363,"commReq":{"cv":201,"token":"bbc5e9eb-a94d-4ac1-a297-72b6f0b19fb1558","sid":1201},"action":73013}, output=Response {"br":false,"commResp":{"srv_t":1554076822,"update":{"skills":[{"st":1554076822,"gid":83886363,"s":3,"id":111304,"ft":1554105622}],"r_lc":2,"effs":[50462723,0,50462727,0,50397191,0,50462725,0,50397195,700,50462729,0,50397197,500,50462735,1400,50397199,500,50462733,154000,50397201,740,50462739,195000,50397203,515,50462737,975000,50397205,585,50462743,975000,50397207,1087,50462741,97500,50397209,446,50462747,279800,50397211,0,50462745,11000,50397213,1087,50462751,61200,50397212,400,50397215,512,50397214,690,50462749,107100,50397217,381,50397216,645,50462755,14950,50397219,1186,50397218,448,50462753,345000,50397221,838,50397220,718,50462762,100,50462763,4,50462760,2100,50462761,37,50397226,240,50462765,70,50462770,168,50397237,60,50397239,132,50397238,120,50397244,1200,50397247,0,50397246,0,50397255,220,50397254,551,50397256,0,50397259,0,50397261,0,50397260,0,50397262,70,50462802,191000,50397264,300,50462803,0,50397267,0,50462806,26,50397269,90,50462807,886000,50397268,557,50397271,410,50397270,430,50462805,1296000,50397273,400,50462810,0,50397272,400,50462811,0,50397275,819,50397274,160,50397277,435,50462814,80,50397276,230,50462815,24500,50397279,180,50397278,200,50462813,8,50397281,260,50462818,0,50397280,108,50462819,0,50397283,1224,50462816,60500,50397282,560,50462817,270,50397285,717,50397284,616,50397287,500,50397286,340,50462826,1000000,50397288,300,50462827,1000000,50397291,145,50462824,0,50397290,120,50462825,0,50397293,275,50462830,5,50397292,145,50462831,0,50397295,200,50462828,60000,50397294,0,50462829,20000,50462834,0,50462832,0,50462833,0,50397301,0,50397300,0,50397303,0,50397302,61,50397313,0,50397312,0,50397315,0,50397314,0,50397317,0,50397316,0,50397319,0,50397318,0,50397321,0,50397320,0,50397323,0,50397322,112,50397325,0,50397324,0,50397327,0,50397326,0,50397329,0,50397328,0,50397331,70,50397330,0,50397333,0,50397332,0,50397335,0,50397334,0,50397337,0,50397336,0,50397339,0,50397338,0,50397341,0,50397340,0,50397343,0,50397342,0,50397345,0,50397344,0,50397347,0,50397346,0,50397349,0,50397348,0,50397351,0,50397350,0,50397353,0,50397352,0,50397355,0,50397354,0,50397357,0,50397356,0,50397359,0,50397358,0,50397361,0,50397360,0,50397363,0,50397362,0,50397365,0,50397364,0,50397367,0,50397366,0,50397369,0,50397368,0,50397371,0,50397370,0,50397373,0,50397372,0,50397375,0,50397374,0,50397377,0,50397376,0,50397379,0,50397378,0,50397381,0,50397380,0,50397383,0,50397382,0,50397385,0,50397384,0,50397387,0,50397386,0],"ck_d":0,"trps":[{"sta":1,"res":[],"to_x":348,"to_y":550,"wdr":true,"mt":15,"t_t":3,"from_x":499,"from_y":688,"tleft":2,"tn_gid":17104904,"tusr":{"cus_icon":2677556,"ba_pet":[100663314,8,100663315,9],"ce":0,"bchs":[{"ch":"appgc","chuid":"G:1015300540"}],"lvl":46,"icon":2,"ct_lvl":33,"server_id":211,"i_b":2002,"ftcs":0,"ba_ws":[],"nick":"KingSaz","ckwcj":0,"jlw":0,"v":true,"idcs":0,"id":7581647,"lang":10,"kmgs":0,"aid":135601,"asn":"MWP","jew":0,"ftss":0},"id":197607960211,"slds":[33620001,23522,33620103,1510,33620105,1573,33620106,15268,33620012,29015,33620111,5002,33620110,2412,33620017,103697,33620112,52861,33620020,21389,33620027,123587,33620026,31199,33620029,34939,33620028,312597],"fusr":{"cus_icon":2677556,"ba_pet":[100663314,8,100663315,9],"ce":0,"bchs":[{"ch":"appgc","chuid":"G:1015300540"}],"lvl":46,"icon":2,"ct_lvl":33,"server_id":211,"i_b":2002,"ftcs":0,"ba_ws":[],"nick":"KingSaz","ckwcj":0,"jlw":0,"v":true,"idcs":0,"id":7581647,"lang":10,"kmgs":0,"aid":135601,"asn":"MWP","jew":0,"ftss":0}},{"sta":1,"res":[],"to_x":348,"to_y":550,"wdr":true,"mt":7,"t_t":3,"from_x":500,"from_y":690,"tleft":3,"tn_gid":17104904,"tusr":{"cus_icon":2677556,"ba_pet":[100663314,8,100663315,9],"ce":0,"bchs":[{"ch":"appgc","chuid":"G:1015300540"}],"lvl":46,"icon":2,"ct_lvl":33,"server_id":211,"i_b":2002,"ftcs":0,"ba_ws":[],"nick":"KingSaz","ckwcj":0,"jlw":0,"v":true,"idcs":0,"id":7581647,"lang":10,"kmgs":0,"aid":135601,"asn":"MWP","jew":0,"ftss":0},"id":197609900211,"slds":[33620103,98843,33620105,36599,33620106,158230,33620026,168],"fusr":{"cus_icon":2677556,"ba_pet":[100663314,8,100663315,9],"ce":0,"bchs":[{"ch":"appgc","chuid":"G:1015300540"}],"lvl":46,"icon":2,"ct_lvl":33,"server_id":211,"i_b":2002,"ftcs":0,"ba_ws":[],"nick":"KingSaz","ckwcj":0,"jlw":0,"v":true,"idcs":0,"id":7581647,"lang":10,"kmgs":0,"aid":135601,"asn":"MWP","jew":0,"ftss":0}},{"sta":1,"res":[],"to_x":348,"to_y":550,"wdr":true,"mt":2,"t_t":3,"from_x":499,"from_y":688,"tleft":3,"tn_gid":17104904,"tusr":{"cus_icon":2677556,"ba_pet":[100663314,8,100663315,9],"ce":0,"bchs":[{"ch":"appgc","chuid":"G:1015300540"}],"lvl":46,"icon":2,"ct_lvl":33,"server_id":211,"i_b":2002,"ftcs":0,"ba_ws":[],"nick":"KingSaz","ckwcj":0,"jlw":0,"v":true,"idcs":0,"id":7581647,"lang":10,"kmgs":0,"aid":135601,"asn":"MWP","jew":0,"ftss":0},"id":197613450211,"slds":[33620001,1,33620112,1,33620020,1,33620027,1,33620026,63007,33620029,224635,33620028,1],"fusr":{"cus_icon":2677556,"ba_pet":[100663314,8,100663315,9],"ce":0,"bchs":[{"ch":"appgc","chuid":"G:1015300540"}],"lvl":46,"icon":2,"ct_lvl":33,"server_id":211,"i_b":2002,"ftcs":0,"ba_ws":[],"nick":"KingSaz","ckwcj":0,"jlw":0,"v":true,"idcs":0,"id":7581647,"lang":10,"kmgs":0,"aid":135601,"asn":"MWP","jew":0,"ftss":0}}]},"create":{"trps":[]}},"succ":true,"err":0,"action":73013,"err_t":0,"sid":1201}
        //
        //        64服使用三秒回城日志:
        //        000059- {"uid":7581647,"t":701346907,"ty":0,"name":"useSkill","id":0,"params":{"gid":83886363,"commReq":{"cv":201,"token":"bbc5e9eb-a94d-4ac1-a297-72b6f0b19fb1558","sid":1198},"action":73013},"ts":1554076859257}, error (code:202 description:thread pool-3-thread-21 trans useSkill lock MapNode828500 failed)
        //        000059- uid=7581647, method=useSkill, request={"gid":83886363,"commReq":{"cv":201,"token":"bbc5e9eb-a94d-4ac1-a297-72b6f0b19fb1558","sid":1198},"action":73013}, output=Response {"br":false,"commResp":{"srv_t":1554076859},"succ":false,"err":202,"action":73013,"err_t":0,"sid":1198}
        //        
        //        修复方式 :消息从211转到64服的语义必须明确(无论是时空,还是老远征), 两个条件是 &的关系
        //        1.user_info.jumped_cross_war>0
        //        2.时空正在战斗中(不能用SpaceWar.status字段,必须是startTime,finishTime,因为status不会及时刷新)
        Assertion.isTrue(SpaceWarService.instance.inSpaceWarFightTime() || SuperCarnivalService.instance.isWarInFightTime(), RPCErrorType.ErrorCustomCommon3003,
                "");
        RPCCrossForward.Request request = new RPCCrossForward.Request();

        request.fromServerId = ConstantConfig.server_id;
        request.userId = context.getUser().getId();
        request.toServerId = context.getUser().getJumpedServerId();
        request.setRequest(context.getCurrentRequest());
        request.sendTimestamp = Time.nowLong();
        boolean sendSuccess = GSService.instance.sendCrossRequest(request);
        if (!sendSuccess) {
            LoggerService.debug("sendCrossRequest error! user={}, toServer={}, action={}", request.userId, request.toServerId,
                    context.getCurrentRequest().getAction());
            WorldMessageManager.instance.send(request.userId, AlliBattleService.instance.getTcpForwardErrorResponse(context.getCurrentRequest().commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));

        } else {
            if (dropReqeust) {
                throw RPCExceptions.error(RPCErrorType.ErrorDropRequest);
            }
        }
    }

    private boolean isNeedDrop(RequestContext context) {
        return context.getRpcMethod().getAction() != RPCAction.sync;
    }

    private boolean isNeedForward(RequestContext context) {
        if (context.getUser() != null && context.getUser().isLocalUser() && context.getUser().isJumpedCrossWar()) {
            RPCAction action = context.getRpcMethod().getAction();
            if (forwardActions.contains(action)) {
                return true;
            }
            switch (action) {
            case buildingHarvest: {
                /**
                 * 建筑收获时,涉及到士兵修改的都必须转发
                 */
                List<Integer> alwaysForwards = Lists.newArrayList(GlobalType.cityBarracks.id(), GlobalType.cityMachineBarrack.id(),
                        GlobalType.cityHightechBarrack.id(), GlobalType.zombiePetBuilding.id(), GlobalType.cityWall.id(),
                        GlobalType.cityHospital.id(), GlobalType.cityDrillField.id());
                RPCBuildingHarvest.Request buildingHarvestRequest = (RPCBuildingHarvest.Request) context.getCurrentRequest();
                for (long buildingId : buildingHarvestRequest.id) {
                    Building building = CityService.instance.getBuildingById(context.getUser(), buildingId);
                    if (alwaysForwards.contains(building.getGid())) {
                        return true;
                    }
                }
                break;
            }
            case buildingProduce: {
                RPCBuildingProduce.Request buildingProduceRequest = (RPCBuildingProduce.Request) context.getCurrentRequest();
                Building building = CityService.instance.getBuildingById(context.getUser(), buildingProduceRequest.id);
                /**
                 * 士兵升级比较特殊,无论是否是立即完成,都会修改Army的数据,需要转
                 */
                List<Integer> alwaysForwards = Lists.newArrayList(GlobalType.cityDrillField.id());
                if (alwaysForwards.contains(building.getGid())) {
                    return true;
                }
                /**
                 * 兵营,守护神殿,城墙,医院 只有在立即完成时才会修改Army数据,需要转;
                 */
                List<Integer> directForwards = Lists.newArrayList(GlobalType.cityBarracks.id(), GlobalType.cityMachineBarrack.id(),
                        GlobalType.cityHightechBarrack.id(), GlobalType.zombiePetBuilding.id(), GlobalType.cityWall.id(),
                        GlobalType.cityHospital.id(), GlobalType.cityDrillField.id());
                if (buildingProduceRequest.directComplete && directForwards.contains(building.getGid())) {
                    return true;
                }
            }
                break;
            case buildingOperation: {
                RPCBuildingOperation.Request buildingOperationRequest = (RPCBuildingOperation.Request) context.getCurrentRequest();
                if (buildingOperationRequest.type == BuildingOperationType.outfire || buildingOperationRequest.type == BuildingOperationType.speed_up_item) {
                    return true;
                }
                if (buildingOperationRequest.type == BuildingOperationType.create || buildingOperationRequest.type == BuildingOperationType.demolish) {
                    return false;
                }
                List<Integer> alwaysForwards = Lists.newArrayList(GlobalType.cityBarracks.id(), GlobalType.cityMachineBarrack.id(),
                        GlobalType.cityHightechBarrack.id(), GlobalType.zombiePetBuilding.id(), GlobalType.cityWall.id(), GlobalType.cityHospital.id(),
                        GlobalType.cityDrillField.id());
                Building building = CityService.instance.getBuildingById(context.getUser(), buildingOperationRequest.id);
                if (alwaysForwards.contains(building.getGid()) && building.isProducing()) {
                    return true;
                }

            }
                break;
            }
        }
        return false;
    }

    @Override
    public void after(RequestContext context) {
        RPCAction action = context.getRpcMethod().getAction();
        if (context.getUser() != null && context.getUser().isCrossWarJumpedOutUser()) {
            if (action == RPCAction.login || action == RPCAction.relogin) {
                WorldUserManager.getInstance().setOnline(context.getUser().getId(), context.getIoSession(), false);
                final RPCCrossKingdomWarLogin.Request request = new RPCCrossKingdomWarLogin.Request();
                request.fromServerId = ConstantConfig.server_id;
                request.userId = context.getUser().getId();
                request.toServerId = context.getUser().getJumpedServerId();
                ScheduleEventManager.instance.submit(new ScheduleEvent() {
                    @Override
                    public void exec() {
                        GSService.instance.sendCrossRequest(request);
                    }
                });
            }
        }
    }
}
