package com.example.demo_mpv.server;





/**
 * 款箱 Service 接口
 * 学习点：
 * 1. 继承 IService<CashBox>，定义通用业务方法
 * 2. 标准分层：Controller -> Service -> Mapper
 */


import com.example.demo_mpv.bean.CashBox;
import org.springframework.stereotype.Service;

/**
 * 款箱 Service 实现类
 *
 * 学习点：
 * 1. @Service：交给 Spring 容器管理，Controller 里可以用 @Resource 注入
 * 2. extends ServiceImpl<CashBoxMapper, CashBox>：
 *    - 第一个泛型 CashBoxMapper 指定用哪个 Mapper 操作数据库
 *    - 第二个泛型 CashBox 指定操作哪个实体
 * 3. 继承后自动拥有 save/removeById/updateById/getById/lambdaQuery/page/count 等方法
 * 4. 里面不用写任何代码，需要自定义业务方法时再往里加
 */
//@Service
//public interface CashBoxService {
//   boolean  save(CashBox cashbox);
//}



import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo_mpv.bean.CashBox;

public interface CashBoxService extends IService<CashBox> {
}
