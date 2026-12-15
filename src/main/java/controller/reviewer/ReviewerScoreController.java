package controller.reviewer;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReviewManager;

// 식당이 리뷰어 점수 올리기 내리기 
public class ReviewerScoreController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		String restaurantId = (String) session.getAttribute("userId");
		
		try {
			int reservationId = Integer.parseInt(request.getParameter("reservationId"));
			String action = request.getParameter("action");
			ReviewManager manager = ReviewManager.getInstance();
			
			int result;
			if ("up".equals(action)) {
				result = manager.increaseReviewerScore(reservationId, restaurantId);
			} else if ("down".equals(action)) {
				result = manager.decreaseReviewerScore(reservationId, restaurantId);
			} else {
				return "redirect:/restaurant/main?error=invalid score action";
			}
			
			if (result > 0) {
				return "redirect:/restaurant/main?success=reviewer score update Success";
			} else {
				return "redirect:/restaurant/main?error=reviewer score update Failed";
			}
		} catch (Exception e) {
			request.setAttribute("exception", e);
			return "redirect:/restaurant/main?error=reviewer score update Error";
		}
	}
}
