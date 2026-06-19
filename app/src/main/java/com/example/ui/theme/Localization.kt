package com.example.ui.theme

object Loc {
    fun t(key: String, lang: String): String {
        val trans = translations[key] ?: return key
        return if (lang == "ru") trans.second else trans.first
    }

    private val translations = mapOf(
        "welcome" to Pair("Welcome to HealthVault", "Добро пожаловать в HealthVault"),
        "appName" to Pair("HealthVault", "HealthVault"),
        
        // Navigation Tabs
        "tabDashboard" to Pair("Dashboard", "Сводка"),
        "tabIndicators" to Pair("Indicators", "Маркеры"),
        "tabScanner" to Pair("Scanner", "Сканер"),
        "tabHistory" to Pair("History", "История"),
        "tabProfile" to Pair("Profile", "Профиль"),
        
        // Dashboard
        "hello" to Pair("Annyeong,", "Привет,"),
        "todayVitals" to Pair("✨ Today's Vitals", "✨ Показатели сегодня"),
        "lastSync" to Pair("Last Sync", "Обновлено"),
        "perfectRange" to Pair("Perfectly within range", "Все показатели в норме"),
        "addEntry" to Pair("Add Entry", "Добавить"),
        "aiScanner" to Pair("AI Scanner", "ИИ Сканер"),
        "recentAnalysis" to Pair("Recent Analysis", "Недавние замеры"),
        "belowRange" to Pair("Below Reference", "Ниже нормы"),
        "aboveRange" to Pair("Above Reference", "Выше нормы"),
        "healthy" to Pair("Healthy", "Норма"),
        "noMeasurementsText" to Pair("Start by taking a photo of your medical test results, or add an entry manually.", "Начните со сканирования бланка результатов или добавьте замер вручную."),

        // Onboarding
        "skip" to Pair("Skip", "Пропустить"),
        "next" to Pair("Next", "Далее"),
        "getStarted" to Pair("Get Started", "Начать"),
        
        "slide1_title" to Pair("Track Your Health", "Забота о здоровье"),
        "slide1_desc" to Pair("Keep a close, secure eye on all your laboratory indicators and vital measurements in one beautiful, private digital vault.", "Храните свои лабораторные анализы и витальные показатели в эстетичном едином пространстве."),
        "slide2_title" to Pair("AI Scan & Recognition", "Умный ИИ-Сканер"),
        "slide2_desc" to Pair("Simply snap a picture of your lab tests. Gemini AI identifies indicators, values, and units automatically.", "Сфотографируйте бланк анализов. Наш ИИ моментально извлечет показатели и показатели нормы."),
        "slide3_title" to Pair("Trace Trends Over Time", "Анализируйте графики"),
        "slide3_desc" to Pair("Visualize your dynamic biomarkers history on soft minimalist Apple-style charts to see your progress.", "Отслеживайте динамику показателей во времени на лаконичных графиках в стиле Apple."),
        "slide4_title" to Pair("Offline-First Security", "Абсолютная приватность"),
        "slide4_desc" to Pair("Your physiological logs are kept strictly local. Take complete control in Light or Dark modes.", "Ваши медицинские данные хранятся только на устройстве. Полная конфиденциальность и поддержка темной темы."),

        // Registration form
        "regTitle" to Pair("Create Your Vault", "Создание Vault-профиля"),
        "regDesc" to Pair("Personalize your reference ranges by filling in the details below.", "Укажите ваши данные для калибровки нормальных медицинских диапазонов."),
        "firstName" to Pair("First Name", "Имя"),
        "lastName" to Pair("Last Name", "Фамилия"),
        "gender" to Pair("Gender", "Пол"),
        "genderMale" to Pair("Male", "Мужской"),
        "genderFemale" to Pair("Female", "Женский"),
        "genderOther" to Pair("Other", "Другой"),
        "age" to Pair("Age", "Возраст"),
        "bloodType" to Pair("Blood Type", "Группа крови"),
        "notSpecified" to Pair("Not specified", "Не указана"),
        "chronicDiseases" to Pair("Chronic Diseases (optional)", "Хронические заболевания (опционально)"),
        "save" to Pair("Save Profile", "Сохранить профиль"),
        "saving" to Pair("Saving...", "Сохранение..."),
        "allFieldsRequired" to Pair("Please fill out all fields", "Пожалуйста, заполните все поля"),

        // Indicators Library
        "searchIndicators" to Pair("Search indicators...", "Поиск показателей..."),
        "normalInterval" to Pair("Normal Range", "Нормативный диапазон"),
        "noHistoryForIndicator" to Pair("No logs found for this indicator. Tap \"Add Measurement\" below to insert one.", "По этому показателю нет записей. Нажмите «Добавить», чтобы замерить."),

        // Manual Entry
        "newMeasurement" to Pair("Record Measurement", "Записать показатель"),
        "selectIndicator" to Pair("Select Biomarker", "Выберите показатель"),
        "value" to Pair("Value", "Значение"),
        "date" to Pair("Date", "Дата"),
        "notes" to Pair("Notes (optional)", "Заметки (опционально)"),
        "cancel" to Pair("Cancel", "Отмена"),
        "add" to Pair("Add", "Добавить"),
        "successSaved" to Pair("Measurement saved!", "Показатель сохранен!"),
        "fieldsError" to Pair("Please enter a valid numeric value.", "Пожалуйста, введите корректное числовое значение."),

        // OCR Camera & review screen
        "ocrIntroTitle" to Pair("Review Extracted Results", "Распознанные данные"),
        "ocrIntroDesc" to Pair("Confirm if the identified biomarkers are correct. Checked items will be saved directly into history.", "Проверьте корректность извлеченных данных. Выбранные строки будут импортированы в историю."),
        "runScan" to Pair("Auto-Recognize with Gemini AI", "ИИ-распознавание Gemini"),
        "sampleScan" to Pair("Simulate Sample Analysis", "Тестовое сканирование"),
        "analyzing" to Pair("Analyzing Medical Test Board...", "ИИ анализирует снимок..."),
        "selectImage" to Pair("Upload Lab Image", "Загрузить из галереи"),
        "takePhoto" to Pair("Take Scanner Photo", "Сделать снимок"),
        "extractedSuccess" to Pair("Save Selected", "Импортировать выбранные"),
        "uncheckAll" to Pair("Uncheck All", "Снять выделение"),
        "scanPromptTip" to Pair("Take a clear photo of your medical result tables or upload an image from your device storage.", "Сделайте четкий снимок бланка анализов сверху или загрузите файл из галереи."),

        // Timeline
        "clearData" to Pair("Clear Data", "Очистить данные"),
        "exportCsv" to Pair("Export CSV", "Экспорт в CSV"),
        "exportPdf" to Pair("Export PDF Report", "Экспорт медицинского PDF"),
        "noHistYet" to Pair("Add some measurements to see your timeline", "История пуста. Добавьте замеры, чтобы увидеть таймлайн"),
        "confirmDeleteTitle" to Pair("Delete measurement?", "Удалить запись?"),
        "confirmDeleteDesc" to Pair("Are you sure you want to delete this measurement? This action is permanent.", "Вы действительно хотите удалить данный замер? Это действие необратимо."),
        "delete" to Pair("Delete", "Удалить"),

        // Profile Setting
        "editProfile" to Pair("Edit profile info", "Редактировать профиль"),
        "appSettings" to Pair("App Settings", "Настройки приложения"),
        "language" to Pair("Interface Language", "Язык интерфейса"),
        "theme" to Pair("Visual Theme", "Цветовая тема"),
        "themeSystem" to Pair("System Default", "Системная"),
        "themeLight" to Pair("Light Theme", "Светлая тема"),
        "themeDark" to Pair("Dark Theme", "Темная тема"),
        "notifications" to Pair("Enable Reminders / Push", "Напоминания и уведомления"),
        "biometrics" to Pair("Use Biometric Unlock", "Идентификация по Face ID"),
        "dataManagement" to Pair("Data Management", "Управление данными"),
        "dangerZone" to Pair("Danger Zone", "Опасная зона"),
        "about" to Pair("About", "О приложении"),
        "aboutDesc" to Pair(
            "HealthVault v1.0.10. Securely log physiological markers, blood analysis results, and track essential health trends. Your indicators are stored entirely on your device for absolute privacy and peace of mind.",
            "HealthVault v1.0.10. Умный и приватный журнал здоровья. Вносите результаты анализов, сканируйте бланки исследований и отслеживайте динамику показателей в одном месте. Все данные хранятся конфиденциально только на вашем телефоне."
        ),
        "developerContact" to Pair("Developer Support Office", "Поддержка разработчика"),
        "developerEmail" to Pair("kvladlena18@gmail.com", "kvladlena18@gmail.com"),
        "privacyNotice" to Pair("🔒 Offline & 100% Secure", "🔒 Автономно и на 100% конфиденциально"),
        
        // Dashboard labels
        "dailySummary" to Pair("DAILY SUMMARY", "ЕЖЕДНЕВНАЯ СВОДКА"),
        "sampleRestingRate" to Pair("Sample resting rate", "Уровень в покое (пример)"),
        "glucoseTitle" to Pair("GLUCOSE", "ГЛЮКОЗА"),
        "oxygenTitle" to Pair("OXYGEN (SpO2)", "КИСЛОРОД (SpO2)"),

        "sureToLogout" to Pair("Are you sure you want to reset?", "Сбросить все настройки?"),
        
        // Favorite and View Mode indicators
        "favorites_title" to Pair("FAVORITE BIOMARKERS", "ИЗБРАННЫЕ ПОКАЗАТЕЛИ"),
        "quick_add" to Pair("Quick record", "Быстрый ввод"),
        "view_mode_graph" to Pair("GRAPH", "ГРАФИК"),
        "view_mode_diary" to Pair("DIARY", "ДНЕВНИК"),
        "no_favorites_yet" to Pair("Star indicators to pin them here for rapid entry.", "Отметьте маркеры звёздочкой в списке для быстрого ввода.")
    )
}
