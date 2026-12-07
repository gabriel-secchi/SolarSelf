package com.gma.solarself.tests.viewModel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.gma.solarself.objects.getInitialDate
import com.gma.solarself.utils.currentDay
import com.gma.solarself.utils.currentDayAndMonth
import com.gma.solarself.utils.toCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import java.util.Calendar
import kotlin.test.Test
import kotlin.test.assertEquals

@ExperimentalCoroutinesApi
class DateUtilsTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `date utils to calendar test`() {
        // Run
        val dateCalendar = getInitialDate().toCalendar()

        // Assert
        assertEquals(2025, dateCalendar.get(Calendar.YEAR))
        assertEquals(6, dateCalendar.get(Calendar.MONTH))
        assertEquals(1, dateCalendar.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `date utils current day test`() {
        // Run
        val day = getInitialDate().currentDay()

        // Assert
        assertEquals(1, day)
    }

    @Test
    fun `date utils current day and month test`() {
        // Run
        val dayAndMonth = getInitialDate().currentDayAndMonth()

        // Assert
        assertEquals("01/07", dayAndMonth)
    }


}