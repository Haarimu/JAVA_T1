package model;

public abstract class Post {
    private final String id;
    private final String title;
    private final String author;
    private final String publishedAt;
    private final String source;
    private final int unlockDay; // 0 = 일차 미지정, 1~4 = 해당 일차 게시물

    // 기존 생성자: 시그니처 유지
    public Post(String id, String title, String author, String publishedAt, String source) {
        this(id, title, author, publishedAt, source, 0);
    }

    // 신규 생성자: 게시물이 속한 일차(unlockDay)까지 받는다.
    public Post(String id, String title, String author, String publishedAt, String source, int unlockDay) {
        this.id = safe(id);
        this.title = safe(title);
        this.author = safe(author);
        this.publishedAt = safe(publishedAt);
        this.source = safe(source);
        this.unlockDay = unlockDay;
    }

    // null 방어용: 하위 클래스에서도 쓸 수 있게 protected
    protected static String safe(String value) {
        return value == null ? "" : value;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getPublishedAt() {
        return publishedAt;
    }

    public String getSource() {
        return source;
    }

    public int getUnlockDay() {
        return unlockDay;
    }

    public abstract String getChannelType();

    public abstract String getDetailSummary();

    // 기록물 세부 종류(편지, 장부, 수리 메모 등). 하위 클래스가 필요하면 재정의한다.
    public String getRecordType() {
        return getChannelType();
    }

    @Override
    public String toString() {
        return String.format("[%s | %s] %s (작성자: %s, 날짜/시각: %s, 출처: %s)",
                getChannelType(), id, title, author, publishedAt, source);
    }
}