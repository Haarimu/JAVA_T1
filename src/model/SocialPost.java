package model;

public class SocialPost extends Post {
    private final String channelAccount;
    private final String body;

    public SocialPost(String id, String title, String author, String publishedAt,
                      String source, String channelAccount, String body) {
        super(id, title, author, publishedAt, source);
        this.channelAccount = channelAccount;
        this.body = body;
    }

    @Override
    public String getChannelType() {
        return "증언/메시지";
    }

    @Override
    public String getDetailSummary() {
        return String.format("대상: %s | 진술/기록: %s", channelAccount, body);
    }
}