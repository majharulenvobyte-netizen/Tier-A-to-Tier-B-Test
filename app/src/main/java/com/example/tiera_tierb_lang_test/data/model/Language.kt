package com.example.tiera_tierb_lang_test.data.model

/**
 * Tier A Languages - Strong AI translation quality (use AI as default)
 * These languages will be used as source languages for translation
 */
enum class TierALanguage(val displayName: String, val code: String) {
    ENGLISH("English", "en"),
    SPANISH("Spanish", "es"),
    FRENCH("French", "fr"),
    GERMAN("German", "de"),
    ITALIAN("Italian", "it"),
    PORTUGUESE_BR("Portuguese (BR)", "pt-BR"),
    PORTUGUESE_PT("Portuguese (PT)", "pt-PT"),
    DUTCH("Dutch", "nl"),
    RUSSIAN("Russian", "ru"),
    TURKISH("Turkish", "tr"),
    POLISH("Polish", "pl"),
    CHINESE_SIMPLIFIED("Chinese (Simplified)", "zh-CN"),
    CHINESE_TRADITIONAL("Chinese (Traditional)", "zh-TW"),
    JAPANESE("Japanese", "ja"),
    KOREAN("Korean", "ko"),
    HINDI("Hindi", "hi"),
    BENGALI("Bengali", "bn"),
    URDU("Urdu", "ur"),
    ARABIC("Arabic", "ar"),
    PERSIAN("Persian (Farsi)", "fa"),
    HEBREW("Hebrew", "he"),
    INDONESIAN("Indonesian", "id"),
    VIETNAMESE("Vietnamese", "vi"),
    THAI("Thai", "th"),
    MALAY("Malay", "ms")
}

/**
 * Tier B Languages - Need to test translation quality using Gemini Flash Lite
 * These languages will be used as target languages for translation
 */
enum class TierBLanguage(val displayName: String, val code: String) {
    SWEDISH("Swedish", "sv"),
    NORWEGIAN("Norwegian", "no"),
    DANISH("Danish", "da"),
    FINNISH("Finnish", "fi"),
    CZECH("Czech", "cs"),
    SLOVAK("Slovak", "sk"),
    HUNGARIAN("Hungarian", "hu"),
    ROMANIAN("Romanian", "ro"),
    BULGARIAN("Bulgarian", "bg"),
    SLOVENIAN("Slovenian", "sl"),
    CROATIAN("Croatian", "hr"),
    SERBIAN("Serbian", "sr"),
    BOSNIAN("Bosnian", "bs"),
    ALBANIAN("Albanian", "sq"),
    LITHUANIAN("Lithuanian", "lt"),
    LATVIAN("Latvian", "lv"),
    ESTONIAN("Estonian", "et"),
    TAMIL("Tamil", "ta"),
    TELUGU("Telugu", "te"),
    KANNADA("Kannada", "kn"),
    MALAYALAM("Malayalam", "ml"),
    MARATHI("Marathi", "mr"),
    GUJARATI("Gujarati", "gu"),
    PUNJABI("Punjabi", "pa"),
    SINHALA("Sinhala", "si"),
    NEPALI("Nepali", "ne"),
    FILIPINO("Filipino", "fil"),
    BURMESE("Burmese", "my"),
    KHMER("Khmer", "km"),
    LAO("Lao", "lo"),
    SWAHILI("Swahili", "sw"),
    AMHARIC("Amharic", "am"),
    SOMALI("Somali", "so"),
    AFRIKAANS("Afrikaans", "af"),
    KURDISH_KURMANJI("Kurdish (Kurmanji)", "ku"),
    KURDISH_SORANI("Kurdish (Sorani)", "ckb"),
    AZERBAIJANI("Azerbaijani", "az"),
    ARMENIAN("Armenian", "hy"),
    GEORGIAN("Georgian", "ka"),
    KAZAKH("Kazakh", "kk"),
    UZBEK("Uzbek", "uz")
}
