package com.example.data

object StarterCatalog {

    val products: List<Product> = listOf(
        Product(
            id = "shz_mens_sherwani",
            name = "Zaryab Royal Sherwani",
            description = "Hand-embroidered midnight navy and champagne zari sherwani crafted from breathable Italian raw silk. Tailored shoulder silhouette for weddings and grand evenings.",
            category = ProductCategory.MENS_CLOTHING.displayName,
            price = 34500.0,
            discountPercent = 15,
            colors = listOf("Midnight Navy", "Ivory Cream", "Imperial Emerald", "Obsidian"),
            sizes = listOf("S", "M", "L", "XL"),
            tryOnSupported = true,
            tryOnCategory = "SHIRT",
            featured = true,
            trending = true,
            newArrival = true,
            deliveryInfo = "Express insured delivery: 2–3 business days • Free alterations",
            rating = 4.9,
            reviewCount = 148,
            stock = 18
        ),
        Product(
            id = "shz_mens_blazer",
            name = "Sovereign Tailored Blazer",
            description = "Super 130s wool single-breasted blazer with satin peak lapel and antique brass buttons. Effortlessly elevates formal and smart-casual wardrobes.",
            category = ProductCategory.MENS_CLOTHING.displayName,
            price = 18900.0,
            discountPercent = 20,
            colors = listOf("Royal Navy", "Charcoal", "Camel"),
            sizes = listOf("S", "M", "L", "XL"),
            tryOnSupported = true,
            tryOnCategory = "SHIRT",
            featured = true,
            trending = true,
            newArrival = false,
            rating = 4.8,
            reviewCount = 92,
            stock = 24
        ),
        Product(
            id = "shz_womens_lehenga",
            name = "Mehreen Emerald Silk Dress",
            description = "Flowing emerald organza and pure silk couture gown embellished with delicate golden dabka borders and pearl accents. Includes matching sheer dupatta.",
            category = ProductCategory.WOMENS_CLOTHING.displayName,
            price = 42000.0,
            discountPercent = 18,
            colors = listOf("Emerald Green", "Champagne Gold", "Deep Plum", "Ivory"),
            sizes = listOf("XS", "S", "M", "L"),
            tryOnSupported = true,
            tryOnCategory = "DRESS",
            featured = true,
            trending = true,
            newArrival = true,
            rating = 4.9,
            reviewCount = 211,
            stock = 12
        ),
        Product(
            id = "shz_womens_kurta",
            name = "Noor Embroidered Kurta Set",
            description = "Two-piece linen-silk embroidered kurta and tailored trousers designed for festive dinners and modern elegance.",
            category = ProductCategory.WOMENS_CLOTHING.displayName,
            price = 11500.0,
            discountPercent = 10,
            colors = listOf("Alabaster", "Sage", "Blush Rose"),
            sizes = listOf("XS", "S", "M", "L", "XL"),
            tryOnSupported = true,
            tryOnCategory = "DRESS",
            featured = false,
            trending = true,
            newArrival = true,
            rating = 4.7,
            reviewCount = 67,
            stock = 30
        ),
        Product(
            id = "shz_kids_festive",
            name = "Prince Festive Waistcoat Set",
            description = "Soft breathable cotton-silk kurta paired with a gold-button embroidered waistcoat, crafted for Eid and family celebrations.",
            category = ProductCategory.KIDS_CLOTHING.displayName,
            price = 6200.0,
            discountPercent = 12,
            colors = listOf("Royal Blue", "Gold Ivory", "Maroon"),
            sizes = listOf("4Y", "6Y", "8Y", "10Y"),
            tryOnSupported = true,
            tryOnCategory = "SHIRT",
            featured = false,
            trending = false,
            newArrival = true,
            rating = 4.8,
            reviewCount = 54,
            stock = 40
        ),
        Product(
            id = "shz_shoes_oxford",
            name = "Montclair Leather Oxfords",
            description = "Goodyear-welted full-grain calfskin Oxford dress shoes with hand-burnished toe cap and cushioned leather insole.",
            category = ProductCategory.SHOES.displayName,
            price = 14800.0,
            discountPercent = 15,
            colors = listOf("Espresso Brown", "Jet Black", "Cognac"),
            sizes = listOf("40", "41", "42", "43", "44"),
            tryOnSupported = true,
            tryOnCategory = "SHOES",
            featured = true,
            trending = false,
            newArrival = false,
            rating = 4.8,
            reviewCount = 81,
            stock = 22
        ),
        Product(
            id = "shz_sunglasses_aviator",
            name = "Aurelia Gold Aviators",
            description = "Ultralight titanium frames plated in brushed champagne gold with polarized UV400 dark emerald lenses and custom hard case.",
            category = ProductCategory.SUNGLASSES.displayName,
            price = 8900.0,
            discountPercent = 25,
            colors = listOf("Champagne Gold", "Matte Black", "Rose Gold"),
            sizes = listOf("Standard"),
            tryOnSupported = true,
            tryOnCategory = "SUNGLASSES",
            featured = true,
            trending = true,
            newArrival = true,
            rating = 4.9,
            reviewCount = 173,
            stock = 35
        ),
        Product(
            id = "shz_watch_chronograph",
            name = "Sheeraz Meridian Chronograph",
            description = "Swiss-movement sapphire crystal timepiece with brushed gold bezel, sunray midnight dial, and genuine alligator-grain leather strap.",
            category = ProductCategory.WATCHES.displayName,
            price = 26500.0,
            discountPercent = 20,
            colors = listOf("Midnight/Gold", "Obsidian/Silver", "Emerald/Gold"),
            sizes = listOf("40mm", "42mm"),
            tryOnSupported = true,
            tryOnCategory = "WATCH",
            featured = true,
            trending = true,
            newArrival = true,
            rating = 4.9,
            reviewCount = 136,
            stock = 14
        ),
        Product(
            id = "shz_jewellery_necklace",
            name = "Kundan Heritage Choker Set",
            description = "Artisanal 22k gold-plated Kundan bridal choker paired with teardrop earrings and luminous pearl drops.",
            category = ProductCategory.JEWELLERY.displayName,
            price = 16400.0,
            discountPercent = 15,
            colors = listOf("Antique Gold", "Emerald Stone", "Pearl Ivory"),
            sizes = listOf("Adjustable"),
            tryOnSupported = true,
            tryOnCategory = "JEWELLERY",
            featured = false,
            trending = true,
            newArrival = false,
            rating = 4.8,
            reviewCount = 109,
            stock = 19
        ),
        Product(
            id = "shz_bag_tote",
            name = "Saffiano Structured Tote",
            description = "Pebbled leather architectural shoulder tote featuring signature gold clasp hardware, suede lining, and zip laptop divider.",
            category = ProductCategory.BAGS.displayName,
            price = 13200.0,
            discountPercent = 10,
            colors = listOf("Dark Espresso", "Jet Black", "Warm Sand"),
            sizes = listOf("Medium", "Large"),
            tryOnSupported = true,
            tryOnCategory = "BAG",
            featured = false,
            trending = false,
            newArrival = true,
            rating = 4.7,
            reviewCount = 63,
            stock = 20
        ),
        Product(
            id = "shz_beauty_oud",
            name = "Oud Imperial Extrait 100ml",
            description = "Velvety long-lasting unisex extrait de parfum blending saffron, aged Cambodian oud, damascena rose, and golden amber.",
            category = ProductCategory.BEAUTY.displayName,
            price = 12800.0,
            discountPercent = 12,
            colors = listOf("100ml Bottle", "50ml Bottle"),
            sizes = listOf("Standard"),
            tryOnSupported = false,
            featured = true,
            trending = true,
            newArrival = false,
            rating = 4.9,
            reviewCount = 245,
            stock = 50
        ),
        Product(
            id = "shz_elec_earbuds",
            name = "Aura ANC Studio Earbuds",
            description = "Hybrid active noise-cancelling wireless earbuds with brushed brass charging case, spatial audio, and 38-hour battery life.",
            category = ProductCategory.ELECTRONICS.displayName,
            price = 15500.0,
            discountPercent = 22,
            colors = listOf("Midnight Brass", "Pearl White"),
            sizes = listOf("Standard"),
            tryOnSupported = false,
            featured = false,
            trending = true,
            newArrival = true,
            rating = 4.6,
            reviewCount = 118,
            stock = 32
        ),
        Product(
            id = "shz_home_lamp",
            name = "Alabaster Brass Table Lamp",
            description = "Hand-carved alabaster diffuser resting on a satin antique brass plinth for warm ambient living room glow.",
            category = ProductCategory.HOME.displayName,
            price = 9800.0,
            discountPercent = 15,
            colors = listOf("Antique Brass", "Matte Black"),
            sizes = listOf("Standard"),
            tryOnSupported = false,
            featured = false,
            trending = false,
            newArrival = true,
            rating = 4.8,
            reviewCount = 44,
            stock = 15
        ),
        Product(
            id = "shz_other_giftbox",
            name = "Luxury Celebration Gift Hamper",
            description = "Curated velvet keepsake gift box with oud candle, brass bookmark, gourmet dates, and personalized calligraphy card.",
            category = ProductCategory.OTHER.displayName,
            price = 7500.0,
            discountPercent = 10,
            colors = listOf("Midnight Gold", "Emerald Velvet"),
            sizes = listOf("Classic", "Grand"),
            tryOnSupported = false,
            featured = false,
            trending = false,
            newArrival = true,
            rating = 4.9,
            reviewCount = 77,
            stock = 28
        )
    )

