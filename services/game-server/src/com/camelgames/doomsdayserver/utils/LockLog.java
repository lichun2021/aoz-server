package com.camelgames.doomsdayserver.utils;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class LockLog {
    private static final String LOCK_LOG = "F:\\Download\\lock\\debug.log.07-25-1300-1309.lock";
    private static List<String> lineList = Lists.newArrayList();
    private static List<LockLog> lockList = Lists.newArrayList();

    private String timeStr;
    private long timeLong;
    private String thread;
    private String pool;
    private String rpc;
    private String node;
    private String lockThread;
    private boolean tryLock;
    private boolean locked;
    private boolean unlock;
    private boolean failLock;
    private String lineIds = "";
    private long lockTime;
    private String deadLock = "";

    public static void main(String[] args) throws Exception {
        lineList = Files.readAllLines(Paths.get(LOCK_LOG));

        long now = System.currentTimeMillis();
        for (int lineId = 0; lineId < lineList.size(); lineId++) {
            setLockLog(lineId, now);
        }

        now = System.currentTimeMillis();
        for (int lockId = 0; lockId < lockList.size(); lockId++) {
            setLockTime(lockId, now);
        }

        // 检查死锁这步比较耗时,可以注释
//        now = System.currentTimeMillis();
//        Multimap<String, String> multimap = ArrayListMultimap.create();
//        for (int lockId = 0; lockId < lockList.size(); lockId++) {
//            setDeadLock(lockId, multimap, now);
//        }

        writeCsv();

        System.out.println("死锁时间:" + JSON.toJSONString(lockList.parallelStream().filter(l -> l.lockTime > 0).map(l -> l.lockTime).distinct().collect(Collectors.toSet())));
        lockList.parallelStream().filter(l -> ! Strings.isNullOrEmpty(l.deadLock)).forEach(l -> System.out.println("死锁日志:" + l.deadLock));
    }

    private static void setLockLog(int lineId, long startTime) throws Exception {
        String lineStr = lineList.get(lineId);
        if (lineStr.trim().isEmpty() || !lineStr.contains("thread pool")) {
            return;
        }
        LockLog lock = new LockLog();
        if (lineStr.contains("try lock ")) {
            lock.tryLock = true;
            String temp = lineStr.split("try lock ")[1].trim();
            if (temp.contains("com.camelgames.doomsdayserver")) {
                lock.node = temp.split(" ")[1];
            } else {
                lock.node = temp.split(" ")[0];
            }
        } else if (lineStr.contains("locked ")) {
            lock.locked = true;
            String temp = lineStr.split("locked ")[1].trim();
            if (temp.contains("com.camelgames.doomsdayserver")) {
                lock.node = temp.split(" ")[1];
            } else {
                lock.node = temp.split(" ")[0];
            }
        } else if (lineStr.contains("unlock ")) {
            lock.unlock = true;
            String temp = lineStr.split("unlock ")[1].trim();
            if (temp.contains("com.camelgames.doomsdayserver")) {
                lock.node = temp.split(" ")[1];
            } else {
                lock.node = temp.split(" ")[0];
            }
        } else if (lineStr.contains("lock failed ")) {
            lock.failLock = true;
            String temp = lineStr.split("lock failed ")[1].trim();
            if (temp.contains("com.camelgames.doomsdayserver")) {
                lock.node = temp.split(" ")[1];
            } else {
                lock.node = temp.split(" ")[0];
            }
        } else {
            return;
        }
        lock.timeStr = lineStr.substring(0, 10);

        char[] c = lock.timeStr.toCharArray();
        lock.timeLong = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").parse("2020-01-01 " + c[0] + c[1] + ":" + c[2] + c[3] + ":" + c[4] + c[5]).getTime();

        lock.thread = lineStr.substring(19).trim().split(" ")[0];
        lock.pool = lock.thread.split("thread")[0];
        String temp = lineStr.split(" trans ")[1].trim();
        if (temp.startsWith("try lock") || temp.startsWith("locked") || temp.startsWith("unlock") || temp.startsWith("lock failed")) {
            lock.rpc = "";
        } else {
            if (temp.startsWith("class")) {
                lock.rpc = temp.split(" ")[1];
            } else {
                lock.rpc = temp.split(" ")[0];
            }

        }
        if (lineStr.contains("Locked by thread")) {
            lock.lockThread = lineStr.split("Locked by thread")[1].replace("]", "").trim();
        } else {
            lock.lockThread = "";
        }

        lock.lineIds += lineId + ",";

        LockLog mergeLock = lockList.isEmpty() ? null : lockList.get(lockList.size() - 1);
        if (mergeLock != null && mergeLock.equals(lock) && !mergeLock.unlock && !mergeLock.failLock) {
            if (lineId == 500272 || lineId == 500273) {
                System.out.println("merge " + lineStr + " " + lock.timeLong);
            }
            // merge to lockers
            if (lock.tryLock) {
                mergeLock.tryLock = true;
            }
            if (lock.locked) {
                mergeLock.locked = true;
            }
            if (lock.unlock) {
                mergeLock.unlock = true;
            }
            if (lock.failLock) {
                mergeLock.failLock = true;
            }
            mergeLock.lineIds += lock.lineIds;
        } else {
            if (lineId == 500272 || lineId == 500273) {
                System.out.println("add " + lineStr + " " + lock.timeLong);
            }
            // add to lockers
            lockList.add(lock);
        }

        printStr(lineId, "setLockLog time=" + (System.currentTimeMillis() - startTime) + " ,line=" + lineId + " ,total=" + lineList.size() + " ,left=" + (lineList.size() - lineId));
    }

    private static void setLockTime(int lockId, long startTime) {
        LockLog lock = lockList.get(lockId);
        if (lock.lockTime > 0) {
            return;
        }
        if (lock.tryLock || lock.locked) {
            List<LockLog> list = Lists.newArrayList();
            long time = 0;
            for (int j = lockId; j < lockList.size(); j++) {
                LockLog nextLock = lockList.get(j);
                if (lock.thread.equalsIgnoreCase(nextLock.thread) && lock.rpc.equalsIgnoreCase(nextLock.rpc)) {
                    list.add(nextLock);
                    if (nextLock.unlock || nextLock.failLock) {
                        time = nextLock.timeLong - lock.timeLong;
                        break;
                    }
                }
            }
            for (LockLog l : list) {
                l.lockTime = time / 1000;
            }
        }
        printStr(lockId, "setLockTime time=" + (System.currentTimeMillis() - startTime) + " ,line=" + lockId + " ,total=" + lockList.size() + " ,left=" + (lockList.size() - lockId));
    }

    private static void setDeadLock(int lockId, Multimap<String, String> multimap, long startTime) {
        LockLog lock = lockList.get(lockId);
        if (lock.tryLock) {
            multimap.put(lock.thread, lock.node);

            multimap.keySet().stream().forEach(thread -> {
                List<String> intersection = multimap.get(lock.thread).stream().filter(l -> multimap.get(thread).contains(l)).collect(Collectors.toList());
                if (intersection.size() > 1) {
                    List<String> s1 = multimap.get(lock.thread).stream().filter(l -> intersection.contains(l)).collect(Collectors.toList());
                    List<String> s2 = multimap.get(thread).stream().filter(l -> intersection.contains(l)).collect(Collectors.toList());
                    for (int k = 0; k < s1.size(); k++) {
                        if (!s1.get(k).equalsIgnoreCase(s2.get(k))) {
                            lock.deadLock = ("(" + lock.thread + " " + JSON.toJSONString(s1) + ") (" + thread + " " + JSON.toJSONString(s2) + ")").replace("\"", "").replace(",", "-");
                            break;
                        }
                    }
                }
            });
        }
        if (lock.unlock || lock.failLock) {
            multimap.remove(lock.thread, lock.node);
        }
        printStr(lockId, "setDeadLock time=" + (System.currentTimeMillis() - startTime) + " ,line=" + lockId + " ,total=" + lockList.size() + " ,left=" + (lockList.size() - lockId));
    }

    private static void writeCsv() throws Exception {
        // 不打印只有unlock的rpc
        Set<String> rpcs = lockList.stream().filter(l -> l.tryLock).map(l -> l.rpc).collect(Collectors.toSet());

        // 根据pool分列
        List<String> pools = Lists.newArrayList(lockList.stream().map(l -> l.pool).collect(Collectors.toSet()));
        Collections.sort(pools);

        StringBuilder sb = new StringBuilder();
        {
            sb.append("timeStr,");
            pools.forEach(l -> sb.append(l + ","));
            sb.append("rpc,node,try lock,locked,unlock,lock failed,Locked by thread,lockTime,deadLock,,,lineIds" + "\r\n");
        }
        {
            lockList.stream().filter(l -> rpcs.contains(l.rpc)).forEach(l -> {
                sb.append("\"" + l.timeStr + "\"" + ",");
                pools.forEach(p -> {
                    if (l.pool.equalsIgnoreCase(p)) {
                        sb.append("\"" + l.thread + "\"" + ",");
                    } else {
                        sb.append("\"" + "" + "\"" + ",");
                    }
                });
                sb.append("\"" + l.rpc + "\"" + ",");
                sb.append("\"" + l.node + "\"" + ",");
                sb.append("\"" + (l.tryLock ? "T" : "") + "\"" + ",");
                sb.append("\"" + (l.locked ? "L" : "") + "\"" + ",");
                sb.append("\"" + (l.unlock ? "U" : "") + "\"" + ",");
                sb.append("\"" + (l.failLock ? "F" : "") + "\"" + ",");
                sb.append("\"" + l.lockThread + "\"" + ",");
                sb.append("\"" + (l.lockTime > 0 ? l.lockTime + "s" : "") + "\"" + ",");
                sb.append("\"" + l.deadLock + "\"" + ",");
                sb.append("\"" + "" + "\"" + ",");
                sb.append("\"" + "" + "\"" + ",");
                sb.append("\"" + l.lineIds + "\"" + "\r\n");
            });
        }
        FileTools.write(LOCK_LOG + ".csv", sb.toString());
        System.out.println("write success");
    }

    @Override
    public boolean equals(Object obj) {
        LockLog o = (LockLog) obj;
        return this.timeStr.equalsIgnoreCase(o.timeStr) && this.thread.equals(o.thread) && this.rpc.equals(o.rpc) && this.node.equals(o.node);
    }

    private static void printStr(int count, String str) {
        if (count % 100000 == 0) {
            System.out.println(str);
        }
    }
}
