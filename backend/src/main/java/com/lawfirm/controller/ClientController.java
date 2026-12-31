package com.lawfirm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.Result;
import com.lawfirm.entity.Client;
import com.lawfirm.service.ClientService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户管理
 */
@RestController
@RequestMapping("/api/client")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/page")
    public Result<Page<Client>> page(@RequestParam(defaultValue = "1") int pageNum,
                                     @RequestParam(defaultValue = "10") int pageSize,
                                     @RequestParam(required = false) String keyword) {
        return Result.ok(clientService.page(pageNum, pageSize, keyword));
    }

    @GetMapping("/list")
    public Result<List<Client>> list() {
        return Result.ok(clientService.listAll());
    }

    @PostMapping
    public Result<Client> add(@RequestBody Client client) {
        return Result.ok(clientService.add(client));
    }

    @PutMapping
    public Result<Void> update(@RequestBody Client client) {
        clientService.update(client);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        clientService.delete(id);
        return Result.ok();
    }
}
