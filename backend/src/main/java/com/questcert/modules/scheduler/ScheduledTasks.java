package com.questcert.modules.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.questcert.modules.exam.entity.ExamExam;
import com.questcert.modules.exam.mapper.ExamExamMapper;
import com.questcert.modules.payment.entity.PayOrder;
import com.questcert.modules.payment.mapper.PayOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTasks {

    private final ExamExamMapper examMapper;
    private final PayOrderMapper orderMapper;

    /**
     * A6: 每分钟更新考试状态（未开始→进行中→已结束）
     */
    @Scheduled(fixedRate = 60000)
    public void updateExamStatus() {
        LocalDateTime now = LocalDateTime.now();

        // 未开始 → 进行中
        int started = examMapper.update(null, new LambdaUpdateWrapper<ExamExam>()
                .set(ExamExam::getStatus, 1)
                .eq(ExamExam::getStatus, 0)
                .le(ExamExam::getStartTime, now)
                .gt(ExamExam::getEndTime, now));

        // 进行中 → 已结束
        int ended = examMapper.update(null, new LambdaUpdateWrapper<ExamExam>()
                .set(ExamExam::getStatus, 2)
                .in(ExamExam::getStatus, List.of(0, 1))
                .le(ExamExam::getEndTime, now));

        if (started > 0 || ended > 0) {
            log.info("考试状态更新: {}场开始, {}场结束", started, ended);
        }
    }

    /**
     * A10: 每5分钟关闭超时未支付订单（30分钟未支付自动取消）
     */
    @Scheduled(fixedRate = 300000)
    public void closeExpiredOrders() {
        LocalDateTime expireTime = LocalDateTime.now().minusMinutes(30);

        int closed = orderMapper.update(null, new LambdaUpdateWrapper<PayOrder>()
                .set(PayOrder::getStatus, 3) // 已取消
                .eq(PayOrder::getStatus, 0)  // 待支付
                .lt(PayOrder::getCreateTime, expireTime));

        if (closed > 0) {
            log.info("自动关闭过期订单: {}笔", closed);
        }
    }
}
