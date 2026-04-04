import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class VeloxDB {

    private ConcurrentHashMap<String, String> store;
    private ConcurrentHashMap<String, Long> expiryMap;

    private LinkedHashMap<String, Boolean> lruMap;
    private int capacity = 5;

    private static final String FILE_NAME = "veloxdb.txt";

    public VeloxDB() {
        store = new ConcurrentHashMap<>();
        expiryMap = new ConcurrentHashMap<>();
        lruMap = new LinkedHashMap<>(capacity, 0.75f, true);

        loadFromFile();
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

        saveToFile();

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

            System.out.println("LRU EVICT - Removed: " + lruKey);
        }

        store.put(key, value);
        expiryMap.put(key, expiryTime);
        lruMap.put(key, true);

        saveToFile();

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
                        " - GET: " + key + " - EXPIRED");
                return null;
            }
        }

        if (store.containsKey(key)) {
            lruMap.get(key);

            String value = store.get(key);

            System.out.println(Thread.currentThread().getName() +
                    " - GET: " + key + " - " + value);

            return value;
        } else {
            System.out.println(Thread.currentThread().getName() +
                    " - GET: " + key + " - NOT FOUND");
            return null;
        }
    }

    public void delete(String key) {
        if (store.containsKey(key)) {
            store.remove(key);
            expiryMap.remove(key);
            lruMap.remove(key);

            saveToFile();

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

                System.out.println("CLEANUP - Removed expired: " + key);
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

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (String key : store.keySet()) {
                writer.write(key + ":" + store.get(key));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2) {
                    store.put(parts[0], parts[1]);
                    lruMap.put(parts[0], true);
                }
            }

            System.out.println("Loaded data from file.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void display() {
        System.out.println("\nCurrent Store:");
        for (String key : store.keySet()) {
            System.out.println(key + " - " + store.get(key));
        }
    }

    public int size() {
        return store.size();
    }

    public boolean containsKey(String key) {
        return store.containsKey(key);
    }

    public Set<String> getAllKeys() {
        return store.keySet();
    }

    public void clear() {
        store.clear();
        expiryMap.clear();
        lruMap.clear();
        saveToFile();

        System.out.println("STORE CLEARED");
    }

    public static void main(String[] args) throws InterruptedException {

        VeloxDB db = new VeloxDB();

        System.out.println("\nDemo");

        db.put("user1", "Mahira");
        db.put("user2", "Deepak");

        db.get("user1");

        db.put("session", "abc123", 2000);

        Thread.sleep(3000);

        db.get("session");

        System.out.println("Size: " + db.size());
        System.out.println("Contains user1: " + db.containsKey("user1"));
        System.out.println("Keys: " + db.getAllKeys());

        db.display();

        System.out.println("\nClearing DB...");
        db.clear();

        db.display();
    }
}