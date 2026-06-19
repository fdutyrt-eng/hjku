package com.example.data.model

import com.example.ui.theme.HighlightRed
import com.example.ui.theme.LowBlue
import com.example.ui.theme.SafeGreen
import androidx.compose.ui.graphics.Color

enum class IndicatorCategory(val key: String, val ru: String, val en: String) {
    CBC("cbc", "Общий анализ крови (CBC)", "Complete Blood Count (CBC)"),
    BIOCHEMISTRY("biochemistry", "Биохимия", "Biochemistry"),
    HORMONES("hormones", "Гормоны", "Hormones"),
    INFLAMMATION("inflammation", "Воспаление", "Inflammation"),
    COAGULOGRAM("coagulogram", "Коагулограмма", "Coagulogram"),
    VITALS("vitals", "Витальные показатели", "Vitals"),
    OTHER("other", "Другое", "Other")
}

enum class IndicatorStatus(val key: String, val ru: String, val en: String, val color: Color) {
    LOW("low", "Низкий", "Low", LowBlue),
    NORMAL("normal", "Норма", "Normal", SafeGreen),
    HIGH("high", "Высокий", "High", HighlightRed)
}

data class Indicator(
    val id: String,
    val category: IndicatorCategory,
    val nameEn: String,
    val nameRu: String,
    val unit: String,
    val defaultMinF: Double?,
    val defaultMaxF: Double?,
    val defaultMinM: Double?,
    val defaultMaxM: Double?,
    val descriptionEn: String,
    val descriptionRu: String
) {
    fun getName(lang: String): String = if (lang == "ru") nameRu else nameEn
    fun getDescription(lang: String): String = if (lang == "ru") descriptionRu else descriptionEn

    fun getRange(gender: String): Pair<Double?, Double?> {
        return if (gender.lowercase() == "female") {
            Pair(defaultMinF, defaultMaxF)
        } else {
            Pair(defaultMinM, defaultMaxM)
        }
    }

    fun checkStatus(value: Double, gender: String): IndicatorStatus {
        val (min, max) = getRange(gender)
        return when {
            min != null && value < min -> IndicatorStatus.LOW
            max != null && value > max -> IndicatorStatus.HIGH
            else -> IndicatorStatus.NORMAL
        }
    }
}

