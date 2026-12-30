package com.example.model

object GarrisonMenuCatalog {
    val DEFAULT_ITEMS: List<MenuItem> = GarrisonFoodMenu.ITEMS + GarrisonBarMenu.ITEMS

    // High-frequency lounge favorites for 1-tap fast ordering bar
    val QUICK_FAVORITE_IDS: List<String> = listOf(
        "f_ind_nb", "f_ind_ng", "f_ind_pm", "f_ind_ctm", "f_ind_dt",
        "f_stn_bbqw", "f_stv_bp", "br_kf6", "br_kf3", "wh_bl",
        "mk_vm", "lc_liit", "bv_wat", "bv_cok", "bv_rb"
    )
}
