package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.projectmanager.common.Result;
import com.projectmanager.entity.finance.Expense;
import com.projectmanager.entity.inspection.SafetyIssue;
import com.projectmanager.entity.personnel.Worker;
import com.projectmanager.entity.project.Project;
import com.projectmanager.entity.project.WbsTask;
import com.projectmanager.entity.sys.Notice;
import com.projectmanager.mapper.WbsTaskMapper;
import com.projectmanager.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ProjectService projectService;
    private final WorkerService workerService;
    private final BudgetService budgetService;
    private final ExpenseService expenseService;
    private final ApprovalRecordService approvalRecordService;
    private final SafetyIssueService safetyIssueService;
    private final NoticeService noticeService;
    private final WbsTaskMapper wbsTaskMapper;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> result = new HashMap<>();

        List<Project> allProjects = projectService.list();
        result.put("projectCount", allProjects.size());
        result.put("inProgressCount", allProjects.stream().filter(p -> p.getStatus() != null && p.getStatus() == 1).count());
        result.put("completedCount", allProjects.stream().filter(p -> p.getStatus() != null && p.getStatus() == 2).count());
        result.put("overdueCount", allProjects.stream()
                .filter(p -> p.getStatus() != null && p.getStatus() != 2
                        && p.getEndDate() != null && p.getEndDate().isBefore(LocalDate.now()))
                .count());

        result.put("totalWorkers", workerService.count());
        result.put("totalBudget", allProjects.stream()
                .map(p -> p.getBudgetAmount() != null ? p.getBudgetAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        List<Expense> allExpenses = expenseService.list();
        result.put("totalCost", allExpenses.stream()
                .map(e -> e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        LambdaQueryWrapper<com.projectmanager.entity.approval.ApprovalRecord> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(com.projectmanager.entity.approval.ApprovalRecord::getStatus, 0);
        result.put("pendingApprovals", approvalRecordService.count(pendingWrapper));

        LambdaQueryWrapper<SafetyIssue> issueWrapper = new LambdaQueryWrapper<>();
        issueWrapper.eq(SafetyIssue::getStatus, 0);
        result.put("openIssues", safetyIssueService.count(issueWrapper));

        result.put("totalCapacity", BigDecimal.ZERO);
        result.put("gridConnectedCount", 0L);
        result.put("delayedTaskCount", 0L);
        result.put("highRiskCount", 0L);

        return Result.ok(result);
    }

    @GetMapping("/projectTypeChart")
    public Result<List<Map<String, Object>>> projectTypeChart() {
        List<Project> projects = projectService.list();
        Map<String, Long> typeCount = projects.stream()
                .collect(Collectors.groupingBy(p -> p.getType() != null ? p.getType() : "未知", Collectors.counting()));
        List<Map<String, Object>> result = new ArrayList<>();
        typeCount.forEach((name, value) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", name);
            item.put("value", value);
            result.add(item);
        });
        return Result.ok(result);
    }

    @GetMapping("/progressChart")
    public Result<List<Map<String, Object>>> progressChart() {
        List<Project> projects = projectService.list();
        Map<String, Long> statusCount = projects.stream()
                .collect(Collectors.groupingBy(p -> {
                    Integer status = p.getStatus();
                    if (status == null) return "未知";
                    return switch (status) {
                        case 0 -> "未开始";
                        case 1 -> "进行中";
                        case 2 -> "已完成";
                        case 3 -> "已归档";
                        case 4 -> "已停用";
                        default -> "其他";
                    };
                }, Collectors.counting()));
        List<Map<String, Object>> result = new ArrayList<>();
        statusCount.forEach((name, value) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", name);
            item.put("value", value);
            result.add(item);
        });
        return Result.ok(result);
    }

    @GetMapping("/costTrend")
    public Result<List<Map<String, Object>>> costTrend() {
        int currentYear = LocalDate.now().getYear();
        List<Expense> expenses = expenseService.list();
        Map<Integer, BigDecimal> monthlyAmount = new HashMap<>();
        for (int i = 1; i <= 12; i++) {
            monthlyAmount.put(i, BigDecimal.ZERO);
        }
        for (Expense expense : expenses) {
            if (expense.getExpenseDate() != null && expense.getExpenseDate().getYear() == currentYear) {
                int month = expense.getExpenseDate().getMonthValue();
                BigDecimal amount = expense.getAmount() != null ? expense.getAmount() : BigDecimal.ZERO;
                monthlyAmount.merge(month, amount, BigDecimal::add);
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        monthlyAmount.forEach((month, amount) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("amount", amount);
            result.add(item);
        });
        result.sort((a, b) -> {
            int ma = (int) a.get("month");
            int mb = (int) b.get("month");
            return Integer.compare(ma, mb);
        });
        return Result.ok(result);
    }

    @GetMapping("/latestNotices")
    public Result<List<Notice>> latestNotices() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1);
        wrapper.orderByDesc(Notice::getPublishTime);
        wrapper.last("LIMIT 5");
        return Result.ok(noticeService.list(wrapper));
    }

    @GetMapping("/upcomingProjects")
    public Result<List<Project>> upcomingProjects() {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Project::getStartDate, LocalDate.now());
        wrapper.orderByAsc(Project::getStartDate);
        wrapper.last("LIMIT 10");
        return Result.ok(projectService.list(wrapper));
    }
}
