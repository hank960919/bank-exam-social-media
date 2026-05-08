package bank_exam.demo.req;

import jakarta.validation.constraints.NotBlank;

public class CreatePostReq {

    @NotBlank(message = "Post content is required")
    private String content;

    private String image;

    public String getContent() { return content; }
    public void   setContent(String content) { this.content = content; }
    public String getImage()   { return image; }
    public void   setImage(String image)     { this.image = image; }
}
