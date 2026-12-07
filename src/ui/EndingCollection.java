package ui;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 이번 실행 중에 본 엔딩을 기억하는 수집 목록.
 * static이라서 '메인 화면으로' 돌아가 GameFrame을 새로 만들어도 유지되고,
 * 프로그램을 껐다 켜면 자연스럽게 초기화된다(파일 저장 없음).
 */
public final class EndingCollection {
    public static final String TRUE_END = "TRUE_END";
    public static final String NORMAL_END = "NORMAL_END";
    public static final String BAD_WRONG = "BAD_WRONG";
    public static final String BAD_INCOMPLETE = "BAD_INCOMPLETE";
    public static final String REFUSED = "REFUSED";

    // 제목은 GameFrame의 엔딩 제목과 똑같이 맞춘다.
    private static final Map<String, String> TITLES = new LinkedHashMap<>();
    static {
        TITLES.put(TRUE_END, "진엔딩 — 최고의 보물");
        TITLES.put(NORMAL_END, "노멀 엔딩 — 다섯 통의 편지");
        TITLES.put(BAD_WRONG, "배드 엔딩 — 잘못된 범인");
        TITLES.put(BAD_INCOMPLETE, "배드 엔딩 — 미완의 의뢰");
        TITLES.put(REFUSED, "배드 엔딩 — 미궁에 빠진 사건");
    }

    private static final Set<String> UNLOCKED = new LinkedHashSet<>();

    private EndingCollection() {}

    public static void unlock(String endingId) {
        if (TITLES.containsKey(endingId)) {
            UNLOCKED.add(endingId);
        }
    }

    public static boolean isUnlocked(String endingId) {
        return UNLOCKED.contains(endingId);
    }

    public static String titleOf(String endingId) {
        return TITLES.get(endingId);
    }

    public static Map<String, String> titles() {
        return Collections.unmodifiableMap(TITLES);
    }

    public static int unlockedCount() {
        return UNLOCKED.size();
    }

    public static int total() {
        return TITLES.size();
    }
}