package model;

public class Article extends Post {
    private final String pressName;
    private final String summary;
    private final String recordType; // 신문, 편지, 장부, 수리 메모 등 (비어 있으면 "신문")

    // 기존 생성자: 시그니처 유지
    public Article(String id, String title, String author, String publishedAt,
                   String source, String pressName, String summary) {
        this(id, title, author, publishedAt, source, pressName, summary, "", 0);
    }

    // 신규 생성자: 기록물 종류와 일차까지 받는다.
    // 편지/장부/수리 메모는 pressName 자리에 "발신처/장부명/작성 업체" 등을 넣으면 된다.
    public Article(String id, String title, String author, String publishedAt,
                   String source, String pressName, String summary,
                   String recordType, int unlockDay) {
        super(id, title, author, publishedAt, source, unlockDay);
        this.pressName = safe(pressName);
        this.summary = safe(summary);
        this.recordType = safe(recordType);
    }

    public String getPressName() {
        return pressName;
    }

    public String getSummary() {
        return summary;
    }

    @Override
    public String getRecordType() {
        return recordType.isEmpty() ? "신문" : recordType;
    }

    // 기존 출력/필터 코드가 깨지지 않도록 값은 그대로 유지한다.
    @Override
    public String getChannelType() {
        return "기록/신문";
    }

    @Override
    public String getDetailSummary() {
        if (recordType.isEmpty()) {
            return String.format("매체: %s | 내용: %s", pressName, summary);
        }
        return String.format("종류: %s | 매체: %s | 내용: %s", recordType, pressName, summary);
    }
}
