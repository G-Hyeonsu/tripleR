package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReviewerManager;
import model.service.RestaurantManager;

@WebServlet("/delete")
public class DeleteAccountController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            return "redirect:/";
        }

        String userId = (String) session.getAttribute("userId");
        String userType = (String) session.getAttribute("userType");

        int result = 0;

        try {
	        if ("reviewer".equals(userType)) {
	            result = ReviewerManager.getInstance().deleteReviewer(userId);
	        }
	        else if ("restaurant".equals(userType)) {
	            result = RestaurantManager.getInstance().deleteRestaurant(userId);
	        }
	
	        if (result > 0) {
	            session.invalidate();
	            return "redirect:/";
	        } 
	        
        } catch (Exception e) {
        	e.printStackTrace();
        }
        if ("reviewer".equals(userType)) {
            return "redirect:/reviewer/main?error=deleteFailed";
        }
        else if ("restaurant".equals(userType)) {
            return "redirect:/restaurant/main?error=deleteFailed";
        }
        return "redirect:/";
	}

}
