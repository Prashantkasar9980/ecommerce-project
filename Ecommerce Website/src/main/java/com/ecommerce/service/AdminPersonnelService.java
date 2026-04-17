package com.ecommerce.service;

import com.ecommerce.entity.User;
import com.ecommerce.enums.RoleType;
import com.ecommerce.enums.UserStatus;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminPersonnelService {

    private final UserRepository userRepository;

    // ✅ Get paginated staff list
    public List<User> getStaffList(int page, int size) {
        return userRepository.findByRoleType(RoleType.STAFF)
                .stream()
                .skip(page * size)
                .limit(size)
                .toList();
    }

    // ✅ Activate staff
    public User activateStaff(Long staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found"));
        staff.setUserStatus(UserStatus.ACTIVE);
        return userRepository.save(staff);
    }

    // ✅ Deactivate staff
    public User deactivateStaff(Long staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found"));
        staff.setUserStatus(UserStatus.INACTIVE);
        return userRepository.save(staff);
    }

    // ✅ Delete staff
    public void deleteStaff(Long staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found"));
        userRepository.delete(staff);
    }
}