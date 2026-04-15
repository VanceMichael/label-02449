package com.student.score;

import com.student.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 成绩数据访问层实现
 */
public class ScoreDao implements IScoreDao {
    private static final Logger logger = LoggerFactory.getLogger(ScoreDao.class);
    private static final BigDecimal MIN_SCORE = BigDecimal.ZERO;
    private static final BigDecimal MAX_SCORE = new BigDecimal("150");

    @Override
    public List<Score> findAll(int offset, int limit, String keyword, Long classId, Long subjectId, String semester) {
        List<Score> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT sc.*, st.student_no, st.name as student_name, c.class_name, su.subject_name " +
            "FROM tb_score sc " +
            "LEFT JOIN tb_student st ON sc.student_id = st.id " +
            "LEFT JOIN tb_class c ON st.class_id = c.id " +
            "LEFT JOIN tb_subject su ON sc.subject_id = su.id WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (st.student_no LIKE ? OR st.name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (classId != null) {
            sql.append(" AND st.class_id = ?");
            params.add(classId);
        }
        if (subjectId != null) {
            sql.append(" AND sc.subject_id = ?");
            params.add(subjectId);
        }
        if (semester != null && !semester.isEmpty()) {
            sql.append(" AND sc.semester = ?");
            params.add(semester);
        }
        sql.append(" ORDER BY sc.id DESC LIMIT ?, ?");
        params.add(offset);
        params.add(limit);

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询成绩列表失败", e);
        }
        return list;
    }

    @Override
    public List<Score> findAllForExport(String keyword, Long classId, Long subjectId, String semester) {
        List<Score> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT sc.*, st.student_no, st.name as student_name, c.class_name, su.subject_name " +
            "FROM tb_score sc " +
            "LEFT JOIN tb_student st ON sc.student_id = st.id " +
            "LEFT JOIN tb_class c ON st.class_id = c.id " +
            "LEFT JOIN tb_subject su ON sc.subject_id = su.id WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (st.student_no LIKE ? OR st.name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (classId != null) {
            sql.append(" AND st.class_id = ?");
            params.add(classId);
        }
        if (subjectId != null) {
            sql.append(" AND sc.subject_id = ?");
            params.add(subjectId);
        }
        if (semester != null && !semester.isEmpty()) {
            sql.append(" AND sc.semester = ?");
            params.add(semester);
        }
        sql.append(" ORDER BY c.class_name, st.student_no, su.subject_name");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("导出成绩列表失败", e);
        }
        return list;
    }

    @Override
    public long count(String keyword, Long classId, Long subjectId, String semester) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM tb_score sc " +
            "LEFT JOIN tb_student st ON sc.student_id = st.id WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (st.student_no LIKE ? OR st.name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (classId != null) {
            sql.append(" AND st.class_id = ?");
            params.add(classId);
        }
        if (subjectId != null) {
            sql.append(" AND sc.subject_id = ?");
            params.add(subjectId);
        }
        if (semester != null && !semester.isEmpty()) {
            sql.append(" AND sc.semester = ?");
            params.add(semester);
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            logger.error("统计成绩数量失败", e);
        }
        return 0;
    }

    @Override
    public Score findById(Long id) {
        String sql = "SELECT sc.*, st.student_no, st.name as student_name, c.class_name, su.subject_name " +
                     "FROM tb_score sc " +
                     "LEFT JOIN tb_student st ON sc.student_id = st.id " +
                     "LEFT JOIN tb_class c ON st.class_id = c.id " +
                     "LEFT JOIN tb_subject su ON sc.subject_id = su.id WHERE sc.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询成绩失败: id={}", id, e);
        }
        return null;
    }

    @Override
    public Score findByStudentSubjectSemester(Long studentId, Long subjectId, String semester, String examType) {
        String sql = "SELECT * FROM tb_score WHERE student_id = ? AND subject_id = ? AND semester = ? AND exam_type = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, subjectId);
            ps.setString(3, semester);
            ps.setString(4, examType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询成绩失败", e);
        }
        return null;
    }

    private void validateScore(BigDecimal score) {
        if (score != null) {
            if (score.compareTo(MIN_SCORE) < 0 || score.compareTo(MAX_SCORE) > 0) {
                throw new IllegalArgumentException("成绩必须在0-150之间");
            }
        }
    }

    @Override
    public int insert(Score score) {
        validateScore(score.getScore());
        String sql = "INSERT INTO tb_score (student_id, subject_id, score, semester, exam_type) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, score.getStudentId());
            ps.setLong(2, score.getSubjectId());
            ps.setBigDecimal(3, score.getScore());
            ps.setString(4, score.getSemester());
            ps.setString(5, score.getExamType());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        score.setId(rs.getLong(1));
                    }
                }
            }
            return rows;
        } catch (SQLException e) {
            logger.error("新增成绩失败", e);
            return 0;
        }
    }

    @Override
    public int update(Score score) {
        validateScore(score.getScore());
        String sql = "UPDATE tb_score SET student_id = ?, subject_id = ?, score = ?, semester = ?, exam_type = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, score.getStudentId());
            ps.setLong(2, score.getSubjectId());
            ps.setBigDecimal(3, score.getScore());
            ps.setString(4, score.getSemester());
            ps.setString(5, score.getExamType());
            ps.setLong(6, score.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新成绩失败: id={}", score.getId(), e);
            return 0;
        }
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM tb_score WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除成绩失败: id={}", id, e);
            return 0;
        }
    }

    @Override
    public int deleteByStudentId(Long studentId) {
        String sql = "DELETE FROM tb_score WHERE student_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除学生成绩失败: studentId={}", studentId, e);
            return 0;
        }
    }

    @Override
    public List<ScoreStatistics> getStatistics(Long classId, Long subjectId, String semester) {
        List<ScoreStatistics> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT c.class_name, su.subject_name, sc.semester, " +
            "ROUND(AVG(sc.score), 2) as avg_score, " +
            "MAX(sc.score) as max_score, " +
            "MIN(sc.score) as min_score, " +
            "COUNT(*) as total_count, " +
            "SUM(CASE WHEN sc.score >= 60 THEN 1 ELSE 0 END) as pass_count " +
            "FROM tb_score sc " +
            "LEFT JOIN tb_student st ON sc.student_id = st.id " +
            "LEFT JOIN tb_class c ON st.class_id = c.id " +
            "LEFT JOIN tb_subject su ON sc.subject_id = su.id WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (classId != null) {
            sql.append(" AND st.class_id = ?");
            params.add(classId);
        }
        if (subjectId != null) {
            sql.append(" AND sc.subject_id = ?");
            params.add(subjectId);
        }
        if (semester != null && !semester.isEmpty()) {
            sql.append(" AND sc.semester = ?");
            params.add(semester);
        }
        sql.append(" GROUP BY c.class_name, su.subject_name, sc.semester ORDER BY c.class_name, su.subject_name");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ScoreStatistics stat = new ScoreStatistics();
                    stat.setClassName(rs.getString("class_name"));
                    stat.setSubjectName(rs.getString("subject_name"));
                    stat.setSemester(rs.getString("semester"));
                    stat.setAvgScore(rs.getBigDecimal("avg_score"));
                    stat.setMaxScore(rs.getBigDecimal("max_score"));
                    stat.setMinScore(rs.getBigDecimal("min_score"));
                    stat.setTotalCount(rs.getInt("total_count"));
                    stat.setPassCount(rs.getInt("pass_count"));
                    BigDecimal passRate = new BigDecimal(stat.getPassCount() * 100.0 / stat.getTotalCount())
                        .setScale(2, RoundingMode.HALF_UP);
                    stat.setPassRate(passRate);
                    list.add(stat);
                }
            }
        } catch (SQLException e) {
            logger.error("查询成绩统计失败", e);
        }
        return list;
    }

    @Override
    public List<String> findAllSemesters() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT semester FROM tb_score ORDER BY semester DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("semester"));
            }
        } catch (SQLException e) {
            logger.error("查询学期列表失败", e);
        }
        return list;
    }

    @Override
    public List<ScoreRanking> getClassRanking(Long classId, String semester, String examType) {
        List<ScoreRanking> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT st.id as student_id, st.student_no, st.name as student_name, " +
            "c.id as class_id, c.class_name, sc.semester, " +
            "SUM(sc.score) as total_score, " +
            "ROUND(AVG(sc.score), 2) as avg_score, " +
            "COUNT(sc.id) as subject_count " +
            "FROM tb_score sc " +
            "JOIN tb_student st ON sc.student_id = st.id " +
            "JOIN tb_class c ON st.class_id = c.id " +
            "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (classId != null) {
            sql.append(" AND st.class_id = ?");
            params.add(classId);
        }
        if (semester != null && !semester.isEmpty()) {
            sql.append(" AND sc.semester = ?");
            params.add(semester);
        }
        if (examType != null && !examType.isEmpty()) {
            sql.append(" AND sc.exam_type = ?");
            params.add(examType);
        }
        sql.append(" GROUP BY st.id, st.student_no, st.name, c.id, c.class_name, sc.semester");
        sql.append(" ORDER BY total_score DESC, avg_score DESC");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                int rank = 1;
                while (rs.next()) {
                    ScoreRanking ranking = new ScoreRanking();
                    ranking.setRank(rank++);
                    ranking.setStudentId(rs.getLong("student_id"));
                    ranking.setStudentNo(rs.getString("student_no"));
                    ranking.setStudentName(rs.getString("student_name"));
                    ranking.setClassId(rs.getLong("class_id"));
                    ranking.setClassName(rs.getString("class_name"));
                    ranking.setSemester(rs.getString("semester"));
                    ranking.setScore(rs.getBigDecimal("total_score"));
                    ranking.setAvgScore(rs.getBigDecimal("avg_score"));
                    ranking.setSubjectCount(rs.getInt("subject_count"));
                    list.add(ranking);
                }
            }
        } catch (SQLException e) {
            logger.error("查询班级排名失败", e);
        }
        return list;
    }

    @Override
    public List<ScoreRanking> getSubjectRanking(Long classId, Long subjectId, String semester, String examType) {
        List<ScoreRanking> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT st.id as student_id, st.student_no, st.name as student_name, " +
            "c.id as class_id, c.class_name, su.subject_name, sc.semester, sc.score " +
            "FROM tb_score sc " +
            "JOIN tb_student st ON sc.student_id = st.id " +
            "JOIN tb_class c ON st.class_id = c.id " +
            "JOIN tb_subject su ON sc.subject_id = su.id " +
            "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (classId != null) {
            sql.append(" AND st.class_id = ?");
            params.add(classId);
        }
        if (subjectId != null) {
            sql.append(" AND sc.subject_id = ?");
            params.add(subjectId);
        }
        if (semester != null && !semester.isEmpty()) {
            sql.append(" AND sc.semester = ?");
            params.add(semester);
        }
        if (examType != null && !examType.isEmpty()) {
            sql.append(" AND sc.exam_type = ?");
            params.add(examType);
        }
        sql.append(" ORDER BY sc.score DESC, st.student_no");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                int rank = 1;
                while (rs.next()) {
                    ScoreRanking ranking = new ScoreRanking();
                    ranking.setRank(rank++);
                    ranking.setStudentId(rs.getLong("student_id"));
                    ranking.setStudentNo(rs.getString("student_no"));
                    ranking.setStudentName(rs.getString("student_name"));
                    ranking.setClassId(rs.getLong("class_id"));
                    ranking.setClassName(rs.getString("class_name"));
                    ranking.setSubjectName(rs.getString("subject_name"));
                    ranking.setSemester(rs.getString("semester"));
                    ranking.setScore(rs.getBigDecimal("score"));
                    list.add(ranking);
                }
            }
        } catch (SQLException e) {
            logger.error("查询单科排名失败", e);
        }
        return list;
    }

    @Override
    public List<ScoreRanking> getGradeRanking(String semester, String examType) {
        return getClassRanking(null, semester, examType);
    }

    private Score mapRow(ResultSet rs) throws SQLException {
        Score score = new Score();
        score.setId(rs.getLong("id"));
        score.setStudentId(rs.getLong("student_id"));
        score.setSubjectId(rs.getLong("subject_id"));
        score.setScore(rs.getBigDecimal("score"));
        score.setSemester(rs.getString("semester"));
        score.setExamType(rs.getString("exam_type"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) score.setCreatedAt(createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) score.setUpdatedAt(updatedAt.toLocalDateTime());
        try {
            score.setStudentNo(rs.getString("student_no"));
            score.setStudentName(rs.getString("student_name"));
            score.setClassName(rs.getString("class_name"));
            score.setSubjectName(rs.getString("subject_name"));
        } catch (SQLException ignored) {}
        return score;
    }
}
