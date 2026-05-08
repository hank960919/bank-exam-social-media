package bank_exam.demo.controller;

import bank_exam.demo.req.CreateCommentReq;
import bank_exam.demo.res.BasicRes;
import bank_exam.demo.service.CommentService;
import bank_exam.demo.vo.CommentVo;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public ResponseEntity<BasicRes<List<CommentVo>>> getComments(@PathVariable Long postId) {
        BasicRes<List<CommentVo>> res = commentService.getCommentsByPost(postId);
        return ResponseEntity.status(res.getCode()).body(res);
    }

    @PostMapping
    public ResponseEntity<BasicRes<Long>> addComment(
            @PathVariable Long postId,
            @Valid @RequestBody CreateCommentReq req,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        BasicRes<Long> res = commentService.addComment(userId, postId, req);
        return ResponseEntity.status(res.getCode()).body(res);
    }
}
