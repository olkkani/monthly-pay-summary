package io.oikkani.mps.infrastructure.outbound.google.spreadsheets.config

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.sheets.v4.Sheets
import com.google.auth.http.HttpCredentialsAdapter
import com.google.auth.oauth2.AccessToken
import com.google.auth.oauth2.GoogleCredentials
import io.oikkani.mps.infrastructure.outbound.google.oauth2.GmailOauth2TokenClient

class GoogleSheetConfig(
    private val tokenClient: GmailOauth2TokenClient,
) {

    //@bean
    private fun connectionSheets(): Sheets {
        val accessToken = tokenClient.getAccessToken()

        val credentials = GoogleCredentials.create(
            AccessToken(accessToken, null)
        )

        return Sheets.Builder(
            GoogleNetHttpTransport.newTrustedTransport(),
            GsonFactory.getDefaultInstance(),
            HttpCredentialsAdapter(credentials)
        )
            .setApplicationName("monthly-pay-summary")
            .build()
    }

}