package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarFirstJoin;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItemBuy;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWEnd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncWar;
import com.camelgames.doomsdayserver.royalwar.RoyalService;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDataManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarMailManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWFieldScore;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

import java.util.List;

public class RWSyncWarCallbackEvent extends RWCallbackEvent {
    public static Class<RPCRWSyncWar.Response> clazz = RPCRWSyncWar.Response.class;

    private RPCRWSyncWar.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncWar.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RWSyncWarCallbackEvent-res:" + response);
        if (this.response.success) {
            RoyalWar war = RoyalWarDataManager.instance.getWarMap().get(this.response.warId);
            if (war == null) {
                war = new RoyalWar();
                fillWar(war);
                RoyalWarDataManager.instance.addWar(war);
            } else {
                fillWar(war);
            }

            //结束之后的处理
            List<Long> royalWarUsers = AccountExtService.instance.queryRoyalWarUserList();
            //处理弹板信息
            pushGameOverMsg(royalWarUsers, war);

            if (!war.inFight()) {
                for (long userId : royalWarUsers) {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    AccountExtService.instance.updateRoyalWar(userId, 0, 0, 0, 0);
                    CommonResponse.updateUserSimpleView(userId);
                    CommonResponse.getUpdate(userId).setPosition(MapNode.idToX(user.getCityNodeId()), MapNode.idToY(user.getCityNodeId()));
                    if (this.response.allWarTroops != null) {
                        CommonResponse.get(userId).getMessage().getDelete().watcher = this.response.allWarTroops;
                        CommonResponse.get(userId).getMessage().getDelete().allianceBattles = this.response.allWarTroops;
                    }
                }
                if(this.response.stageSwitch == 1) {
                	List<Long> royalWarItembuyIds = RoyalService.instance.queryRoyalWarItemBuyList(war.getId());
                	for(long userId : royalWarItembuyIds) {
                		RoyalWarItemBuy royalWarItemBuy = RoyalService.instance.findItemBuy(war.getId(), userId);
                		if(royalWarItemBuy != null) {
                			royalWarItemBuy.setItemUse(Maps.newHashMap());
                			LoggerService.debug("RWSyncWarCallbackEvent reset ItemBuy userId:{}",userId);
                			RoyalService.instance.update(royalWarItemBuy);
                		}
                	}
        			
        		}
            }

            int curEndTime = war.getCurRWEndtime(IdEnum.get(RoyalWarStatus.class, this.response.status));
            RoyalWarService.instance.syncAct(response.status, curEndTime);
            
//            if(this.response.stageSwitch == 1) {
//            	for(Long userId : royalWarUsers) {
//                    UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
//                    if (ext.getRoyalWarId() > 0 && !ext.isJoinRoyalWar()) {
//                        // 被淘汰时是暂离状态，强制加入观战
//                        ext.setJoinRoyalWar(true);
//                        AccountExtService.instance.update(ext);
//                    }
//            	}
//            }
            
        }
    }

    private void fillWar(RoyalWar war) {
        war.setId(this.response.warId);
        war.setStartTime(this.response.startTime);
        war.setEndTime(this.response.endTime);
        war.setFight1S1(this.response.fight1S1);
        war.setFight1S2(this.response.fight1S2);
        war.setFight1S3(this.response.fight1S3);
        war.setFight1End(this.response.fight1End);
        war.setFight2S1(this.response.fight2S1);
        war.setFight2S2(this.response.fight2S2);
        war.setFight2S3(this.response.fight2S3);
        war.setFight2End(this.response.fight2End);
        war.setFight3S1(this.response.fight3S1);
        war.setFight3S2(this.response.fight3S2);
        war.setFight3S3(this.response.fight3S3);
        war.setFight3End(this.response.fight3End);
        war.setServers(this.response.servers);
        war.setBattleServerId(this.response.battleServerId);
        war.setActivityId(this.response.activityId);
        war.setStatus(IdEnum.get(RoyalWarStatus.class, this.response.status));
    }

    /**
     * 进入第一阶段不显示弹板
     */
    private void pushGameOverMsg(List<Long> royalWarUsers, RoyalWar war) {
        RoyalWarStatus curStatus = IdEnum.get(RoyalWarStatus.class, this.response.status);
        LoggerService.debug("RWSyncWarCallbackEvent pushGameOverMsg status {}", curStatus);
        if (!RoyalWarStatus.needRWEndTip(curStatus) || this.response.stageSwitch == 0)
            return;

        int battleField = war.initBattleField(ConstantConfig.server_id);
        LoggerService.debug("RWSyncWarCallbackEvent pushGameOverMsg init battle field {}", battleField);
        if (battleField == 0) {
            return;
        }
        RoyalWarStatus lastStatus = IdEnum.get(RoyalWarStatus.class, this.response.status - 1);
        int fightStage = RoyalWarStatus.getFightStage(lastStatus);
        LoggerService.debug("RWSyncWarCallbackEvent pushGameOverMsg lastStatus {} fightStage {}", lastStatus, fightStage);
        for (int i = 1; i < fightStage; i++) {
            battleField = RoyalWarStatus.UpBattleField().get(battleField);
        }
        LoggerService.debug("RWSyncWarCallbackEvent pushGameOverMsg battle field {}", battleField);
        if (battleField == 0) {
            return;
        }
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            return;
        }
        List<Reward> upRewards = Lists.newArrayList();
        if (RoyalWarStatus.inFightStage1(lastStatus) || RoyalWarStatus.inFightStage2(lastStatus)) {
            upRewards = conf.getStageRewards().get(fightStage + 1);
        }
        Multimap<Long, Long> userScoreAndRankMap = ArrayListMultimap.create();
        List<ViewRWFieldScore> scores = this.response.fieldScores;
        for (ViewRWFieldScore score : scores) {
            if (score.field == battleField) {
                // userId, score, rank, upState, rewarded
                for (int idx = 0; idx < score.userScoreAndRank.size(); idx += 4) {
                    long userId = score.userScoreAndRank.get(idx);
                    if (userScoreAndRankMap.containsKey(userId)) {
                        continue;
                    }
                    userScoreAndRankMap.put(userId, score.userScoreAndRank.get(idx + 1));
                    userScoreAndRankMap.put(userId, score.userScoreAndRank.get(idx + 2));
                    userScoreAndRankMap.put(userId, score.userScoreAndRank.get(idx + 3));
                }
                break;
            }
        }
        LoggerService.debug("RWSyncWarCallbackEvent pushGameOverMsg royalWarUsers {}", royalWarUsers);
        LoggerService.debug("RWSyncWarCallbackEvent pushGameOverMsg userScoreAndRankMap {}", userScoreAndRankMap.keySet());

        for (long userId : userScoreAndRankMap.keySet()) {
            if (!royalWarUsers.contains(userId)) {
                LoggerService.error("RWSyncWarCallbackEvent pushGameOverMsg user {} info_ext royal_war_id = 0 ", userId);
            }
        }

        for (long userId : royalWarUsers) {
            if (userScoreAndRankMap.containsKey(userId)) {
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
                if(worldUser == null || !worldUser.isLocalUser()) {
                    LoggerService.error("pushGameOverMsg worldUser NULL userId {}", userId);
                    continue;
                }

                RPCRWEnd.Response end = new RPCRWEnd.Response();
                end.success = true;
                end.sid = 0;
                end.stage = this.response.status;
                List<Long> userScoreAndRank = (List<Long>) userScoreAndRankMap.get(userId);
                LoggerService.debug("RWSyncWarCallbackEvent pushGameOverMsg userId {} userScoreAndRank empty {}", userId, userScoreAndRank.isEmpty());
                if(!userScoreAndRank.isEmpty()) {
                    end.userScore = userScoreAndRank.get(0);
                    end.userRank = userScoreAndRank.get(1);
                    end.isOut = userScoreAndRank.get(2);
                    LoggerService.debug("RWSyncWarCallbackEvent pushGameOverMsg userId {} userScore {} userRank {} isOut {}", userId, end.userScore, end.userRank, end.isOut);
                    if (userScoreAndRank.get(2) == 1) {
                        // 晋级
                        RoyalWarFirstJoin firstJoin = RoyalService.instance.findFirstJoin(war.getId(), userId);
                        if (!firstJoin.isStageReward(war.getStatus()) && upRewards != null && !upRewards.isEmpty()) {
                            // 未领奖
                            end.rewards = upRewards;
                            if (RoyalWarStatus.needRWStageSettleMail(curStatus)) {
                                RoyalWarMailManager.sendUpGradeMail(userId, war.getStatus(), war.getId(), end.userScore, end.userRank.intValue(), upRewards);
                            }
                            firstJoin.setStageReward(war.getStatus());
                            RoyalService.instance.updateRoyalWarFirstJoin(firstJoin);
                        } else {
                            // 已领奖
                            if (RoyalWarStatus.needRWStageSettleMail(curStatus)) {
                                RoyalWarMailManager.sendUpGradeMail(userId, war.getStatus(), war.getId(), end.userScore, end.userRank.intValue(), null);
                            }
                        }
                    } else if (userScoreAndRank.get(2) == 0) {
                        // 淘汰
                        if (RoyalWarStatus.needRWStageSettleMail(curStatus)) {
                            long upScore = RoyalWarStatus.UpScoreMap().getOrDefault(curStatus, 0l);
                            int upRank = RoyalWarStatus.UpRankMap().getOrDefault(curStatus, 0);
                            RoyalWarMailManager.sendOutMail(userId, war.getStatus(), war.getId(), end.userScore, end.userRank.intValue(), upScore, upRank);
                        }
                    }
                }
                WorldMessageManager.instance.send(userId, end);
            } else {
                RPCRWEnd.Response end = new RPCRWEnd.Response();
                end.success = true;
                end.sid = 0;
                end.stage = this.response.status;
                end.userScore = -1L;
                end.userRank = -1L;
                end.isOut = -1L;
                WorldMessageManager.instance.send(userId, end);
            }
        }


        if (curStatus == RoyalWarStatus.Wait2 || curStatus == RoyalWarStatus.Wait3) {
            RoyalWarMailManager.sendStageEndMail();
        }

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.warId == null ? "" : this.response.warId);
    }
}
