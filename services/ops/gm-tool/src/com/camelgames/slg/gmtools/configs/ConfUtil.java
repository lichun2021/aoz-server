package com.camelgames.slg.gmtools.configs;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.slg.gmtools.bean.Reward;
import com.camelgames.superkingserver.configs.ConstantConfig;
import com.camelgames.superkingserver.messagepack.messages.TypeCount;
import com.camelgames.tools.MathUtils;

public class ConfUtil {

    public static int getDataLevel(int level) {
        return level > 0 ? level - 1 : 0;
    }

    public static boolean getDataBoolean(int value) {
        return value == 1 ? true : false;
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

    public static byte[] readBytesFromIS(InputStream is) throws IOException {
        int total = is.available();
        byte[] bs = new byte[total];
        is.read(bs);
        return bs;
    }

}
