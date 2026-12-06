# Заметки 📝

[![Build APK](https://github.com/DeeMan178/Zametki/actions/workflows/android.yml/badge.svg)](https://github.com/DeeMan178/Zametki/actions/workflows/android.yml)
[![Release](https://img.shields.io/github/v/release/DeeMan178/Zametki)](https://github.com/DeeMan178/Zametki/releases)

Простое и быстрое Android-приложение для заметок на Kotlin с Material Design 3.

## Возможности

- 📝 Создание, редактирование и удаление заметок
- 🔍 Мгновенный поиск по заголовку и тексту
- ↩️ Отмена удаления (Snackbar «Отменить»)
- 💾 Автосохранение локально на устройстве
- 🌙 Светлая и тёмная тема
- 🎨 Адаптивная иконка

## Установка

Скачайте последний APK из [Releases](https://github.com/DeeMan178/Zametki/releases) и установите его на устройство (разрешение на установку из неизвестных источников).

## Автоматическая сборка (GitHub Actions)

Сборка APK настроена в [`.github/workflows/android.yml`](.github/workflows/android.yml) и запускается автоматически:

| Событие | Результат |
|---|---|
| Push в `main` | Сборка APK, артефакт в Artifacts |
| Pull request в `main` | Контрольная сборка |
| Тег `v*` (например `v1.0.0`) | Сборка + **GitHub Release с APK** |
| Ручной запуск (workflow_dispatch) | Сборка APK |

Релиз можно создать так:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Сборка вручную

Требования: JDK 17, Android SDK (compileSdk 34).

```bash
./gradlew assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

По умолчанию release-сборка подписывается debug-ключом (APK можно установить). Для своей подписи создайте `keystore.properties` в корне репозитория (файл в `.gitignore`):

```properties
storeFile=my.keystore
storePassword=***
keyAlias=myalias
keyPassword=***
```

## Технологии

- Kotlin, Jetpack (ViewBinding, RecyclerView, AppCompat)
- Material Design 3 (Material Components)
- Gradle 8.7, Android Gradle Plugin 8.5.2
- GitHub Actions

## Структура проекта

```
├── .github/workflows/android.yml   # CI: сборка APK и релизы
├── app/src/main/java/...           # Kotlin-исходники
│   ├── MainActivity.kt             # список, поиск, удаление
│   ├── NoteEditActivity.kt         # создание/редактирование
│   ├── NotesAdapter.kt             # RecyclerView-адаптер
│   └── Note.kt                     # модель и хранилище
└── app/src/main/res/               # layout, темы, иконки, строки
```
