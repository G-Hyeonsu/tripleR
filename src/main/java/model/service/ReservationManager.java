package model.service;
import java.sql.SQLException;

import model.dao.*;
import model.domain.Reservation;

public class ReservationManager {
	private static ReservationManager reservationMan = new ReservationManager();
	private ReservationDAO reservationDAO;
	
	private ReservationManager() {
	    try {
		reservationDAO = new ReservationDAO();
	    } catch(Exception e) {
		e.printStackTrace();
	    }
	}
	public static ReservationManager getInstance() {return reservationMan;}
	
	public int createReservation(Reservation reservation) throws SQLException {
	        return reservationDAO.insertReservation(reservation);
	}
}
