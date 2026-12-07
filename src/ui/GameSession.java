package ui;

/**
 * 프로그램을 켠 뒤로 유지되는 세션 정보.
 * static이라서 '메인 화면으로' 돌아가 GameFrame을 새로 만들어도 값이 남고,
 * 프로그램을 껐다 켜면 처음 상태(사건 소개를 아직 안 본 상태)로 돌아간다.
 */
public final class GameSession {
    private static boolean introSeen = false;

    private GameSession() {}

    /** 의뢰의 전말(사건 소개)을 이미 읽었는가 */
    public static boolean hasSeenIntro() {
        return introSeen;
    }

    public static void markIntroSeen() {
        introSeen = true;
    }
}