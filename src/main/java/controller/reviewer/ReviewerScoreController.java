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
			} else if (result == -1) {
				return "redirect:/restaurant/main?error=already scored (점수는 예약당 한 번만 줄 수 있어요)";
			} else if (result == -2) {
				return "redirect:/restaurant/main?error=reviewer score update DB Error (콘솔 로그 확인)";
			} else {
				return "redirect:/restaurant/main?error=reviewer score update Failed";
			}
		} catch (Exception e) {
			request.setAttribute("exception", e);
			return "redirect:/restaurant/main?error=reviewer score update Error";
		}
	}
}
