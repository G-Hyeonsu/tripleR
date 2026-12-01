package controller.reviewer;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReservationManager;
import java.util.*;
import model.domain.*;

public class ReviewerMainController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		ReservationManager manager = ReservationManager.getInstance();
		HttpSession session = request.getSession();
		
		if (session.getAttribute("loginReviewer") == null) {
			return "redirect:/reviewer/login";
		}
		
		Map<Restaurant, List<Reservation>> openReservations = manager.findOpenReservationsByRestaurant();
		
		request.setAttribute("openReservations", openReservations);
		request.setAttribute("mainLoaded", true);
		
		return "/mainpage/mainForReviewer.jsp";
	}
	
}
