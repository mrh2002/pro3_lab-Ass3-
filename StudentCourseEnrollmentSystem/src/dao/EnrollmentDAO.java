package dao;

import config.DBConnection;
import models.Enrollment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EnrollmentDAO {

    // عرض جميع التسجيلات مع أسماء الطلاب والكورسات.4
    public List<Enrollment> findAll() {
        List<Enrollment> list = new ArrayList<>();
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            String sql = "SELECT e.enrollment_id, e.student_id, e.course_id, e.enrollment_date, "
                    + "s.name as student_name, c.course_name "
                    + "FROM enrollments e "
                    + "JOIN students s ON e.student_id = s.student_id "
                    + "JOIN courses c ON e.course_id = c.course_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Enrollment e = new Enrollment();
                e.setEnrollmentId(rs.getInt("enrollment_id"));
                e.setStudentId(rs.getInt("student_id"));
                e.setCourseId(rs.getInt("course_id"));
                e.setEnrollmentDate(rs.getString("enrollment_date"));
                e.setStudentName(rs.getString("student_name"));
                e.setCourseName(rs.getString("course_name"));
                list.add(e);
            }
        } catch (SQLException ex) {
            Logger.getLogger(EnrollmentDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return list;
    }

    // إضافة تسجيل جديد .1
    public boolean insertOne(Enrollment enrollment) {
        try {
            Connection conn = DBConnection.getInstance().getConnection();

            // التحقق من عدم وجود تكرار
            String checkSql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, enrollment.getStudentId());
            checkPs.setInt(2, enrollment.getCourseId());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                return false; // تكرار موجود
            }

            String sql = "INSERT INTO enrollments (student_id, course_id, enrollment_date) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, enrollment.getStudentId());
            ps.setInt(2, enrollment.getCourseId());
            ps.setString(3, enrollment.getEnrollmentDate());
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            Logger.getLogger(EnrollmentDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    // تحديث تسجيل.2
    public boolean updateOne(Enrollment enrollment) {
        String sql = "UPDATE enrollments SET student_id = ?, course_id = ?, enrollment_date = ? WHERE enrollment_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, enrollment.getStudentId());
            ps.setInt(2, enrollment.getCourseId());
            ps.setString(3, enrollment.getEnrollmentDate());
            ps.setInt(4, enrollment.getEnrollmentId());
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException ex) {
            Logger.getLogger(EnrollmentDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    // حذف تسجيل.3
    public boolean deleteOne(int enrollmentId) {
        String sql = "DELETE FROM enrollments WHERE enrollment_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, enrollmentId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException ex) {
            Logger.getLogger(EnrollmentDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }
}
