# ASTRA CLIENT

Android-проект с интерфейсом ASTRA CLIENT в стиле Liquid Glass / Pulse Visual.

> **Важно:** текущая версия — UI-прототип. Переключатели KillAura, Fly, Speed, X-Ray и FullBright демонстрируют интерфейс и не внедряются в Minecraft и не выполняют игровые действия.

## Сборка APK
1. Открой проект в Android Studio.
2. Дождись Gradle Sync.
3. Выбери **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

Также настроен GitHub Actions: при push в `main` он собирает debug APK. Готовый APK будет доступен в разделе **Actions → последний успешный запуск → Artifacts**.

## Управление в приложении
- J — открыть/закрыть меню.
- Вкладки Combat, Movement, Render, Binds.
- Настройки и бинды сохраняются в интерфейсе приложения.
