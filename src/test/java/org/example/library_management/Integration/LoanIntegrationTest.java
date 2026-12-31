package org.example.library_management.Integration;

import jakarta.persistence.EntityManagerFactory;
import org.example.library_management.Config.Role;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class LoanIntegrationTest extends ApiIntegrationTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private User user;
    private String token;

    @BeforeEach
    void logIn() {
        user = saveUser("user@test.com", Role.USER);
        token = tokenFor(user);
    }

    private RestTestClient.ResponseSpec borrow(Book book, String token) {
        return post("/loans", token, "{\"bookId\": %d}".formatted(book.getId()));
    }

    private Long borrowSuccessfully(Book book, String token) {
        return borrow(book, token).expectStatus().isCreated()
                .expectBody(LoanResponseDTO.class).returnResult().getResponseBody().getId();
    }

    private boolean isAvailable(Book book) {
        return bookRepository.findById(book.getId()).orElseThrow().isAvailable();
    }

    @Test
    void borrowReturnAndBorrowAgain() {
        Book book = saveBook("Test Book");

        Long loanId = borrowSuccessfully(book, token);
        assertFalse(isAvailable(book));
        borrow(book, token).expectStatus().isEqualTo(409);

        put("/loans/" + loanId + "/return", token, null).expectStatus().isNoContent();
        Loan returned = loanRepository.findById(loanId).orElseThrow();
        assertTrue(returned.isReturned());
        assertNotNull(returned.getReturnedAt());
        assertTrue(isAvailable(book));

        borrowSuccessfully(book, token);
        // Returning the old loan twice must not free the book, which is on loan again
        put("/loans/" + loanId + "/return", token, null).expectStatus().isEqualTo(409);
        assertFalse(isAvailable(book));
    }

    @Test
    void thirdActiveLoanIsRefusedUntilOneIsReturned() {
        Long firstLoan = borrowSuccessfully(saveBook("Book 1"), token);
        borrowSuccessfully(saveBook("Book 2"), token);
        Book third = saveBook("Book 3");

        borrow(third, token).expectStatus().isEqualTo(409);
        assertTrue(isAvailable(third));

        put("/loans/" + firstLoan + "/return", token, null).expectStatus().isNoContent();
        borrow(third, token).expectStatus().isCreated();
    }

    @Test
    void onlyTheOwnerOrAnAdminCanReturnALoan() {
        String otherUser = tokenFor(saveUser("other@test.com", Role.USER));
        String admin = tokenFor(saveUser("admin@test.com", Role.ADMIN));
        Book book = saveBook("Test Book");
        Long loanId = borrowSuccessfully(book, token);

        put("/loans/" + loanId + "/return", otherUser, null).expectStatus().isForbidden();
        assertFalse(isAvailable(book));

        put("/loans/" + loanId + "/return", admin, null).expectStatus().isNoContent();
        assertTrue(isAvailable(book));
    }

    @Test
    void missingBookOrLoan_returns404() {
        post("/loans", token, "{\"bookId\": 999999}").expectStatus().isNotFound();
        put("/loans/999999/return", token, null).expectStatus().isNotFound();
    }

    @Test
    void myLoans_showsOnlyMine() {
        User other = saveUser("other@test.com", Role.USER);
        Book mine = saveBook("Mine");
        saveReturnedLoan(user, mine);
        saveReturnedLoan(other, saveBook("Theirs"));

        get("/loans/me", token).expectStatus().isOk().expectBody()
                .jsonPath("$.totalElements").isEqualTo(1)
                .jsonPath("$.content[0].userId").isEqualTo(user.getId().intValue())
                .jsonPath("$.content[0].bookId").isEqualTo(mine.getId().intValue());
    }

    @Test
    void myLoans_doesNotRunOneQueryPerLoan() {
        for (int i = 0; i < 15; i++) {
            saveReturnedLoan(user, saveBook("Book " + i));
        }
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        try {
            statistics.clear();
            get("/loans/me?size=10", token).expectStatus().isOk().expectBody()
                    .jsonPath("$.content.length()").isEqualTo(10);
            // 1 for the logged-in user, 1 for the page of loans, 1 for the total count
            assertEquals(3, statistics.getPrepareStatementCount());
        } finally {
            statistics.setStatisticsEnabled(false);
        }
    }

    // ---------- Requests at the same time (@Version) ----------

    /** Starts every request at the same moment and returns their status codes in order. */
    private List<Integer> sendTogether(List<Callable<Integer>> requests) throws Exception {
        try (ExecutorService threads = Executors.newFixedThreadPool(requests.size())) {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Integer>> running = new ArrayList<>();
            for (Callable<Integer> request : requests) {
                running.add(threads.submit(() -> {
                    start.await();
                    return request.call();
                }));
            }
            start.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> request : running) {
                statuses.add(request.get());
            }
            return statuses;
        }
    }

    private int borrowStatus(Book book, String token) {
        return borrow(book, token).returnResult(String.class).getStatus().value();
    }

    @RepeatedTest(5)
    void eightUsersBorrowTheSameBook_onlyOneGetsIt() throws Exception {
        Book book = saveBook("Popular Book");
        List<Callable<Integer>> requests = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            String borrower = tokenFor(saveUser("racer" + i + "@test.com", Role.USER));
            requests.add(() -> borrowStatus(book, borrower));
        }

        List<Integer> statuses = sendTogether(requests);

        assertEquals(1, Collections.frequency(statuses, 201), "statuses: " + statuses);
        assertEquals(7, Collections.frequency(statuses, 409), "statuses: " + statuses);
        assertEquals(1, loanRepository.count());
        assertFalse(isAvailable(book));
    }

    @RepeatedTest(5)
    void oneUserBorrowsManyBooksAtOnce_cannotPassTheLimit() throws Exception {
        List<Book> books = new ArrayList<>();
        List<Callable<Integer>> requests = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Book book = saveBook("Book " + i);
            books.add(book);
            requests.add(() -> borrowStatus(book, token));
        }

        List<Integer> statuses = sendTogether(requests);

        int borrowed = Collections.frequency(statuses, 201);
        assertTrue(borrowed == 1 || borrowed == 2, "statuses: " + statuses);
        assertEquals(8 - borrowed, Collections.frequency(statuses, 409), "statuses: " + statuses);
        assertEquals(borrowed, loanRepository.findTotalLoansByIdAndActivity(user.getId(), false));
        // A refused request must be rolled back completely, so its book is still available
        assertEquals(8 - borrowed, books.stream().filter(this::isAvailable).count());
    }
}
