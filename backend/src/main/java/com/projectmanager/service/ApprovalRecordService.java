package com.projectmanager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.projectmanager.entity.approval.ApprovalRecord;

public interface ApprovalRecordService extends IService<ApprovalRecord> {

    IPage<ApprovalRecord> getTodoList(Long userId, Integer page, Integer size);

    IPage<ApprovalRecord> getDoneList(Long userId, Integer page, Integer size);

    void approve(Long id, Integer result, String comment);
}
