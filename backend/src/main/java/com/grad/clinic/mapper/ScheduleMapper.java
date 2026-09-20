package com.grad.clinic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.grad.clinic.entity.Schedule;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ScheduleMapper extends BaseMapper<Schedule> {

    @Update("UPDATE schedule SET remain = remain - 1 WHERE id = #{id} AND remain > 0")
    int decreaseRemain(@Param("id") Long id);

    @Update("UPDATE schedule SET remain = remain + 1 WHERE id = #{id}")
    int increaseRemain(@Param("id") Long id);
}
