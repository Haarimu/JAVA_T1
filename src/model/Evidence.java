package model;

public class Evidence {
    private final int id;
    private final String category;      // 편지, 기록물, 인물 증언, 물건[cite: 278]
    private final String originChannel; // 편지, 전화, 장부, 신문, 메모 등
    private final String keyword;       // 수집할 핵심 키워드
    private final String description;
    private final int unlockDay;      // 1~4일차 중 해금/조사하기 좋은 일차
    private final boolean keyClue;    // 핵심/반전 단서 여부
    private boolean collected;

    public Evidence(int id, String category, String originChannel, String keyword,
                    String description, int unlockDay, boolean keyClue) {
        this.id = id;
        this.category = category;
        this.originChannel = originChannel;
        this.keyword = keyword;
        this.description = description;
        this.unlockDay = unlockDay;
        this.keyClue = keyClue;
        this.collected = false;
    }

    public int getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getOriginChannel() {
        return originChannel;
    }

    public String getKeyword() {
        return keyword;
    }

    public String getDescription() {
        return description;
    }

    public int getUnlockDay() {
        return unlockDay;
    }

    public boolean isKeyClue() {
        return keyClue;
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        this.collected = true;
    }

    @Override
    public String toString() {
        String mark = collected ? "[수집완료]" : "[미수집]";
        return String.format("%s #%d | 구분:%s | 출처:%s | 키워드:<%s> | %s",
                mark, id, category, originChannel, keyword, description);
    }
}