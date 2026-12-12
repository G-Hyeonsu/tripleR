package test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Scanner;

import model.dao.ReviewDAO;
import model.domain.Review;
import model.service.ReviewManager;

public class DeadlineUpdateTest {

    private static ReviewDAO reviewDao = new ReviewDAO();

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        // 현재 리뷰 목록 (reservationId, deadline, submitted 확인용)
        System.out.println("===== 전체 리뷰 목록 =====");
        for (Review rv : reviewDao.getReviewList()) {
            System.out.println(rv);
        }

        System.out.print("\n데드라인을 수정할 reservationId 입력: ");
        int reservationId = scanner.nextInt();

        System.out.print("새 데드라인 날짜(yyyy-MM-dd): ");
        LocalDate date = LocalDate.parse(scanner.next());
        System.out.print("새 데드라인 시간(HH:mm): ");
        LocalTime time = LocalTime.parse(scanner.next());
        LocalDateTime deadline = LocalDateTime.of(date, time);

        System.out.println("\n----- 실행 전 -----");
        printReview(reservationId);

        // 데드라인 수정
        int result = ReviewManager.getInstance().setDeadline(reservationId, deadline);
        System.out.println("\n>>> setDeadline 결과: " + result
                + (result > 0 ? " (성공)" : " (실패 - 미제출 리뷰가 아니거나 해당 리뷰 없음)"));

        System.out.println("\n----- 실행 후 -----");
        printReview(reservationId);

        scanner.close();
    }

    private static void printReview(int reservationId) {
        boolean found = false;
        for (Review rv : reviewDao.getReviewList()) {
            if (rv.getReservationId() == reservationId) {
                System.out.println("리뷰: " + rv);
                found = true;
            }
        }
        if (!found) {
            System.out.println("리뷰: (해당 reservationId 없음)");
        }
    }
}