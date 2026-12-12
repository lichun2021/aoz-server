package com.camelgames.doomsdayserver.survivalwar.schedules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalMailCate;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliLadderScoreConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalAlliInfo;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarMailManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class UpdateSurvivalActServerEvent extends ScheduleEvent {
    public static AtomicLong counter = new AtomicLong(0);

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        long i = counter.incrementAndGet() % 2;
        if (i == 0) {
            initAlliances();
            updateAlliMatchScore();
        } else {
            sendMails();
        }
    }

    /**
     * 初始化参与活动服务器的TOP4联盟
     */
    private void initAlliances() {
        List<SurvivalActServer> actSvrList = SurvivalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + SurvivalActServer.EntryTableName + " where server_id=" + ConstantConfig.server_id,
                SurvivalActServer.class, new Object[] {});
        for (SurvivalActServer actSvr : actSvrList) {
            if (actSvr.getInitTime() > 0) {
                continue;
            }
            LoggerService.debug("UpdateSurvivalActServerEvent actId:{}, actSvrId:{}", actSvr.getActId(), actSvr.getServerId());
            SurvivalWarActivityConf conf = SurvivalWarActivityManager.instance.getActById(actSvr.getActId());
            if (conf == null) {
                continue;
            }
            SurvivalAct act = SurvivalWarDataManager.instance.getActById(actSvr.getActId());
            if (act == null || act.getChooseTime() > Time.nowLong()) {
                continue;
            }
            LinkedHashMap<Long, ViewSurvivalAlliInfo> topMap = Maps.newLinkedHashMap();
            SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
            boolean isTestServer = SystemConfigService.instance.isTestServer();
            int joinRankRequirement = isTestServer? 20 : constantConf.getJoinRankRequirement();//每个服取多少个联盟
            List<RankUnit> units = RankingManager.instance.get(RankInfoType.AlliancePower).topN(joinRankRequirement);
            List<Integer> matchCoefficient = constantConf.getMatchCoefficient();
            int a = matchCoefficient.get(0);
            int b = matchCoefficient.get(1);
            int c = matchCoefficient.get(2);
            int d = matchCoefficient.get(3);
            int e = matchCoefficient.get(4);
            int f = matchCoefficient.get(5);
            int g = matchCoefficient.get(6);
            int i = 1;
            for (RankUnit unit : units) {
                if (topMap.size() >= joinRankRequirement) {
                    break;
                }
                ViewSurvivalAlliInfo info = SurvivalWarService.instance.createSurvivalAlliInfo(unit.getId());
                if (info == null) {
                    continue;
                }
                long alliancePower = AllianceService.instance.getAlliancePower(unit.getId(),true);
                long allianceTroopPower = AllianceService.instance.getAllianceTroopPower(unit.getId(),true);
                long allianceTop5Power = AllianceService.instance.getAllianceTopNPower(unit.getId(), 5,true);
                long allianceTop5TroopPower = AllianceService.instance.getAllianceTopNTroopPower(unit.getId(), 5,true);

                info.rank = i;
                info.power = alliancePower;
                info.troopPower = allianceTroopPower;
                info.top5Power = allianceTop5Power;
                info.top5TroopPower = allianceTop5TroopPower;
                int serverCount = SurvivalWarDbToolManager.instance.getServerCount(act.getActId());
                double serverRadio = Math.pow(((double) serverCount / (serverCount + ConstantConfig.server_id)), (double)g/10);

                //匹配费=实力分*服务器修正		
                //实力分=联盟真实战力*a+min(联盟部队战力*b,联盟真实战力*c）+联盟战力前5玩家的真实战力*d+min（联盟战力前5玩家的部队战力*e，联盟战力前5玩家的真实战力*f）													
                //服务器修正=（最大服务器编号/(本服编号+最大服务器编号))^(g/10)
                long alliancePowerWithoutTroop = alliancePower - allianceTroopPower;
                long allianceTop5PowerWithoutTroop = allianceTop5Power - allianceTop5TroopPower;
                
                long matchScore = (long) ((alliancePowerWithoutTroop * a + Math.min(allianceTroopPower *b, alliancePowerWithoutTroop*c) + allianceTop5PowerWithoutTroop*d +
                		Math.min(allianceTop5TroopPower*e, allianceTop5PowerWithoutTroop * f)) * serverRadio);
                info.initMatchScore = matchScore;
                info.matchScore = matchScore;
                LoggerService.debug("UpdateSurvivalActServerEvent alliInfo id:{},serverId:{},matchScore:{} ,  alliancePower:{},allianceTroopPower:{},allianceTop5Power:{},allianceTop5TroopPower:{},serverRatio:{}", info.id, info.serverId, info.matchScore,
                		alliancePower,allianceTroopPower,allianceTop5Power,allianceTop5TroopPower,serverRadio);
                topMap.put(info.id, info);
                i++;
            }
            Map<Long, SurvivalAlliInfo> infoMap = SurvivalWarDbToolManager.instance.findAlliMap(topMap.keySet());

            String allianceName = "";
            Map<Long, List<Integer>> ladderMap = new HashMap<>();
            for (long allianceId : topMap.keySet()) {
                boolean sendMail = false;
                SurvivalAlliInfo info = infoMap.get(allianceId);
                ViewSurvivalAlliInfo view = topMap.get(allianceId);
                if (info == null) {
                    info = new SurvivalAlliInfo();
                    info.fillData(view);
                    //初始创建的时候随机选择战斗时间
                    List<Integer> confFightTime = constantConf.getFightTime();
                    List<Integer> randomTimes = selectRandomElements(confFightTime, 1);
                    info.setChooseTime(randomTimes);
                    info.setDanGrading(1);
                    SurvivalWarDbToolManager.instance.createSurvivalAlliInfo(info);
                } else {
                    info.fillData(topMap.get(allianceId));
                    SurvivalWarDbToolManager.instance.updateSurvivalAlliInfo(info);
                    sendMail = true;
                }
                actSvr.getTopAlliances().add(allianceId);
                allianceName = allianceName + "(" + view.shortName + ") " + view.name + "\r\n";

                SurvivalWarAlliLadder alliLadder = SurvivalWarService.instance.findSurvivalWarAlliLadder(allianceId, act.getActId());
                if (alliLadder == null) {
                    alliLadder = new SurvivalWarAlliLadder();
                    alliLadder.setActivityId(act.getActId());
                    alliLadder.setAllianceId(allianceId);
                    alliLadder.setServerId(actSvr.getServerId());
                    alliLadder.setSeasonIdx(act.getSeason());
                    int oldLadderXp = info.getDanGrading();
                    alliLadder.setLadderXp(oldLadderXp);
                    SurvivalWarService.instance.create(alliLadder);
                }
                if (sendMail) {
                    List<SurvivalWarAlliLadder> ladders = SurvivalWarService.instance.findSurvivalWarAlliLadderList(SurvivalWarDbToolManager.instance.getWriteDbTool(), allianceId, 2);
                    if (ladders.size() == 2) {
                        Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(allianceId);
                        SurvivalWarMailManager.sendMail(userIds, SurvivalMailCate.SeasonStartRank, String.valueOf(ladders.get(1).getLadderXp()), String.valueOf(ladders.get(0).getLadderXp()));
                    }
                }
            }
            actSvr.setInitTime(Time.nowLong());
            SurvivalWarDbToolManager.instance.updateSurvivalActServer(actSvr);
            seasonStartBroadcastMail(conf, act.getSeason(), allianceName);
        }
    }
    
    
    private void updateAlliMatchScore() {
    	SurvivalAct curAct = SurvivalWarDataManager.instance.getCurAct();
    	if(curAct == null) {
    		return;
    	}
    	long now = Time.nowLong();
    	if(curAct.getRound() > 1 && now > curAct.getPrepareTime()-Time.Day && now < curAct.getPrepareTime()) {
    		SurvivalActServer actServer = SurvivalWarDbToolManager.instance.findSurvivalActServer(curAct.getActId(), ConstantConfig.server_id);
    		if(now - actServer.getUpdateMatchScoreTime() < Time.Day * 3) {
    			return;
    		}
    		SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
   		 	List<Integer> matchCoefficient = constantConf.getMatchCoefficient();
   		 	int a = matchCoefficient.get(0);
   		 	int b = matchCoefficient.get(1);
   		 	int c = matchCoefficient.get(2);
   		 	int d = matchCoefficient.get(3);
   		 	int e = matchCoefficient.get(4);
   		 	int f = matchCoefficient.get(5);
   		 	int g1 = matchCoefficient.get(6);
   		
	       	List<Long> topAlliances = actServer.getTopAlliances();
    		for(Long allianceId : topAlliances) {
    			//=============重新计算匹配分=================
    			long alliancePower = AllianceService.instance.getAlliancePower(allianceId,true);
                long allianceTroopPower = AllianceService.instance.getAllianceTroopPower(allianceId,true);
                long allianceTop5Power = AllianceService.instance.getAllianceTopNPower(allianceId, 5,true);
                long allianceTop5TroopPower = AllianceService.instance.getAllianceTopNTroopPower(allianceId, 5,true);

                int serverCount = SurvivalWarDbToolManager.instance.getServerCount(curAct.getActId());
                double serverRadio = Math.pow(((double) serverCount / (serverCount + ConstantConfig.server_id)), (double)g1/10);

                //匹配费=实力分*服务器修正		
                //实力分=联盟真实战力*a+min(联盟部队战力*b,联盟真实战力*c）+联盟战力前5玩家的真实战力*d+min（联盟战力前5玩家的部队战力*e，联盟战力前5玩家的真实战力*f）													
                //服务器修正=（最大服务器编号/(本服编号+最大服务器编号))^(g/10)
                long alliancePowerWithoutTroop = alliancePower - allianceTroopPower;
                long allianceTop5PowerWithoutTroop = allianceTop5Power - allianceTop5TroopPower;
                
                long initMatchScore = (long) ((alliancePowerWithoutTroop * a + Math.min(allianceTroopPower *b, alliancePowerWithoutTroop*c) + allianceTop5PowerWithoutTroop*d +
                		Math.min(allianceTop5TroopPower*e, allianceTop5PowerWithoutTroop * f)) * serverRadio);
    			
    			
    			SurvivalAlliInfo alliInfo = SurvivalWarDbToolManager.instance.findAlliInfo(allianceId);
    			alliInfo.setInitMatchScore(initMatchScore);
    			
    			
    			Map<Integer, Integer> roundRankMap = alliInfo.getRoundRankMap();
	            float rate = 1f;

	            for(Entry<Integer, Integer> entry : roundRankMap.entrySet()) {
	            	SurvivalWarAlliLadderScoreConf scoreConf = ConfigManager.getInstance().getSurvivalWarAlliLadderScoreConfMap().get(entry.getValue());
	            	rate *= (1+scoreConf.getMatchRate()); 
	            }
	            rate = Math.max(rate, constantConf.getMinMatchLimit());
	            rate = Math.min(rate, constantConf.getMaxMatchLimit());
	            long newMatchScore = (long) (initMatchScore * rate);
	            LoggerService.debug("updateAlliMatchScore alli:{},initMatchScore:{},newMatchScore : {},roundRankMap:{}, alliancePower:{},allianceTroopPower:{},allianceTop5Power:{},allianceTop5TroopPower:{},serverRatio:{},rate:{}", allianceId,  initMatchScore, newMatchScore,roundRankMap,
	            		alliancePower,allianceTroopPower,allianceTop5Power,allianceTop5TroopPower,serverRadio,rate);
	            alliInfo.setMatchScore(newMatchScore);
	            SurvivalWarDbToolManager.instance.updateSurvivalAlliInfo(alliInfo);
    		}
    		
    		actServer.setUpdateMatchScoreTime(Time.nowLong());
    		SurvivalWarDbToolManager.instance.updateSurvivalActServer(actServer);
    	}
    }

    private void seasonStartBroadcastMail(SurvivalWarActivityConf conf, int seasonId, String allianceName) {
        int now = Time.nowInt();
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setActivityId(conf.getId());
        broadcast.setTitleId(-1L);
        broadcast.setContentId(-1L);
        broadcast.setSendTime(now);
        broadcast.setStart(now);
        broadcast.setEnd(conf.getBase().getEndTime() + Time.DailyTime);
        broadcast.setMailType(MailType.SurvivalWarSeasonStartBroadcast);
        Map<String, String> extData = Maps.newHashMap();
        extData.put("seasonId", JsonUtils.toString(seasonId));
        extData.put("allianceName", allianceName);
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public void sendMails() {
        List<SurvivalActServer> actSvrList = SurvivalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + SurvivalActServer.EntryTableName + " where server_id=" + ConstantConfig.server_id,
                SurvivalActServer.class, new Object[] {});
        for (SurvivalActServer actSvr : actSvrList) {
            if (actSvr.getInitTime() == 0) {
                continue;
            }
            SurvivalWarActivityConf conf = SurvivalWarActivityManager.instance.getActById(actSvr.getActId());
            if (conf == null) {
                continue;
            }
            SurvivalAct act = SurvivalWarDataManager.instance.getActById(actSvr.getActId());
            if (act == null || act.getChooseTime() > Time.nowLong()) {
                continue;
            }
            if (act.inPrepareTime() && act.getMatchTime() > 0) {
                List<SurvivalWarFlagAlli> matches = SurvivalWarDbToolManager.instance.findMatchMailList();
                for (SurvivalWarFlagAlli f : matches) {
                    if (f.getActivityId() == act.getActId() && f.getSeasonId() == act.getSeason() && f.getRoundId() == act.getRound()) {
                        LoggerService.debug("Send Survival MatchMail alliance {} act {} war {} season {} round {}", f.getAllianceId(), f.getActivityId(), f.getWarId(),
                                f.getSeasonId(), f.getRoundId());
                        f.setMatchMail(1);
                        SurvivalWarDbToolManager.instance.updateMatchMail(f);
                        Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(f.getAllianceId());
                        List<SurvivalAlliInfo> allis = SurvivalWarDbToolManager.instance.findAlliMap(f.getWarId());
                        String alliName = "";
                        for (SurvivalAlliInfo alliInfo : allis) {
                            alliName += ("(" + alliInfo.getShortName() + ") " + alliInfo.getName() + "\r\n");
                        }
                        SurvivalWarMailManager.sendMail(userIds, SurvivalMailCate.MatchSucc, String.valueOf(f.getSeasonId()), String.valueOf(f.getRoundId()), alliName);
                    }
                }
            }
        }
    }

    public List<Integer> selectRandomElements(List<Integer> list, int numToSelect) {
        List<Integer> resultList = new ArrayList<>();
        List<Integer> tempList = new ArrayList<>(list);
        Random random = new Random();
        for (int i = 0; i < numToSelect; i++) {
            int randomIndex = random.nextInt(tempList.size());
            resultList.add(tempList.remove(randomIndex));
        }
        return resultList;
    }
}
