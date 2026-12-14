package com.pvpclient.knowledge;

/**
 * One searchable knowledge-library entry: mechanic, explanation, version,
 * relevant settings, source links, research notes and verification date.
 */
public class KnowledgeEntry {
    private String id;
    private String mechanic;
    private String category;
    private String explanation;
    private String minecraftVersion;
    private String relevantSettings;
    private String sourceLinks;
    private String researchNotes;
    private String lastVerified;

    public KnowledgeEntry() {
    }

    public KnowledgeEntry(String id, String mechanic, String category, String explanation,
                          String minecraftVersion, String relevantSettings, String sourceLinks,
                          String researchNotes, String lastVerified) {
        this.id = id;
        this.mechanic = mechanic;
        this.category = category;
        this.explanation = explanation;
        this.minecraftVersion = minecraftVersion;
        this.relevantSettings = relevantSettings;
        this.sourceLinks = sourceLinks;
        this.researchNotes = researchNotes;
        this.lastVerified = lastVerified;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMechanic() {
        return mechanic;
    }

    public void setMechanic(String mechanic) {
        this.mechanic = mechanic;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getMinecraftVersion() {
        return minecraftVersion;
    }

    public void setMinecraftVersion(String minecraftVersion) {
        this.minecraftVersion = minecraftVersion;
    }

    public String getRelevantSettings() {
        return relevantSettings;
    }

    public void setRelevantSettings(String relevantSettings) {
        this.relevantSettings = relevantSettings;
    }

    public String getSourceLinks() {
        return sourceLinks;
    }

    public void setSourceLinks(String sourceLinks) {
        this.sourceLinks = sourceLinks;
    }

    public String getResearchNotes() {
        return researchNotes;
    }

    public void setResearchNotes(String researchNotes) {
        this.researchNotes = researchNotes;
    }

    public String getLastVerified() {
        return lastVerified;
    }

    public void setLastVerified(String lastVerified) {
        this.lastVerified = lastVerified;
    }

    public boolean matches(String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String lower = query.toLowerCase();
        return mechanic.toLowerCase().contains(lower)
                || category.toLowerCase().contains(lower)
                || explanation.toLowerCase().contains(lower)
                || relevantSettings.toLowerCase().contains(lower)
                || researchNotes.toLowerCase().contains(lower);
    }
}
