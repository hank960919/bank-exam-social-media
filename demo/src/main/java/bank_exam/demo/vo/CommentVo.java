package bank_exam.demo.vo;

import java.time.LocalDateTime;

public class CommentVo {

    private Long          commentId;
    private Long          userId;
    private String        userName;
    private Long          postId;
    private String        content;
    private LocalDateTime createdAt;

    public Long          getCommentId() { return commentId; }
    public void          setCommentId(Long v)           { this.commentId = v; }
    public Long          getUserId()    { return userId; }
    public void          setUserId(Long v)              { this.userId = v; }
    public String        getUserName()  { return userName; }
    public void          setUserName(String v)          { this.userName = v; }
    public Long          getPostId()    { return postId; }
    public void          setPostId(Long v)              { this.postId = v; }
    public String        getContent()   { return content; }
    public void          setContent(String v)           { this.content = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)  { this.createdAt = v; }
}
