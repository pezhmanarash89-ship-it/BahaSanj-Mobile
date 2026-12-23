package com.example.ui.localization

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.model.AssetCategory
import com.example.domain.analytics.MovingAverageWindow
import com.example.domain.analytics.TimeRangeFilter
import com.example.domain.analytics.TrendSignal
import com.example.ui.viewmodel.HistorySortOrder

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val layoutDirection: LayoutDirection
) {
    PERSIAN(
        code = "fa",
        nativeName = "فارسی",
        layoutDirection = LayoutDirection.Rtl
    ),
    ENGLISH(
        code = "en",
        nativeName = "English",
        layoutDirection = LayoutDirection.Ltr
    );

    companion object {
        fun fromCode(code: String?): AppLanguage? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

@Immutable
data class BrandStrings(
    val language: AppLanguage,
    val appName: String,
    val wordmarkFirst: String,
    val wordmarkSecond: String,
    val tagline: String,
    val defaultUserName: String,
    val exportSubjectCsv: String,
    val exportSubjectJson: String,
    val exportShareTitleCsv: String,
    val exportShareTitleJson: String,
    // Bottom Navigation
    val navDashboard: String,
    val navAnalytics: String,
    val navAddPrice: String,
    val navHistory: String,
    val navSettings: String,
    // Header & Content descriptions
    val cdNotifications: String,
    val cdProfile: String,
    val cdAddAsset: String,
    val cdEdit: String,
    val cdDelete: String,
    val cdMoreOptions: String,
    // Dashboard
    val ctaAddPrice: String,
    val sectionHistory: String,
    val actionViewAll: String,
    val statLatest: String,
    val statAverage: String,
    val statMin: String,
    val statMax: String,
    val vsPeriodStart: String,
    val noAssetSelected: String,
    val newAssetChip: String,
    val noRecordsYet: String,
    val chartEmptyTitle: String,
    val chartEmptySubtitle: String,
    val legendPrice: String,
    val movingAverageLabel: (String) -> String,
    val maOffChip: String,
    val chartPriceUnit: (String) -> String,
    // Analytics
    val analyticsTitle: String,
    val analyticsSubtitle: String,
    val techSummaryPrefix: String,
    val volatilityLabel: String,
    val maLabel: String,
    val observationsLabel: String,
    val minPriceDatePrefix: String,
    val maxPriceDatePrefix: String,
    val comparisonChartTitle: (String) -> String,
    val comparisonChartSubtitle: String,
    val comparisonEmptyHint: String,
    val rankingTitle: (String) -> String,
    val noAssetsInCategory: String,
    val averageShort: String,
    // History
    val historyTitle: String,
    val historyCountSuffix: String,
    val searchPlaceholder: String,
    val allCategoriesChip: String,
    val fromDate: String,
    val toDate: String,
    val clearFilters: String,
    val startDatePickerTitle: String,
    val endDatePickerTitle: String,
    val noFilteredRecords: String,
    val adjustFiltersHint: String,
    val deletedAssetLabel: String,
    val duplicateDateBadge: String,
    val confirmDeleteRecordTitle: String,
    val deleteButton: String,
    val cancelButton: String,
    // Settings & Profile
    val settingsTitle: String,
    val settingsSubtitle: String,
    val storageModeTitle: String,
    val storageModeDescription: String,
    val storageAssetsLabel: String,
    val storageRecordsLabel: String,
    val storagePendingLabel: String,
    val backupJsonButton: String,
    val exportCsvButton: String,
    val displaySectionTitle: String,
    val languageLabel: String,
    val languageSubtitle: String,
    val persianDigitsLabel: String,
    val persianDigitsSubtitle: String,
    val defaultMaTitle: String,
    val defaultRangeTitle: String,
    val manageAssetsTitle: String,
    val resetDemoTitle: String,
    val resetDemoSubtitle: String,
    val resetDemoConfirmBody: String,
    val resetButton: String,
    val aboutVersionTitle: String,
    val aboutDescription: String,
    val workspaceSubtitle: String,
    val profileSaveButton: String,
    val displayNameLabel: String,
    val notificationsTitle: String,
    val notificationsEmpty: String,
    val storageOfflineNote: (Int) -> String,
    val priceUpAlertTitle: (String) -> String,
    val priceDownAlertTitle: (String) -> String,
    val priceUpAlertBody: String,
    val priceDownAlertBody: String,
    val storageAlertTitle: String,
    // Add/Edit Price & Asset dialogs
    val addPriceTitle: String,
    val editPriceTitle: String,
    val selectAssetLabel: String,
    val numericValueLabel: String,
    val numericValuePlaceholder: String,
    val previewValuePrefix: String,
    val dateLabel: String,
    val todayChangeLabel: String,
    val changeDateLabel: String,
    val unitLabel: String,
    val sourceLabel: String,
    val noteLabel: String,
    val notePlaceholder: String,
    val saveChangesButton: String,
    val savePriceButton: String,
    val createFirstAssetPrompt: String,
    val createFirstAssetButton: String,
    val duplicateTitle: String,
    val updateExistingButton: String,
    val saveAsNewButton: String,
    val addAssetTitle: String,
    val editAssetTitle: String,
    val categoryLabel: String,
    val assetNameLabel: String,
    val assetNamePlaceholder: String,
    val defaultUnitLabel: String,
    val defaultSourceLabel: String,
    val descriptionLabel: String,
    val saveAssetChangesButton: String,
    val createAssetButton: String,
    val deleteAssetFullButton: String,
    val confirmDeleteAssetTitle: String,
    val deleteCompleteButton: String,
    val jalaliDatePickerTitle: String,
    val confirmDateButton: String,
    val presetToday: String,
    val presetYesterday: String,
    val presetLastWeek: String,
    val presetLastMonth: String,
    val dayLabel: String,
    val monthLabel: String,
    val yearLabel: String,
    val errSelectAsset: String,
    val errInvalidNumber: String,
    val errEmptyAssetName: String,
    val errDeleteAssetBody: (String) -> String,
    // Messages / Snackbars
    val msgRecordEdited: String,
    val msgRecordUpdatedDup: String,
    val msgRecordCreated: String,
    val msgRecordDeleted: String,
    val msgAssetEdited: (String) -> String,
    val msgAssetCreated: (String) -> String,
    val msgAssetDeleted: (String) -> String,
    val msgDisplayNameUpdated: String,
    val msgDemoRestored: String,
    val msgDemoRestoreError: String,
    val obsCountUnit: String,
    val defaultSourceManual: String,
    val unknownAssetLabel: String,
    val increaseLabel: String,
    val decreaseLabel: String,
    val errDbInit: String,
    val errDbRead: String
) {
    fun categoryDefaultUnit(category: AssetCategory): String = when (language) {
        AppLanguage.PERSIAN -> category.defaultUnit
        AppLanguage.ENGLISH -> when (category) {
            AssetCategory.REAL_ESTATE -> "Billion Toman"
            AssetCategory.CAR -> "Million Toman"
            AssetCategory.GOLD -> "Million Toman"
            AssetCategory.CURRENCY -> "Thousand Toman"
            AssetCategory.INDICATOR -> "Point"
            AssetCategory.OTHER -> "Million Toman"
        }
    }

    fun categoryUnitOptions(category: AssetCategory): List<String> = when (language) {
        AppLanguage.PERSIAN -> category.unitOptions
        AppLanguage.ENGLISH -> when (category) {
            AssetCategory.REAL_ESTATE -> listOf("Billion Toman", "Million Toman", "M Toman / m²", "USD")
            AssetCategory.CAR -> listOf("Million Toman", "Billion Toman", "USD")
            AssetCategory.GOLD -> listOf("Million Toman", "Toman / g", "USD / oz")
            AssetCategory.CURRENCY -> listOf("Thousand Toman", "Toman", "Rial", "USD")
            AssetCategory.INDICATOR -> listOf("Point", "Percent (%)", "Million Points", "Index")
            AssetCategory.OTHER -> listOf("Million Toman", "Billion Toman", "Toman", "USD", "Unit")
        }
    }

    fun categorySourceOptions(category: AssetCategory): List<String> = when (language) {
        AppLanguage.PERSIAN -> category.sourceOptions
        AppLanguage.ENGLISH -> when (category) {
            AssetCategory.REAL_ESTATE -> listOf("Broker", "Manual", "Listings", "Appraiser")
            AssetCategory.CAR -> listOf("Market", "Dealer", "Manual", "Reference Site")
            AssetCategory.GOLD -> listOf("Gold Union", "Market", "Manual", "Reference Site")
            AssetCategory.CURRENCY -> listOf("Market", "Exchange Center", "FX Office", "Manual")
            AssetCategory.INDICATOR -> listOf("Stock Exchange", "Central Bank", "Statistics Center", "Manual")
            AssetCategory.OTHER -> listOf("Manual", "Store", "Supplier", "Reference Site")
        }
    }
    fun categoryTitle(category: AssetCategory): String = when (language) {
        AppLanguage.PERSIAN -> category.titleFa
        AppLanguage.ENGLISH -> when (category) {
            AssetCategory.REAL_ESTATE -> "Real Estate"
            AssetCategory.CAR -> "Vehicles"
            AssetCategory.GOLD -> "Gold"
            AssetCategory.CURRENCY -> "Currency"
            AssetCategory.INDICATOR -> "Indicators"
            AssetCategory.OTHER -> "Other"
        }
    }

    fun timeRangeLabel(range: TimeRangeFilter): String = when (language) {
        AppLanguage.PERSIAN -> range.label
        AppLanguage.ENGLISH -> when (range) {
            TimeRangeFilter.ONE_MONTH -> "1M"
            TimeRangeFilter.THREE_MONTHS -> "3M"
            TimeRangeFilter.SIX_MONTHS -> "6M"
            TimeRangeFilter.ONE_YEAR -> "1Y"
            TimeRangeFilter.ALL -> "All"
        }
    }

    fun maWindowLabel(window: MovingAverageWindow): String = when (language) {
        AppLanguage.PERSIAN -> window.label
        AppLanguage.ENGLISH -> when (window) {
            MovingAverageWindow.OFF -> "Off"
            MovingAverageWindow.MA_7 -> "7-day"
            MovingAverageWindow.MA_30 -> "30-day"
            MovingAverageWindow.MA_90 -> "90-day"
        }
    }

    fun maWindowShortLabel(window: MovingAverageWindow): String = when (language) {
        AppLanguage.PERSIAN -> window.shortLabel
        AppLanguage.ENGLISH -> when (window) {
            MovingAverageWindow.OFF -> "Off"
            MovingAverageWindow.MA_7 -> "7D"
            MovingAverageWindow.MA_30 -> "30D"
            MovingAverageWindow.MA_90 -> "90D"
        }
    }

    fun trendLabel(signal: TrendSignal): String = when (language) {
        AppLanguage.PERSIAN -> signal.label
        AppLanguage.ENGLISH -> when (signal) {
            TrendSignal.BULLISH -> "Bullish"
            TrendSignal.BEARISH -> "Bearish"
            TrendSignal.SIDEWAYS -> "Sideways"
            TrendSignal.INSUFFICIENT -> "Limited Data"
        }
    }

    fun sortOrderLabel(order: HistorySortOrder): String = when (language) {
        AppLanguage.PERSIAN -> order.label
        AppLanguage.ENGLISH -> when (order) {
            HistorySortOrder.NEWEST -> "Newest"
            HistorySortOrder.OLDEST -> "Oldest"
            HistorySortOrder.HIGHEST -> "Highest"
            HistorySortOrder.LOWEST -> "Lowest"
        }
    }
}

val PersianStrings = BrandStrings(
    language = AppLanguage.PERSIAN,
    appName = "بهاسنج",
    wordmarkFirst = "بها",
    wordmarkSecond = "سنج",
    tagline = "ثبت کن، بسنج، تحلیل کن.",
    defaultUserName = "کاربر بهاسنج",
    exportSubjectCsv = "بهاسنج - خروجی گزارش",
    exportSubjectJson = "بهاسنج - پشتیبان",
    exportShareTitleCsv = "اشتراک‌گذاری گزارش CSV",
    exportShareTitleJson = "پشتیبان‌گیری JSON",
    navDashboard = "داشبورد",
    navAnalytics = "تحلیل",
    navAddPrice = "ثبت قیمت",
    navHistory = "تاریخچه",
    navSettings = "تنظیمات",
    cdNotifications = "اعلان‌ها",
    cdProfile = "پروفایل و وضعیت ذخیره‌سازی",
    cdAddAsset = "افزودن دارایی جدید",
    cdEdit = "ویرایش",
    cdDelete = "حذف",
    cdMoreOptions = "گزینه‌های بیشتر",
    ctaAddPrice = "ثبت قیمت جدید +",
    sectionHistory = "تاریخچه قیمت‌های گذشته",
    actionViewAll = "مشاهده همه",
    statLatest = "آخرین قیمت",
    statAverage = "میانگین",
    statMin = "کمترین قیمت",
    statMax = "بیشترین قیمت",
    vsPeriodStart = "نسبت به ابتدای دوره",
    noAssetSelected = "دارایی ثبت نشده",
    newAssetChip = "دارایی جدید",
    noRecordsYet = "هنوز رکورد قیمتی برای این دارایی ثبت نشده است.",
    chartEmptyTitle = "هنوز داده‌ای در این بازه زمانی ثبت نشده است",
    chartEmptySubtitle = "با دکمه «ثبت قیمت جدید» اولین مشاهده را اضافه کنید",
    legendPrice = "قیمت",
    movingAverageLabel = { "میانگین متحرک ($it)" },
    maOffChip = "MA خاموش",
    chartPriceUnit = { "قیمت ($it)" },
    analyticsTitle = "تحلیل پیشرفته و مقایسه",
    analyticsSubtitle = "مقایسه بازدهی دارایی‌ها، نوسان‌پذیری و سیگنال روند",
    techSummaryPrefix = "خلاصه تکنیکال دوره",
    volatilityLabel = "نوسان‌پذیری",
    maLabel = "میانگین متحرک",
    observationsLabel = "تعداد مشاهدات",
    minPriceDatePrefix = "کف قیمتی:",
    maxPriceDatePrefix = "سقف قیمتی:",
    comparisonChartTitle = { "مقایسه درصد بازدهی در دسته «$it»" },
    comparisonChartSubtitle = "همه دارایی‌ها نسبت به ابتدای بازه انتخابی نرمال‌سازی شده‌اند",
    comparisonEmptyHint = "برای مقایسه، حداقل ۲ مشاهده برای دارایی‌ها لازم است",
    rankingTitle = { "رتبه‌بندی دارایی‌های $it" },
    noAssetsInCategory = "هیچ دارایی‌ای در این دسته‌بندی ثبت نشده است.",
    averageShort = "میانگین",
    historyTitle = "تاریخچه کامل قیمت‌ها",
    historyCountSuffix = "رکورد نمایش داده شده",
    searchPlaceholder = "جستجو در نام دارایی، منبع، یادداشت یا تاریخ...",
    allCategoriesChip = "همه دسته‌ها",
    fromDate = "از تاریخ",
    toDate = "تا تاریخ",
    clearFilters = "پاک",
    startDatePickerTitle = "تاریخ شروع فیلتر",
    endDatePickerTitle = "تاریخ پایان فیلتر",
    noFilteredRecords = "رکوردی با این فیلتر یافت نشد",
    adjustFiltersHint = "فیلترها را تغییر دهید یا قیمت جدیدی ثبت کنید.",
    deletedAssetLabel = "دارایی حذف‌شده",
    duplicateDateBadge = "هم‌تاریخ",
    confirmDeleteRecordTitle = "حذف رکورد قیمت",
    deleteButton = "حذف",
    cancelButton = "انصراف",
    settingsTitle = "تنظیمات و مدیریت دارایی‌ها",
    settingsSubtitle = "زبان، نمایش، مدیریت دارایی‌ها و وضعیت ذخیره‌سازی",
    storageModeTitle = "ذخیره‌سازی محلی آفلاین (SQLite)",
    storageModeDescription = "اپلیکیشن به صورت کاملاً آفلاین با SQLite (Room) کار می‌کند و همگام‌سازی ابری غیرفعال است.",
    storageAssetsLabel = "دارایی‌ها",
    storageRecordsLabel = "مشاهدات",
    storagePendingLabel = "صف محلی",
    backupJsonButton = "بکاپ JSON",
    exportCsvButton = "گزارش CSV",
    displaySectionTitle = "تنظیمات نمایش و زبان",
    languageLabel = "زبان و جهت نمایش",
    languageSubtitle = "نمایش با نام بهاسنج و چیدمان راست‌به‌چپ",
    persianDigitsLabel = "نمایش اعداد به فارسی",
    persianDigitsSubtitle = "تبدیل ارقام در نمودارها، تاریخ‌ها و آمارها",
    defaultMaTitle = "پنجره پیش‌فرض میانگین متحرک",
    defaultRangeTitle = "بازه زمانی پیش‌فرض نمودار",
    manageAssetsTitle = "مدیریت دارایی‌ها",
    resetDemoTitle = "بازیابی داده‌های نمونه",
    resetDemoSubtitle = "جایگزینی تمام رکوردها با مجموعه نمایشی اولیه",
    resetDemoConfirmBody = "تمام دارایی‌ها و قیمت‌های فعلی حذف و با داده‌های نمونه جایگزین می‌شوند. ادامه می‌دهید؟",
    resetButton = "بازیابی",
    aboutVersionTitle = "بهاسنج نسخه ۱.۰",
    aboutDescription = "ثبت کن، بسنج، تحلیل کن.",
    workspaceSubtitle = "فضای کاری محلی آفلاین",
    profileSaveButton = "ذخیره نام نمایشی",
    displayNameLabel = "نام نمایشی",
    notificationsTitle = "اعلان‌ها و رویدادهای قیمت",
    notificationsEmpty = "اعلان جدیدی وجود ندارد.",
    storageOfflineNote = { "همه داده‌ها روی دستگاه ذخیره می‌شوند ($it تغییر در صف محلی)." },
    priceUpAlertTitle = { "افزایش قیمت $it" },
    priceDownAlertTitle = { "کاهش قیمت $it" },
    priceUpAlertBody = "آخرین مشاهده نسبت به ثبت قبلی رشد قابل توجهی داشت.",
    priceDownAlertBody = "آخرین مشاهده نسبت به ثبت قبلی کاهش داشته است.",
    storageAlertTitle = "وضعیت ذخیره‌سازی محلی",
    addPriceTitle = "ثبت قیمت جدید",
    editPriceTitle = "ویرایش رکورد قیمت",
    selectAssetLabel = "انتخاب دارایی",
    numericValueLabel = "مقدار عددی قیمت",
    numericValuePlaceholder = "مثال: ۱۴.۵",
    previewValuePrefix = "مقدار ثبت‌شده:",
    dateLabel = "تاریخ شمسی مشاهده",
    todayChangeLabel = "امروز • تغییر",
    changeDateLabel = "تغییر تاریخ",
    unitLabel = "واحد اندازه‌گیری",
    sourceLabel = "منبع داده",
    noteLabel = "یادداشت (اختیاری)",
    notePlaceholder = "توضیحات تکمیلی، شرایط بازار و ...",
    saveChangesButton = "ذخیره تغییرات",
    savePriceButton = "ثبت قیمت",
    createFirstAssetPrompt = "ابتدا باید حداقل یک دارایی ایجاد کنید.",
    createFirstAssetButton = "ایجاد اولین دارایی",
    duplicateTitle = "رکورد تکراری در این تاریخ",
    updateExistingButton = "به‌روزرسانی قبلی",
    saveAsNewButton = "ثبت مشاهده جدید",
    addAssetTitle = "افزودن دارایی جدید",
    editAssetTitle = "ویرایش دارایی",
    categoryLabel = "دسته‌بندی",
    assetNameLabel = "نام دارایی",
    assetNamePlaceholder = "مثال: آپارتمان غربی یا سکه نیم",
    defaultUnitLabel = "واحد پیش‌فرض",
    defaultSourceLabel = "منبع پیش‌فرض",
    descriptionLabel = "توضیحات (اختیاری)",
    saveAssetChangesButton = "ذخیره تغییرات دارایی",
    createAssetButton = "ایجاد دارایی",
    deleteAssetFullButton = "حذف این دارایی و تاریخچه آن",
    confirmDeleteAssetTitle = "حذف دارایی",
    deleteCompleteButton = "حذف کامل",
    jalaliDatePickerTitle = "انتخاب تاریخ شمسی",
    confirmDateButton = "تأیید تاریخ",
    presetToday = "امروز",
    presetYesterday = "دیروز",
    presetLastWeek = "هفته پیش",
    presetLastMonth = "ماه پیش",
    dayLabel = "روز",
    monthLabel = "ماه",
    yearLabel = "سال",
    errSelectAsset = "لطفاً یک دارایی انتخاب کنید.",
    errInvalidNumber = "لطفاً یک مقدار عددی معتبر بزرگ‌تر از صفر وارد کنید.",
    errEmptyAssetName = "لطفاً نام دارایی را وارد کنید.",
    errDeleteAssetBody = { "آیا مطمئن هستید که می‌خواهید «$it» و تمامی رکوردهای قیمت آن را حذف کنید؟" },
    msgRecordEdited = "رکورد قیمت با موفقیت ویرایش شد",
    msgRecordUpdatedDup = "رکورد قبلی این تاریخ به‌روزرسانی شد",
    msgRecordCreated = "قیمت جدید با موفقیت ثبت شد",
    msgRecordDeleted = "رکورد قیمت حذف شد",
    msgAssetEdited = { "دارایی «$it» ویرایش شد" },
    msgAssetCreated = { "دارایی جدید «$it» ایجاد شد" },
    msgAssetDeleted = { "دارایی «$it» و تاریخچه آن حذف شد" },
    msgDisplayNameUpdated = "نام نمایشی به‌روزرسانی شد",
    msgDemoRestored = "داده‌های نمونه بازیابی شدند",
    msgDemoRestoreError = "خطا در بازیابی داده‌ها",
    obsCountUnit = "مشاهده",
    defaultSourceManual = "ثبت دستی",
    unknownAssetLabel = "نامشخص",
    increaseLabel = "افزایش",
    decreaseLabel = "کاهش",
    errDbInit = "خطا در آماده‌سازی پایگاه‌داده محلی",
    errDbRead = "خطا در خواندن اطلاعات"
)

val EnglishStrings = BrandStrings(
    language = AppLanguage.ENGLISH,
    appName = "ValueTrack",
    wordmarkFirst = "Value",
    wordmarkSecond = "Track",
    tagline = "Track. Measure. Understand.",
    defaultUserName = "ValueTrack User",
    exportSubjectCsv = "ValueTrack Export",
    exportSubjectJson = "ValueTrack Backup",
    exportShareTitleCsv = "Share CSV Report",
    exportShareTitleJson = "Share JSON Backup",
    navDashboard = "Dashboard",
    navAnalytics = "Analytics",
    navAddPrice = "Add Price",
    navHistory = "History",
    navSettings = "Settings",
    cdNotifications = "Notifications",
    cdProfile = "Profile & storage status",
    cdAddAsset = "Add new asset",
    cdEdit = "Edit",
    cdDelete = "Delete",
    cdMoreOptions = "More options",
    ctaAddPrice = "Record New Price +",
    sectionHistory = "Historical Price Records",
    actionViewAll = "View All",
    statLatest = "Latest",
    statAverage = "Average",
    statMin = "Minimum",
    statMax = "Maximum",
    vsPeriodStart = "vs. period start",
    noAssetSelected = "No asset selected",
    newAssetChip = "New Asset",
    noRecordsYet = "No price observations recorded for this asset yet.",
    chartEmptyTitle = "No observations in this time range",
    chartEmptySubtitle = "Tap \"Record New Price\" to add your first entry",
    legendPrice = "Price",
    movingAverageLabel = { "Moving Avg ($it)" },
    maOffChip = "MA Off",
    chartPriceUnit = { "Price ($it)" },
    analyticsTitle = "Analytics & Comparison",
    analyticsSubtitle = "Compare asset performance, volatility, and trend signals",
    techSummaryPrefix = "Technical summary •",
    volatilityLabel = "Volatility",
    maLabel = "Moving Avg",
    observationsLabel = "Observations",
    minPriceDatePrefix = "Period Low:",
    maxPriceDatePrefix = "Period High:",
    comparisonChartTitle = { "Normalized Return — $it" },
    comparisonChartSubtitle = "All assets indexed to period start for fair comparison",
    comparisonEmptyHint = "At least 2 observations per asset are required to compare",
    rankingTitle = { "Asset Ranking • $it" },
    noAssetsInCategory = "No assets have been added to this category yet.",
    averageShort = "Avg",
    historyTitle = "Full Price History",
    historyCountSuffix = "records shown",
    searchPlaceholder = "Search asset name, source, note, or date...",
    allCategoriesChip = "All Categories",
    fromDate = "From Date",
    toDate = "To Date",
    clearFilters = "Clear",
    startDatePickerTitle = "Start Date Filter",
    endDatePickerTitle = "End Date Filter",
    noFilteredRecords = "No records match these filters",
    adjustFiltersHint = "Adjust your filters or add a new price observation.",
    deletedAssetLabel = "Deleted Asset",
    duplicateDateBadge = "Same Date",
    confirmDeleteRecordTitle = "Delete Price Record",
    deleteButton = "Delete",
    cancelButton = "Cancel",
    settingsTitle = "Settings & Asset Manager",
    settingsSubtitle = "Language, display preferences, assets, and storage status",
    storageModeTitle = "Offline-First Local Storage (SQLite)",
    storageModeDescription = "Data is stored securely on-device using SQLite (Room). Cloud sync is not enabled.",
    storageAssetsLabel = "Assets",
    storageRecordsLabel = "Records",
    storagePendingLabel = "Local Queue",
    backupJsonButton = "JSON Backup",
    exportCsvButton = "CSV Report",
    displaySectionTitle = "Language & Display",
    languageLabel = "Language & Direction",
    languageSubtitle = "Display as ValueTrack with left-to-right layout",
    persianDigitsLabel = "Use Persian Numerals",
    persianDigitsSubtitle = "Format numbers in charts, dates, and KPIs",
    defaultMaTitle = "Default Moving Average Window",
    defaultRangeTitle = "Default Chart Time Range",
    manageAssetsTitle = "Manage Assets",
    resetDemoTitle = "Restore Sample Data",
    resetDemoSubtitle = "Replace all records with the initial demo dataset",
    resetDemoConfirmBody = "All current assets and price records will be replaced with sample data. Continue?",
    resetButton = "Restore",
    aboutVersionTitle = "ValueTrack v1.0",
    aboutDescription = "Track. Measure. Understand.",
    workspaceSubtitle = "Local Offline Workspace",
    profileSaveButton = "Save Display Name",
    displayNameLabel = "Display Name",
    notificationsTitle = "Alerts & Activity",
    notificationsEmpty = "No new alerts right now.",
    storageOfflineNote = { "All records are stored locally on-device ($it pending items)." },
    priceUpAlertTitle = { "$it increased" },
    priceDownAlertTitle = { "$it decreased" },
    priceUpAlertBody = "The latest observation rose notably compared with the previous record.",
    priceDownAlertBody = "The latest observation dipped compared with the previous record.",
    storageAlertTitle = "Local Storage Status",
    addPriceTitle = "Record New Price",
    editPriceTitle = "Edit Price Record",
    selectAssetLabel = "Select Asset",
    numericValueLabel = "Price Value",
    numericValuePlaceholder = "e.g. 14.5",
    previewValuePrefix = "Formatted value:",
    dateLabel = "Observation Date (Solar Hijri)",
    todayChangeLabel = "Today • Change",
    changeDateLabel = "Change Date",
    unitLabel = "Unit",
    sourceLabel = "Data Source",
    noteLabel = "Notes (optional)",
    notePlaceholder = "Market context, details, reference link...",
    saveChangesButton = "Save Changes",
    savePriceButton = "Save Price",
    createFirstAssetPrompt = "Create at least one asset before recording prices.",
    createFirstAssetButton = "Create First Asset",
    duplicateTitle = "Duplicate Entry on This Date",
    updateExistingButton = "Update Existing",
    saveAsNewButton = "Save as New",
    addAssetTitle = "Add New Asset",
    editAssetTitle = "Edit Asset",
    categoryLabel = "Category",
    assetNameLabel = "Asset Name",
    assetNamePlaceholder = "e.g. North Apartment or Gold Coin",
    defaultUnitLabel = "Default Unit",
    defaultSourceLabel = "Default Source",
    descriptionLabel = "Description (optional)",
    saveAssetChangesButton = "Save Asset Changes",
    createAssetButton = "Create Asset",
    deleteAssetFullButton = "Delete Asset & History",
    confirmDeleteAssetTitle = "Delete Asset",
    deleteCompleteButton = "Delete All",
    jalaliDatePickerTitle = "Select Solar Hijri Date",
    confirmDateButton = "Confirm Date",
    presetToday = "Today",
    presetYesterday = "Yesterday",
    presetLastWeek = "1W Ago",
    presetLastMonth = "1M Ago",
    dayLabel = "Day",
    monthLabel = "Month",
    yearLabel = "Year",
    errSelectAsset = "Please select an asset.",
    errInvalidNumber = "Please enter a valid number greater than zero.",
    errEmptyAssetName = "Please enter an asset name.",
    errDeleteAssetBody = { "Are you sure you want to delete \"$it\" and all of its price history?" },
    msgRecordEdited = "Price record updated",
    msgRecordUpdatedDup = "Previous observation for this date updated",
    msgRecordCreated = "New price observation saved",
    msgRecordDeleted = "Price record deleted",
    msgAssetEdited = { "Updated \"$it\"" },
    msgAssetCreated = { "Created \"$it\"" },
    msgAssetDeleted = { "Deleted \"$it\" and its history" },
    msgDisplayNameUpdated = "Display name updated",
    msgDemoRestored = "Sample dataset restored",
    msgDemoRestoreError = "Failed to restore sample data",
    obsCountUnit = "entries",
    defaultSourceManual = "Manual",
    unknownAssetLabel = "Unknown",
    increaseLabel = "Increase",
    decreaseLabel = "Decrease",
    errDbInit = "Failed to initialize local database",
    errDbRead = "Failed to read local data"
)

fun stringsFor(language: AppLanguage): BrandStrings = when (language) {
    AppLanguage.PERSIAN -> PersianStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

val LocalAppStrings = staticCompositionLocalOf { PersianStrings }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PERSIAN }
