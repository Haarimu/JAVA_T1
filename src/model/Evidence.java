package model;

public class Evidence {
    private final int id;
    private final String category;      // 편지, 기록물, 인물 증언, 물건
    private final String originChannel; // 편지, 전화, 장부, 신문, 메모 등
    private final String keyword;       // 수집할 핵심 키워드
    private final String description;
    private final int unlockDay;        // 1~4일차 중 해금/조사하기 좋은 일차
    private final boolean keyClue;      // 핵심/반전 단서 여부
    private final String role;          // 단서의 역할: 인물 발견, 장소 확장, 모순 발견, 가설 뒤집기, 최종 증명
    private boolean collected;

    // 기존 생성자: 시그니처를 그대로 유지해서 다른 패키지 코드가 깨지지 않게 한다.
    public Evidence(int id, String category, String originChannel, String keyword,
                    String description, int unlockDay, boolean keyClue) {
        this(id, category, originChannel, keyword, description, unlockDay, keyClue, "");
    }

    // 새 생성자: 단서 역할(role)까지 받는다.
    public Evidence(int id, String category, String originChannel, String keyword,
                    String description, int unlockDay, boolean keyClue, String role) {
        this.id = id;
        this.category = category;
        this.originChannel = originChannel;
        this.keyword = keyword;
        this.description = description;
        this.unlockDay = unlockDay;
        this.keyClue = keyClue;
        this.role = role;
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

    public String getRole() {
        return role;
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        this.collected = true;
    }

    // 입력한 키워드가 이 단서의 키워드와 같은지 확인한다. (앞뒤 공백, 대소문자 무시)
    public boolean matchesKeyword(String input) {
        if (input == null) {
            return false;
        }
        return keyword.equalsIgnoreCase(input.trim());
    }

    @Override
    public String toString() {
        String mark = collected ? "[수집완료]" : "[미수집]";
        return String.format("%s #%d | 구분:%s | 출처:%s | 키워드:<%s> | %s",
                mark, id, category, originChannel, keyword, description);
    }
}