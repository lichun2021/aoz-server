package com.camelgames.doomsdayserver.log;

import com.amazonaws.services.kinesisfirehose.AmazonKinesisFirehose;
import com.amazonaws.services.kinesisfirehose.model.PutRecordRequest;
import com.amazonaws.services.kinesisfirehose.model.Record;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class KinesisExceptionLogger extends Thread {
    private Logger errorLog = null;
    LinkedBlockingQueue<Object[]> logQueue = new LinkedBlockingQueue<Object[]>(10000);
    private static final int MAX_RECORD_SIZE = 23 * 1024; //把若干行作为一个记录发送，降低相关的成本

    private AmazonKinesisFirehose client;
    private String kinesisName = null;

    public KinesisExceptionLogger(AmazonKinesisFirehose client, Logger errorLog, String kinesisName) {
        this.client = client;
        this.errorLog = errorLog;
        this.kinesisName = kinesisName;
        start();
    }

    public void log(LogItem item, RPCError error) {
        logQueue.offer(new Object[] { item, error });
    }

    @Override
    public void run() {
        int interval = 5000; //上传的时间间隔
        int maxCount = 1000; //一次上传最多的记录数
        while (true) {
            long startTime = System.currentTimeMillis();
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                for (int i = 0; i < maxCount && !logQueue.isEmpty(); ++i) {
                    Object[] logData = logQueue.poll(1, TimeUnit.SECONDS);
                    if (logData == null) {
                        break;
                    }
                    LogItem item = (LogItem) logData[0];
                    RPCError error = (RPCError) logData[1];
                    String lineStr = toStr(item, error) + "\n";
                    byte[] lineData = lineStr.getBytes(StandardCharsets.UTF_8);
                    if (baos.size() + lineData.length > MAX_RECORD_SIZE) {
                        sendKinesisData(baos.toByteArray());
                        baos.reset();
                    }
                    baos.write(lineData);
                }
                if (baos.size() > 0) {
                    sendKinesisData(baos.toByteArray());
                }
                long endTime = System.currentTimeMillis();
                long sleepTime = (interval - (endTime - startTime));
                if (sleepTime > 0) {
                    Thread.sleep(sleepTime);
                }
            } catch (Exception e) {
                errorLog.error("KinesisLogger error", e);
            }
        }
    }

    private void sendKinesisData(byte[] byteArray) {
        for (int i = 0; i < 2; ++i) {
            try {
                PutRecordRequest request = new PutRecordRequest();
                request.withDeliveryStreamName(this.kinesisName).withRecord(new Record().withData(ByteBuffer.wrap(byteArray)));
                client.putRecord(request);
                return;

            } catch (Throwable e) {
                errorLog.error("send kinesis error!", e);
            }
            try {
                Thread.sleep(500);
            } catch (Exception e) {
            }
        }
    }

    private String toStr(LogItem item, RPCError error) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        myAppend(sb, "uid", item.userId, true);
        myAppend(sb, "name", item.name, false);
        myAppend(sb, "t", item.timestamp, false);
        myAppend(sb, "params", item.params, false);
        myAppend(sb, "error_code", error.getCode(), false);
        RPCErrorType errorType = RPCErrorType.tryGet(error.getCode());
        myAppend(sb, "error_name", errorType != null ? errorType.toString() : null, false);
        myAppend(sb, "details", error.getDetails(), false);
        
        String stackTraceStr = getStackTrace(error);
        myAppend(sb, "callstack", Base64.getEncoder().encodeToString(stackTraceStr.getBytes(StandardCharsets.UTF_8)), false);
        myAppend(sb, "callstack_md5", DigestUtils.md5Hex(getCallStackStr(stackTraceStr)), false);
        myAppend(sb, "server_id", ConstantConfig.server_id, false);
        sb.append("}");
        return sb.toString();
    }

    private String getCallStackStr(String stackTraceStr) {
        StringBuilder sb = new StringBuilder();
        String[] parts = stackTraceStr.split("\n");
        for (String p : parts) {
            p = p.trim();
            if (p.startsWith("at ")) {
                sb.append(p).append("\r\n");
            }
        }
        return sb.toString();
    }

    private String getStackTrace(RPCError error) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        error.printStackTrace(new PrintStream(baos));
        String result = new String(baos.toByteArray(),StandardCharsets.UTF_8);
        try {
            baos.close();
        } catch (Exception e) {
        }
        return result;
    }

    private void myAppend(StringBuilder sb, String key, Object data, boolean first) {
        if (!first) {
            sb.append(",");
        }
        sb.append(JsonUtils.toString(key)).append(":");
        sb.append(JsonUtils.toString(data));
    }

}
