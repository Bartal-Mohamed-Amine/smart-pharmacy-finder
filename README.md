# 💊 Smart Pharmacy Finder

> **University Project | Cloud Computing | Java 17, Spring Boot, Azure**
> 
> *Upload a prescription, find pharmacies with the medicines, ranked by distance.*

---

## 🚀 Team Roadmap Status

- [x] **Step 1: Azure Setup** (Resource Group `rg-pharmacy-finder` in Spain Central, SQL Server, Document Intelligence, Communication Services)
- [x] **Step 2: Azure SQL Database** (Tables: `pharmacies`, `medications`, `stock`, `requests` + Rabat/Salé seed data)
- [x] **Step 3: Spring Boot Project & DB Connection** (Maven, Thymeleaf, JDBC, Azure SQL Driver)
- [x] **Step 4: Document Intelligence** — Upload prescription image and extract medication names via Azure AI.
- [x] **Step 5: Stock Search** — Query stock per medicine, split into Available & Unavailable, out-of-stock notification queue.
- [x] **Step 6: Azure Maps Ranking** *(Member C)* — Rank available pharmacies by distance from patient location.
- [x] **Step 7: Notifications** *(Member C)* — Send restock email alerts via Azure Communication Services.
- [x] **Step 8: Deploy to App Service** *(Member D)* — Live on Azure App Service (`pharmacyfinder-2026-app` in Spain Central).

🌐 **Live Production URL:** [https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net](https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net)

---

## ☁️ Live Cloud Pages
* **Page 1 - Prescription Upload & OCR:** [https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net/upload](https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net/upload)
* **Page 2 - Stock & Azure Maps Distance Ranking:** [https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net/results](https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net/results)
* **Page 3 - Restock Simulation & Email Alerts:** [https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net/restock-simulation](https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net/restock-simulation)
* **Pharmacies Directory (13 Rabat/Salé Pharmacies):** [https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net/pharmacies](https://pharmacyfinder-2026-app-bpebb2d0cgbgfmb5.spaincentral-01.azurewebsites.net/pharmacies)

---

## 🛠️ Tech Stack & Requirements

* **Java 17** (Temurin / OpenJDK 17)
* **Maven 3.8+**
* **Spring Boot 3.3.5** (Spring Web, Thymeleaf, JDBC)
* **Azure SQL Database** (Spain Central, `pharmacydb`)
* **Azure Document Intelligence** (Spain Central, `docintel-pharmacy-finder`)
* **Azure Maps** (Route Directions API & Distance Matrix)
* **Azure Communication Services** (`pharmacyfinder-acs-2026`)
* **Azure App Service** (Linux B1, `pharmacyfinder-2026-app` in Spain Central)

---

## 📄 Test Prescriptions Included
To test the OCR prescription scanning without a physical paper prescription, 3 realistic Moroccan medical prescriptions are included in the repository under [`sample_prescriptions/`](sample_prescriptions/):
1. **`prescription_1_doliprane_amoxicillin_spasfon.png`** (Dr. Amina Benjelloun — Doliprane, Amoxicillin, Spasfon)
2. **`prescription_2_ventoline_solupred_aerius.png`** (Dr. Karim Tazi — Ventoline, Solupred, Aerius)
3. **`prescription_3_augmentin_kardegic_atorvastatin.png`** (Dr. Youssef El Mansouri — Augmentin, Kardegic, Atorvastatin)

---

## 👥 Project Team (UIR)
* **Mohamed Amine Bartal** (`mohamed-amine.bartal@uir.ac.ma`)
* **Mohamed Raiss** (`mohamed.raiss@uir.ac.ma`)
* **Israe Boukri** (`israe.boukri@uir.ac.ma`)

---

## 🏃 Getting Started (For Team Members)

### 1. Clone the repository
```bash
git clone <REPO_URL>
cd smart-pharmacy-finder
```

### 2. Run the application
```bash
mvn spring-boot:run
```
Or package and run the JAR:
```bash
mvn clean package -DskipTests
java -jar target/smart-pharmacy-finder-0.0.1-SNAPSHOT.jar
```

### 3. Open in Browser
* **Step 3 - Live Pharmacies List:** [http://localhost:8080](http://localhost:8080)
* **Step 5 - Medicine Stock Search & Results:** [http://localhost:8080/results](http://localhost:8080/results)
* **REST API - Stock Search:** [http://localhost:8080/api/stock/search?medicines=Doliprane,Amoxicillin,Ozempic](http://localhost:8080/api/stock/search?medicines=Doliprane,Amoxicillin,Ozempic)
* **REST API - Pharmacies JSON:** [http://localhost:8080/api/pharmacies](http://localhost:8080/api/pharmacies)

---

## 🔑 Configuration Keys
All Azure keys and connection strings are centralized in `src/main/resources/application.properties`.
