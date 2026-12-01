package controller.reservation;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.ReservationManager;
import model.domain.Reservation;
import java.time.LocalDateTime;

public class ReservationCreateController implements Controller {
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
	Reservation reservation = new Reservation();
	
	String date = request.getParameter("reservationDate");
	LocalDateTime reservationDate = LocalDateTime.parse(date);
        reservation.setRestaurantId(request.getParameter("restaurantId"));
        reservation.setReviewerId(request.getParameter("reviewerId"));
        reservation.setReservationDate(reservationDate);
        
        try {
            ReservationManager manager = ReservationManager.getInstance();
            manager.createReservation(reservation);
            //예약 등록 성공시 돌아갈 페이지
            return "redirect:/...";
        } catch(Exception e) {
            request.setAttribute("createFailed", true);
            request.setAttribute("exception", e);
            request.setAttribute("reservation", reservation);
            //실패시 돌아갈 페이지
            return "/...";
        }
    }    
}
