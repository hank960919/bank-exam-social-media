package bank_exam.demo.vo;

import java.time.LocalDateTime;

public class PostVo {

    private Long          postId;
    private Long          userId;
    private String        userName;
    private String        content;
    private String        image;
    private LocalDateTime createdAt;
    private int           commentCount;

    public Long          getPostId()       { return postId; }
    public void          setPostId(Long v)              { this.postId = v; }
    public Long          getUserId()       { return userId; }
    public void          setUserId(Long v)              { this.userId = v; }
    public String        getUserName()     { return userName; }
    public void          setUserName(String v)          { this.userName = v; }
    public String        getContent()      { return content; }
    public void          setContent(String v)           { this.content = v; }
    public String        getImage()        { return image; }
    public void          setImage(String v)             { this.image = v; }
    public LocalDateTime getCreatedAt()    { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)  { this.createdAt = v; }
    public int           getCommentCount() { return commentCount; }
    public void          setCommentCount(int v)         { this.commentCount = v; }
}
