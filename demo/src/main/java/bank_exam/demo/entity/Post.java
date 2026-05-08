package bank_exam.demo.entity;

import java.time.LocalDateTime;

public class Post {

    private Long          postId;
    private Long          userId;
    private String        content;
    private String        image;
    private LocalDateTime createdAt;

    public Long          getPostId()   { return postId; }
    public void          setPostId(Long postId)         { this.postId = postId; }
    public Long          getUserId()   { return userId; }
    public void          setUserId(Long userId)         { this.userId = userId; }
    public String        getContent()  { return content; }
    public void          setContent(String content)     { this.content = content; }
    public String        getImage()    { return image; }
    public void          setImage(String image)         { this.image = image; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public void          setCreatedAt(LocalDateTime v)  { this.createdAt = v; }
}
