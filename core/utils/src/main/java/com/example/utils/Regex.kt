package com.example.utils


/**
 * Common, precompiled regexes.
 * Uses Unicode classes to support all locales:
 *  - \p{L}  letters
 *  - \p{N}  numbers
 *  - \p{S}  symbols (currency, math, etc.)
 *  - \p{P}  punctuation
 */
object Regexes {
    /** Digits only (one or more) */
    val DIGITS_ONLY = Regex("""^\d+$""")

    /** Letters only (Unicode) */
    val LETTERS_ONLY = Regex("""^\p{L}+$""")

    /** Letters + digits (Unicode) */
    val ALPHANUM_ONLY = Regex("""^[\p{L}\p{N}]+$""")

    /** Letters + spaces (for names) */
    val LETTERS_SPACES = Regex("""^[\p{L} ]+$""")

    /** Username (common safe set) */
    val USERNAME = Regex("""^[a-zA-Z0-9._-]{3,32}$""")

    /** At least one symbol or punctuation present */
    val HAS_SYMBOL = Regex("""[\p{S}\p{P}]""")

    /** Any whitespace present */
    val HAS_WHITESPACE = Regex("""\s""")

    /** Simple email (good enough for client-side; rely on backend for final validation) */
    val EMAIL_SIMPLE = Regex(
        pattern = """^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    /** E.164-ish phone (8–15 digits, optional leading +, no spaces) */
    val PHONE_E164 = Regex("""^\+?[1-9]\d{7,14}$""")

    /** Hex color (#RGB or #RRGGBB) */
    val HEX_COLOR = Regex("""^#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{6})$""")
}

/** Handy string extensions (fast, allocation-light). */
fun String.hasDigit(): Boolean = any { it.isDigit() }
fun String.hasUpper(): Boolean = any { it.isUpperCase() }
fun String.hasLower(): Boolean = any { it.isLowerCase() }
fun String.hasLetter(): Boolean = any { it.isLetter() }
fun String.hasWhitespace(): Boolean = any { it.isWhitespace() }
fun String.hasSymbolOrPunct(): Boolean = Regexes.HAS_SYMBOL.containsMatchIn(this)

fun String.isDigitsOnly(): Boolean = Regexes.DIGITS_ONLY.matches(this)
fun String.isLettersOnly(): Boolean = Regexes.LETTERS_ONLY.matches(this)
fun String.isAlphanumOnly(): Boolean = Regexes.ALPHANUM_ONLY.matches(this)
fun String.isLettersSpaces(): Boolean = Regexes.LETTERS_SPACES.matches(this)
fun String.isEmailSimple(): Boolean = Regexes.EMAIL_SIMPLE.matches(this)
fun String.isPhoneE164(): Boolean = Regexes.PHONE_E164.matches(this)
fun String.isHexColor(): Boolean = Regexes.HEX_COLOR.matches(this)

/** Safe matches for nullable inputs. */
fun Regex.safeMatches(input: CharSequence?): Boolean = input != null && matches(input)

/** Password policy with sensible defaults. */
data class PasswordPolicy(
    val minLength: Int = 8,
    val maxLength: Int = 64,
    val requireUpper: Boolean = true,
    val requireLower: Boolean = true,
    val requireDigit: Boolean = true,
    val requireSymbol: Boolean = true,           // symbol or punctuation
    val forbidWhitespace: Boolean = true
)

/** Result of password validation with granular error messages. */
data class PasswordCheck(
    val ok: Boolean,
    val errors: List<String>
)

/**
 * Rule-by-rule validator (useful for showing specific hints to the user).
 * Example:
 *   val result = validatePassword(pw)
 *   if (!result.ok) show(result.errors.joinToString("\n"))
 */
fun validatePassword(password: String, policy: PasswordPolicy = PasswordPolicy()): PasswordCheck {
    val errs = mutableListOf<String>()

    if (password.length < policy.minLength)
        errs += "Must be at least ${policy.minLength} characters"
    if (password.length > policy.maxLength)
        errs += "Must be at most ${policy.maxLength} characters"
    if (policy.forbidWhitespace && password.hasWhitespace())
        errs += "Must not contain spaces"
    if (policy.requireLower && !password.hasLower())
        errs += "Must include a lowercase letter"
    if (policy.requireUpper && !password.hasUpper())
        errs += "Must include an uppercase letter"
    if (policy.requireDigit && !password.hasDigit())
        errs += "Must include a digit"
    if (policy.requireSymbol && !password.hasSymbolOrPunct())
        errs += "Must include a symbol (e.g. ! @ # $ % …)"

    return PasswordCheck(errs.isEmpty(), errs)
}

/**
 * Build a single REGEX for the given policy (useful when you prefer one regex).
 * Example:
 *   val regex = passwordRegex(PasswordPolicy(minLength = 6, requireSymbol = false))
 *   if (regex.matches(pw)) { ... }
 */
fun passwordRegex(policy: PasswordPolicy = PasswordPolicy()): Regex {
    val lookaheads = buildList {
        if (policy.requireLower) add("(?=.*[a-z])")
        if (policy.requireUpper) add("(?=.*[A-Z])")
        if (policy.requireDigit) add("(?=.*\\d)")
        if (policy.requireSymbol) add("(?=.*[\\p{S}\\p{P}])")
        if (policy.forbidWhitespace) add("(?!.*\\s)")
    }.joinToString("")
    val body = if (policy.forbidWhitespace) "\\S" else "."
    val len = "{${policy.minLength},${policy.maxLength}}"
    val pattern = "^$lookaheads$body$len$"
    return Regex(pattern)
}