object IndicatorCatalog {
    val indicators = listOf(
        // Complete Blood Count (CBC)
        Indicator(
            id = "HGB",
            category = IndicatorCategory.CBC,
            nameEn = "Hemoglobin (HGB)",
            nameRu = "Гемоглобин (HGB)",
            unit = "g/L",
            defaultMinF = 120.0,
            defaultMaxF = 160.0,
            defaultMinM = 130.0,
            defaultMaxM = 170.0,
            descriptionEn = "Iron-rich protein in red blood cells that carries oxygen.",
            descriptionRu = "Железосодержащий белок в эритроцитах, переносящий кислород."
        ),
        Indicator(
            id = "HCT",
            category = IndicatorCategory.CBC,
            nameEn = "Hematocrit (HCT)",
            nameRu = "Гематокрит (HCT)",
            unit = "%",
            defaultMinF = 36.0,
            defaultMaxF = 46.0,
            defaultMinM = 40.0,
            defaultMaxM = 50.0,
            descriptionEn = "The proportion of red blood cells to total blood volume.",
            descriptionRu = "Доля эритроцитов в общем объеме крови."
        ),
        Indicator(
            id = "RBC",
            category = IndicatorCategory.CBC,
            nameEn = "Erythrocytes (RBC)",
            nameRu = "Эритроциты (RBC)",
            unit = "x10^12/L",
            defaultMinF = 3.8,
            defaultMaxF = 5.1,
            defaultMinM = 4.3,
            defaultMaxM = 5.7,
            descriptionEn = "Red blood cells that carry oxygen throughout the body.",
            descriptionRu = "Красные кровяные тельца, переносящие кислород."
        ),
        Indicator(
            id = "WBC",
            category = IndicatorCategory.CBC,
            nameEn = "Leukocytes (WBC)",
            nameRu = "Лейкоциты (WBC)",
            unit = "x10^9/L",
            defaultMinF = 4.0,
            defaultMaxF = 9.0,
            defaultMinM = 4.0,
            defaultMaxM = 9.0,
            descriptionEn = "White blood cells, critical for immune defense against infections.",
            descriptionRu = "Белые кровяные тельца, ключевые элементы иммунной защиты."
        ),
        Indicator(
            id = "PLT",
            category = IndicatorCategory.CBC,
            nameEn = "Platelets (PLT)",
            nameRu = "Тромбоциты (PLT)",
            unit = "x10^9/L",
            defaultMinF = 150.0,
            defaultMaxF = 400.0,
            defaultMinM = 150.0,
            defaultMaxM = 400.0,
            descriptionEn = "Cell fragments that help the blood to clot and stop bleeding.",
            descriptionRu = "Клеточные пластинки, участвующие в свертывании крови."
        ),
        Indicator(
            id = "NEUT",
            category = IndicatorCategory.CBC,
            nameEn = "Neutrophils",
            nameRu = "Нейтрофилы",
            unit = "%",
            defaultMinF = 45.0,
            defaultMaxF = 70.0,
            defaultMinM = 45.0,
            defaultMaxM = 70.0,
            descriptionEn = "Most abundant white blood cell type, fighting bacterial infections.",
            descriptionRu = "Самый многочисленный тип лейкоцитов, борющийся с бактериями."
        ),
        Indicator(
            id = "LYM",
            category = IndicatorCategory.CBC,
            nameEn = "Lymphocytes",
            nameRu = "Лимфоциты",
            unit = "%",
            defaultMinF = 20.0,
            defaultMaxF = 40.0,
            defaultMinM = 20.0,
            defaultMaxM = 40.0,
            descriptionEn = "Immune cells that produce antibodies and kill infected cells.",
            descriptionRu = "Клетки иммунной системы, вырабатывающие антитела."
        ),
        Indicator(
            id = "MON",
            category = IndicatorCategory.CBC,
            nameEn = "Monocytes",
            nameRu = "Моноциты",
            unit = "%",
            defaultMinF = 2.0,
            defaultMaxF = 8.0,
            defaultMinM = 2.0,
            defaultMaxM = 8.0,
            descriptionEn = "Large immune cells scavenging pathogens and dead cellular tissue.",
            descriptionRu = "Крупные иммунные клетки, утилизирующие патогены."
        ),
        Indicator(
            id = "EOS",
            category = IndicatorCategory.CBC,
            nameEn = "Eosinophils",
            nameRu = "Эозинофилы",
            unit = "%",
            defaultMinF = 1.0,
            defaultMaxF = 5.0,
            defaultMinM = 1.0,
            defaultMaxM = 5.0,
            descriptionEn = "Cells involved in fighting parasites and allergic reactions.",
            descriptionRu = "Лейкоциты, участвующие в аллергических реакциях."
        ),
        Indicator(
            id = "BAS",
            category = IndicatorCategory.CBC,
            nameEn = "Basophils",
            nameRu = "Базофилы",
            unit = "%",
            defaultMinF = 0.0,
            defaultMaxF = 1.0,
            defaultMinM = 0.0,
            defaultMaxM = 1.0,
            descriptionEn = "Cells releasing histamine during inflammatory reactions.",
            descriptionRu = "Клетки, высвобождающие гистамин при воспалении."
        ),
        Indicator(
            id = "MCV",
            category = IndicatorCategory.CBC,
            nameEn = "Mean Corpuscular Volume (MCV)",
            nameRu = "Средний объем эритроцита (MCV)",
            unit = "fL",
            defaultMinF = 80.0,
            defaultMaxF = 100.0,
            defaultMinM = 80.0,
            defaultMaxM = 100.0,
            descriptionEn = "Average size of your red blood cells.",
            descriptionRu = "Средний размер эритроцитов."
        ),
        Indicator(
            id = "MCH",
            category = IndicatorCategory.CBC,
            nameEn = "Mean Corpuscular Hemoglobin (MCH)",
            nameRu = "Среднее содержание гемоглобина (MCH)",
            unit = "pg",
            defaultMinF = 27.0,
            defaultMaxF = 33.0,
            defaultMinM = 27.0,
            defaultMaxM = 33.0,
            descriptionEn = "Average amount of hemoglobin inside a single red blood cell.",
            descriptionRu = "Среднее количество гемоглобина в одном эритроците."
        ),
        Indicator(
            id = "MCHC",
            category = IndicatorCategory.CBC,
            nameEn = "Mean Cell Hemoglobin Concentration (MCHC)",
            nameRu = "Средняя концентрация гемоглобина (MCHC)",
            unit = "g/L",
            defaultMinF = 320.0,
            defaultMaxF = 360.0,
            defaultMinM = 320.0,
            defaultMaxM = 360.0,
            descriptionEn = "Average concentration of hemoglobin in red blood cells.",
            descriptionRu = "Средняя концентрация гемоглобина в объеме эритроцитов."
        ),

        // Biochemistry
        Indicator(
            id = "GLUCOSE",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Glucose",
            nameRu = "Глюкоза",
            unit = "mmol/L",
            defaultMinF = 3.9,
            defaultMaxF = 5.5,
            defaultMinM = 3.9,
            defaultMaxM = 5.5,
            descriptionEn = "Standard measure of blood sugar level.",
            descriptionRu = "Основной показатель уровня сахара в крови."
        ),
        Indicator(
            id = "HBA1C",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "HbA1c (Glycated HGB)",
            nameRu = "Гликированный гемоглобин (HbA1c)",
            unit = "%",
            defaultMinF = null,
            defaultMaxF = 5.7,
            defaultMinM = null,
            defaultMaxM = 5.7,
            descriptionEn = "Three-month average of blood sugar levels.",
            descriptionRu = "Среднее значение сахара в крови за последние 3 месяца."
        ),
        Indicator(
            id = "CHOLESTEROL",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Total Cholesterol",
            nameRu = "Общий холестерин",
            unit = "mmol/L",
            defaultMinF = null,
            defaultMaxF = 5.2,
            defaultMinM = null,
            defaultMaxM = 5.2,
            descriptionEn = "Total amount of cholesterol (fats) circulating in blood.",
            descriptionRu = "Суммарное количество жиров (холестерина) в крови."
        ),
        Indicator(
            id = "LDL",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "LDL Cholesterol",
            nameRu = "ЛПНП (LDL Cholesterol)",
            unit = "mmol/L",
            defaultMinF = null,
            defaultMaxF = 3.0,
            defaultMinM = null,
            defaultMaxM = 3.0,
            descriptionEn = "'Bad' cholesterol that can build up in arterial walls.",
            descriptionRu = "«Плохой» холестерин, оседающий на стенках сосудов."
        ),
        Indicator(
            id = "HDL",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "HDL Cholesterol",
            nameRu = "ЛПВП (HDL Cholesterol)",
            unit = "mmol/L",
            defaultMinF = 1.2,
            defaultMaxF = null,
            defaultMinM = 1.0,
            defaultMaxM = null,
            descriptionEn = "'Good' cholesterol that helps clear cholesterol from blood.",
            descriptionRu = "«Хороший» холестерин, очищающий сосуды."
        ),
        Indicator(
            id = "TRIGLYCERIDES",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Triglycerides",
            nameRu = "Триглицериды",
            unit = "mmol/L",
            defaultMinF = null,
            defaultMaxF = 1.7,
            defaultMinM = null,
            defaultMaxM = 1.7,
            descriptionEn = "Type of fat stored in cells, associated with metabolic health.",
            descriptionRu = "Тип жира в клетках, маркер метаболического здоровья."
        ),
        Indicator(
            id = "ALT",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Alanine Aminotransferase (ALT)",
            nameRu = "АЛТ (Alanine Aminotransferase)",
            unit = "U/L",
            defaultMinF = 7.0,
            defaultMaxF = 40.0,
            defaultMinM = 7.0,
            defaultMaxM = 40.0,
            descriptionEn = "Liver enzyme; elevated levels can indicate liver cell injury.",
            descriptionRu = "Печеночный фермент; повышение указывает на повреждение печени."
        ),
        Indicator(
            id = "AST",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Aspartate Aminotransferase (AST)",
            nameRu = "АСТ (Aspartate Aminotransferase)",
            unit = "U/L",
            defaultMinF = 10.0,
            defaultMaxF = 40.0,
            defaultMinM = 10.0,
            defaultMaxM = 40.0,
            descriptionEn = "Enzyme present in liver, heart, and muscle tissue.",
            descriptionRu = "Фермент печени, сердца и мышечных тканей."
        ),
        Indicator(
            id = "BILIRUBIN",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Total Bilirubin",
            nameRu = "Общий билирубин",
            unit = "umol/L",
            defaultMinF = 3.4,
            defaultMaxF = 20.5,
            defaultMinM = 3.4,
            defaultMaxM = 20.5,
            descriptionEn = "Yellow pigment formed during the breakdown of red cells.",
            descriptionRu = "Желтый пигмент, продукт распада эритроцитов."
        ),
        Indicator(
            id = "ALBUMIN",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Albumin",
            nameRu = "Альбумин",
            unit = "g/L",
            defaultMinF = 35.0,
            defaultMaxF = 50.0,
            defaultMinM = 35.0,
            defaultMaxM = 50.0,
            descriptionEn = "Major protein made by liver, preventing fluid leak from blood vessels.",
            descriptionRu = "Основной белок сыворотки крови, вырабатываемый печенью."
        ),
        Indicator(
            id = "PROTEIN",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Total Protein",
            nameRu = "Общий белок",
            unit = "g/L",
            defaultMinF = 64.0,
            defaultMaxF = 83.0,
            defaultMinM = 64.0,
            defaultMaxM = 83.0,
            descriptionEn = "Total concentration of albumin and globulin proteins in blood.",
            descriptionRu = "Суммарная концентрация всех белков в сыворотке."
        ),
        Indicator(
            id = "CREATININE",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Creatinine",
            nameRu = "Креатинин",
            unit = "umol/L",
            defaultMinF = 53.0,
            defaultMaxF = 97.0,
            defaultMinM = 62.0,
            defaultMaxM = 115.0,
            descriptionEn = "Waste product from muscle breakdown, cleared by kidneys.",
            descriptionRu = "Продукт мышечного обмена, выводимый почками."
        ),
        Indicator(
            id = "UREA",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Urea",
            nameRu = "Мочевина",
            unit = "mmol/L",
            defaultMinF = 2.5,
            defaultMaxF = 8.3,
            defaultMinM = 2.5,
            defaultMaxM = 8.3,
            descriptionEn = "Waste product from protein metabolism, marker of kidney function.",
            descriptionRu = "Продукт распада белка, важный маркер работы почек."
        ),
        Indicator(
            id = "URIC_SPEED",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Uric Acid",
            nameRu = "Мочевая кислота",
            unit = "umol/L",
            defaultMinF = 140.0,
            defaultMaxF = 360.0,
            defaultMinM = 200.0,
            defaultMaxM = 420.0,
            descriptionEn = "Chemical created when the body breaks down purines; can cause gout.",
            descriptionRu = "Маркер пуринового обмена, повышение вызывает подагру."
        ),
        Indicator(
            id = "VIT_D",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Vitamin D",
            nameRu = "Витамин D",
            unit = "ng/mL",
            defaultMinF = 30.0,
            defaultMaxF = 100.0,
            defaultMinM = 30.0,
            defaultMaxM = 100.0,
            descriptionEn = "Essential nutrient for bone density, metabolism and immune health.",
            descriptionRu = "Важнейший витамин для иммунитета и прочности костей."
        ),
        Indicator(
            id = "VIT_B12",
            category = IndicatorCategory.BIOCHEMISTRY,
            nameEn = "Vitamin B12",
            nameRu = "Витамин B12",
            unit = "pg/mL",
            defaultMinF = 200.0,
            defaultMaxF = 900.0,
            defaultMinM = 200.0,
            defaultMaxM = 900.0,
            descriptionEn = "Vitamin vital for nerve tissue health and RBC production.",
            descriptionRu = "Активный кофермент, важный для кроветворения и нервной системы."
        ),

        // Hormones
        Indicator(
            id = "TSH",
            category = IndicatorCategory.HORMONES,
            nameEn = "Thyroid Stimulating Hormone (TSH)",
            nameRu = "ТТГ (TSH)",
            unit = "mIU/L",
            defaultMinF = 0.4,
            defaultMaxF = 4.0,
            defaultMinM = 0.4,
            defaultMaxM = 4.0,
            descriptionEn = "Pituitary hormone that stimulates the thyroid gland.",
            descriptionRu = "Гормон гипофиза, регулирующий функцию щитовидной железы."
        ),
        Indicator(
            id = "FREE3",
            category = IndicatorCategory.HORMONES,
            nameEn = "Free T3",
            nameRu = "Свободный Т3",
            unit = "pmol/L",
            defaultMinF = 2.3,
            defaultMaxF = 6.3,
            defaultMinM = 2.3,
            defaultMaxM = 6.3,
            descriptionEn = "Active dynamic thyroid hormone regulating body metabolism.",
            descriptionRu = "Активный гормон щитовидной железы, ускоряющий метаболизм."
        ),
        Indicator(
            id = "FREE4",
            category = IndicatorCategory.HORMONES,
            nameEn = "Free T4",
            nameRu = "Свободный Т4",
            unit = "pmol/L",
            defaultMinF = 10.3,
            defaultMaxF = 24.5,
            defaultMinM = 10.3,
            defaultMaxM = 24.5,
            descriptionEn = "Precursor hormone converted into T3 in tissue cells.",
            descriptionRu = "Основной циркулирующий тиреоидный гормон."
        ),
        Indicator(
            id = "CORTISOL",
            category = IndicatorCategory.HORMONES,
            nameEn = "Cortisol",
            nameRu = "Кортизол",
            unit = "nmol/L",
            defaultMinF = 138.0,
            defaultMaxF = 690.0,
            defaultMinM = 138.0,
            defaultMaxM = 690.0,
            descriptionEn = "Primary stress hormone, measured early in the morning.",
            descriptionRu = "Ключевой гормон стресса, секретируемый надпочечниками."
        ),
        Indicator(
            id = "TESTOSTERONE",
            category = IndicatorCategory.HORMONES,
            nameEn = "Testosterone",
            nameRu = "Тестостерон",
            unit = "nmol/L",
            defaultMinF = 0.29,
            defaultMaxF = 1.67,
            defaultMinM = 8.64,
            defaultMaxM = 29.0,
            descriptionEn = "Primary male sex hormone, also crucial in smaller levels for women.",
            descriptionRu = "Основной андрогенный гормон, регулирующий мышечный тонус."
        ),

        // Inflammation
        Indicator(
            id = "ESR",
            category = IndicatorCategory.INFLAMMATION,
            nameEn = "Erythrocyte Sedimentation Rate (ESR)",
            nameRu = "СОЭ (ESR)",
            unit = "mm/h",
            defaultMinF = 2.0,
            defaultMaxF = 20.0,
            defaultMinM = 2.0,
            defaultMaxM = 15.0,
            descriptionEn = "Rate at which red cells settle, an indirect marker of inflammatory state.",
            descriptionRu = "Скорость оседания эритроцитов, маркер воспалительного процесса."
        ),
        Indicator(
            id = "CRP",
            category = IndicatorCategory.INFLAMMATION,
            nameEn = "C-Reactive Protein (CRP)",
            nameRu = "СРБ (CRP)",
            unit = "mg/L",
            defaultMinF = null,
            defaultMaxF = 5.0,
            defaultMinM = null,
            defaultMaxM = 5.0,
            descriptionEn = "Protein produced by liver that rises in response to cellular inflammation.",
            descriptionRu = "Высокочувствительный белок острой фазы воспаления."
        ),
        Indicator(
            id = "PCT",
            category = IndicatorCategory.INFLAMMATION,
            nameEn = "Procalcitonin",
            nameRu = "Прокальцитонин",
            unit = "ng/mL",
            defaultMinF = null,
            defaultMaxF = 0.05,
            defaultMinM = null,
            defaultMaxM = 0.05,
            descriptionEn = "Highly specific biomarker helping detect bacterial sepsis.",
            descriptionRu = "Высокоспецифичный маркер системной бактериальной инфекции."
        ),

        // Coagulogram
        Indicator(
            id = "INR",
            category = IndicatorCategory.COAGULOGRAM,
            nameEn = "INR (Intrinsic Normalized Ratio)",
            nameRu = "МНО (INR)",
            unit = "ratio",
            defaultMinF = 0.8,
            defaultMaxF = 1.2,
            defaultMinM = 0.8,
            defaultMaxM = 1.2,
            descriptionEn = "Standardized test score of blood clotting speed.",
            descriptionRu = "Международное нормализованное отношение, маркер свертывания."
        ),
        Indicator(
            id = "FIBRINOGEN",
            category = IndicatorCategory.COAGULOGRAM,
            nameEn = "Fibrinogen",
            nameRu = "Фибриноген",
            unit = "g/L",
            defaultMinF = 2.0,
            defaultMaxF = 4.0,
            defaultMinM = 2.0,
            defaultMaxM = 4.0,
            descriptionEn = "Protein essential for clot formation converted into fibrin fibers.",
            descriptionRu = "Белок, предшественник фибрина, важный фактор свертывания."
        ),
        Indicator(
            id = "DDIMER",
            category = IndicatorCategory.COAGULOGRAM,
            nameEn = "D-dimer",
            nameRu = "D-димер",
            unit = "ug/mL",
            defaultMinF = null,
            defaultMaxF = 0.5,
            defaultMinM = null,
            defaultMaxM = 0.5,
            descriptionEn = "Fibrin degradation product. Elevated levels point to active thrombotic processes.",
            descriptionRu = "Продукт распада фибрина, маркер тромбообразования."
        ),

        // Vitals
        Indicator(
            id = "SYS_BP",
            category = IndicatorCategory.VITALS,
            nameEn = "Systolic Blood Pressure",
            nameRu = "Систолическое давление",
            unit = "mmHg",
            defaultMinF = 90.0,
            defaultMaxF = 120.0,
            defaultMinM = 90.0,
            defaultMaxM = 120.0,
            descriptionEn = "Arterial pressure during contraction of the heart ventricles.",
            descriptionRu = "Давление в артериях в момент сокращения сердца."
        ),
        Indicator(
            id = "DIA_BP",
            category = IndicatorCategory.VITALS,
            nameEn = "Diastolic Blood Pressure",
            nameRu = "Диастолическое давление",
            unit = "mmHg",
            defaultMinF = 60.0,
            defaultMaxF = 80.0,
            defaultMinM = 60.0,
            defaultMaxM = 80.0,
            descriptionEn = "Arterial pressure during heart rest between beats.",
            descriptionRu = "Давление в артериях в момент паузы между ударами."
        ),
        Indicator(
            id = "HR",
            category = IndicatorCategory.VITALS,
            nameEn = "Heart Rate",
            nameRu = "Пульс (Heart Rate)",
            unit = "bpm",
            defaultMinF = 60.0,
            defaultMaxF = 100.0,
            defaultMinM = 60.0,
            defaultMaxM = 100.0,
            descriptionEn = "Number of heartbeats measured per minute at rest.",
            descriptionRu = "Частота сердечных сокращений в минуту."
        ),
        Indicator(
            id = "SPO2",
            category = IndicatorCategory.VITALS,
            nameEn = "Oxygen Saturation (SpO2)",
            nameRu = "Насыщение кислородом (SpO2)",
            unit = "%",
            defaultMinF = 95.0,
            defaultMaxF = 100.0,
            defaultMinM = 95.0,
            defaultMaxM = 100.0,
            descriptionEn = "The percentage of oxygen-saturated hemoglobin relative to total.",
            descriptionRu = "Уровень насыщения крови кислородом."
        ),
        Indicator(
            id = "TEMP",
            category = IndicatorCategory.VITALS,
            nameEn = "Body Temperature",
            nameRu = "Температура тела",
            unit = "°C",
            defaultMinF = 36.0,
            defaultMaxF = 37.2,
            defaultMinM = 36.0,
            defaultMaxM = 37.2,
            descriptionEn = "Internal body thermal state.",
            descriptionRu = "Температура тела человека."
        ),
        Indicator(
            id = "WEIGHT",
            category = IndicatorCategory.VITALS,
            nameEn = "Weight",
            nameRu = "Вес",
            unit = "kg",
            defaultMinF = null,
            defaultMaxF = null,
            defaultMinM = null,
            defaultMaxM = null,
            descriptionEn = "Standard body weight.",
            descriptionRu = "Масса тела в килограммах."
        ),
        Indicator(
            id = "HEIGHT",
            category = IndicatorCategory.VITALS,
            nameEn = "Height",
            nameRu = "Рост",
            unit = "cm",
            defaultMinF = null,
            defaultMaxF = null,
            defaultMinM = null,
            defaultMaxM = null,
            descriptionEn = "Standard physical height.",
            descriptionRu = "Рост тела в сантиметрах."
        ),
        Indicator(
            id = "BMI",
            category = IndicatorCategory.VITALS,
            nameEn = "Body Mass Index (BMI)",
            nameRu = "ИМТ (BMI)",
            unit = "kg/m²",
            defaultMinF = 18.5,
            defaultMaxF = 24.9,
            defaultMinM = 18.5,
            defaultMaxM = 24.9,
            descriptionEn = "Mass-to-height ratio categorized into weight statuses.",
            descriptionRu = "Индекс массы тела, оценивающий соответствие веса и роста."
        )
    )

    fun getById(id: String): Indicator? = indicators.find { it.id == id }
}
