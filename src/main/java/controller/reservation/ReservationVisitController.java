package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReservationManager;

public class ReservationVisitController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		try {
			int reservationId = Integer.parseInt(request.getParameter("reservationId"));
			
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
