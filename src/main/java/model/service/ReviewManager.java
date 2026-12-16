package model.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;
import model.dao.*;
import model.util.JDBCUtil;

public class ReviewManager {
	private static ReviewManager reviewMan = new ReviewManager();
    private ReviewDAO reviewDAO;
    private ReviewerScoreDAO reviewerScoreDAO;
    
    private ReviewManager() {
        try {
            reviewDAO = new ReviewDAO();
            reviewerScoreDAO = new ReviewerScoreDAO();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static ReviewManager getInstance() { return reviewMan; }
    
    public int setDeadline(int reservationId, LocalDateTime deadline) throws SQLException {
        return reviewDAO.updateDeadline(reservationId, deadline);
    }
    
    // 리뷰어가 리뷰 URL 제출
    // 반환: 제출 후 리뷰 상태 ("S": 기한 내 제출, "E": 기한 후 제출), 제출 실패 시 null
    // (이미 제출했거나, 본인 예약이 아니거나, 리뷰가 없는 경우 실패)
    public String submitReview(int reservationId, String reviewerId, String reviewUrl, int rating) {
        if (reviewUrl == null || reviewUrl.trim().isEmpty()) {
            return null;
        }
        JDBCUtil jdbcUtil = new JDBCUtil();
        try {
            int updated = reviewDAO.submitReview(reservationId, reviewerId, reviewUrl.trim(), rating, jdbcUtil);
            if (updated == 0) {
                jdbcUtil.rollback();
                return null;
            }
            String status = reviewDAO.getReviewStatus(reservationId, jdbcUtil);
            jdbcUtil.commit();
            return status;
        } catch (Exception e) {
            jdbcUtil.rollback();
            e.printStackTrace();
            return null;
        } finally {
            jdbcUtil.close();
        }
    }

    // 식당이 리뷰어 점수 +1 (리뷰 상태가 S이고 아직 점수를 주지 않은 예약만 가능)
    // 1 성공 / 0 실패
    public int increaseReviewerScore(int reservationId, String restaurantId) throws SQLException {
        return reviewerScoreDAO.addReviewerScore(reservationId, restaurantId);
    }

    // 식당이 리뷰어 점수 -1 (리뷰 상태가 E이고 아직 점수를 주지 않은 예약만 가능)
    // 1 성공 / 0 실패
    public int decreaseReviewerScore(int reservationId, String restaurantId) throws SQLException {
        return reviewerScoreDAO.decreaseReviewerScore(reservationId, restaurantId);
    }

    // 마감일이 지난 미제출 리뷰를 E(기한만료)로 변경
    // 변경된 리뷰 수 (오류 시 -1)
    public int expireOverdueReviews() {
        try {
            return reviewDAO.expireUnsubmittedReviews();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }
    // 리뷰어가 제출한 리뷰 URL 수정
    // 1 성공  0 실패 
    public int updateReviewUrl(int reservationId, String reviewerId, String newUrl) throws SQLException {
    	if (newUrl == null || newUrl.trim().isEmpty()) {
    		return 0;
    		}
    	return reviewDAO.updateUrl(reservationId, reviewerId, newUrl.trim());
    }
    
    // 리뷰어가 제출한 리뷰 삭제 (제출 전 상태로 되돌림, 리뷰어 점수 기록은 그대로 남음)
    // 1 성공  0 실패 
    public int deleteReview(int reservationId, String reviewerId) throws SQLException {
    	return reviewDAO.deleteReview(reservationId, reviewerId);
    }
    
 // 이 식당이 이미 점수를 준 예약 {reservationId -> 점수(+1 / -1)}
    public Map<Integer, Integer> findGivenScores(String restaurantId) {
    	return reviewerScoreDAO.findGivenScores(restaurantId);
    }
}

