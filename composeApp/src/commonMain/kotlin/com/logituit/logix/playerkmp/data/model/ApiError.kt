package com.logituit.logix.playerkmp.data.model

/**
 * Custom error class to replace generic Throwable in Either.
 * Provides more meaningful error information with error codes and messages.
 *
 * @property code Error code for categorizing different types of errors
 * @property message Human-readable error message
 * @property cause Optional underlying exception that caused this error
 */
class ApiError(
    val code: ErrorCode,
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause) {

    /**
     * Companion object with factory methods for creating common error instances.
     */
    companion object {
        /**
         * Creates a network error instance.
         *
         * @param message Detailed error message
         * @param cause Optional underlying exception
         * @return ApiError with NETWORK error code
         */
        fun networkError(message: String, cause: Throwable? = null): ApiError =
            ApiError(ErrorCode.NETWORK, message, cause)

        /**
         * Creates a server error instance.
         *
         * @param statusCode HTTP status code
         * @param message Detailed error message
         * @param cause Optional underlying exception
         * @return ApiError with SERVER error code
         */
        fun serverError(statusCode: Int, message: String, cause: Throwable? = null): ApiError =
            ApiError(ErrorCode.SERVER, "$message (Status: $statusCode)", cause)

        /**
         * Creates a parsing error instance.
         *
         * @param message Detailed error message
         * @param cause Optional underlying exception
         * @return ApiError with PARSING error code
         */
        fun parsingError(message: String, cause: Throwable? = null): ApiError =
            ApiError(ErrorCode.PARSING, message, cause)

        /**
         * Creates a not found error instance.
         *
         * @param resource Name of the resource that wasn't found
         * @param cause Optional underlying exception
         * @return ApiError with NOT_FOUND error code
         */
        fun notFoundError(resource: String, cause: Throwable? = null): ApiError =
            ApiError(ErrorCode.NOT_FOUND, "Resource not found: $resource", cause)

        /**
         * Creates an unknown error instance.
         *
         * @param message Detailed error message
         * @param cause Optional underlying exception
         * @return ApiError with UNKNOWN error code
         */
        fun unknownError(message: String = "Unknown error occurred", cause: Throwable? = null): ApiError =
            ApiError(ErrorCode.UNKNOWN, message, cause)
    }

    /**
     * Converts this ApiError to a user-friendly error message.
     *
     * @return User-friendly error message
     */
    fun toUserFriendlyMessage(): String {
        return when (code) {
            ErrorCode.NETWORK -> "Network connection issue. Please check your internet connection and try again."
            ErrorCode.SERVER -> "Server error occurred. Please try again later."
            ErrorCode.PARSING -> "Error processing data from server."
            ErrorCode.NOT_FOUND -> "The requested content was not found."
            ErrorCode.UNAUTHORIZED -> "Authentication required. Please log in and try again."
            ErrorCode.FORBIDDEN -> "You don't have permission to access this content."
            ErrorCode.VALIDATION -> "Invalid request. Please check your input and try again."
            ErrorCode.UNKNOWN -> "An unexpected error occurred. Please try again later."
        }
    }
}

/**
 * Enum representing different types of API errors.
 */
enum class ErrorCode {
    NETWORK,       // Network connectivity issues
    SERVER,        // Server-side errors (5xx status codes)
    PARSING,       // JSON parsing or data conversion errors
    NOT_FOUND,     // Resource not found (404)
    UNAUTHORIZED,  // Authentication required (401)
    FORBIDDEN,     // Permission denied (403)
    VALIDATION,    // Invalid request (400)
    UNKNOWN        // Unclassified errors
}