    val banners: List<PromoBanner> = listOf(
        PromoBanner(
            id = "banner_atelier",
            title = "SHEERAZ Festive Couture",
            subtitle = "Up to 25% off designer menswear, bridal silhouettes, watches & eyewear.",
            tag = "SEASONAL EDIT",
            targetSection = "SHOP",
            active = true
        ),
        PromoBanner(
            id = "banner_tryon",
            title = "AI Virtual Try-On Atelier",
            subtitle = "Upload your photo or use live camera to preview outfits & glasses on yourself.",
            tag = "AI STUDIO",
            targetSection = "SHOP",
            active = true
        ),
        PromoBanner(
            id = "banner_celebrate",
            title = "Wishes & Mughal Card Maker",
            subtitle = "Design Urdu RTL & English wedding invitations, birthday wishes & New Year cards.",
            tag = "CREATE & SHARE",
            targetSection = "CARDS",
            active = true
        )
    )

    val templates: List<StudioTemplate> = listOf(
        StudioTemplate(
            id = "tpl_wedding_mughal",
            title = "Royal Mughal Nikah",
            templateGroup = "INVITATION",
            category = "Wedding Invitations",
            language = "en",
            sampleMessage = "Together with their families, request the honor of your presence at the Nikah celebration.",
            styleKey = "MUGHAL_ROYAL"
        ),
        StudioTemplate(
            id = "tpl_wedding_urdu",
            title = "شاہی ولیمہ دعوت نامہ",
            templateGroup = "INVITATION",
            category = "Wedding Invitations",
            language = "ur",
            sampleMessage = "خوشگوار لمحات میں شرکت کی پرخلوص دعوت۔ آپ کی آمد ہمارے لیے باعثِ مسرت ہوگی۔",
            styleKey = "EMERALD_GOLD"
        ),
        StudioTemplate(
            id = "tpl_engagement_rose",
            title = "Champagne Engagement",
            templateGroup = "INVITATION",
            category = "Engagement Invitations",
            language = "en",
            sampleMessage = "Two souls, one timeless journey. Join us for an intimate evening of celebration.",
            styleKey = "IVORY_LUXE"
        ),
        StudioTemplate(
            id = "tpl_birthday_gala",
            title = "Golden Birthday Soirée",
            templateGroup = "INVITATION",
            category = "Birthday Invitations",
            language = "en",
            sampleMessage = "An unforgettable evening of music, cake, and sparkling memories awaits you!",
            styleKey = "MIDNIGHT_GOLD"
        ),
        StudioTemplate(
            id = "tpl_anniversary",
            title = "Timeless Anniversary",
            templateGroup = "INVITATION",
            category = "Anniversary Invitations",
            language = "en",
            sampleMessage = "Celebrating another golden year of love, laughter, and togetherness.",
            styleKey = "EMERALD_GOLD"
        ),
        StudioTemplate(
            id = "tpl_wish_birthday",
            title = "Golden Birthday Wish",
            templateGroup = "WISH",
            category = "Birthday Wishes",
            language = "en",
            sampleMessage = "May your year shimmer with good health, boundless joy, and cherished memories.",
            styleKey = "MIDNIGHT_GOLD"
        ),
        StudioTemplate(
            id = "tpl_wish_newyear_ur",
            title = "سالِ نو مبارک",
            templateGroup = "WISH",
            category = "Happy New Year",
            language = "ur",
            sampleMessage = "نیا سال آپ کے لیے خوشیوں، کامیابیوں اور امن کی نئی صبح لے کر آئے۔",
            styleKey = "MIDNIGHT_GOLD"
        ),
        StudioTemplate(
            id = "tpl_wish_newyear_en",
            title = "New Year Fireworks",
            templateGroup = "WISH",
            category = "Happy New Year",
            language = "en",
            sampleMessage = "Wishing you sparkling horizons, bold dreams, and golden prosperity in the New Year!",
            styleKey = "MIDNIGHT_GOLD"
        )
    )

