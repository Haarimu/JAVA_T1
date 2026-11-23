package model;

public class Article extends Post {
    private final String pressName;
    private final String summary;

    public Article(String id, String title, String author, String publishedAt,
                   String source, String pressName, String summary) {
        super(id, title, author, publishedAt, source);
        this.pressName = pressName;
        this.summary = summary;
    }

    @Override
    public String getChannelType() {
        return "기록/신문";
    }

    @Override
    public String getDetailSummary() {
        return String.format("매체: %s | 내용: %s", pressName, summary);
    }
}