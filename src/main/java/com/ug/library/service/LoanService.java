package com.ug.library.service;

import com.ug.library.dto.LoanRequest;
import com.ug.library.dto.LoanResponse;
import com.ug.library.entity.LoanStatus;
import java.util.List;

public interface LoanService {
    LoanResponse createLoan(LoanRequest request);
    LoanResponse returnBook(Long loanId);
    List<LoanResponse> getAllLoans();
    List<LoanResponse> getLoansByUser(Long userId);
    List<LoanResponse> getActiveLoansByUser(Long userId);
    List<LoanResponse> getLoansByStatus(LoanStatus status);
}
