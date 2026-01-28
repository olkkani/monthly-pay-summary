package io.oikkani.mps.infrastructure.outbound.google.spreadsheets

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.sheets.v4.Sheets
import com.google.api.services.sheets.v4.model.*
import com.google.auth.http.HttpCredentialsAdapter
import com.google.auth.oauth2.AccessToken
import com.google.auth.oauth2.GoogleCredentials
import io.github.oshai.kotlinlogging.KotlinLogging
import io.oikkani.mps.infrastructure.outbound.google.gmail.GmailProperties
import io.oikkani.mps.infrastructure.outbound.google.oauth2.GmailOauth2TokenClient
import org.springframework.stereotype.Component

private val logger = KotlinLogging.logger {}

@Component
class GoogleSheetsCreator(
    private val tokenClient: GmailOauth2TokenClient,
    private val properties: GmailProperties,
) {
    private fun getSheetsService(): Sheets {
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

    /**
     * 새 시트 추가
     */
    fun addSheet(spreadsheetId: String, sheetTitle: String, index: Int? = 0): Int {
        logger.info { "Adding new sheet: $sheetTitle to spreadsheet: $spreadsheetId" }

        val addSheetRequest = AddSheetRequest().apply {
            properties = SheetProperties().apply {
                title = sheetTitle
                this.index = index
            }
        }

        val batchUpdateRequest = BatchUpdateSpreadsheetRequest().apply {
            requests = listOf(Request().apply { addSheet = addSheetRequest })
        }

        val response = getSheetsService()
            .spreadsheets()
            .batchUpdate(spreadsheetId, batchUpdateRequest)
            .execute()

        val sheetId = response.replies[0].addSheet.properties.sheetId
        logger.info { "Sheet created with ID: $sheetId" }

        return sheetId
    }

    /**
     * 셀에 값 입력
     */
    fun writeValues(
        spreadsheetId: String,
        range: String,  // 예: "Sheet1!A1:C3" 또는 "시트이름!A1:C3"
        values: List<List<Any>>
    ) {
        logger.info { "Writing values to $range in spreadsheet: $spreadsheetId" }

        val body = ValueRange().apply {
            setValues(values)
        }

        getSheetsService()
            .spreadsheets()
            .values()
            .update(spreadsheetId, range, body)
            .setValueInputOption("USER_ENTERED")  // 수식 및 포맷 자동 인식
            .execute()

        logger.info { "Values written successfully" }
    }

    /**
     * 셀 값 읽기
     */
    fun readValues(spreadsheetId: String, range: String): List<List<Any>> {
        logger.info { "Reading values from $range in spreadsheet: $spreadsheetId" }

        val response = getSheetsService()
            .spreadsheets()
            .values()
            .get(spreadsheetId, range)
            .execute()

        return response.getValues() ?: emptyList()
    }

    /**
     * 행 추가 (기존 데이터 끝에)
     */
    fun appendRows(
        spreadsheetId: String,
        sheetName: String,
        values: List<List<Any>>
    ) {
        logger.info { "Appending ${values.size} rows to $sheetName" }

        val range = "$sheetName!A:Z"
        val body = ValueRange().apply {
            setValues(values)
        }

        getSheetsService()
            .spreadsheets()
            .values()
            .append(spreadsheetId, range, body)
            .setValueInputOption("USER_ENTERED")
            .setInsertDataOption("INSERT_ROWS")
            .execute()

        logger.info { "Rows appended successfully" }
    }

    /**
     * 시트 목록 조회
     */
    fun getSheets(spreadsheetId: String): List<String> {
        val spreadsheet = getSheetsService()
            .spreadsheets()
            .get(spreadsheetId)
            .execute()

        return spreadsheet.sheets.map { it.properties.title }
    }

    /**
     * 시트 존재 여부 확인 후 없으면 생성
     */
    fun ensureSheetExists(spreadSheetsId: String, sheetTitle: String): Int {
        val existingSheets = getSheets(spreadSheetsId)

        if (sheetTitle in existingSheets) {
            logger.info { "Sheet '$sheetTitle' already exists" }
            // 기존 시트의 ID 조회
            val spreadsheet = getSheetsService()
                .spreadsheets()[spreadSheetsId]
                .execute()

            return spreadsheet.sheets
                .first { it.properties.title == sheetTitle }
                .properties.sheetId
        }

        return addSheet(spreadSheetsId, sheetTitle)
    }


    fun mergeCells(sheetId: Int, rowStart: Int, rowEnd: Int, colStart: Int, colEnd: Int): Request {
        return Request().apply {
            mergeCells = MergeCellsRequest().apply {
                range = GridRange().apply {
                    this.sheetId = sheetId
                    startRowIndex = rowStart
                    endRowIndex = rowEnd
                    startColumnIndex = colStart
                    endColumnIndex = colEnd
                }
            }
        }
    }
    fun executeBatchUpdate(spreadsheetId: String, requests: List<Request>) {
        val batchUpdateRequest = BatchUpdateSpreadsheetRequest().apply {
            this.requests = requests
        }
        getSheetsService().spreadsheets().batchUpdate(spreadsheetId, batchUpdateRequest).execute()
    }

}