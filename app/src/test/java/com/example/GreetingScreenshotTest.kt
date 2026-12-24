package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.EflUiState
import com.example.ui.screens.HomeScreen
import com.example.data.model.*
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test fun seasonPreview() {
    composeTestRule.setContent { MyApplicationTheme(darkTheme = false) {
        HomeScreen("5", EflUiState(lastUpdated = 1798142400000L), "", {}, {})
    } }
    composeTestRule.onRoot().captureRoboImage(filePath = "build/screens/season.png")
  }
  @Test fun archivePreview() {
    val a = Team("a", short_name = "Orion", collectionId = "t", crest_text = "ORI")
    val b = Team("b", short_name = "Atlas", collectionId = "t", crest_text = "ATL")
    val state = EflUiState(teams = listOf(a, b), lastUpdated = 1798142400000L,
        fixtures = listOf(Fixture("f", listOf("a"), listOf("b"), "Final", "2026-05-16 10:00:00.000Z")),
        results = listOf(Result("r", listOf("f"), 2.0, null, 1.0, null)),
        standings = listOf(StandingRow(a, played = 1, pts = 3, gd = 1), StandingRow(b, played = 1, gd = -1)))
    composeTestRule.setContent { MyApplicationTheme(darkTheme = true) {
        HomeScreen("4", state, "", {}, {})
    } }
    composeTestRule.onRoot().captureRoboImage(filePath = "build/screens/archive.png")
  }
}
