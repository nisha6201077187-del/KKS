package com.example.model

object GarrisonFoodMenu {
    val ITEMS: List<MenuItem> = listOf(
        // === SOUP ===
        MenuItem("f_soup_cm", "Cream Soup (Mushroom)", "csm", "Soup", MenuSection.FOOD, 292, DietaryType.VEG),
        MenuItem("f_soup_cc", "Cream Soup (Chicken)", "csc", "Soup", MenuSection.FOOD, 329, DietaryType.NON_VEG),
        MenuItem("f_soup_scv", "Sweet Corn Soup (Veg)", "scv", "Soup", MenuSection.FOOD, 292, DietaryType.VEG),
        MenuItem("f_soup_scc", "Sweet Corn Soup (Chicken)", "scc", "Soup", MenuSection.FOOD, 329, DietaryType.NON_VEG),
        MenuItem("f_soup_tyv", "Tom Yum Soup (Veg)", "tyv", "Soup", MenuSection.FOOD, 295, DietaryType.VEG),
        MenuItem("f_soup_tyc", "Tom Yum Soup (Chicken)", "tyc", "Soup", MenuSection.FOOD, 329, DietaryType.NON_VEG),

        // === SALAD ===
        MenuItem("f_sal_grk", "Greek Salad", "gs", "Salad", MenuSection.FOOD, 400, DietaryType.VEG),
        MenuItem("f_sal_csv", "Caesar Salad (Veg)", "csv", "Salad", MenuSection.FOOD, 400, DietaryType.VEG),
        MenuItem("f_sal_csn", "Caesar Salad (Non-Veg)", "csn", "Salad", MenuSection.FOOD, 550, DietaryType.NON_VEG),

        // === SANDWICH & TOAST ===
        MenuItem("f_snd_rc", "Red Chilli Cheese Toast", "rcct", "Sandwich / Toast", MenuSection.FOOD, 299, DietaryType.VEG),
        MenuItem("f_snd_vg", "Veg Grilled Sandwich", "vgs", "Sandwich / Toast", MenuSection.FOOD, 320, DietaryType.VEG),
        MenuItem("f_snd_cg", "Chicken Grilled Sandwich", "cgs", "Sandwich / Toast", MenuSection.FOOD, 420, DietaryType.NON_VEG),

        // === STARTERS (VEG) ===
        MenuItem("f_stv_hcls", "Honey Chilli Lotus Stem", "hcls", "Starters (Veg)", MenuSection.FOOD, 520, DietaryType.VEG),
        MenuItem("f_stv_kmb", "Kaju Malai Broccoli", "kmb", "Starters (Veg)", MenuSection.FOOD, 475, DietaryType.VEG),
        MenuItem("f_stv_bp", "Bharwan Paneer", "bp", "Starters (Veg)", MenuSection.FOOD, 520, DietaryType.VEG),
        MenuItem("f_stv_cpi", "Cocktail Podi Idly", "cpi", "Starters (Veg)", MenuSection.FOOD, 400, DietaryType.VEG),
        MenuItem("f_stv_ks", "Kalan Sukka", "ks", "Starters (Veg)", MenuSection.FOOD, 475, DietaryType.VEG),
        MenuItem("f_stv_csav", "Corn & Spinach Vol-Au-Vent", "vav", "Starters (Veg)", MenuSection.FOOD, 475, DietaryType.VEG),

        // === STARTERS (NON-VEG) ===
        MenuItem("f_stn_bbqw", "Barbecue Chicken Wings", "bbqw", "Starters (Non-Veg)", MenuSection.FOOD, 490, DietaryType.NON_VEG),
        MenuItem("f_stn_cf", "Chicken Fingers", "cf", "Starters (Non-Veg)", MenuSection.FOOD, 480, DietaryType.NON_VEG),
        MenuItem("f_stn_ab", "Angry Bird", "ab", "Starters (Non-Veg)", MenuSection.FOOD, 520, DietaryType.NON_VEG),
        MenuItem("f_stn_tc", "Teriyaki Chicken", "tc", "Starters (Non-Veg)", MenuSection.FOOD, 520, DietaryType.NON_VEG),
        MenuItem("f_stn_cgr", "Original Chicken Ghee Roast", "cgr", "Starters (Non-Veg)", MenuSection.FOOD, 520, DietaryType.NON_VEG),
        MenuItem("f_stn_ak", "Atishi Kalmi", "ak", "Starters (Non-Veg)", MenuSection.FOOD, 560, DietaryType.NON_VEG),
        MenuItem("f_stn_bkm", "Bhatti Ka Murgh", "bkm", "Starters (Non-Veg)", MenuSection.FOOD, 560, DietaryType.NON_VEG),
        MenuItem("f_stn_ggk", "Gosht Galouti Kebab", "ggk", "Starters (Non-Veg)", MenuSection.FOOD, 620, DietaryType.NON_VEG),
        MenuItem("f_stn_bu", "Beef Uppukari", "bu", "Starters (Non-Veg)", MenuSection.FOOD, 560, DietaryType.NON_VEG),
        MenuItem("f_stn_ccb", "Crispy Chilli Beef", "ccb", "Starters (Non-Veg)", MenuSection.FOOD, 560, DietaryType.NON_VEG),

        // === SEAFOOD STARTERS ===
        MenuItem("f_sf_cff", "Crumb Fried Fish With Tartar Sauce", "cff", "Seafood Starters", MenuSection.FOOD, 560, DietaryType.NON_VEG),
        MenuItem("f_sf_cfc", "Crispy Fried Calamari", "cal", "Seafood Starters", MenuSection.FOOD, 560, DietaryType.NON_VEG),
        MenuItem("f_sf_pmp", "Pachai Masala Prawns", "pmp", "Seafood Starters", MenuSection.FOOD, 690, DietaryType.NON_VEG),
        MenuItem("f_sf_pt", "Prawn Tempura", "pt", "Seafood Starters", MenuSection.FOOD, 690, DietaryType.NON_VEG),

        // === BAO & DUMPLINGS ===
        MenuItem("f_bao_ccd", "Cottage Cheese Dumplings", "ccd", "Bao & Dumplings", MenuSection.FOOD, 480, DietaryType.VEG),
        MenuItem("f_bao_fcd", "Fried Chicken Dumplings", "fcd", "Bao & Dumplings", MenuSection.FOOD, 520, DietaryType.NON_VEG),
        MenuItem("f_bao_smb", "Shiitake Mushroom Bao", "smb", "Bao & Dumplings", MenuSection.FOOD, 520, DietaryType.VEG),
        MenuItem("f_bao_hbb", "Hoisen Beef Bao", "hbb", "Bao & Dumplings", MenuSection.FOOD, 560, DietaryType.NON_VEG),

        // === PIZZA ===
        MenuItem("f_piz_mar", "Margherita (Thin Crust)", "mp", "Pizza", MenuSection.FOOD, 499, DietaryType.VEG),
        MenuItem("f_piz_ct", "Chicken Tikka Pizza (Thin Crust)", "ctp", "Pizza", MenuSection.FOOD, 630, DietaryType.NON_VEG),
        MenuItem("f_piz_cp", "Chicken Pepperoni Pizza (Thin Crust)", "cpp", "Pizza", MenuSection.FOOD, 650, DietaryType.NON_VEG),
        MenuItem("f_piz_cv", "Calzone Pizza Veg", "cpv", "Pizza", MenuSection.FOOD, 550, DietaryType.VEG),
        MenuItem("f_piz_cc", "Calzone Pizza Chicken", "cpc", "Pizza", MenuSection.FOOD, 650, DietaryType.NON_VEG),

        // === BURGER ===
        MenuItem("f_brg_scb", "Smashed Cheese Burger (Beef)", "scb", "Burger", MenuSection.FOOD, 540, DietaryType.NON_VEG),
        MenuItem("f_brg_ncb", "Nashville Chicken Burger", "ncb", "Burger", MenuSection.FOOD, 510, DietaryType.NON_VEG),

        // === PASTA ===
        MenuItem("f_pas_cr", "Chicken Ravioli (Creamy Rosso Sauce)", "cr", "Pasta", MenuSection.FOOD, 575, DietaryType.NON_VEG),
        MenuItem("f_pas_bb", "Beef Bolognese", "bb", "Pasta", MenuSection.FOOD, 625, DietaryType.NON_VEG),
        MenuItem("f_pas_pav", "Penne Arabiatta (Veg)", "pav", "Pasta", MenuSection.FOOD, 450, DietaryType.VEG),
        MenuItem("f_pas_pan", "Penne Arabiatta (Non-Veg)", "pan", "Pasta", MenuSection.FOOD, 525, DietaryType.NON_VEG),
        MenuItem("f_pas_plv", "Penne Alfredo (Veg)", "plv", "Pasta", MenuSection.FOOD, 450, DietaryType.VEG),
        MenuItem("f_pas_pln", "Penne Alfredo (Non-Veg)", "pln", "Pasta", MenuSection.FOOD, 525, DietaryType.NON_VEG),

        // === GRILLS & STEAKS ===
        MenuItem("f_grl_scb", "Smoked Chicken Breast", "scbr", "Grills & Steaks", MenuSection.FOOD, 650, DietaryType.NON_VEG),
        MenuItem("f_grl_gt", "Grilled Tenderloin (Rare/Med/Well)", "gt", "Grills & Steaks", MenuSection.FOOD, 700, DietaryType.NON_VEG),
        MenuItem("f_grl_gs", "Grilled Salmon", "gsal", "Grills & Steaks", MenuSection.FOOD, 1400, DietaryType.NON_VEG),
        MenuItem("f_grl_gtp", "Grilled Tiger Prawns", "gtp", "Grills & Steaks", MenuSection.FOOD, 900, DietaryType.NON_VEG),

        // === INDIAN MAINS ===
        MenuItem("f_ind_np", "Naan (Plain)", "np", "Indian Mains & Breads", MenuSection.FOOD, 100, DietaryType.VEG),
        MenuItem("f_ind_nb", "Naan (Butter)", "nb", "Indian Mains & Breads", MenuSection.FOOD, 115, DietaryType.VEG),
        MenuItem("f_ind_ng", "Naan (Garlic)", "ng", "Indian Mains & Breads", MenuSection.FOOD, 130, DietaryType.VEG),
        MenuItem("f_ind_rt", "Roti", "rt", "Indian Mains & Breads", MenuSection.FOOD, 100, DietaryType.VEG),
        MenuItem("f_ind_dt", "Dal Tadka", "dt", "Indian Mains & Breads", MenuSection.FOOD, 495, DietaryType.VEG),
        MenuItem("f_ind_pm", "Paneer Makhani", "pm", "Indian Mains & Breads", MenuSection.FOOD, 550, DietaryType.VEG),
        MenuItem("f_ind_ctm", "Chicken Tikka Masala", "ctm", "Indian Mains & Breads", MenuSection.FOOD, 590, DietaryType.NON_VEG),
        MenuItem("f_ind_pmm", "Patiala Murgh Masala", "pmm", "Indian Mains & Breads", MenuSection.FOOD, 600, DietaryType.NON_VEG),
        MenuItem("f_ind_bg", "Bhuna Gosht", "bg", "Indian Mains & Breads", MenuSection.FOOD, 720, DietaryType.NON_VEG),

        // === SOUTH INDIAN MAINS ===
        MenuItem("f_si_mfc", "Madras Fish Curry & Steam Rice", "mfc", "South Indian Mains", MenuSection.FOOD, 720, DietaryType.NON_VEG),
        MenuItem("f_si_emk", "Eral Manga Kuzhambu & Steam Rice", "emk", "South Indian Mains", MenuSection.FOOD, 800, DietaryType.NON_VEG),

        // === PAN-ASIAN MAINS ===
        MenuItem("f_pa_tgc", "Thai Green Curry Veg + Jasmine Rice", "tgc", "Pan-Asian Mains", MenuSection.FOOD, 650, DietaryType.VEG),
        MenuItem("f_pa_trc", "Thai Red Curry Chicken + Jasmine Rice", "trc", "Pan-Asian Mains", MenuSection.FOOD, 720, DietaryType.NON_VEG),
        MenuItem("f_pa_ptv", "Pad Thai (Veg)", "ptv", "Pan-Asian Mains", MenuSection.FOOD, 590, DietaryType.VEG),
        MenuItem("f_pa_ptc", "Pad Thai (Chicken)", "ptc", "Pan-Asian Mains", MenuSection.FOOD, 680, DietaryType.NON_VEG),
        MenuItem("f_pa_sfrv", "Stickey Fried Rice (Veg)", "frv", "Pan-Asian Mains", MenuSection.FOOD, 490, DietaryType.VEG),
        MenuItem("f_pa_sfrc", "Stickey Fried Rice (Chicken)", "frc", "Pan-Asian Mains", MenuSection.FOOD, 560, DietaryType.NON_VEG),
        MenuItem("f_pa_sev", "Stir-Fried Exotic Vegetables", "sev", "Pan-Asian Mains", MenuSection.FOOD, 500, DietaryType.VEG),
        MenuItem("f_pa_hbc", "Hot Basil Chicken", "hbc", "Pan-Asian Mains", MenuSection.FOOD, 590, DietaryType.NON_VEG),

        // === BIRYANI ===
        MenuItem("f_bir_kz", "Kozhi Biryani", "kb", "Biryani", MenuSection.FOOD, 490, DietaryType.NON_VEG),
        MenuItem("f_bir_mt", "Mutton Biryani", "mb", "Biryani", MenuSection.FOOD, 620, DietaryType.NON_VEG),

        // === DESSERTS / FINALE ===
        MenuItem("d_tir", "Tiramisu", "tir", "Desserts", MenuSection.DESSERTS, 469, DietaryType.VEG, description = "Contains Kahlua & Bacardi Reserva Ocho"),
        MenuItem("d_rcc", "Raspberry Cheese Cake", "rcc", "Desserts", MenuSection.DESSERTS, 439, DietaryType.VEG),
        MenuItem("d_wb", "Walnut Brownie w/ Vanilla Ice Cream", "wb", "Desserts", MenuSection.DESSERTS, 349, DietaryType.VEG),
        MenuItem("d_tcp", "Tender Coconut Pudding", "tcp", "Desserts", MenuSection.DESSERTS, 420, DietaryType.VEG),
        MenuItem("d_gj", "Gulab Jamun (3 Pcs)", "gj", "Desserts", MenuSection.DESSERTS, 300, DietaryType.VEG)
    )
}
