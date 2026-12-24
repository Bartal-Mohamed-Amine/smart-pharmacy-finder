# Smart Pharmacy Finder

[![Build and test](https://github.com/Bartal-Mohamed-Amine/smart-pharmacy-finder/actions/workflows/build.yml/badge.svg)](https://github.com/Bartal-Mohamed-Amine/smart-pharmacy-finder/actions/workflows/build.yml)

Photograph a prescription and see which pharmacies in Rabat and Salé have the medicines, nearest first. If something is out of stock, leave an email and get an alert when it is back.

A cloud computing project at UIR, built with Java 17, Spring Boot and five Azure services.

## How it works

```mermaid
flowchart LR
    A[Prescription photo] --> B[Document Intelligence<br/>reads the text]
    B --> C[Match against<br/>known medicines]
    C --> D[(Azure SQL<br/>stock by pharmacy)]
    D -->|in stock| E[Azure Maps<br/>driving distance and time]
    D -->|out of stock| F[Email alert<br/>Communication Services]
```

The app runs on Azure App Service. If Azure Maps does not answer, distances fall back to a straight-line estimate at 30 km/h, so results are always ranked.

## Pages and API

| URL | What it does |
|---|---|
| `/upload` | Scan a prescription |
| `/results` | Available and unavailable medicines, ranked by distance |
| `/restock-simulation` | Add stock and send the waiting alerts |
| `/api/stock/search?medicines=Doliprane,Amoxicillin&lat=34.01&lon=-6.83` | The same search as JSON |
| `/api/pharmacies` | All pharmacies as JSON |

Three invented prescriptions to test with are in [`sample_prescriptions/`](sample_prescriptions/).

## Run it

You need Java 17, Maven and a SQL Server or Azure SQL database created with [`sql/schema.sql`](sql/schema.sql).

```bash
cp application-local.properties.example application-local.properties   # fill in the database
mvn spring-boot:run                                                   # http://localhost:8080/upload
mvn test
```

The Azure keys are optional. Without them, scanning and emails are switched off and distances use the fallback.
In production, set the same values as environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DOCINTEL_ENDPOINT`, `DOCINTEL_KEY`, `MAPS_KEY`, `ACS_CONNECTION_STRING`, `ACS_SENDER`.

## Limits

This is a demo. The restock page has no login, and medicine names are matched by exact text, so a misread letter is missed.

## Team

Mohamed Amine Bartal, Mohamed Raiss and Israe Boukri.
