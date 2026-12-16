package controller.review;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReviewManager;

// 리뷰어가 제출한 리뷰 URL 수정
public class ReviewUrlUpdateController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		String reviewerId = (String) session.getAttribute("userId");
		
		try {
			int reservationId = Integer.parseInt(request.getParameter("reservationId"));
			String newUrl = request.getParameter("reviewUrl");
						int result = ReviewManager.getInstance().updateReviewUrl(reservationId, reviewerId, newUrl);
			
			if (result > 0) {
				return "redirect:/reviewer/main?success=review url update Success";
			} else {
				return "redirect:/reviewer/main?error=review url update Failed";
			}
		} catch (Exception e) {
			request.setAttribute("exception", e);
			return "redirect:/reviewer/main?error=review url update Error";
		}
	}
}

