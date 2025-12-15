package com.zhijiangdiana.hachimitsu.controller;

import com.zhijiangdiana.hachimitsu.pojo.AddMeowDto;
import com.zhijiangdiana.hachimitsu.pojo.ResponseResult;
import com.zhijiangdiana.hachimitsu.service.MeowService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @Description
 * @Author 嘉然今天吃向晚
 * @Date 2025/12/5-23:10:08
 */
@Slf4j
@RestController
@RequestMapping("/meow")
public class MeowController {

    @Autowired
    private MeowService meowService;

    @PostMapping("/add")
    public ResponseResult add(@RequestBody AddMeowDto dto, HttpServletRequest request) {
//        log.info("Body: {}", dto.toString());
        meowService.saveMeowLog(dto, request.getRemoteAddr());
        return ResponseResult.okResult();
    }
//    @PostMapping("/add")
//    public String receive(@RequestBody String raw) {
//        System.out.println("RAW BODY = " + raw);  // 查看真实接收到的 JSON
//        return "ok";
//    }
}
