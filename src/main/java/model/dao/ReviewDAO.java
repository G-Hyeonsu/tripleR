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
    public int insertReview(int reservationId, JDBCUtil jdbcUtil) throws Exception {
        String sql = "INSERT INTO review (reservation_id, rating, deadline, review_url, submitted, review_status) "
                   + "VALUES (?, NULL, SYSDATE + 7, NULL, 'N', 'P')";
        jdbcUtil.setSqlAndParameters(sql, new Object[] { reservationId });
        return jdbcUtil.executeUpdate(); 
    }
    
    // 리뷰 URL 제출
    // 마감일 이내 제출: S
    // 마감일 이후 제출: E
    // 점수 반영은 ReviewManager에서 처리
    public int submitReview(int reservationId, String reviewerId, String reviewUrl, int rating, JDBCUtil jdbcUtil)
            throws Exception {
        String sql =
                "UPDATE review SET review_url = ?, rating = ?, submitted = 'Y', "
                + "review_status = CASE WHEN SYSDATE <= deadline THEN 'S' ELSE 'E' END "
                + "WHERE reservation_id = ? AND submitted = 'N' AND deadline IS NOT NULL "
                + "AND reservation_id IN (SELECT reservation_id FROM reservation WHERE reviewer_id = ?)";
        jdbcUtil.setSqlAndParameters(sql, new Object[] { reviewUrl, rating, reservationId, reviewerId });
        return jdbcUtil.executeUpdate();
    }


    
    // 제출 후 상태 확인용 
    public String getReviewStatus(int reservationId, JDBCUtil jdbcUtil) 
    		throws Exception {
        jdbcUtil.setSqlAndParameters(
            "SELECT review_status FROM review WHERE reservation_id = ?",
            new Object[] { reservationId });
        ResultSet rs = jdbcUtil.executeQuery();
        return rs.next() ? rs.getString(1) : null;
    }

    // 마감일이 지났지만 제출하지 않은 리뷰를 E로 변경
    public int expireUnsubmittedReviews() throws Exception {

    	String sql =
    			"UPDATE review SET review_status = 'E' " +
    					"WHERE submitted = 'N' " +
    					"AND review_status = 'P' " +
    					"AND deadline < SYSDATE";

    	jdbcUtil.setSqlAndParameters(sql, null);

    	try {
    		int result = jdbcUtil.executeUpdate();
    		jdbcUtil.commit();
    		return result;
    	} catch (Exception ex) {
    		jdbcUtil.rollback();
    		throw ex;
    	} finally {
    		jdbcUtil.close();
    	}
    }


    // 리뷰 마감일 수정 
    // : 식당 측에서 실행
    public int updateDeadline(int reservationId, LocalDateTime deadline) throws SQLException {
        int result = 0;
        String sql = "UPDATE review SET deadline = ? WHERE reservation_id = ? AND submitted = 'N'";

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
    public int updateUrl(int reservationId, String reviewerId, String newUrl) throws SQLException {
        int result = 0;
        String sql = "UPDATE review SET review_url = ? "
        		+ "WHERE reservation_id = ? AND submitted = 'Y' "
        		+ "AND reservation_id IN (SELECT reservation_id FROM reservation WHERE reviewer_id = ?)";
        		
        jdbcUtil.setSqlAndParameters(sql, new Object[] { newUrl, reservationId, reviewerId });
        		 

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
    public int deleteReview(int reservationId, String reviewerId) throws SQLException {
        int result = 0;
        String sql = "UPDATE review SET review_url = NULL, rating = NULL, submitted = 'N', review_status = 'P' "
        		+ "WHERE reservation_id = ? AND submitted = 'Y' "
        		+ "AND reservation_id IN (SELECT reservation_id FROM reservation WHERE reviewer_id = ?)";

        jdbcUtil.setSqlAndParameters(sql, new Object[] { reservationId, reviewerId });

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