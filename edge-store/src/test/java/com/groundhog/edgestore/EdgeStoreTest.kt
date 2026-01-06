package com.groundhog.edgestore

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import org.junit.After
import org.junit.Before
import org.junit.Test

class EdgeStoreTest {
    private lateinit var context: Context
    private lateinit var storeName: String
    private lateinit var store: EdgeStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        storeName = "test-store"
        EdgeStoreInitializer.resetForTests()
        cleanupStoreDir()
        EdgeStoreInitializer.initialize(context)
        store = EdgeStoreInitializer.store(storeName)
    }

    @After
    fun tearDown() {
        cleanupStoreDir()
        EdgeStoreInitializer.resetForTests()
    }

    @Test(expected = IllegalStateException::class)
    fun storeRequiresInitialization() {
        EdgeStoreInitializer.resetForTests()
        EdgeStoreInitializer.store("uninitialized")
    }

    @Test
    fun saveAndDeleteRoundTripsEntities() {
        val first = store.save("items", SampleEntity(name = "first"), SampleEntity.serializer())
        val second = store.save("items", SampleEntity(name = "second"), SampleEntity.serializer())

        assertNotEquals("", first.id)
        assertNotEquals("", second.id)

        val all = store.getAll("items", SampleEntity.serializer())
        val names = all.map { it.name }.toSet()
        assertEquals(setOf("first", "second"), names)

        store.delete("items", first.id, SampleEntity.serializer())

        val remaining = store.getAll("items", SampleEntity.serializer())
        assertEquals(1, remaining.size)
        assertEquals("second", remaining.first().name)
    }

    @Test
    fun saveUsesStableIdsWhenProvided() {
        val providedId = "custom-id"
        val entity = SampleEntity(id = providedId, name = "with-id")
        val saved = store.save("items", entity, SampleEntity.serializer())

        assertEquals(providedId, saved.id)
        val fetched = store.get("items", providedId, SampleEntity.serializer())
        assertNotNull(fetched)
        assertEquals("with-id", fetched.name)
    }

    private fun cleanupStoreDir() {
        File(context.filesDir, "edge-store/$storeName").deleteRecursively()
    }
}

@kotlinx.serialization.Serializable
private data class SampleEntity(
    override var id: String = "",
    override var remoteId: String? = null,
    val name: String = "",
) : EdgeEntity
