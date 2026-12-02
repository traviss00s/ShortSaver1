# ShortSaver — Android-проект

Собственный минимальный интерфейс для yt-dlp: YouTube Shorts и обычные ссылки, MP4/MP3, выбор качества, плейлисты, индикатор прогресса, приём ссылок через Android «Поделиться».

## Сборка APK

Требуется Android Studio + JDK 17 + Android SDK. Открой папку проекта, дождись Gradle Sync и выбери Build → Build Bundle(s) / APK(s) → Build APK(s). APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

Можно также загрузить папку проекта в собственный GitHub-репозиторий. Workflow `.github/workflows/build.yml` соберёт debug APK, который можно скачать в Actions → последний запуск → Artifacts.

## Важно

Это исходный проект, а не уже собранный APK. Сборку в этой среде выполнить нельзя: здесь нет Android SDK. Текущая версия сохраняет загрузки во внутреннюю папку приложения `Android/data/com.shortsaver.app/files/ShortSaver`; экспорт в общую папку Downloads и фоновые загрузки ещё не реализованы. Поддержка YouTube зависит от обновлений yt-dlp и изменений YouTube. Скачивайте только контент, на который у вас есть права; автоматическая загрузка может противоречить условиям YouTube.
