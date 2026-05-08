package bank_exam.demo.service;

import bank_exam.demo.constants.ReplyMessage;
import bank_exam.demo.dao.CommentDao;
import bank_exam.demo.dao.PostDao;
import bank_exam.demo.req.CreateCommentReq;
import bank_exam.demo.res.BasicRes;
import bank_exam.demo.utils.XssUtils;
import bank_exam.demo.vo.CommentVo;
import bank_exam.demo.vo.PostVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentDao commentDao;
    private final PostDao    postDao;

    public CommentService(CommentDao commentDao, PostDao postDao) {
        this.commentDao = commentDao;
        this.postDao    = postDao;
    }

    public BasicRes<Long> addComment(Long userId, Long postId, CreateCommentReq req) {
        PostVo post = postDao.getPostById(postId);
        if (post == null) {
            return new BasicRes<>(ReplyMessage.NOT_FOUND, ReplyMessage.POST_NOT_FOUND);
        }

        String safeContent = XssUtils.sanitize(req.getContent());
        Long commentId = commentDao.addComment(userId, postId, safeContent);
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.COMMENT_CREATED, commentId);
    }

    public BasicRes<List<CommentVo>> getCommentsByPost(Long postId) {
        PostVo post = postDao.getPostById(postId);
        if (post == null) {
            return new BasicRes<>(ReplyMessage.NOT_FOUND, ReplyMessage.POST_NOT_FOUND);
        }

        List<CommentVo> comments = commentDao.getCommentsByPost(postId);
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.SUCCESS_MSG, comments);
    }
}
