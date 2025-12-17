package com.zhijiangdiana.hachimitsu.service.impl;

import com.alibaba.fastjson.JSON;
import com.zhijiangdiana.hachimitsu.pojo.*;
import com.zhijiangdiana.hachimitsu.service.AddressService;
import com.zhijiangdiana.hachimitsu.service.CacheService;
import com.zhijiangdiana.hachimitsu.service.MeowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @Description
 * @Author 嘉然今天吃向晚
 * @Date 2025/12/15-01:17:46
 */
@Slf4j
@Service
public class MeowServiceImpl implements MeowService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private AddressService addressService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final long IP_CACHE_EXPIRE = 3600;

    @Async
    @Override
    public void saveMeowLog(AddMeowDto dto, String ip) {
        // 仅测试使用
        if (ip.startsWith("127") || ip.startsWith("192")) {
            ip = "121.40.25.50";
        }
        log.info("input ip: {}", ip);

        Meow meow = new Meow();
        BeanUtils.copyProperties(dto, meow);
        meow.setCreateTime(new Date(dto.getTimestamp()));

        // 查询缓存中是否有该ip地址对应的address
        String ipJson = cacheService.get(ip);
        AddressDto address = null;
        if (ipJson == null) {
            try {
                address = addressService.getAddressByIP(ip);
                cacheService.setEx(ip, JSON.toJSONString(address), IP_CACHE_EXPIRE, TimeUnit.SECONDS);
                log.info("load ip: {} into redis", ip);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            address = JSON.parseObject(ipJson, AddressDto.class);
        }

        if (address != null) {
            meow.setLongitude(address.getLongitude());
            meow.setLatitude(address.getLatitude());
            meow.setAddress(address.getAddress());
        }

        mongoTemplate.save(meow);

        // 向前端发送检测到猫叫
        messagingTemplate.convertAndSend("/topic/logs", meow);
    }
}
