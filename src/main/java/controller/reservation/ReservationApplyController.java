package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReservationManager;

public class ReservationApplyController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
	    String reviewerId = (String) session.getAttribute("userId");
	    int reservationId = Integer.parseInt(request.getParameter("reservationId"));

	    try {
	    	ReservationManager manager = ReservationManager.getInstance();
	        int result = manager.applyReservation(reservationId, reviewerId);

	            if (result > 0) {
	            	  return "redirect:/reviewer/main?success=reservation apply Success";
	            } else {
	            	 return "redirect:/reviewer/main?error=reservation apply Failed";
	            }
	        } catch(Exception e) {
	            request.setAttribute("createFailed", true);
	            request.setAttribute("exception", e);
	            //실패시 돌아갈 페이지
	            return "redirect:/reviewer/main?error=reservation apply Error";
	        } 
	}
}
