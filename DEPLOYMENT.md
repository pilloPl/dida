# 🚀 Deployment na Render.com - Instrukcja Krok po Kroku

## 📋 Przygotowanie

### 1. Stwórz konto na GitHub (jeśli nie masz)
- Wejdź na [github.com](https://github.com)
- Zarejestruj się za darmo

### 2. Wypchnij kod do GitHub

```bash
# W terminalu, w folderze projektu:

# Jeśli jeszcze nie masz repozytorium na GitHub:
# 1. Wejdź na github.com i stwórz nowe repozytorium (np. "kruk-debts")
# 2. Nie dodawaj README, .gitignore ani licencji (już masz w projekcie)

# Dodaj zdalny origin (zamień URL na swój):
git remote add origin https://github.com/TWOJA-NAZWA/kruk-debts.git

# Dodaj wszystkie pliki (łącznie z nowymi plikami deployment):
git add .

# Stwórz commit:
git commit -m "Przygotowanie do deployment na Render.com

- Dodano Dockerfile dla konteneryzacji
- Dodano render.yaml dla konfiguracji Render
- Dodano .dockerignore dla optymalizacji buildu"

# Wypchnij na GitHub:
git push -u origin master
```

## 🌐 Deployment na Render.com

### 3. Stwórz konto na Render.com
1. Wejdź na [render.com](https://render.com)
2. Kliknij **"Get Started for Free"**
3. Zarejestruj się przez **GitHub** (łatwiejsza integracja)

### 4. Połącz repozytorium GitHub z Render

1. Po zalogowaniu, kliknij **"New +"** → **"Web Service"**
2. Kliknij **"Connect a repository"**
3. Autoryzuj Render do dostępu do GitHub
4. Wybierz repozytorium **kruk-debts**

### 5. Skonfiguruj Web Service

Render automatycznie wykryje plik `render.yaml`, ale możesz też skonfigurować ręcznie:

**Podstawowe ustawienia:**
- **Name:** `kruk-debts-app` (lub dowolna nazwa)
- **Region:** `Frankfurt` (najbliżej Polski)
- **Branch:** `master`
- **Environment:** `Docker`

**Advanced settings:**
- **Dockerfile Path:** `./Dockerfile` (już wykryte)
- **Health Check Path:** `/`
- **Plan:** `Free`

**Environment Variables (opcjonalne):**
```
PORT=8080
JAVA_OPTS=-Xmx512m -Xms256m
SPRING_PROFILES_ACTIVE=production
```

### 6. Deploy!
1. Kliknij **"Create Web Service"**
2. Render automatycznie zacznie budować aplikację
3. Proces zajmie 5-10 minut przy pierwszym deployu

### 7. Sprawdź aplikację
- Po zakończeniu buildu, Render pokaże URL typu: `https://kruk-debts-app.onrender.com`
- Kliknij w link i sprawdź swoją aplikację!

## ✅ Co dzieje się podczas deployment?

1. **Build Stage:**
   - Render pobiera kod z GitHub
   - Uruchamia Maven do zbudowania JAR
   - Tworzy obraz Docker

2. **Deploy Stage:**
   - Uruchamia kontener z aplikacją
   - Mapuje port 8080
   - Wykonuje healthcheck

## 🔄 Automatyczne Deploymenty

Każde `git push` do brancha `master` automatycznie:
1. Triggeruje nowy build na Render
2. Buduje nowy obraz Docker
3. Wdraża nową wersję aplikacji

```bash
# Wprowadź zmiany w kodzie, potem:
git add .
git commit -m "Opis zmian"
git push

# Render automatycznie zaktualizuje aplikację!
```

## 📊 Monitorowanie

W panelu Render możesz:
- ✅ Sprawdzać logi aplikacji (realtime)
- ✅ Monitorować metryki (CPU, RAM, requests)
- ✅ Śledzić historię deploymentów
- ✅ Ustawiać alerty

## ⚙️ Konfiguracja dodatkowa

### Zmiana portu (jeśli potrzebne)
Render automatycznie ustawia zmienną `PORT`. Jeśli chcesz ją użyć w Spring Boot:

**application.properties:**
```properties
server.port=${PORT:8080}
```

### Dodanie bazy danych
1. W Render Dashboard: **New +** → **PostgreSQL**
2. Plan: **Free**
3. W ustawieniach Web Service dodaj zmienną środowiskową:
   ```
   DATABASE_URL=<connection string z PostgreSQL>
   ```

### Zwiększenie pamięci (jeśli potrzebne)
W `render.yaml` możesz zmienić:
```yaml
envVars:
  - key: JAVA_OPTS
    value: "-Xmx768m -Xms256m"  # Zwiększona pamięć
```

## 🐛 Troubleshooting

### Problem: Build się nie udaje
**Rozwiązanie:** Sprawdź logi na Render, upewnij się że:
- `pom.xml` ma prawidłowe zależności
- Java 21 jest używana
- Maven build działa lokalnie

### Problem: Aplikacja się nie uruchamia
**Rozwiązanie:**
- Sprawdź logi w Render Dashboard
- Upewnij się że port 8080 jest używany
- Sprawdź czy healthcheck endpoint działa

### Problem: Aplikacja zasypia (Free tier)
**Info:** Na darmowym planie Render usypia aplikację po 15 minutach nieaktywności.
- Pierwsze uruchomienie po uśpieniu może zająć 30-60 sekund
- Rozważ upgrade do płatnego planu dla stałej dostępności

## 📝 Ważne informacje o Free Tier

**Limity darmowego planu:**
- ✅ 750 godzin miesięcznie
- ✅ 512 MB RAM
- ✅ Shared CPU
- ⚠️ Usypianie po 15 minutach nieaktywności
- ⚠️ Czas buildu: maksymalnie 90 minut

## 🎉 Gotowe!

Twoja aplikacja Spring Boot jest teraz dostępna w chmurze!

**Twój URL:** `https://kruk-debts-app.onrender.com`

Możesz udostępnić ten link znajomym, potencjalnym pracodawcom, czy dodać do portfolio!

---

**Potrzebujesz pomocy?**
- [Dokumentacja Render](https://render.com/docs)
- [Spring Boot na Render](https://render.com/docs/deploy-spring-boot)
