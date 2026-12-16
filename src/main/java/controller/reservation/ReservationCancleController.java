package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReservationManager;

public class ReservationCancleController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		int reservationId = Integer.parseInt(request.getParameter("reservationId"));
		try {
	    	ReservationManager manager = ReservationManager.getInstance();
	        int result = manager.cancleReservation(reservationId);

	            if (result > 0) {
	            	  return "redirect:/reviewer/main?success=reservation cancled";
	            } else {
	            	 return "redirect:/reviewer/main?error=Failed";
	            }
	        } catch(Exception e) {
	            request.setAttribute("cancleFailed", true);
	            request.setAttribute("exception", e);
	            //실패시 돌아갈 페이지
	            return "redirect:/reviewer/main?error=Error";
	        } 
	}

}
