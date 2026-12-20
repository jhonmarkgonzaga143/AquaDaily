package com.example.data.content

data class AquaStrings(
    val appName: String,
    val tagline: String,
    val getStarted: String,
    val navHome: String,
    val navProgress: String,
    val navTips: String,
    val navSettings: String,
    val myProgress: String,
    val healthTips: String,
    val healthQuiz: String,
    val faq: String,
    val settings: String,
    val stayHydratedToday: String,
    val yourDailyGoal: String,
    val dailyReminder: String,
    val languageLabel: String,
    val privacyPolicy: String,
    val aboutApp: String,
    val rateThisApp: String,
    val shareApp: String,
    val resetProgress: String,
    val backToHome: String,
    val retakeQuiz: String
)

object LocalizationProvider {
    val supportedLanguages = listOf(
        "en" to "English",
        "es" to "Español",
        "fr" to "Français",
        "de" to "Deutsch"
    )

    fun languageDisplayName(code: String): String {
        return supportedLanguages.firstOrNull { it.first == code }?.second ?: "English"
    }

    fun stringsFor(languageCode: String): AquaStrings {
        return when (languageCode) {
            "es" -> AquaStrings(
                appName = "AquaDaily",
                tagline = "Bebe Agua. Vive Más Sano.",
                getStarted = "Comenzar",
                navHome = "Inicio",
                navProgress = "Progreso",
                navTips = "Consejos",
                navSettings = "Ajustes",
                myProgress = "Mi Progreso",
                healthTips = "Consejos de Salud",
                healthQuiz = "Test de Salud",
                faq = "Preguntas",
                settings = "Ajustes",
                stayHydratedToday = "¡Mantente hidratado hoy!",
                yourDailyGoal = "Tu Meta Diaria",
                dailyReminder = "Recordatorio Diario",
                languageLabel = "Idioma",
                privacyPolicy = "Política de Privacidad",
                aboutApp = "Acerca de la App",
                rateThisApp = "Calificar App",
                shareApp = "Compartir App",
                resetProgress = "Reiniciar Progreso",
                backToHome = "Volver al Inicio",
                retakeQuiz = "Repetir Test"
            )
            "fr" -> AquaStrings(
                appName = "AquaDaily",
                tagline = "Buvez de l'Eau. Vivez Mieux.",
                getStarted = "Commencer",
                navHome = "Accueil",
                navProgress = "Progrès",
                navTips = "Conseils",
                navSettings = "Paramètres",
                myProgress = "Mes Progrès",
                healthTips = "Conseils Santé",
                healthQuiz = "Quiz Santé",
                faq = "FAQ",
                settings = "Paramètres",
                stayHydratedToday = "Restez hydraté aujourd'hui !",
                yourDailyGoal = "Objectif Quotidien",
                dailyReminder = "Rappel Quotidien",
                languageLabel = "Langue",
                privacyPolicy = "Politique de Confidentialité",
                aboutApp = "À Propos",
                rateThisApp = "Noter l'Application",
                shareApp = "Partager",
                resetProgress = "Réinitialiser",
                backToHome = "Retour à l'Accueil",
                retakeQuiz = "Refaire le Quiz"
            )
            "de" -> AquaStrings(
                appName = "AquaDaily",
                tagline = "Trinke Wasser. Lebe Gesünder.",
                getStarted = "Loslegen",
                navHome = "Start",
                navProgress = "Verlauf",
                navTips = "Tipps",
                navSettings = "Optionen",
                myProgress = "Mein Fortschritt",
                healthTips = "Gesundheitstipps",
                healthQuiz = "Gesundheitsquiz",
                faq = "FAQ",
                settings = "Einstellungen",
                stayHydratedToday = "Bleib heute gut hydriert!",
                yourDailyGoal = "Dein Tagesziel",
                dailyReminder = "Tägliche Erinnerung",
                languageLabel = "Sprache",
                privacyPolicy = "Datenschutz",
                aboutApp = "Über die App",
                rateThisApp = "App bewerten",
                shareApp = "App teilen",
                resetProgress = "Fortschritt zurücksetzen",
                backToHome = "Zur Startseite",
                retakeQuiz = "Quiz wiederholen"
            )
            else -> AquaStrings(
                appName = "AquaDaily",
                tagline = "Drink Water. Live Healthier.",
                getStarted = "Get Started",
                navHome = "Home",
                navProgress = "Progress",
                navTips = "Tips",
                navSettings = "Settings",
                myProgress = "My Progress",
                healthTips = "Health Tips",
                healthQuiz = "Health Quiz",
                faq = "FAQ",
                settings = "Settings",
                stayHydratedToday = "Stay hydrated today!",
                yourDailyGoal = "Your Daily Goal",
                dailyReminder = "Daily Reminder",
                languageLabel = "Language",
                privacyPolicy = "Privacy Policy",
                aboutApp = "About App",
                rateThisApp = "Rate This App",
                shareApp = "Share App",
                resetProgress = "Reset Progress",
                backToHome = "Back to Home",
                retakeQuiz = "Retake Quiz"
            )
        }
    }
}
