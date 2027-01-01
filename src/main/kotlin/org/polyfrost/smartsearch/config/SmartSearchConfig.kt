package org.polyfrost.smartsearch.config

import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.annotations.Button
import org.polyfrost.oneconfig.api.config.v1.annotations.Number
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.smartsearch.SmartSearchClient
import org.polyfrost.smartsearch.index.DataStore
import org.polyfrost.smartsearch.search.SearchParams
import org.polyfrost.smartsearch.ui.IndexerStatusVisualizer
import org.polyfrost.smartsearch.util.DocumentExporter
import java.io.File
import java.nio.file.Path
import java.security.MessageDigest
import kotlin.io.path.Path

object SmartSearchConfig : Config(
    "smartsearch.json",
    "SmartSearch",
    Category.OTHER
) {
    @Switch(
        title = "smartsearch.config.enabled",
        description = "smartsearch.config.enabled.description"
    )
    var enabled: Boolean = true

    @Switch(
        title = "smartsearch.config.enable-semantic",
        description = "smartsearch.config.enable-semantic.description"
    )
    var enableSemantic: Boolean = true

    fun dbPath(): Path {
        // Make the folder in a hashed subdirectory, so for OneClient, if the mods folder is overwritten
        // it will get a unique folder per instance
        val folder = Path("smartsearch-db")
        val modsFolder = (System.getProperty("fabric.modsFolder") ?: "mods")
        val folderHash = MessageDigest.getInstance("MD5").digest(modsFolder.toByteArray())
        return folder.resolve(folderHash.toHexString())
    }

    @Button(
        title = "smartsearch.config.clean-db",
    )
    fun cleanDb() {
        DataStore.clean()
    }

    val params: SearchParams
        get() = if (!overwriteDefault) SearchParams.DEFAULT else SearchParams(
            maxResults = maxResults,
            maxLexicalResults = maxLexicalResults,
            lexicalTitleBoost = lexicalTitleBoost,
            lexicalModBoost = lexicalModBoost,
            lexicalContextBoost = lexicalContextBoost,
            lexicalTagBoost = lexicalTagBoost,
            lexicalFieldTieBreak = lexicalFieldTieBreak,
            lexicalTitleStartBoost = lexicalTitleStartBoost,
            lexicalExactBoost = lexicalExactBoost,
            lexicalPhraseBoost = lexicalPhraseBoost,
            lexicalPhraseSlop = lexicalPhraseSlop,
            lexicalMinFuzzyLength = lexicalMinFuzzyLength,
            lexicalFuzzyPrefixLength = lexicalFuzzyPrefixLength,
            lexicalPrefixExpansions = lexicalPrefixExpansions,
            lexicalScoreFloor = lexicalScoreFloor,
            resultScoreFloor = resultScoreFloor,
            maxKnnResults = maxKnnResults,
            minKnnScore = minKnnScore,
            knnWeightScalingStartWords = knnWeightScalingStartWords,
            maxKnnWeightWords = maxKnnWeightWords,
            minKnnWeight = minKnnWeight,
            maxKnnWeight = maxKnnWeight,
        )

    @Switch(
        title = "smartsearch.config.overwrite-default",
        description = "smartsearch.config.overwrite-default.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.general",
    )
    var overwriteDefault: Boolean = false

    @Button(
        title = "smartsearch.config.export-search-documents",
        description = "smartsearch.config.export-search-documents.description",
        category = "smartsearch.config.category.advanced",
    )
    fun exportSearchDocuments() {
        DocumentExporter.export()
    }

    @Button(
        title = "smartsearch.config.create-embedding-cache",
        description = "smartsearch.config.create-embedding-cache.description",
        category = "smartsearch.config.category.advanced",
    )
    fun createEmbeddingCache() {
        DataStore.createEmbeddingCache().write(File("embedding-cache"))
    }

    @Number(
        title = "smartsearch.config.max-results",
        description = "smartsearch.config.max-results.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.general",
        min = 1f,
        max = 200f
    )
    var maxResults: Int = SearchParams.DEFAULT.maxResults

    @Number(
        title = "smartsearch.config.result-score-floor",
        description = "smartsearch.config.result-score-floor.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.general",
        min = 0f,
        max = 1f,
    )
    var resultScoreFloor: Float = SearchParams.DEFAULT.resultScoreFloor

    @Number(
        title = "smartsearch.config.max-lexical-results",
        description = "smartsearch.config.max-lexical-results.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 1f,
        max = 200f
    )
    var maxLexicalResults: Int = SearchParams.DEFAULT.maxLexicalResults

    @Number(
        title = "smartsearch.config.lexical-title-boost",
        description = "smartsearch.config.lexical-title-boost.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 1f,
        max = 3f
    )
    var lexicalTitleBoost: Float = SearchParams.DEFAULT.lexicalTitleBoost

    @Number(
        title = "smartsearch.config.lexical-mod-boost",
        description = "smartsearch.config.lexical-mod-boost.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 3f
    )
    var lexicalModBoost: Float = SearchParams.DEFAULT.lexicalModBoost

    @Number(
        title = "smartsearch.config.lexical-context-boost",
        description = "smartsearch.config.lexical-context-boost.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 3f
    )
    var lexicalContextBoost: Float = SearchParams.DEFAULT.lexicalContextBoost

    @Number(
        title = "smartsearch.config.lexical-tag-boost",
        description = "smartsearch.config.lexical-tag-boost.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 3f
    )
    var lexicalTagBoost: Float = SearchParams.DEFAULT.lexicalTagBoost

    @Number(
        title = "smartsearch.config.lexical-field-tie-break",
        description = "smartsearch.config.lexical-field-tie-break.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 1f
    )
    var lexicalFieldTieBreak: Float = SearchParams.DEFAULT.lexicalFieldTieBreak

    @Number(
        title = "smartsearch.config.lexical-title-start-boost",
        description = "smartsearch.config.lexical-title-start-boost.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 10f
    )
    var lexicalTitleStartBoost: Float = SearchParams.DEFAULT.lexicalTitleStartBoost

    @Number(
        title = "smartsearch.config.lexical-exact-boost",
        description = "smartsearch.config.lexical-exact-boost.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 3f
    )
    var lexicalExactBoost: Float = SearchParams.DEFAULT.lexicalExactBoost

    @Number(
        title = "smartsearch.config.lexical-phrase-boost",
        description = "smartsearch.config.lexical-phrase-boost.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 10f
    )
    var lexicalPhraseBoost: Float = SearchParams.DEFAULT.lexicalPhraseBoost

    @Number(
        title = "smartsearch.config.lexical-phrase-slop",
        description = "smartsearch.config.lexical-phrase-slop.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 8f
    )
    var lexicalPhraseSlop: Int = SearchParams.DEFAULT.lexicalPhraseSlop

    @Number(
        title = "smartsearch.config.lexical-min-fuzzy-length",
        description = "smartsearch.config.lexical-min-fuzzy-length.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 1f,
        max = 20f
    )
    var lexicalMinFuzzyLength: Int = SearchParams.DEFAULT.lexicalMinFuzzyLength

    @Number(
        title = "smartsearch.config.lexical-fuzzy-prefix-length",
        description = "smartsearch.config.lexical-fuzzy-prefix-length.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 4f
    )
    var lexicalFuzzyPrefixLength: Int = SearchParams.DEFAULT.lexicalFuzzyPrefixLength

    @Number(
        title = "smartsearch.config.lexical-prefix-expansions",
        description = "smartsearch.config.lexical-prefix-expansions.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 256f
    )
    var lexicalPrefixExpansions: Int = SearchParams.DEFAULT.lexicalPrefixExpansions

    @Number(
        title = "smartsearch.config.lexical-score-floor",
        description = "smartsearch.config.lexical-score-floor.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.lexical",
        min = 0f,
        max = 1f,
    )
    var lexicalScoreFloor: Float = SearchParams.DEFAULT.lexicalScoreFloor

    @Number(
        title = "smartsearch.config.max-knn-results",
        description = "smartsearch.config.max-knn-results.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.semantic",
        min = 1f,
        max = 200f
    )
    var maxKnnResults: Int = SearchParams.DEFAULT.maxKnnResults

    @Number(
        title = "smartsearch.config.min-knn-score",
        description = "smartsearch.config.min-knn-score.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.semantic",
        min = 0f,
        max = 1f,
    )
    var minKnnScore: Float = SearchParams.DEFAULT.minKnnScore

    @Number(
        title = "smartsearch.config.knn-weight-scaling-start-words",
        description = "smartsearch.config.knn-weight-scaling-start-words.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.semantic",
        min = 1f,
        max = 10f,
    )
    var knnWeightScalingStartWords: Int = SearchParams.DEFAULT.knnWeightScalingStartWords

    @Number(
        title = "smartsearch.config.max-knn-weight-words",
        description = "smartsearch.config.max-knn-weight-words.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.semantic",
        min = 1f,
        max = 10f,
    )
    var maxKnnWeightWords: Int = SearchParams.DEFAULT.maxKnnWeightWords

    @Number(
        title = "smartsearch.config.min-knn-weight",
        description = "smartsearch.config.min-knn-weight.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.semantic",
        min = 0f,
        max = 3f,
    )
    var minKnnWeight: Float = SearchParams.DEFAULT.minKnnWeight

    @Number(
        title = "smartsearch.config.max-knn-weight",
        description = "smartsearch.config.max-knn-weight.description",
        category = "smartsearch.config.category.advanced",
        subcategory = "smartsearch.config.subcategory.semantic",
        min = 0f,
        max = 3f,
    )
    var maxKnnWeight: Float = SearchParams.DEFAULT.maxKnnWeight

    override fun makeTree(): Tree {
        // Put at the top
        val collected = super.makeTree()
        val reordered = Tree(collected.id, collected.title, collected.description, null)

        // Add status visualizer
        reordered.put(Properties.dummy(
            "indexerStatus",
            "smartsearch.config.indexer-status",
            "smartsearch.config.indexer-status.description"
        ).apply {
            addMetadata("visualizer", IndexerStatusVisualizer)
            addMetadata("category", "smartsearch.config.category.general")
            addMetadata("subcategory", "smartsearch.config.subcategory.general")
        })
        collected.map.values.forEach(reordered::put)
        collected.metadata?.let { reordered.addMetadata(HashMap(it)) }

        return reordered
    }

    init {
        addDependency("resultScoreFloor", "overwriteDefault")
        addDependency("maxResults", "overwriteDefault")
        addDependency("maxLexicalResults", "overwriteDefault")
        addDependency("lexicalTitleBoost", "overwriteDefault")
        addDependency("lexicalModBoost", "overwriteDefault")
        addDependency("lexicalContextBoost", "overwriteDefault")
        addDependency("lexicalTagBoost", "overwriteDefault")
        addDependency("lexicalFieldTieBreak", "overwriteDefault")
        addDependency("lexicalTitleStartBoost", "overwriteDefault")
        addDependency("lexicalExactBoost", "overwriteDefault")
        addDependency("lexicalPhraseBoost", "overwriteDefault")
        addDependency("lexicalPhraseSlop", "overwriteDefault")
        addDependency("lexicalMinFuzzyLength", "overwriteDefault")
        addDependency("lexicalFuzzyPrefixLength", "overwriteDefault")
        addDependency("lexicalPrefixExpansions", "overwriteDefault")
        addDependency("lexicalScoreFloor", "overwriteDefault")
        addDependency("maxKnnResults", "overwriteDefault")
        addDependency("minKnnScore", "overwriteDefault")
        addDependency("knnWeightScalingStartWords", "overwriteDefault")
        addDependency("maxKnnWeightWords", "overwriteDefault")
        addDependency("minKnnWeight", "overwriteDefault")
        addDependency("maxKnnWeight", "overwriteDefault")

        addCallback<Boolean>("enableSemantic") { value ->
            if (value) {
                SmartSearchClient.startModel()
            }
            false
        }
    }
}
