package com.timesup.app.data

import android.content.Context
import com.timesup.app.domain.model.WordCard
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

interface WordBankRepository {
    suspend fun loadWords(): List<WordCard>
}

class AssetWordBankRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : WordBankRepository {

    private val mutex = Mutex()
    @Volatile
    private var cachedWords: List<WordCard>? = null

    override suspend fun loadWords(): List<WordCard> {
        cachedWords?.let { return it }
        return mutex.withLock {
            cachedWords?.let { return@withLock it }
            val loaded = withContext(ioDispatcher) {
                val rawJson = context.assets.open(WORD_BANK_ASSET_FILE)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                json.decodeFromString(ListSerializer(WordCard.serializer()), rawJson)
            }
            cachedWords = loaded
            loaded
        }
    }

    companion object {
        const val WORD_BANK_ASSET_FILE = "words_fr.json"
    }
}
