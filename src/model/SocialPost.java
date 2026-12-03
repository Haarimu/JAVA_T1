package model;

public class SocialPost extends Post {
    private final String channelAccount;
    private final String body;
    private final String messageType; // 증언, 전화, 메시지 등 (비어 있으면 "증언/메시지")

    // 기존 생성자: 시그니처 유지
    public SocialPost(String id, String title, String author, String publishedAt,
                      String source, String channelAccount, String body) {
        this(id, title, author, publishedAt, source, channelAccount, body, "", 0);
    }

    // 신규 생성자: 메시지 종류와 일차까지 받는다.
    public SocialPost(String id, String title, String author, String publishedAt,
                      String source, String channelAccount, String body,
                      String messageType, int unlockDay) {
        super(id, title, author, publishedAt, source, unlockDay);
        this.channelAccount = safe(channelAccount);
        this.body = safe(body);
        this.messageType = safe(messageType);
    }

    public String getChannelAccount() {
        return channelAccount;
    }

    public String getBody() {
        return body;
    }

    @Override
    public String getRecordType() {
        return messageType.isEmpty() ? "증언/메시지" : messageType;
    }

    @Override
    public String getChannelType() {
        return "증언/메시지";
    }

    @Override
    public String getDetailSummary() {
        if (messageType.isEmpty()) {
            return String.format("대상: %s | 진술/기록: %s", channelAccount, body);
        }
        return String.format("종류: %s | 대상: %s | 진술/기록: %s", messageType, channelAccount, body);
    }
}
