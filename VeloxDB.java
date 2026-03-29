import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
    
public class VeloxDB {

    private ConcurrentHashMap<String, String> store;
    private ConcurrentHashMap<String, Long> expiryMap;

    private LinkedHashMap<String, Boolean> lruMap;
    private int capacity = 5;

    public VeloxDB() {
        store = new ConcurrentHashMap<>();
        expiryMap = new ConcurrentHashMap<>();

        lruMap = new LinkedHashMap<>(capacity, 0.75f, true);

        startCleanupThread();
    }

    public void put(String key, String value) {

        if (store.size() >= capacity && !store.containsKey(key)) {
            String lruKey = lruMap.keySet().iterator().next();

            store.remove(lruKey);
            expiryMap.remove(lruKey);
            lruMap.remove(lruKey);

            System.out.println("LRU EVICT -> Removed: " + lruKey);
        }

        store.put(key, value);
        expiryMap.remove(key);
        lruMap.put(key, true);

        System.out.println(Thread.currentThread().getName() +
                " -> PUT: " + key + " -> " + value);
    }

    public void put(String key, String value, long ttlMillis) {
        long expiryTime = System.currentTimeMillis() + ttlMillis;

        if (store.size() >= capacity && !store.containsKey(key)) {
            String lruKey = lruMap.keySet().iterator().next();

            store.remove(lruKey);
            expiryMap.remove(lruKey);
            lruMap.remove(lruKey);

            System.out.println("LRU EVICT -> Removed: " + lruKey);
        }

        store.put(key, value);
        expiryMap.put(key, expiryTime);
        lruMap.put(key, true);

        System.out.println(Thread.currentThread().getName() +
                " -> PUT (TTL): " + key + " -> " + value);
    }

    public String get(String key) {

        if (expiryMap.containsKey(key)) {
            long expiryTime = expiryMap.get(key);

            if (System.currentTimeMillis() > expiryTime) {
                store.remove(key);
                expiryMap.remove(key);
                lruMap.remove(key);

                System.out.println(Thread.currentThread().getName() +
                        " -> GET: " + key + " -> EXPIRED");
                return null;
            }
        }

        if (store.containsKey(key)) {

            lruMap.get(key);

            String value = store.get(key);

            System.out.println(Thread.currentThread().getName() +
                    " -> GET: " + key + " -> " + value);

            return value;
        } else {
            System.out.println(Thread.currentThread().getName() +
                    " -> GET: " + key + " -> NOT FOUND");
            return null;
        }
    }

    public void delete(String key) {
        if (store.containsKey(key)) {
            store.remove(key);
            expiryMap.remove(key);
            lruMap.remove(key);

            System.out.println(Thread.currentThread().getName() +
                    " -> DELETE: " + key + " removed");
        } else {
            System.out.println(Thread.currentThread().getName() +
                    " -> DELETE: " + key + " not found");
        }
    }

    private void cleanupExpiredKeys() {

        long now = System.currentTimeMillis();

        Iterator<Map.Entry<String, Long>> it = expiryMap.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<String, Long> entry = it.next();

            String key = entry.getKey();

            if (now > entry.getValue()) {
                store.remove(key);
                lruMap.remove(key);
                it.remove();

                System.out.println("CLEANUP -> Removed expired: " + key);
            }
        }
    }

    private void startCleanupThread() {

        Thread cleaner = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(2000);
                    cleanupExpiredKeys();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        cleaner.setDaemon(true);
        cleaner.start();
    }

    public void display() {
        System.out.println("\nCurrent Store:");
        for (String key : store.keySet()) {
            System.out.println(key + " -> " + store.get(key));
        }
    }

    public static void main(String[] args) throws InterruptedException {

        VeloxDB db = new VeloxDB();

        System.out.println("\n--- Basic Operations ---");

        db.put("user1", "Mahira");
        db.put("user2", "Deepak");

        db.get("user1");
        db.get("user3");

        db.delete("user2");
        db.delete("user3");

        db.display();

        System.out.println("\n--- TTL Demo ---");

        db.put("session", "abc123", 2000);

        Thread.sleep(5000);

        db.get("session");

        System.out.println("\n--- LRU Demo ---");

        db.put("A", "1");
        db.put("B", "2");
        db.put("C", "3");
        db.put("D", "4");
        db.put("E", "5");

        db.get("A");

        db.put("F", "6"); // should evict least used

        db.display();

        System.out.println("\nConcurrent Simulation");

        String[] keys = {"user1", "user2", "user3", "user4", "user5"};

        Thread[] threads = new Thread[5];

        for (int i = 0; i < threads.length; i++) {

            threads[i] = new Thread(() -> {

                for (int j = 0; j < 10; j++) {

                    String key = keys[(int)(Math.random() * keys.length)];
                    int operation = (int)(Math.random() * 3);

                    if (operation == 0) {
                        db.put(key, "value" + j);
                    } else if (operation == 1) {
                        db.get(key);
                    } else {
                        db.delete(key);
                    }

                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

            });

            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        System.out.println("\nFinal State");
        db.display();
    }
}