package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReservationManager;

public class ReservationCancelController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		int reservationId = Integer.parseInt(request.getParameter("reservationId"));
		try {
	    	ReservationManager manager = ReservationManager.getInstance();
	        int result = manager.cancelReservation(reservationId);

	            if (result > 0) {
	            	  return "redirect:/reviewer/main?success=reservation canceled";
	            } else {
	            	 return "redirect:/reviewer/main?error=Failed";
	            }
	        } catch(Exception e) {
	            request.setAttribute("cancelFailed", true);
	            request.setAttribute("exception", e);
	            //실패시 돌아갈 페이지
	            return "redirect:/reviewer/main?error=Error";
	        } 
	}

}
