package model;

public class CaseFile {
    private final int caseNumber;
    private final String title;
    private final String clientName;
    private final int totalDays;
    private final String setting;
    private final String briefing;
    private final Post[] posts;
    private final Evidence[] evidences;
    private final String[] truthOptions;
    private final int correctTruthIndex; // 0부터 시작하는 정답 선택지 번호
    private final String endingSummary;

    public CaseFile(int caseNumber, String title, String clientName, int totalDays,
                    String setting, String briefing, Post[] posts, Evidence[] evidences,
                    String[] truthOptions, int correctTruthIndex, String endingSummary) {
        this.caseNumber = caseNumber;
        this.title = title;
        this.clientName = clientName;
        this.totalDays = totalDays;
        this.setting = setting;
        this.briefing = briefing;
        this.posts = posts;
        this.evidences = evidences;
        this.truthOptions = truthOptions;
        this.correctTruthIndex = correctTruthIndex;
        this.endingSummary = endingSummary;
    }

    public int getCaseNumber() {
        return caseNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getClientName() {
        return clientName;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public String getSetting() {
        return setting;
    }

    public String getBriefing() {
        return briefing;
    }

    public Post[] getPosts() {
        return posts;
    }

    public Evidence[] getEvidences() {
        return evidences;
    }

    public String[] getTruthOptions() {
        return truthOptions;
    }

    public int getCorrectTruthIndex() {
        return correctTruthIndex;
    }

    public String getEndingSummary() {
        return endingSummary;
    }
}