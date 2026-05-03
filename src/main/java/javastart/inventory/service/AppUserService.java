package javastart.inventory.service;

import javastart.inventory.domain.AppUser;
import javastart.inventory.domain.Role;
import javastart.inventory.dto.PasswordChangeRequest;
import javastart.inventory.dto.UserRegisterRequest;
import javastart.inventory.dto.UserUpdateRequest;
import javastart.inventory.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<AppUser> findAll() {
        return appUserRepository.findAll();
    }

    @Transactional(readOnly = true)
    public AppUser findById(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }

    public void register(UserRegisterRequest request) {
        validateRegisterRequest(request);

        if (appUserRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        AppUser user = new AppUser();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDisplayName(request.getDisplayName().trim());
        user.setRole(Role.USER);
        user.setActive(true);

        appUserRepository.save(user);
    }

    public void createByAdmin(UserRegisterRequest request, Role role) {
        validateRegisterRequest(request);

        if (appUserRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        AppUser user = new AppUser();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDisplayName(request.getDisplayName().trim());
        user.setRole(role == null ? Role.USER : role);
        user.setActive(true);

        appUserRepository.save(user);
    }

    public void update(Long id, UserUpdateRequest request) {
        AppUser user = findById(id);

        if (request.getDisplayName() == null || request.getDisplayName().trim().isBlank()) {
            throw new IllegalArgumentException("사용자 이름을 입력하세요.");
        }

        if (request.getRole() == null) {
            throw new IllegalArgumentException("권한을 선택하세요.");
        }

        user.setDisplayName(request.getDisplayName().trim());
        user.setRole(request.getRole());
        user.setActive(request.isActive());
    }

    public void changePassword(String username, PasswordChangeRequest request) {
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        if (request.getCurrentPassword() == null || request.getCurrentPassword().isBlank()) {
            throw new IllegalArgumentException("현재 비밀번호를 입력하세요.");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 올바르지 않습니다.");
        }

        if (request.getNewPassword() == null || request.getNewPassword().isBlank()) {
            throw new IllegalArgumentException("새 비밀번호를 입력하세요.");
        }

        if (request.getNewPassword().length() < 4) {
            throw new IllegalArgumentException("새 비밀번호는 4자 이상 입력하세요.");
        }

        if (!request.getNewPassword().equals(request.getNewPasswordConfirm())) {
            throw new IllegalArgumentException("새 비밀번호 확인이 일치하지 않습니다.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
    }

    private void validateRegisterRequest(UserRegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isBlank()) {
            throw new IllegalArgumentException("아이디를 입력하세요.");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("비밀번호를 입력하세요.");
        }

        if (request.getPassword().length() < 4) {
            throw new IllegalArgumentException("비밀번호는 4자 이상 입력하세요.");
        }

        if (!request.getPassword().equals(request.getPasswordConfirm())) {
            throw new IllegalArgumentException("비밀번호 확인이 일치하지 않습니다.");
        }

        if (request.getDisplayName() == null || request.getDisplayName().trim().isBlank()) {
            throw new IllegalArgumentException("사용자 이름을 입력하세요.");
        }
    }
}