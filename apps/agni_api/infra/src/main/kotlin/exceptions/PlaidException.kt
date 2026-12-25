package exceptions

class PlaidItemLoginRequiredException(
    val accessToken: String,
    message: String = "Plaid item requires re-authentication"
) : RuntimeException(message)