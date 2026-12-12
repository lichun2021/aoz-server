package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class DigTreasureActivityConf extends CommonActivityConf {

    private Reward freeShovel;
    private Map<Integer, Treasure> treasuresConf;
    private Map<Integer, DigLevel> digLevelConfs;
    private Map<Integer, Task> taskConfs;

    @Override
    public void init() {
        parseBase();
        parseTreasure();
        parseDigLevel();
        parseTask();
    }

    private void parseBase() {
        elements("base_image").forEach(e -> {
            Row row = new Row(e);
            freeShovel = new Reward(GlobalType.digTreasureNormalShovel.id(), row.getInt("freeshovel"));
        });
    }

    private void parseTreasure() {
        Map<Integer, Treasure> treasures = Maps.newHashMap();
        elements("dig_treasure").forEach(e -> {
            Treasure treasure = new Treasure(new Row(e));
            treasures.put(treasure.getId(), treasure);
        });
        this.treasuresConf = treasures;
    }


    private void parseDigLevel() {
        Map<Integer, DigLevel> digLevels = Maps.newHashMap();
        elements("dig_level").forEach(e -> {
            DigLevel digLevel = new DigLevel(new Row(e));
            digLevels.put(digLevel.id, digLevel);
        });
        this.digLevelConfs = digLevels;
    }

    private void parseTask() {
        Map<Integer, Task> tasks = Maps.newHashMap();
        elements("dig_task").forEach(e -> {
            Task task = new Task(new Row(e));
            tasks.put(task.getId(), task);
        });
        this.taskConfs = tasks;
    }

    public Reward getFreeShovel() {
        return freeShovel;
    }

    public Map<Integer, Treasure> getTreasuresConf() {
        return treasuresConf;
    }

    public Treasure getTreasureConf(int treasureId) {
        return treasuresConf.get(treasureId);
    }

    public Map<Integer, DigLevel> getDigLevelConfs() {
        return digLevelConfs;
    }

    public DigLevel getDigLevelConf(int levelId) {
        return digLevelConfs.get(levelId);
    }

    public Map<Integer, Task> getTaskConfs() {
        return taskConfs;
    }

    public Task getTaskConf(int taskId) {
        return taskConfs.get(taskId);
    }

    public static class Treasure {
        private final int id;
        private final int[] size;

        public Treasure(Row row) {
            this.id = row.getInt("treasureId");
            String[] size = row.getString("treasureSize").split(",");
            this.size = new int[] {Integer.parseInt(size[0]), Integer.parseInt(size[1])};
        }

        public int getId() {
            return id;
        }

        public int[] getSize() {
            return size;
        }

        public int getHSize() {
            //     横
            return size[0];
        }

        public int getVSize() {
            //     纵
            return size[1];
        }

        @Override
        public String toString() {
            return "Treasure{" +
                    "id=" + id +
                    ", size=" + Arrays.toString(size) +
                    '}';
        }
    }

    public static class DigLevel {
        private final int id;
        private final RandomElementFactory<int[]> size = new RandomElementFactory<>();
        private final RandomElementFactory<List<Integer>> treasure = new RandomElementFactory<>();
        private final RandomElementFactory<Boolean> rotate = new RandomElementFactory<>();
        private final int taskId;
        private final List<Reward> rewards;
        private final int UISize;

        public DigLevel(Row row) {
            this.id = row.getInt("levelID");
            String[] size = row.getString("levelSize").split(";");
            for (String s : size) {
                String[] hvw = s.split(",");
                this.size.add(new int[] {Integer.parseInt(hvw[0]), Integer.parseInt(hvw[1])}, Integer.parseInt(hvw[2]));
            }
            String[] treasureStr = row.getString("levelTreasure").split(",");
            List<Integer> treasureIdList = IntStream.range(0, treasureStr.length - 1).map(i -> Integer.parseInt(treasureStr[i])).boxed().collect(Collectors.toList());
            this.treasure.add(treasureIdList, Integer.parseInt(treasureStr[treasureStr.length - 1]));
            String[] rotateStr = row.getString("rotate").split(";");
            for (String rw : rotateStr) {
                String[] r = rw.split(",");
                this.rotate.add("1".equals(r[0]), Integer.parseInt(r[1]));
            }
            this.taskId = row.getInt("taskID");
            this.rewards = ConfUtil.parseRewardStr(row.getString("levelReward"));
            this.UISize = row.getInt("show");
        }

        public int getId() {
            return id;
        }

        public RandomElementFactory<int[]> getSize() {
            return size;
        }

        public RandomElementFactory<List<Integer>> getTreasure() {
            return treasure;
        }

        public RandomElementFactory<Boolean> getRotate() {
            return rotate;
        }

        public int getTaskId() {
            return taskId;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        public int getUISize() {
            return UISize;
        }

        @Override
        public String toString() {
            return "DigLevel{" +
                    "id=" + id +
                    ", size=" + size +
                    ", treasure=" + treasure +
                    ", rotate=" + rotate +
                    ", taskId=" + taskId +
                    ", rewards=" + rewards +
                    ", UISize=" + UISize +
                    '}';
        }
    }

    public static class Task {
        private final int id;
        private final int type;
        private final int target;
        private final int jumpId;
        private final List<Reward> rewards;

        public Task(Row row) {
            this.id = row.getInt("taskId");
            this.type = row.getInt("taskType");
            this.target = row.getInt("taskReq");
            this.jumpId = row.getInt("taskJump");
            this.rewards = ConfUtil.parseRewardStr(row.getString("taskReward"));
        }

        public int getId() {
            return id;
        }

        public int getType() {
            return type;
        }

        public int getTarget() {
            return target;
        }

        public int getJumpId() {
            return jumpId;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

        @Override
        public String toString() {
            return "Task{" +
                    "id=" + id +
                    ", type=" + type +
                    ", target=" + target +
                    ", jumpId=" + jumpId +
                    ", rewards=" + rewards +
                    '}';
        }
    }
}
