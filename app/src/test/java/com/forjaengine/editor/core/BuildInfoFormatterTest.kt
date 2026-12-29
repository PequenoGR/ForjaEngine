package com.forjaengine.editor.core

import org.testng.Assert.assertEquals
import org.testng.annotations.Test

class BuildInfoFormatterTest {

    @Test
    fun formatsVersionBuildAndPhaseInOrder() {
        val template = "ForjaEngine %1\$s (build %2\$d) - fase %3\$d"

        val actual = describeBuild(
            template = template,
            versionName = "0.1.0-fase0",
            versionCode = 1,
            phase = 0,
        )

        assertEquals(actual, "ForjaEngine 0.1.0-fase0 (build 1) - fase 0")
    }

    @Test
    fun keepsLiteralPercentSigns() {
        val template = "%1\$s 100%% %2\$d %3\$d"

        val actual = describeBuild(
            template = template,
            versionName = "0.1.0",
            versionCode = 7,
            phase = 2,
        )

        assertEquals(actual, "0.1.0 100% 7 2")
    }
}
