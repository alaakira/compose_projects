package com.alaaibrahim.composeprojects

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alaaibrahim.composeprojects.material3.MyTopBarScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TestingTopBarScreen {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun testAppBarTitle(){
        composeRule.setContent {
            MyTopBarScreen()
        }
        composeRule.onNodeWithText("My App Bar Title")
            .assertExists()
    }

    @Test
    fun testItemsClick(){
        composeRule.setContent {
            MyTopBarScreen()
        }
        composeRule.onNodeWithText("Item: 1")
            .assertExists()
    }
}