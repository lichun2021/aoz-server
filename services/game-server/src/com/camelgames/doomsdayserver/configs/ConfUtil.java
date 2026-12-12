package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonIdWeight;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonNumWeight;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class ConfUtil {
    public static int getDataLevel(int level) {
        return level > 0 ? level - 1 : 0;
    }

    public static boolean getDataBoolean(int value) {
        return value == 1 ? true : false;
    }

    public static List<DungeonNumWeight> parseNumWeights(String str){
        if(!StringUtil.isNullOrTrimEmpty(str)) {
            List<DungeonNumWeight> res = Lists.newArrayList();
            String[] strs = str.split(";");
            DungeonNumWeight numWeight;
            for(String s : strs){
                numWeight = new DungeonNumWeight();
                String[] ss = s.split(",");
                if(ss!=null && ss.length ==2){
                    numWeight.setNum(Integer.parseInt(ss[0]));
                    numWeight.setWeight(Integer.parseInt(ss[1]));
                    res.add(numWeight);
                }
            }
            return res;
        }
        return Lists.newArrayList();

    }

    public static List<DungeonIdWeight> parseIdWeights(String str) {
        if (!StringUtil.isNullOrTrimEmpty(str)) {
            List<DungeonIdWeight> res = Lists.newArrayList();
            String[] strs = str.split(";");
            DungeonIdWeight idWeight;
            int idx= 0;
            for (String s : strs) {
                idWeight = new DungeonIdWeight();
                String[] ss = s.split(",");
                if (ss != null ) {
                    if (ss.length == 5) {
                        idWeight.setGid(Integer.parseInt(ss[0]));
                        idWeight.setLevel(ConfUtil.getDataLevel(Integer.parseInt(ss[1])));
                        idWeight.setActualEachNum(Integer.parseInt(ss[2]));
                        idWeight.setCount(Integer.parseInt(ss[3]));
                        idWeight.setWeight(Integer.parseInt(ss[4]));

                        res.add(idWeight);
                    } else if (ss.length == 4) {
                        idWeight.setGid(Integer.parseInt(ss[0]));
                        idWeight.setLevel(ConfUtil.getDataLevel(Integer.parseInt(ss[1])));
                        idWeight.setCount(Integer.parseInt(ss[2]));
                        idWeight.setWeight(Integer.parseInt(ss[3]));

                        res.add(idWeight);
                    } else if (ss.length == 3) {
                        idWeight.setGid(Integer.parseInt(ss[0]));
                        idWeight.setLevel(ConfUtil.getDataLevel(Integer.parseInt(ss[1])));
                        idWeight.setCount(1);
                        idWeight.setWeight(Integer.parseInt(ss[2]));
                        res.add(idWeight);
                    }
                    idWeight.setIndex(idx);
                    idx++;
                }
            }
            return res;
        }
        return Lists.newArrayList();

    }

    public static double[] getNormalProbArr(List<Double> orgProbs) {
        double[] normalProbs = new double[orgProbs.size()];
        double totalProb = 0;
        for (Double val : orgProbs) {
            totalProb += val;
        }

        for (int index = 0; index < orgProbs.size(); index++) {
            Double d = orgProbs.get(index) / totalProb;
            if (index == 0) {
                normalProbs[index] = d;
            } else {
                normalProbs[index] = normalProbs[index - 1] + d;
            }
        }
        return normalProbs;
    }

    public static TypeCount createTypeCount(String str) {
        TypeCount tc = new TypeCount();
        if (str.indexOf(",") >= 0) {
            String[] arr = str.split(",");
            tc.type = Integer.parseInt(arr[0]);
            tc.count = Integer.parseInt(arr[1]);
        }
        return tc;
    }

    public static double[] parseCountRandomStr(String countStr, List<Integer> countList) {
        if (StringUtils.isBlank(countStr)) {
            return new double[0];
        }

        String[] arr = countStr.split(";");
        List<Double> probList = new ArrayList<Double>();
        for (int index = 0; index < arr.length; index++) {
            String[] varArr = arr[index].split(",");
            if (varArr.length != 2) {
                continue;
            }
            int count = MathUtils.parseInt(varArr[0]);
            Double prob = Double.parseDouble(varArr[1]);
            if (prob == 0) {
                continue;
            }

            countList.add(count);
            probList.add(prob);
        }
        return getNormalProbArr(probList);
    }

    public static double[] parseProbRewardStr(String rewardItemStr, List<Reward> rewards) {
        if (rewardItemStr == null) {
            return new double[0];
        }
        String[] rewardArr = rewardItemStr.split(";");
        List<Double> probList = new ArrayList<Double>();
        for (int index = 0; index < rewardArr.length; index++) {
            String str = rewardArr[index];
            String[] strArr = str.trim().split(",");
            if (strArr.length != 4) {
                continue;
            }
            Integer prob = MathUtils.parseInt(strArr[3]);
            if (prob == 0) {
                continue;
            }

            Integer rewardGid = MathUtils.parseInt(strArr[0]);
            int rewardLevel = ConfUtil.getDataLevel(MathUtils.parseInt(strArr[1]));
            Integer rewardCount = MathUtils.parseInt(strArr[2]);
            rewards.add(new Reward(rewardGid, rewardLevel, rewardCount));

            probList.add(new Double(prob));
        }

        double[] probs = getNormalProbArr(probList);
        return probs;
    }

    public static List<Reward> parseRewardStr(String rewardItemStr) {
        if (rewardItemStr == null) {
            return new ArrayList<Reward>();
        }
        List<Reward> retList = new ArrayList<Reward>();
        String[] rewardArr = rewardItemStr.split(";");
        for (String str : rewardArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 3) {
                continue;
            }
            Integer rewardGid = MathUtils.parseInt(strArr[0]);
            int rewardLevel = ConfUtil.getDataLevel(MathUtils.parseInt(strArr[1]));
            Integer rewardCount = MathUtils.parseInt(strArr[2]);
            retList.add(new Reward(rewardGid, rewardLevel, rewardCount));
        }
        return retList;
    }
    
    public static List<Reward> parseRewardStrWithCount(String rewardItemStr, List<Reward> result) {
        if (result == null)
            result = new ArrayList<Reward>();
        if (rewardItemStr == null) {
            return new ArrayList<Reward>();
        }
        String[] rewardArr = rewardItemStr.split(";");
        for (String str : rewardArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 2) {
                continue;
            }
            Integer rewardGid = MathUtils.parseInt(strArr[0]);
            Integer rewardCount = MathUtils.parseInt(strArr[1]);
            result.add(new Reward(rewardGid, 0, rewardCount));
        }
        return result;
    }

    public static List<Reward> parseRewardWithLevel(String rewardItemStr, List<Reward> result) {
        if (result == null)
            result = new ArrayList<Reward>();
        if (rewardItemStr == null) {
            return new ArrayList<Reward>();
        }
        String[] rewardArr = rewardItemStr.split(";");
        for (String str : rewardArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 2) {
                continue;
            }
            Integer rewardGid = MathUtils.parseInt(strArr[0]);
            int rewardLevel = ConfUtil.getDataLevel(MathUtils.parseInt(strArr[1]));
            result.add(new Reward(rewardGid, rewardLevel, 0));
        }
        return result;
    }

    public static List<Reward> parseReward(String rewardItemStr, List<Reward> result) {
        if (result == null)
            result = new ArrayList<Reward>();
        if (rewardItemStr == null) {
            return new ArrayList<Reward>();
        }
        String[] rewardArr = rewardItemStr.split(";");
        for (String str : rewardArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 3) {
                continue;
            }
            Integer rewardGid = MathUtils.parseInt(strArr[0]);
            int rewardLevel = ConfUtil.getDataLevel(MathUtils.parseInt(strArr[1]));
            Integer rewardCount = MathUtils.parseInt(strArr[2]);
            result.add(new Reward(rewardGid, rewardLevel, rewardCount));
        }
        return result;
    }

    public static void createFlopArr(String flopGuideStr, List<Integer> flopInstance, List<Integer> flopDifficuty) {
        String[] flopArr = flopGuideStr.split(";");
        if (flopArr.length > 0) {
            for (String str : flopArr) {
                String[] arr = str.split(",");
                if (arr.length != 2) {
                    continue;
                }
                flopInstance.add(MathUtils.parseInt(arr[0]));
                flopDifficuty.add(MathUtils.parseInt(arr[1]));
            }
        }
    }

    public static float getCostOff(int value) {
        return 1 - (value / ConstantConfig.base_percent_value);
    }

    public static void testReadConfBin() {
        File file = new File("E:/study/conf.bin");
        InputStream in = null;
        try {
            in = new FileInputStream(file);
            byte[] b = readBytesFromIS(in);
            MyMessagePack msg = new MyMessagePack();
            Conf conf = msg.read(b, Conf.class);
            System.out.println(conf);
            // BigMapParamsConf mp = conf.getBigMapParamsConf();
            // System.out.println(mp);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
    }

    public static void testReadMapData() {
        File file = new File("E:/study/mapdata.dat");
        InputStream in = null;
        try {
            in = new FileInputStream(file);
            byte[] b = readBytesFromIS(in);
            MyMessagePack msg = new MyMessagePack();
            BigMapConf mp = msg.read(b, BigMapConf.class);
            System.out.println(mp);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
    }

    /**
     * 读取紧急特训地图数据
     * @param name
     * @return json map
     */
    public static Map readETStageData(String name) {
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader(name));
            String jsonString = "";
            String line = bufferedReader.readLine();
            while (line != null) {
                jsonString += line;
                line = bufferedReader.readLine();
            }
            bufferedReader.close();
            Map map = JsonUtils.fromStringToMap(jsonString);
            return map;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void testReadETStageData() {
        int mapIdx = 1;
        Map map = readETStageData("D:/workspace/AOZ/DoomsdayServer1.0/conf/ST_Stage_" + mapIdx + ".json");
        ETGraphConf graphConf = ETGraphConfManager.instance.getGraphConfMap().computeIfAbsent(mapIdx, k -> new ETGraphConf());
        List elements = (List) map.get("elementDataList");
        for (Object ele : elements) {
            Map em = (Map) ele;
            int id = (int) em.get("id");
            ETNodeConf node = graphConf.getGraphs().computeIfAbsent(id, k -> new ETNodeConf(id));
            node.init(em);
            if (em.containsKey("connections")) {
                List cList = (List) em.get("connections");
                for (Object idx : cList) {
                    ETNodeConf cNode = graphConf.getGraphs().computeIfAbsent((int) idx, k -> new ETNodeConf((int) idx));
                    node.addConnection(cNode);
                    cNode.addConnection(node);
                }
            }
            if (node.isStart()) {
                graphConf.setStart(node.getId());
            } else if (node.isEnd()) {
                graphConf.setEnd(node.getId());
            }
        }
        ETGraphConf conf = ETGraphConfManager.instance.getGraphConfMap().get(mapIdx);
        for (Entry<Integer, ETNodeConf> entry : conf.getGraphs().entrySet()) {
            ETNodeConf node = entry.getValue();
            System.out.println(node.toString());
        }
        System.out.println("start from " + conf.getStart() + " to end " + conf.getEnd());
    }

    public static byte[] readBytesFromIS(InputStream is) throws IOException {
        int total = is.available();
        byte[] bs = new byte[total];
        is.read(bs);
        return bs;
    }

    public static void main(String[] args) {
        testReadETStageData();
    }
}
