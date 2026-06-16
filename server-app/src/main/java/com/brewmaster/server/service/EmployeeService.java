package com.brewmaster.server.service;

import com.brewmaster.server.dao.EmployeeDAO;
import com.brewmaster.server.model.Employee;
import com.brewmaster.server.security.AesEncryptor;
import com.brewmaster.server.security.PasswordHasher;
import com.brewmaster.shared.dto.request.EmployeeDeleteRequest;
import com.brewmaster.shared.dto.request.EmployeeRequest;
import com.brewmaster.shared.dto.response.EmployeeResponse;
import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;

import java.util.List;

public class EmployeeService {
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MAX_FULL_NAME_LENGTH = 120;
    private static final int MAX_CONTACT_LENGTH = 120;
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final EmployeeDAO employeeDAO;
    private final PasswordHasher passwordHasher;
    private final AesEncryptor aesEncryptor;

    public EmployeeService(EmployeeDAO employeeDAO, PasswordHasher passwordHasher, AesEncryptor aesEncryptor) {
        this.employeeDAO = employeeDAO;
        this.passwordHasher = passwordHasher;
        this.aesEncryptor = aesEncryptor;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        validateEmployeeRequest(request, true);
        return toResponse(employeeDAO.create(
                request.getUsername().trim(),
                passwordHasher.hash(request.getPassword()),
                request.getFullName().trim(),
                aesEncryptor.encryptNullable(request.getPhone()),
                aesEncryptor.encryptNullable(request.getEmail()),
                request.getRole(),
                request.getStatus()
        ));
    }

    public EmployeeResponse update(EmployeeRequest request) {
        return update(request, -1);
    }

    public EmployeeResponse update(EmployeeRequest request, long currentUserId) {
        validateEmployeeRequest(request, false);
        validateSelfProtection(request, currentUserId);
        return employeeDAO.update(
                        request.getEmployeeId(),
                        request.getUserId(),
                        request.getUsername().trim(),
                        normalizePasswordHash(request.getPassword()),
                        request.getFullName().trim(),
                        aesEncryptor.encryptNullable(request.getPhone()),
                        aesEncryptor.encryptNullable(request.getEmail()),
                        request.getRole(),
                        request.getStatus()
                )
                .map(this::toResponse)
                .orElseThrow(() -> new ValidationException("Không tìm thấy nhân viên."));
    }

    public void delete(EmployeeDeleteRequest request) {
        delete(request, -1);
    }

    public void delete(EmployeeDeleteRequest request, long currentUserId) {
        if (request == null || request.getEmployeeId() <= 0) {
            throw new ValidationException("Mã nội bộ của nhân viên là bắt buộc.");
        }
        Employee employee = employeeDAO.findById(request.getEmployeeId())
                .orElseThrow(() -> new ValidationException("Không tìm thấy nhân viên."));
        if (employee.getUserId() == currentUserId) {
            throw new ValidationException("Không thể vô hiệu hóa tài khoản đang đăng nhập.");
        }
        if (employee.getRole() == Role.ADMIN) {
            throw new ValidationException("Không thể vô hiệu hóa tài khoản quản trị.");
        }
        if (!employeeDAO.deactivate(request.getEmployeeId())) {
            throw new ValidationException("Không tìm thấy nhân viên.");
        }
    }

    public List<EmployeeResponse> listAll() {
        return employeeDAO.listAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private String normalizePasswordHash(String password) {
        if (password == null || password.isBlank()) {
            return null;
        }
        validatePassword(password, false);
        return passwordHasher.hash(password);
    }

    private void validateEmployeeRequest(EmployeeRequest request, boolean create) {
        if (request == null) {
            throw new ValidationException("Dữ liệu nhân viên là bắt buộc.");
        }
        if (!create) {
            if (request.getEmployeeId() == null || request.getEmployeeId() <= 0) {
                throw new ValidationException("Mã nội bộ của nhân viên là bắt buộc.");
            }
            if (request.getUserId() == null || request.getUserId() <= 0) {
                throw new ValidationException("Mã nội bộ của tài khoản là bắt buộc.");
            }
        }
        if (isBlank(request.getUsername()) || request.getUsername().trim().length() > MAX_USERNAME_LENGTH) {
            throw new ValidationException("Tài khoản là bắt buộc và tối đa 50 ký tự.");
        }
        if (isBlank(request.getFullName()) || request.getFullName().trim().length() > MAX_FULL_NAME_LENGTH) {
            throw new ValidationException("Họ tên là bắt buộc và tối đa 120 ký tự.");
        }
        if (create || !isBlank(request.getPassword())) {
            validatePassword(request.getPassword(), create);
        }
        validateContact(request.getPhone(), "Số điện thoại");
        validateContact(request.getEmail(), "Email");
        if (request.getRole() == null) {
            throw new ValidationException("Vai trò là bắt buộc.");
        }
        if (request.getStatus() == null) {
            throw new ValidationException("Trạng thái là bắt buộc.");
        }
        if (request.getRole() == Role.ADMIN && request.getStatus() != UserStatus.ACTIVE) {
            throw new ValidationException("Tài khoản quản trị phải luôn hoạt động.");
        }
    }

    private static void validateSelfProtection(EmployeeRequest request, long currentUserId) {
        if (currentUserId <= 0 || request.getUserId() == null || request.getUserId() != currentUserId) {
            return;
        }
        if (request.getRole() != Role.ADMIN || request.getStatus() != UserStatus.ACTIVE) {
            throw new ValidationException("Không thể tự đổi vai trò hoặc trạng thái làm mất quyền đăng nhập/quản trị.");
        }
    }

    private static void validatePassword(String password, boolean create) {
        if (isBlank(password)) {
            if (create) {
                throw new ValidationException("Mật khẩu là bắt buộc.");
            }
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
    }

    private static void validateContact(String value, String label) {
        if (value != null && value.trim().length() > MAX_CONTACT_LENGTH) {
            throw new ValidationException(label + " tối đa 120 ký tự.");
        }
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getEmployeeId(),
                employee.getEmployeeCode(),
                employee.getUserId(),
                employee.getUsername(),
                employee.getFullName(),
                aesEncryptor.decryptNullable(employee.getPhoneEncrypted()),
                aesEncryptor.decryptNullable(employee.getEmailEncrypted()),
                employee.getRole(),
                employee.getStatus()
        );
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
