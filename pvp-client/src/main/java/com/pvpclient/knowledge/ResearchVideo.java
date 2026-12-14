package com.pvpclient.knowledge;

/**
 * A YouTube research video. Summaries describe titles/descriptions only —
 * the client never claims to have watched a video. See docs/RESEARCH.md.
 */
public class ResearchVideo {
    private String title;
    private String channel;
    private String url;
    private String topic;
    private String summary;
    private String mechanics;
    private String timestamps;
    private boolean addedToLibrary;

    public ResearchVideo() {
    }

    public ResearchVideo(String title, String channel, String url, String topic,
                         String summary, String mechanics, String timestamps) {
        this.title = title;
        this.channel = channel;
        this.url = url;
        this.topic = topic;
        this.summary = summary;
        this.mechanics = mechanics;
        this.timestamps = timestamps;
        this.addedToLibrary = false;
    }

    public String getTitle() {
        return title;
    }

    public String getChannel() {
        return channel;
    }

    public String getUrl() {
        return url;
    }

    public String getTopic() {
        return topic;
    }

    public String getSummary() {
        return summary;
    }

    public String getMechanics() {
        return mechanics;
    }

    public String getTimestamps() {
        return timestamps;
    }

    public boolean isAddedToLibrary() {
        return addedToLibrary;
    }

    public void setAddedToLibrary(boolean addedToLibrary) {
        this.addedToLibrary = addedToLibrary;
    }

    public boolean matches(String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String lower = query.toLowerCase();
        return title.toLowerCase().contains(lower)
                || topic.toLowerCase().contains(lower)
                || mechanics.toLowerCase().contains(lower)
                || summary.toLowerCase().contains(lower);
    }
}
