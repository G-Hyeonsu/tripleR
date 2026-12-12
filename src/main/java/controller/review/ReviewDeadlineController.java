package controller.review;

import java.time.*;
import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReviewManager;

public class ReviewDeadlineController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		int reservationId = 1;  // 추후 프론트 구조에 맞춰서 id, date, time 가져와야 합니다! 현재는 임시 값입니다.
		String date = "2027-01-01";
		String time = "12:00";
//		String date = request.getParameter("date");
//      String time = request.getParameter("time");
        
        LocalDateTime deadline = LocalDateTime.of(
                LocalDate.parse(date),
                LocalTime.parse(time)
        );
        
        try {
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
