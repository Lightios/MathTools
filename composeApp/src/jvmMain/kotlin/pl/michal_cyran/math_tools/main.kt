package pl.michal_cyran.math_tools

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import pl.michal_cyran.math_tools.resource.DoubleShiftDetector
import pl.michal_cyran.math_tools.resource.ResourceRepository
import pl.michal_cyran.math_tools.resource.ResourceSearchAction
import pl.michal_cyran.math_tools.resource.ResourceSearchRoot
import pl.michal_cyran.math_tools.resource.ResourceSearchViewModel
import pl.michal_cyran.website.ui.theme.AppThemeM3

fun main() = application {
    val viewModel = remember { ResourceSearchViewModel(ResourceRepository()) }
    val doubleShiftDetector = remember {
        DoubleShiftDetector { viewModel.onAction(ResourceSearchAction.OnToggle) }
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "MathTools",
        state = WindowState(
            width = 700.dp,
            height = 800.dp,
        ),
        onPreviewKeyEvent = doubleShiftDetector::onKeyEvent,
    ) {
        AppThemeM3(darkTheme = true) {
            ResourceSearchRoot(viewModel) {
                MainScreen()
            } // last = drawn on top
//            MainScreen()
        }
    }
}