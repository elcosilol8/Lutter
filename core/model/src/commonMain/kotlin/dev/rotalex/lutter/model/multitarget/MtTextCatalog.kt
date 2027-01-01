package dev.rotalex.lutter.model.multitarget

/**
 * One extractable user visible string.
 */
public data class MtStringEntry(
    val key: String,
    val value: String,
    val nodeId: MtId,
    val propName: String,
)

/**
 * Extraction and reapplication of user visible strings for translation.
 */
public object MtTextCatalog {
    /**
     * Props whose text is user visible.
     */
    public val visibleProps: Set<String> =
        setOf(
            MtProps.TEXT,
            MtProps.LABEL,
            MtProps.PLACEHOLDER,
            MtProps.CONTENT_DESCRIPTION,
            "title",
            "subtitle",
        )

    /**
     * Extracts every user visible string with a stable key.
     */
    public fun extract(document: MtDocument): List<MtStringEntry> {
        val entries = mutableListOf<MtStringEntry>()
        for (screen in document.screens) {
            for (node in MtTree.preorder(screen.root)) {
                for (prop in node.props) {
                    val value = prop.value
                    if (prop.name in visibleProps &&
                        value is MtValue.Text &&
                        value.value.isNotBlank()
                    ) {
                        entries.add(
                            MtStringEntry(
                                key = screen.id.value + "." + node.id.value + "." + prop.name,
                                value = value.value,
                                nodeId = node.id,
                                propName = prop.name,
                            ),
                        )
                    }
                }
            }
        }
        return entries
    }

    /**
     * Distinct string values with their occurrence counts.
     */
    public fun frequencies(document: MtDocument): Map<String, Int> =
        extract(document).groupingBy { it.value }.eachCount()

    /**
     * Applies translations keyed by extraction key.
     */
    public fun applyTranslations(
        document: MtDocument,
        translations: Map<String, String>,
    ): MtDocument {
        var current = document
        for (entry in extract(document)) {
            val translated = translations[entry.key] ?: continue
            current =
                MtDocumentOps.updateNode(current, entry.nodeId) { node ->
                    node.withProp(entry.propName, MtValue.Text(translated))
                }
        }
        return current
    }

    /**
     * Applies translations keyed by source text.
     */
    public fun applyBySourceText(
        document: MtDocument,
        translations: Map<String, String>,
    ): MtDocument =
        MtDocumentOps.mapAllRoots(document) { root ->
            MtTree.mapTopDown(root) { node ->
                node.copy(
                    props =
                        node.props.map { prop ->
                            val value = prop.value
                            if (prop.name in visibleProps &&
                                value is MtValue.Text &&
                                translations.containsKey(value.value)
                            ) {
                                MtProp(prop.name, MtValue.Text(translations.getValue(value.value)))
                            } else {
                                prop
                            }
                        },
                )
            }
        }

    /**
     * Keys present in the document but missing from a translation map.
     */
    public fun missingKeys(
        document: MtDocument,
        translations: Map<String, String>,
    ): List<String> = extract(document).map { it.key }.filter { it !in translations }

    /**
     * Translation coverage from zero to one.
     */
    public fun coverage(
        document: MtDocument,
        translations: Map<String, String>,
    ): Double {
        val entries = extract(document)
        if (entries.isEmpty()) return 1.0
        return entries.count { it.key in translations }.toDouble() / entries.size
    }

    /**
     * Longest strings first, for layout stress checks.
     */
    public fun longest(
        document: MtDocument,
        limit: Int = 10,
    ): List<MtStringEntry> = extract(document).sortedByDescending { it.value.length }.take(limit)

    /**
     * Pseudo-localized document: strings lengthened and bracketed so
     * truncation and hardcoded text become visible.
     */
    public fun pseudoLocalize(document: MtDocument): MtDocument {
        val translations =
            extract(document).associate { entry ->
                entry.key to pseudoLocalizeText(entry.value)
            }
        return applyTranslations(document, translations)
    }

