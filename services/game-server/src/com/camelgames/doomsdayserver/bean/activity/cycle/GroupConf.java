package com.camelgames.doomsdayserver.bean.activity.cycle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.GSService;

public class GroupConf {
    private static final int cycle_task_max_days = 7;
    private int id;
    private int usCycleLimit;
    private int cnCycleLimit;

    private List<SubActivityOrder> runTasks = new ArrayList<SubActivityOrder>();
    private List<SubActivityOrder> allTasks = new ArrayList<SubActivityOrder>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCycleLimit() {
        int sourceGroupId = GSService.instance.getGroup(ConstantConfig.server_id);
        return sourceGroupId == 0 ? usCycleLimit : cnCycleLimit;
    }

    public void setCycleLimit(int usCycleLimit, int cnCycleLimit) {
        this.usCycleLimit = usCycleLimit;
        this.cnCycleLimit = cnCycleLimit;
    }

    // public List<Integer> getRunTasks() {
    // return runTasks;
    // }
    //
    // public void setRunTasks(List<Integer> runTasks) {
    // this.runTasks = runTasks;
    // }
    //
    // public void addRunTask(int taskId) {
    // runTasks.add(taskId);
    // }
    //
    // public List<SubActivityOrder> getAllTasks() {
    // return allTasks;
    // }

    public void addAllTask(SubActivityOrder order) {
        allTasks.add(order);
    }

    public List<SubActivityOrder> getRunTasks() {
        return runTasks;
    }

    public List<SubActivityOrder> getAllTasks() {
        return Collections.unmodifiableList(allTasks);
    }

    public boolean containsTask(int taskId) {
        for (SubActivityOrder order : this.runTasks) {
            if (order.getId() == taskId) {
                return true;
            }
        }
        return false;
    }

    public SubActivityOrder getNextTask(int taskId) {
        boolean existCurrent = false;
        for (SubActivityOrder order : this.runTasks) {
            if (order.getId() == taskId) {
                existCurrent = true;
                continue;
            }
            if (existCurrent) {
                return order;
            }
        }
        return null;
    }

    public void setRunTasks(List<SubActivityOrder> runTasks) {
        this.runTasks = runTasks;
    }

    public void setAllTasks(List<SubActivityOrder> allTasks) {
        this.allTasks = allTasks;
    }

    public List<Integer> getRandomTask() {
        List<SubActivityOrder> list = new ArrayList<SubActivityOrder>();
        List<SubActivityOrder> other = new ArrayList<SubActivityOrder>();
        other.addAll(allTasks);
        boolean containsProduceSoldierTask = false;
        for (int i = 0; i < this.allTasks.size(); i++) {
            SubActivityOrder order = this.allTasks.get(i);
            if (order.isOrder()) {
                list.add(order);
                other.remove(order);
            }
            if (order.getId() == 2) {
                containsProduceSoldierTask = true;
            }
        }
        while (other.size() > 0 && getTotalDay(list) < cycle_task_max_days) {
            SubActivityOrder so = other.get(new Random().nextInt(other.size()));
            /*
             * 当任务列表包含造兵任务时，战力放前边,1为战力，2为造兵 判断生成的任务里已经有造兵任务，才把战力放到队列里
             */
            if (containsProduceSoldierTask && so.getId() == 1) {
                boolean isSet = false;
                for (SubActivityOrder rso : list) {
                    if (rso.getId() == 2) {
                        isSet = true;
                    }
                }
                if (!isSet) {
                    continue;
                }
            }
            list.add(0, so);
            other.remove(so);
        }

        List<Integer> result = new ArrayList<Integer>();
        for (SubActivityOrder order : list) {
            result.add(order.getId());
        }
        return result;
    }

    public List<SubActivityOrder> getTaskOrders(List<Integer> ids) {
        List<SubActivityOrder> result = new ArrayList<SubActivityOrder>();
        if (ids == null) {
            return result;
        }
        for (Integer id : ids) {
            for (SubActivityOrder order : this.allTasks) {
                if (order.getId() == id) {
                    result.add(order);
                }
            }

        }

        return result;
    }

    private int getTotalDay(List<SubActivityOrder> list) {
        int day = 0;
        for (SubActivityOrder order : list) {
            day = day + order.getDays();
        }
        return day;
    }

    public SubActivityOrder getSubActivityOrder(int taskId) {
        for (SubActivityOrder order : this.allTasks) {
            if (order.getId() == taskId) {
                return order;
            }
        }
        return null;

    }

    public int getSubActivityStartTime(int taskId) {
        int time = 0;
        for (SubActivityOrder order : this.runTasks) {
            if (order.getId() == taskId) {
                break;
            } else {
                time = time + order.getTime();
            }
        }
        return time;
    }

    public int getSubActivityEndTime(int taskId) {
        int time = 0;
        for (SubActivityOrder order : this.runTasks) {
            time = time + order.getTime();
            if (order.getId() == taskId) {
                return time;
            }
        }
        return time;
    }

    public int getSubActivityTime(int taskId) {
        int time = 0;
        for (SubActivityOrder order : this.allTasks) {

            if (order.getId() == taskId) {
                return order.getTime();
            }
        }
        return time;
    }

    public boolean taskIsValid() {
        return this.runTasks != null && this.runTasks.size() > 0;
    }
}
