export const FEED_SORT_MODES = [
  { id: "FOR_YOU", label: "For You" },
  { id: "TRENDING", label: "Trending" },
  { id: "LATEST", label: "Latest" }
];

export const CONTENT_TYPES = [
  { id: "PHOTO", label: "Photo", badgeBg: "rgba(24,119,242,0.12)", badgeColor: "#1877F2" },
  { id: "TEXT", label: "Text", badgeBg: "rgba(10,102,194,0.12)", badgeColor: "#0A66C2" },
  { id: "REEL", label: "Reel", badgeBg: "rgba(24,119,242,0.16)", badgeColor: "#166FE5" },
  { id: "LONG_VIDEO", label: "Long Video", badgeBg: "rgba(15,23,42,0.08)", badgeColor: "#1E3A8A" }
];

export function emptySignals() {
  return {
    likedTags: {},
    watchedTags: {},
    searchedTags: {},
    preferredCreators: {},
    viewedPostIds: []
  };
}

export function parseKeywords(raw) {
  return [...new Set(
    String(raw || "")
      .split(/[,\s\n]+/)
      .map((s) => s.trim().replace(/^#/, "").toLowerCase())
      .filter(Boolean)
  )].slice(0, 15);
}

export function parseHashtags(raw) {
  return [...new Set(
    String(raw || "")
      .split(/[,\s\n]+/)
      .map((s) => s.trim().replace(/^#/, "").toLowerCase().replace(/[^a-z0-9_]+/g, ""))
      .filter(Boolean)
      .map((t) => `#${t}`)
  )].slice(0, 15);
}

export function extractAllTags(post) {
  const tokens = [];
  (post.keywords || []).forEach((k) => tokens.push(String(k).toLowerCase().replace(/^#/, "")));
  (post.hashtags || []).forEach((h) => tokens.push(String(h).toLowerCase().replace(/^#/, "")));
  const combined = `${post.title || ""} ${post.caption || ""}`;
  const matches = combined.match(/#([A-Za-z0-9_]+)/g) || [];
  matches.forEach((m) => tokens.push(m.slice(1).toLowerCase()));
  return [...new Set(tokens.filter(Boolean))];
}

export function computeEngagementScore(post) {
  const likes = (post.likedByUserIds || []).length;
  const comments = (post.comments || []).length;
  const shares = post.sharesCount || 0;
  const views = post.viewsCount || 0;
  const promoBoost = post.promotionInfo ? 28.0 : 0.0;
  return likes * 3.0 + comments * 4.5 + shares * 5.0 + views * 1.2 + promoBoost;
}

export function computeAffinity(post, signals) {
  const s = signals || emptySignals();
  const tags = extractAllTags(post);
  let score = 0;
  let bestMatchedTag = null;
  let bestMatchedWeight = 0;

  for (const tag of tags) {
    const weight =
      (s.likedTags?.[tag] || 0) * 2.2 +
      (s.watchedTags?.[tag] || 0) * 1.8 +
      (s.searchedTags?.[tag] || 0) * 2.5;
    if (weight > 0) {
      score += weight;
      if (weight > bestMatchedWeight) {
        bestMatchedWeight = weight;
        bestMatchedTag = tag;
      }
    }
  }

  const creatorWeight = s.preferredCreators?.[post.creator?.id] || 0;
  score += creatorWeight * 1.5;

  return { score, bestMatchedTag };
}

export function rankPosts(posts, signals, sortMode = "FOR_YOU", searchQuery = "", nowMillis = Date.now()) {
  const normalizedQuery = String(searchQuery || "").trim().toLowerCase();
  const filtered = !normalizedQuery
    ? posts
    : posts.filter((post) => {
        const qToken = normalizedQuery.replace(/^#/, "");
        const typeObj = CONTENT_TYPES.find((t) => t.id === post.type);
        const typeLabel = typeObj ? typeObj.label.toLowerCase() : "";
        return (
          (post.title || "").toLowerCase().includes(normalizedQuery) ||
          (post.caption || "").toLowerCase().includes(normalizedQuery) ||
          (post.creator?.fullName || "").toLowerCase().includes(normalizedQuery) ||
          (post.creator?.username || "").toLowerCase().includes(normalizedQuery) ||
          typeLabel.includes(normalizedQuery) ||
          (post.keywords || []).some((k) => k.toLowerCase().includes(qToken)) ||
          (post.hashtags || []).some((h) => h.toLowerCase().includes(qToken))
        );
      });

  const scored = filtered.map((post) => {
    const engagementScore = computeEngagementScore(post);
    const { score: affinityScore, bestMatchedTag } = computeAffinity(post, signals);
    const ageHours = post.createdAtMillis > 0 ? Math.max(0, nowMillis - post.createdAtMillis) / 3600000 : 0;
    const recencyBoost = Math.max(0, 24 - ageHours * 0.8);
    const totalScore = affinityScore * 2.4 + engagementScore + recencyBoost;

    let reasonLabel = "Fresh Upload";
    if (post.promotionInfo && affinityScore > 0.5 && bestMatchedTag) {
      reasonLabel = `Boosted • Matched #${bestMatchedTag}`;
    } else if (post.promotionInfo) {
      reasonLabel = "Promoted Reach Boost";
    } else if (bestMatchedTag) {
      reasonLabel = `Matched #${bestMatchedTag} • Engagement ${Math.round(engagementScore)}`;
    } else if (engagementScore >= 12) {
      reasonLabel = `Trending • Reach Score ${Math.round(engagementScore)}`;
    } else if ((post.viewsCount || 0) > 0 || (post.likedByUserIds || []).length > 0) {
      reasonLabel = `Engagement Score ${Math.round(engagementScore)}`;
    }

    return { post, engagementScore, affinityScore, totalScore, reasonLabel };
  });

  if (sortMode === "TRENDING") {
    return scored.sort((a, b) => b.engagementScore - a.engagementScore || b.post.createdAtMillis - a.post.createdAtMillis);
  }
  if (sortMode === "LATEST") {
    return scored.sort((a, b) => b.post.createdAtMillis - a.post.createdAtMillis);
  }
  return scored.sort((a, b) => b.totalScore - a.totalScore || b.post.createdAtMillis - a.post.createdAtMillis);
}

export function recommendedNextVideos(posts, excludePostId, signals) {
  const videos = posts.filter((p) => (p.type === "LONG_VIDEO" || p.type === "REEL") && p.id !== excludePostId);
  return rankPosts(videos, signals, "FOR_YOU");
}

export function boostSignals(current, post, { fromLike = false, fromWatch = false, fromShareOrComment = false } = {}) {
  const base = current || emptySignals();
  const tags = extractAllTags(post);
  const likedTags = { ...(base.likedTags || {}) };
  const watchedTags = { ...(base.watchedTags || {}) };
  const preferredCreators = { ...(base.preferredCreators || {}) };
  const viewedSet = new Set(base.viewedPostIds || []);

  if (fromLike || fromShareOrComment) {
    const delta = fromShareOrComment ? 1.5 : 1.0;
    tags.forEach((tag) => {
      likedTags[tag] = (likedTags[tag] || 0) + delta;
    });
    if (post.creator?.id) {
      preferredCreators[post.creator.id] = (preferredCreators[post.creator.id] || 0) + delta;
    }
  }
  if (fromWatch) {
    tags.forEach((tag) => {
      watchedTags[tag] = (watchedTags[tag] || 0) + 1.0;
    });
    if (post.creator?.id) {
      preferredCreators[post.creator.id] = (preferredCreators[post.creator.id] || 0) + 0.6;
    }
    viewedSet.add(post.id);
  }

  return {
    ...base,
    likedTags,
    watchedTags,
    preferredCreators,
    viewedPostIds: [...viewedSet]
  };
}

export function boostSearchedQuery(current, rawQuery) {
  const base = current || emptySignals();
  const tokens = String(rawQuery || "")
    .split(/[,\s\n]+/)
    .map((t) => t.trim().replace(/^#/, "").toLowerCase())
    .filter((t) => t.length >= 2);
  if (!tokens.length) return base;
  const searchedTags = { ...(base.searchedTags || {}) };
  tokens.forEach((token) => {
    searchedTags[token] = (searchedTags[token] || 0) + 1.2;
  });
  return { ...base, searchedTags };
}

export function formatCompactCount(count) {
  const n = Number(count || 0);
  if (n >= 1000000) return `${(n / 1000000).toFixed(1).replace(/\.0$/, "")}M`;
  if (n >= 1000) return `${(n / 1000).toFixed(1).replace(/\.0$/, "")}K`;
  return String(n);
}

export function formatDurationMmSs(seconds) {
  const safe = Math.max(0, Math.floor(seconds || 0));
  const mins = String(Math.floor(safe / 60)).padStart(2, "0");
  const secs = String(safe % 60).padStart(2, "0");
  return `${mins}:${secs}`;
}

export function estimateReachRange(budgetBdt, durationDays) {
  const min = Math.floor(budgetBdt * 4.5 + durationDays * 320);
  const max = Math.floor(budgetBdt * 11.2 + durationDays * 780);
  return `${formatCompactCount(min)} – ${formatCompactCount(max)} people`;
}