    /**
     * Pseudo-localizes one string.
     */
    public fun pseudoLocalizeText(text: String): String {
        val accents =
            mapOf(
                'a' to 'á',
                'e' to 'é',
                'i' to 'í',
                'o' to 'ó',
                'u' to 'ú',
                'A' to 'Á',
                'E' to 'É',
                'I' to 'Í',
                'O' to 'Ó',
                'U' to 'Ú',
                'n' to 'ñ',
                'c' to 'ç',
            )
        val builder = StringBuilder("[")
        for (ch in text) builder.append(accents[ch] ?: ch)
        repeat(maxOf(1, text.length / 3)) { builder.append('~') }
        builder.append(']')
        return builder.toString()
    }
}

/**
 * Search and replace across a document.
 */
public object MtSearchReplace {
    /**
     * One match location.
     */
    public data class Match(
        val nodeId: MtId,
        val propName: String,
        val value: String,
        val screenId: MtId?,
    )

    /**
     * Finds text props containing the query, case insensitive by default.
     */
    public fun find(
        document: MtDocument,
        query: String,
        ignoreCase: Boolean = true,
    ): List<Match> {
        if (query.isEmpty()) return emptyList()
        val matches = mutableListOf<Match>()
        for (screen in document.screens) {
            for (node in MtTree.preorder(screen.root)) {
                for (prop in node.props) {
                    val value = prop.value
                    if (value is MtValue.Text &&
                        value.value.contains(query, ignoreCase)
                    ) {
                        matches.add(Match(node.id, prop.name, value.value, screen.id))
                    }
                }
            }
        }
        return matches
    }

    /**
     * Replaces occurrences in text props, returning count and document.
     */
    public fun replace(
        document: MtDocument,
        query: String,
        replacement: String,
        ignoreCase: Boolean = true,
    ): Pair<MtDocument, Int> {
        if (query.isEmpty()) return document to 0
        var count = 0
        val updated =
            MtDocumentOps.mapAllRoots(document) { root ->
                MtTree.mapTopDown(root) { node ->
                    node.copy(
                        props =
                            node.props.map { prop ->
                                val value = prop.value
                                if (value is MtValue.Text &&
                                    value.value.contains(query, ignoreCase)
                                ) {
                                    count++
                                    MtProp(
                                        prop.name,
                                        MtValue.Text(value.value.replace(query, replacement, ignoreCase)),
                                    )
                                } else {
                                    prop
                                }
                            },
                    )
                }
            }
        return updated to count
    }

    /**
     * Renames a prop everywhere it appears.
     */
    public fun renameProp(
        document: MtDocument,
        from: String,
        to: String,
    ): MtDocument =
        MtDocumentOps.mapAllRoots(document) { root ->
            MtTree.mapTopDown(root) { node ->
                if (!node.hasProp(from) || node.hasProp(to)) {
                    node
                } else {
                    node.copy(
                        props =
                            node.props.map { prop ->
                                if (prop.name == from) MtProp(to, prop.value) else prop
                            },
                    )
                }
            }
        }

    /**
     * Replaces a token reference everywhere.
     */
    public fun renameTokenRef(
        document: MtDocument,
        from: String,
        to: String,
    ): MtDocument =
        MtDocumentOps.mapAllRoots(document) { root ->
            MtTree.mapTopDown(root) { node ->
                node.copy(
                    props =
                        node.props.map { prop ->
                            MtProp(
                                prop.name,
                                prop.value.mapValues { value ->
                                    if (value is MtValue.TokenRef && value.name == from) {
                                        MtValue.TokenRef(to)
                                    } else {
                                        value
                                    }
                                },
                            )
                        },
                )
            }
        }

    /**
     * Changes every node of one kind to another kind.
     */
    public fun changeKind(
        document: MtDocument,
        from: String,
        to: String,
    ): MtDocument =
        MtDocumentOps.mapAllRoots(document) { root ->
            MtTree.mapTopDown(root) { node ->
                if (node.kind == from) node.copy(kind = to) else node
            }
        }
}
