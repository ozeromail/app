package com.ozeromail.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Gestures on the list as a whole: pull, tabs, choosing, opening a letter and coming back. */
@RunWith(AndroidJUnit4::class)
class ListTest : TestMail() {
    @Test
    fun pullChecksAndLeavesTheRowsInPlace() {
        val (a) = letters()
        film("pull", every = 3) {
            track("a", text(a))
            track("checking", hasText(CHECKING))
            frame()
            val row = last("a")!!
            drag(row.at(0.5f), Offset(screen.width * 0.5f, row.center.y + screen.height * 0.3f), ms = 500)
            frames(10)
            // The system's spinner comes down over the list; the rows stay where they are.
            up()
            val checking = until(120) { last("checking") != null }
            frames(30)
            val moved = frames.maxOf { abs((it.at["a"]?.top ?: row.top) - row.top) }
            assertTrue("the rows moved with the pull ($moved px)", moved < 1f)
            assertTrue("the pull did not say it checks", checking)
        }
    }

    @Test
    fun aPullOnAnEmptyFolderChecks() {
        rule.onNode(hasContentDescription("Accounts")).performClick()
        // The folders may be there before the sheet is laid out: wait until it has come up.
        var at = -1f
        waitFor {
            val top = if (has(hasText("Other folders"))) bounds(hasText("Other folders")).top else 0f
            (top > 0f && top == at).also { at = top }
        }
        // The test account has more folders of its own than show before any is pinned.
        rule.onNode(hasText("Other folders")).apply { runCatching { performScrollTo() } }.performClick()
        waitFor { has(hasText("Empty")) }
        rule.onNode(hasText("Empty")).apply { runCatching { performScrollTo() } }.performClick()
        waitFor { has(hasText("Nothing here")) }
        film("empty-pull", every = 4) {
            track("checking", hasText(CHECKING))
            frames(30)
            val dp = rule.density.density
            val from = Offset(screen.width / 2, screen.height * 0.4f)
            // Taps and a short pull are not a check.
            repeat(3) {
                down(from)
                frames(3)
                up()
                frames(20)
            }
            swipe(from, Offset(from.x, from.y + 30 * dp), ms = 200)
            frames(60)
            assertTrue("a tap or a short pull started a check", frames.none { it.at["checking"] != null })
            swipe(from, Offset(from.x, from.y + 250 * dp), ms = 500)
            assertTrue("a pull on an empty folder did not say it checks", until(120) { last("checking") != null })
        }
    }

    @Test
    fun tabDragSwitchesTab() {
        val (a) = letters()
        val people = bounds(hasText("People"))
        val notifications = bounds(hasText("Notifications"))
        film("tab-drag") {
            track("a", text(a))
            track("notice", text("Notice 1:"))
            frame()
            swipe(people.center, notifications.center, ms = 250)
            val switched = until(120) { last("notice")?.let { abs(it.left) < 1f } == true }
            frames(20)
            assertTrue("Notifications did not come in", switched)
            // As the finger lets go the rows go on from where they were.
            assertEquals(emptyList<String>(), jumps("notice", jerk = 60f))
            assertEquals(emptyList<String>(), blinks("a"))
        }
    }

    @Test
    fun tabTapSwitchesTabAndBack() {
        val (a) = letters()
        film("tab-tap") {
            track("a", text(a))
            track("digest", text("Digest 1:"))
            frame()
            rule.onNode(hasText("Newsletters")).performClick()
            val there = until(120) { last("digest")?.let { abs(it.left) < 1f } == true && last("a") == null }
            frames(10)
            rule.onNode(hasText("People")).performClick()
            val back = until(120) { last("a")?.let { abs(it.left) < 1f } == true && last("digest") == null }
            frames(10)
            assertTrue("Newsletters did not come in", there)
            assertTrue("People did not come back", back)
            // The page left goes on from the list's rows in the same frame.
            assertEquals(emptyList<String>(), blinks("a") + blinks("digest"))
        }
    }

    @Test
    fun holdAndDrawChoosesRows() {
        val (a, b, c) = letters()
        film("choose") {
            track("a", text(a))
            track("b", text(b))
            track("c", text(c))
            frame()
            val from = last("a")!!.at(0.5f)
            down(from)
            // Held still past the hold time, on the clock the gesture reads.
            frames(40)
            Thread.sleep(600)
            frames(4)
            val to = last("c")!!.at(0.5f)
            for (step in 1..15) moveTo(Offset(from.x, from.y + (to.y - from.y) * step / 15))
            frames(10)
            up()
            frames(30)
            assertTrue("three rows are not chosen", has(hasText("3 selected")))
            back()
            frames(40)
        }
    }

    @Test
    fun openALetterAndComeBack() {
        val (a) = letters()
        film("open-back") {
            track("a", text(a))
            track("back", hasContentDescription("Back"))
            frame()
            val row = last("a")!!
            down(row.at(0.5f))
            up()
            val open = until(120) { last("back")?.let { it.left < screen.width * 0.1f } == true }
            frames(20)
            back()
            val returned = until(120) { last("a")?.let { abs(it.left) < 1f } == true }
            frames(10)
            assertTrue("the letter did not open", open)
            assertTrue("the list did not come back", returned)
        }
    }

