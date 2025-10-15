package com.example.musicweb.service.transactions;

import com.example.musicweb.dto.request.TransactionReportRequest;
import com.example.musicweb.dto.request.TransactionRequest;
import com.example.musicweb.dto.response.PageResponse;
import com.example.musicweb.dto.response.TransactionResponse;
import com.example.musicweb.entity.SubscriptionPlan;
import com.example.musicweb.entity.Transaction;
import com.example.musicweb.entity.User;
import com.example.musicweb.enums.TransactionStatus;
import com.example.musicweb.exception.AppException;
import com.example.musicweb.exception.ErrorCode;
import com.example.musicweb.repository.TransactionRepository;
import com.example.musicweb.service.AuthService;
import com.example.musicweb.service.SubscriptionPlanService;
import com.example.musicweb.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.example.musicweb.common.constants.RedisKeyConstants.getTransQRCodeKey;
import static com.example.musicweb.common.utils.HashUtils.isNullOrEmpty;
import static com.example.musicweb.common.utils.Helpers.ensureValidPage;
import static com.example.musicweb.common.utils.Helpers.validateTimestamp;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final BankQrGenerator bankQrGenerator;
    private final AuthService authService;
    private final SubscriptionPlanService subscriptionPlanService;
    private final RedisTemplate<String, Object> redisTemplate;

    private String generateQrCode(Transaction transaction) {
        String qRContent = new BankQrGenerator()
                .setBeneficiaryOrganization()
                .setTransactionAmount(transaction.getTotalAmount().toString())
                .setAdditionalDataFieldTemplate(transaction.getTransKey())
                .build();
        System.out.println("QR Content: " + qRContent);
        try {
            return bankQrGenerator.generateQrBase64(qRContent, 250);
        } catch (Exception e) {
            throw new AppException(ErrorCode.CUSTOM_ERROR, "Xảy ra lỗi trong quá trình tạo mã QRCode. Vui lòng thử lại sau!");
        }
    }

    @Transactional
    public TransactionResponse createTransaction(HttpServletRequest request, TransactionRequest dto) {
        User user = authService.getCurrentUser(request, true);
        SubscriptionPlan plan = subscriptionPlanService.findById(dto.getSubscriptionPlanId());

        int quantity = (dto.getQuantity() > 0) ? dto.getQuantity() : 1;

        BigDecimal amount = plan.getPrice();
        BigDecimal totalAmount = amount.multiply(BigDecimal.valueOf(quantity));

        Transaction transaction = transactionRepository.save(
                Transaction.builder()
                        .userId(user.getId())
                        .userName(dto.getName())
                        .phone(dto.getPhone())
                        .email(dto.getEmail())
                        .subscriptionPlanId(plan.getId())
                        .subscriptionPlanName(plan.getName())
                        .amount(amount)
                        .quantity(quantity)
                        .totalAmount(totalAmount)
                        .status(TransactionStatus.INIT)
                        .createdAt(System.currentTimeMillis())
                        .updatedAt(0L)
                        .build()
        );

        String qRCode = generateQrCode(transaction);

        try {
            redisTemplate.opsForValue().set(getTransQRCodeKey(transaction.getTransKey()), qRCode, 24, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("SET_TRANS_QRCODE_TO_REDIS_ERROR => {}", transaction.getTransKey(), e);
        }

        return new TransactionResponse(transaction,qRCode);
    }

    public TransactionResponse getTransactionInfo(String transKey) {
        if (isNullOrEmpty(transKey)) {
            throw new AppException(ErrorCode.CUSTOM_ERROR, "Mã giao dịch không hợp lệ!");
        }

        Transaction transaction = transactionRepository.findByTransKey(transKey)
                .orElseThrow(() -> new AppException(ErrorCode.DATA_NOTFOUND, "Giao dịch không tồn tại"));

//        if(transaction.getStatus() == TransactionStatus.INIT && (System.currentTimeMillis() - transaction.getCreatedAt()) >= 30 *1000){
//            transaction.setStatus(TransactionStatus.FINISH);
//            transaction.setUpdatedAt(System.currentTimeMillis());
//            transactionRepository.save(transaction);
//        }

        if (transaction.getStatus() != TransactionStatus.INIT) {
            return new TransactionResponse(transaction);
        }
        String redisKey = getTransQRCodeKey(transKey);

        String qRCode = (String) redisTemplate.opsForValue().get(redisKey);
        if (qRCode == null) {
            qRCode = generateQrCode(transaction);
            try {
                redisTemplate.opsForValue().set(redisKey, qRCode, 24, TimeUnit.HOURS);
            } catch (Exception e) {
                log.warn("SET_TRANS_QRCODE_TO_REDIS_ERROR {}", transKey, e);
            }
        }

        return new TransactionResponse(transaction, qRCode);
    }


    public List<TransactionResponse> reportTransactionsHistory(HttpServletRequest request) {
        User user = authService.getCurrentUser(request, true);
        List<Transaction> transactionList = transactionRepository.getAllTransFinishOfUser(user.getId());
        return transactionList.stream().map(TransactionResponse::new).collect(Collectors.toList());
    }

    public PageResponse<TransactionResponse> reportTransactions(TransactionReportRequest request, int page, int size) {
        validateDateRange(request);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Transaction> transactions = transactionRepository.searchTransactions(
                request.getKeyword(),
                request.getStatus(),
                request.getStartDate(),
                request.getEndDate(),
                pageable
        );

        ensureValidPage(transactions, pageable);

        return PageResponse.from(transactions.map(TransactionResponse::new));
    }


    private void validateDateRange(TransactionReportRequest request) {
        Long s = validateTimestamp(request.getStartDate(), "Thời gian bắt đầu");
        Long e = validateTimestamp(request.getEndDate(), "Thời gian kết thúc");

        if (s != -1 && e != -1 && s > e) {
            long tmp = s;
            s = e;
            e = tmp;
        }

        request.setStartDate(s);
        request.setEndDate(e);
    }


}


