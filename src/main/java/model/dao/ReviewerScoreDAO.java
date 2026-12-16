package model.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import model.util.JDBCUtil;

public class ReviewerScoreDAO {
	private JDBCUtil jdbcUtil = null;

    public ReviewerScoreDAO() {
        jdbcUtil = new JDBCUtil();
    }
    
    // 점수 사유
    // +1 기한 내 리뷰 작성
    public static final String REASON_SUBMITTED = "작성함";
    // -1 기한 초과
    public static final String REASON_OVERDUE   = "기간초과"; 
	
	// 식당이 리뷰어 점수 +1
    public int addReviewerScore(int reservationId, String restaurantId) throws SQLException {
    	return giveReviewerScore(reservationId, restaurantId, 1, REASON_SUBMITTED, "'S'");
    }

    // 식당이 리뷰어 점수 -1 
    public int decreaseReviewerScore(int reservationId, String restaurantId) throws SQLException {
    	return giveReviewerScore(reservationId, restaurantId, -1, REASON_OVERDUE, "'E'");
    }

    // ReviewerScore 등록과 Reviewer.reviewer_score 누적을 하나의 트랜잭션으로 처리
    // 조건(이 식당의 예약, 리뷰 상태 일치, 예약당 1번)을 만족하지 않으면 0 반환
    private int giveReviewerScore(int reservationId, String restaurantId, int score, String reason, String statusList) {
        String sql = "BEGIN "
                + "INSERT INTO reviewerscore (reservation_id, score, reason, created_date) "
                + "SELECT rs.reservation_id, ?, ?, SYSDATE "
                + "FROM reservation rs JOIN review rv ON rs.reservation_id = rv.reservation_id "
                + "WHERE rs.reservation_id = ? AND rs.restaurant_id = ? "
                + "AND rv.review_status IN (" + statusList + "); "
                + "IF SQL%ROWCOUNT = 0 THEN "
                + "RAISE_APPLICATION_ERROR(-20001, '점수 부여 조건 불충족'); "
                + "END IF; "
                + "UPDATE reviewer SET reviewer_score = NVL(reviewer_score, 0) + ? "
                + "WHERE reviewer_id = (SELECT reviewer_id FROM reservation WHERE reservation_id = ?); "
                + "END;";

        jdbcUtil.setSqlAndParameters(sql, new Object[] { score, reason, reservationId, restaurantId, score, reservationId });

        try {
            jdbcUtil.executeUpdate();
            jdbcUtil.commit();
            return 1;
        } catch (Exception ex) {
            jdbcUtil.rollback();
            ex.printStackTrace();
            if (ex instanceof SQLException) {
            	int code = ((SQLException) ex).getErrorCode();
            	if (code == 1) {
            		return -1;   
            	}
            	if (code == 20001) {
            		return 0;    
            	}
            }
            return -2;  
        } finally {
            jdbcUtil.close();
        }
      
    }
    
    // 이 식당의 예약 중 이미 점수를 준 예약 조회 (화면에서 점수 버튼을 숨기기 위해)
    public Map<Integer, Integer> findGivenScores(String restaurantId) {
        Map<Integer, Integer> scores = new HashMap<>();
        String sql = "SELECT s.reservation_id, s.score FROM reviewerscore s "
                + "JOIN reservation rs ON s.reservation_id = rs.reservation_id "
                + "WHERE rs.restaurant_id = ?";
        jdbcUtil.setSqlAndParameters(sql, new Object[] { restaurantId });

        try {
            ResultSet rs = jdbcUtil.executeQuery();
            while (rs != null && rs.next()) {
                scores.put(rs.getInt(1), rs.getInt(2));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return scores;
    }

}
