package com.camelgames.doomsdayserver.console;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class RestartServerDaemon {

    private static long lastStdoutTime;
    private static boolean finish = false;

    private static void outputErrorInfo(InputStream is) {
        try {
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(is, "utf-8"));
            for (String line = errorReader.readLine(); line != null; line = errorReader.readLine()) {
                System.out.println(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void sendCmdToRemoteServer(java.io.OutputStream os, String cmdFileName) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(cmdFileName));
        OutputStreamWriter writer = new OutputStreamWriter(os);
        for (String line = br.readLine(); line != null; line = br.readLine()) {
            line = line.trim();
            writer.write(line + "\n");
        }
        br.close();
        writer.close();
    }

    private static void checkLastStdoutTime() {
        try {
            while (!finish) {
                Thread.sleep(10000);
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastStdoutTime > 30 * 1000) { //表示已经30秒没有收到启动的更新消息了
                    System.out.println("已经30秒没有收到服务器的输出信息，启动很可能失败!");
                    System.exit(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("RestartServerDaemon  <host> <remote path> <shell file name>");
            System.exit(1);
        }
        String remoteServer = args[0];
        String remotePath = args[1];
        String shellFileName = args[2];
        String[] cmds = new String[] { "ssh", "-t", remoteServer, "cd " + remotePath + " ; bash --login" };

        final Process process = Runtime.getRuntime().exec(cmds, null, null);
        sendCmdToRemoteServer(process.getOutputStream(), shellFileName); //把shellFileName脚本内容发送给游戏所在的Linux服务器
        lastStdoutTime = System.currentTimeMillis();
        Executor executor = Executors.newFixedThreadPool(2);
        executor.execute(new Runnable() {
            @Override
            public void run() {
                outputErrorInfo(process.getErrorStream()); //调试目的,输出错误信息
            }
        });

        executor.execute(new Runnable() {
            @Override
            public void run() {
                checkLastStdoutTime(); //如果进程一段时间内没有输出,认为重启失败
            }
        });
        while (process.isAlive()) {
            process.waitFor(5, TimeUnit.SECONDS);
            BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream(), "utf-8"));
            for (String line = br.readLine(); line != null; line = br.readLine()) {
                System.out.println(line);
                lastStdoutTime = System.currentTimeMillis();
                if (line.indexOf("server started, used") != -1) { //检查服务器输出,检测到重启成功关键字以后退出
                    System.out.println("服务器重启完成!");
                    finish = true;
                    System.exit(0);
                }
            }
        }
        System.out.println("exit code:" + process.exitValue());
        System.out.println("重启意外结束，服务器重启失败！");
        System.exit(1);
    }

}