    val wishCategories = listOf(
        "Birthday Wishes",
        "Happy New Year",
        "Anniversary",
        "Friendship Wishes",
        "Congratulations",
        "Special Occasions",
        "Festival Greetings"
    )

    val cardCategories = listOf(
        "Wedding Invitations",
        "Birthday Invitations",
        "Engagement Invitations",
        "Anniversary Invitations",
        "Party Invitations",
        "Special Event Cards"
    )

    val samplePoetryByLang: Map<String, List<String>> = mapOf(
        "en" to listOf(
            "May your days be painted in gold, your laughter echo endlessly, and your heart always feel at home.",
            "Here is to new horizons, quiet blessings, and moments that turn into lifelong treasures."
        ),
        "ur" to listOf(
            "ہر صبح تیرے لیے خوشیوں کا پیغام لائے،\nہر شام تیرے آنگن میں مسکراہٹ سجائے۔",
            "خوشیاں تیرے دامن میں پھولوں کی طرح کھلیں،\nاور زندگی کی ہر راہ پر کامیابیاں ملیں۔"
        ),
        "hi" to listOf(
            "खुशियों के दीप हर पल आपके जीवन में जलते रहें,\nसपने सारे सच हों और रिश्ते महकते रहें।"
        ),
        "ar" to listOf(
            "كل عام وأنت بخير وسعادة،\nأدام الله عليكم الفرح والبركات والسرور."
        )
    )

    fun reviewsFor(productId: String): List<ProductReview> = listOf(
        ProductReview("Ayesha Siddiqui", 5, "Exquisite finishing and luxury packaging. Truly felt international quality!", "2 days ago"),
        ProductReview("Hamza Tariq", 5, "Tried it virtually first and the fit and shade matched perfectly in real life.", "1 week ago"),
        ProductReview("Sana Mir", 4, "Fast delivery and premium fabric feel. Worth every rupee.", "2 weeks ago")
    )
}
