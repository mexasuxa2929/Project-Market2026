package mexa.club.desktop_app.market.api

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * API javoblarini qo'lda parse qilish yordamchilari — gateway envelope,
 * sahifalash (`content`/`items`) va null maydonlar.
 */
class ApiJsonHelpersTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun `itemsOrContentArray reads items and content`() {
        val withItems = buildJsonObject { put("items", buildJsonArray { add(JsonPrimitive("a")) }) }
        val withContent = buildJsonObject { put("content", buildJsonArray { add(JsonPrimitive("b")) }) }
        val empty = buildJsonObject { put("totalElements", 0) }

        assertEquals(1, withItems.itemsOrContentArray().size)
        assertEquals(1, withContent.itemsOrContentArray().size)
        assertEquals(0, empty.itemsOrContentArray().size)
    }

    @Test
    fun `totalElementsString handles value null and missing`() {
        assertEquals("42", buildJsonObject { put("totalElements", 42) }.totalElementsString())
        assertEquals("—", buildJsonObject { put("totalElements", JsonNull) }.totalElementsString())
        assertEquals("—", buildJsonObject { }.totalElementsString())
    }

    @Test
    fun `stringField treats JsonNull and literal null as empty`() {
        val obj = buildJsonObject {
            put("name", "Mexa")
            put("nullValue", JsonNull)
            put("literalNull", "null")
            put("number", 7)
        }

        assertEquals("Mexa", obj.stringField("name"))
        assertEquals("", obj.stringField("nullValue"))
        assertEquals("", obj.stringField("literalNull"))
        assertEquals("7", obj.stringField("number"))
        assertEquals("", obj.stringField("missing"))
    }

    @Test
    fun `totalFromApiPageBody supports array envelope and page payload`() {
        val arr = json.parseToJsonElement("""[{"id":1},{"id":2}]""")
        assertEquals("2", totalFromApiPageBody(arr.toString(), json))

        val envelope = """{"success":true,"data":{"content":[{},{}],"totalElements":99}}"""
        assertEquals("99", totalFromApiPageBody(envelope, json))

        val barePage = """{"content":[{}],"totalElements":5}"""
        assertEquals("5", totalFromApiPageBody(barePage, json))

        assertEquals("—", totalFromApiPageBody("not-json", json))
    }

    @Test
    fun `dataObject unwraps envelope only`() {
        val data = buildJsonObject { put("id", "1") }
        val envelope = buildJsonObject { put("success", true); put("data", data) }
        val bare = buildJsonObject { put("id", "2") }

        assertSame(data, ApiClient.dataObject(envelope))
        assertNull(ApiClient.dataObject(bare))
    }

    @Test
    fun `dataObjectOrSelf accepts page payload`() {
        val page = buildJsonObject {
            put("content", buildJsonArray { add(JsonPrimitive("x")) })
            put("totalElements", 1)
        }
        val envelope = buildJsonObject { put("data", page) }

        assertSame(page, ApiClient.dataObjectOrSelf(envelope))
        assertSame(page, ApiClient.dataObjectOrSelf(page))
        assertNull(ApiClient.dataObjectOrSelf(buildJsonObject { put("id", "1") }))
    }

    @Test
    fun `jsonString escapes quotes and newlines`() {
        assertEquals("\"a\\\"b\"", "a\"b".jsonString())
        assertEquals("\"a\\\\b\"", "a\\b".jsonString())
        assertEquals("\"a\\nb\"", "a\nb".jsonString())
    }

    @Test
    fun `JsonArray size helper is stable`() {
        val arr: JsonArray = buildJsonArray { add(JsonPrimitive(1)); add(JsonPrimitive(2)) }
        assertEquals(2, arr.size)
    }
}
