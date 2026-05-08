package bank_exam.demo.dao;

import bank_exam.demo.vo.PostVo;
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
public class PostDao {

    private final JdbcTemplate jdbcTemplate;

    public PostDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long createPost(Long userId, String content, String image) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_create_post")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_user_id", Types.INTEGER),
                        new SqlParameter("p_content", Types.VARCHAR),
                        new SqlParameter("p_image",   Types.LONGVARCHAR)
                )
                .returningResultSet("result", (rs, rowNum) -> rs.getLong("id"));

        Map<String, Object> out = call.execute(new MapSqlParameterSource()
                .addValue("p_user_id", userId)
                .addValue("p_content", content)
                .addValue("p_image",   image));

        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) out.get("result");
        return (ids == null || ids.isEmpty()) ? null : ids.get(0);
    }

    public List<PostVo> getAllPosts() {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_get_all_posts")
                .withoutProcedureColumnMetaDataAccess()
                .returningResultSet("posts", (rs, rowNum) -> {
                    PostVo vo = new PostVo();
                    vo.setPostId(rs.getLong("id"));
                    vo.setUserId(rs.getLong("user_id"));
                    vo.setUserName(rs.getString("user_name"));
                    vo.setContent(rs.getString("content"));
                    vo.setImage(rs.getString("image"));
                    vo.setCommentCount(rs.getInt("comment_count"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) vo.setCreatedAt(ts.toLocalDateTime());
                    return vo;
                });

        Map<String, Object> out = call.execute();
        @SuppressWarnings("unchecked")
        List<PostVo> posts = (List<PostVo>) out.get("posts");
        return posts;
    }

    public PostVo getPostById(Long postId) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_get_post_by_id")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(new SqlParameter("p_post_id", Types.INTEGER))
                .returningResultSet("posts", (rs, rowNum) -> {
                    PostVo vo = new PostVo();
                    vo.setPostId(rs.getLong("id"));
                    vo.setUserId(rs.getLong("user_id"));
                    vo.setUserName(rs.getString("user_name"));
                    vo.setContent(rs.getString("content"));
                    vo.setImage(rs.getString("image"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) vo.setCreatedAt(ts.toLocalDateTime());
                    return vo;
                });

        Map<String, Object> out = call.execute(new MapSqlParameterSource("p_post_id", postId));
        @SuppressWarnings("unchecked")
        List<PostVo> posts = (List<PostVo>) out.get("posts");
        return (posts == null || posts.isEmpty()) ? null : posts.get(0);
    }

    public int updatePost(Long postId, Long userId, String content) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_update_post")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_post_id", Types.INTEGER),
                        new SqlParameter("p_user_id", Types.INTEGER),
                        new SqlParameter("p_content", Types.VARCHAR)
                )
                .returningResultSet("result", (rs, rowNum) -> rs.getInt("affected"));

        Map<String, Object> out = call.execute(new MapSqlParameterSource()
                .addValue("p_post_id", postId)
                .addValue("p_user_id", userId)
                .addValue("p_content", content));

        @SuppressWarnings("unchecked")
        List<Integer> affected = (List<Integer>) out.get("result");
        return (affected == null || affected.isEmpty()) ? 0 : affected.get(0);
    }

    public int deletePost(Long postId, Long userId) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_delete_post")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_post_id", Types.INTEGER),
                        new SqlParameter("p_user_id", Types.INTEGER)
                )
                .returningResultSet("result", (rs, rowNum) -> rs.getInt("affected"));

        Map<String, Object> out = call.execute(new MapSqlParameterSource()
                .addValue("p_post_id", postId)
                .addValue("p_user_id", userId));

        @SuppressWarnings("unchecked")
        List<Integer> affected = (List<Integer>) out.get("result");
        return (affected == null || affected.isEmpty()) ? 0 : affected.get(0);
    }
}
