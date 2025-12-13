package com.zhijiangdiana.hachimitsu.controller;

import com.zhijiangdiana.hachimitsu.pojo.AddMeowDto;
import com.zhijiangdiana.hachimitsu.pojo.Meow;
import com.zhijiangdiana.hachimitsu.pojo.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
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
    private MongoTemplate mongoTemplate;

    @PostMapping("/add")
    public ResponseResult add(@RequestBody AddMeowDto dto) {
        Long start = System.currentTimeMillis();
        log.info("Body: {}", dto.toString());

        Meow meow = new Meow();
        BeanUtils.copyProperties(dto, meow);
        meow.setCreateTime(new Date(dto.getTimestamp()));
        mongoTemplate.save(meow);
//        log.info("Hachimitsu Detected! {}", meow);

        Long end = System.currentTimeMillis();
        log.info("Controller use time: {} ms", end - start);

        return ResponseResult.okResult();
    }
//    @PostMapping("/add")
//    public String receive(@RequestBody String raw) {
//        System.out.println("RAW BODY = " + raw);  // 查看真实接收到的 JSON
//        return "ok";
//    }
}
