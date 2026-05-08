package bank_exam.demo.entity;

import java.time.LocalDateTime;

public class Comment {

    private Long          commentId;
    private Long          userId;
    private Long          postId;
    private String        content;
    private LocalDateTime createdAt;

    public Long          getCommentId() { return commentId; }
    public void          setCommentId(Long commentId)   { this.commentId = commentId; }
    public Long          getUserId()    { return userId; }
    public void          setUserId(Long userId)         { this.userId = userId; }
    public Long          getPostId()    { return postId; }
    public void          setPostId(Long postId)         { this.postId = postId; }
    public String        getContent()   { return content; }
    public void          setContent(String content)     { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)  { this.createdAt = v; }
}
