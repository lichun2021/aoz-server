package com.camelgames.doomsdayserver.survivalwar;

public class SurvivalWarLadderManager {

    public static final long MinSeasonIdx = 100000;

//    public static void main(String[] args) throws Exception {
//        XMLConfigLoader.load();
//        System.out.println(JSON.toJSONString(addLadderXp(3, 3, 290, 400)));
//    }
//
//    public static List<Integer> addLadderXp(int oldLadderRank, int oldLadderStar, int oldLaaderXp, int addLadderXp) {
//        int newTotalXp = oldLaaderXp + addLadderXp;
//        for (SurvialWarXpConf conf : ConfigManager.getInstance().getSurvialWarXpConfList()) {
//            if (conf.getRank() == oldLadderRank && conf.getStar() == oldLadderStar) {
//                break;
//            }
//            newTotalXp += conf.getLevelXp();
//        }
//
//        SurvialWarXpConf retConf = null;
//        for (SurvialWarXpConf conf : ConfigManager.getInstance().getSurvialWarXpConfList()) {
//            if (newTotalXp < conf.getLevelXp()) {
//                retConf = conf;
//                break;
//            } else {
//                newTotalXp -= conf.getLevelXp();
//            }
//        }
//        if (retConf == null) {
//            retConf = ConfigManager.getInstance().getSurvialWarXpConfList().get(ConfigManager.getInstance().getSurvialWarXpConfList().size() - 1);
//        }
//        return Lists.newArrayList(retConf.getRank(), retConf.getStar(), newTotalXp);
//    }
//
//    public static List<Integer> getLadderInfos(UserInfo user) {
//        SurvialWarActivityConf conf = SurvialWarActivityManager.instance.getCurAct();
//        if (conf != null) {
//            long now = Time.nowLong();
//            for (long confId : conf.getSeasonMap().keySet()) {
//                if (conf.getSeasonIdx(confId) == 0) {
//                    continue;
//                }
//                for (long warTime : conf.getSeasonMap().get(confId).keySet()) {
//                    long startTime = SurvialWarTimeManager.getCurMonday(warTime);
//                    if (startTime <= now && now <= startTime + Time.Week * 2) {
//                        SurvialWarLadder curLadder = SurvialWarDbToolManager.instance.findLadderByConfId(user.getAllianceId(), confId);
//                        if (curLadder != null) {
//                            return Lists.newArrayList(curLadder.getLadderRank(), curLadder.getLadderStar(), curLadder.getLadderXp());
//                        }
//                    }
//                }
//            }
//        }
//
//        SurvialWarXpConf firstXp = ConfigManager.getInstance().getSurvialWarXpConfList().get(0);
//        return Lists.newArrayList(firstXp.getRank(), firstXp.getStar(), 0);
//    }

}
