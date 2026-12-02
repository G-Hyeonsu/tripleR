package model.service;
import java.sql.SQLException;


import java.util.*;
import model.dao.*;
import model.domain.*;

public class ReservationManager {
	private static ReservationManager reservationMan = new ReservationManager();
	private ReservationDAO reservationDAO;
	private RestaurantDAO restaurantDAO; 
	
	private ReservationManager() {
	    try {
			reservationDAO = new ReservationDAO();
			restaurantDAO = new RestaurantDAO();
	    } catch(Exception e) {
	    	e.printStackTrace();
	    }
	}
	public static ReservationManager getInstance() {return reservationMan;}
	
	public int createReservation(Reservation reservation) throws SQLException {
	        return reservationDAO.insertReservation(reservation);
	}
	
	public Map<Restaurant, List<Reservation>> findOpenReservationsByRestaurant() {
		Map<Restaurant, List<Reservation>> reservationMap = new HashMap<>();
		Map<String, Restaurant> restaurantCache = new HashMap<>();
		List<Reservation> reservationList = reservationDAO.findReservationByStatus("R");
		
		for (Reservation reservation : reservationList) {
			String restaurantId = reservation.getRestaurantId();
			
			Restaurant restaurant = restaurantCache.get(restaurantId);
			
			if(restaurant == null) {
				restaurant = restaurantDAO.findRestaurantById(restaurantId);
				restaurantCache.put(restaurantId, restaurant);
			}
	
			if (!reservationMap.containsKey(restaurant)) {
				reservationMap.put(restaurant, new ArrayList<>());
			}
			reservationMap.get(restaurant).add(reservation);
			//reservationMap.put(restaurant, reservationList);
		}
		
		return reservationMap;
	}
}
