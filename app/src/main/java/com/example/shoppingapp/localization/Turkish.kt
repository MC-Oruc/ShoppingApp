package com.example.shoppingapp.localization

import com.example.shoppingapp.model.BuiltInSubCategoryIds
import com.example.shoppingapp.model.SubCategoryOption
import com.example.shoppingapp.model.defaultBuiltInSubCategoryIconId

/** Turkish strings. Delegates to English for any missing keys (automatic English fallback). */
object TurkishStrings : AppStrings by EnglishStrings {
    override val aboutDescription: String = "Siparişlerinizi kolayca takip edin, kategorilere ayırın ve önceliklendirin."
    override val aboutTitle: String = "Hakkında"
    override val aboutVersionLabel: String = "Versiyon 2.0.0"
    override val actionAdd: String = "Ekle"
    override val actionCancel: String = "İptal"
    override val actionDelete: String = "Sil"
    override val actionEdit: String = "Düzenle"
    override val actionMarkReceived: String = "Alındı"
    override val actionRebuy: String = "Yeniden al"
    override val actionSave: String = "Kaydet"
    override val addOrderDialogTitle: String = "Yeni Sipariş"
    override val appearanceTitle: String = "Görünüm"
    override val appName: String = "Sipariş Takip"
    override val backAgainToExit: String = "Çıkmak için geri tuşuna tekrar basın"
    override val budgetInvalid: String = "Geçerli bir bütçe girin (örn. 199,90)"
    override val budgetLabel: String = "Bütçe"
    override val budgetPlaceholder: String = "Örn. 199,90"

