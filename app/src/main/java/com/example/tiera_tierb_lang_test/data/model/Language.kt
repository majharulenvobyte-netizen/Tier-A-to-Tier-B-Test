package com.example.tiera_tierb_lang_test.data.model

import com.google.mlkit.nl.translate.TranslateLanguage

/**
 * Tier A Languages - Strong AI translation quality (use AI as default)
 * These languages will be used as source languages for translation
 * mlKitCode is null if ML Kit doesn't support that language
 */
enum class TierALanguage(val displayName: String, val code: String, val mlKitCode: String?) {
    ENGLISH("English", "en", TranslateLanguage.ENGLISH),
    SPANISH("Spanish", "es", TranslateLanguage.SPANISH),
    FRENCH("French", "fr", TranslateLanguage.FRENCH),
    GERMAN("German", "de", TranslateLanguage.GERMAN),
    ITALIAN("Italian", "it", TranslateLanguage.ITALIAN),
    PORTUGUESE_BR("Portuguese (BR)", "pt-BR", TranslateLanguage.PORTUGUESE),
    PORTUGUESE_PT("Portuguese (PT)", "pt-PT", TranslateLanguage.PORTUGUESE),
    DUTCH("Dutch", "nl", TranslateLanguage.DUTCH),
    RUSSIAN("Russian", "ru", TranslateLanguage.RUSSIAN),
    TURKISH("Turkish", "tr", TranslateLanguage.TURKISH),
    POLISH("Polish", "pl", TranslateLanguage.POLISH),
    CHINESE_SIMPLIFIED("Chinese (Simplified)", "zh-CN", TranslateLanguage.CHINESE),
    CHINESE_TRADITIONAL("Chinese (Traditional)", "zh-TW", TranslateLanguage.CHINESE),
    JAPANESE("Japanese", "ja", TranslateLanguage.JAPANESE),
    KOREAN("Korean", "ko", TranslateLanguage.KOREAN),
    HINDI("Hindi", "hi", TranslateLanguage.HINDI),
    BENGALI("Bengali", "bn", TranslateLanguage.BENGALI),
    URDU("Urdu", "ur", TranslateLanguage.URDU),
    ARABIC("Arabic", "ar", TranslateLanguage.ARABIC),
    PERSIAN("Persian (Farsi)", "fa", TranslateLanguage.PERSIAN),
    HEBREW("Hebrew", "he", TranslateLanguage.HEBREW),
    INDONESIAN("Indonesian", "id", TranslateLanguage.INDONESIAN),
    VIETNAMESE("Vietnamese", "vi", TranslateLanguage.VIETNAMESE),
    THAI("Thai", "th", TranslateLanguage.THAI),
    MALAY("Malay", "ms", TranslateLanguage.MALAY)
}

/**
 * Tier B Languages - Need to test translation quality using Gemini Flash Lite
 * These languages will be used as target languages for translation
 * mlKitCode is null if ML Kit doesn't support that language
 */
enum class TierBLanguage(val displayName: String, val code: String, val mlKitCode: String?) {
    SWEDISH("Swedish", "sv", TranslateLanguage.SWEDISH),
    NORWEGIAN("Norwegian", "no", TranslateLanguage.NORWEGIAN),
    DANISH("Danish", "da", TranslateLanguage.DANISH),
    FINNISH("Finnish", "fi", TranslateLanguage.FINNISH),
    CZECH("Czech", "cs", TranslateLanguage.CZECH),
    SLOVAK("Slovak", "sk", TranslateLanguage.SLOVAK),
    HUNGARIAN("Hungarian", "hu", TranslateLanguage.HUNGARIAN),
    ROMANIAN("Romanian", "ro", TranslateLanguage.ROMANIAN),
    BULGARIAN("Bulgarian", "bg", TranslateLanguage.BULGARIAN),
    SLOVENIAN("Slovenian", "sl", TranslateLanguage.SLOVENIAN),
    CROATIAN("Croatian", "hr", TranslateLanguage.CROATIAN),
    SERBIAN("Serbian,", "sr", null), // Not supported by ML Kit
    BOSNIAN("Bosnian,", "bs", null), // Not supported by ML Kit
    ALBANIAN("Albanian", "sq", TranslateLanguage.ALBANIAN),
    LITHUANIAN("Lithuanian", "lt", TranslateLanguage.LITHUANIAN),
    LATVIAN("Latvian", "lv", TranslateLanguage.LATVIAN),
    ESTONIAN("Estonian", "et", TranslateLanguage.ESTONIAN),
    TAMIL("Tamil", "ta", TranslateLanguage.TAMIL),
    TELUGU("Telugu", "te", TranslateLanguage.TELUGU),
    KANNADA("Kannada", "kn", TranslateLanguage.KANNADA),
    MALAYALAM("Malayalam,", "ml", null),
    MARATHI("Marathi", "mr", TranslateLanguage.MARATHI),
    GUJARATI("Gujarati", "gu", TranslateLanguage.GUJARATI),
    PUNJABI("Punjabi,", "pa", null), // Not well supported
    SINHALA("Sinhala,", "si", null), // Not supported by ML Kit
    NEPALI("Nepali,", "ne", null), // Not supported by ML Kit
    FILIPINO("Filipino", "fil", TranslateLanguage.TAGALOG),
    BURMESE("Burmese,", "my", null), // Not supported by ML Kit
    KHMER("Khmer,", "km", null), // Not supported by ML Kit
    LAO("Lao,", "lo", null), // Not supported by ML Kit
    SWAHILI("Swahili", "sw", TranslateLanguage.SWAHILI),
    AMHARIC("Amharic,", "am", null), // Not supported by ML Kit
    SOMALI("Somali,", "so", null), // Not supported by ML Kit
    AFRIKAANS("Afrikaans", "af", TranslateLanguage.AFRIKAANS),
    KURDISH_KURMANJI("Kurdish, (Kurmanji)", "ku", null), // Not supported
    KURDISH_SORANI("Kurdish, (Sorani)", "ckb", null), // Not supported
    AZERBAIJANI("Azerbaijani,", "az", null), // Not supported by ML Kit
    ARMENIAN("Armenian,", "hy", null), // Not supported by ML Kit
    GEORGIAN("Georgian", "ka", TranslateLanguage.GEORGIAN),
    KAZAKH("Kazakh,", "kk", null), // Not supported by ML Kit
    UZBEK("Uzbek,", "uz", null) // Not supported by ML Kit
}

