package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMember;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMemberRequest;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomPackageLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.KingdomPackageConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAppointmentKingdomMember;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomMember;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomPackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomPackageHistory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomSetting;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryKingdomMemberRequest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryKings;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSearchKingdomAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendKingdomMemberRequest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetKingdomMember;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetKingdomSetting;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseKingdomPackage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomUser;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.optimize.QueryKingsOptimize;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FrequencyManager;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRelationService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomMemberRequestService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.spacewar.SpaceWarOfficerManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RPCAnnotation
public class KingdomHandler {

    @RPCMethodAnnotation
    public RPCGetKingdomWarRank.Response getKingdomWarRank(RequestContext context, RPCGetKingdomWarRank.Request request) {
        RPCGetKingdomWarRank.Response response = new RPCGetKingdomWarRank.Response();
        response.ranks = KingdomWarService.instance.getRankList(context.getUser().getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCSetKingdomMember.Response setKingdomMember(RequestContext context, RPCSetKingdomMember.Request request) {
        UserInfo user = context.getUser();
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null) {
            Assertion.isFalse(war.inMoveCityStage(), RPCErrorType.ErrorCrossKingdomWarSetKingdomMemberLimit, "user %d not allowed to set kingdom member before cross war start ", user.getId());
        }

        UserInfo targetUser = AccountService.instance.getUserInfo(request.userId);
        Assertion.notNull(targetUser, RPCErrorType.ErrorDataError, "target user %d not exists", request.userId);

        Assertion.isTrue(user.getFromServerId() == targetUser.getFromServerId(), RPCErrorType.ErrorKingdomOfficerServerDiffenerce, " user %d from server %d , target user %d from server %d", user
                .getId(), user.getFromServerId(), targetUser.getId(), targetUser.getFromServerId());

        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        Assertion.notNull(kingdomInfo, RPCErrorType.ErrorNoKing, "no kingdom war finished");

        List<ViewKingdomUser> list = Lists.newArrayList();
        List<Long> changeUsers = Lists.newArrayList();

        int gid = request.gid;
        int mondifyGid = request.gid;
        if (gid == 0) {
            KingdomMember member = KingdomService.instance.findKingdomMemberByUserId(kingdomInfo, targetUser.getId());
            Assertion.notNull(member, RPCErrorType.ErrorTKNodeBeenAttacked, "user %d is not a kingdom member ", targetUser.getId());
            Assertion.isFalse(GlobalType.isKing(member.getGid()), RPCErrorType.ErrorDataError, "user %d must not be a king", member.getUserId());
            if(GlobalType.isKingHelper(member.getGid())) {
            	Assertion.isTrue(KingdomService.instance.isCurrentKing(user.getId()), "user %d is not king ", user.getId());
            }else {
            	Assertion.isTrue(KingdomService.instance.isCurrentKing(user.getId()) || KingdomService.instance.isCurrentKingHelper(user.getId()), "user %d is not king or king helper", user.getId());
			}
            member.setUserId(KingdomMember.DefaultUser);
            KingdomService.instance.update(member);

            CommonResponse.getUpdate(targetUser.getId()).kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(targetUser.getId());
            CommonResponse.getUpdate(targetUser.getId()).kingdomHelperGid = KingdomService.instance.getKingdomHelperGid(targetUser.getId());

            list.add(ViewService.instance.createViewKingdomUser(member));
            changeUsers.add(member.getUserId());
        } else {
        	int tickerType = 0;//默认是总统操作
            if(kingdomInfo.isQueen()) {
            	tickerType = 1;
            }
            if(KingdomService.instance.isCurrentKingHelper(user.getId())) {
            	tickerType = 2;
            }
            if (GlobalType.isKing(gid)) {
                Assertion.notNull(kingdomInfo, RPCErrorType.ErrorNoKing, "kingdom info not exists");
                Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d has not join alliance", user.getId());
                Assertion.isTrue(AllianceService.instance.isAllianceChief(user.getId()), RPCErrorType.ErrorDataError, "user %d is not the chief of an alliance %d", user.getId(), user.getAllianceId());
                Assertion.isTrue(KingdomService.instance.isCurrentWinAllianceId(user.getAllianceId()), RPCErrorType.ErrorDataError, "alliance %d is not the win alliance in the war", user
                        .getAllianceId());
                LoggerService.debug("setKingdomMember currentKingid :{}",kingdomInfo.getKingId());
                Assertion.isTrue(kingdomInfo.getKingId() == KingdomMember.DefaultUser, RPCErrorType.ErrorDataError, "kingdom %d already has a king", kingdomInfo.getKingId());

                AllianceMember allianceMember = AllianceService.instance.getAllianceMember(user.getAllianceId(), targetUser.getId());
                Assertion.isTrue(allianceMember != null && allianceMember.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorDataError, "user %d not in alliance %d", targetUser.getId(), user
                        .getAllianceId());

                kingdomInfo.setKingId(targetUser.getId());
                kingdomInfo.setKingName(targetUser.getName());
                kingdomInfo.setKingTime(Time.nowInt());

                Map<Integer, Integer> packages = Maps.newHashMap();
                for (KingdomPackageConf conf : ConfigManager.getInstance().getKingdomPackageConfMap().values()) {
                    packages.put(conf.getGid(), conf.getCount());
                }
                kingdomInfo.setPackages(packages);
                KingdomService.instance.update(kingdomInfo);

                boolean success = SSOService.instance.changeServerKing(ConstantConfig.server_id, targetUser.getName(), null, null, null, kingdomInfo.isQueen(), null);
                Assertion.isTrue(success, RPCErrorType.ErrorDataError, "change kingdom king name error");

                KingdomService.instance.setKingdomMember(targetUser.getId(), gid);

                KingdomService.instance.pushSetKingMsg(Lists.newArrayList(user.getId(), targetUser.getId()));

                ViewUserSimple kingInfo = ViewService.instance.createKingInfoView();
                List<Long> members = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
                for (long temp : members) {
                    CommonResponse.getUpdate(temp).kingInfo = kingInfo;
                }
                changeUsers.add(targetUser.getId());
                CityBuffService.instance.addTitleSkinBuff(targetUser, GlobalType.itemTitlePresident);
                
                Mails.sendKingdomPresidentPackageMail(targetUser);
                ExpeditionWarDbToolManager.instance.setKingSuit(kingdomInfo.getKingId());
                
            } else if (GlobalType.isOfficer(gid) || GlobalType.isKingHelper(gid)) {
            	boolean isGidHelper = GlobalType.isKingHelper(gid);
            	if(isGidHelper) {
            		Assertion.isTrue(KingdomService.instance.isCurrentKing(user.getId()), "user %d is not king", user.getId());
            	}else {
            		Assertion.isTrue(KingdomService.instance.isCurrentKing(user.getId()) || KingdomService.instance.isCurrentKingHelper(user.getId()), "user %d is not king or helper", user.getId());
            	}
                
                Assertion.isTrue(user.getId() != targetUser.getId(), RPCErrorType.ErrorDataError, "user %d is king , not allow to be a kingdom member", user.getId());
                MapNodeManager.getInstance().lockUser(kingdomInfo.getKingId());//锁总统 避免助手和总统同时操作引起一个人设置两个官职或一个官职给两个人
                FrequencyManager.checkFreq("setKingdomMember", user.getId());
                KingdomMember oldMember = KingdomService.instance.findKingdomMemberByUserId(kingdomInfo, targetUser.getId());
                if (oldMember == null) { // 尚未被任命的玩家
                    KingdomMember newMember = null;
                    if(isGidHelper) {
                    	newMember = KingdomService.instance.findKingdomHelperByGid(kingdomInfo, gid);
                    }else {
                    	newMember = KingdomService.instance.findKingdomMemberByGid(kingdomInfo, gid);
					}
                    if (newMember == null) {
                        newMember = new KingdomMember();
                        newMember.setGid(gid);
                        newMember.setWarId(kingdomInfo.getWarId());
                        newMember.setAppointmentTime(Time.nowInt());
                        newMember.setUserId(targetUser.getId());
                        KingdomService.instance.create(newMember);
                        list.add(ViewService.instance.createViewKingdomUser(newMember));
                        changeUsers.add(targetUser.getId());
                    } else {
                        Assertion.isTrue(newMember.getUserId() == KingdomMember.DefaultUser, RPCErrorType.ErrorKingdomMemberSet, "kingdom member change error ");
                        Assertion.isTrue(newMember.getNextAppointmentTime() < Time.nowInt(), RPCErrorType.ErrorDataError, "change kingdom member too frequency");

                        newMember.setUserId(targetUser.getId());
                        newMember.setAppointmentTime(Time.nowInt());
                        KingdomService.instance.update(newMember);

                        list.add(ViewService.instance.createViewKingdomUser(newMember));
                        changeUsers.add(targetUser.getId());
                    }
                } else { // 已经被任命的玩家
                    changeUsers.add(oldMember.getUserId());
                    changeUsers.add(targetUser.getId());
                    KingdomMember newMember = null;
                    if(isGidHelper) {
                    	newMember = KingdomService.instance.findKingdomHelperByGid(kingdomInfo, gid);
                    }else {
                    	newMember = KingdomService.instance.findKingdomMemberByGid(kingdomInfo, gid);
					}
                    Assertion.isTrue(oldMember.getGid() != GlobalType.kingdomKing.id(), RPCErrorType.ErrorDataError, "can not change king");
                    if (newMember == null) {
                        oldMember.setUserId(KingdomMember.DefaultUser);
                        KingdomService.instance.update(oldMember);

                        newMember = new KingdomMember();
                        newMember.setGid(request.gid);
                        newMember.setWarId(kingdomInfo.getWarId());
                        newMember.setAppointmentTime(Time.nowInt());
                        newMember.setUserId(targetUser.getId());
                        KingdomService.instance.create(newMember);

                        list.add(ViewService.instance.createViewKingdomUser(oldMember));
                        list.add(ViewService.instance.createViewKingdomUser(newMember));
                    } else {
                        // Assertion.isTrue(newMember.getUserId() ==
                        // KingdomMember.DefaultUser,
                        // RPCErrorType.ErrorKingdomMemberSet, "kingdom member
                        // change error mem gid=" + newMember.getGid());
                        Assertion.isTrue(newMember.getNextAppointmentTime() < Time.nowInt(), RPCErrorType.ErrorDataError, "change kingdom member too frequency");
                        oldMember.setUserId(KingdomMember.DefaultUser);
                        KingdomService.instance.update(oldMember);

                        newMember.setAppointmentTime(Time.nowInt());
                        newMember.setUserId(targetUser.getId());
                        KingdomService.instance.update(newMember);

                        list.add(ViewService.instance.createViewKingdomUser(oldMember));
                        list.add(ViewService.instance.createViewKingdomUser(newMember));
                    }
                }
                List<KingdomMember> members = KingdomService.instance.findCurrentKingdomMembers();

                for (KingdomMember oldMem : members) {
                    if (oldMem.getWaitList().contains(targetUser.getId())) {
                        oldMem.getWaitList().remove(new Long(targetUser.getId()));
                        KingdomService.instance.update(oldMem);
                    }
                }
                KingdomMemberRequestService.instance.removeAllReq(kingdomInfo.getWarId(), targetUser.getId());
                
                CommonResponse.getUpdate(targetUser.getId()).kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(targetUser.getId());
                CommonResponse.getUpdate(targetUser.getId()).kingdomHelperGid = KingdomService.instance.getKingdomHelperGid(targetUser.getId());
                CommonResponse.getUpdate(targetUser.getId()).userInfo = ViewService.instance.createSimplestUserInfoView(targetUser.getId());
            } else {
                throw RPCExceptions.unknow();
            }

            KingdomWarService.instance.setKingdomMemberTicker(targetUser.getName(), gid, tickerType);
        }

        Mails.sendKingdomMemberMail(kingdomInfo, targetUser.getId(), gid);

        CityService.instance.refreshUserEffects(targetUser);

        KingdomService.instance.syncCityNodeView(Sets.newHashSet(user.getId(), targetUser.getId()));

        if (kingdomInfo.isCrossWar()) {
            CrossKingdomWar crosswar = CrossKingdomWarDataManager.instance.getWarMap().get(kingdomInfo.getWarId());
            if (crosswar != null) {
                CrossKingdomWarFightService.instance.tryUpdateOfficerToAtkSvr(crosswar, ConstantConfig.server_id);
            }
        }

        SpaceWarOfficerManager.instance.tryUpdateOfficerToOtherSvr(changeUsers);

        RPCSetKingdomMember.Response response = new RPCSetKingdomMember.Response();
        response.kingdomMember = list;
        List<ViewUserSimple> users = Lists.newArrayList();
        KingdomMemberRequest req = KingdomMemberRequestService.instance.getMemberRequestByGid(kingdomInfo.getWarId(), mondifyGid);
        if (req != null) {
            for (long userId : req.getCandidateList()) {
                ViewUserSimple view = ViewService.instance.createUserInfoView(userId);
                if (view != null) {
                    users.add(view);
                }
            }
        }
        response.users = users;
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetKingdomMember.Response getKingdomMember(RequestContext context, RPCGetKingdomMember.Request request) {
        if (request.serverId != null && request.serverId != 0 && request.serverId != ConstantConfig.server_id) {
            request.requestUserId = context.getUser().getId();
            return GSService.instance.tryForwardRequest(request.serverId, request, RPCGetKingdomMember.Response.class);
        } else {
            List<ViewKingdomUser> kingdomUsers = Lists.newArrayList();

            Set<Integer> gids = Sets.newHashSet(ConfigManager.getInstance().getKingdomMemberConfMap().keySet());

            Map<Integer, KingdomMember> memberMap = Maps.newHashMap();
            KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
            if (kingdomInfo != null) {
                List<KingdomMember> members = KingdomService.instance.findCurrentKingdomMembers();
                for (KingdomMember mem : members) {
                    memberMap.put(mem.getGid(), mem);
                }
            }
            for (int gid : gids) {
                ViewKingdomUser kingdomUser = null;
                KingdomMember mem = memberMap.get(gid);
                if (mem == null) {
                    kingdomUser = new ViewKingdomUser();
                    kingdomUser.kingdomMemberGid = gid;
                    kingdomUser.kingdomMemberLeftTime = 0;
                } else {
                    kingdomUser = ViewService.instance.createViewKingdomUser(mem);
                }
                if (kingdomUser != null) {
                    if (gid != GlobalType.kingdomKing.id() && kingdomInfo != null && context.getUser() != null) {
                        KingdomMemberRequest req = KingdomMemberRequestService.instance.getMemberRequestByGid(kingdomInfo.getWarId(), gid);
                        if (req != null) {
                            kingdomUser.reqNum = req.getCandidateNum();
                            if (request.requestUserId == null) {
                                kingdomUser.isReq = req.getCandidateList().contains(context.getUser().getId());
                            }
                        }
                    }
                    kingdomUsers.add(kingdomUser);
                }
            }

            RPCGetKingdomMember.Response response = new RPCGetKingdomMember.Response();
            response.kingdomName = KingdomService.instance.getKingdomName();
            response.members = kingdomUsers;
            return response;
        }
    }

    @RPCMethodAnnotation
    public RPCGetKingdomSetting.Response getKingdomSetting(RequestContext context, RPCGetKingdomSetting.Request request) {
        if (request.serverId != null && request.serverId != 0 && request.serverId != ConstantConfig.server_id) {
            return GSService.instance.tryForwardRequest(request.serverId, request, RPCGetKingdomSetting.Response.class);
        } else {
            RPCGetKingdomSetting.Response response = new RPCGetKingdomSetting.Response();

            KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
            Assertion.notNull(kingdomInfo, RPCErrorType.ErrorNoKing, "kingdom info not exists");
            response.kingdomName = KingdomService.instance.getKingdomName();
            response.setKingdomNameTime = kingdomInfo.changeKingdomNameTimeCD();
            response.kingdomFlag = KingdomService.instance.getKingdomFlag();
            response.kingdomResource = kingdomInfo.getResourceGid();
            response.kingdomResourceTime = kingdomInfo.changeResourceTimeCD();
            response.kingdomQueen = KingdomService.instance.getKigndomQueen();
            return response;
        }
    }

    @RPCMethodAnnotation
    public RPCSetKingdomSetting.Response setKingdomSetting(RequestContext context, RPCSetKingdomSetting.Request request) {
        UserInfo user = context.getUser();
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        Assertion.notNull(kingdomInfo, RPCErrorType.ErrorNoKing, "user %d , king not exists", context.getUser().getId());
        Assertion.isTrue(KingdomService.instance.isCurrentKing(user.getId()), RPCErrorType.ErrorDataError, "user %d is not king", user.getId());

        if (request.kingdomName != null && !request.kingdomName.trim().isEmpty()) {
            Assertion.isTrue(kingdomInfo.changeKingdomNameTimeCD() <= 0, RPCErrorType.ErrorDataError, "kingdom name cd");
            if (!kingdomInfo.getKingdomName().trim().isEmpty()) {
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getChangeKingdomNameMojo());
            }
            String newKingdomName = request.kingdomName;
            newKingdomName = GameUtility.eraseEmojis(newKingdomName).trim();
            Assertion.isTrue(newKingdomName.length() > 1 && newKingdomName.length() < 17, RPCErrorType.ErrorDataError, "kingdom name error");
            boolean success = SSOService.instance.changeServerKing(ConstantConfig.server_id, null, newKingdomName, null, null, kingdomInfo.isQueen(), null);
            Assertion.isTrue(success, RPCErrorType.ErrorDataError, "change kingdom name error");

            kingdomInfo.setKingdomName(newKingdomName);
            kingdomInfo.setKingdomNameTime(Time.nowInt());

            KingdomWarService.instance.setKingdomSettingTicker(TickerNoticeType.KingdomWarChangeKingdomName, kingdomInfo);
        }

        if (request.kingdomFlag != null && request.kingdomFlag != 0) {
            boolean success = SSOService.instance.changeServerKing(ConstantConfig.server_id, null, null, request.kingdomFlag, null, kingdomInfo.isQueen(), null);
            Assertion.isTrue(success, RPCErrorType.ErrorDataError, "change kingdom flag error");

            kingdomInfo.setKingdomFlag(request.kingdomFlag);

            KingdomWarService.instance.setKingdomSettingTicker(TickerNoticeType.KingdomWarChangeFlag, kingdomInfo);
        }

        if (request.kingdomResource != null && request.kingdomResource != 0) {
            Assertion.isTrue(kingdomInfo.changeResourceTimeCD() == 0, RPCErrorType.ErrorDataError, "");
            kingdomInfo.setResourceGid(request.kingdomResource);
            kingdomInfo.setResourceTime(Time.nowInt());
            KingdomWarService.instance.setKingdomSettingTicker(TickerNoticeType.KingdomResourceChange, kingdomInfo);
        }

        if (request.kingdomQueen != null) {
            boolean success = SSOService.instance.changeServerKing(ConstantConfig.server_id, null, null, null, null, request.kingdomQueen, null);
            Assertion.isTrue(success, RPCErrorType.ErrorDataError, "change kingdom king name error");

            kingdomInfo.setQueen(request.kingdomQueen);
        }

        KingdomService.instance.update(kingdomInfo);

        if (request.kingdomQueen != null) {
            MapNodeManager.getInstance().syncCityNodeView(user);
        }

        RPCSetKingdomSetting.Response response = new RPCSetKingdomSetting.Response();
        response.kingdomName = KingdomService.instance.getKingdomName();
        response.setKingdomNameTime = kingdomInfo.changeKingdomNameTimeCD();
        response.kingdomFlag = KingdomService.instance.getKingdomFlag();
        response.kingdomResource = kingdomInfo.getResourceGid();
        response.kingdomResourceTime = kingdomInfo.changeResourceTimeCD();
        response.kingdomQueen = KingdomService.instance.getKigndomQueen();
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryKings.Response queryKings(RequestContext context, RPCQueryKings.Request request) {
        if (request.serverId != null && request.serverId != 0 && request.serverId != ConstantConfig.server_id) {
            return GSService.instance.tryForwardRequest(request.serverId, request, RPCQueryKings.Response.class);
        } else {
        	 RPCQueryKings.Response response = new RPCQueryKings.Response();
             response.kings = QueryKingsOptimize.instance.getKings();
             response.mergeKings=  QueryKingsOptimize.instance.getMergeKings();
             return response;
        }
    }

    @RPCMethodAnnotation
    public RPCGetKingdomPackage.Response getKingdomPackage(RequestContext context, RPCGetKingdomPackage.Request request) {
        RPCGetKingdomPackage.Response response = new RPCGetKingdomPackage.Response();
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        if (kingdomInfo != null) {
            Map<Integer, Integer> kingdomPackage = Maps.newHashMap(kingdomInfo.getPackages());
            for (int gid : ConfigManager.getInstance().getKingdomPackageConfMap().keySet()) {
                if (!kingdomPackage.containsKey(gid)) {
                    kingdomPackage.put(gid, 0);
                }
            }
            response.packages = GameUtility.convertMapToIntList(kingdomPackage);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCUseKingdomPackage.Response useKingdomPackage(RequestContext context, RPCUseKingdomPackage.Request request) {
        UserInfo user = context.getUser();

        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        Assertion.notNull(kingdomInfo, RPCErrorType.ErrorNoKing, "user %d , king not exists", user.getId());
        boolean canUse = KingdomService.instance.isCurrentKing(user.getId()) || KingdomService.instance.isCurrentKingHelper(user.getId());
        Assertion.isTrue(canUse, RPCErrorType.ErrorDataError, "user %d is not a king or king helper", user.getId());

        UserInfo targetUser = AccountService.instance.getUserInfo(request.userId);
        Assertion.notNull(targetUser, RPCErrorType.ErrorDataError, "target user %d not exists", request.userId);

        int targetUserCityLevel = CityService.instance.getCityLevel(targetUser.getId());
        Assertion.isTrue(targetUserCityLevel >= GlobalConf.instance.getBlacklandLimitLevel(), RPCErrorType.ErrorGiveUserKingdomPackageCityLevelLimit, "target user %d city level limit", targetUser
                .getId());

        KingdomPackageConf conf = ConfigManager.getInstance().getKingdomPackageConfMap().get(request.gid);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "kingdom package conf %d not exists", request.gid);
        
        MapNodeManager.getInstance().lockUser(kingdomInfo.getKingId());
        FrequencyManager.checkFreq("useKingdomPackage", user.getId());
        
        Set<KingdomPackageLog> logs = KingdomService.instance.findKingdomPackageLogs(kingdomInfo);
        for (KingdomPackageLog log : logs) {
            Assertion.isTrue(log.getUserId() != targetUser.getId(), RPCErrorType.ErrorGiveUserKingdomPackageRepeated, "user %d can not get a package twice", targetUser.getId());
        }
        
        Assertion.isTrue(kingdomInfo.getPackages().containsKey(conf.getGid()), RPCErrorType.ErrorDataError, "kingdom %d package %d not enough", kingdomInfo.getWarId(), conf.getGid());
        int left = kingdomInfo.getPackages().get(conf.getGid()) - 1;
        Assertion.isTrue(left >= 0, RPCErrorType.ErrorTKNodeBeenAttacked, "kingdom %d package %d not enough", kingdomInfo.getWarId(), conf.getGid());
        kingdomInfo.getPackages().put(conf.getGid(), left);
        KingdomService.instance.update(kingdomInfo);

        
        KingdomPackageLog log = new KingdomPackageLog();
        log.setWarId(kingdomInfo.getWarId());
        log.setUserId(targetUser.getId());
        log.setGid(conf.getGid());
        log.setUseTime(Time.nowInt());
        if(KingdomService.instance.isCurrentKingHelper(user.getId())){
        	log.setHelper(1);
        }
        KingdomService.instance.create(log);

        Mails.sendKingdomGiftMail(kingdomInfo, targetUser.getId(), conf);

        RPCUseKingdomPackage.Response response = new RPCUseKingdomPackage.Response();
        List<Integer> packages = GameUtility.convertMapToIntList(kingdomInfo.getPackages());
        response.packages = packages;
        CommonResponse.getUpdate(kingdomInfo.getKingId()).kingdomPackageNum = packages;
        KingdomMember mem = KingdomService.instance.findKingdomHelperByGid(kingdomInfo, GlobalType.kingdomHelper.id());
        if (mem != null) {
            CommonResponse.getUpdate(mem.getUserId()).kingdomPackageNum = packages;
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetKingdomPackageHistory.Response getKingdomPackageHistory(RequestContext context, RPCGetKingdomPackageHistory.Request request) {
        RPCGetKingdomPackageHistory.Response response = new RPCGetKingdomPackageHistory.Response();
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        if (kingdomInfo == null) {
            LoggerService.error("user " + context.getUser().getId() + "  ,  kingdom info not exists");
        } else {
            Set<KingdomPackageLog> logs = KingdomService.instance.findKingdomPackageLogs(kingdomInfo);
            for (KingdomPackageLog log : logs) {
                ViewUserSimple kingdomUser = ViewService.instance.createSimpleUserInfoView(log.getUserId());
                kingdomUser.kingdomGiftPackage = log.getGid();
                kingdomUser.kingdomGiftPackageTime = log.getUseTime();
                kingdomUser.kingdomHelper = log.getHelper() == 1;
                response.users.add(kingdomUser);
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCSearchKingdomAlliance.Response searchKingdomAlliance(RequestContext context, RPCSearchKingdomAlliance.Request request) {
        UserInfo user = context.getUser();

        long targetAllianceId = AllianceInfo.NO_ALLIANCE;
        if (user.hasAlliance()) {
            List<AllianceRelation> relations = AllianceRelationService.instance.findByOwnerId(user.getAllianceId());

            long maxAlliancePower = Integer.MIN_VALUE;
            for (AllianceRelation relation : relations) {
                if (request.good == 0 && relation.getRelation() == AllianceRelationType.enemy) {
                    WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(relation.getTargetAllianceId());
                    if (worldAlliance != null) {
                        if (worldAlliance.getPower() > maxAlliancePower) {
                            maxAlliancePower = worldAlliance.getPower();
                            targetAllianceId = relation.getTargetAllianceId();
                        }
                    }
                }
            }

            if (targetAllianceId == AllianceInfo.NO_ALLIANCE) {
                targetAllianceId = user.getAllianceId();
            }
        } else {
            Ranking ranking = RankingManager.instance.get(RankInfoType.AlliancePower);

            List<RankUnit> units = ranking.topN(1);
            if (units.size() > 0) {
                targetAllianceId = units.get(0).getId();
            }
        }

        RPCSearchKingdomAlliance.Response response = new RPCSearchKingdomAlliance.Response();
        response.users = AllianceService.instance.getAllianeMemberViewList(user,targetAllianceId);
        return response;
    }

    @RPCMethodAnnotation
    public void sendKingdomMemberRequest(RequestContext context, RPCSendKingdomMemberRequest.Request request) {
        UserInfo user = context.getUser();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getKingdomMemberRequestCityLevel(), RPCErrorType.ErrorDataError, "user %d kingdom member request city level limit", user.getId());
        Assertion.isTrue(request.gid != GlobalType.kingdomKing.id(), RPCErrorType.ErrorDataError, "not allowed to send kingdom king request");
        Assertion.isTrue(request.gid != GlobalType.kingdomHelper.id(), RPCErrorType.ErrorDataError, "not allowed to send kingdom helper request");

        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        Assertion.notNull(kingdomInfo, RPCErrorType.ErrorDataError, "has no current king info");
        Assertion.isTrue(kingdomInfo.getKingId() != 0, RPCErrorType.ErrorDataError, "no king cant sendKingdomMemberRequest");
        Assertion.isTrue(user.getId() != kingdomInfo.getKingId(), RPCErrorType.ErrorDataError, "king cant sendKingdomMemberRequest");

        KingdomMemberRequest req = KingdomMemberRequestService.instance.getMemberRequestByGid(kingdomInfo.getWarId(), request.gid);
        if (req == null) {
            req = new KingdomMemberRequest();
            req.setWarId(kingdomInfo.getWarId());
            req.setGid(request.gid);
            req.setLastResetTime(Time.nowLong());
            KingdomMemberRequestService.instance.create(req);
        }
        Assertion.isTrue(req.getCandidateNum() < GlobalConf.instance.getKingdomMemberRequestDailyLimit(), RPCErrorType.ErrorKingdomMemberReqLimit, "kingdom member gid request num %d is max",
                request.gid);
        
        KingdomMember mem = KingdomService.instance.findKingdomMemberByGid(kingdomInfo, request.gid);
        if (mem != null) {
            Assertion.isTrue(mem.getUserId() != user.getId() && !mem.getWaitList().contains(user.getId()), RPCErrorType.ErrorDataError, "user %d multi set kingdom member error", user.getId());
        }
        req.addCandidate(user.getId());
        KingdomMemberRequestService.instance.update(req);
    }

    @RPCMethodAnnotation
    public RPCAppointmentKingdomMember.Response appointmentKingdomMember(RequestContext context, RPCAppointmentKingdomMember.Request request) {
        UserInfo user = context.getUser();
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null) {
            Assertion.isFalse(war.inMoveCityStage(), RPCErrorType.ErrorCrossKingdomWarSetKingdomMemberLimit, "user %d not allowed to set kingdom member before cross war start ", user.getId());
        }
        Assertion.isTrue(request.gid > 0, RPCErrorType.ErrorDataError, "request gid =0 ");
        int gid = request.gid;
        List<Long> targetIds = Lists.newArrayList();
        if (request.targetUserIds != null) {
            targetIds.addAll(request.targetUserIds);
        }
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        Assertion.notNull(kingdomInfo, RPCErrorType.ErrorNoKing, "no kingdom war finished");
        KingdomMemberRequest req = KingdomMemberRequestService.instance.getMemberRequestByGid(kingdomInfo.getWarId(), request.gid);
        if (req == null) {
            req = new KingdomMemberRequest();
            req.setCandidateNum(0);
            req.setGid(request.gid);
            req.setWarId(kingdomInfo.getWarId());
            KingdomMemberRequestService.instance.create(req);

        }
        Assertion.notNull(req, RPCErrorType.ErrorKingdomMemberSet, "appointment Kingdom Member the member  %d request list not exists", gid);

        KingdomMember newMember = KingdomService.instance.findKingdomMemberByGid(kingdomInfo, gid);
        Assertion.notNull(newMember, RPCErrorType.ErrorKingdomMemberSet, "appointment Kingdom Member the member %d not exists", gid);

        // Assertion.isTrue(targetIds.size() < KingdomMember.waitMaxSize,
        // RPCErrorType.ErrorKingdomMemberSet, " appointment wait size > %d ",
        // KingdomMember.waitMaxSize);
        for (Long targetUserId : newMember.getWaitList()) {
            req.addCandidate(targetUserId);
        }
        newMember.setWaitList(targetIds);
        if (newMember.getWaitList().size() > KingdomMember.waitMaxSize) {
            newMember.setWaitList(newMember.getWaitList().subList(0, KingdomMember.waitMaxSize));
        }

        for (Long targetUserId : newMember.getWaitList()) {
            UserInfo targetUser = AccountService.instance.getUserInfo(targetUserId);
            Assertion.notNull(targetUser, RPCErrorType.ErrorDataError, "target user %d not exists", targetUserId);

            Assertion.isTrue(user.getFromServerId() == targetUser.getFromServerId(), RPCErrorType.ErrorKingdomOfficerServerDiffenerce, " user %d from server %d , target user %d from server %d", user
                    .getId(), user.getFromServerId(), targetUser.getId(), targetUser.getFromServerId());
            Assertion.isTrue(req.getCandidateList().contains(targetUser.getId()), RPCErrorType.ErrorKingdomMemberSet, "appointment Kingdom Member the member %d request list not contains the user %d",
                    gid, targetUser.getId());
            req.removeCandidate(targetUserId);
        }

        KingdomService.instance.update(newMember);
        KingdomMemberRequestService.instance.update(req);

        ViewKingdomUser kingdomUser = ViewService.instance.createViewKingdomUser(newMember);
        kingdomUser.reqNum = req.getCandidateNum();
        kingdomUser.isReq = req.getCandidateList().contains(context.getUser().getId());
        List<ViewKingdomUser> updatelist = Lists.newArrayList();
        updatelist.add(kingdomUser);
        RPCAppointmentKingdomMember.Response response = new RPCAppointmentKingdomMember.Response();
        response.kingdomMember = updatelist;
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryKingdomMemberRequest.Response queryKingdomMemberRequest(RequestContext context, RPCQueryKingdomMemberRequest.Request request) {
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        Assertion.notNull(kingdomInfo, RPCErrorType.ErrorDataError, "has no current king info");
        List<ViewUserSimple> users = Lists.newArrayList();
        KingdomMemberRequest req = KingdomMemberRequestService.instance.getMemberRequestByGid(kingdomInfo.getWarId(), request.gid);
        if (req != null) {
            for (long userId : req.getCandidateList()) {
                ViewUserSimple view = ViewService.instance.createUserInfoView(userId);
                if (view != null) {
                    users.add(view);
                }
            }
        }
        RPCQueryKingdomMemberRequest.Response response = new RPCQueryKingdomMemberRequest.Response();
        response.users = users;
        return response;
    }
}