    override val builtInSubCategoryOptions: List<SubCategoryOption> by lazy(LazyThreadSafetyMode.NONE) {
        listOf(
            SubCategoryOption(id = BuiltInSubCategoryIds.FOOD, name = subFood, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.FOOD), colorArgb = null, isCustom = false),
            SubCategoryOption(id = BuiltInSubCategoryIds.DRINK, name = subDrink, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.DRINK), colorArgb = null, isCustom = false),
            SubCategoryOption(id = BuiltInSubCategoryIds.TOOL, name = subTool, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.TOOL), colorArgb = null, isCustom = false),
            SubCategoryOption(id = BuiltInSubCategoryIds.PERSONAL, name = subPersonal, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.PERSONAL), colorArgb = null, isCustom = false),
            SubCategoryOption(id = BuiltInSubCategoryIds.OTHER, name = subOther, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.OTHER), colorArgb = null, isCustom = false)
        )
    }

    override val categoryAdd: String = "Kategori Ekle"
    override val categoryAll: String = "Tümü"
    override val categoryDelete: String = "Sil"
    override val categoryDetailLabel: String = "Detay (opsiyonel)"
    override val categoryDetailPlaceholder: String = "Örn. Market alışverişi, aylık giderler..."
    override val categoryDialogEditTitle: String = "Kategori Düzenle"
    override val categoryDialogNewTitle: String = "Yeni Kategori"
    override val categoryEdit: String = "Düzenle"
    override val categoryFilterAll: String = "Tüm Kategoriler"
    override val categoryInfo: String = "Ana kategorileri düzenleyin. Seçtiğiniz kategoriye göre orta ekrandaki siparişler süzülür."
    override val categoryNameLabel: String = "Kategori adı"
    override val categoryShowOrders: String = "Bu kategoriye ait siparişleri göster"
    override val categoryTitle: String = "Kategoriler"
    override val clearFilters: String = "Filtreleri Temizle"
    override val editOrderDialogTitle: String = "Siparişi Düzenle"
    override val emptyMessage: (Boolean) -> String = { hasFilters -> if (hasFilters) "Farklı bir arama terimi veya filtre deneyin." else "Yeni sipariş eklemek için + butonuna tıklayın." }
    override val emptyTitle: (Boolean) -> String = { hasFilters -> if (hasFilters) "Sonuç bulunamadı" else "Henüz sipariş yok" }
    override val featureCategoriesDescription: String = "Siparişleri kategorilere ayırın"
    override val featureCategoriesTitle: String = "Kategoriler"
    override val featureNotesDescription: String = "Siparişlere not ekleyin"
    override val featureNotesTitle: String = "Notlar"
    override val featurePriorityDescription: String = "Önemli siparişleri öne çıkarın"
    override val featurePriorityTitle: String = "Öncelik Seviyeleri"
    override val featureSearchDescription: String = "Siparişlerinizi hızlıca bulun"
    override val featureSearchTitle: String = "Arama & Filtreleme"
    override val featuresTitle: String = "Özellikler"
    override val featureThemeSupportDescription: String = "Açık, karanlık veya sistem teması"
    override val featureThemeSupportTitle: String = "Tema Desteği"
    override val filterAll: String = "Tümü"
    override val filterPending: String = "Bekleyen"
    override val filterReceived: String = "Alındı"
    override val highPriorityLabel: (Int) -> String = { count -> "$count öncelikli" }
    override val languageEnglish: String = "İngilizce"
    override val languageEnglishSubtitle: String = "Use the app in English"
    override val languageTitle: String = "Dil"
    override val languageTurkish: String = "Türkçe"
    override val languageTurkishSubtitle: String = "Uygulamayı Türkçe kullan"
    override val linkInvalid: String = "Geçerli bir link girin (örn. https://...)"
    override val linkLabel: String = "Web linki"
    override val linkPlaceholder: String = "https://..."
    override val mainCategoryLabel: String = "Ana Kategori"
    override val multiSelectCloseContentDescription: String = "Çoklu seçimden çık"
    override val multiSelectDeleteContentDescription: String = "Seçilenleri sil"
    override val newOrder: String = "Yeni Sipariş"
    override val noteLabel: String = "Not (opsiyonel)"
    override val notePlaceholder: String = "Ek bilgi..."
    override val optionalDetailsLabel: String = "Detaylar (opsiyonel)"
    override val orderListLabel: (Int) -> String = { count -> "Siparişler ($count)" }
    override val orderNameLabel: String = "Sipariş Adı"
    override val orderNamePlaceholder: String = "Örn. Filtre kahve 250g"
    override val orderScreenTitle: String = "Sipariş Takip"
    override val orderSettingsContentDescription: String = "Ayarlar"
    override val pendingOrdersLabel: (Int) -> String = { pending -> "$pending bekleyen sipariş" }
    override val priorityHigh: String = "Yüksek"
    override val priorityLabel: String = "Öncelik"
    override val priorityLow: String = "Düşük"
    override val priorityMedium: String = "Normal"
    override val scaleFollowSystemSubtitle: String = "Erişilebilirlik ayarlarını kullanır (önerilir)"
    override val scaleFollowSystemTitle: String = "Sistemi takip et"
    override val scaleSlidersDisabledHint: String = "Özel ölçek için 'Sistemi takip et' kapatın."
    override val scaleTextLabel: (Int) -> String = { percent -> "Yazı ölçeği: %$percent" }
    override val scaleTitle: String = "Ölçeklendirme"
    override val scaleUiLabel: (Int) -> String = { percent -> "Arayüz ölçeği: %$percent" }
    override val searchClearContentDescription: String = "Temizle"
    override val searchPlaceholder: String = "Sipariş ara..."
    override val selectedCountLabel: (Int) -> String = { count -> "$count seçildi" }
    override val settingsBackContentDescription: String = "Geri"
    override val settingsTitle: String = "Ayarlar"
    override val statusPending: String = "Bekliyor"
    override val statusReceived: String = "Alındı"
    override val subCategoryColorLabel: String = "Renk"
    override val subCategoryDelete: String = "Alt kategoriyi sil"
    override val subCategoryDialogEditTitle: String = "Alt Kategoriyi Düzenle"
    override val subCategoryDialogNewTitle: String = "Yeni Alt Kategori"
    override val subCategoryEmptyHint: String = "Henüz alt kategori yok. + ile ekleyebilirsiniz."
    override val subCategoryLabel: String = "Alt Kategori"
    override val subCategoryManageDescription: String = "Alt kategorileri yönetin. Bu liste, sipariş eklerken ve filtrelerken kullanılır."
    override val subCategoryManageTitle: String = "Alt Kategoriler"
    override val subCategoryNameLabel: String = "Alt kategori adı"
    override val subCategoryPickColorTitle: String = "Renk Seç"
    override val subDrink: String = "İçecek"
    override val subFood: String = "Yiyecek"
    override val subOther: String = "Diğer"
    override val subPersonal: String = "Kişisel"
    override val subTool: String = "Alet"
    override val summaryCardDensityCompactSubtitle: String = "Daha az yer kaplar"
    override val summaryCardDensityCompactTitle: String = "Kompakt"
    override val summaryCardDensityComfortableSubtitle: String = "Daha ferah görünüm"
    override val summaryCardDensityComfortableTitle: String = "Klasik"
    override val summaryCardDensityTitle: String = "Genel Durum Kartı"
    override val summaryPending: String = "Bekleyen"
    override val summaryReceived: String = "Alındı"
    override val summaryTitle: String = "📊 Genel Durum"
    override val summaryTotal: String = "Toplam"
    override val themeDarkSubtitle: String = "Her zaman karanlık mod kullan"
    override val themeDarkTitle: String = "Karanlık Tema"
    override val themeLightSubtitle: String = "Her zaman açık mod kullan"
    override val themeLightTitle: String = "Açık Tema"
    override val themeSystemSubtitle: String = "Cihaz ayarlarını takip et"
    override val themeSystemTitle: String = "Sistem Varsayılanı"
    override val viewModeCardTitle: String = "Kartlar"
    override val viewModeCardSubtitle: String = "Tüm detaylarla genişletilebilir kartlar"
    override val viewModeCompactTitle: String = "Kompakt"
    override val viewModeCompactSubtitle: String = "Sıkıştırılmış liste, daha fazla öğe görünür"
    override val viewModeGridTitle: String = "Izgara"
    override val viewModeGridSubtitle: String = "İki sütunlu genel bakış"
    override val viewModeTitle: String = "Liste Görünümü"
}
