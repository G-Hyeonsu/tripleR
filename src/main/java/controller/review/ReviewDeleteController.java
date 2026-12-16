package controller.review;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReviewManager;

// 리뷰어가 제출한 리뷰 삭제 (리뷰어 점수 기록은 남음)
public class ReviewDeleteController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		String reviewerId = (String) session.getAttribute("userId");
		
		try {
			int reservationId = Integer.parseInt(request.getParameter("reservationId"));
			int result = ReviewManager.getInstance().deleteReview(reservationId, reviewerId);
			
			if (result > 0) {
				return "redirect:/reviewer/main?success=review delete Success";
			} else {
				return "redirect:/reviewer/main?error=review delete Failed";
			}
		} catch (Exception e) {
			request.setAttribute("exception", e);
			return "redirect:/reviewer/main?error=review delete Error";
		}
	}
}
