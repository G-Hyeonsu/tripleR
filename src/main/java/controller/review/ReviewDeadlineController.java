package controller.review;

import java.time.*;
import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReviewManager;

public class ReviewDeadlineController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        try {
        	int reservationId = Integer.parseInt(request.getParameter("reservationId"));
			String date = request.getParameter("date");
			String time = request.getParameter("time");

			LocalDateTime deadline = LocalDateTime.of(
					LocalDate.parse(date),
					LocalTime.parse(time)
			);
			
            ReviewManager manager = ReviewManager.getInstance();
            int result = manager.setDeadline(reservationId, deadline);

            if (result > 0) {
                return "redirect:/restaurant/main?success=deadline update Success";
            } else {
                return "redirect:/restaurant/main?error=deadline update Failed";
            }
        } catch (Exception e) {
            request.setAttribute("deadlineUpdateFailed", true);
            request.setAttribute("exception", e);
            return "redirect:/restaurant/main?error=deadline update Error";
        }
	}
}
