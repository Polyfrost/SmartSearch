package org.polyfrost.smartsearch.cache

import dev.langchain4j.data.embedding.Embedding
import org.polyfrost.smartsearch.SmartSearchClient
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Supplier

/**
 * Object responsible for handling all cache providers
 */
object CacheStore {
    private val cacheProviders: CopyOnWriteArrayList<Supplier<EmbeddingCache?>> = CopyOnWriteArrayList()

    /**
     * Register a provider that creates a cache object
     */
    fun registerCacheProvider(provider: Supplier<EmbeddingCache?>) {
        cacheProviders += provider
    }

    /**
     * Reads every cache, and returns a lookup from MD5 hash to embedding
     *
     * The lookup holds all caches in memory (around 15 MB), so only keep it for as long as it is needed
     */
    fun load(): (String) -> Embedding? {
        val caches = loadCaches()
        return { md5 -> caches.firstNotNullOfOrNull { it.cache[md5] } }
    }

    private fun loadCaches(): List<EmbeddingCache> {
        val res = mutableListOf<EmbeddingCache>()
        cacheProviders.forEach {
            runCatching {
                it.get()?.let { cache -> res.add(cache) }
            }.onFailure { e ->
                SmartSearchClient.LOGGER.error("Error while loading cache", e)
            }
        }
        return res
    }
}
