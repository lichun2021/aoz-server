package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;

/**
 * @ClassName BlackFridayConnectTaskConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 暴击任务配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class BigHitRateConf extends MessageBase {

    private List<Integer> nums;
    private RandomElementFactory<HitRandomObj> rateRand;

    public void init(Row row) {
        nums = GameUtility.convertStringToList(row.getCellByName("Number").getString(), Integer.class);
        rateRand = new RandomElementFactory<>();
        String[] datas = row.getCellByName("Multiple").getString().split(";");
        int size = datas.length;
        for (int index = 0; index < size; index++) {
            String str = datas[index];
            String[] strs = str.split(",");
            int strsSize = strs.length;
            for (int strIndex = 0; strIndex < strsSize; strIndex += 2) {
                HitRandomObj obj = new HitRandomObj();
                obj.setRate(Float.valueOf(strs[strIndex]));
                obj.setWeight(Integer.valueOf(strs[strIndex + 1]));
                rateRand.add(obj, obj.getWeight());
            }
        }
    }

    public List<Integer> getNums() {
        return nums;
    }

    public RandomElementFactory<HitRandomObj> getRateRand() {
        return rateRand;
    }
}
