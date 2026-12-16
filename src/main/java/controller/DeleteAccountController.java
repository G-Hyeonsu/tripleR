package controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ReviewerManager;
import model.service.RestaurantManager;

public class DeleteAccountController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            return "redirect:/reviewer/login";
        }
        
        String inputPwd = request.getParameter("password");
        String userId = (String) session.getAttribute("userId");
        String userType = (String) session.getAttribute("userType");

        int result = 0;

        try {
	        if ("reviewer".equals(userType)) {
	            result = ReviewerManager.getInstance().deleteReviewer(userId, inputPwd);
	        }
	        else if ("restaurant".equals(userType)) {
	            result = RestaurantManager.getInstance().deleteRestaurant(userId, inputPwd);
	        }
	        if (result > 0) {
	            session.invalidate();
	            if ("reviewer".equals(userType)) {
                    return "redirect:/reviewer/login";
                }
                else {
                    return "redirect:/restaurant/login";
                }
	        }
        } catch (Exception e) {
        	request.setAttribute("deleteAccountFailed", true);
        	e.printStackTrace();
        }
        if ("reviewer".equals(userType)) {
            return "redirect:/reviewer/main?error=deleteFailed&tab=profile";
        }
        else {
            return "redirect:/restaurant/main?error=deleteFailed&tab=info";
        }
	}
}
