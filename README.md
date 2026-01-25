# hapifyMe API Automation Framework

Framework de testare automată REST pentru aplicația de test **https://test.hapifyme.com**  
Proiect realizat în cadrul cursului de QA Automation (sesiunea 20) – temă finală CI/CD.

**Tehnologii folosite:**
- Java 25
- Maven
- RestAssured (pentru API testing)
- JUnit 5
- Awaitility (pentru polling/retry pe răspunsuri async dacă e nevoie)
- Modele POJO pentru request/response (ex: UserRegisterRequest, UserLoginResponse etc.)

## Descriere proiect

Acest proiect acoperă un flux complet de viață al utilizatorului (user lifecycle):
- Înregistrare utilizator nou (cu date generate random)
- Logare
- Actualizare profil
- Verificare date profil
- Cazuri negative: email duplicat, parole necorespunzătoare, credențiale invalide etc.

Testele sunt organizate în clasa `UserLifecycleTest` din pachetul `com.hapifyme.api.tests`.

## Pipeline CI(Github Actions)

![Pipeline verde - teste trecute cu succes](SS.png)

## Cum rulezi testele local

1. Clonează repository-ul:
   ```bash
   git clone https://github.com/A-Belean/qa-hw20.git
   cd qa-hw20
2. Rulează testele cu Maven:
   ```bash
    mvn clean test
