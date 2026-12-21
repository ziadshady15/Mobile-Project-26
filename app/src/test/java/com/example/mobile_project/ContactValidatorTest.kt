package com.example.mobile_project

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ContactValidatorTest {
    private lateinit var validator: ContactValidator

    @Before
    fun setUp() {
        validator = ContactValidator()
    }

    @Test
    fun `name with 2 letters or more is valid`() {
        assertTrue(validator.isValidName("Ahmed"))
        assertTrue(validator.isValidName("Al"))
    }

    @Test
    fun `empty or 1 letter name is invalid`() {
        assertFalse(validator.isValidName(""))
        assertFalse(validator.isValidName("A"))
        assertFalse(validator.isValidName("  A  "))
    }

    @Test
    fun `egyptian phone with 11 digits is valid`() {
        assertTrue(validator.isValidPhone("01012345678"))
        assertTrue(validator.isValidPhone("010 1234 5678"))
    }

    @Test
    fun `wrong phone numbers are invalid`() {
        assertFalse(validator.isValidPhone("0101234567"))   // 10 digits
        assertFalse(validator.isValidPhone("02012345678"))  // does not start with 01
        assertFalse(validator.isValidPhone("0101234567a"))  // letter
        assertFalse(validator.isValidPhone(""))
    }

    @Test
    fun `cleanPhone removes spaces`() {
        assertEquals("01012345678", validator.cleanPhone("010 1234 5678"))
    }

    @Test
    fun `empty email is allowed`() {
        assertTrue(validator.isValidEmail(""))
    }

    @Test
    fun `correct email is valid`() {
        assertTrue(validator.isValidEmail("ahmed@example.com"))
        assertTrue(validator.isValidEmail("mona.hassan@gmail.com"))
    }

    @Test
    fun `wrong email is invalid`() {
        assertFalse(validator.isValidEmail("ahmed"))
        assertFalse(validator.isValidEmail("ahmed@"))
        assertFalse(validator.isValidEmail("ahmed@example"))
        assertFalse(validator.isValidEmail("@example.com"))
    }
}


