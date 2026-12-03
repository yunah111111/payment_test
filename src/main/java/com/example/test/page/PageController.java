package com.example.test.page;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // 결제 테스트 화면
    // GET - http://localhost:8080/page/point/charge
    @GetMapping("/page/point/charge")
    public String chargePointForm() {
        return "page/point/charge";
    }

    // GET - http://localhost:8080/page/user/detail
    @GetMapping("/page/user/detail")
    public String userDetail() {
        return "page/user/detail";
    }


}
