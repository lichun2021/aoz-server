package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.ServerEnums.ReviewPopPoint;
import com.camelgames.doomsdayserver.configs.ReviewPopPointConf.ReviewPopPointSubConf;

public class ReviewPopConfManager {

    public static ReviewPopConfManager instance = new ReviewPopConfManager();

    public int calcSoliderScore(int key, int num) {
        ReviewPopPointConf point = ConfigManager.getInstance().getReviewPopPointConfMap().get(ReviewPopPoint.SoliderLevel.id());

        int score = 0;
        for (ReviewPopPointSubConf sub : point.subs) {
            if (sub.getLevel() == key) {
                score += num * sub.getScore();
            }
        }
        return score;
    }

    public int calcResourceScore(int key, int num) {
        ReviewPopPointConf point = ConfigManager.getInstance().getReviewPopPointConfMap().get(ReviewPopPoint.Resource.id());
        int score = 0;
        for (ReviewPopPointSubConf sub : point.subs) {
            if (sub.getGid() == key) {
                score += num * sub.getScore();
            }
        }
        return score;
    }

}
