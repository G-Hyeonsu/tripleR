package controller.reviewer;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.dao.ReviewerDAO;
import model.domain.Reviewer;


@WebServlet("/reviewer/info/update")
public class ReviewerInfoUpdateController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private ReviewerDAO reviewerDAO = new ReviewerDAO();

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession();
		Reviewer loginReviewer = (Reviewer) session.getAttribute("loginReviewer");
		if (loginReviewer == null) {
			response.sendRedirect(request.getContextPath() + "/userlogin/LoginForReviewer.jsp");
			return;
		}
		String reviewerId = loginReviewer.getReviewerId();

		// 폼에서 입력한 값
		String reviewerName = request.getParameter("reviewerName");
		String phone = request.getParameter("phone");
		String email = request.getParameter("email");
		String birth = request.getParameter("birth");      // 예: 2003-05-21
		String blogUrl = request.getParameter("blogUrl");
		String currentPassword = request.getParameter("currentPassword");
		String newPassword = request.getParameter("newPassword");
		String newPasswordConfirm = request.getParameter("newPasswordConfirm");

		// 빈 칸이 있는지 확인
		if (reviewerName == null || reviewerName.trim().equals("")
				|| phone == null || phone.trim().equals("")
				|| email == null || email.trim().equals("")
				|| birth == null || birth.equals("")
				|| blogUrl == null || blogUrl.trim().equals("")) {
			goBack(request, response, "error", "정보를 모두 입력해주세요.");
			return;
		}

		if (currentPassword == null || reviewerDAO.login(reviewerId, currentPassword) == null) {
			goBack(request, response, "error", "현재 비밀번호가 맞지 않습니다.");
			return;
		}

		String password = currentPassword;
		if (newPassword != null && !newPassword.equals("")) {
			if (!newPassword.equals(newPasswordConfirm)) {
				goBack(request, response, "error", "새 비밀번호가 서로 다릅니다.");
				return;
			}
			password = newPassword;
		}

		Reviewer reviewer = new Reviewer();
		reviewer.setReviewerId(reviewerId);
		reviewer.setPassword(password);
		reviewer.setReviewerName(reviewerName.trim());
		reviewer.setPhone(phone.trim());
		reviewer.setEmail(email.trim());
		reviewer.setBirth(LocalDate.parse(birth));
		reviewer.setBlogUrl(blogUrl.trim());

		int result = 0;
		try {
			result = reviewerDAO.updateReviewer(reviewer);
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (result > 0) {
			Reviewer updated = reviewerDAO.findReviewerById(reviewerId);
			if (updated != null) {
				session.setAttribute("loginReviewer", updated);
			}
			goBack(request, response, "success", "내 정보가 수정되었습니다.");
		} else {
			goBack(request, response, "error", "정보를 수정하지 못했습니다. 다시 시도해주세요.");
		}
	}

	private void goBack(HttpServletRequest request, HttpServletResponse response, String type, String message)
			throws IOException {
		String url = request.getContextPath() + "/reviewer/main?tab=profile&" + type + "=" + URLEncoder.encode(message, "UTF-8");
		response.sendRedirect(url);
	}
}
