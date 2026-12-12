package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.PopularitySeasonConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Range;
import com.google.common.collect.RangeMap;
import com.google.common.collect.TreeRangeMap;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PopularityManager {

    public static PopularityManager instance = new PopularityManager();

    // 赛季开始月份
    private final String seasonBeginDate = "2023-01-01";
    // 赛季持续时长(月份)
    private final int seasonDuration = 4;
    // 赛季的开启时间
    private final Map<Integer, PopularitySeasonConf> seasonConfMap = Maps.newConcurrentMap();
    // 根据时间区间获取赛季id
    private final RangeMap<Long, Integer> seasonTimeMap = TreeRangeMap.create();
    // debug
    private boolean test = false;
    private int testYear = 2023;
    private int testMonth0 = 0;
    private int testSeasonId=1;

    public Map<Integer, PopularitySeasonConf> getSeasonConfMap() {
        return seasonConfMap;
    }

    public PopularitySeasonConf getSeasonConf(int seasonId) {
        return this.seasonConfMap.get(seasonId);
    }

    public PopularitySeasonConf getCurrSeasonConf(long time) {
        return this.seasonConfMap.get(getSeasonId(time));
    }
    
    public PopularitySeasonConf getCurrSeasonConf() {
        return getCurrSeasonConf(Time.nowLong());
    }

    public RangeMap<Long, Integer> getSeasonTimeMap() {
        return seasonTimeMap;
    }

    public int getSeasonId(long time) {
        if (isTest()) {
            time = Time.changeDate(time, this.testYear, this.testMonth0 + 1);
        }
        Integer id = seasonTimeMap.get(time);
        if (id == null) {
            return 0;
        }
        return id;
    }
    
    public int getYearId(long time) {
        if (isTest()) {
            return testYear;
        }
        return Time.year(time);
    }

    public void onBootstrap() {
        initSeasonConf();
    }

    // 初始化赛季相关时间
    public void initSeasonConf() {
        long baseTime = Time.getDate2(seasonBeginDate);
        for (int i = 0; i <= getCurrSeasonId() + 1; i++) {
            PopularitySeasonConf conf = new PopularitySeasonConf();
            conf.setId(i + 1);
            conf.setBegin(Time.addMonth(baseTime, i * this.seasonDuration));
            conf.setEnd(Time.addMonth(conf.getBegin(), this.seasonDuration));
            for (int m = 0; m < this.seasonDuration; m++) {
                long time = Time.addMonth(conf.getBegin(), m);
                List<Integer> mList = conf.getMonths().computeIfAbsent(Time.year(time), k -> new ArrayList<>());
                mList.add(Time.month0(time));
            }
            seasonConfMap.put(i + 1, conf);
            seasonTimeMap.put(Range.closedOpen(conf.getBegin(), conf.getEnd()), conf.getId());
            LoggerService.debug("season id " + conf.getId() + " begin:" + conf.getBegin() + ". end:" + conf.getEnd());
        }
    }

    public void testChangeSeasonConf(RPCTestAny.Request request, RPCTestAny.Response response) {
        int type = Integer.parseInt(request.v2);
        if (type == 0) {
            initSeasonConf();
            test = false;
            return;
        } else {
            test = true;
            String[] date = request.v3.split("-");
            this.testYear = Integer.parseInt(date[0]);
            this.testMonth0=Integer.parseInt(date[1]) - 1;
        }
        long baseTime = Time.getDate2(seasonBeginDate);
        RangeMap<Long, Integer> tmpSeasonTimeMap = TreeRangeMap.create();
        Map<Integer, PopularitySeasonConf> tmpSeasonConfMap = Maps.newConcurrentMap();
        for (int i = 0; i <= getCurrSeasonId() + 10; i++) {
            PopularitySeasonConf conf = new PopularitySeasonConf();
            conf.setBegin(Time.addMonth(baseTime, i * this.seasonDuration));
            conf.setEnd(Time.addMonth(conf.getBegin(), this.seasonDuration));
            conf.setId(i + 1); 
            for (int m = 0; m < this.seasonDuration; m++) {
                long time = Time.addMonth(conf.getBegin(), m);
                List<Integer> mList = conf.getMonths().computeIfAbsent(Time.year(time), k -> new ArrayList<>());
                mList.add(Time.month0(time));
            }
            tmpSeasonTimeMap.put(Range.closedOpen(conf.getBegin(), conf.getEnd()), conf.getId());
            tmpSeasonConfMap.put(i + 1, conf);
        }
        this.seasonConfMap.clear();
        this.seasonTimeMap.clear();
        this.seasonConfMap.putAll(tmpSeasonConfMap);
        this.seasonTimeMap.putAll(tmpSeasonTimeMap);
        List<String> resultList = Lists.newArrayList();
        resultList.add("修改成功, 还需要点[刷新并查询联盟声望]<强制刷新>让指定的联盟刷新到当前赛季.");
        resultList.add("赛季时间延长如下:");
        this.seasonTimeMap.asMapOfRanges().forEach((k, v) -> {
            List<String> dateList = Lists.newArrayList();
            for (Map.Entry<Integer, List<Integer>> m : this.seasonConfMap.get(v).getMonths().entrySet()) {
                dateList.add("(" + m.getKey() + ")");
                List<Integer> mth = Lists.newArrayList();
                for (Integer month : m.getValue()) {
                    mth.add(month + 1);
                }
                dateList.add(GameUtility.convertListToString(mth));
            }
            resultList.add("赛季ID[" + v + "]. 时间范围 [" + Time.formatDateTime1(k.lowerEndpoint()) + "  -  " + Time.formatDateTime1(k.upperEndpoint()) + ")" + "  月份:" + dateList.toString());
        });
        response.resultList = resultList;
    }

    public void testChangeSeasonId(RPCTestAny.Request request, RPCTestAny.Response response) {
        int seasonId = Integer.parseInt(request.v2);
        this.test = seasonId > 0;
        List<String> resultList = Lists.newArrayList();
        PopularitySeasonConf seasonConf = getCurrSeasonConf();
        if (!this.test) {
            this.testSeasonId = seasonConf.getId();
            this.testMonth0 = Time.month0(Time.nowLong());
            response.resultList = resultList;
        } else {
            this.testSeasonId = seasonId;
            // 月份直接平移一个赛季
            this.testMonth0 = Time.month0(Time.nowLong()) + this.seasonDuration;
            seasonConf = getSeasonConf(this.testSeasonId);
        }
        resultList.add("当前赛季[" + this.testSeasonId + "] - 月份[" + JsonUtils.toString(seasonConf.getMonths()) + "]");
        response.resultList = resultList;
    }

    public int getSeasonDuration() {
        return seasonDuration;
    }

    /**
     * 获取赛季的开始时间
     *
     * @param seasonId
     * @return
     */
//    public long getSeasonBeginTime(int seasonId) {
//        int addMonth = (getCurrSeasonId() - 1) * seasonDuration;
//        long seasonBeginTime = Time.addMonth(Time.getDate2(seasonBeginDate), addMonth);
//        return seasonBeginTime;
//    }

    public long getSeasonEndTime() {
        int seasonId = getSeasonId(Time.nowLong());
        PopularitySeasonConf conf = this.seasonConfMap.get(seasonId);
        return conf.getEnd();
    }

//    public int getSeasonBeginMonth() {
//        return getSeasonBeginMonth(getCurrSeasonId());
//    }

    /**
     * 获取赛季的开始月份
     *
     * @param seasonId
     * @return 月份从0开始
     */
//    public int getSeasonBeginMonth(int seasonId) {
//        return Time.month(getSeasonBeginTime(seasonId)) - 1;
//    }

    /**
     * 当前是赛季的第几个月
     *
     * @param seasonId
     * @return
     */
//    public int currSeasonMth() {
//        long currSeasonBeginTime = getSeasonBeginTime(getCurrSeasonId());
//        LocalDate begin = LocalDate.parse(Time.formatDate2(currSeasonBeginTime));
//        LocalDate end = LocalDate.parse(Time.formatDate2(Time.nowLong()));
//        return (int) ChronoUnit.MONTHS.between(begin, end);
//    }

    /**
     * 根据当前时间计算当前赛季ID
     *
     * @return
     */
    public int getCurrSeasonId() {
        return (int) ChronoUnit.MONTHS.between(LocalDate.parse(seasonBeginDate), LocalDate.now()) / seasonDuration + 1;
    }

    public boolean isTest() {
        return test;
    }

    public int getTestMonth0() {
        return testMonth0;
    }

    public int getTestSeasonId() {
        return testSeasonId;
    }
}
