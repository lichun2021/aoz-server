package com.camelgames.doomsdayserver.payment;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.util.Utils;
import com.google.api.services.androidpublisher.AndroidPublisher;
import com.google.api.services.androidpublisher.AndroidPublisher.Purchases;
import com.google.api.services.androidpublisher.model.ProductPurchase;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GooglePurchaseCheck {

    public static void main(String[] args) {
        String packageName = args[0];
        String credentialFile = args.length < 2 ? "age-of-z-purchase-f3917a42dfa4.json" : args[1];
        String sourceFile = args.length < 3 ? "google_payment.csv" : args[2];
        String processFile = args.length < 4 ? "google_payment_process.csv" : args[3];
        int fromIndex = args.length < 5 ? 0 : Integer.valueOf(args[4]);
        int length = args.length < 6 ? 100 : Integer.valueOf(args[5]);
        BufferedWriter writer = null;
        long time = System.currentTimeMillis();
        long start = time;
        try {
            Map<String, Boolean> processed = new HashMap<>();
            Files.readAllLines(Paths.get(processFile)).stream().forEach(l -> {
                String id = l.split(",")[0];
                processed.put(id, true);
            });
            List<String> lines = Files.readAllLines(Paths.get(sourceFile), Charset.defaultCharset());
            GoogleCredential credential = GoogleCredential.fromStream(new FileInputStream(credentialFile))
                    .createScoped(Collections.singleton("https://www.googleapis.com/auth/androidpublisher"));
            AndroidPublisher publisher = new AndroidPublisher.Builder(Utils.getDefaultTransport(), Utils.getDefaultJsonFactory(), credential)
                    .setApplicationName(packageName).build();
            final Purchases purchases = publisher.purchases();
            int count = 0;
            writer = new BufferedWriter(new FileWriter(processFile, true));
            int end = Math.min(fromIndex + length, lines.size());
            for (int i = fromIndex; i < end; i++) {
                String line = lines.get(i);
                String[] content = line.split(",");
                String id = content[0];
                String token = content[1];
                String productId = content[2];
                String str = null;
                if (processed.containsKey(id)) {
                    continue;
                }
                try {
                    ProductPurchase purchase = purchases.products().get(packageName, productId, token).execute();
                    if (purchase != null) {
                        str = id + "," + purchase.getAcknowledgementState() + "," + purchase.getConsumptionState() + "," + purchase.getPurchaseState() + "\n";
                    }
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
                count++;
                if (count % 100 == 0) {
                    long now = System.currentTimeMillis();
                    System.out.println("当前执行数量" + count + ", 耗时" +  (now - time) + "ms");
                    time = now;
                }
                if (str != null) {
                    writer.write(str);
                    writer.flush();
                }
            }
        } catch (Exception e) {
            System.err.println("Error writing to file: " + e.getMessage());
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        System.out.println("总执行时间" + (System.currentTimeMillis() - start) + "ms");
    }
}
