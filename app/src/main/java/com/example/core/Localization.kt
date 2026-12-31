package com.example.core

import androidx.compose.runtime.Immutable

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    EN("en", "English", false),
    UR("ur", "اردو", true),
    HI("hi", "हिन्दी", false),
    AR("ar", "العربية", true);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "System"),
    DARK("dark", "Dark"),
    LIGHT("light", "Light");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: DARK
    }
}

@Immutable
data class SheerazStrings(
    val brandTagline: String,
    val navHome: String,
    val navShop: String,
    val navWishes: String,
    val navCards: String,
    val navAccount: String,
    val searchPlaceholder: String,
    val tryNow: String,
    val featuredTitle: String,
    val trendingTitle: String,
    val categoriesTitle: String,
    val newArrivalsTitle: String,
    val specialOffersTitle: String,
    val recentlyViewedTitle: String,
    val aiStudioTitle: String,
    val aiStudioSubtitle: String,
    val openStudio: String,
    val addToCart: String,
    val buyNow: String,
    val cartTitle: String,
    val checkoutTitle: String,
    val placeOrder: String,
    val myOrders: String,
    val wishlist: String,
    val savedDesigns: String,
    val myDownloads: String,
    val languageSettings: String,
    val appearanceSettings: String,
    val adminDashboard: String,
    val signOut: String
)

