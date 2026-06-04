package com.questcert.modules.finance.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.modules.finance.service.FinanceService;
import com.questcert.modules.payment.entity.PayOrder;
import com.questcert.modules.payment.entity.PayTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    @GetMapping("/overview")
    @RequireRole({"SUPER_ADMIN", "FINANCE"})
    public Result<FinanceService.FinanceOverviewVO> overview() {
        return Result.success(financeService.getOverview());
    }

    @GetMapping("/orders")
    @RequireRole({"SUPER_ADMIN", "FINANCE"})
    public Result<Page<PayOrder>> allOrders(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer orderType, @RequestParam(required = false) Integer status) {
        return Result.success(financeService.pageAllOrders(page, size, orderType, status));
    }

    @GetMapping("/transactions")
    @RequireRole({"SUPER_ADMIN", "FINANCE"})
    public Result<Page<PayTransaction>> transactions(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer type) {
        return Result.success(financeService.pageTransactions(page, size, type));
    }
}
