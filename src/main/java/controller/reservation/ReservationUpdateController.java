package controller.reservation;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.domain.Reservation;
import model.service.ReservationManager;

public class ReservationUpdateController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		Reservation reservation = new Reservation();

		int reservationId = Integer.parseInt(request.getParameter("reservationId"));

	    try {
	    	ReservationManager manager = ReservationManager.getInstance();
	        String date = request.getParameter("date");
	    	String time = request.getParameter("time");
	    		
	    	LocalDateTime newDate = LocalDateTime.of(
	    			LocalDate.parse(date),
	    			LocalTime.parse(time)
	    	);
	    	int result = manager.updateReservationById(reservationId, newDate);
	        if (result > 0) {
	        	return "redirect:/restaurant/main?success=reservation update Success";
	        } else {
	                return "redirect:/restaurant/main?error=reservation update Failed";
	            }
	        } catch(Exception e) {
	            request.setAttribute("createFailed", true);
	            request.setAttribute("exception", e);
	            request.setAttribute("reservation", reservation);
	            //실패시 돌아갈 페이지
	            return "redirect:/restaurant/main?error=reservation update Error";
	        }
	}
}
