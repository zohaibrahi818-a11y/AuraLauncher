# ⚡ Aura Launcher & Battery Guard (Android)

Yeh aik **asli Android Kotlin project** hai jo khas taur par **Oppo, Vivo, Realme aur OnePlus** mobiles ke liye banaya gaya hai.

## ✨ Is App mein kya Features hain?
1. **Unique Custom Status Bar (Home Screen par):** Default top bar ko chhupa kar apni custom pill bar dikhata hai — live **Time**, **Wi-Fi signal dots**, aur **Battery % / Charging**.
2. **4 Unique Icon Themes + Shapes:** `Neon Glow`, `Royal Gold`, `Aurora Glass`, aur `Emerald Cyber` — aur `Squircle`, `Circle`, `Soft Box` frames!
3. **Real Battery Guard:**
   - Live battery %, temperature (°C), aur charging status dikhata hai.
   - `UsageStatsManager` se pichle 24 ghanton ki sab se heavy apps nikal kar deta hai.
   - Har app par 1-tap **"Stop / Restrict"** button jo seedha us app ki Android Settings khol kar **Force Stop / Restrict Background** karne mein madad karta hai.
   - Oppo / Vivo / Realme / OnePlus ke mutabiq automatic battery tip!

## 📲 Mobile par APK bana kar install karne ke 2 tareeqe

### Tareeqa 1: Cloud se APK banayein (Asaan — bina heavy PC ke)
1. Is `AuraLauncher` folder ko apne **GitHub** account par upload (push) karein.
2. Repo ke **Actions** tab mein jayein → **Build AuraLauncher APK** workflow khud chal jayega.
3. Green checkmark aane par **Artifacts → `AuraLauncher-debug-apk`** download karein, unzip karein aur `app-debug.apk` apne phone mein bhej kar install karein!

### Tareeqa 2: Android Studio se
1. Android Studio mein `AuraLauncher` folder open karein.
2. Gradle sync mukammal hone dein.
3. **Build → Build Bundle(s) / APK(s) → Build APK(s)** click karein.
4. Generated `app-debug.apk` phone mein copy kar ke install karein.

## ⚙️ Install karne ke baad 2 Settings zaroor karein
1. **Home Launcher set karein:** `Settings → Apps → Default apps → Home app → Aura Launcher`.
2. **Battery Guard on karein:** App ke andar **Guard → Usage Access Kholen → Aura Launcher** allow karein.

> **Zaroori Note:** Android security ki wajah se koi bhi normal app bina Root ke background apps ko chupke se kill nahi kar sakti aur na hi dusri apps ke andar system status bar badal sakti hai. Is liye yeh app **Home Screen par 100% unique status bar & icons** deti hai aur **1-tap mein asli Battery Restrict / Force Stop** settings kholti hai — koi fake RAM cleaner nahi!
