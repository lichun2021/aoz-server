package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.HeroRecruit;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;

public class HeroConfManager {
    public static HeroConfManager instance = new HeroConfManager();

    //key: commonCount
    private Map<Integer, RandomElementFactory<HeroRecruitConf>> commonRecruitRandomMap = new TreeMap<Integer, RandomElementFactory<HeroRecruitConf>>();
    private Map<Integer, RandomElementFactory<HeroRecruitConf>> commonRecruitTSRandomMap = new TreeMap<Integer, RandomElementFactory<HeroRecruitConf>>(); // 时间开关控制
    
    //key: seniorCount
    private Map<Integer, RandomElementFactory<HeroRecruitConf>> seniorRecruitRandomMap = new TreeMap<Integer, RandomElementFactory<HeroRecruitConf>>();
    private Map<Integer, RandomElementFactory<HeroRecruitConf>> seniorRecruitTSRandomMap = new TreeMap<Integer, RandomElementFactory<HeroRecruitConf>>();

    //senior招聘中 grade1的配置列表
    private RandomElementFactory<HeroRecruitConf> grade1RandomFactory;
    private RandomElementFactory<HeroRecruitConf> grade1TSRandomFactory;
    private RandomElementFactory<HeroRecruitConf> grade1FixRandomFactory;

    //senior招聘中grade2的配置列表
    private RandomElementFactory<HeroRecruitConf> grade2RandomFactory;
    private RandomElementFactory<HeroRecruitConf> grade2TSRandomFactory;
    private RandomElementFactory<HeroRecruitConf> grade2FixRandomFactory;

    private List<HeroRecruitConf> firstCommonRecruitConfs;


    public HeroConf getHeroConf(int gid) {
        return ConfigManager.getInstance().getHeroConfMap().get(gid);
    }
    
    public Reward getReturnPiece(int gid, int heroCount) {
        HeroConf conf = getHeroConf(gid);
        int count = Math.round(conf.getPieces() * GlobalConf.instance.getHeroPieceReturn());
        return new Reward(conf.getPieceId(), count * heroCount);
        //        RandomElementFactory;        
    }

    public void init() {
        List<HeroRecruitConf> confList = ConfigManager.getInstance().getHeroRecruitConfs();
        TreeSet<Integer> commonCountSet = new TreeSet<Integer>();
        TreeSet<Integer> seniorCountSet = new TreeSet<Integer>();
        for (HeroRecruitConf conf : confList) {
            commonCountSet.add(conf.getCommonCount());
            seniorCountSet.add(conf.getSeniorCount());
        }

        for (int commonCount : commonCountSet) {
            RandomElementFactory<HeroRecruitConf> randomFactory = new RandomElementFactory<HeroRecruitConf>();
            RandomElementFactory<HeroRecruitConf> tsRandomFactory = new RandomElementFactory<HeroRecruitConf>();
            for (HeroRecruitConf conf : confList) {
                if (conf.getCommonCount() <= commonCount) {
                    if (conf.getCommonWeight() > 0) {
                        if (!conf.isTSConf()) {
                            randomFactory.add(conf, conf.getCommonWeight());
                        }
                        tsRandomFactory.add(conf, conf.getCommonWeight());
                    }
                }
            }
            commonRecruitRandomMap.put(commonCount, randomFactory);
            commonRecruitTSRandomMap.put(commonCount, tsRandomFactory);
        }

        for (int seniorCount : seniorCountSet) {
            RandomElementFactory<HeroRecruitConf> randomFactory = new RandomElementFactory<HeroRecruitConf>();
            RandomElementFactory<HeroRecruitConf> tsRandomFactory = new RandomElementFactory<HeroRecruitConf>();
            for (HeroRecruitConf conf : confList) {
                if (conf.getSeniorCount() <= seniorCount) {
                    if (conf.getSeniorWeight() > 0) {
                        if (!conf.isTSConf()) {
                            randomFactory.add(conf, conf.getSeniorWeight());
                        }
                        tsRandomFactory.add(conf, conf.getSeniorWeight());
                    }
                }
            }
            seniorRecruitRandomMap.put(seniorCount, randomFactory);
            seniorRecruitTSRandomMap.put(seniorCount, tsRandomFactory);
        }

        grade1RandomFactory = new RandomElementFactory<HeroRecruitConf>();
        grade2RandomFactory = new RandomElementFactory<HeroRecruitConf>();
        grade1TSRandomFactory = new RandomElementFactory<HeroRecruitConf>();
        grade2TSRandomFactory = new RandomElementFactory<HeroRecruitConf>();
        grade1FixRandomFactory = new RandomElementFactory<HeroRecruitConf>();
        grade2FixRandomFactory = new RandomElementFactory<HeroRecruitConf>();
        int maxGrade1Count = 0;
        int maxGrade2Count = 0;
        for (HeroRecruitConf conf : confList) {
            if (conf.getGrade() == 1 && conf.getSeniorWeight() > 0) {
                if (!conf.isTSConf()) {
                    grade1RandomFactory.add(conf, conf.getSeniorWeight());
                }
                grade1TSRandomFactory.add(conf, conf.getSeniorWeight());
                maxGrade1Count = Math.max(maxGrade1Count, conf.getSeniorCount());
            } else if (conf.getGrade() == 2 && conf.getSeniorWeight() > 0) {
                if (!conf.isTSConf()) {
                    grade2RandomFactory.add(conf, conf.getSeniorWeight());
                }
                grade2TSRandomFactory.add(conf, conf.getSeniorWeight());
                maxGrade2Count = Math.max(maxGrade2Count, conf.getSeniorCount());
            }
        }
        for (HeroRecruitConf conf : confList) {
            if (conf.getGrade() == 1 && conf.getSeniorWeight() > 0 && conf.getSeniorCount() < maxGrade1Count) {
                grade1FixRandomFactory.add(conf, conf.getSeniorWeight());
            }
            if (conf.getGrade() == 2 && conf.getSeniorWeight() > 0 && conf.getSeniorCount() < maxGrade2Count) {
                grade2FixRandomFactory.add(conf, conf.getSeniorWeight());
            }
        }
        List<Integer> firstCommonRecruitGids = GlobalConf.instance.getFirstCommonRecruitGids();
        if (firstCommonRecruitGids != null) {
            firstCommonRecruitConfs = Lists.newArrayList();
            for (int gid : firstCommonRecruitGids) {
                HeroRecruitConf conf = new HeroRecruitConf();
                conf.initSpecialHero(99999, gid);
                firstCommonRecruitConfs.add(conf);
            }
        }
    }

