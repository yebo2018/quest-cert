package com.questcert.modules.mini.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.exam.dto.SaveAnswerDTO;
import com.questcert.modules.exam.service.ExamRecordService;
import com.questcert.modules.exam.service.ExamService;
import com.questcert.modules.exam.service.StudentExamService;
import com.questcert.modules.exam.vo.ExamRecordVO;
import com.questcert.modules.exam.vo.ExamTakeVO;
import com.questcert.modules.exam.vo.ExamVO;
import com.questcert.modules.mini.dto.MiniBindDTO;
import com.questcert.modules.mini.dto.MiniLoginDTO;
import com.questcert.modules.mini.service.MiniAppService;
import com.questcert.modules.payment.config.PayChannel;
import com.questcert.modules.payment.controller.PaymentController;
import com.questcert.modules.payment.entity.PayOrder;
import com.questcert.modules.payment.entity.UserWallet;
import com.questcert.modules.payment.mapper.PayOrderMapper;
import com.questcert.modules.payment.service.UnifiedPayService;
import com.questcert.modules.payment.service.WalletService;
import com.questcert.modules.system.dto.ChangePasswordDTO;
import com.questcert.modules.system.service.AuthService;
import com.questcert.modules.system.vo.LoginVO;
import com.questcert.modules.system.vo.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mini")
@RequiredArgsConstructor
public class MiniAppController {

    private final MiniAppService miniAppService;
    private final AuthService authService;
    private final ExamService examService;
    private final ExamRecordService examRecordService;
    private final StudentExamService studentExamService;
    private final WalletService walletService;
    private final UnifiedPayService unifiedPayService;
    private final PayOrderMapper orderMapper;

    // ===== 登录注册（无需认证） =====

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody MiniLoginDTO dto) {
        return Result.success(miniAppService.miniLogin(dto));
    }

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody MiniBindDTO dto) {
        return Result.success(miniAppService.miniRegisterAndBind(dto));
    }

    // ===== 个人信息 =====

    @GetMapping("/user/info")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<UserInfoVO> getUserInfo() {
        return Result.success(authService.getCurrentUser());
    }

    @PutMapping("/user/password")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        authService.changePassword(dto);
        return Result.success();
    }

    // ===== 考试 =====

    @GetMapping("/exams/available")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<List<ExamVO>> availableExams() {
        return Result.success(examService.getAvailableExams());
    }

    @PostMapping("/exams/{examId}/start")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<ExamTakeVO> startExam(@PathVariable Long examId) {
        return Result.success(examRecordService.startExam(examId));
    }

    @GetMapping("/records/{recordId}/take")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<ExamTakeVO> getTakeData(@PathVariable Long recordId) {
        return Result.success(examRecordService.getTakeData(recordId));
    }

    @PostMapping("/records/{recordId}/answers")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<Void> saveAnswer(@PathVariable Long recordId, @RequestBody SaveAnswerDTO dto) {
        examRecordService.saveAnswer(recordId, dto);
        return Result.success();
    }

    @PostMapping("/records/{recordId}/submit")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<Void> submitExam(@PathVariable Long recordId) {
        examRecordService.submitExam(recordId);
        return Result.success();
    }

    @PostMapping("/records/{recordId}/switch")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<Map<String, Object>> recordSwitch(@PathVariable Long recordId) {
        return Result.success(examRecordService.recordScreenSwitch(recordId));
    }

    @GetMapping("/records/{recordId}/result")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<ExamRecordVO> getResult(@PathVariable Long recordId) {
        return Result.success(examRecordService.getResult(recordId));
    }

    // ===== 个人中心 =====

    @GetMapping("/my/records")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<List<StudentExamService.MyRecordItem>> myRecords() {
        return Result.success(studentExamService.getMyRecords());
    }

    @GetMapping("/my/wrong-questions")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<List<StudentExamService.WrongQuestionItem>> wrongQuestions() {
        return Result.success(studentExamService.getWrongQuestions());
    }

    // ===== 钱包与支付 =====

    @GetMapping("/my/wallet")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<PaymentController.WalletVO> wallet() {
        UserWallet w = walletService.getOrCreateWallet(SecurityUtils.getCurrentUserId());
        PaymentController.WalletVO vo = new PaymentController.WalletVO();
        vo.setBalance(w.getBalance());
        return Result.success(vo);
    }

    @PostMapping("/my/recharge")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<UnifiedPayService.PayResultVO> recharge(@RequestBody Map<String, Object> body) {
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String channel = body.getOrDefault("channel", "BALANCE").toString();
        return Result.success(unifiedPayService.createRechargeOrder(PayChannel.valueOf(channel), amount));
    }

    @PostMapping("/my/purchase")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<UnifiedPayService.PayResultVO> purchase(@RequestBody Map<String, Object> body) {
        Long examId = Long.parseLong(body.get("examId").toString());
        String channel = body.getOrDefault("channel", "BALANCE").toString();
        return Result.success(unifiedPayService.createPurchaseOrder(examId, PayChannel.valueOf(channel)));
    }

    @GetMapping("/my/orders")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<Page<PayOrder>> myOrders(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        Page<PayOrder> p = new Page<>(page, size);
        return Result.success(orderMapper.selectPage(p, new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getUserId, SecurityUtils.getCurrentUserId())
                .orderByDesc(PayOrder::getCreateTime)));
    }

    @PostMapping("/my/orders/{orderId}/refund")
    @RequireRole({"STUDENT", "TEACHER", "SUPER_ADMIN"})
    public Result<Void> applyRefund(@PathVariable Long orderId, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        walletService.applyRefund(SecurityUtils.getCurrentUserId(), orderId, reason);
        return Result.success();
    }
}
