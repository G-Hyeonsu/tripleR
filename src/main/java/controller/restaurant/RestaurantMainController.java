package controller.restaurant;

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
		HttpSession session = request.getSession();
		
		String id = (String) session.getAttribute("userId");
        if (id == null || !"restaurant".equals(session.getAttribute("userType"))) {
            return "redirect:/restaurant/login";
        }
		
		Restaurant restaurant = manager.findById(id);
		
		request.setAttribute("restaurant", restaurant);
		request.setAttribute("mainLoaded", true);
		
		return "/mainpage/mainForRestaurant.jsp";
	}

}
