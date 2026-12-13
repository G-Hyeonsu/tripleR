package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReservationManager;
import model.domain.Reservation;
import java.time.LocalDateTime;
import java.time.*;

public class ReservationDeleteController implements Controller {
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
    	int reservationId = Integer.parseInt(request.getParameter("reservationId"));

	    try {
	    	ReservationManager manager = ReservationManager.getInstance();
	        int result = manager.deleteReservationById(reservationId);

	            if (result > 0) {
	            	  return "redirect:/restaurant/main?success=reservation delete Success";
	            } else {
	            	 return "redirect:/restaurant/main?error=reservation delete Failed";
	            }
	        } catch(Exception e) {
	            request.setAttribute("createFailed", true);
	            request.setAttribute("exception", e);
	            //실패시 돌아갈 페이지
	            return "redirect:/restaurant/main?error=reservation delete Error";
	        }
    }    
}
