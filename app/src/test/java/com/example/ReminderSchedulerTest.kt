package com.example

import com.example.data.preferences.ReminderSettings
import com.example.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.util.Calendar

class ReminderSchedulerTest {

    @Test
    fun waterScheduleStopsAt8Pm() {
        val settings = ReminderSettings()
        val at745Pm = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 19, 45, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextAt8Pm = ReminderScheduler.nextWaterTriggerMillis(at745Pm, settings)
        assertNotNull(nextAt8Pm)
        val cal1 = Calendar.getInstance().apply { timeInMillis = nextAt8Pm!! }
        assertEquals(20, cal1.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal1.get(Calendar.MINUTE))

        val at805Pm = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 20, 5, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextTomorrow = ReminderScheduler.nextWaterTriggerMillis(at805Pm, settings)
        assertNotNull(nextTomorrow)
        val cal2 = Calendar.getInstance().apply { timeInMillis = nextTomorrow!! }
        assertEquals(5, cal2.get(Calendar.DAY_OF_MONTH))
        assertEquals(7, cal2.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal2.get(Calendar.MINUTE))
    }

    @Test
    fun dietScheduleCoversEveryTwoHours7AmTo7Pm() {
        val slots = ReminderScheduler.dietSlotHours(ReminderSettings())
        assertEquals(listOf(7, 9, 11, 13, 15, 17, 19), slots)
    }

    @Test
    fun gymScheduleCoversMorningAndEveningSlots() {
        val settings = ReminderSettings()
        val at915Am = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 9, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextGym = ReminderScheduler.nextGymTriggerMillis(at915Am, settings)
        assertNotNull(nextGym)
        val cal = Calendar.getInstance().apply { timeInMillis = nextGym!! }
        assertEquals(16, cal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun feeScheduleTriggers1stTo5thWhenUnpaidAndNextMonthWhenPaid() {
        val settings = ReminderSettings(feeReminderHour = 9)
        val dec4Morning = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val unpaidTrigger = ReminderScheduler.nextFeeTriggerMillis(dec4Morning, settings, isCurrentMonthFeePaid = false)
        assertNotNull(unpaidTrigger)
        val unpaidCal = Calendar.getInstance().apply { timeInMillis = unpaidTrigger!! }
        assertEquals(Calendar.DECEMBER, unpaidCal.get(Calendar.MONTH))
        assertEquals(4, unpaidCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, unpaidCal.get(Calendar.HOUR_OF_DAY))

        val paidTrigger = ReminderScheduler.nextFeeTriggerMillis(dec4Morning, settings, isCurrentMonthFeePaid = true)
        assertNotNull(paidTrigger)
        val paidCal = Calendar.getInstance().apply { timeInMillis = paidTrigger!! }
        assertEquals(Calendar.JANUARY, paidCal.get(Calendar.MONTH))
        assertEquals(1, paidCal.get(Calendar.DAY_OF_MONTH))
    }
}
