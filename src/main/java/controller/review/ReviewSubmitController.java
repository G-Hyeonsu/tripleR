package controller.review;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReviewManager;

// 리뷰어가 리뷰 URL 제출
public class ReviewSubmitController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		String reviewerId = (String) session.getAttribute("userId");
		
		try {
			int reservationId = Integer.parseInt(request.getParameter("reservationId"));
			String reviewUrl = request.getParameter("reviewUrl");
			int rating = Integer.parseInt(request.getParameter("rating"));
			
			String status = ReviewManager.getInstance().submitReview(reservationId, reviewerId, reviewUrl, rating);
			
			if ("S".equals(status)) {
				return "redirect:/reviewer/main?success=review submit Success";
			} else if ("E".equals(status)) {
				return "redirect:/reviewer/main?success=review submitted after deadline";
			} else {
				return "redirect:/reviewer/main?error=review submit Failed";
			}
		} catch (Exception e) {
			request.setAttribute("exception", e);
			return "redirect:/reviewer/main?error=review submit Error";
		}
	}
}
