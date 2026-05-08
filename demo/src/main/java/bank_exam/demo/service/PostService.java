package bank_exam.demo.service;

import bank_exam.demo.constants.ReplyMessage;
import bank_exam.demo.dao.PostDao;
import bank_exam.demo.req.CreatePostReq;
import bank_exam.demo.req.UpdatePostReq;
import bank_exam.demo.res.BasicRes;
import bank_exam.demo.utils.XssUtils;
import bank_exam.demo.vo.PostVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class PostService {

    private final PostDao postDao;

    public PostService(PostDao postDao) {
        this.postDao = postDao;
    }

    public BasicRes<Long> createPost(Long userId, CreatePostReq req) {
        String safeContent = XssUtils.sanitize(req.getContent());
        String safeImage   = XssUtils.sanitize(req.getImage());

        Long postId = postDao.createPost(userId, safeContent, safeImage);
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.POST_CREATED, postId);
    }

    public BasicRes<List<PostVo>> getAllPosts() {
        List<PostVo> posts = postDao.getAllPosts();
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.SUCCESS_MSG, posts);
    }

    public BasicRes<Void> updatePost(Long postId, Long userId, UpdatePostReq req) {
        PostVo existing = postDao.getPostById(postId);
        if (existing == null) {
            return new BasicRes<>(ReplyMessage.NOT_FOUND, ReplyMessage.POST_NOT_FOUND);
        }
        if (!existing.getUserId().equals(userId)) {
            return new BasicRes<>(ReplyMessage.FORBIDDEN, ReplyMessage.NO_PERMISSION);
        }

        String safeContent = XssUtils.sanitize(req.getContent());
        int affected = postDao.updatePost(postId, userId, safeContent);
        if (affected == 0) {
            return new BasicRes<>(ReplyMessage.NOT_FOUND, ReplyMessage.POST_NOT_FOUND);
        }
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.POST_UPDATED);
    }

    @Transactional
    public BasicRes<Void> deletePost(Long postId, Long userId) {
        PostVo existing = postDao.getPostById(postId);
        if (existing == null) {
            return new BasicRes<>(ReplyMessage.NOT_FOUND, ReplyMessage.POST_NOT_FOUND);
        }
        if (!existing.getUserId().equals(userId)) {
            return new BasicRes<>(ReplyMessage.FORBIDDEN, ReplyMessage.NO_PERMISSION);
        }

        // sp_delete_post explicitly removes comments then the post within the same call;
        // @Transactional ensures atomicity if any step fails
        int affected = postDao.deletePost(postId, userId);
        if (affected == 0) {
            return new BasicRes<>(ReplyMessage.NOT_FOUND, ReplyMessage.POST_NOT_FOUND);
        }
        return new BasicRes<>(ReplyMessage.SUCCESS, ReplyMessage.POST_DELETED);
    }
}
