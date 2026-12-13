package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReservationManager;
import model.domain.Reservation;
import java.time.LocalDateTime;
import java.time.*;

public class ReservationCreateController implements Controller {
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
    	HttpSession session = request.getSession();
		String restaurantId = (String) session.getAttribute("userId");
    	Reservation reservation = new Reservation();
    	
    	String date = request.getParameter("date");
    	String time = request.getParameter("time");
		
    	LocalDateTime reservationDate = LocalDateTime.of(
			LocalDate.parse(date),
			LocalTime.parse(time)
			);
        //reservation.setRestaurantId(request.getParameter("restaurantId"));
        reservation.setRestaurantId(restaurantId); 
        reservation.setReservationDate(reservationDate);
        
        try {
            ReservationManager manager = ReservationManager.getInstance();
            int result = manager.createReservation(reservation);

            if (result > 0) {
                return "redirect:/restaurant/main?success=reservation create Success";
            } else {
                return "redirect:/restaurant/main?error=reservation create Failed";
            }
        } catch(Exception e) {
            request.setAttribute("createFailed", true);
            request.setAttribute("exception", e);
            request.setAttribute("reservation", reservation);
            //실패시 돌아갈 페이지
            return "redirect:/restaurant/main?error=reservation create Error";
        }
    }    
}
