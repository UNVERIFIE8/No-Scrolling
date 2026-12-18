package com.example.ui.i18n

import com.example.data.model.AppLanguage

object AppStringsCatalog {
    fun forLanguage(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.ENGLISH -> EnglishAppStrings
        AppLanguage.BENGALI -> BengaliAppStrings
        AppLanguage.ARABIC -> ArabicAppStrings
        AppLanguage.URDU -> UrduAppStrings
        AppLanguage.HINDI -> HindiAppStrings
        AppLanguage.RUSSIAN -> RussianAppStrings
        AppLanguage.JAPANESE -> JapaneseAppStrings
        AppLanguage.CHINESE -> ChineseAppStrings
    }
}
