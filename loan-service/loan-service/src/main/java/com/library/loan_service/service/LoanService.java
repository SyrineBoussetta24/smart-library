
package com.library.loan_service.service;

import com.library.loan_service.client.BookClient;
import com.library.loan_service.client.UserClient;
import com.library.loan_service.dto.BookResponse;
import com.library.loan_service.dto.LoanRequest;
import com.library.loan_service.dto.UserResponse;
import com.library.loan_service.entity.Loan;
import com.library.loan_service.entity.LoanStatus;
import com.library.loan_service.repository.LoanRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.library.loan_service.service.LoanEventPublisher;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserClient userClient;
    private final BookClient bookClient;
    private final LoanEventPublisher loanEventPublisher;

    public LoanService(
            LoanRepository loanRepository,
            UserClient userClient,
            BookClient bookClient,
            LoanEventPublisher loanEventPublisher) {

        this.loanRepository = loanRepository;
        this.userClient = userClient;
        this.bookClient = bookClient;
        this.loanEventPublisher = loanEventPublisher;
    }

    // Créer un emprunt
    @Transactional
    public Loan createLoan(LoanRequest request) {

        // 1. Vérifier l'utilisateur
        UserResponse user = userClient.getUserById(request.getUserId());

        if (user == null) {
            throw new RuntimeException("Utilisateur introuvable");
        }

        // 2. Vérifier le livre
        BookResponse book = bookClient.getBookById(request.getBookId());

        if (book == null) {
            throw new RuntimeException("Livre introuvable");
        }

        // 3. Vérifier sa disponibilité
        if (!Boolean.TRUE.equals(book.getAvailable())) {
            throw new RuntimeException("Ce livre n'est pas disponible");
        }

        // 4. Réserver le livre dans Book Service
        bookClient.updateAvailability(book.getId(), false);

        // 5. Créer l'emprunt
        Loan loan = new Loan();

        loan.setUserId(user.id());        loan.setBookId(book.getId());
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        loan.setStatus(LoanStatus.ACTIVE);

        Loan savedLoan = loanRepository.save(loan);

        loanEventPublisher.publishLoanCreated(
                savedLoan.getId(),
                savedLoan.getUserId(),
                savedLoan.getBookId()
        );

        return savedLoan;
    }

    // Retourner un livre
    @Transactional
    public Loan returnLoan(Long loanId) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() ->
                        new RuntimeException("Emprunt introuvable"));

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new RuntimeException("Ce livre est déjà retourné");
        }

        // Rendre le livre disponible
        bookClient.updateAvailability(loan.getBookId(), true);

        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDate.now());

        Loan savedLoan = loanRepository.save(loan);

        loanEventPublisher.publishLoanReturned(
                savedLoan.getId(),
                savedLoan.getUserId(),
                savedLoan.getBookId()
        );

        return savedLoan;    }

    // Consulter tous les emprunts
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    // Consulter un emprunt
    public Loan getLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Emprunt introuvable"));
    }

    // Consulter les emprunts d'un utilisateur
    public List<Loan> getLoansByUser(Long userId) {
        return loanRepository.findByUserId(userId);
    }
}
