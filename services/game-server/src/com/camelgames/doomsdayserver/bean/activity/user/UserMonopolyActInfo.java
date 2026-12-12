package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyMapNode;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyTaskStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

@CacheAnnotation(prefix = "user_monopoly_act_info_")
public class UserMonopolyActInfo extends UserActivityBasic{

    private static final long serialVersionUID = 6321705644673539713L;
    public static final String EntryTableName = "user_monopoly_act_info";

    private int score;
    private int turn;
    private int nodeId;
    private List<Integer> hits = Lists.newArrayList();
    private Map<Integer, Integer> tasks = Maps.newHashMap();
    private Map<Integer, Integer> status = Maps.newHashMap();
    private Map<Integer, Integer> buff = Maps.newHashMap();
    private Map<Integer, Integer> stageStatus = Maps.newHashMap();
    private Set<Integer> finishNewTips = Sets.newHashSet();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        score = rs.getInt("score");
        turn = rs.getInt("turn");
        nodeId = rs.getInt("node_id");
        hits = GameUtility.convertStringToList(rs.getString("hits"), Integer.class);
        tasks = GameUtility.convertListStringToMap(rs.getString("tasks"));
        status = GameUtility.convertListStringToMap(rs.getString("status"));
        buff = GameUtility.convertListStringToMap(rs.getString("buff"));
        stageStatus = GameUtility.convertListStringToMap(rs.getString("stage_status"));
        finishNewTips = GameUtility.convertStringToSet(rs.getString("finish_new_tips"), Integer.class);
    }


    @Override
    protected String[] getExtraColumns() {
        return new String[] { "score", "turn", "node_id", "hits", "tasks", "status", "buff", "stage_status", "finish_new_tips" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { score, turn, nodeId, GameUtility.convertListToString(hits),
                GameUtility.convertIntMapToStr(tasks), GameUtility.convertIntMapToStr(status),
                GameUtility.convertIntMapToStr(buff), GameUtility.convertIntMapToStr(stageStatus), GameUtility.convertListToString(finishNewTips) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int score) {
        this.score += score;
    }

    public int getTurn() {
        return turn;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public List<Integer> getHits() {
        return hits;
    }

    public void setHits(List<Integer> hits) {
        this.hits = hits;
    }

    public Map<Integer, Integer> getTasks() {
        return tasks;
    }

    public void setTasks(Map<Integer, Integer> tasks) {
        this.tasks = tasks;
    }

    public Map<Integer, Integer> getStatus() {
        return status;
    }

    public void setStatus(Map<Integer, Integer> status) {
        this.status = status;
    }

    public Map<Integer, Integer> getBuff() {
        return buff;
    }

    public void setBuff(Map<Integer, Integer> buff) {
        this.buff = buff;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public Map<Integer, Integer> getStageStatus() {
        return stageStatus;
    }

    public void setStageStatus(Map<Integer, Integer> stageStatus) {
        this.stageStatus = stageStatus;
    }

    public boolean hasTask() {
        for (Entry<Integer, Integer> entry : tasks.entrySet()) {
            int nodeId = entry.getKey();
            int status = this.status.getOrDefault(nodeId, 0);
            if (MonopolyMapNode.getCid(nodeId) == this.turn) {
                if (status == MonopolyTaskStatus.notFinish.id()) { // 未完成和未领取
                    return true;
                }
            }
        }
        return false;
    }

    public int getNextHit(List<MonopolyMapNode> nodes) {
        int max = nodes.size();
        int nextId = 0;
        for (int i = 1; i <= 6; i++) {
            int idx = (this.nodeId + i - 1) % max + 1;
            if (!hits.contains(idx)) {
                nextId = idx;
                break;
            }
        }
        return nextId;
    }

    public Set<Integer> getFinishNewTips() {
        return finishNewTips;
    }
}
