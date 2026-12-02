// Suthat - M33: Gửi yêu cầu hỗ trợ
package vn.ued.student_goods.features.support.dto;

public class SupportRequestDto {
    private Long requesterId;
    private String topic;
    private Long relatedOrderId;
    private Long relatedProductId;
    private String content;

    public Long getRequesterId() { return requesterId; }
    public void setRequesterId(Long requesterId) { this.requesterId = requesterId; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public Long getRelatedOrderId() { return relatedOrderId; }
    public void setRelatedOrderId(Long relatedOrderId) { this.relatedOrderId = relatedOrderId; }

    public Long getRelatedProductId() { return relatedProductId; }
    public void setRelatedProductId(Long relatedProductId) { this.relatedProductId = relatedProductId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
