package bank_exam.demo.dao;

import bank_exam.demo.vo.CommentVo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Map;

@Repository
public class CommentDao {

    private final JdbcTemplate jdbcTemplate;

    public CommentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long addComment(Long userId, Long postId, String content) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_add_comment")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_user_id", Types.INTEGER),
                        new SqlParameter("p_post_id", Types.INTEGER),
                        new SqlParameter("p_content", Types.VARCHAR)
                )
                .returningResultSet("result", (rs, rowNum) -> rs.getLong("id"));

        Map<String, Object> out = call.execute(new MapSqlParameterSource()
                .addValue("p_user_id", userId)
                .addValue("p_post_id", postId)
                .addValue("p_content", content));

        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) out.get("result");
        return (ids == null || ids.isEmpty()) ? null : ids.get(0);
    }

    public List<CommentVo> getCommentsByPost(Long postId) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_get_comments_by_post")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(new SqlParameter("p_post_id", Types.INTEGER))
                .returningResultSet("comments", (rs, rowNum) -> {
                    CommentVo vo = new CommentVo();
                    vo.setCommentId(rs.getLong("id"));
                    vo.setUserId(rs.getLong("user_id"));
                    vo.setUserName(rs.getString("user_name"));
                    vo.setPostId(rs.getLong("post_id"));
                    vo.setContent(rs.getString("content"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) vo.setCreatedAt(ts.toLocalDateTime());
                    return vo;
                });

        Map<String, Object> out = call.execute(new MapSqlParameterSource("p_post_id", postId));
        @SuppressWarnings("unchecked")
        List<CommentVo> comments = (List<CommentVo>) out.get("comments");
        return comments;
    }
}
