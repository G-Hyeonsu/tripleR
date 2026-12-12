package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReservationManager;

public class ReservationVisitController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		int reservationId = 1;  // 추후 프론트 구조에 맞춰서 id 가져와야 합니다! 현재는 임시 값입니다.
		
		try {
			ReservationManager manager = ReservationManager.getInstance();
			int result = manager.completeVisitAndCreateReview(reservationId);
			
			if (result > 0) {
				return "redirect:/restaurant/main?success=visit complete Success";
			} else {
				return "redirect:/restaurant/main?error=visit complete Failed";
			}
		} catch (Exception e) {
			request.setAttribute("visitFailed", true);
            request.setAttribute("exception", e);
            return "redirect:/restaurant/main?error=visit complete Error";
		}
	}
}
