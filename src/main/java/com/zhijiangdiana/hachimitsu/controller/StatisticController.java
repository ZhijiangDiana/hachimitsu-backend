package com.zhijiangdiana.hachimitsu.controller;

import com.zhijiangdiana.hachimitsu.pojo.LineChartVO;
import com.zhijiangdiana.hachimitsu.pojo.Meow;
import com.zhijiangdiana.hachimitsu.pojo.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @Description
 * @Author 嘉然今天吃向晚
 * @Date 2025/12/15-21:44:27
 */
@RestController
@RequestMapping("/api")
public class StatisticController {

    @Autowired
    private MongoTemplate mongoTemplate;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

    private final Integer DEFAULT_WINDOW_LENGTH = 8;

    private final Integer MAX_WINDOW_LENGTH = 24;

    private final ZoneId zoneId = ZoneId.of("Asia/Shanghai");

    @GetMapping("/charts/line")
    public ResponseResult getLineChart(Integer windowLength) {
        // 参数校验
        if (windowLength == null || windowLength > MAX_WINDOW_LENGTH) {
            windowLength = DEFAULT_WINDOW_LENGTH;
        }

        // 初始化时间
        ZonedDateTime start = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0).minusHours(1).atZone(zoneId);
        ZonedDateTime end = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0).atZone(zoneId);

        // 依次查找出前windowLength天的统计值
        List<String> timeLine = new ArrayList<>();
        List<Integer> countLine = new ArrayList<>();
        for (int i = 0; i < windowLength; i++) {
            Date startTime = Date.from(start.toInstant());
            Date endTime = Date.from(end.toInstant());

            timeLine.add(end.format(formatter));
            countLine.add((int) mongoTemplate.count(Query.query(Criteria.where("createTime").lte(endTime).gt(startTime)), Meow.class));

            start = start.minusHours(1);
            end = end.minusHours(1);
        }

        // 将时间轴从小到大排
        Collections.reverse(timeLine);
        Collections.reverse(countLine);

        LineChartVO lineChartVO = new LineChartVO();
        lineChartVO.setTimeLabels(timeLine);
        lineChartVO.setCounts(countLine);

        return ResponseResult.okResult(lineChartVO);
    }

}
