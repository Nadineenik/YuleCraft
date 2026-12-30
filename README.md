# YuleCraft (`com.nadinee.yulecraft`) — Android (Kotlin + Jetpack Compose)

![YuleCraft — Christmas Greeting Card Generator](docs/screenshots/banner.png)

Нативное Android-приложение генератора рождественских и новогодних открыток. Позволяет выбрать готовую праздничную иллюстрацию или собрать открытку с нуля, настроить текст и оформление, сохранить карточку в локальную коллекцию **My Cards**, экспортировать **1080×1440 (3:4) PNG** в галерею и отправить через системный Sharesheet.

---

## Содержание
1. [Скриншоты](#скриншоты)
2. [Окружение и версии зависимостей](#окружение-и-версии-зависимостей)
3. [Быстрый старт](#быстрый-старт)
4. [Структура проекта](#структура-проекта)
5. [Архитектура и хранение данных](#архитектура-и-хранение-данных)
6. [Экраны и навигация](#экраны-и-навигация)
7. [Blank Card Studio (открытка с нуля)](#blank-card-studio-открытка-с-нуля)
8. [Рендер 1:1, экспорт PNG и шаринг](#рендер-11-экспорт-png-и-шаринг)
9. [Адаптивная иконка и шрифты](#адаптивная-иконка-и-шрифты)
10. [UI-тестирование (Appium)](#ui-тестирование-appium)
11. [Частые проблемы и решения](#частые-проблемы-и-решения)

---

## Скриншоты

| Home | Templates | Card Editor |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-home.png" alt="Home Screen" width="240" /> | <img src="docs/screenshots/02-templates.png" alt="Template Gallery" width="240" /> | <img src="docs/screenshots/03-editor-template.png" alt="Card Editor" width="240" /> |

| Blank Card Studio (Draw) | Card Preview | My Cards |
| :---: | :---: | :---: |
| <img src="docs/screenshots/04-editor-blank-draw.png" alt="Blank Card Studio Draw Mode" width="240" /> | <img src="docs/screenshots/05-preview.png" alt="Card Preview" width="240" /> | <img src="docs/screenshots/06-my-cards.png" alt="My Cards" width="240" /> |

---

## Окружение и версии зависимостей

Проект настроен под **Android Studio Narwhal 3 Feature Drop | 2025.1.3** (Kotlin K2 mode, runtime JDK 21).

### Основные параметры (`app/build.gradle.kts`)
| Параметр | Значение |
| --- | --- |
| `namespace` / `applicationId` | `com.nadinee.yulecraft` |
| Главная `Activity` | `.MainActivity` (`com.nadinee.yulecraft.MainActivity`) |
| `compileSdk` / `targetSdk` | `36` |
| `minSdk` | `24` (Android 7.0+) |
| Java / Kotlin `jvmTarget` | `17` |
| `versionCode` / `versionName` | `1` / `1.0` |

### Библиотеки и плагины (`gradle/libs.versions.toml`)
| Зависимость | Версия | Назначение |
| --- | --- | --- |
| Android Gradle Plugin (`agp`) | `8.13.2` | Сборка Android-проекта |
| Kotlin (`kotlin-android`, `kotlin-compose`, `kotlin-serialization`) | `2.0.21` | Язык, Compose-компилятор и сериализация моделей |
| `androidx.compose:compose-bom` | `2024.09.00` | Единые версии Compose UI, Material 3, Icons |
| `androidx.core:core-ktx` | `1.16.0` | Расширения Android SDK (совместимо с `compileSdk = 36`) |
| `androidx.activity:activity-compose` | `1.10.1` | Интеграция Compose и `PickVisualMedia` |
| `androidx.lifecycle:*` (`runtime-ktx`, `runtime-compose`, `viewmodel-compose`) | `2.8.7` | ViewModel и `collectAsStateWithLifecycle` |
| `androidx.navigation:navigation-compose` | `2.8.9` | Навигация между 5 экранами |
| `androidx.datastore:datastore-preferences` | `1.1.7` | Локальное хранение черновика и сохранённых открыток |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | `1.7.3` | JSON-сериализация `CardDraft`, `SavedCard`, `DrawStroke` |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | `1.9.0` | Асинхронная работа с DataStore, файлами и Bitmap |

---

## Быстрый старт

1. Скопируйте папку `android/` в удобную директорию (например, `C:\AndroidProjects\YuleCraft`).
2. Откройте её в **Android Studio** через **File → Open…**.
3. Дождитесь завершения **Gradle Sync**.
4. Выберите эмулятор или устройство (API 24–36) и нажмите **Run**.

Если переносите код в свой уже созданный проект, убедитесь, что в корневом `build.gradle.kts` объявлены все 4 плагина (`android.application`, `kotlin.android`, `kotlin.compose`, `kotlin.serialization` с `apply false`), а в `app/build.gradle.kts` они подключены без `apply false`.

---

## Структура проекта

```text
android/
├── build.gradle.kts                  # Корневые плагины (включая kotlin-serialization)
├── settings.gradle.kts               # rootProject.name = "YuleCraft", include(":app")
├── screenshots/                      # Баннер и скриншоты всех экранов для README
│   ├── banner.png
│   ├── 01-home.png
│   ├── 02-templates.png
│   ├── 03-editor-template.png
│   ├── 04-editor-blank-draw.png
│   ├── 05-preview.png
│   └── 06-my-cards.png
├── gradle.properties                 # Параметры JVM/Gradle (-Xmx2048m)
├── gradle/
│   └── libs.versions.toml            # Version Catalog с зафиксированными версиями
└── app/
    ├── build.gradle.kts              # Конфигурация модуля :app и зависимости
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml       # Иконки, MainActivity, FileProvider, права API ≤ 28
        ├── java/com/nadinee/yulecraft/
        │   ├── MainActivity.kt       # Точка входа, edge-to-edge, YuleCraftTheme
        │   ├── data/
        │   │   ├── model/
        │   │   │   ├── CardModels.kt # Enum-ы, CardDraft, SavedCard, DrawPoint, DrawStroke
        │   │   │   └── Templates.kt  # 6 шаблонов + BLANK, палитры, пресеты, seed-карточки
        │   │   └── storage/
        │   │       └── CardRepository.kt # Preferences DataStore + JSON (kotlinx.serialization)
        │   └── ui/
        │       ├── components/
        │       │   ├── AppChrome.kt      # YuleCraftTopBar, YuleCraftBottomBar, YuleCraftRoute
        │       │   └── CardCanvas.kt     # Живой предпросмотр открытки + ввод пальцем (DRAW)
        │       ├── export/
        │       │   └── CardExportRenderer.kt # Рендер 1080×1440 PNG, MediaStore и Sharesheet
        │       ├── navigation/
        │       │   └── YuleCraftNavHost.kt   # Граф навигации Navigation Compose
        │       ├── screens/
        │       │   ├── HomeScreen.kt
        │       │   ├── TemplateGalleryScreen.kt
        │       │   ├── CardEditorScreen.kt
        │       │   ├── CardPreviewScreen.kt
        │       │   └── MyCardsScreen.kt
        │       ├── theme/
        │       │   ├── Color.kt      # Forest Green, Warm Cream, Soft Gold, Burgundy и др.
        │       │   ├── Theme.kt      # Material 3 цветовая схема
        │       │   └── Type.kt       # Типографика (Serif / SansSerif / Monospace)
        │       └── viewmodel/
        │           └── YuleCraftViewModel.kt # Состояние UI, редактирование, фото, экспорт
        └── res/
            ├── drawable/
            │   ├── ic_launcher_background.xml
            │   ├── ic_launcher_foreground.xml
            │   ├── ic_launcher_monochrome.xml
            │   ├── tpl_classic_christmas.jpg
            │   ├── tpl_cozy_christmas.jpg
            │   ├── tpl_cute_christmas.jpg
            │   ├── tpl_golden_christmas.jpg
            │   ├── tpl_minimal_christmas.jpg
            │   └── tpl_winter_wonderland.jpg
            ├── mipmap-anydpi-v26/
            │   ├── ic_launcher.xml
            │   └── ic_launcher_round.xml
            ├── values/
            │   ├── colors.xml
            │   ├── strings.xml
            │   └── themes.xml
            └── xml/
                └── file_paths.xml    # cache-path "shared_cards/" для FileProvider
```

---

## Архитектура и хранение данных

Приложение построено по однонаправленной схеме **UI (Compose) → `YuleCraftViewModel` (`StateFlow<YuleCraftUiState>`) → `CardRepository` (`Preferences DataStore`)**:

- **Хранилище:** `yulecraft_prefs` (Preferences DataStore), два ключа:
    - `current_draft_json` — активный черновик (`CardDraft`).
    - `saved_cards_json` — список сохранённых открыток (`List<SavedCard>`).
- **Стартовые данные:** при первом запуске отображаются 3 предзаполненные открытки (`Templates.initialSavedCards`).
- **Важно про сохранение:**
    - Изменения в **Card Editor** автоматически пишутся **только в текущий черновик**.
    - Выбор нового шаблона на `Home` или `Templates` заменяет активный черновик новым (`createDraftFor(templateId)`).
    - Чтобы открытка попала в **My Cards**, нужно перейти на **Preview Card** и нажать **Save Card** — кнопка одновременно создаёт/обновляет запись в `My Cards` и экспортирует PNG в галерею.
- **Пользовательские фото:** при выборе картинки через `PickVisualMedia` файл копируется в `filesDir/custom_images/card_photo_<timestamp>.jpg`, чтобы путь оставался рабочим после перезапуска приложения и при экспорте PNG.
- **Обратная совместимость JSON:** `Json { ignoreUnknownKeys = true; encodeDefaults = true }`, у всех полей **Blank Card Studio** в `CardDraft` заданы значения по умолчанию. *(Если при чтении старого JSON произойдёт ошибка десериализации, репозиторий вернёт `initialSavedCards` / дефолтный черновик.)*

---

## Экраны и навигация

Маршруты описаны в `YuleCraftRoute` (`ui/components/AppChrome.kt`):

1. **`HOME` (`home`) — `HomeScreen`**
    - Шапка `YuleCraftTopBar` с переходом в `My Cards` (бейдж `"$savedCount Saved"` с иконкой сердечка).
    - Кнопки **Create a Card** (переход к галерее шаблонов) и **Start Blank** (сразу открывает редактор в режиме пустой открытки).
    - Избранные шаблоны (*Classic Christmas*, *Cozy Christmas*) и блок **Ready-Made Inspiration** с готовыми текстами (**Customize this card**).
2. **`TEMPLATES` (`templates`) — `TemplateGalleryScreen`**
    - Фильтры стилей: **All (6)**, **Classic**, **Cozy**, **Minimal**.
    - Сетка 2×N из 6 шаблонов и отдельная строка **Blank Warm Cream Card**.
3. **`EDITOR` (`editor`) — `CardEditorScreen`**
    - Живой предпросмотр открытки сверху (в режиме `Blank + Draw` можно рисовать прямо по нему).
    - Блок **Blank Card Studio** (только для `TemplateId.BLANK`).
    - Быстрые чипы поздравлений (`Merry Christmas!`, `Happy Holidays!`, `С Новым годом!` и др.), поля **Main greeting**, **Subtitle**, **Recipient**, **Sender sign-off** с пресетами.
    - Оформление: позиция (**Top / Center / Bottom**), 5 цветов текста, 3 шрифта (**Classic / Italic / Modern**), размер (**S / M / L**), выравнивание и переключатель **Golden snowflakes & frame**.
4. **`PREVIEW` (`preview`) — `CardPreviewScreen`**
    - Полноразмерный предпросмотр `CardCanvas` с переключателем **Safe Guides** / **Hide Guides**.
    - Полоса характеристик `1080 × 1440 px · 3:4 PNG`.
    - Кнопки **Save Card**, **Share** и **Edit Card**. После сохранения отображается статус-баннер: `"Exported 1080×1440 PNG & saved to My Cards"`.
5. **`MY_CARDS` (`my_cards`) — `MyCardsScreen`**
    - Список сохранённых открыток (с миниатюрой шаблона, фоном/фото пустой открытки или меткой `Hand Drawn`), кнопки **Edit**, **Share**, удаление и переключатель **Empty View** для просмотра пустого состояния.

---

## Blank Card Studio (открытка с нуля)

При выборе **Start Blank** (`TemplateId.BLANK`) в редакторе появляется секция **Blank Card Studio**:

- **6 цветов фона (`BlankBgColor`):**
    - светлые: *Warm Cream* (`#FFF8EC`), *Blush Cream* (`#F8E5DF`), *Champagne Gold* (`#EAD7AA`);
    - тёмные: *Forest Green* (`#173F35`), *Burgundy* (`#99443A`), *Midnight Blue* (`#18324B`).
    - При смене фона цвет текста и плашек автоматически адаптируется для читаемости (`Templates.resolveBandTheme`).
- **3 режима центра открытки (`BlankCenterMode`):**
    - **Caption** — короткая надпись по центру с золотыми линиями сверху и снизу (есть быстрые пресеты и ручной ввод).
    - **Photo** — системный пикер `ActivityResultContracts.PickVisualMedia(ImageOnly)` без запроса лишних разрешений на чтение галереи, скруглённая рамка с золотой обводкой, кнопки замены и удаления фото.
    - **Draw** — свободное рисование пальцем поверх `CardCanvas` (`detectDragGestures` с `change.consume()`), выбор цвета и толщины кисти (`0.008f`, `0.015f`, `0.026f`), **Undo** и **Clear Drawing**.

### Нормализация координат рисунка
Каждый штрих (`DrawStroke`) хранит:
- `points: List<DrawPoint>` в диапазоне `0..1` относительно ширины и высоты открытки;
- `widthRatio` относительно ширины открытки.

Благодаря этому рисунок одинаково масштабируется в редакторе, на экране превью и в итоговом PNG `1080×1440`.

---

## Рендер 1:1, экспорт PNG и шаринг

`CardCanvas` (Compose) и `CardExportRenderer` (Android `Canvas` + `StaticLayout.Builder`) используют общие коэффициенты вёрстки:
- `HORIZONTAL_PAD_RATIO = 0.078f`
- `BAND_PAD_Y_RATIO = 0.054f`
- `BAND_GAP_RATIO = 0.017f`
- `SENDER_PAD_Y_RATIO = 0.041f`
- `FRAME_INSET_RATIO = 0.041f`
- `FRAME_CORNER_RATIO = 0.026f`
- `SNOWFLAKE_OFFSET_RATIO = 0.094f`
- `SNOWFLAKE_RADIUS_RATIO = 0.024f`

### Куда сохраняются файлы
- **Экспорт в галерею (`Save Card`):** `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` → папка `Pictures/YuleCraft/` (`IS_PENDING` на Android 10+). Имя файла: `yulecraft-<slug>-<timestamp>.png`.
- **Отправка (`Share`):** временный файл записывается в `cacheDir/shared_cards/`, URI выдаётся через `FileProvider` (`${applicationId}.fileprovider`, конфиг в `res/xml/file_paths.xml`) с флагом `FLAG_GRANT_READ_URI_PERMISSION`.

---

## Адаптивная иконка и шрифты

### Адаптивная иконка
В проекте заменена стандартная иконка Android Studio на фирменную адаптивную иконку:
- `res/drawable/ic_launcher_background.xml` — радиальный хвойный градиент (`#1E5144` → `#173F35` → `#0F2B24`) с тонким золотым кольцом.
- `res/drawable/ic_launcher_foreground.xml` — кремовая ёлочка (`#FFF8EC`) с золотой звездой и стволом (`#D8B978`), бордовыми/золотыми шарами и снежинками внутри safe zone.
- `res/drawable/ic_launcher_monochrome.xml` — одноцветный силуэт для тематических иконок Android 13+.
- `res/mipmap-anydpi-v26/ic_launcher.xml` и `ic_launcher_round.xml` ссылаются на все три слоя.
- В `AndroidManifest.xml` заданы `android:icon="@mipmap/ic_launcher"` и `android:roundIcon="@mipmap/ic_launcher_round"`.

### Кастомные шрифты (опционально)
По умолчанию в `ui/theme/Type.kt` используются встроенные `FontFamily.Serif` / `SansSerif` / `Monospace`, чтобы проект собирался без дополнительных ресурсов. Чтобы подключить `EB Garamond` и `Varela Round`:
1. Положите `.ttf` файлы в `app/src/main/res/font/`.
2. Замените значения `DisplayFontFamily` и `BodyFontFamily` в `ui/theme/Type.kt`.

---

## UI-тестирование (Appium)

### Capabilities
- `appPackage`: `com.nadinee.yulecraft`
- `appActivity`: `.MainActivity`
- Для **Appium 2.19.0** используйте совместимую версию драйвера:
  ```powershell
  appium driver install uiautomator2@4.2.8
  appium driver list
  ```

### Ориентиры для локаторов
Язык интерфейса — **английский** (кириллица есть только в части пресетов приветствий). `testTag` в Compose пока не заданы — используйте поиск по тексту и `contentDescription`:

- **`contentDescription`:**
    - нижняя навигация: `"Home"`, `"Templates"`, `"My Cards"`;
    - возврат: `"Back to templates"`, `"Back to editor"`;
    - шаблоны: `"Classic Christmas"`, `"Winter Wonderland"`, `"Golden Christmas"`, `"Cozy Christmas"`, `"Cute Christmas"`, `"Minimal Christmas"`;
    - выравнивание: `"LEFT"`, `"CENTER"`, `"RIGHT"`;
    - удаление фото: `"Remove photo"`;
    - превью фото: `"Custom card photo"`, `"Custom photo thumbnail"`;
    - удаление открытки в `My Cards`: `"Delete card For <Имя>"` (например, `"Delete card For Emma & Liam"`).
- **Ключевые тексты кнопок:** `"Create a Card"`, `"Start Blank"`, `"See all 6"`, `"Preview Card"`, `"Save Card"`, `"Share"`, `"Edit Card"`, `"Safe Guides"`, `"Hide Guides"`, `"Empty View"`, `"New Card"`.
- **Баннер успешного сохранения:** `"Exported 1080×1440 PNG & saved to My Cards"`.

### Примеры сценариев
1. **E2E создание и сохранение:** `Home` → `"Create a Card"` → `"Classic Christmas"` → чип `"С Новым годом!"` (или ввод в поле `"Main greeting"`) → `"Preview Card"` → `"Save Card"` → проверка баннера → переход в `"My Cards"`.
2. **Фильтрация шаблонов:** `Home` → `"Templates"` → фильтр `"Cozy"` → видны `"Cozy Christmas"` и `"Cute Christmas"`, а `"Classic Christmas"` скрыт.
3. **Blank Card Studio:** `Home` → `"Start Blank"` → виден блок `"Blank Card Studio"` → переключение `"Caption"` / `"Draw"` → `"Preview Card"` → `"Safe Guides"` сменяется на `"Hide Guides"`.

---

## Частые проблемы и решения

- **Ошибка AAR metadata (`requires compileSdk 37` / `AGP 9.1.0+`):** убедитесь, что версии `coreKtx = "1.16.0"`, `activityCompose = "1.10.1"`, `lifecycle = "2.8.7"` в `gradle/libs.versions.toml` не обновились до релизов под API 37.
- **`Unresolved reference 'serialization'`:** проверьте, что плагин `kotlin-serialization` добавлен и в корневой `build.gradle.kts` (`apply false`), и в `app/build.gradle.kts`, а зависимость `libs.kotlinx.serialization.json` присутствует в `dependencies`.
- **На эмуляторе осталась старая иконка:** проверьте `AndroidManifest.xml` (`@mipmap/ic_launcher` и `@mipmap/ic_launcher_round`), затем выполните **Build → Clean Project → Rebuild Project** и переустановите приложение.
- **API 24–28 (Android 7.0–9.0) и сохранение PNG в галерею:** в манифесте объявлен `WRITE_EXTERNAL_STORAGE` с `maxSdkVersion="28"`, но runtime-запрос разрешения сейчас не показывается — на Android 7–9 карточка сохранится в `My Cards`, а экспорт в галерею может вернуть ошибку. На Android 10+ (`API 29+`) разрешение не требуется.
