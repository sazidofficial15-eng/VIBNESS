package com.example.model

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * YouTube-style Recommendation & Engagement Ranking Algorithm.
 *
 * Ranks posts and videos using:
 * 1) Engagement Score = likes * 3.0 + comments * 4.5 + shares * 5.0 + views * 1.2 + promotedBoost
 * 2) Personal Affinity Score = sum of matched keywords, hashtags, and creator history from viewer signals
 * 3) Recency Boost = fresh uploads get initial discovery lift
 */
object RecommendationEngine {

    fun parseKeywords(raw: String): List<String> =
        raw.split(",", " ", "\n")
            .map { it.trim().removePrefix("#").lowercase() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(15)

    fun parseHashtags(raw: String): List<String> =
        raw.split(",", " ", "\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { token ->
                val cleaned = token.removePrefix("#").lowercase().replace(Regex("[^a-z0-9_]+"), "")
                if (cleaned.isNotBlank()) "#$cleaned" else ""
            }
            .filter { it.length > 1 }
            .distinct()
            .take(15)

    fun extractAllTags(post: VibnessPost): List<String> {
        val rawTokens = mutableListOf<String>()
        rawTokens.addAll(post.keywords.map { it.lowercase().removePrefix("#") })
        rawTokens.addAll(post.hashtags.map { it.lowercase().removePrefix("#") })
        val captionHashtags = Regex("#([A-Za-z0-9_]+)")
            .findAll("${post.title} ${post.caption}")
            .map { it.groupValues[1].lowercase() }
        rawTokens.addAll(captionHashtags)
        return rawTokens.filter { it.isNotBlank() }.distinct()
    }

    fun computeEngagementScore(post: VibnessPost): Double {
        val likesScore = post.likesCount * 3.0
        val commentsScore = post.comments.size * 4.5
        val sharesScore = post.sharesCount * 5.0
        val viewsScore = post.viewsCount * 1.2
        val promoBoost = if (post.isPromoted) 28.0 else 0.0
        return likesScore + commentsScore + sharesScore + viewsScore + promoBoost
    }

    fun computeAffinity(
        post: VibnessPost,
        signals: ViewerSignals
    ): Pair<Double, String?> {
        val tags = extractAllTags(post)
        var score = 0.0
        var bestMatchedTag: String? = null
        var bestMatchedWeight = 0.0

        for (tag in tags) {
            val weight = (signals.likedTags[tag] ?: 0.0) * 2.2 +
                (signals.watchedTags[tag] ?: 0.0) * 1.8 +
                (signals.searchedTags[tag] ?: 0.0) * 2.5
            if (weight > 0.0) {
                score += weight
                if (weight > bestMatchedWeight) {
                    bestMatchedWeight = weight
                    bestMatchedTag = tag
                }
            }
        }

        val creatorWeight = signals.preferredCreators[post.creator.id] ?: 0.0
        score += creatorWeight * 1.5

        return score to bestMatchedTag
    }

    fun rankPosts(
        posts: List<VibnessPost>,
        signals: ViewerSignals,
        sortMode: FeedSortMode,
        searchQuery: String = "",
        nowMillis: Long = System.currentTimeMillis()
    ): List<RankedPost> {
        val normalizedQuery = searchQuery.trim().lowercase()
        val filtered = if (normalizedQuery.isBlank()) {
            posts
        } else {
            val queryToken = normalizedQuery.removePrefix("#")
            posts.filter { post ->
                post.title.lowercase().contains(normalizedQuery) ||
                    post.caption.lowercase().contains(normalizedQuery) ||
                    post.creator.fullName.lowercase().contains(normalizedQuery) ||
                    post.creator.username.lowercase().contains(normalizedQuery) ||
                    post.type.label.lowercase().contains(normalizedQuery) ||
                    post.keywords.any { it.lowercase().contains(queryToken) } ||
                    post.hashtags.any { it.lowercase().contains(queryToken) }
            }
        }

        val scored = filtered.map { post ->
            val engagement = computeEngagementScore(post)
            val (affinity, matchedTag) = computeAffinity(post, signals)
            val ageHours = if (post.createdAtMillis > 0L) {
                ((nowMillis - post.createdAtMillis).coerceAtLeast(0L) / 3_600_000.0)
            } else {
                0.0
            }
            val recencyBoost = max(0.0, 24.0 - ageHours * 0.8)
            val totalScore = affinity * 2.4 + engagement + recencyBoost

            val reason = when {
                post.isPromoted && affinity > 0.5 -> "Boosted • Matched #$matchedTag"
                post.isPromoted -> "Promoted Reach Boost"
                matchedTag != null -> "Matched #$matchedTag • Engagement ${engagement.roundToInt()}"
                engagement >= 12.0 -> "Trending • Reach Score ${engagement.roundToInt()}"
                post.viewsCount > 0 || post.likesCount > 0 -> "Engagement Score ${engagement.roundToInt()}"
                else -> "Fresh Upload"
            }

            RankedPost(
                post = post,
                engagementScore = engagement,
                affinityScore = affinity,
                totalScore = totalScore,
                reasonLabel = reason
            )
        }

        return when (sortMode) {
            FeedSortMode.FOR_YOU -> scored.sortedWith(
                compareByDescending<RankedPost> { it.totalScore }
                    .thenByDescending { it.post.createdAtMillis }
            )
            FeedSortMode.TRENDING -> scored.sortedWith(
                compareByDescending<RankedPost> { it.engagementScore }
                    .thenByDescending { it.post.createdAtMillis }
            )
            FeedSortMode.LATEST -> scored.sortedByDescending { it.post.createdAtMillis }
        }
    }

    fun recommendedNextVideos(
        videos: List<VibnessPost>,
        excludePostId: String?,
        signals: ViewerSignals
    ): List<RankedPost> {
        return rankPosts(
            posts = videos.filter { it.id != excludePostId },
            signals = signals,
            sortMode = FeedSortMode.FOR_YOU
        )
    }

    fun boostSignals(
        current: ViewerSignals,
        post: VibnessPost,
        fromLike: Boolean = false,
        fromWatch: Boolean = false,
        fromShareOrComment: Boolean = false
    ): ViewerSignals {
        val tags = extractAllTags(post)
        val liked = current.likedTags.toMutableMap()
        val watched = current.watchedTags.toMutableMap()
        val creators = current.preferredCreators.toMutableMap()

        if (fromLike || fromShareOrComment) {
            val delta = if (fromShareOrComment) 1.5 else 1.0
            tags.forEach { tag -> liked[tag] = (liked[tag] ?: 0.0) + delta }
            creators[post.creator.id] = (creators[post.creator.id] ?: 0.0) + delta
        }
        if (fromWatch) {
            tags.forEach { tag -> watched[tag] = (watched[tag] ?: 0.0) + 1.0 }
            creators[post.creator.id] = (creators[post.creator.id] ?: 0.0) + 0.6
        }

        return current.copy(
            likedTags = liked,
            watchedTags = watched,
            preferredCreators = creators,
            viewedPostIds = if (fromWatch) current.viewedPostIds + post.id else current.viewedPostIds
        )
    }

    fun boostSearchedQuery(
        current: ViewerSignals,
        rawQuery: String
    ): ViewerSignals {
        val tokens = rawQuery.split(",", " ", "\n")
            .map { it.trim().removePrefix("#").lowercase() }
            .filter { it.length >= 2 }
        if (tokens.isEmpty()) return current

        val searched = current.searchedTags.toMutableMap()
        tokens.forEach { token ->
            searched[token] = (searched[token] ?: 0.0) + 1.2
        }
        return current.copy(searchedTags = searched)
    }
}
