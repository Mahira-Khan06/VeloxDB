import java.util.concurrent.ConcurrentHashMap;

public class VeloxDB {

    private ConcurrentHashMap<String, String> store;

    public VeloxDB() {
        store = new ConcurrentHashMap<>();
    }

    public void put(String key, String value) {
        store.put(key, value);
        System.out.println(Thread.currentThread().getName() +
                " -> PUT: " + key + " -> " + value);
    }

    public String get(String key) {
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
            System.out.println(Thread.currentThread().getName() +
                    " -> DELETE: " + key + " removed");
        } else {
            System.out.println(Thread.currentThread().getName() +
                    " -> DELETE: " + key + " not found");
        }
    }

    // Display all key-values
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

        System.out.println("\n--- Final State After Threads ---");
        db.display();
    }
}