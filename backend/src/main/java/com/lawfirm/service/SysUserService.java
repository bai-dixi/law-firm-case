package com.lawfirm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.BusinessException;
import com.lawfirm.entity.SysUser;
import com.lawfirm.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SysUserService {

    private final SysUserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public SysUserService(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public Page<SysUser> page(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            qw.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        qw.orderByDesc(SysUser::getId);
        return userMapper.selectPage(new Page<>(pageNum, pageSize), qw);
    }

    public SysUser add(SysUser user) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, user.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        user.setPassword(encoder.encode(user.getPassword() == null ? "123456" : user.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    public void update(SysUser user) {
        SysUser db = userMapper.selectById(user.getId());
        if (db == null) {
            throw new BusinessException("用户不存在");
        }
        // 密码字段为空则不改密码
        if (StringUtils.isBlank(user.getPassword())) {
            user.setPassword(null);
        } else {
            user.setPassword(encoder.encode(user.getPassword()));
        }
        user.setCreateTime(db.getCreateTime());
        userMapper.updateById(user);
    }

    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    /** 重置密码为 123456 */
    public void resetPassword(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(encoder.encode("123456"));
        userMapper.updateById(user);
    }

    /** 修改自己的密码 */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || !encoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(encoder.encode(newPassword));
        userMapper.updateById(user);
    }

    public SysUser getById(Long id) {
        return userMapper.selectById(id);
    }

    public SysUser findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
    }

    public boolean checkPassword(SysUser user, String rawPassword) {
        return encoder.matches(rawPassword, user.getPassword());
    }
}
