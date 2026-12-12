package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import com.camelgames.Assertion;

public class TowerDefenceConfManager {
    private static TowerDefenceConfManager instance;

    public static TowerDefenceConfManager getInstance() {
        if (instance == null) {
            instance = new TowerDefenceConfManager();
        }
        return instance;
    }
    
    /**key:当日购买次数  value:TreeMap(key:权重 value:TowerDefenceItemConf.Id) */
    private Map<Integer,TreeMap<Double, Integer>> allWeightMap = new HashMap<Integer, TreeMap<Double,Integer>>();
    /**key:TowerDefenceItemConf.Id  value:TreeMap(key:权重 value:折扣) */
    private Map<Integer,TreeMap<Double, Integer>> discountWeightMap = new HashMap<Integer, TreeMap<Double,Integer>>();
    
    /**
     * 给道具随机一个折扣
     * @param gid
     * @param level
     * @return
     */
    public int randomDiscount(int id) {
        if(!discountWeightMap.containsKey(id)){
            return 0;
        }
        TreeMap<Double, Integer> treeMap = discountWeightMap.get(id);
        double randomWeight = treeMap.lastKey() * Math.random();
        SortedMap<Double, Integer> tailMap = treeMap.tailMap(randomWeight, false);
        return treeMap.get(tailMap.firstKey());
    }
    /**
     * 随机一个道具
     * @param index 手动刷新的次数
     * @return
     */
    public Integer randomItem(int index) {
        if(index >= (allWeightMap.size()-1)){
            index = allWeightMap.size()-1;
        }
        TreeMap<Double, Integer> treeMap = allWeightMap.get(index);
        double randomWeight = treeMap.lastKey() * Math.random();
        SortedMap<Double, Integer> tailMap = treeMap.tailMap(randomWeight, false);
        return treeMap.get(tailMap.firstKey());
    }
    
    public void initShopWeight(){
        Map<Integer,List<Pair<Double, Integer>>> discountPairMap = new HashMap<Integer, List<Pair<Double,Integer>>>();
        Map<Integer,List<Pair<Double, Integer>>> pairMap = new HashMap<Integer, List<Pair<Double,Integer>>>();
        
        Map<Integer, List<TowerDefenceItemConf>> confMap = ConfigManager.getInstance().getTowerDefenceItemConfMap();
        for(List<TowerDefenceItemConf> confs:confMap.values()){
            for(TowerDefenceItemConf conf:confs){
                //折扣随机
                Integer id = conf.getId();
                List<Pair<Double, Integer>> discountList = discountPairMap.get(id);
                if(discountList == null){
                    discountList = new ArrayList<Pair<Double,Integer>>();
                    discountPairMap.put(id, discountList);
                }
                String discountWeights = conf.getShopDiscount();
                String[] discountWeightsArr = discountWeights.split(";");
                for(int i=0;i<discountWeightsArr.length;i++){
                    String[] discountArr = discountWeightsArr[i].split(",");
                    if(discountArr.length != 2){
                        continue;
                    }
                    int discount = Integer.parseInt(discountArr[0]);
                    int discountWeight = Integer.parseInt(discountArr[1]);
                    Assertion.isTrue(discountWeight != 0, "discountweight is zero error!");
                    Pair<Double, Integer> pair = new Pair<Double, Integer>((double) discountWeight, discount);
                    discountList.add(pair);
                }
                
                //道具随机
                if(conf.getPrice() == 0){
                    continue;
                }
                String weights = conf.getShopWeight();
                String[] weightArr = weights.split(",");
                for(int i=0;i<weightArr.length;i++){
                    int weight = Integer.parseInt(weightArr[i]);
                    List<Pair<Double, Integer>> list = pairMap.get(i);
                    if(list == null){
                        list = new ArrayList<Pair<Double,Integer>>();
                        pairMap.put(i, list);
                    }
                    Pair<Double, Integer> pair = new Pair<Double, Integer>((double) weight, id);
                    list.add(pair);
                }
                
            }
        }
        
        for(Integer id:discountPairMap.keySet()){
            List<Pair<Double, Integer>> discountList = discountPairMap.get(id);
            if(discountList != null && !discountList.isEmpty()){
                TreeMap<Double, Integer> disWeightMap = discountWeightMap.get(id);
                if(disWeightMap == null){
                    disWeightMap = new TreeMap<Double, Integer>();
                    discountWeightMap.put(id, disWeightMap);
                }
                for(Pair<Double, Integer> pair:discountList){
                    double lastWeight = disWeightMap.size() == 0 ? 0 : disWeightMap.lastKey();
                    disWeightMap.put(pair.getKey() + lastWeight, pair.getValue());//权重累加
                }
            }
        }
        for(int key:pairMap.keySet()){
            List<Pair<Double, Integer>> list = pairMap.get(key);
            if(list != null && !list.isEmpty()){
                TreeMap<Double, Integer> weightMap = allWeightMap.get(key);
                if(weightMap == null){
                    weightMap = new TreeMap<Double, Integer>();
                    allWeightMap.put(key, weightMap);
                }
                for (Pair<Double, Integer> pair : list) {
                    double lastWeight = weightMap.size() == 0 ? 0 : weightMap.lastKey();
                    weightMap.put(pair.getKey() + lastWeight, pair.getValue());//权重累加
                }
            }
        }
    }

    public Map<Integer,TreeMap<Double, Integer>> getAllWeightMap() {
        return allWeightMap;
    }

    public Map<Integer,TreeMap<Double, Integer>> getDiscountWeightMap() {
        return discountWeightMap;
    }

    public TowerDefenceItemConf getTowerDefenceItemConf(int id){
        Map<Integer, List<TowerDefenceItemConf>> confMap = ConfigManager.getInstance().getTowerDefenceItemConfMap();
        for(List<TowerDefenceItemConf> confs:confMap.values()){
            for(TowerDefenceItemConf conf:confs){
                if(conf.getId() == id){
                    return conf;
                }
            }
        }
        return null;
    }
    
    public int getRefreshCost(int refreshIndex){
        if(GlobalConf.instance.getEndlessEshopResetPrice().isEmpty()){
            return 0;
        }
        if(GlobalConf.instance.getEndlessEshopResetPrice().containsKey(refreshIndex)){
            return GlobalConf.instance.getEndlessEshopResetPrice().get(refreshIndex);
        }
        int index = GlobalConf.instance.getEndlessEshopResetPrice().size()-1;
        return GlobalConf.instance.getEndlessEshopResetPrice().get(index);
    }
}

class Pair<K, V> {

    private K key;

    private V value;

    public Pair(K key,V value) {
        this.key = key;
        this.value = value;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }
}

