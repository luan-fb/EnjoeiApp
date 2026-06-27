package com.luan.enjoeitest.core.common

import java.text.Normalizer

fun String.normalizeForSearch(): String =
    Normalizer.normalize(this.lowercase(), Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
