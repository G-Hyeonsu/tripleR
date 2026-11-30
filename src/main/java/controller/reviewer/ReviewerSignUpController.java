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
	private static final long serialVersionUID = 1L;

	private static final String SIGNUP_FORM = "/userlogin/SignUpForReviewer.jsp";
	private static final String LOGIN_PAGE = "/userlogin/LoginForReviewer.jsp";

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
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		String phone = request.getParameter("phoneNumber");
		String birthStr = request.getParameter("birth");		// <input type="date"> → "yyyy-MM-dd"
		String blogUrl = request.getParameter("blogUrl");


		if (isEmpty(id) || isEmpty(name) || isEmpty(password) || isEmpty(phone)) {
			backToForm(request, response, "아이디, 이름, 비밀번호, 전화번호는 필수 입력입니다.");
			return;
		}

		if (reviewerDAO.existsById(id)) {
			backToForm(request, response, "이미 사용 중인 아이디입니다.");
			return;
		}

		Reviewer reviewer = new Reviewer();
		reviewer.setReviewerId(id);
		reviewer.setReviewerName(name);
		reviewer.setEmail(email);
		reviewer.setPassword(password);
		reviewer.setPhone(phone);
		reviewer.setBlogUrl(blogUrl);
		if (!isEmpty(birthStr)) {
			try {
				reviewer.setBirth(LocalDate.parse(birthStr));
			} catch (DateTimeParseException e) {
				backToForm(request, response, "생년월일 형식이 올바르지 않습니다.");
				return;
			}
		}

		int result = 0;
		try {
			result = reviewerDAO.insertReviewer(reviewer);
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (result > 0) {
			response.sendRedirect(request.getContextPath() + LOGIN_PAGE);
		} else {
			backToForm(request, response, "회원가입에 실패했습니다. 다시 시도해 주세요.");
		}
	}

	private void backToForm(HttpServletRequest request, HttpServletResponse response, String message)
			throws ServletException, IOException {
		request.setAttribute("errorMessage", message);
		request.getRequestDispatcher(SIGNUP_FORM).forward(request, response);
	}

	private boolean isEmpty(String s) {
		return s == null || s.trim().isEmpty();
	}
}