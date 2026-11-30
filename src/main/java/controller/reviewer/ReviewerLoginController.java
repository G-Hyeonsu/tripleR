package controller.reviewer;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.domain.Reviewer;
import model.service.ReviewerManager;

public class ReviewerLoginController implements Controller{

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String reviewerId = request.getParameter("reviewerId");
		String reviewerPw = request.getParameter("reviewerPw");
		
		try {
			ReviewerManager manager = ReviewerManager.getInstance();
			Reviewer reviewer = manager.login(reviewerId, reviewerPw);
			
			HttpSession session = request.getSession();
			session.setAttribute("userId", reviewer.getReviewerId());
			session.setAttribute("userType", "reviewer");  // 회원 유형 구분용 (리뷰어 또는 식당)
			
			return "redirect:/미정";
			
		} catch (Exception e) {
			request.setAttribute("loginFailed", true);
			request.setAttribute("exception", e);
			
			return "/UserLogin/LoginForReviewer.jsp"; 
		}
	}

}
