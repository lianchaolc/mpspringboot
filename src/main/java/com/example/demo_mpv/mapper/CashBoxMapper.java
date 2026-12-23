package com.example.demo_mpv.mapper;


import org.apache.ibatis.annotations.Mapper;

/**
 * 款箱 Mapper
 * 学习点：
 * 1. 继承 BaseMapper<CashBox>，自动拥有增删改查、分页、条件查询方法
 * 2. @Mapper 交给 Spring 管理
 * 3. 不需要写任何 SQL 和 XML
 */
//@Mapper
//public interface CashBoxMapper {
//
//}


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo_mpv.bean.CashBox;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CashBoxMapper extends BaseMapper<CashBox> {
}
