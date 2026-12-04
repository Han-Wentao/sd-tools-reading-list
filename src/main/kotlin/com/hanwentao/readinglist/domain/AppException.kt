package com.hanwentao.readinglist.domain

open class AppException(
    message: String,
    val exitCode: Int,
    cause: Throwable? = null,
) : RuntimeException(message, cause)

class ValidationException(message: String) : AppException(message, 2)

class UsageException(message: String, cause: Throwable? = null) : AppException(message, 2, cause)

class BookNotFoundException(id: String) : AppException("Book not found: $id", 3)

class PersistenceException(message: String, cause: Throwable? = null) : AppException(message, 4, cause)
