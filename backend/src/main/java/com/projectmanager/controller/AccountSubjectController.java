package com.projectmanager.controller;

import com.projectmanager.common.Result;
import com.projectmanager.entity.finance.AccountSubject;
import com.projectmanager.mapper.AccountSubjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/finance/subject")
@RequiredArgsConstructor
public class AccountSubjectController {

    private final AccountSubjectMapper accountSubjectMapper;

    @GetMapping("/list") public Result<List<AccountSubject>> list() { return Result.ok(accountSubjectMapper.selectList(null)); }
    @GetMapping("/tree") public Result<List<AccountSubject>> tree() {
        List<AccountSubject> all = accountSubjectMapper.selectList(null);
        return Result.ok(buildTree(all, 0L));
    }
    @GetMapping("/leafs") public Result<List<AccountSubject>> leafs() { return Result.ok(accountSubjectMapper.selectLeafSubjects()); }
    @GetMapping("/{id}") public Result<AccountSubject> get(@PathVariable Long id) { return Result.ok(accountSubjectMapper.selectById(id)); }
    @PostMapping public Result<Void> save(@RequestBody AccountSubject s) { accountSubjectMapper.insert(s); return Result.ok(); }
    @PutMapping public Result<Void> update(@RequestBody AccountSubject s) { accountSubjectMapper.updateById(s); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { accountSubjectMapper.deleteById(id); return Result.ok(); }

    private List<AccountSubject> buildTree(List<AccountSubject> list, Long parentId) {
        return list.stream().filter(s -> s.getParentId() != null && s.getParentId().equals(parentId)).map(s -> {
            s.setChildren(buildTree(list, s.getId()));
            return s;
        }).collect(Collectors.toList());
    }
}
