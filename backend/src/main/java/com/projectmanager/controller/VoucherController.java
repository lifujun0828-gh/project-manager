package com.projectmanager.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.projectmanager.common.PageResult;
import com.projectmanager.common.Result;
import com.projectmanager.common.annotation.Log;
import com.projectmanager.entity.finance.*;
import com.projectmanager.entity.material.*;
import com.projectmanager.entity.contract.ContractPayment;
import com.projectmanager.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class VoucherController {

    private final VoucherMapper voucherMapper;
    private final VoucherEntryMapper voucherEntryMapper;
    private final VoucherTemplateMapper voucherTemplateMapper;
    private final InboundMapper inboundMapper;
    private final OutboundMapper outboundMapper;
    private final ExpenseMapper expenseMapper;
    private final IncomeMapper incomeMapper;
    private final ContractPaymentMapper contractPaymentMapper;

    // === Template CRUD ===
    @GetMapping("/template/list") public Result<List<VoucherTemplate>> templates() { return Result.ok(voucherTemplateMapper.selectList(null)); }
    @GetMapping("/template/{id}") public Result<VoucherTemplate> getTemplate(@PathVariable Long id) { return Result.ok(voucherTemplateMapper.selectById(id)); }
    @PostMapping("/template") public Result<Void> saveTemplate(@RequestBody VoucherTemplate t) { voucherTemplateMapper.insert(t); return Result.ok(); }
    @PutMapping("/template") public Result<Void> updateTemplate(@RequestBody VoucherTemplate t) { voucherTemplateMapper.updateById(t); return Result.ok(); }
    @DeleteMapping("/template/{id}") public Result<Void> delTemplate(@PathVariable Long id) { voucherTemplateMapper.deleteById(id); return Result.ok(); }

    // === Voucher CRUD ===
    @GetMapping("/voucher/list")
    public Result<PageResult<Voucher>> vouchers(@RequestParam(defaultValue="1")int page,@RequestParam(defaultValue="10")int size,
            @RequestParam(required=false)String businessType,@RequestParam(required=false)String startDate,@RequestParam(required=false)String endDate) {
        LambdaQueryWrapper<Voucher> w=new LambdaQueryWrapper<>();
        if(businessType!=null&&!businessType.isEmpty()) w.eq(Voucher::getBusinessType,businessType);
        if(startDate!=null&&!startDate.isEmpty()) w.ge(Voucher::getVoucherDate,startDate);
        if(endDate!=null&&!endDate.isEmpty()) w.le(Voucher::getVoucherDate,endDate);
        w.orderByDesc(Voucher::getCreateTime);
        return Result.ok(PageResult.of(voucherMapper.selectPage(new Page<>(page,size),w)));
    }

    @GetMapping("/voucher/{id}") public Result<Voucher> getVoucher(@PathVariable Long id) {
        Voucher v=voucherMapper.selectById(id);
        if(v!=null) v.setEntries(voucherMapper.selectEntries(id));
        return Result.ok(v);
    }
    @DeleteMapping("/voucher/{id}") public Result<Void> delVoucher(@PathVariable Long id) {
        voucherMapper.deleteById(id);
        LambdaQueryWrapper<VoucherEntry> w=new LambdaQueryWrapper<>();w.eq(VoucherEntry::getVoucherId,id);
        voucherEntryMapper.delete(w);
        return Result.ok();
    }

    // === Auto-generate voucher from business document ===
    @PostMapping("/voucher/generate")
    @Transactional
    public Result<Voucher> generate(@RequestBody Map<String,String> params) {
        String businessType=params.get("businessType");
        Long businessId=Long.valueOf(params.get("businessId"));
        VoucherTemplate tpl=voucherTemplateMapper.findByBusinessType(businessType);
        if(tpl==null) return Result.fail("未找到对应凭证模板");

        String summary=""; BigDecimal amount=BigDecimal.ZERO;
        switch(businessType){
            case "inbound": Inbound in=inboundMapper.selectById(businessId); if(in==null)return Result.fail("单据不存在"); if(in.getApprovalStatus()==null||in.getApprovalStatus()!=2)return Result.fail("该入库单未审批,无法生成凭证"); summary=tpl.getSummaryTemplate().replace("{supplier}",in.getSupplier()!=null?in.getSupplier():""); amount=in.getTotalAmount()!=null?in.getTotalAmount():(in.getQuantity()!=null&&in.getUnitPrice()!=null?in.getQuantity().multiply(in.getUnitPrice()):BigDecimal.ZERO); break;
            case "outbound": Outbound out=outboundMapper.selectById(businessId); if(out==null)return Result.fail("单据不存在"); if(out.getApprovalStatus()==null||out.getApprovalStatus()!=2)return Result.fail("该出库单未审批,无法生成凭证"); summary=tpl.getSummaryTemplate().replace("{recipient}",out.getRecipientName()!=null?out.getRecipientName():""); amount=out.getTotalAmount()!=null?out.getTotalAmount():(out.getQuantity()!=null&&out.getUnitPrice()!=null?out.getQuantity().multiply(out.getUnitPrice()):BigDecimal.ZERO); break;
            case "expense": Expense exp=expenseMapper.selectById(businessId); if(exp==null)return Result.fail("单据不存在"); if(exp.getStatus()==null||exp.getStatus()!=1)return Result.fail("该支出单未审核,无法生成凭证"); summary=tpl.getSummaryTemplate().replace("{payee}",exp.getPayee()!=null?exp.getPayee():"").replace("{desc}",exp.getDescription()!=null?exp.getDescription():""); amount=exp.getAmount()!=null?exp.getAmount():BigDecimal.ZERO; break;
            case "income": Income inc=incomeMapper.selectById(businessId); if(inc==null)return Result.fail("单据不存在"); if(inc.getStatus()==null||inc.getStatus()!=1)return Result.fail("该收入单未审核,无法生成凭证"); summary=tpl.getSummaryTemplate().replace("{payer}",inc.getPayer()!=null?inc.getPayer():""); amount=inc.getAmount()!=null?inc.getAmount():BigDecimal.ZERO; break;
            case "contract_payment": ContractPayment cp=contractPaymentMapper.selectById(businessId); if(cp==null)return Result.fail("单据不存在"); if(cp.getApprovalStatus()==null||cp.getApprovalStatus()!=2)return Result.fail("该收付款单未审批,无法生成凭证"); summary=tpl.getSummaryTemplate().replace("{payee}",cp.getPayeeName()!=null?cp.getPayeeName():""); amount=cp.getAmount()!=null?cp.getAmount():BigDecimal.ZERO; break;
            default: return Result.fail("不支持的业务类型");
        }

        String no="PZ-"+LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))+"-"+System.currentTimeMillis()%10000;
        Voucher v=new Voucher(); v.setVoucherNo(no); v.setVoucherDate(LocalDate.now());
        v.setBusinessType(businessType); v.setBusinessId(businessId); v.setSummary(summary);
        v.setTotalAmount(amount); v.setStatus(0);
        voucherMapper.insert(v);

        VoucherEntry e1=new VoucherEntry(); e1.setVoucherId(v.getId()); e1.setEntryOrder(1);
        e1.setDirection("借"); e1.setSubject(tpl.getDrSubject()); e1.setAmount(amount); e1.setSummary(summary);
        voucherEntryMapper.insert(e1);
        VoucherEntry e2=new VoucherEntry(); e2.setVoucherId(v.getId()); e2.setEntryOrder(2);
        e2.setDirection("贷"); e2.setSubject(tpl.getCrSubject()); e2.setAmount(amount); e2.setSummary(summary);
        voucherEntryMapper.insert(e2);

        v.setEntries(List.of(e1,e2));
        return Result.ok(v);
    }

    @PutMapping("/voucher/audit/{id}") public Result<Void> audit(@PathVariable Long id) {
        Voucher v=voucherMapper.selectById(id); if(v==null)return Result.fail("凭证不存在");
        v.setStatus(1); v.setAuditTime(java.time.LocalDateTime.now()); voucherMapper.updateById(v);
        return Result.ok();
    }
}
