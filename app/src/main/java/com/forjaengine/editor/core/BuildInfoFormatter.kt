package com.forjaengine.editor.core

import java.util.Locale

fun describeBuild(
    template: String,
    versionName: String,
    versionCode: Int,
    phase: Int,
): String = String.format(Locale.ROOT, template, versionName, versionCode, phase)
