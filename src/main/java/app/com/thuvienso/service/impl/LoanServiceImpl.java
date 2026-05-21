package app.com.thuvienso.service.impl;

import app.com.thuvienso.dto.request.LoanRequest;
import app.com.thuvienso.dto.response.LoanResponse;
import app.com.thuvienso.entity.Book;
import app.com.thuvienso.entity.Loan;
import app.com.thuvienso.entity.LoanStatus;
import app.com.thuvienso.entity.User;
import app.com.thuvienso.exception.BadRequestException;
import app.com.thuvienso.exception.ResourceNotFoundException;
import app.com.thuvienso.mapper.LoanMapper;
import app.com.thuvienso.repository.BookRepository;
import app.com.thuvienso.repository.LoanRepository;
import app.com.thuvienso.repository.UserRepository;
import app.com.thuvienso.service.LoanService;
import app.com.thuvienso.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class LoanServiceImpl implements LoanService {
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final LoanMapper loanMapper;
    private final NotificationService notificationService;

    @Override
    public LoanResponse borrowBook(Long bookId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản: " + username));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách"));

        if (book.getQuantity() == null || book.getQuantity() <= 0) {
            throw new BadRequestException("Sách đã hết, chưa thể gửi yêu cầu mượn");
        }

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setBorrowDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        loan.setStatus(LoanStatus.PENDING);
        loan.setNote("Độc giả gửi yêu cầu mượn sách");

        Loan savedLoan = loanRepository.save(loan);
        notificationService.notifyUser(username, "Đã gửi yêu cầu mượn",
                "Yêu cầu mượn \"" + book.getTitle() + "\" đang chờ quản trị viên xác nhận.");
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    public LoanResponse createLoan(LoanRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy độc giả"));
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách"));

        if (book.getQuantity() == null || book.getQuantity() <= 0) {
            throw new BadRequestException("Sách đã hết, chưa thể tạo phiếu mượn");
        }

        book.setQuantity(book.getQuantity() - 1);
        bookRepository.save(book);

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setBorrowDate(LocalDate.now());
        loan.setDueDate(request.getDueDate());
        loan.setStatus(LoanStatus.BORROWED);
        loan.setNote(request.getNote());

        Loan savedLoan = loanRepository.save(loan);
        notificationService.notifyUser(user.getUsername(), "Phiếu mượn đã được tạo",
                "Thư viện đã tạo phiếu mượn cho sách \"" + book.getTitle() + "\".");
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    public LoanResponse approveLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn"));

        if (!LoanStatus.PENDING.equals(loan.getStatus())) {
            throw new BadRequestException("Chỉ có thể duyệt phiếu đang chờ xác nhận");
        }

        Book book = loan.getBook();
        if (book.getQuantity() == null || book.getQuantity() <= 0) {
            throw new BadRequestException("Sách đã hết, chưa thể duyệt yêu cầu");
        }

        book.setQuantity(book.getQuantity() - 1);
        bookRepository.save(book);

        loan.setBorrowDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        loan.setStatus(LoanStatus.BORROWED);
        loan.setNote("Admin đã xác nhận cho mượn");
        Loan savedLoan = loanRepository.save(loan);
        notificationService.notifyUser(loan.getUser().getUsername(), "Yêu cầu mượn đã được duyệt",
                "Bạn có thể nhận sách \"" + book.getTitle() + "\" tại thư viện.");
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    public LoanResponse rejectLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn"));

        if (!LoanStatus.PENDING.equals(loan.getStatus())) {
            throw new BadRequestException("Chỉ có thể từ chối phiếu đang chờ xác nhận");
        }

        loan.setStatus(LoanStatus.REJECTED);
        loan.setNote("Admin đã từ chối yêu cầu mượn");
        Loan savedLoan = loanRepository.save(loan);
        notificationService.notifyUser(loan.getUser().getUsername(), "Yêu cầu mượn chưa được duyệt",
                "Yêu cầu mượn \"" + loan.getBook().getTitle() + "\" đã bị từ chối.");
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    public LoanResponse returnLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn"));

        if (!LoanStatus.BORROWED.equals(loan.getStatus()) && !LoanStatus.OVERDUE.equals(loan.getStatus())) {
            throw new BadRequestException("Chỉ có thể ghi nhận trả sách với phiếu đang mượn hoặc quá hạn");
        }

        Book book = loan.getBook();
        book.setQuantity(book.getQuantity() + 1);
        bookRepository.save(book);

        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDate.now());
        Loan savedLoan = loanRepository.save(loan);
        notificationService.notifyUser(loan.getUser().getUsername(), "Đã ghi nhận trả sách",
                "Thư viện đã ghi nhận bạn trả \"" + loan.getBook().getTitle() + "\".");
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanResponse> getMyLoans(String username, Pageable pageable) {
        return loanRepository.findByUserUsernameOrderByCreatedAtDesc(username, pageable)
                .map(loanMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanResponse> searchLoans(String keyword, LoanStatus status, Pageable pageable) {
        return loanRepository.searchLoans(keyword, status, pageable)
                .map(loanMapper::toResponse);
    }

    @Override
    public void refreshOverdueLoans() {
        LocalDate today = LocalDate.now();
        loanRepository.findByStatus(LoanStatus.BORROWED).stream()
                .filter(loan -> loan.getDueDate().isBefore(today))
                .forEach(loan -> loan.setStatus(LoanStatus.OVERDUE));
    }
}
