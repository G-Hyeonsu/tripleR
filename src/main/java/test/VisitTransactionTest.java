package test;

import java.util.Scanner;

import model.dao.ReservationDAO;
import model.dao.ReviewDAO;
import model.domain.Reservation;
import model.domain.Review;
import model.service.ReservationManager;

public class VisitTransactionTest {

    private static ReservationDAO reservationDao = new ReservationDAO();
    private static ReviewDAO reviewDao = new ReviewDAO();

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        // 현재 예약 목록 (A 상태인 id를 고르기 위함)
        System.out.println("===== 전체 예약 목록 =====");
        for (Reservation r : reservationDao.getReservationList()) {
            System.out.println(r);
        }

        System.out.print("\n방문완료 처리할 reservationId 입력: ");
        int reservationId = scanner.nextInt();

        System.out.println("\n----- 실행 전 -----");
        printReservation(reservationId);
        printReview(reservationId);

        // 트랜잭션 실행
        int result = ReservationManager.getInstance().completeVisitAndCreateReview(reservationId);
        System.out.println("\n>>> 결과: " + result + (result > 0 ? " (성공)" : " (실패/롤백)"));

        System.out.println("\n----- 실행 후 -----");
        printReservation(reservationId);
        printReview(reservationId);

        scanner.close();
    }

    private static void printReservation(int reservationId) {
        for (Reservation r : reservationDao.getReservationList()) {
            if (r.getReservationId() == reservationId) {
                System.out.println("예약: " + r);
                return;
            }
        }
        System.out.println("예약: (해당 id 없음)");
    }

    private static void printReview(int reservationId) {
        boolean found = false;
        for (Review rv : reviewDao.getReviewList()) {
            if (rv.getReservationId() == reservationId) {
                System.out.println("리뷰: " + rv);
                found = true;
            }
        }
        if (!found) System.out.println("리뷰: (없음)");
    }
}