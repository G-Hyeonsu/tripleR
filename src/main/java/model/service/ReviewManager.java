package model.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import model.dao.*;

public class ReviewManager {
	private static ReviewManager reviewMan = new ReviewManager();
    private ReviewDAO reviewDAO;
    
    private ReviewManager() {
        try {
            reviewDAO = new ReviewDAO();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static ReviewManager getInstance() { return reviewMan; }
    
    public int setDeadline(int reservationId, LocalDateTime deadline) throws SQLException {
        return reviewDAO.updateDeadline(reservationId, deadline);
    }
}
