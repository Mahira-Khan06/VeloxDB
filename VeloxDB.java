import java.util.concurrent.ConcurrentHashMap;

public class VeloxDB {

    private ConcurrentHashMap<String, String> store;

    public VeloxDB() {
        store = new ConcurrentHashMap<>();
    }
    public void put(String key, String value) {
        store.put(key, value);
        System.out.println("PUT: " + key + " -> " + value);
    }
    public String get(String key) {
        if (store.containsKey(key)) {
            String value = store.get(key);
            System.out.println("GET: " + key + " -> " + value);
            return value;
        } else {
            System.out.println("GET: " + key + " -> NOT FOUND");
            return null;
        }
    }
    public void delete(String key) {
        if (store.containsKey(key)) {
            store.remove(key);
            System.out.println("DELETE: " + key + " removed");
        } else {
            System.out.println("DELETE: " + key + " not found");
        }
    }

    // Display all key-values (for testing)
    public void display() {
        System.out.println("\nCurrent Store:");
        for (String key : store.keySet()) {
            System.out.println(key + " -> " + store.get(key));
        }
    }

    public static void main(String[] args) {

        VeloxDB db = new VeloxDB();

        db.put("user1", "Mahira");
        db.put("user2", "Deepak");

        db.get("user1");
        db.get("user3");

        db.delete("user2");
        db.delete("user3");

        db.display();
    }
}