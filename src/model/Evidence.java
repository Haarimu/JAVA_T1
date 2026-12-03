package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Evidence {
    private final int id;
    private final String code;                 // 기획서 v2 고정 증거 코드 (E01~E14)
    private final String category;             // 편지, 기록물, 인물 증언, 물건
    private final String originChannel;        // 편지, 전화, 장부, 신문, 메모 등
    private final String keyword;              // 대표 키워드 (keywords의 첫 번째)
    private final List<String> keywords;       // 수집에 인정되는 키워드 전체
    private final List<String> keywordCodes;   // 키워드 코드 (K01~K16)
    private final String description;
    private final int unlockDay;               // 1~4일차 중 해금/조사하기 좋은 일차
    private final boolean keyClue;             // 핵심/반전 단서 여부
    private final String role;                 // 인물 발견, 장소 확장, 모순 발견, 가설 뒤집기, 최종 증명
    private boolean collected;

    // 기존 생성자: 시그니처를 그대로 유지해서 다른 패키지 코드가 깨지지 않게 한다.
    public Evidence(int id, String category, String originChannel, String keyword,
                    String description, int unlockDay, boolean keyClue) {
        this(id, category, originChannel, keyword, description, unlockDay, keyClue, "");
    }

    // 기존 생성자: 단서 역할(role)까지 받는다. 시그니처 유지.
    public Evidence(int id, String category, String originChannel, String keyword,
                    String description, int unlockDay, boolean keyClue, String role) {
        this(id, String.format("E%02d", id), category, originChannel,
                singleKeyword(keyword), new ArrayList<String>(),
                description, unlockDay, keyClue, role);
    }

    // 신규 생성자: 고정 증거 코드 + 복수 키워드 + 키워드 코드 지원.
    public Evidence(int id, String code, String category, String originChannel,
                    List<String> keywords, List<String> keywordCodes,
                    String description, int unlockDay, boolean keyClue, String role) {
        this.id = id;
        this.code = (code == null || code.trim().isEmpty())
                ? String.format("E%02d", id) : code.trim().toUpperCase();
        this.category = nz(category);
        this.originChannel = nz(originChannel);
        this.keywords = cleanList(keywords, false);
        this.keywordCodes = cleanList(keywordCodes, true);
        this.keyword = this.keywords.isEmpty() ? "" : this.keywords.get(0);
        this.description = nz(description);
        this.unlockDay = unlockDay;
        this.keyClue = keyClue;
        this.role = nz(role);
        this.collected = false;
    }

    private static String nz(String v) {
        return v == null ? "" : v;
    }

    private static List<String> singleKeyword(String keyword) {
        List<String> list = new ArrayList<>();
        if (keyword != null) {
            list.add(keyword);
        }
        return list;
    }

    // null/빈 문자열 제거, 공백 정리. 코드 목록이면 대문자로 통일.
    private static List<String> cleanList(List<String> source, boolean upper) {
        List<String> result = new ArrayList<>();
        if (source != null) {
            for (String s : source) {
                if (s != null && !s.trim().isEmpty()) {
                    result.add(upper ? s.trim().toUpperCase() : s.trim());
                }
            }
        }
        return result;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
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

    // 수정 불가능한 목록으로 돌려준다. (캡슐화)
    public List<String> getKeywords() {
        return Collections.unmodifiableList(keywords);
    }

    public List<String> getKeywordCodes() {
        return Collections.unmodifiableList(keywordCodes);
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

    // 수집 여부 초기화 (새 게임 시작, 재도전용)
    public void resetCollected() {
        this.collected = false;
    }

    // 입력이 이 단서의 키워드 중 하나와 같은지 확인한다. (앞뒤 공백, 대소문자 무시)
    public boolean matchesKeyword(String input) {
        if (input == null) {
            return false;
        }
        String trimmed = input.trim();
        for (String k : keywords) {
            if (k.equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    // 키워드 코드(K01 등)로 확인한다.
    public boolean matchesKeywordCode(String inputCode) {
        if (inputCode == null) {
            return false;
        }
        return keywordCodes.contains(inputCode.trim().toUpperCase());
    }

    @Override
    public String toString() {
        String mark = collected ? "[수집완료]" : "[미수집]";
        return String.format("%s #%d | 구분:%s | 출처:%s | 키워드:<%s> | %s",
                mark, id, category, originChannel, keyword, description);
    }
}
