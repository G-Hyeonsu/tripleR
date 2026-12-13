package controller.restaurant;

import java.util.List;
import java.util.Map;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.domain.*;
import model.service.*;

public class RestaurantMainController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		RestaurantManager manager = RestaurantManager.getInstance();
		ReservationManager reservationManager = ReservationManager.getInstance();
		HttpSession session = request.getSession();
		
		String id = (String) session.getAttribute("userId");
        if (id == null || !"restaurant".equals(session.getAttribute("userType"))) {
            return "redirect:/restaurant/login";
        }
		
		Restaurant restaurant = manager.findById(id);
		
		request.setAttribute("restaurant", restaurant);
		request.setAttribute("mainLoaded", true);
		
		//예약목록 가져오기
		List<Reservation> reservation = reservationManager.findReservationsByRestaurant(id);
		request.setAttribute("reservationList", reservation);
		
		return "/mainpage/mainForRestaurant.jsp";
	}

}
