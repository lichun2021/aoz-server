package com.camelgames.survialwarserver.service;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameEnums.SurvivalMailCate;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarStatus;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliLadderScoreConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarMatchRoundConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalAlliInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarMailManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarTimeManager;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarInspire;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class SurvivalMatchService {

    public static SurvivalMatchService instance = new SurvivalMatchService();

    public static void main(String[] args) {
        List<Long> sourceList = Lists.newArrayList();
        for (long i = 0; i < 16; i++) {
            sourceList.add(i);
        }

        Map<Long, String> map = doGroup(sourceList);
        for (Entry<Long, String> ent : map.entrySet()) {
            System.out.println(ent.getKey() + "  " + ent.getValue());
        }
    }

    public void doGroup() {
//        JdbcDBTool survialDbTool = SurvivalService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
//        List<Long> warTimeList = survialDbTool.getJdbcTemplate().queryForList("select distinct war_time from " + SurvivalWarRegisterAlli.EntryTableName, Long.class);
//        for (long warTime : warTimeList) {
//            long startMatchTime = warTime - Time.Day;
//            if (startMatchTime + Time.Minute * 10 <= Time.nowLong() && Time.nowLong() <= warTime) {
//                int matchCnt = survialDbTool.getJdbcTemplate().queryForInt("select count(1) from " + SurvivalWarRegisterAlli.EntryTableName + " where war_time=" + warTime + " and length(group_id)>0");
//                if (matchCnt > 0) {
//                    continue;
//                }
//                List<SurvivalWarRegisterAlli> regList = survialDbTool.queryList("select * from " + SurvivalWarRegisterAlli.EntryTableName + " where war_time=" + warTime, SurvivalWarRegisterAlli.class,
//                        new Object[] {});
//                if (regList.isEmpty()) {
//                    continue;
//                }
//
//                final Map<Long, Float> scoreMap = Maps.newHashMap();
//                Multimap<Integer, Long> warIndexMap = ArrayListMultimap.create();
//                for (SurvivalWarRegisterAlli reg : regList) {
//                    warIndexMap.put(reg.getWarIndex(), reg.getAllianceId());
//                    scoreMap.put(reg.getAllianceId(), 0.0f);
//                }
//
//                Map<Long, Integer> alliMemberMap = Maps.newHashMap();
//                List<Long> alliPowerOrderList = Lists.newArrayList();
//                List<Map> powerRows = survialDbTool.getList("select id, member_count as mc from " + SurvivalAlliInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(scoreMap
//                        .keySet()) + ") order by power desc, id asc", new Object[] {});
//                for (Map row : powerRows) {
//                    long alliId = ((Number) row.get("id")).longValue();
//                    alliPowerOrderList.add(alliId);
//
//                    alliMemberMap.put(alliId, ((Number) row.get("mc")).intValue());
//                }
//
//                List<Long> alliBattleOrderList = ((JdbcDBTool) ApplicationBeanFactory.getBean("alliBattleDBTool")).getJdbcTemplate().queryForList("select id from " + CrossAllianceExt.EntryTableName
//                        + " where id in (" + GameUtility.convertListToString(scoreMap.keySet()) + ") order by score desc, id asc", Long.class);
//
//                for (long alliId : scoreMap.keySet()) {
//                    float score = 0;
//                    score += 0.05f * (alliMemberMap.containsKey(alliId) ? alliMemberMap.get(alliId) : 0);
//                    score += 0.8f * (alliPowerOrderList.contains(alliId) ? alliPowerOrderList.indexOf(alliId) + 1 : alliPowerOrderList.size() + 1);
//                    score += 0.15f * (alliBattleOrderList.contains(alliId) ? alliBattleOrderList.indexOf(alliId) + 1 : alliBattleOrderList.size() + 1);
//                    scoreMap.put(alliId, score);
//                }
//
//                Map<Long, String> alliGroupMap = Maps.newHashMap();
//                for (int warIdx : warIndexMap.keySet()) {
//                    List<Long> alliOrderIds = Lists.newArrayList(warIndexMap.get(warIdx));
//                    Collections.sort(alliOrderIds, new Comparator<Long>() {
//                        @Override
//                        public int compare(Long a1, Long a2) {
//                            float power1 = scoreMap.get(a1);
//                            float power2 = scoreMap.get(a2);
//                            if (power1 == power2) {
//                                return Float.compare(power1, power2);
//                            }
//                            return Long.compare(a1, a2);
//                        }
//                    });
//                    alliGroupMap.putAll(doGroup(alliOrderIds));
//                }
//                for (SurvivalWarRegisterAlli reg : regList) {
//                    String groupId = alliGroupMap.containsKey(reg.getAllianceId()) ? alliGroupMap.get(reg.getAllianceId()) : "";
//                    reg.setGroupId(groupId);
//                    SurvivalRegisterService.instance.updateRegister(reg);
//                }
//            }
//        }
    }

    private static Map<Long, String> doGroup(List<Long> sourceList) {
        final int MaxNum = 8;

        int groupNum = sourceList.size() % MaxNum == 0 ? sourceList.size() / MaxNum : sourceList.size() / MaxNum + 1;

        // 分成groupNum组,总和=sourceList.size
        List<Integer> groupNumList = Lists.newArrayList();
        for (int i = 0; i < groupNum; i++) {
            groupNumList.add(MaxNum);
        }
        for (int i = 0; i < MaxNum; i++) {
            for (int j = 0; j < groupNumList.size(); j++) {
                int total = 0;
                for (int k : groupNumList) {
                    total += k;
                }
                if (total > sourceList.size()) {
                    groupNumList.set(j, groupNumList.get(j) - 1);
                } else {
                    break;
                }
            }
        }
        Collections.sort(groupNumList, new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
                return Integer.compare(o2, o1);
            }
        });

        // 按照每组MaxNum个数据,分成groupNum组
        Multimap<Integer, Long> oldGroupMap = ArrayListMultimap.create();
        for (int i = 0; i < sourceList.size(); i++) {
            oldGroupMap.put(i / MaxNum, sourceList.get(i));
        }

        Map<Long, String> newGroupMap = Maps.newHashMap();
        for (int i = 0; i < groupNumList.size(); i++) {
            String uuid = UUID.randomUUID().toString();
            List<Long> groupList = Lists.newArrayList();
            for (int loop = 0; loop < MaxNum; loop++) { // 最多循环8次,主要用于分组数量小于8的情况
                for (Entry<Integer, Collection<Long>> ent : oldGroupMap.asMap().entrySet()) {
                    RandomElementFactory<Long> fac = new RandomElementFactory<Long>();
                    for (long l : ent.getValue()) {
                        if (newGroupMap.containsKey(l)) {
                            continue;
                        }
                        fac.add(l, 1000);
                    }
                    if (fac.isEmpty()) {
                        continue;
                    }
                    if (groupList.size() >= groupNumList.get(i)) {
                        continue;
                    }
                    long g = fac.get();
                    groupList.add(g);
                    newGroupMap.put(g, uuid);
                }
            }
            LoggerService.debug("group size={}, list={}", groupList.size(), JSON.toJSONString(groupList));
        }
        return newGroupMap;
    }

    /**
     * 1 两种不同的匹配方式 根据策划配的第几轮用不同的匹配方式，第一种是带陪玩的，第二种是不带陪玩的
     * @param act
     */
    public void doMatch(SurvivalAct act) {
//    	if(act.getRound() <= constantConf.getJuniorRound()) {
//    		doMatch1(act);
//    	}else {
//			domatch2(act);//老王去掉了第二种匹配方式
//		}
    	int beforeTime = Time.nowInt();
    	doMatch1(act);
    	int afterTime = Time.nowInt();
    	LoggerService.debug("match cost Time:{}",(afterTime - beforeTime));
    }

    /**
     * 1带陪玩的匹配方式
     * @param act
     */
	private void doMatch1(SurvivalAct act) {
		SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
		
	    SurvivalWarMatchRoundConf matchRoundConf = ConfigManager.getInstance().getSurvivalWarMatchRoundConfMap().get(act.getRound());
    	int seedMinRank = matchRoundConf.getSeed();
    	int matchInterval = matchRoundConf.getInterval();
		List<SurvivalActServer> actServers = SurvivalService.instance.findAllActServers(act.getActId());
    	Map<Integer,List<SurvivalAlliInfo>> timeAllianceMap = new HashMap<>();//key:time.valye:相同时间的所有联盟
    	
    	List<Integer> fightTimeList = constantConf.getFightTime();
    	for(Integer time : fightTimeList) {
    		timeAllianceMap.put(time, new ArrayList<>());
    	}
    	Random random = new Random();
    	for(SurvivalActServer actServer : actServers) {
    		List<Long> topAlliances = actServer.getTopAlliances();
    		for(Long allianceId : topAlliances) {
	            SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(allianceId);
    			List<Integer> chooseTimeList = alliInfo.getChooseTime();
    			int randomTimeIndex = random.nextInt(chooseTimeList.size());
    			int randomTime = chooseTimeList.get(randomTimeIndex);
    			List<SurvivalAlliInfo> timeAllianceList = timeAllianceMap.get(randomTime);
    			timeAllianceList.add(alliInfo);
    		}
    	}
    	Comparator<SurvivalAlliInfo> scoreComparator = (a1, a2) -> Long.compare(a2.getMatchScore(), a1.getMatchScore());
    	for(Entry<Integer, List<SurvivalAlliInfo>> entry : timeAllianceMap.entrySet()) {
    		int time = entry.getKey();
    		List<SurvivalAlliInfo> alliances = entry.getValue();
    		Collections.sort(alliances,scoreComparator);
    		double groupSize = 6;
    		int group = (int)(Math.ceil(alliances.size() / groupSize));
    		List<SurvivalAlliInfo> seedAlliances = new ArrayList<>();
    		List<SurvivalAlliInfo> coushuAlliances = new ArrayList<>();
    		List<Long> seedAllianceIds = Lists.newArrayList();
    		List<Long> coushuAllianceIds = Lists.newArrayList();
    		for(SurvivalAlliInfo alliInfo : alliances) {
    			if(alliInfo.getServerRank() <= seedMinRank) {
    				seedAlliances.add(alliInfo);
    				seedAllianceIds.add(alliInfo.getId());
    			}else {
					coushuAlliances.add(alliInfo);
					coushuAllianceIds.add(alliInfo.getId());
				}
    		}
    		LoggerService.debug("doMatch1 time:{} group:{} seed:{},coushu:{}",time,group,seedAllianceIds,coushuAllianceIds);
    		//先确定哪些位置放种子联盟 哪些位置放陪玩联盟
    		int seedCount = seedAlliances.size();
    		int coushuCount = coushuAlliances.size();
    		//1是种子 2是陪玩 0 是空位
    		int[][] groupArray = new int[group][(int)groupSize];
    		for(int i = 0; i < groupSize;i++) {
    			for(int j = 0; j < group; j++) {
    				if(seedCount > 0) {
    					groupArray[j][i] = 1;
    					seedCount--;
    				}else if(coushuCount > 0) {
    					groupArray[j][i] = 2;
    					coushuCount--;
    				}else {
    					groupArray[j][i] = 0;
					}
    				LoggerService.debug("doMatch1 groupArray1 j:{},i:{},value:{}",j,i,groupArray[j][i]);
    			}
    		}
    		
    		long[][] finalGroupArray = new long[group][(int)groupSize];
    		int groupIntervalCount = (int)(Math.ceil(group/(double)matchInterval));
    		for(int g = 1;g <= groupIntervalCount;g++) {
    			//再按匹配区间 matchInterval行 为一组把联盟放进去
        		for(int i = 0; i < groupSize;i++) {
        			for(int j = (g-1)*matchInterval; j <Math.min(group, matchInterval+ (g-1)*matchInterval) ; j++) {
        				LoggerService.debug("doMatch1 groupArray2 before group:{},groupIntervalCount:{} g:{} j:{},i:{}",group,groupIntervalCount,g,j,i);
        				if(groupArray[j][i] == 1) {
        					SurvivalAlliInfo alliInfo = seedAlliances.remove(0);
        					finalGroupArray[j][i] = alliInfo.getId();
        				}else if(groupArray[j][i] == 2) {
        					SurvivalAlliInfo alliInfo = coushuAlliances.remove(0);
        					finalGroupArray[j][i] = alliInfo.getId();
        				}else {
        					finalGroupArray[j][i] = 0;
						}
        				LoggerService.debug("doMatch1 groupArray2 after g:{} j:{},i:{},value:{}",g,j,i,finalGroupArray[j][i]);
        			}
        		}
    		}
    		long warTime = act.getFightTime() + time * Time.Hour;
    		//创建war
    		for(int i = 0; i < group;i++) {
    			int battleServerId = SurvivalService.instance.randomBattleServerId();
    			SurvivalWar war = new SurvivalWar();
    			war.setStartTime(warTime);
    	        war.setEndTime(warTime + constantConf.getSurvivalWarFightTime() * Time.Minute);
    	        war.setWarStatus(SurvivalWarStatus.Wait);
    	        war.setWinAllianceId(0l);
    	        war.setBattleServerId(battleServerId);
    	        war.setActivityId(act.getActId());
    	        war.setWarTime(warTime);
    	        war.setWeekStart(SurvivalWarTimeManager.getCurMonday(warTime));
    	        war.setMapIdx(randomMapIdx());
    	        war.setRound(act.getRound());
    	        war.setMaxRound(act.getMaxRound());
    	        SurvivalService.instance.createSurvivalWar(war);
    			for(int j = 0; j < groupSize; j++) {
    				long allianceId = finalGroupArray[i][j];
    				if(allianceId > 0) {
    					SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(allianceId);
    					SurvivalWarFlagAlli flag = new SurvivalWarFlagAlli();
                        flag.setSeasonId(act.getSeason());
        	            flag.setWarId(war.getId());
        	            flag.setAllianceId(alliInfo.getId());
        	            flag.setActivityId(act.getActId());
        	            flag.setServerId(alliInfo.getServerId());
        	            flag.setRoundId(act.getRound());
        	            flag.setSeasonId(act.getSeason());
        	            SurvivalWarFlagService.instance.create(flag);
        	            war.getAlliances().add(alliInfo.getId());
                        alliInfo.putRoundWarMap(war.getRound(), war.getId());
                        SurvivalService.instance.updateSurvivalAlli(alliInfo);
                        LoggerService.debug("doMatch1 roundWarMap alliance:{},round:{},map:{}",allianceId,war.getRound(),alliInfo.getRoundWarMap());
        	            //生成鼓舞信息
        	            SurvivalWarInspire survivalWarInspire = new SurvivalWarInspire();
        	            survivalWarInspire.setWarId(war.getId());
						survivalWarInspire.setRoundId(war.getRound());
        	            survivalWarInspire.setInspireCount(0);
        	            survivalWarInspire.setActId(act.getActId());
        	            survivalWarInspire.setAllianceId(allianceId);
        	            survivalWarInspire.setLastInspireTime(0);
        	            survivalWarInspire.setUserInspireLog("");
        	            
        	            SurvivalService.instance.create(survivalWarInspire);
        	            
    				}
    			}
    			SurvivalService.instance.updateSurvivalWar(war);
    			List<Long> matchAlliances = new ArrayList<>();
    			matchAlliances.addAll(war.getAlliances());
    			SurvivalWarMapService.instance.createMap(war.getId(),matchAlliances);
    		}
    	}
	}
	
	/**
	 * 1 不带陪玩的匹配方式
	 * @param act
	 */
	private void domatch2(SurvivalAct act) {
		SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
		List<SurvivalActServer> actServers = SurvivalService.instance.findAllActServers(act.getActId());
    	Map<Integer,List<SurvivalAlliInfo>> timeAllianceMap = new HashMap<>();//key:time.valye:相同时间的所有联盟
    	int matchInterval = constantConf.getMatchInterval();
    	List<Integer> fightTimeList = constantConf.getFightTime();
    	for(Integer time : fightTimeList) {
    		timeAllianceMap.put(time, new ArrayList<>());
    	}
    	Random random = new Random();
    	for(SurvivalActServer actServer : actServers) {
    		List<Long> topAlliances = actServer.getTopAlliances();
    		for(Long allianceId : topAlliances) {
    			SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(allianceId);
    			List<Integer> chooseTimeList = alliInfo.getChooseTime();
    			int randomTimeIndex = random.nextInt(chooseTimeList.size());
    			int randomTime = chooseTimeList.get(randomTimeIndex);
    			List<SurvivalAlliInfo> timeAllianceList = timeAllianceMap.get(randomTime);
    			timeAllianceList.add(alliInfo);
    		}
    	}
    	Comparator<SurvivalAlliInfo> scoreComparator = (a1, a2) -> Long.compare(a2.getMatchScore(), a1.getMatchScore());
    	for(Entry<Integer, List<SurvivalAlliInfo>> entry : timeAllianceMap.entrySet()) {
    		int time = entry.getKey();
    		List<SurvivalAlliInfo> alliances = entry.getValue();
    		Collections.sort(alliances,scoreComparator);
    		double groupSize = 6;
    		int group = (int)(Math.ceil(alliances.size() / groupSize));
    		//1是有联盟 2是空位
    		int allianceCount = alliances.size();
    		int[][] groupArray = new int[group][(int)groupSize];
    		for(int i = 0; i < groupSize;i++) {
    			for(int j = 0; j < group; j++) {
    				if(allianceCount > 0) {
    					groupArray[j][i] = 1;
    				}else {
						groupArray[j][i] = 0;
					}
    				allianceCount --;
    			}
    		}
    		
    		long[][] finalGroupArray = new long[group][(int)groupSize];
    		for(int i = 0; i < group;i++) {
    			for(int j = 0; j < groupSize; j++) {
    				if(groupArray[i][j] == 1) {
    					SurvivalAlliInfo alliInfo = alliances.remove(0);
    					finalGroupArray[i][j] = alliInfo.getId();
    				}else {
    					finalGroupArray[i][j] = 0;
					}
    			}
    		}
        		
    		long warTime = act.getFightTime() + time * Time.Hour;
    		//创建war
    		for(int i = 0; i < group;i++) {
    			int battleServerId = SurvivalService.instance.randomBattleServerId();
    			SurvivalWar war = new SurvivalWar();
    			war.setStartTime(warTime);
    	        war.setEndTime(warTime + constantConf.getSurvivalWarFightTime() * Time.Minute);
    	        war.setWarStatus(SurvivalWarStatus.Wait);
    	        war.setWinAllianceId(0l);
    	        war.setBattleServerId(battleServerId);
    	        war.setActivityId(act.getActId());
    	        war.setWarTime(warTime);
    	        war.setWeekStart(SurvivalWarTimeManager.getCurMonday(warTime));
    	        war.setMapIdx(randomMapIdx());
    	        war.setRound(act.getRound());
    	        war.setMaxRound(act.getMaxRound());
    	        SurvivalService.instance.createSurvivalWar(war);
    			for(int j = 0; j < groupSize; j++) {
    				long allianceId = finalGroupArray[i][j];
    				if(allianceId > 0) {
    					SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(allianceId);
    					SurvivalWarFlagAlli flag = new SurvivalWarFlagAlli();
                        flag.setSeasonId(act.getSeason());
        	            flag.setWarId(war.getId());
        	            flag.setAllianceId(alliInfo.getId());
        	            flag.setActivityId(act.getActId());
        	            flag.setServerId(alliInfo.getServerId());
        	            flag.setRoundId(act.getRound());
        	            flag.setSeasonId(act.getSeason());
        	            SurvivalWarFlagService.instance.create(flag);
        	            war.getAlliances().add(allianceId);
        	            
                        // 鼓舞
                        SurvivalWarInspire survivalWarInspire = new SurvivalWarInspire();
                        survivalWarInspire.setWarId(war.getId());
                        survivalWarInspire.setRoundId(war.getRound());
                        survivalWarInspire.setInspireCount(0);
                        survivalWarInspire.setActId(act.getActId());
                        survivalWarInspire.setAllianceId(allianceId);
                        survivalWarInspire.setLastInspireTime(0);
                        survivalWarInspire.setUserInspireLog("");
                        SurvivalService.instance.create(survivalWarInspire);
                    }
    			}
    			SurvivalService.instance.updateSurvivalWar(war);
    			List<Long> matchAlliances = new ArrayList<>();
    			matchAlliances.addAll(war.getAlliances());
    			SurvivalWarMapService.instance.createMap(war.getId(),matchAlliances);
    		}
    	}	
	}

	private void createWar(long activityId, long confId, long warTime, int warIndex, int diff, List<Long> allianceIds, int battleServerId) {
//        SurvivalWar war = new SurvivalWar();
//        war.setStartTime(warTime + Time.Hour * warIndex);
//        war.setEndTime(warTime + Time.Hour * warIndex + ConfigManager.getInstance().getSurvivalWarConstantConf().getSurvivalWarFightTime() * Time.Second);
//        war.setWarStatus(SurvivalWarStatus.Wait);
//        war.setWinAllianceId(0l);
//        war.setBattleServerId(battleServerId);
//        war.setActivityId(activityId);
//        war.setConfId(confId);
//        war.setWarTime(warTime);
//        war.setWarIndex(warIndex);
//        war.setWeekStart(SurvivalWarTimeManager.getCurMonday(warTime));
//        war.setMapIdx(randomMapIdx());
//        war.setDiff(diff);
//        SurvivalService.instance.createSurvivalWar(war);
//        for (long allianceId : allianceIds) {
//            SurvivalWarRegisterAlli registerAlli = SurvivalRegisterService.instance.findRegisterAlli(warTime, allianceId);
//            if (registerAlli == null) {
//                LoggerService.error("match_error: {} , {}", warTime, allianceId);
//            }
//            registerAlli.setRegStatus(SurvivalWarRegister.MatchSuccess);
//            registerAlli.setAllianceIds(allianceIds);
//            SurvivalRegisterService.instance.updateRegister(registerAlli);
//
//            SurvivalWarFlagAlli flag = new SurvivalWarFlagAlli();
//            flag.setWarId(war.getId());
//            flag.setAllianceId(registerAlli.getAllianceId());
//            flag.setServerId(registerAlli.getServerId());
//            flag.setStartTime(war.getStartTime());
//            SurvivalWarFlagService.instance.createFlag(flag);
//        }
//        SurvivalService.instance.syncWar(war);
//
//        if (war.getBattleServerId() == ConstantConfig.server_id) {
//            WorldSurvivalLoader.getInstance().loadWar(war.getId());
//        }
    }

    private int randomMapIdx() {
//        Map<Integer, List<SurvivalMapFixNodeConf>> fixMap = ConfigManager.getInstance().getSurvivalFixNodeConfMap();
//        List<Integer> mapIdxs = Lists.newArrayList();
//        for (List<SurvivalMapFixNodeConf> e1 : fixMap.values()) {
//            for (SurvivalMapFixNodeConf e2 : e1) {
//                if (e2.isUsed() && !mapIdxs.contains(e2.getMapIdx())) {
//                    mapIdxs.add(e2.getMapIdx());
//                }
//            }
//        }
//        if (mapIdxs.isEmpty()) {
//            mapIdxs.addAll(fixMap.keySet());
//        }
//        Collections.shuffle(mapIdxs);
//        return mapIdxs.get(0);
    	return 0;
    }

}
