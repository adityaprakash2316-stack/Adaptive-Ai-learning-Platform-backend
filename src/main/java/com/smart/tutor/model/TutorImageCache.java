package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Caches a resolved image against the normalized imageQuery text that
 * produced it (see ImageLookupService#normalize), so repeat requests for the
 * same visual (e.g. many students hitting "slope of a line graph" across
 * different sessions) skip the Wikimedia Commons round-trip entirely.
 *
 * Deliberately a flat key/value cache rather than keyed by concept: the same
 * imageQuery phrase can recur across different concepts and different
 * sessions, and the LLM's phrasing (not the concept id) is what actually
 * determines what Commons returns.
 */
@Entity
@Table(name = "tutor_image_cache")
public class TutorImageCache {

    @Id
    @Column(name = "query_key", length = 300)
    private String queryKey;

    @Column(name = "image_url", length = 1000, nullable = false)
    private String imageUrl;

    @Column(name = "alt", length = 500)
    private String alt;

    @Column(name = "attribution_url", length = 1000)
    private String attributionUrl;

    @Column(name = "cached_at", nullable = false)
    private LocalDateTime cachedAt = LocalDateTime.now();

    public TutorImageCache() {}

    public String getQueryKey() { return queryKey; }
    public void setQueryKey(String queryKey) { this.queryKey = queryKey; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAlt() { return alt; }
    public void setAlt(String alt) { this.alt = alt; }

    public String getAttributionUrl() { return attributionUrl; }
    public void setAttributionUrl(String attributionUrl) { this.attributionUrl = attributionUrl; }

    public LocalDateTime getCachedAt() { return cachedAt; }
    public void setCachedAt(LocalDateTime cachedAt) { this.cachedAt = cachedAt; }
}