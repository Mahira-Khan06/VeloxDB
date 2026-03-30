# 🚀 VeloxDB — In-Memory Key-Value Store (Java)

## 📌 What is this?

VeloxDB is a **simple in-memory database** built in Java.

It stores data as **key-value pairs** and supports features like:
- Expiry (TTL)
- Automatic cleanup
- Memory limit (LRU eviction)
- Thread-safe operations
- Basic persistence (save/load from file)

👉 It is inspired by systems like Redis, but simplified for learning and understanding.

---

## 🧠 What does it do?

VeloxDB allows you to:

- Store data → `put(key, value)`
- Retrieve data → `get(key)`
- Delete data → `delete(key)`
- Set expiry time → `put(key, value, ttl)`

It also:
- Automatically removes expired data
- Removes least-used data when memory is full
- Handles multiple threads safely
- Saves data to a file and reloads it on restart

---

## ⚙️ Key Features

- ✅ Key-Value Storage  
- ✅ Thread-safe using `ConcurrentHashMap`  
- ✅ TTL (Time-To-Live) support  
- ✅ Lazy expiry (checked during get)  
- ✅ Background cleanup thread  
- ✅ LRU eviction (memory control)  
- ✅ Concurrent simulation (multi-thread testing)  
- ✅ Basic file persistence  

---

## 🛠️ Tech Used

- Java  
- ConcurrentHashMap  
- LinkedHashMap (for LRU)  
- Multithreading  
- File I/O  

---

## ▶️ How to Run

### 1. Compile
```bash
javac VeloxDB.java

```

### 2. Run
```bash
java VeloxDB
```


🎯 Why this project?

This project demonstrates:

Backend system design fundamentals
Concurrency handling
Memory management (LRU)
Time-based logic (TTL)
Real-world caching concepts


```
#VeloxDB is a mini Redis-like system designed for learning system design and backend concepts in a simple way.

It is not production-ready, but it demonstrates how real systems work internally.
