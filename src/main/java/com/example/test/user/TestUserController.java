package com.example.test.user;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class TestUserController {

    private final TestUserRepository testUserRepository;

    public TestUserController(TestUserRepository testUserRepository) {
        this.testUserRepository = testUserRepository;
    }

    // 기술 검증용 사용자 ID는 1번으로 고정
    @GetMapping("/1")
    public ResponseEntity<TestUser> findTestUser() {

        TestUser user = testUserRepository.findById(1L)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "테스트 사용자 ID 1번을 찾을 수 없습니다."
                        ));

        return ResponseEntity.ok(user);
    }
}
