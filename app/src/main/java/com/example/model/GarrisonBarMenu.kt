package com.example.model

object GarrisonBarMenu {
    val ITEMS: List<MenuItem> = listOf(
        // === ULTIMATE MILK SHAKES & SPECIALS ===
        MenuItem("bv_lbt", "Lotus Biscoff Thick Shake", "lb", "Ultimate Milk Shake", MenuSection.BEVERAGES, 375, DietaryType.DRINK),
        MenuItem("bv_nbt", "Nutella Brownie Thick Shake", "nbs", "Ultimate Milk Shake", MenuSection.BEVERAGES, 375, DietaryType.DRINK),
        MenuItem("bv_mms", "Mango Matcha Shake", "mms", "Ultimate Milk Shake", MenuSection.BEVERAGES, 375, DietaryType.DRINK),
        MenuItem("bv_vcc", "Vietnamese Cold Coffee", "vcc", "Ultimate Milk Shake", MenuSection.BEVERAGES, 375, DietaryType.DRINK),
        MenuItem("bv_egs", "Expresso Ginger Spritz", "egs", "Ultimate Milk Shake", MenuSection.BEVERAGES, 375, DietaryType.DRINK),
        MenuItem("bv_mpp", "Mango Paradise Punch", "mpp", "Ultimate Milk Shake", MenuSection.BEVERAGES, 375, DietaryType.DRINK),

        // === SOFT BEVERAGES ===
        MenuItem("bv_spr", "Sprite", "spr", "Soft Beverages", MenuSection.BEVERAGES, 175, DietaryType.DRINK),
        MenuItem("bv_cok", "Coke", "cok", "Soft Beverages", MenuSection.BEVERAGES, 175, DietaryType.DRINK),
        MenuItem("bv_tw", "Tonic Water", "tw", "Soft Beverages", MenuSection.BEVERAGES, 225, DietaryType.DRINK),
        MenuItem("bv_ga", "Ginger Ale", "ga", "Soft Beverages", MenuSection.BEVERAGES, 250, DietaryType.DRINK),
        MenuItem("bv_rb", "Red Bull", "rb", "Soft Beverages", MenuSection.BEVERAGES, 250, DietaryType.DRINK),
        MenuItem("bv_wat", "Water 1 Ltr", "w1", "Soft Beverages", MenuSection.BEVERAGES, 75, DietaryType.DRINK),
        MenuItem("bv_pj", "Preserved Juices", "pj", "Soft Beverages", MenuSection.BEVERAGES, 150, DietaryType.DRINK),
        MenuItem("bv_fj", "Fresh Juice", "fj", "Soft Beverages", MenuSection.BEVERAGES, 425, DietaryType.DRINK),
        MenuItem("bv_fl", "Fresh Lime (Soda/Water)", "fl", "Soft Beverages", MenuSection.BEVERAGES, 215, DietaryType.DRINK),

        // === COFFEE ===
        MenuItem("bv_esp", "Espresso", "esp", "Coffee", MenuSection.BEVERAGES, 200, DietaryType.DRINK),
        MenuItem("bv_cap", "Cappuccino", "cap", "Coffee", MenuSection.BEVERAGES, 200, DietaryType.DRINK),
        MenuItem("bv_lat", "Café Latte", "lat", "Coffee", MenuSection.BEVERAGES, 200, DietaryType.DRINK),
        MenuItem("bv_ame", "Americano", "ame", "Coffee", MenuSection.BEVERAGES, 200, DietaryType.DRINK),
        MenuItem("bv_frp", "Frappe / Cold Coffee", "cc", "Coffee", MenuSection.BEVERAGES, 375, DietaryType.DRINK),

        // === MOCKTAILS ===
        MenuItem("mk_mc", "Mango Caribbean", "mkc", "Mocktails", MenuSection.MOCKTAILS, 475, DietaryType.DRINK, description = "Mango juice, fresh cream & coconut syrup"),
        MenuItem("mk_mms", "Mr. Ms. Spicy", "msp", "Mocktails", MenuSection.MOCKTAILS, 475, DietaryType.DRINK, description = "Mango, almond syrup, lime, green chilli & Tabasco"),
        MenuItem("mk_s16", "Sweet 16", "s16", "Mocktails", MenuSection.MOCKTAILS, 475, DietaryType.DRINK, description = "Orange, cranberry, fresh lime & nannari"),
        MenuItem("mk_vm", "Virgin Mojito", "vm", "Mocktails", MenuSection.MOCKTAILS, 475, DietaryType.DRINK, description = "Lime, mint, brown sugar & soda"),
        MenuItem("mk_sz", "Strawberry Zip", "sz", "Mocktails", MenuSection.MOCKTAILS, 450, DietaryType.DRINK, description = "Strawberry crush, lime, cranberry, chaat masala"),
        MenuItem("mk_pp", "Pink Paradise", "pp", "Mocktails", MenuSection.MOCKTAILS, 450, DietaryType.DRINK, description = "Fresh lime, triple sec, litchi & cranberry"),
        MenuItem("mk_ts", "Tropical Storm", "ts", "Mocktails", MenuSection.MOCKTAILS, 475, DietaryType.DRINK, description = "Orange, pineapple, mango & grenadine"),

        // === SIGNATURE CULT-U-RE COCKTAILS ===
        MenuItem("ck_gc", "KKS Café", "gc", "Signature Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "Vodka, fresh espresso, hazelnut & saline"),
        MenuItem("ck_cp", "Cocktail Paradise", "cpar", "Signature Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "Vodka, blue curacao, pineapple & lime"),
        MenuItem("ck_ll", "Liplock", "lip", "Signature Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "Gin, fresh lime, grenadine & tonic"),
        MenuItem("ck_rmi", "Russia Meets India", "rmi", "Signature Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "Vodka, watermelon, mint & litchi juice"),
        MenuItem("ck_sav", "Saviour", "sav", "Signature Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "Whiskey, lime, pineapple, egg white & red wine"),
        MenuItem("ck_ht", "High Tide", "ht", "Signature Cocktails", MenuSection.BAR, 699, DietaryType.BAR, description = "Tequila, lime, gooseberry, salt & syrup"),
        MenuItem("ck_ccr", "Caribbean Cream", "ccr", "Signature Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "Rum, mango, coconut syrup & cream"),

        // === HIGHLIGHTS ===
        MenuItem("hl_rtp", "The Royal Tea Punch", "rtp", "Highlights", MenuSection.BAR, 777, DietaryType.BAR, description = "Vodka, lime, orange, cranberry, spices & tea"),
        MenuItem("hl_dn", "Dark Night", "dn", "Highlights", MenuSection.BAR, 675, DietaryType.BAR, description = "Gin, blackberry, mint, lime & tonic"),
        MenuItem("hl_omg", "Oh My Gin", "omg", "Highlights", MenuSection.BAR, 675, DietaryType.BAR, description = "Gin, fresh lime, hazelnut & tonic"),
        MenuItem("hl_ff", "Flame And Fury", "ff", "Highlights", MenuSection.BAR, 1000, DietaryType.BAR, description = "Sambuca, vodka, grenadine, orange & pineapple"),
        MenuItem("hl_ldl", "Lips Don't Lie", "ldl", "Highlights", MenuSection.BAR, 675, DietaryType.BAR, description = "Tequila, lime, green chilli, Tabasco & soda"),

        // === CLASSIC COCKTAILS ===
        MenuItem("cc_dq", "Daiquiri (White / Orange)", "dq", "Classic Cocktails", MenuSection.BAR, 650, DietaryType.BAR, description = "White Rum, Fresh Lime Juice, Caster Sugar"),
        MenuItem("cc_mt", "Mai-Tai", "mt", "Classic Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "White & Dark Rum, Almond Syrup, Orange, Lime & Pineapple"),
        MenuItem("cc_pc", "Pina Colada", "pc", "Classic Cocktails", MenuSection.BAR, 699, DietaryType.BAR, description = "White Rum, Coconut Milk & Pineapple Juice"),
        MenuItem("cc_bh", "Blue Hawaii", "bh", "Classic Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "White Rum, Blue Curacao, Pineapple & Coconut Syrup"),
        MenuItem("cc_of", "Old Fashioned", "of", "Classic Cocktails", MenuSection.BAR, 699, DietaryType.BAR, description = "Premium Whiskey, Caster Sugar & Aromatic Bitters"),
        MenuItem("cc_ws", "Whiskey Sour", "ws", "Classic Cocktails", MenuSection.BAR, 699, DietaryType.BAR, description = "Premium Whiskey, Fresh Lime, Egg White & Caster Sugar"),
        MenuItem("cc_bs", "Blood & Sand", "bls", "Classic Cocktails", MenuSection.BAR, 699, DietaryType.BAR, description = "Premium Whiskey, Martini, Orange & Fresh Lime"),
        MenuItem("cc_co", "Cosmopolitan", "cos", "Classic Cocktails", MenuSection.BAR, 725, DietaryType.BAR, description = "Premium Vodka, Triple Sec, Cranberry & Fresh Lime"),
        MenuItem("cc_sb", "Sex On The Beach", "sotb", "Classic Cocktails", MenuSection.BAR, 725, DietaryType.BAR, description = "Premium Vodka, Orange, Cranberry & Peach Syrup"),
        MenuItem("cc_ss", "Singapore Sling", "ssl", "Classic Cocktails", MenuSection.BAR, 725, DietaryType.BAR, description = "Premium Gin, Triple Sec, Grenadine, Bitters, Lime & Pineapple"),
        MenuItem("cc_jb", "James Bond Martini", "jbmt", "Classic Cocktails", MenuSection.BAR, 675, DietaryType.BAR, description = "Premium Gin, Martini Bianco, Triple Sec & Simple Syrup"),
        MenuItem("cc_mg", "Margarita", "mrg", "Classic Cocktails", MenuSection.BAR, 725, DietaryType.BAR, description = "Tequila, Triple Sec, Fresh Lime & Salt"),
        MenuItem("cc_ts", "Tequila Sunrise", "tsr", "Classic Cocktails", MenuSection.BAR, 725, DietaryType.BAR, description = "Tequila, Orange Juice & Grenadine Syrup"),

        // === LONG COCKTAILS & PITCHERS ===
        MenuItem("lc_liit", "Long Island Iced Tea", "liit", "Long Cocktails", MenuSection.BAR, 890, DietaryType.BAR),
        MenuItem("lc_libt", "Long Island Beach Tea", "libt", "Long Cocktails", MenuSection.BAR, 890, DietaryType.BAR),
        MenuItem("lc_bf", "Bull Frog", "bf", "Long Cocktails", MenuSection.BAR, 925, DietaryType.BAR),
        MenuItem("pt_liit", "LIIT Pitcher", "pl", "Pitcher", MenuSection.BAR, 2850, DietaryType.BAR),
        MenuItem("pt_san", "Sangria Pitcher", "ps", "Pitcher", MenuSection.BAR, 3520, DietaryType.BAR),
        MenuItem("pt_cls", "Classic Cocktail Pitcher", "pcp", "Pitcher", MenuSection.BAR, 2850, DietaryType.BAR),
        MenuItem("pt_sig", "Signature Cocktail Pitcher", "psp", "Pitcher", MenuSection.BAR, 3250, DietaryType.BAR),

        // === SHOOTERS ===
        MenuItem("sh_kb", "Kamikaze Blue", "kmz", "Shooters", MenuSection.BAR, 550, DietaryType.BAR),
        MenuItem("sh_dtw", "Down The Weapon", "dtw", "Shooters", MenuSection.BAR, 550, DietaryType.BAR),
        MenuItem("sh_jb", "Jägerbomb", "jb", "Shooters", MenuSection.BAR, 700, DietaryType.BAR),
        MenuItem("sh_bj", "Blue Jelly", "bj", "Shooters", MenuSection.BAR, 550, DietaryType.BAR),
        MenuItem("sh_de", "Dark Express", "dex", "Shooters", MenuSection.BAR, 550, DietaryType.BAR),
        MenuItem("sh_tm", "Try Me (3 Shooter)", "tm3", "Shooters", MenuSection.BAR, 1350, DietaryType.BAR),

        // === BEERS ===
        MenuItem("br_imp", "Imported Beer", "imp", "Beers", MenuSection.BAR, 725, DietaryType.BAR),
        MenuItem("br_kf3", "Kingfisher 325 ml", "kf3", "Beers", MenuSection.BAR, 375, DietaryType.BAR),
        MenuItem("br_kf6", "Kingfisher 650 ml", "kf6", "Beers", MenuSection.BAR, 650, DietaryType.BAR),
        MenuItem("br_am6", "Amstel 650 ml", "am6", "Beers", MenuSection.BAR, 650, DietaryType.BAR),

        // === WHISKY (30ml) ===
        MenuItem("wh_ms", "Monkey Shoulder", "ms", "Whisky (30ml)", MenuSection.BAR, 675, DietaryType.BAR),
        MenuItem("wh_ch", "Chivas 12Y", "ch12", "Whisky (30ml)", MenuSection.BAR, 675, DietaryType.BAR),
        MenuItem("wh_db", "JW Double Black", "jwdb", "Whisky (30ml)", MenuSection.BAR, 675, DietaryType.BAR),
        MenuItem("wh_bl", "JW Black Label", "jwbl", "Whisky (30ml)", MenuSection.BAR, 650, DietaryType.BAR),
        MenuItem("wh_rl", "JW Red Label", "jwrl", "Whisky (30ml)", MenuSection.BAR, 475, DietaryType.BAR),
        MenuItem("wh_bf", "Ballantine's Finest", "bal", "Whisky (30ml)", MenuSection.BAR, 475, DietaryType.BAR),
        MenuItem("wh_thc", "Teacher's Highland Cream", "thc", "Whisky (30ml)", MenuSection.BAR, 450, DietaryType.BAR),
        MenuItem("wh_sl", "Scottish Leader", "scl", "Whisky (30ml)", MenuSection.BAR, 400, DietaryType.BAR),
        MenuItem("wh_bw", "Black & White", "bw", "Whisky (30ml)", MenuSection.BAR, 400, DietaryType.BAR),
        MenuItem("wh_jbr", "J&B Rare", "jbr", "Whisky (30ml)", MenuSection.BAR, 400, DietaryType.BAR),
        MenuItem("wh_gr", "Grant's", "grt", "Whisky (30ml)", MenuSection.BAR, 400, DietaryType.BAR),
        MenuItem("wh_v69", "VAT 69", "v69", "Whisky (30ml)", MenuSection.BAR, 400, DietaryType.BAR),
        MenuItem("wh_rc", "Royal Challenge", "rc", "Whisky (30ml)", MenuSection.BAR, 325, DietaryType.BAR),
        MenuItem("wh_sig", "Signature", "sig", "Whisky (30ml)", MenuSection.BAR, 325, DietaryType.BAR),

        // === IRISH & AMERICAN WHISKEY ===
        MenuItem("iw_jm", "Jameson", "jam", "Irish & American", MenuSection.BAR, 550, DietaryType.BAR),
        MenuItem("iw_jd", "Jack Daniel's Old No.7", "jd", "Irish & American", MenuSection.BAR, 625, DietaryType.BAR),
        MenuItem("iw_jb", "Jim Beam", "jbm", "Irish & American", MenuSection.BAR, 450, DietaryType.BAR),

        // === SINGLE MALT / RARE MALT ===
        MenuItem("sm_t10", "Talisker 10Y", "tl10", "Single & Rare Malt", MenuSection.BAR, 785, DietaryType.BAR),
        MenuItem("sm_g12", "Glenfiddich 12Y", "gf12", "Single & Rare Malt", MenuSection.BAR, 785, DietaryType.BAR),
        MenuItem("sm_gl12", "Glenlivet 12Y", "gl12", "Single & Rare Malt", MenuSection.BAR, 785, DietaryType.BAR),
        MenuItem("sm_d15", "Dewar's 15 Yrs", "dw15", "Single & Rare Malt", MenuSection.BAR, 850, DietaryType.BAR),
        MenuItem("sm_d25", "Dewar's 25 Yrs", "dw25", "Single & Rare Malt", MenuSection.BAR, 2000, DietaryType.BAR),
        MenuItem("sm_jwbl", "J/W Blue Label", "blue", "Single & Rare Malt", MenuSection.BAR, 2000, DietaryType.BAR),
        MenuItem("sm_rs21", "Royal Salute 21Y", "rs21", "Single & Rare Malt", MenuSection.BAR, 2000, DietaryType.BAR),

        // === VODKA ===
        MenuItem("vk_gg", "Grey Goose", "gg", "Vodka (30ml)", MenuSection.BAR, 650, DietaryType.BAR),
        MenuItem("vk_bel", "Belvedere", "bel", "Vodka (30ml)", MenuSection.BAR, 650, DietaryType.BAR),
        MenuItem("vk_abs", "Absolut", "abs", "Vodka (30ml)", MenuSection.BAR, 475, DietaryType.BAR),
        MenuItem("vk_af", "Absolut Flavours (Mandarin/Rasp)", "abfl", "Vodka (30ml)", MenuSection.BAR, 475, DietaryType.BAR),
        MenuItem("vk_vdf", "Vodkoff", "vdf", "Vodka (30ml)", MenuSection.BAR, 400, DietaryType.BAR),
        MenuItem("vk_jn", "Juno", "juno", "Vodka (30ml)", MenuSection.BAR, 375, DietaryType.BAR),

        // === RUM ===
        MenuItem("rm_bo", "Bacardi Ocho", "b8", "Rum (30ml)", MenuSection.BAR, 475, DietaryType.BAR),
        MenuItem("rm_bcb", "Bacardi Carta Blanca", "bwht", "Rum (30ml)", MenuSection.BAR, 375, DietaryType.BAR),
        MenuItem("rm_bb", "Bacardi Black", "bblk", "Rum (30ml)", MenuSection.BAR, 375, DietaryType.BAR),
        MenuItem("rm_om", "Old Monk", "om", "Rum (30ml)", MenuSection.BAR, 325, DietaryType.BAR),

        // === GIN ===
        MenuItem("gn_hen", "Hendrick's", "hen", "Gin (30ml)", MenuSection.BAR, 715, DietaryType.BAR),
        MenuItem("gn_bs", "Bombay Sapphire", "bsap", "Gin (30ml)", MenuSection.BAR, 575, DietaryType.BAR),
        MenuItem("gn_tq", "Tanqueray London", "tanq", "Gin (30ml)", MenuSection.BAR, 525, DietaryType.BAR),
        MenuItem("gn_bf", "Beefeater", "beef", "Gin (30ml)", MenuSection.BAR, 500, DietaryType.BAR),
        MenuItem("gn_hk", "Hichki", "hch", "Gin (30ml)", MenuSection.BAR, 400, DietaryType.BAR),

        // === VERMOUTH / APERITIF / LIQUEURS ===
        MenuItem("lq_jag", "Jägermeister", "jag", "Liqueurs & Aperitif", MenuSection.BAR, 525, DietaryType.BAR),
        MenuItem("lq_xen", "Xenta", "xen", "Liqueurs & Aperitif", MenuSection.BAR, 625, DietaryType.BAR),
        MenuItem("lq_kah", "Kahlúa", "kah", "Liqueurs & Aperitif", MenuSection.BAR, 550, DietaryType.BAR),
        MenuItem("lq_sam", "Sambuca", "sam", "Liqueurs & Aperitif", MenuSection.BAR, 550, DietaryType.BAR),
        MenuItem("lq_ama", "Amarula", "ama", "Liqueurs & Aperitif", MenuSection.BAR, 715, DietaryType.BAR),
        MenuItem("lq_mal", "Malibu", "mal", "Liqueurs & Aperitif", MenuSection.BAR, 550, DietaryType.BAR),

        // === TEQUILA ===
        MenuItem("tq_da", "Don Angel", "da", "Tequila", MenuSection.BAR, 600, DietaryType.BAR),
        MenuItem("tq_jc", "Jose Cuervo", "jcrv", "Tequila", MenuSection.BAR, 600, DietaryType.BAR),
        MenuItem("tq_cam", "Camino", "cam", "Tequila", MenuSection.BAR, 600, DietaryType.BAR),

        // === COGNAC & BRANDY ===
        MenuItem("cg_hen", "Hennessy VS", "hvs", "Cognac & Brandy", MenuSection.BAR, 825, DietaryType.BAR),
        MenuItem("cg_br", "Bardinet", "brd", "Cognac & Brandy", MenuSection.BAR, 425, DietaryType.BAR),
        MenuItem("cg_mxo", "Morpheus XO", "mxo", "Cognac & Brandy", MenuSection.BAR, 375, DietaryType.BAR),

        // === RED WINE (GLASS / BOTTLE) ===
        MenuItem("rw_jcg", "Jacob's Creek Shiraz/Merlot (Glass)", "jrg", "Red Wine", MenuSection.BAR, 850, DietaryType.BAR),
        MenuItem("rw_jcb", "Jacob's Creek Shiraz/Merlot (Bottle)", "jrb", "Red Wine", MenuSection.BAR, 4250, DietaryType.BAR),
        MenuItem("rw_tog", "Two Oceans Shiraz/Merlot (Glass)", "trg", "Red Wine", MenuSection.BAR, 850, DietaryType.BAR),
        MenuItem("rw_tob", "Two Oceans Shiraz/Merlot (Bottle)", "trb", "Red Wine", MenuSection.BAR, 4250, DietaryType.BAR),
        MenuItem("rw_mrg", "Mateus Rose (Glass)", "mrog", "Red Wine", MenuSection.BAR, 850, DietaryType.BAR),
        MenuItem("rw_mrb", "Mateus Rose (Bottle)", "mrb", "Red Wine", MenuSection.BAR, 4250, DietaryType.BAR),

        // === WHITE WINE (GLASS / BOTTLE) ===
        MenuItem("ww_jcg", "Jacob's Creek Chardonnay (Glass)", "jwg", "White Wine", MenuSection.BAR, 850, DietaryType.BAR),
        MenuItem("ww_jcb", "Jacob's Creek Chardonnay (Bottle)", "jwb", "White Wine", MenuSection.BAR, 4250, DietaryType.BAR),
        MenuItem("ww_tog", "Two Oceans Chardonnay (Glass)", "twg", "White Wine", MenuSection.BAR, 850, DietaryType.BAR),
        MenuItem("ww_tob", "Two Oceans Chardonnay (Bottle)", "twb", "White Wine", MenuSection.BAR, 4250, DietaryType.BAR)
    )
}
