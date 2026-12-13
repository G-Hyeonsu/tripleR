package controller.reservation;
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
	        int result = manager.deleteReservationById(reservationId);

	            if (result > 0) {
	                return "redirect:/restaurant/main?success=reservation delete Success";
	            } else {
	                return "redirect:/restaurant/main?error=reservation delete Failed";
	            }
	        } catch(Exception e) {
	            request.setAttribute("createFailed", true);
	            request.setAttribute("exception", e);
	            request.setAttribute("reservation", reservation);
	            //실패시 돌아갈 페이지
	            return "redirect:/restaurant/main?error=reservation delete Error";
	        }
	}
}
