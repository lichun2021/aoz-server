package com.camelgames.doomsdayserver.survivalwar;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;

public class SurvivalWarSorter {

    /**
     * 结束时若出现联盟领地积分相同的情况时，根据以下顺序判断： 地块：对比据点数量，根据等级从高到低依次对比，当结果不一致时，多的胜出
     * 联盟杀敌：若对比地块还无法分出时则根据联盟个人杀敌积分之和对比
     */
    public static void doAlliSort(List<SurvivalWarFlagAlli> flags) {
         Collections.sort(flags, new Comparator<SurvivalWarFlagAlli>() {
             @Override
             public int compare(SurvivalWarFlagAlli f1, SurvivalWarFlagAlli f2) {
                 if (f1.getTotalTerrScore() == f2.getTotalTerrScore()) {
                     int maxLvl = f1.getTerrList().size() - 1;
                     int minLvl = 0;
                     for (int idx = maxLvl; idx >= minLvl; idx--) {
                         int t1 = f1.getTerrList().size() > idx ? f1.getTerrList().get(idx) : 0;
                         int t2 = f2.getTerrList().size() > idx ? f2.getTerrList().get(idx) : 0;
                         if (t1 == t2) {
                             continue;
                         }
                         return Integer.compare(t2, t1);
                     }
                     if (f1.getGoal() == f2.getGoal()) {
                         return Long.compare(f1.getAllianceId(), f2.getAllianceId());
                     }
                     return Long.compare(f2.getGoal(), f1.getGoal());
                 }
                 return Long.compare(f2.getTotalTerrScore(), f1.getTotalTerrScore());
             }
         });
    }
    
    public static void doUserSort(List<SurvivalWarFlagUser> flags) {
        Collections.sort(flags, new Comparator<SurvivalWarFlagUser>() {
            @Override
            public int compare(SurvivalWarFlagUser f1, SurvivalWarFlagUser f2) {
                if (f1.getTotalScore() == f2.getTotalScore()) {
                    return Long.compare(f2.getUserId(), f1.getUserId());
                }
                return Long.compare(f2.getTotalScore(), f1.getTotalScore());
            }
        });
   }

    /**
     * 按照段位排序
     */
    public static void doLadderSort(List<SurvivalWarFlagAlli> flags) {
//         Collections.sort(flags, new Comparator<SurvivalWarFlagAlli>() {
//             @Override
//             public int compare(SurvivalWarFlagAlli f1, SurvivalWarFlagAlli f2) {
//                 if (f1.getOldLadderRank() == f2.getOldLadderRank()) {
//                     if (f1.getOldLadderStar() == f2.getOldLadderStar()) {
//                         return Long.compare(f1.getId(), f2.getId());
//                     }
//                     return Integer.compare(f2.getOldLadderStar(), f1.getOldLadderStar());
//                 }
//                 return Integer.compare(f2.getOldLadderRank(), f1.getOldLadderRank());
//             }
//         });
    }

    /**
     * 按照增加积分高低排序
     */
    public static void doTotalXpSort(List<SurvivalWarFlagAlli> flags) {
        // Collections.sort(flags, new Comparator<SurvivalWarFlagAlli>() {
        //     @Override
        //     public int compare(SurvivalWarFlagAlli f1, SurvivalWarFlagAlli f2) {
        //         if (f1.getTotalXp() == f2.getTotalXp()) {
        //             if (f1.getOldLadderRank() == f2.getOldLadderRank()) {
        //                 if (f1.getOldLadderStar() == f2.getOldLadderStar()) {
        //                     return Long.compare(f1.getId(), f2.getId());
        //                 }
        //                 return Integer.compare(f2.getOldLadderStar(), f1.getOldLadderStar());
        //             }
        //             return Integer.compare(f2.getOldLadderRank(), f1.getOldLadderRank());
        //         }
        //         return Integer.compare(f2.getTotalXp(), f1.getTotalXp());
        //     }
        // });
    }

}
