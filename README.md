# MySQL MEMORY vs InnoDB Cache Benchmark

This repository contains a simple **Java Spring Boot** project to experiment with MySQL **MEMORY**
tables as a lightweight cache alternative to Redis/Hazelcast, compared to **InnoDB**.

> ⚠️ Note: This is meant for learning and experimentation. Not recommended for production caching
workloads.

---

## 📝 Features

- Inserts **1 million OTP tokens** into MEMORY or InnoDB tables.
- Executes **50,000 read queries**.
- Simulates **50 parallel threads** to test concurrency.
- Measures **insert and read performance** (ops/ms).
- Highlights **practical considerations** like `max_heap_table_size`.

---

## ⚙️ Setup

1. Start MySQL and set **max_heap_table_size** for MEMORY tables:

```sql
SET GLOBAL max_heap_table_size=512*1024*1024;
```

2. Clone the repository:

```bash
git clone https://github.com/ercansormaz/memory-vs-innodb-benchmark.git
cd mysql-memory-benchmark
```

3. Configure `application.properties` with your MySQL credentials.

---

## ▶️ Run

Run the Spring Boot app with:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="INNODB"
```
or
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="MEMORY"
```

The app will:
- Create table for given storage engine
- Insert test data
- Perform read queries
- Print insert/query durations in the console
- Drop the test table

---

## 📊 Observations

- MEMORY tables are **fast for reads** but may **lag behind InnoDB** in heavy insert scenarios due to **thread contention**.
- InnoDB benefits from **insert buffer and MVCC**.
- MEMORY tables require careful **memory planning** (`max_heap_table_size`).

---

## 📚 Further Reading
You can read a detailed explanation of this benchmark in the blog post here:  
👉 [Read the Blog Post](https://ercan.dev/blog/notes/mysql-memory-tables-cache-benchmark)

---

## 🤝 Contributing
Contributions are welcome! Feel free to fork the repo, submit pull requests or open issues.

---

## 📜 License
This project is licensed under the MIT License.