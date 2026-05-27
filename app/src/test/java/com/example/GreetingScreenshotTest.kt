package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.database.FeedPostEntity
import com.example.ui.screens.FeedPostCard
import com.example.ui.theme.MyApplicationTheme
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

  @Test
  fun greeting_screenshot() {
    val mockPost = FeedPostEntity(
        id = 999,
        authorId = "sarah_jenkins",
        authorName = "Sarah Jenkins",
        authorHeadline = "Principal Cryptographic Architect",
        authorAvatarColor = "#00D28A",
        content = "Secure communication completed successfully. Quantum resistant locks online.",
        likesCount = 10,
        commentCount = 2
    )
    composeTestRule.setContent {
      MyApplicationTheme {
        FeedPostCard(post = mockPost, onLikeClicked = {})
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
