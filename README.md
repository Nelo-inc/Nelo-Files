# Files (Android — Material 3 Expressive)

Proiect Android complet (Kotlin + Jetpack Compose + Material 3) cu compilare automată a APK-ului pe GitHub Actions.

## Cum obții APK-ul pe GitHub
1. Creează un repository nou pe GitHub și încarcă toate fișierele din acest `.zip`.
2. Mergi la tab-ul **Actions** -> workflow-ul **Build Android APK** pornește automat la fiecare `push`.
3. Când se termină, intră pe build și descarcă **NeloFiles-Debug-APK** din secțiunea **Artifacts**.

## Funcționalități incluse în cod
- **Organizare & Căutare:** căutare full-text locală, redenumire în masă, sistem de etichete `.json`, detectare duplicate SHA-256, sortare inteligentă a folderului `Downloads`.
- **Securitate & Confidențialitate:** criptare locală Vault AES-256-GCM, ștergere securizată (File Shredder), eliminare metadate EXIF.
- **Setări & Legal:** coș de gunoi intern, curățare cache, afișare fișiere ascunse/extensii, backup setări `.json`, blocare biometrică, Politica de Confidențialitate, EULA și Licențe Open-Source.
