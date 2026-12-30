package com.example.ruangku

import com.example.ruangku.utils.ValidationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ValidationUtilsTest {

    private fun jakartaMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long {
        return Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta")).apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
        }.timeInMillis
    }

    @Test
    fun nameValidation_acceptsValidAndRejectsInvalid() {
        assertNull(ValidationUtils.validateName("Nur Aini"))
        assertNull(ValidationUtils.validateName("Muhammad Ali"))
        assertNull(ValidationUtils.validateName("Siti Nur-Aini"))

        assertNotNull(ValidationUtils.validateName(""))
        assertNotNull(ValidationUtils.validateName("   "))
        assertNotNull(ValidationUtils.validateName("."))
        assertNotNull(ValidationUtils.validateName(","))
        assertNotNull(ValidationUtils.validateName("..."))
        assertNotNull(ValidationUtils.validateName("12345"))
        assertNotNull(ValidationUtils.validateName("@#$%"))
        assertNotNull(ValidationUtils.validateName("A1"))
    }

    @Test
    fun umyEmailValidation_acceptsOnlyUmyDomain() {
        assertNull(ValidationUtils.validateUmyEmail("udin@mail.umy.ac.id"))
        assertNull(ValidationUtils.validateUmyEmail("mahasiswa@umy.ac.id"))
        assertNull(ValidationUtils.validateUmyEmail("dosen@umy.ac.id"))
        assertNull(ValidationUtils.validateUmyEmail("organisasi@umy.ac.id"))

        assertNotNull(ValidationUtils.validateUmyEmail("user@gmail.com"))
        assertNotNull(ValidationUtils.validateUmyEmail("user@yahoo.com"))
        assertNotNull(ValidationUtils.validateUmyEmail("user@umy.ac.id.com"))
        assertNotNull(ValidationUtils.validateUmyEmail("user@fakeumy.ac.id"))
        assertNotNull(ValidationUtils.validateUmyEmail("@umy.ac.id"))
        assertNotNull(ValidationUtils.validateUmyEmail("user"))
        assertNotNull(ValidationUtils.validateUmyEmail(""))
    }

    @Test
    fun roomCapacityValidation_enforces1To300Integer() {
        assertNull(ValidationUtils.validateRoomCapacity("1"))
        assertNull(ValidationUtils.validateRoomCapacity("100"))
        assertNull(ValidationUtils.validateRoomCapacity("300"))

        assertNotNull(ValidationUtils.validateRoomCapacity(""))
        assertNotNull(ValidationUtils.validateRoomCapacity("0"))
        assertNotNull(ValidationUtils.validateRoomCapacity("-1"))
        assertNotNull(ValidationUtils.validateRoomCapacity("301"))
        assertNotNull(ValidationUtils.validateRoomCapacity("500"))
        assertNotNull(ValidationUtils.validateRoomCapacity("10.5"))
        assertNotNull(ValidationUtils.validateRoomCapacity("abc"))
    }

    @Test
    fun bookingDateAndTime_enforcesDynamicYearCampusHoursAndMaxDuration() {
        val ref2027 = jakartaMillis(2027, 1, 15, 8, 0)
        assertEquals(2027, ValidationUtils.getJakartaCurrentYear(ref2027))

        assertNull(ValidationUtils.validateBookingDate("2027-01-15", ref2027))
        assertNull(ValidationUtils.validateBookingDate("2027-01-16", ref2027))
        assertNotNull(ValidationUtils.validateBookingDate("2027-01-14", ref2027))
        assertNotNull(ValidationUtils.validateBookingDate("2026-01-15", ref2027))
        assertNotNull(ValidationUtils.validateBookingDate("2028-01-15", ref2027))
        assertNotNull(ValidationUtils.validateBookingDate("900000-01-15", ref2027))

        // Pergantian tahun otomatis ke 2028
        val ref2028 = jakartaMillis(2028, 1, 2, 8, 0)
        assertEquals(2028, ValidationUtils.getJakartaCurrentYear(ref2028))
        assertNull(ValidationUtils.validateBookingDate("2028-01-10", ref2028))
        assertNotNull(ValidationUtils.validateBookingDate("2027-01-10", ref2028))

        // Jam peminjaman 07:00 - 19:00 WIB (tanpa batas 3 jam, maks pukul 19:00)
        assertNull(ValidationUtils.validateBookingTimeRange("2027-01-16", "07:00", "09:00", ref2027))
        assertNull(ValidationUtils.validateBookingTimeRange("2027-01-16", "08:00", "13:00", ref2027))
        assertNull(ValidationUtils.validateBookingTimeRange("2027-01-16", "17:00", "19:00", ref2027))

        assertNotNull(ValidationUtils.validateBookingTimeRange("2027-01-16", "06:00", "08:00", ref2027))
        assertNotNull(ValidationUtils.validateBookingTimeRange("2027-01-16", "18:00", "20:00", ref2027))
        assertNotNull(ValidationUtils.validateBookingTimeRange("2027-01-16", "10:00", "10:00", ref2027))
        assertNotNull(ValidationUtils.validateBookingTimeRange("2027-01-16", "12:00", "10:00", ref2027))
        assertNotNull(ValidationUtils.validateBookingTimeRange("2027-01-15", "07:00", "09:00", ref2027))
    }

    @Test
    fun activityNameAndPurpose_rejectNumbersOnly() {
        assertNull(ValidationUtils.validateActivityName("Praktikum Web Service 2"))
        assertNotNull(ValidationUtils.validateActivityName("99999"))
        assertNotNull(ValidationUtils.validateActivityName("..."))
        assertNotNull(ValidationUtils.validateActivityName(""))

        assertNull(ValidationUtils.validatePurpose("Rapat Himpunan 2026"))
        assertNotNull(ValidationUtils.validatePurpose("99999"))
        assertNotNull(ValidationUtils.validatePurpose("..."))
    }
}
