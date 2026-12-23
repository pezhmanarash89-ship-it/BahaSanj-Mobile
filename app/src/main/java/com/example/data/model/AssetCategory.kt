package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AssetCategory(
    val id: String,
    val titleFa: String,
    val defaultUnit: String,
    val unitOptions: List<String>,
    val sourceOptions: List<String>,
    @DrawableRes val thumbnailRes: Int? = null
) {
    REAL_ESTATE(
        id = "REAL_ESTATE",
        titleFa = "املاک",
        defaultUnit = "میلیارد تومان",
        unitOptions = listOf("میلیارد تومان", "میلیون تومان", "میلیون تومان/متر"),
        sourceOptions = listOf("مشاور املاک", "ثبت دستی", "دیوار / آگهی", "کارشناس رسمی"),
        thumbnailRes = R.drawable.img_real_estate_1798012513081
    ),
    CAR(
        id = "CAR",
        titleFa = "خودرو",
        defaultUnit = "میلیون تومان",
        unitOptions = listOf("میلیون تومان", "میلیارد تومان"),
        sourceOptions = listOf("بازار آزاد", "نمایندگی", "ثبت دستی", "سایت مرجع"),
        thumbnailRes = R.drawable.img_car_1798012514421
    ),
    GOLD(
        id = "GOLD",
        titleFa = "طلا",
        defaultUnit = "میلیون تومان",
        unitOptions = listOf("میلیون تومان", "تومان/گرم", "دلار/اونس"),
        sourceOptions = listOf("اتحادیه طلا", "بازار آزاد", "ثبت دستی", "سایت مرجع"),
        thumbnailRes = R.drawable.img_gold_1798012514079
    ),
    CURRENCY(
        id = "CURRENCY",
        titleFa = "ارز",
        defaultUnit = "هزار تومان",
        unitOptions = listOf("هزار تومان", "تومان", "ریال"),
        sourceOptions = listOf("بازار آزاد", "مرکز مبادله", "صرافی", "ثبت دستی"),
        thumbnailRes = R.drawable.img_currency_1798012514857
    ),
    INDICATOR(
        id = "INDICATOR",
        titleFa = "شاخص‌ها",
        defaultUnit = "واحد",
        unitOptions = listOf("واحد", "درصد", "میلیون واحد", "شاخص"),
        sourceOptions = listOf("سازمان بورس", "بانک مرکزی", "مرکز آمار", "ثبت دستی"),
        thumbnailRes = null
    ),
    OTHER(
        id = "OTHER",
        titleFa = "سایر",
        defaultUnit = "میلیون تومان",
        unitOptions = listOf("میلیون تومان", "میلیارد تومان", "تومان", "دلار", "واحد"),
        sourceOptions = listOf("ثبت دستی", "فروشگاه", "تأمین‌کننده", "سایت مرجع"),
        thumbnailRes = null
    );

    companion object {
        fun fromId(id: String): AssetCategory = entries.firstOrNull { it.id == id } ?: REAL_ESTATE
    }
}
