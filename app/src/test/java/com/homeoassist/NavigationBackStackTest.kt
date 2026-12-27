package com.homeoassist

import com.homeoassist.ui.NavigationBackStack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationBackStackTest {
    @Test
    fun backReturnsToThePreviousScreen() {
        val stack = NavigationBackStack("home")
            .push("patients")
            .push("patient detail")

        assertEquals("patient detail", stack.current)
        assertEquals("patients", stack.pop().current)
        assertEquals("home", stack.pop().pop().current)
    }

    @Test
    fun backAtHomeKeepsTheRootScreen() {
        val stack = NavigationBackStack("home")

        assertFalse(stack.canGoBack)
        assertEquals("home", stack.pop().current)
        assertEquals(1, stack.pop().entries.size)
    }

    @Test
    fun replacingTheCurrentScreenDoesNotAddAnotherBackEntry() {
        val stack = NavigationBackStack("home")
            .push("add patient")
            .replaceCurrent("patient detail")

        assertTrue(stack.canGoBack)
        assertEquals("patient detail", stack.current)
        assertEquals("home", stack.pop().current)
        assertEquals(2, stack.entries.size)
    }
}
