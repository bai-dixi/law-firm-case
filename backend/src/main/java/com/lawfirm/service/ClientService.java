package com.lawfirm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.BusinessException;
import com.lawfirm.entity.Client;
import com.lawfirm.mapper.ClientMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClientService {

    private final ClientMapper clientMapper;

    public ClientService(ClientMapper clientMapper) {
        this.clientMapper = clientMapper;
    }

    public Page<Client> page(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<Client> qw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            qw.and(w -> w.like(Client::getName, keyword)
                    .or().like(Client::getPhone, keyword)
                    .or().like(Client::getIdCard, keyword));
        }
        qw.orderByDesc(Client::getId);
        return clientMapper.selectPage(new Page<>(pageNum, pageSize), qw);
    }

    public List<Client> listAll() {
        return clientMapper.selectList(new LambdaQueryWrapper<Client>()
                .orderByDesc(Client::getId));
    }

    public Client add(Client client) {
        client.setCreateTime(LocalDateTime.now());
        clientMapper.insert(client);
        return client;
    }

    public void update(Client client) {
        if (clientMapper.selectById(client.getId()) == null) {
            throw new BusinessException("客户不存在");
        }
        clientMapper.updateById(client);
    }

    public void delete(Long id) {
        clientMapper.deleteById(id);
    }
}