    public HeroRecruitConf getRandomSeniorRecruit(HeroRecruit recruit) {
        int currentCount = recruit.getTotalSeniorCount() + 1;
        long newHeroRecruitTime = SystemConfigService.instance.getNewHeroRecruitTime();
        if (recruit.getParamC() + 1 >= GlobalConf.instance.getHeroHighRecruitC()) {
            if (newHeroRecruitTime > 0 && Time.nowLong() >= newHeroRecruitTime) {
                return getRandomSeniorRecruit(grade1TSRandomFactory, currentCount, grade1FixRandomFactory);
            } else {
                return getRandomSeniorRecruit(grade1RandomFactory, currentCount, grade1FixRandomFactory);
            }
        }
        if (recruit.getParamD() + 1 >= GlobalConf.instance.getHeroHighRecruitD()) {
            if (newHeroRecruitTime > 0 && Time.nowLong() >= newHeroRecruitTime) {
                return getRandomSeniorRecruit(grade1TSRandomFactory, currentCount, grade1FixRandomFactory);
            } else {
                return getRandomSeniorRecruit(grade1RandomFactory, currentCount, grade1FixRandomFactory);
            }
        }

        if (recruit.getParamE() + 1 >= GlobalConf.instance.getHeroHighRecruitE()) {
            if (newHeroRecruitTime > 0 && Time.nowLong() >= newHeroRecruitTime) {
                return getRandomSeniorRecruit(grade2TSRandomFactory, currentCount, grade2FixRandomFactory);
            } else {
                return getRandomSeniorRecruit(grade2RandomFactory, currentCount, grade2FixRandomFactory);
            }
        }

        RandomElementFactory<HeroRecruitConf> factory = null;
        if (newHeroRecruitTime > 0 && Time.nowLong() >= newHeroRecruitTime) {
            for (Entry<Integer, RandomElementFactory<HeroRecruitConf>> entry : seniorRecruitTSRandomMap.entrySet()) {
                if (currentCount >= entry.getKey()) {
                    factory = entry.getValue();
                } else {
                    break;
                }
            }
        } else {
            for (Entry<Integer, RandomElementFactory<HeroRecruitConf>> entry : seniorRecruitRandomMap.entrySet()) {
                if (currentCount >= entry.getKey()) {
                    factory = entry.getValue();
                } else {
                    break;
                }
            }
        }
        return factory.get();
    }

    private HeroRecruitConf getRandomSeniorRecruit(RandomElementFactory<HeroRecruitConf> factory, int currentCount, RandomElementFactory<HeroRecruitConf> fixFactory) {
        for (int i = 0; i < 50; ++i) {
            HeroRecruitConf conf = factory.get();
            if (currentCount >= conf.getSeniorCount()) {
                return conf;
            }
        }
        if (!fixFactory.isEmpty()) {
            HeroRecruitConf conf = fixFactory.get();
            LoggerService.debug("get random senior recruit error! can not find recruitConf!currentCount=" + currentCount + ", fix random = " + conf.getId());
            return conf;
        } else {
            HeroRecruitConf conf = factory.get();
            LoggerService.error("get random senior recruit error! can not find recruitConf!currentCount=" + currentCount + ", conf=" + conf.getId(), new RuntimeException());
            return conf;
        }
    }

    private static Random random = new Random();
    public HeroRecruitConf getRandomCommonRecruit(HeroRecruit recruit) {
        boolean firstRecruit = recruit.getTotalCommonCount() == 0;
        int currentCount = recruit.getTotalCommonCount() + 1;
        if (firstRecruit && firstCommonRecruitConfs != null && firstCommonRecruitConfs.size() > 0) {
            return firstCommonRecruitConfs.get(random.nextInt(firstCommonRecruitConfs.size()));
        }
        RandomElementFactory<HeroRecruitConf> factory = null;
        long newHeroRecruitTime = SystemConfigService.instance.getNewHeroRecruitTime();
        if (newHeroRecruitTime > 0 && Time.nowLong() >= newHeroRecruitTime) {
            for (Entry<Integer, RandomElementFactory<HeroRecruitConf>> entry : commonRecruitTSRandomMap.entrySet()) {
                if (currentCount >= entry.getKey()) {
                    factory = entry.getValue();
                } else {
                    break;
                }
            }
        } else {
            for (Entry<Integer, RandomElementFactory<HeroRecruitConf>> entry : commonRecruitRandomMap.entrySet()) {
                if (currentCount >= entry.getKey()) {
                    factory = entry.getValue();
                } else {
                    break;
                }
            }
        }
        return factory.get();
    }

}
