package com.akosnyitrai.labflow.mapper;

import com.akosnyitrai.labflow.dto.UserResponse;
import com.akosnyitrai.labflow.model.Role;
import com.akosnyitrai.labflow.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class UserMapperTest {
    private UserMapper userMapper;
    private User testUser;

    @BeforeEach
    public void setup() {
        userMapper = new UserMapper();
        testUser = new User(1L,"Akos", "Nyitrai", "akos@example.com", Role.WORKER);
    }

    @Test
    void shouldMapUserToUserResponse() {
        UserResponse userResponse = userMapper.toResponse(testUser);

        assertEquals(testUser.getId(), userResponse.id());
        assertEquals(testUser.getFirstName(), userResponse.firstName());
        assertEquals(testUser.getLastName(), userResponse.lastName());
        assertEquals(testUser.getFullName(), userResponse.fullName());
        assertEquals(testUser.getEmail(), userResponse.email());
        assertEquals(testUser.getRole(), userResponse.role());
        assertEquals(testUser.isActive(), userResponse.active());
        assertEquals(testUser.getCreatedAt(), userResponse.createdAt());
    }

    @Test
    void shouldMapFullNameCorrectly() {
        UserResponse userResponse = userMapper.toResponse(testUser);

        assertEquals("Akos Nyitrai",  userResponse.fullName());
    }

    @Test
    void shouldPreserveInactiveStatus() {
        testUser.deactivate();
        UserResponse userResponse = userMapper.toResponse(testUser);

        assertFalse(userResponse.active());
    }
}
