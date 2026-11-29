package model;

import java.util.ArrayList;
import java.util.List;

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
        // 정답 번호가 선택지 범위를 벗어나면 데이터 입력 실수이므로 바로 알려준다.
        if (truthOptions == null || correctTruthIndex < 0 || correctTruthIndex >= truthOptions.length) {
            throw new IllegalArgumentException(
                    "correctTruthIndex가 진실 선택지 범위를 벗어났습니다: " + correctTruthIndex);
        }
        this.caseNumber = caseNumber;
        this.title = title;
        this.clientName = clientName;
        this.totalDays = totalDays;
        this.setting = setting;
        this.briefing = briefing;
        this.posts = posts.clone();
        this.evidences = evidences.clone();
        this.truthOptions = truthOptions.clone();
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

    // 배열 원본이 아니라 복사본을 돌려준다. (캡슐화)
    public Post[] getPosts() {
        return posts.clone();
    }

    public Evidence[] getEvidences() {
        return evidences.clone();
    }

    public String[] getTruthOptions() {
        return truthOptions.clone();
    }

    public int getCorrectTruthIndex() {
        return correctTruthIndex;
    }

    public String getEndingSummary() {
        return endingSummary;
    }

    // 단서 번호로 단서를 찾는다. 없으면 null.
    public Evidence findEvidenceById(int id) {
        for (Evidence e : evidences) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    // 해당 일차에 해금되는 단서 목록을 돌려준다.
    public List<Evidence> getEvidencesByUnlockDay(int day) {
        List<Evidence> result = new ArrayList<>();
        for (Evidence e : evidences) {
            if (e.getUnlockDay() == day) {
                result.add(e);
            }
        }
        return result;
    }
}
