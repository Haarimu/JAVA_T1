package model;

import java.util.ArrayList;
import java.util.List;

public class CaseFile {

    // Q1~Q4처럼 여러 단계의 질문을 담기 위한 내부 클래스.
    public static class Question {
        private final String prompt;
        private final String[] options;
        private final int correctIndex; // 0부터 시작

        public Question(String prompt, String[] options, int correctIndex) {
            if (options == null || correctIndex < 0 || correctIndex >= options.length) {
                throw new IllegalArgumentException(
                        "correctIndex가 선택지 범위를 벗어났습니다: " + correctIndex);
            }
            this.prompt = prompt == null ? "" : prompt;
            this.options = options.clone();
            this.correctIndex = correctIndex;
        }

        public String getPrompt() {
            return prompt;
        }

        public String[] getOptions() {
            return options.clone();
        }

        public int getCorrectIndex() {
            return correctIndex;
        }

        public boolean isCorrect(int index) {
            return index == correctIndex;
        }
    }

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
    private final Question[] questions;  // Q1~Q4. 기존 생성자로 만들면 Q1 하나만 들어 있다.

    // 4일차 핵심 진행 상태
    private boolean confronted;        // 추궁 여부
    private boolean contactCompleted;  // 연락 완료
    private boolean silverCageKeyObtained; // 은제 새장 열쇠 획득
    private boolean reunionCompleted;  // 재회 완료

    // 기존 생성자: 시그니처 유지. 진실 선택지를 Q1 하나로 취급한다.
    public CaseFile(int caseNumber, String title, String clientName, int totalDays,
                    String setting, String briefing, Post[] posts, Evidence[] evidences,
                    String[] truthOptions, int correctTruthIndex, String endingSummary) {
        this(caseNumber, title, clientName, totalDays, setting, briefing, posts, evidences,
                legacyQuestions(truthOptions, correctTruthIndex), endingSummary);
    }

    // 신규 생성자: Q1~Q4 다중 질문. questions[0]이 기존 getTruthOptions()/getCorrectTruthIndex()에 대응한다.
    public CaseFile(int caseNumber, String title, String clientName, int totalDays,
                    String setting, String briefing, Post[] posts, Evidence[] evidences,
                    Question[] questions, String endingSummary) {
        if (questions == null || questions.length == 0 || questions[0] == null) {
            throw new IllegalArgumentException("질문(Q1)이 최소 1개는 필요합니다.");
        }
        this.caseNumber = caseNumber;
        this.title = title;
        this.clientName = clientName;
        this.totalDays = totalDays;
        this.setting = setting;
        this.briefing = briefing;
        this.posts = posts == null ? new Post[0] : posts.clone();
        this.evidences = evidences == null ? new Evidence[0] : evidences.clone();
        this.questions = questions.clone();
        this.truthOptions = questions[0].getOptions();
        this.correctTruthIndex = questions[0].getCorrectIndex();
        this.endingSummary = endingSummary;
    }

    // 기존 생성자의 정답 번호 검증을 그대로 유지하면서 Q1 하나짜리 배열을 만든다.
    private static Question[] legacyQuestions(String[] truthOptions, int correctTruthIndex) {
        // 정답 번호가 선택지 범위를 벗어나면 데이터 입력 실수이므로 바로 알려준다.
        if (truthOptions == null || correctTruthIndex < 0 || correctTruthIndex >= truthOptions.length) {
            throw new IllegalArgumentException(
                    "correctTruthIndex가 진실 선택지 범위를 벗어났습니다: " + correctTruthIndex);
        }
        return new Question[] { new Question("", truthOptions, correctTruthIndex) };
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

    // ===== 게시물 조회 =====

    // 해당 일차 게시물 목록. (Post 생성 시 unlockDay를 넣은 경우에만 걸린다)
    public List<Post> getPostsByDay(int day) {
        List<Post> result = new ArrayList<>();
        for (Post p : posts) {
            if (p.getUnlockDay() == day) {
                result.add(p);
            }
        }
        return result;
    }

    // 게시물 ID로 찾는다. 없으면 null.
    public Post findPostById(String postId) {
        if (postId == null) {
            return null;
        }
        for (Post p : posts) {
            if (p.getId().equals(postId.trim())) {
                return p;
            }
        }
        return null;
    }

    // ===== 단서 조회 =====

    // 증거 코드(E01~E14)로 찾는다. 없으면 null.
    public Evidence findEvidenceByCode(String code) {
        if (code == null) {
            return null;
        }
        for (Evidence e : evidences) {
            if (e.getCode().equalsIgnoreCase(code.trim())) {
                return e;
            }
        }
        return null;
    }

    // 키워드(복수 키워드 포함) 또는 키워드 코드(K01 등)와 일치하는 단서 목록.
    public List<Evidence> findEvidencesByKeyword(String input) {
        List<Evidence> result = new ArrayList<>();
        for (Evidence e : evidences) {
            if (e.matchesKeyword(input) || e.matchesKeywordCode(input)) {
                result.add(e);
            }
        }
        return result;
    }

    public List<Evidence> getCollectedEvidences() {
        List<Evidence> result = new ArrayList<>();
        for (Evidence e : evidences) {
            if (e.isCollected()) {
                result.add(e);
            }
        }
        return result;
    }

    public int getCollectedCount() {
        return getCollectedEvidences().size();
    }

    public List<Evidence> getKeyClues() {
        List<Evidence> result = new ArrayList<>();
        for (Evidence e : evidences) {
            if (e.isKeyClue()) {
                result.add(e);
            }
        }
        return result;
    }

    // 모든 핵심 단서를 수집했는지 확인한다.
    public boolean hasAllKeyClues() {
        for (Evidence e : evidences) {
            if (e.isKeyClue() && !e.isCollected()) {
                return false;
            }
        }
        return true;
    }

    // ===== 다중 질문 (Q1~Q4) =====

    public int getQuestionCount() {
        return questions.length;
    }

    // index는 0부터 (Q1 = 0). 범위를 벗어나면 null.
    public Question getQuestion(int index) {
        if (index < 0 || index >= questions.length) {
            return null;
        }
        return questions[index];
    }

    public boolean checkAnswer(int questionIndex, int optionIndex) {
        Question q = getQuestion(questionIndex);
        return q != null && q.isCorrect(optionIndex);
    }

    // ===== 4일차 진행 상태 =====

    public boolean isConfronted() {
        return confronted;
    }

    public void setConfronted(boolean confronted) {
        this.confronted = confronted;
    }

    public boolean isContactCompleted() {
        return contactCompleted;
    }

    public void setContactCompleted(boolean contactCompleted) {
        this.contactCompleted = contactCompleted;
    }

    public boolean isSilverCageKeyObtained() {
        return silverCageKeyObtained;
    }

    public void setSilverCageKeyObtained(boolean silverCageKeyObtained) {
        this.silverCageKeyObtained = silverCageKeyObtained;
    }

    public boolean isReunionCompleted() {
        return reunionCompleted;
    }

    public void setReunionCompleted(boolean reunionCompleted) {
        this.reunionCompleted = reunionCompleted;
    }

    // 4일차 진행 4개가 모두 끝났는지.
    public boolean isDay4Cleared() {
        return confronted && contactCompleted && silverCageKeyObtained && reunionCompleted;
    }

    // 새 게임/재도전: 진행 상태와 단서 수집 여부를 초기화한다.
    public void resetProgress() {
        confronted = false;
        contactCompleted = false;
        silverCageKeyObtained = false;
        reunionCompleted = false;
        for (Evidence e : evidences) {
            e.resetCollected();
        }
    }
}
