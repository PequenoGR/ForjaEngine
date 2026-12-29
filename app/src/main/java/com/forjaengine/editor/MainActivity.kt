package com.forjaengine.editor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.forjaengine.editor.core.describeBuild
import com.forjaengine.editor.projects.ForjaApp
import com.forjaengine.editor.ui.theme.ForjaTheme
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val projectsDir = remember(context) { File(context.filesDir, "forja-projects") }
            val footerText = describeBuild(
                template = stringResource(R.string.about_build_info),
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                phase = 2,
            )
            ForjaTheme {
                ForjaApp(
                    projectsDir = projectsDir,
                    footerText = footerText,
                )
            }
        }
    }
}
