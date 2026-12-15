package model.service;

import java.sql.SQLException;

import model.dao.ReviewerDAO;
import model.domain.Reviewer;
import model.exception.LoginFailedException;

public class ReviewerManager {
	private static ReviewerManager reviewerMan = new ReviewerManager();
    private ReviewerDAO ReviewerDAO;

    private ReviewerManager() {
        try {
            ReviewerDAO = new ReviewerDAO();
        } catch (Exception e) {
            e.printStackTrace();
        }           
    }
    
    public static ReviewerManager getInstance() {
    	return reviewerMan;
    }

    // 로그인
    public Reviewer login(String reviewerId, String reviewerPw) throws SQLException, LoginFailedException {
    	if (reviewerId == null || reviewerPw == null) {
    		throw new LoginFailedException("아이디와 비밀번호를 입력해 주세요.");
    	}
    	
    	Reviewer reviewer = ReviewerDAO.login(reviewerId, reviewerPw);
    	
    	if (reviewer == null) {
    		throw new LoginFailedException("아이디 또는 비밀번호가 올바르지 않습니다.");
    	}
    	
    	return reviewer;
    }

    
    public ReviewerDAO getReviewerDAO() { 
    	return this.ReviewerDAO;
    }
     
    
    // 회원 탈퇴
    public int deleteReviewer(String reviewerId, String inputPwd) throws Exception {
		return ReviewerDAO.deleteReviewer(reviewerId, inputPwd);
	}
}
