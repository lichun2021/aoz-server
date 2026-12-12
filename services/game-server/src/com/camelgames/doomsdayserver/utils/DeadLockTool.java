package com.camelgames.doomsdayserver.utils;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 在debug.log里面搜索死锁文本的工具
 * 
 * @author ocean
 *
 */
public class DeadLockTool {

    public static enum OperationType {
        TryLock, Locked, LockFailed, UnLock;
    }

    public static class LockOperation {
        long time;
        String threadName;
        String methodName;
        String lockName;
        OperationType operationType;
        String lockOwnerThread;
        String line;
        int index;

        @Override
        public String toString() {
            return "time:" + time + ",threadName:" + threadName + ",methodName:" + methodName + ",lockName:" + lockName + ",operationType:" + operationType
                    + ",lockOwnerThread:" + lockOwnerThread;
        }

        public String getLockAndTypeKey() {
            return getLockAndTypeKey(this.operationType);
        }

        public String getLockAndTypeKey(OperationType type) {
            return lockName + "_" + type;
        }

        public boolean isLockFailed() {
            return this.operationType == OperationType.LockFailed;
        }

        public boolean isTryLock() {
            return this.operationType == OperationType.TryLock;
        }

    }

    public static LockOperation parseOperation(String line, int index) {
        //格式类似195909,186- thread pool-7-thread-6 trans LoginCheckCityLevelEvent XXX ,其中pool-7-thread-6是线程名
        if (!line.matches("[0-9]{6},[0-9]{3}- thread .* trans .*")) {
            return null;
        }
        LockOperation operation = new LockOperation();
        operation.time = Integer.parseInt(line.substring(0, 6)) * 1000 + Integer.parseInt(line.substring(7, 10));
        int k1 = line.indexOf("thread ") + "thread ".length();
        int k2 = line.indexOf(" trans ");
        operation.threadName = line.substring(k1, k2);
        int k3 = k2 + " thans ".length();
        int k4 = -1;

        {
            String[] keyWords = new String[] { " try lock ", " locked ", " unlock ", " lock failed " };
            OperationType[] types = new OperationType[] { OperationType.TryLock, OperationType.Locked, OperationType.UnLock, OperationType.LockFailed };
            for (int i = 0; i < keyWords.length; ++i) {
                k4 = line.indexOf(keyWords[i]);
                if (k4 != -1) {
                    operation.operationType = types[i];
                    int lockNameStart = k4 + keyWords[i].length();
                    if (operation.operationType == OperationType.UnLock) { // 类似 com.camelgames.doomsdayserver.world.CityNode MapNode645009
                        int k = line.indexOf(" ", lockNameStart);
                        if (k == -1) {
                            System.out.println("line parse error!unlock can not find lockname!line=" + line);
                            return null;
                        }
                        operation.lockName = line.substring(k + 1);
                    } else {
                        int lockNameEnd = line.indexOf(" ", lockNameStart);
                        operation.lockName = line.substring(lockNameStart, lockNameEnd);
                    }
                    break;
                }
            }
        }
        if (k4 == -1) {
            System.out.println("line parse error!line=" + line);
            return null;
        }
        operation.methodName = line.substring(k3, k4);

        int k5 = line.indexOf("[Locked by thread ");
        if (k5 != -1) {
            int k6 = line.indexOf("]", k5);
            operation.lockOwnerThread = line.substring(k5 + "[Locked by thread ".length(), k6);
        }

        operation.line = line;
        operation.index = index;
        return operation;
    }

    public static class ThreadLockManager {
        /*
         * key: lockName + "_" + oerationType
         */
        LinkedHashMap<String, LockOperation> operations = new LinkedHashMap<>();

        public void addOperation(LockOperation operation) {
            switch (operation.operationType) {
            case TryLock:
            case Locked:
                operations.put(operation.getLockAndTypeKey(), operation);
                break;
            case UnLock:
            case LockFailed:
                operations.remove(operation.getLockAndTypeKey(OperationType.TryLock));
                operations.remove(operation.getLockAndTypeKey(OperationType.Locked));
                return;
            default:
                throw new RuntimeException("unsupport operation type!");
            }
        }

        public LockOperation getLastOperation() {
            LockOperation lastOperation = null;
            for (LockOperation lockOp : this.operations.values()) {
                lastOperation = lockOp;
            }
            return lastOperation;
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Usage Java -jar xxx com.camelgames.doomsdayserver.utils.DeadLockTool <debug file name>");
            return;
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(args[0]), "utf-8"));
        int index = 1;
        Map<String, ThreadLockManager> threadMap = new HashMap<String, DeadLockTool.ThreadLockManager>();
        for (String line = br.readLine(); line != null; line = br.readLine(), index++) {
            LockOperation operation = parseOperation(line, index);
            if (operation != null) {
                if (operation.isLockFailed()) {
                    printDeadLockInfo(threadMap, operation);
                }
                if (!threadMap.containsKey(operation.threadName)) {
                    threadMap.put(operation.threadName, new ThreadLockManager());
                }
                threadMap.get(operation.threadName).addOperation(operation);
                //System.out.println(operation.threadName + " " + threadMap.get(operation.threadName).operations.size());
            }
        }
        br.close();
    }

    public static void printDeadLockInfo(Map<String, ThreadLockManager> threadMap, LockOperation operation) {
        List<LockOperation> operations = new ArrayList<>();
        Set<String> relatedThreadNames = new HashSet<>();
        operations.add(operation);
        ThreadLockManager threadLock = threadMap.get(operation.threadName);
        if (threadLock == null) {
            System.out.println("something wrong! find lockFailed line but can not find threadName info!");
            System.out.println(operation.line + "\n\n\n");
            return;
        }
        operations.addAll(threadLock.operations.values());
        relatedThreadNames.add(operation.threadName);
            
        if (operation.lockOwnerThread == null || !threadMap.containsKey(operation.lockOwnerThread)) {
            System.out.println("something wrong! find lockFailed line but can not find lockOwnerThread!");
            System.out.println(operation.line + "\n\n\n");
            return;
        }
        String lockOwnerThread = operation.lockOwnerThread;
        do {
            ThreadLockManager owner = threadMap.get(lockOwnerThread);
            if (owner == null) {
                System.out.println("something wrong! find lockFailed line but can not find lockOwnerThread!owner=" + lockOwnerThread);
                System.out.println(operation.line + "\n\n\n");
                return;
            }
            if (relatedThreadNames.contains(lockOwnerThread)) {
                break;
            } else {
                relatedThreadNames.add(lockOwnerThread);
            }
            lockOwnerThread = null;

            LockOperation lastOperation = owner.getLastOperation();
            if (lastOperation.isTryLock()) {
                lockOwnerThread = lastOperation.lockOwnerThread;
            }
            operations.addAll(owner.operations.values());
            if (lockOwnerThread == null) {
                break;
            }
        } while (true);

        Collections.sort(operations, new Comparator<LockOperation>() {
            public int compare(LockOperation a, LockOperation b) {
                return a.index - b.index;
            }
        });
        System.out.println("find dead lock!!!!!");
        for (LockOperation lockOp : operations) {
            System.out.println(lockOp.line);
        }
        System.out.println("\n\n\n");
    }

}
