package bank_exam.demo.dao;

import bank_exam.demo.entity.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;
import java.util.Map;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean checkPhoneExists(String phone) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_check_phone_exists")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(new SqlParameter("p_phone", Types.VARCHAR))
                .returningResultSet("result", (rs, rowNum) -> rs.getLong("cnt"));

        Map<String, Object> out = call.execute(new MapSqlParameterSource("p_phone", phone));
        @SuppressWarnings("unchecked")
        List<Long> cnts = (List<Long>) out.get("result");
        return cnts != null && !cnts.isEmpty() && cnts.get(0) > 0;
    }

    public void registerUser(String userName, String phone, String email,
                             String password, String biography) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_register_user")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_user_name", Types.VARCHAR),
                        new SqlParameter("p_phone",     Types.VARCHAR),
                        new SqlParameter("p_email",     Types.VARCHAR),
                        new SqlParameter("p_password",  Types.VARCHAR),
                        new SqlParameter("p_biography", Types.LONGVARCHAR)
                );

        call.execute(new MapSqlParameterSource()
                .addValue("p_user_name", userName)
                .addValue("p_phone",     phone)
                .addValue("p_email",     email)
                .addValue("p_password",  password)
                .addValue("p_biography", biography));
    }

    public User findByPhone(String phone) {
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_find_user_by_phone")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(new SqlParameter("p_phone", Types.VARCHAR))
                .returningResultSet("users", (rs, rowNum) -> {
                    User u = new User();
                    u.setUserId(rs.getLong("id"));        // PK column name is 'id'
                    u.setUserName(rs.getString("user_name"));
                    u.setPhone(rs.getString("phone"));
                    u.setEmail(rs.getString("email"));
                    u.setPassword(rs.getString("password"));
                    u.setBiography(rs.getString("biography"));
                    return u;
                });

        Map<String, Object> out = call.execute(new MapSqlParameterSource("p_phone", phone));
        @SuppressWarnings("unchecked")
        List<User> users = (List<User>) out.get("users");
        return (users == null || users.isEmpty()) ? null : users.get(0);
    }
}
