package com.pvpclient.knowledge;

/**
 * A verified GitHub research repository. Every field is checked against the
 * GitHub API — see docs/RESEARCH.md for the verification log.
 */
public class ResearchRepo {
    private String name;
    private String url;
    private String purpose;
    private String relevantFiles;
    private String mechanics;
    private String license;
    private String minecraftVersions;
    private boolean maintained;
    private String lastPush;
    private String whatToLearn;

    public ResearchRepo() {
    }

    public ResearchRepo(String name, String url, String purpose, String relevantFiles, String mechanics,
                        String license, String minecraftVersions, boolean maintained, String lastPush, String whatToLearn) {
        this.name = name;
        this.url = url;
        this.purpose = purpose;
        this.relevantFiles = relevantFiles;
        this.mechanics = mechanics;
        this.license = license;
        this.minecraftVersions = minecraftVersions;
        this.maintained = maintained;
        this.lastPush = lastPush;
        this.whatToLearn = whatToLearn;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getRelevantFiles() {
        return relevantFiles;
    }

    public String getMechanics() {
        return mechanics;
    }

    public String getLicense() {
        return license;
    }

    public String getMinecraftVersions() {
        return minecraftVersions;
    }

    public boolean isMaintained() {
        return maintained;
    }

    public String getLastPush() {
        return lastPush;
    }

    public String getWhatToLearn() {
        return whatToLearn;
    }
}
