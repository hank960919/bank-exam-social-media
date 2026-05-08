package bank_exam.demo.req;

import jakarta.validation.constraints.NotBlank;

public class UpdatePostReq {

    @NotBlank(message = "Post content is required")
    private String content;

    public String getContent() { return content; }
    public void   setContent(String content) { this.content = content; }
}
