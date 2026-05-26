package com.projectmanager.controller;

import com.projectmanager.common.Result;
import com.projectmanager.common.captcha.CaptchaManager;
import com.projectmanager.common.captcha.CaptchaVO;
import com.projectmanager.common.captcha.LoginRateLimiter;
import com.projectmanager.dto.LoginDTO;
import com.projectmanager.dto.PasswordDTO;
import com.projectmanager.entity.sys.LoginLog;
import com.projectmanager.entity.sys.User;
import com.projectmanager.security.JwtTokenProvider;
import com.projectmanager.security.UserDetailsServiceImpl;
import com.projectmanager.security.UserDetailsServiceImpl.LoginUser;
import com.projectmanager.service.LoginLogService;
import com.projectmanager.service.MenuService;
import com.projectmanager.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final LoginLogService loginLogService;
    private final MenuService menuService;
    private final CaptchaManager captchaManager;
    private final LoginRateLimiter loginRateLimiter;

    @GetMapping("/captcha")
    public Result<CaptchaVO> captcha() {
        return Result.ok(captchaManager.generate());
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        if (loginRateLimiter.isBlocked(clientIp)) {
            return Result.fail("登录尝试次数过多，请15分钟后再试");
        }
        try {
            if (loginDTO.getCaptchaId() == null || loginDTO.getCaptchaAnswer() == null) {
                loginRateLimiter.recordAttempt(clientIp);
                return Result.fail("验证码不能为空");
            }
            try {
                if (!captchaManager.verify(loginDTO.getCaptchaId(), Integer.parseInt(loginDTO.getCaptchaAnswer()))) {
                    loginRateLimiter.recordAttempt(clientIp);
                    return Result.fail("验证码错误");
                }
            } catch (NumberFormatException e) {
                loginRateLimiter.recordAttempt(clientIp);
                return Result.fail("验证码格式错误");
            }
            LoginUser loginUser = userService.login(loginDTO.getUsername(), loginDTO.getPassword());
            if (loginUser == null) {
                loginRateLimiter.recordAttempt(clientIp);
                return Result.fail("用户名或密码错误");
            }
            User user = loginUser.getUser();
            String token = jwtTokenProvider.createToken(user.getId(), user.getUsername());
            loginRateLimiter.clear(clientIp);

            LoginLog loginLog = new LoginLog();
            loginLog.setUsername(user.getUsername());
            loginLog.setIp(clientIp);
            loginLog.setLoginTime(LocalDateTime.now());
            loginLog.setStatus(1);
            loginLog.setMessage("登录成功");
            loginLogService.save(loginLog);

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userInfo", buildUserInfo(user, loginUser));
            return Result.ok(data);
        } catch (Exception e) {
            loginRateLimiter.recordAttempt(clientIp);
            return Result.fail("用户名或密码错误");
        }
    }

    @GetMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        LoginUser loginUser = getCurrentUser();
        User user = loginUser.getUser();
        Map<String, Object> userInfo = buildUserInfo(user, loginUser);
        return Result.ok(userInfo);
    }

    @GetMapping("/routers")
    public Result<List<?>> routers() {
        LoginUser loginUser = getCurrentUser();
        return Result.ok(menuService.getUserMenus(loginUser.getUser().getId()));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody PasswordDTO passwordDTO) {
        LoginUser loginUser = getCurrentUser();
        userService.updatePassword(loginUser.getUser().getId(), passwordDTO.getOldPassword(), passwordDTO.getNewPassword());
        return Result.ok();
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody User userParam) {
        LoginUser loginUser = getCurrentUser();
        User user = userService.getById(loginUser.getUser().getId());
        if (userParam.getRealName() != null) {
            user.setRealName(userParam.getRealName());
        }
        if (userParam.getEmail() != null) {
            user.setEmail(userParam.getEmail());
        }
        if (userParam.getPhone() != null) {
            user.setPhone(userParam.getPhone());
        }
        if (userParam.getAvatar() != null) {
            user.setAvatar(userParam.getAvatar());
        }
        userService.updateById(user);
        return Result.ok();
    }

    private Map<String, Object> buildUserInfo(User user, LoginUser loginUser) {
        Map<String, Object> map = new HashMap<>();
        map.put("username", user.getUsername());
        map.put("realName", user.getRealName());
        map.put("avatar", user.getAvatar());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        List<String> roles = loginUser.getAuthorities().stream()
                .map(Object::toString)
                .collect(Collectors.toList());
        map.put("roles", roles);
        List<String> permissions = userService.getUserPerms(user.getId());
        map.put("permissions", permissions);
        return map;
    }

    private LoginUser getCurrentUser() {
        return (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.substring(0, ip.indexOf(",")).trim();
        }
        return ip;
    }
}
