package controller.reviewer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.dao.ReviewerDAO;
import model.domain.Reviewer;

@WebServlet("/reviewer/signup")
public class ReviewerSignUpController extends HttpServlet {
	private static final String SIGNUP_FORM = "/userlogin/SignUpForReviewer.jsp";
	private static final String LOGIN_URL = "/userlogin/LoginForReviewer.jsp";

	private ReviewerDAO reviewerDAO = new ReviewerDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// 회원가입 폼으로 이동
		RequestDispatcher dispatcher = request.getRequestDispatcher(SIGNUP_FORM);
		dispatcher.forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");		

		String id = request.getParameter("id");
		String name = request.getParameter("name");
		String emailPrefix = request.getParameter("emailPrefix");
		String emailDomain = request.getParameter("emailDomain");
		String password = request.getParameter("password");
		String phone = request.getParameter("phoneNumber");
		String birthStr = request.getParameter("birth");
		String blogUrl = request.getParameter("blogUrl");

		Reviewer reviewer = new Reviewer();
		reviewer.setReviewerId(id);
		reviewer.setReviewerName(name);
		reviewer.setEmail(emailPrefix + "@" + emailDomain);
		reviewer.setPassword(password);
		reviewer.setPhone(phone);
		reviewer.setBirth(LocalDate.parse(birthStr));
		reviewer.setBlogUrl(blogUrl);
		
		// DAO 호출
		try {
			int signedUp = reviewerDAO.insertReviewer(reviewer);
			if (signedUp == 1) {
				response.sendRedirect(request.getContextPath() + LOGIN_URL + "?signup=success");
			} 
		} catch (Exception e) {
			 e.printStackTrace();
		}
	}
}