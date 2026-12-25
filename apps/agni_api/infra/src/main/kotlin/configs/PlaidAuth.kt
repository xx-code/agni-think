package configs

import com.google.gson.Gson
import com.plaid.client.ApiClient
import com.plaid.client.model.CountryCode
import com.plaid.client.model.ItemPublicTokenExchangeRequest
import com.plaid.client.model.LinkTokenCreateRequest
import com.plaid.client.model.LinkTokenCreateRequestUser
import com.plaid.client.model.PlaidError
import com.plaid.client.model.Products
import com.plaid.client.request.PlaidApi
import domain.exceptions.UnExpectedException
import exceptions.PlaidItemLoginRequiredException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import usecases.dto.Result
import java.util.UUID

@Component
class PlaidAuth(
    @Value("\${plaid.client.clientId}") private val clientId: String,
    @Value("\${plaid.client.secret}") private val secret: String,
    @Value("\${plaid.client.redirectionUrl}") private val redirectionUrl: String,
    @Value("\${plaid.client.isSandbox}") private val isSandBox: Boolean
) {
    private val plaidClient: PlaidApi

    final val ITEM_LOGIN_REQUIRED = "ITEM_LOGIN_REQUIRED"
    /**
     * Helper to safely extract and throw Plaid API errors.
     */
     fun handlePlaidError(response: retrofit2.Response<*>, originDetail: String? = null): Nothing {
        val errorBodyStr = response.errorBody()?.string()
        try {
            val gson = Gson()
            val error = gson.fromJson(errorBodyStr, PlaidError::class.java)

            if (error.errorCode == ITEM_LOGIN_REQUIRED)
                throw PlaidItemLoginRequiredException(originDetail ?: "")

            throw UnExpectedException("Plaid Error Code ${error.errorCode}; detail: ${error.errorMessage}")
        } catch (e: Exception) {
            if (e is UnExpectedException) throw e
            throw UnExpectedException("Failed converting Plaid API Response Error Body: $errorBodyStr")
        }
    }

    init {
        val apiKey = mapOf(
            "clientId" to clientId,
            "secret" to secret
        )
        val client = ApiClient(apiKey)
        client.setPlaidAdapter(if (isSandBox)  ApiClient.Sandbox else ApiClient.Production )
        plaidClient = client.createService(PlaidApi::class.java)
    }

    fun getClient(): PlaidApi {
        return plaidClient
    }

    fun createLinkToken(userId: UUID): Result<String> {
        val request = LinkTokenCreateRequest()
        request.products=listOf(Products.TRANSACTIONS)
        request.clientName = "Agni App"
        request.countryCodes=listOf(CountryCode.CA)
        request.redirectUri=redirectionUrl
        request.language="fr"
        val user = LinkTokenCreateRequestUser()
        user.clientUserId = userId.toString()
        request.user=user

        val response = plaidClient.linkTokenCreate(request).execute()

        if (response.isSuccessful) {
            return Result.success(response.body()!!.linkToken)
        }

        try {
            val gson = Gson()
            val error = gson.fromJson(response.errorBody()?.string(), PlaidError::class.java)
            return Result.fail(UnExpectedException("Plaid to Error Code ${error.errorCode}; detail: ${error.errorMessage}"))
        } catch (e: Exception) {
            return Result.fail(UnExpectedException("Failed converting from API Response Error Body to Error ${response.errorBody()?.string()}"))
        }
    }

    fun createUpdateLinkToken(userId: UUID, accessToken: String): Result<String> {
        val request = LinkTokenCreateRequest().apply {
            this.accessToken = accessToken
            this.clientName = "Agni App"
            this.countryCodes = listOf(CountryCode.CA)
            this.redirectUri = redirectionUrl
            this.language = "fr"
            this.user = LinkTokenCreateRequestUser().apply {
                clientUserId = userId.toString()
            }
            // Pas de `products` ici en update mode
        }

        val response = plaidClient.linkTokenCreate(request).execute()

        if (response.isSuccessful) {
            return Result.success(response.body()!!.linkToken)
        }

        return try {
            val error = Gson().fromJson(response.errorBody()?.string(), PlaidError::class.java)
            Result.fail(
                UnExpectedException(
                    "Plaid Error Code ${error.errorCode}; detail: ${error.errorMessage}"
                )
            )
        } catch (e: Exception) {
            Result.fail(
                UnExpectedException(
                    "Failed converting from API Response Error Body to Error ${response.errorBody()?.string()}"
                )
            )
        }
    }

    fun tokenExchangeRequest(publicToken: String): Result<String> {
        val request = ItemPublicTokenExchangeRequest().publicToken(publicToken)
        val response = plaidClient.itemPublicTokenExchange(request).execute()

        if (response.isSuccessful) {
            return Result.success(response.body()!!.accessToken)
        }

        try {
            val gson = Gson()
            val error = gson.fromJson(response.errorBody()?.string(), PlaidError::class.java)
            return Result.fail(UnExpectedException("Plaid to Error Code ${error.errorCode}; detail: ${error.errorMessage}"))
        } catch (e: Exception) {
            return Result.fail(UnExpectedException("Failed converting from API Response Error Body to Error ${response.errorBody()?.string()}"))
        }
    }

}