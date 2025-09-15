package org.example;

import com.google.gson.Gson;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

public class CrptApi {

    private final Semaphore semaphore;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public CrptApi(TimeUnit timeUnit, int requestLimit) {
        this.semaphore = new Semaphore(requestLimit, true);
        scheduler.scheduleAtFixedRate(() -> {
            int permitsToRelease = requestLimit - semaphore.availablePermits();
            if (permitsToRelease > 0) {
                semaphore.release(permitsToRelease);
            }
        }, 0, 1, timeUnit);
    }

    public void createDocument(Document document, String signature) throws InterruptedException {
        semaphore.acquire();
        String jsonDocument = new Gson().toJson(document);
        String base64Document = Base64.getEncoder().encodeToString(jsonDocument.getBytes(StandardCharsets.UTF_8));
        Map<String, String> payload = new HashMap<>();
        payload.put("product_document", base64Document);
        payload.put("document_format", "MANUAL");
        payload.put("type", "LP_INTRODUCE_GOODS");
        payload.put("signature", signature);
        String finalJson = new Gson().toJson(payload);
        System.out.println("Prepared JSON to send to API: " + finalJson);
    }

    public static class Document implements Serializable {
        private String something;
        private DataClass data;
        static class DataClass{
            String someData;
            DataClass(String someData){
                this.someData = someData;
            }
        };
        public Document() {
        }
    }
}
