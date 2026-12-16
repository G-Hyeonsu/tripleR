package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReservationManager;

public class ReservationApproveController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		int reservationId = Integer.parseInt(request.getParameter("reservationId"));
	    try {
	    	ReservationManager manager = ReservationManager.getInstance();
	    	int result = manager.approveReservation(reservationId);
	    	
	            if (result > 0) {
	            	  return "redirect:/restaurant/main?success=Success";
	            } else {
	            	 return "redirect:/restaurant/main?error=reservation Failed";
	            }
	        } catch(Exception e) {
	            request.setAttribute("approveFailed", true);
	            request.setAttribute("exception", e);
	            //실패시 돌아갈 페이지 (JSP 구현 후 바꿔야함)
	            return "redirect:/restaurant/main?error=reservation Error";
	        } 
	}

}
