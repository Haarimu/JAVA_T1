package ui;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 이번 실행 중에 본 엔딩을 '내용까지' 기억하는 수집 목록.
 * static이라서 '메인 화면으로' 돌아가 GameFrame을 새로 만들어도 유지되고,
 * 프로그램을 껐다 켜면 자연스럽게 초기화된다(파일 저장 없음).
 */
public final class EndingCollection {
    public static final String TRUE_END = "TRUE_END";
    public static final String NORMAL_END = "NORMAL_END";
    public static final String BAD_WRONG = "BAD_WRONG";
    public static final String BAD_INCOMPLETE = "BAD_INCOMPLETE";
    public static final String REFUSED = "REFUSED";

    /** 한 번 본 엔딩에서 다시 보여주는 데 필요한 정보 묶음 */
    public static final class Record {
        public final String title;
        public final String body;
        public final boolean trueEnding;   // true면 진엔딩용 배경 이미지를 쓴다

        Record(String title, String body, boolean trueEnding) {
            this.title = title;
            this.body = body;
            this.trueEnding = trueEnding;
        }
    }

    // 제목은 GameFrame의 엔딩 제목과 똑같이 맞춘다. (목록에서 못 본 엔딩도 자리를 잡아두기 위함)
    private static final Map<String, String> TITLES = new LinkedHashMap<>();
    static {
        TITLES.put(TRUE_END, "진엔딩 — 최고의 보물");
        TITLES.put(NORMAL_END, "노멀 엔딩 — 다섯 통의 편지");
        TITLES.put(BAD_WRONG, "배드 엔딩 — 잘못된 범인");
        TITLES.put(BAD_INCOMPLETE, "배드 엔딩 — 미완의 의뢰");
        TITLES.put(REFUSED, "배드 엔딩 — 미궁에 빠진 사건");
    }

    // 본 엔딩만 들어간다. 같은 엔딩을 또 보면 가장 최근 내용으로 덮어쓴다.
    private static final Map<String, Record> SAVED = new LinkedHashMap<>();

    private EndingCollection() {}

    public static void unlock(String endingId, String body, boolean trueEnding) {
        String title = TITLES.get(endingId);
        if (title != null) {
            SAVED.put(endingId, new Record(title, body, trueEnding));
        }
    }

    public static boolean isUnlocked(String endingId) {
        return SAVED.containsKey(endingId);
    }

    /** 본 적 없는 엔딩이면 null */
    public static Record get(String endingId) {
        return SAVED.get(endingId);
    }

    public static String titleOf(String endingId) {
        return TITLES.get(endingId);
    }

    public static Map<String, String> titles() {
        return Collections.unmodifiableMap(TITLES);
    }

    public static int unlockedCount() {
        return SAVED.size();
    }

    public static int total() {
        return TITLES.size();
    }
}