    @Test
    fun scrollToEndsStaysSteady() {
        val (a) = letters()
        film("list-ends", every = 6) {
            track("first", text(a))
            track("end", text("Message 1"))
            track("tabs", hasText("People"))
            frame()
            val mid = screen.width * 0.5f
            val low = Offset(mid, screen.height * 0.7f)
            val high = Offset(mid, screen.height * 0.25f)
            var reachedEnd = false
            for (step in 0 until 20) {
                val before = last("end")?.top
                swipe(low, high, ms = 180)
                frames(25)
                val now = last("end")?.top
                if (before != null && now != null && abs(now - before) < 1f) {
                    reachedEnd = true
                    break
                }
            }
            assertTrue("did not reach the end of the list", reachedEnd)
            assertTrue("the tabs stayed readable while tucked away", last("tabs") == null)
            val endTop = last("end")!!.top
            val atEnd = frames.size
            swipe(low, high, ms = 180)
            frames(30)
            val moved = frames.drop(atEnd).maxOf { abs((it.at["end"]?.top ?: endTop) - endTop) }
            assertTrue("the last row moved past the bottom ($moved px)", moved < 1f)
            assertEquals(emptyList<String>(), blinks("end"))

            var reachedTop = false
            for (step in 0 until 20) {
                val before = last("first")?.top
                swipe(high, low, ms = 180)
                frames(25)
                val now = last("first")?.top
                if (before != null && now != null && abs(now - before) < 1f) {
                    reachedTop = true
                    break
                }
            }
            assertTrue("did not return to the top of the list", reachedTop)
            assertTrue("the tabs did not return at the top", until(30) { last("tabs") != null })
            val firstTop = last("first")!!.top
            val atTop = frames.size
            swipe(Offset(mid, screen.height * 0.3f), Offset(mid, screen.height * 0.8f), ms = 80)
            frames(30)
            val movedTop = frames.drop(atTop).maxOf { abs((it.at["first"]?.top ?: firstTop) - firstTop) }
            assertTrue("the first row moved past the top ($movedTop px)", movedTop < 1f)
            assertEquals(emptyList<String>(), blinks("first"))
        }
    }

    @Test
    fun messageScrollToEndKeepsThePageSteady() {
        rule.onNode(text("People 23:")).performClick()
        waitFor { has(hasContentDescription("Back")) && has(text("End of\u00A0letter 23.")) }
        var backAt = -1f
        waitFor {
            val left = bounds(hasContentDescription("Back")).left
            (left < screen.width * 0.1f && left == backAt).also { backAt = left }
        }
        film("message-ends", every = 6) {
            track("body", text("End of\u00A0letter 23."))
            track("reply", hasContentDescription("Reply"))
            frame()
            val dp = rule.density.density
            val mid = screen.width * 0.5f
            val low = Offset(mid, screen.height * 0.7f)
            val high = Offset(mid, screen.height * 0.25f)
            var reachedEnd = false
            for (step in 0 until 30) {
                val before = last("body")?.bottom
                swipe(low, high, ms = 180)
                frames(25)
                val now = last("body")?.bottom
                if (before != null && now != null && abs(now - before) < 1f) {
                    reachedEnd = true
                    break
                }
            }
            assertTrue("did not reach the end of the message", reachedEnd)
            assertTrue("the bar did not come back at the end", until(40) { last("reply") != null })

            // Hide the bar near the bottom with no fling velocity: the page must stay put.
            val center = Offset(mid, screen.height * 0.5f)
            drag(center, Offset(mid, center.y + 60 * dp), ms = 200)
            frames(5)
            up()
            frames(2)
            drag(center, Offset(mid, center.y - 30 * dp), ms = 250)
            frames(5)
            up()
            val beforeHide = last("body")!!.bottom
            val hideStart = frames.size
            assertTrue("the bar did not hide while scrolling down", until(30) { last("reply") == null })
            frames(20)
            val hideMoved = frames.drop(hideStart).maxOf { abs((it.at["body"]?.bottom ?: beforeHide) - beforeHide) }
            assertTrue("the message moved when the bar hid ($hideMoved px)", hideMoved < 1f)

            drag(low, Offset(mid, low.y - 120 * dp), ms = 200)
            frames(5)
            up()
            assertTrue("the bar did not return at the bottom", until(40) { last("reply") != null })
            val endBottom = last("body")!!.bottom
            val atEnd = frames.size
            drag(low, Offset(mid, low.y - 100 * dp), ms = 200)
            frames(5)
            up()
            frames(30)
            val moved = frames.drop(atEnd).maxOf { abs((it.at["body"]?.bottom ?: endBottom) - endBottom) }
            assertTrue("the message moved past the bottom ($moved px)", moved < 1f)
            assertTrue("the bar disappeared at the bottom", frames.drop(atEnd).all { it.at["reply"] != null })

            var reachedTop = false
            for (step in 0 until 30) {
                val before = last("body")?.top
                swipe(high, low, ms = 180)
                frames(25)
                val now = last("body")?.top
                if (before != null && now != null && abs(now - before) < 1f) {
                    reachedTop = true
                    break
                }
            }
            assertTrue("did not return to the top of the message", reachedTop)
            assertTrue("the bar did not return at the top", until(40) { last("reply") != null })
            val topAt = last("body")!!.top
            val atTop = frames.size
            drag(high, Offset(mid, high.y + 100 * dp), ms = 200)
            frames(5)
            up()
            frames(30)
            val movedTop = frames.drop(atTop).maxOf { abs((it.at["body"]?.top ?: topAt) - topAt) }
            assertTrue("the message moved past the top ($movedTop px)", movedTop < 1f)
            assertTrue("the bar disappeared at the top", frames.drop(atTop).all { it.at["reply"] != null })
        }
    }

    companion object {
        /** What the line over the dock says while a pull's check runs. */
        val CHECKING: String get() = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.status_checking)
    }
}
