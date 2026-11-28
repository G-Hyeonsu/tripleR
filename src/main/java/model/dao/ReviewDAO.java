package model.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.util.JDBCUtil;
import model.domain.Review;

public class ReviewDAO {
    private JDBCUtil jdbcUtil = null;

    public ReviewDAO() {
        jdbcUtil = new JDBCUtil();
    }

    // 리뷰 최초 생성
    // : 리뷰어가 리뷰를 등록한 것이 아닌, 예약 생성 후 리뷰의 마감기한, 상태만 먼저 등록
    public int insertReview(Review review) throws SQLException {
        int result = 0;
        String sql = "INSERT INTO review (reservation_id, rating, deadline, review_url, submitted, review_status) "
                + "VALUES (?, NULL, ?, NULL, 'N', 'P')";

        Object[] param = new Object[] {
                review.getReservationId(),
                review.getDeadline()
        };

        jdbcUtil.setSqlAndParameters(sql, param);

        try {
            result = jdbcUtil.executeUpdate();
            jdbcUtil.commit();
        } catch (Exception ex) {
            jdbcUtil.rollback();
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return result;
    }
    
    // 리뷰 제출 
    // : 리뷰어 측에서 실행
    // : 리뷰 링크, 평점 등록
    // : 마감 기한 내 작성 시 S(작성완료), 아닐 시 E(기한만료)
    public int submitReview(int reservationId, String reviewUrl, int rating) throws SQLException {
        int result = 0;
        String sql = "UPDATE review "
                + "SET review_url=?, rating=?, submitted='Y', review_status = CASE WHEN TRUNC(SYSDATE) <= TRUNC(deadline) "
                + "THEN 'S' ELSE 'E' END "
                + "WHERE reservation_id=? AND submitted='N'";

        jdbcUtil.setSqlAndParameters(sql, new Object[] { reviewUrl, rating, reservationId });

        try {
            result = jdbcUtil.executeUpdate();
            jdbcUtil.commit();
        } catch (Exception ex) {
            jdbcUtil.rollback();
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return result;
    }

    // 리뷰 마감일 수정 
    // : 식당 측에서 실행
    public int updateDeadline(int reservationId, LocalDateTime deadline) throws SQLException {
        int result = 0;
        String sql = "UPDATE review SET deadline = ? WHERE reservation_id = ?";

        Object[] param = new Object[] { deadline, reservationId };

        jdbcUtil.setSqlAndParameters(sql, param);

        try {
            result = jdbcUtil.executeUpdate();
            jdbcUtil.commit();
        } catch (Exception ex) {
            jdbcUtil.rollback();
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return result;
    } 

    // 리뷰 링크 수정 
    // : 리뷰어 측에서 실행
    public int updateUrl(Review review) throws SQLException {
        int result = 0;
        String sql = "UPDATE review "
                + "SET review_url = ? "
                + "WHERE reservation_id = ? ";

        Object[] param = new Object[] {
                review.getReviewUrl(),
                review.getReservationId()
        };

        jdbcUtil.setSqlAndParameters(sql, param);

        try {
            result = jdbcUtil.executeUpdate();
            jdbcUtil.commit();
        } catch (Exception ex) {
            jdbcUtil.rollback();
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return result;
    }

    // 리뷰 삭제
    // : 리뷰를 삭제해도 리뷰어 점수 기록은 남아있어야 함
    public int deleteReview(int reservationId) throws SQLException {
        int result = 0;
        String sql = "DELETE FROM review WHERE reservation_id=?";

        jdbcUtil.setSqlAndParameters(sql, new Object[] { reservationId });

        try {
            result = jdbcUtil.executeUpdate();
            jdbcUtil.commit();
        } catch (Exception ex) {
            jdbcUtil.rollback();
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return result;
    }
    
    // 모든 리뷰 조회
    public List<Review> getReviewList() {
        String sql = "SELECT * FROM review";

        jdbcUtil.setSqlAndParameters(sql, null);

        try {
            ResultSet rs = jdbcUtil.executeQuery();

            List<Review> reviewList = new ArrayList<>();

            while (rs.next()) {
                Review review = mapRowToReview(rs);
                reviewList.add(review);
            }
            return reviewList;
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return null;
    }

    // 리뷰어 아이디로 특정 리뷰어의 리뷰 조회
    public List<Review> getReviewByReviewerId(String reviewer_id) {
        String sql =  "SELECT rv.* FROM review rv "
                + "JOIN reservation rs ON rv.reservation_id = rs.reservation_id "
                + "WHERE rs.reviewer_id = ?";
        jdbcUtil.setSqlAndParameters(sql, new Object[] { reviewer_id });

        try {
            ResultSet rs = jdbcUtil.executeQuery();
            List<Review> reviewList = new ArrayList<>();

            while (rs.next()) {
                Review review = mapRowToReview(rs);
                reviewList.add(review);

            }
            return reviewList;

        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return null;
    }

    // 식당 아이디로 특정 식당의 리뷰 조회
    public List<Review> getReviewListByRestaurantId(String restaurantId) {
        String sql = "SELECT rv.* FROM review rv "
                + "JOIN reservation rs ON rv.reservation_id = rs.reservation_id "
                + "WHERE rs.restaurant_id=? ";

        jdbcUtil.setSqlAndParameters(sql, new Object[] { restaurantId });

        try {
            ResultSet rs = jdbcUtil.executeQuery();

            List<Review> reviewList = new ArrayList<>();

            while (rs.next()) {
                Review review = mapRowToReview(rs);
                reviewList.add(review);
            }

            return reviewList;
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return null;
    }

    private Review mapRowToReview(ResultSet rs) throws SQLException {
        Review review = new Review();

        review.setReservationId(rs.getInt("reservation_id"));
        review.setReviewUrl(rs.getString("review_url"));
        review.setDeadline(rs.getObject("deadline", LocalDateTime.class));
        int rating = rs.getInt("rating");
        review.setRating(rs.wasNull() ? null : rating);  
        review.setSubmitted(rs.getString("submitted"));
        review.setReviewStatus(rs.getString("review_status"));
        return review;
    }
}