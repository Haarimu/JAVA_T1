package model;
public abstract class Post {
    private final String id;
    private final String title;
    private final String author;
    private final String publishedAt;
    private final String source;

    public Post(String id, String title, String author, String publishedAt, String source) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publishedAt = publishedAt;
        this.source = source;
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

    public abstract String getChannelType();

    public abstract String getDetailSummary();

    @Override
    public String toString() {
        return String.format("[%s | %s] %s (작성자: %s, 날짜/시각: %s, 출처: %s)",
                getChannelType(), id, title, author, publishedAt, source);
    }
}