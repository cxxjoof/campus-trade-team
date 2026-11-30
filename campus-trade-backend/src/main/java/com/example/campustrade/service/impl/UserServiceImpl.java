package com.example.campustrade.service.impl;

import com.example.campustrade.common.PasswordUtil;
import com.example.campustrade.common.ResultCode;
import com.example.campustrade.common.TokenUtil;
import com.example.campustrade.dto.PasswordUpdateDTO;
import com.example.campustrade.dto.UserLoginDTO;
import com.example.campustrade.dto.UserRegisterDTO;
import com.example.campustrade.dto.UserUpdateDTO;
import com.example.campustrade.entity.AdminLog;
import com.example.campustrade.entity.User;
import com.example.campustrade.exception.BusinessException;
import com.example.campustrade.mapper.AdminLogMapper;
import com.example.campustrade.mapper.UserMapper;
import com.example.campustrade.service.UserService;
import com.example.campustrade.vo.LoginVO;
import com.example.campustrade.vo.UserVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final AdminLogMapper adminLogMapper;

    public UserServiceImpl(UserMapper userMapper, AdminLogMapper adminLogMapper) {
        this.userMapper = userMapper;
        this.adminLogMapper = adminLogMapper;
    }

    @Override
    public void register(UserRegisterDTO dto) {
        validateRegister(dto);
        if (userMapper.selectByUsername(dto.getUsername()) != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }
        checkUniqueField(dto.getStudentNo(), userMapper.selectByStudentNo(dto.getStudentNo()));
        checkUniqueField(dto.getPhone(), userMapper.selectByPhone(dto.getPhone()));
        checkUniqueField(dto.getEmail(), userMapper.selectByEmail(dto.getEmail()));

        User user = new User();
        user.setUsername(dto.getUsername().trim());
        user.setPassword(PasswordUtil.hash(dto.getPassword()));
        user.setStudentNo(emptyToNull(dto.getStudentNo()));
        user.setPhone(emptyToNull(dto.getPhone()));
        user.setEmail(emptyToNull(dto.getEmail()));
        user.setAvatar(emptyToNull(dto.getAvatar()));
        user.setRole("user");
        user.setStatus("normal");
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(UserLoginDTO dto) {
        if (!StringUtils.hasText(dto.getUsername()) || !StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        User user = userMapper.selectByUsername(dto.getUsername().trim());
        if (user == null) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        if ("disabled".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        if (!PasswordUtil.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        String token = TokenUtil.createToken(user.getId(), user.getRole());
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRole(user.getRole());
        vo.setStudentNo(user.getStudentNo());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        return vo;
    }

    @Override
    public UserVO getProfile(Integer userId) {
        User user = requireUser(userId);
        return UserVO.from(user);
    }

    @Override
    public void updateProfile(Integer userId, UserUpdateDTO dto) {
        User user = requireUser(userId);
        if (StringUtils.hasText(dto.getStudentNo()) && !dto.getStudentNo().equals(user.getStudentNo())) {
            User existing = userMapper.selectByStudentNo(dto.getStudentNo());
            if (existing != null && !existing.getId().equals(userId)) {
                throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
            }
            user.setStudentNo(dto.getStudentNo().trim());
        }
        if (StringUtils.hasText(dto.getPhone()) && !dto.getPhone().equals(user.getPhone())) {
            User existing = userMapper.selectByPhone(dto.getPhone());
            if (existing != null && !existing.getId().equals(userId)) {
                throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
            }
            user.setPhone(dto.getPhone().trim());
        }
        if (StringUtils.hasText(dto.getEmail()) && !dto.getEmail().equals(user.getEmail())) {
            User existing = userMapper.selectByEmail(dto.getEmail());
            if (existing != null && !existing.getId().equals(userId)) {
                throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
            }
            user.setEmail(dto.getEmail().trim());
        }
        if (dto.getAvatar() != null) {
            user.setAvatar(emptyToNull(dto.getAvatar()));
        }
        userMapper.updateProfile(user);
    }

    @Override
    public void updatePassword(Integer userId, PasswordUpdateDTO dto) {
        if (!StringUtils.hasText(dto.getOldPassword()) || !StringUtils.hasText(dto.getNewPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        if (dto.getNewPassword().length() < 6) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        User user = requireUser(userId);
        if (!PasswordUtil.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        userMapper.updatePassword(userId, PasswordUtil.hash(dto.getNewPassword()));
    }

    @Override
    public void logout(String token) {
        TokenUtil.removeToken(token);
    }

    @Override
    public List<UserVO> listUsers(String keyword, String status) {
        List<User> users = userMapper.selectList(keyword, status);
        List<UserVO> list = new ArrayList<>();
        for (User user : users) {
            list.add(UserVO.from(user));
        }
        return list;
    }

    @Override
    public UserVO getUserById(Integer id) {
        return UserVO.from(requireUser(id));
    }

    @Override
    public void disableUser(Integer id) {
        User user = requireUser(id);
        userMapper.updateStatus(id, "disabled");
        writeAdminLog("disable", "user", id, "禁用用户：" + user.getUsername());
    }

    @Override
    public void enableUser(Integer id) {
        User user = requireUser(id);
        userMapper.updateStatus(id, "normal");
        writeAdminLog("enable", "user", id, "恢复用户：" + user.getUsername());
    }

    private User requireUser(Integer id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    private void validateRegister(UserRegisterDTO dto) {
        if (!StringUtils.hasText(dto.getUsername()) || !StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        if (dto.getPassword().length() < 6) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
    }

    private void checkUniqueField(String value, User existing) {
        if (StringUtils.hasText(value) && existing != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }
    }

    private String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private void writeAdminLog(String actionType, String targetType, Integer targetId, String content) {
        AdminLog adminLog = new AdminLog();
        adminLog.setAdminId(com.example.campustrade.common.UserContext.getUserId());
        adminLog.setActionType(actionType);
        adminLog.setTargetType(targetType);
        adminLog.setTargetId(targetId);
        adminLog.setContent(content);
        adminLogMapper.insert(adminLog);
    }
}
