package com.spinel.tolstoyreader

import com.spinel.tolstoyreader.data.network.LibraryResponse
import com.spinel.tolstoyreader.data.network.BookContentDto
import com.spinel.tolstoyreader.data.network.TolstoyApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class ReaderSchemaTest {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @Test fun libraryUsesGeneratedAdapter() {
        val adapter = moshi.adapter(LibraryResponse::class.java)
        assertTrue(adapter.toString().contains("GeneratedJsonAdapter"))
        val library = adapter.fromJson("""{"version":1,"languages":["en"],"books":[{"id":"b1","language":"en","order":1,"title":"Test","format":"json","file":"book.json","cover":null}]}""")!!
        assertEquals("b1", library.books.single().id)
        assertEquals("book.json", library.books.single().file)
    }

    @Test fun bookContentPreservesWireNames() {
        val adapter = moshi.adapter(BookContentDto::class.java)
        assertTrue(adapter.toString().contains("GeneratedJsonAdapter"))
        val book = adapter.fromJson("""{"book_id":"b1","title":"Test","author":null,"description":null,"chapters":[{"id":"c1","title":null,"content":"Sample"}]}""")!!
        assertEquals("b1", book.bookId)
        assertEquals("Sample", book.chapters!!.single().content)
        assertTrue(adapter.toJson(book).contains("\"book_id\""))
    }

    @Test fun retrofitApiCanBeParsed() {
        val service = Retrofit.Builder().baseUrl("https://example.invalid/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .validateEagerly(true).build().create(TolstoyApiService::class.java)
        assertNotNull(service)
    }
}
