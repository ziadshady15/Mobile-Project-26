package com.example.mobile_project

class ContactValidator {

    private val emailRegex = Regex(
        "[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+"
    )

    // At least 2 characters that are not spaces
    fun isValidName(name: String): Boolean {
        return name.replace(" ", "").length >= 2
    }

    // Egyptian mobile number: 01XXXXXXXXX (11 digits), spaces are allowed
    fun isValidPhone(phone: String): Boolean {
        val digits = cleanPhone(phone)
        return digits.length == 11 && digits.startsWith("01") && digits.all { it.isDigit() }
    }

    // Email is optional: empty is OK, otherwise it must look like an email address
    fun isValidEmail(email: String): Boolean {
        return email.isEmpty() || emailRegex.matches(email)
    }

    // "010 1234 5678" -> "01012345678" (saved without spaces)
    fun cleanPhone(phone: String): String {
        return phone.replace(" ", "")
    }
}
