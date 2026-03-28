import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VeloxDB {

    private ConcurrentHashMap<String, String> store;
    private ConcurrentHashMap<String, Long> expiryMap;

    public VeloxDB() {
        store = new ConcurrentHashMap<>();
        expiryMap = new ConcurrentHashMap<>();

        startCleanupThread(); // NEW
    }

    public void put(String key, String value) {
        store.put(key, value);
        expiryMap.remove(key);

        System.out.println(Thread.currentThread().getName() +
                " -> PUT: " + key + " -> " + value);
    }

    public void put(String key, String value, long ttlMillis) {
        long expiryTime = System.currentTimeMillis() + ttlMillis;

        store.put(key, value);
        expiryMap.put(key, expiryTime);

        System.out.println(Thread.currentThread().getName() +
                " -> PUT (TTL): " + key + " -> " + value +
                " (expires in " + ttlMillis + " ms)");
    }

    public String get(String key) {

        if (expiryMap.containsKey(key)) {
            long expiryTime = expiryMap.get(key);

            if (System.currentTimeMillis() > expiryTime) {
                store.remove(key);
                expiryMap.remove(key);

                System.out.println(Thread.currentThread().getName() +
                        " -> GET: " + key + " -> EXPIRED");
                return null;
            }
        }

        if (store.containsKey(key)) {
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
            long expiryTime = entry.getValue();

            if (now > expiryTime) {
                store.remove(key);
                it.remove();

                System.out.println("CLEANUP -> Removed expired key: " + key);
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

        db.put("user1", "Mahira");
        db.put("user2", "Deepak");

        db.get("user1");
        db.get("user3");

        db.delete("user2");
        db.delete("user3");

        db.display();

        // TTL Demo
        System.out.println("\nTTL Demo");

        db.put("session", "abc123", 2000);

        Thread.sleep(5000); 

        db.get("session"); 

        System.out.println("\n--- Starting Concurrent Simulation ---");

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

        System.out.println("\n Final State After Threads ");
        db.display();
    }
}