fun stringsFor(language: AppLanguage): SheerazStrings = when (language) {
    AppLanguage.EN -> SheerazStrings(
        brandTagline = "Shop • Try • Create • Celebrate",
        navHome = "Home",
        navShop = "Shop",
        navWishes = "Wishes",
        navCards = "Cards",
        navAccount = "Account",
        searchPlaceholder = "Search clothes, watches, cards, poetry...",
        tryNow = "TRY NOW",
        featuredTitle = "Featured Collection",
        trendingTitle = "Trending Now",
        categoriesTitle = "Popular Categories",
        newArrivalsTitle = "New Arrivals",
        specialOffersTitle = "Special Offers",
        recentlyViewedTitle = "Recently Viewed",
        aiStudioTitle = "AI Virtual Try-On Atelier",
        aiStudioSubtitle = "See any outfit, watch, or eyewear on yourself realistically before you buy.",
        openStudio = "Enter Studio",
        addToCart = "Add to Cart",
        buyNow = "Buy Now",
        cartTitle = "Shopping Bag",
        checkoutTitle = "Checkout",
        placeOrder = "Place Order",
        myOrders = "My Orders",
        wishlist = "Wishlist",
        savedDesigns = "Saved Designs",
        myDownloads = "My Downloads",
        languageSettings = "Language",
        appearanceSettings = "Appearance",
        adminDashboard = "Admin Dashboard",
        signOut = "Sign Out"
    )
    AppLanguage.UR -> SheerazStrings(
        brandTagline = "خریداری • ٹرائی • تخلیق • جشن",
        navHome = "ہوم",
        navShop = "شاپ",
        navWishes = "مبارکباد",
        navCards = "کارڈز",
        navAccount = "اکاؤنٹ",
        searchPlaceholder = "کپڑے، گھڑیاں، کارڈز اور شاعری تلاش کریں...",
        tryNow = "ابھی ٹرائی کریں",
        featuredTitle = "منتخب کلیکشن",
        trendingTitle = "ٹرینڈنگ مصنوعات",
        categoriesTitle = "مقبول اقسام",
        newArrivalsTitle = "نئی آمد",
        specialOffersTitle = "خصوصی آفرز",
        recentlyViewedTitle = "حال ہی میں دیکھا گیا",
        aiStudioTitle = "اے آئی ورچوئل ٹرائی آن",
        aiStudioSubtitle = "خریداری سے پہلے لباس، گھڑی یا چشمہ اپنی تصویر پر دیکھیں۔",
        openStudio = "اسٹوڈیو کھولیں",
        addToCart = "کارٹ میں شامل کریں",
        buyNow = "ابھی خریدیں",
        cartTitle = "شاپنگ بیگ",
        checkoutTitle = "چیک آؤٹ",
        placeOrder = "آرڈر کریں",
        myOrders = "میرے آرڈرز",
        wishlist = "پسندیدہ",
        savedDesigns = "محفوظ ڈیزائن",
        myDownloads = "ڈاؤن لوڈز",
        languageSettings = "زبان",
        appearanceSettings = "تھیم",
        adminDashboard = "ایڈمن ڈیش بورڈ",
        signOut = "سائن آؤٹ"
    )
    AppLanguage.HI -> SheerazStrings(
        brandTagline = "शॉप • ट्राई • क्रिएट • सेलिब्रेट",
        navHome = "होम",
        navShop = "शॉप",
        navWishes = "शुभकामनाएँ",
        navCards = "कार्ड्स",
        navAccount = "अकाउंट",
        searchPlaceholder = "कपड़े, घड़ियाँ, कार्ड, शायरी खोजें...",
        tryNow = "अभी ट्राई करें",
        featuredTitle = "विशेष कलेक्शन",
        trendingTitle = "ट्रेंडिंग",
        categoriesTitle = "लोकप्रिय श्रेणियाँ",
        newArrivalsTitle = "नए आगमन",
        specialOffersTitle = "विशेष ऑफ़र",
        recentlyViewedTitle = "हाल ही में देखा गया",
        aiStudioTitle = "एआई वर्चुअल ट्राई-ऑन",
        aiStudioSubtitle = "खरीदने से पहले कपड़े, घड़ी या चश्मा अपने फोटो पर देखें।",
        openStudio = "स्टूडियो खोलें",
        addToCart = "कार्ट में जोड़ें",
        buyNow = "अभी खरीदें",
        cartTitle = "शॉपिंग बैग",
        checkoutTitle = "चेकआउट",
        placeOrder = "ऑर्डर करें",
        myOrders = "मेरे ऑर्डर",
        wishlist = "पसंदीदा",
        savedDesigns = "सहेजे गए डिज़ाइन",
        myDownloads = "मेरे डाउनलोड",
        languageSettings = "भाषा",
        appearanceSettings = "थीम",
        adminDashboard = "एडमिन डैशबोर्ड",
        signOut = "साइन आउट"
    )
    AppLanguage.AR -> SheerazStrings(
        brandTagline = "تسوق • جرّب • أبدع • احتفل",
        navHome = "الرئيسية",
        navShop = "تسوق",
        navWishes = "تهاني",
        navCards = "بطاقات",
        navAccount = "حسابي",
        searchPlaceholder = "ابحث عن الأزياء والساعات والبطاقات والشعر...",
        tryNow = "جرّب الآن",
        featuredTitle = "المجموعة المميزة",
        trendingTitle = "الأكثر رواجاً",
        categoriesTitle = "الأقسام الشائعة",
        newArrivalsTitle = "وصل حديثاً",
        specialOffersTitle = "عروض خاصة",
        recentlyViewedTitle = "شوهد مؤخراً",
        aiStudioTitle = "استوديو القياس بالذكاء الاصطناعي",
        aiStudioSubtitle = "جرّب الملابس والنظارات والساعات على صورتك بواقعية قبل الشراء.",
        openStudio = "دخول الاستوديو",
        addToCart = "أضف للسلة",
        buyNow = "اشترِ الآن",
        cartTitle = "حقيبة التسوق",
        checkoutTitle = "إتمام الطلب",
        placeOrder = "تأكيد الطلب",
        myOrders = "طلباتي",
        wishlist = "المفضلة",
        savedDesigns = "تصاميمي",
        myDownloads = "تنزيلاتي",
        languageSettings = "اللغة",
        appearanceSettings = "المظهر",
        adminDashboard = "لوحة الإدارة",
        signOut = "تسجيل الخروج"
    )
}
