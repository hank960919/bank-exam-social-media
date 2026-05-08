package bank_exam.demo.controller;

import bank_exam.demo.req.CreatePostReq;
import bank_exam.demo.req.UpdatePostReq;
import bank_exam.demo.res.BasicRes;
import bank_exam.demo.service.PostService;
import bank_exam.demo.vo.PostVo;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // Public: anyone can view all posts
    @GetMapping
    public ResponseEntity<BasicRes<List<PostVo>>> getAllPosts() {
        BasicRes<List<PostVo>> res = postService.getAllPosts();
        return ResponseEntity.status(res.getCode()).body(res);
    }

    // Requires login
    @PostMapping
    public ResponseEntity<BasicRes<Long>> createPost(
            @Valid @RequestBody CreatePostReq req,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        BasicRes<Long> res = postService.createPost(userId, req);
        return ResponseEntity.status(res.getCode()).body(res);
    }

    @PatchMapping("/{postId}")
    public ResponseEntity<BasicRes<Void>> updatePost(
            @PathVariable Long postId,
            @Valid @RequestBody UpdatePostReq req,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        BasicRes<Void> res = postService.updatePost(postId, userId, req);
        return ResponseEntity.status(res.getCode()).body(res);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<BasicRes<Void>> deletePost(
            @PathVariable Long postId,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        BasicRes<Void> res = postService.deletePost(postId, userId);
        return ResponseEntity.status(res.getCode()).body(res);
    }
}
