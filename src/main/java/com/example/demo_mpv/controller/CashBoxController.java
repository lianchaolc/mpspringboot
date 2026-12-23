package com.example.demo_mpv.controller;



import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;
import com.example.demo_mpv.bean.CashBox;
import com.example.demo_mpv.server.CashBoxService;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;


/**
 * 款箱管理 Controller
 */
@RestController
@RequestMapping("/api/cashbox")
public class CashBoxController {

//    @Autowired
//    private CashBoxMapper CashBoxMapper;
    @Resource
    private CashBoxService cashBoxService;

    // ======================== 1. 新增 ========================
    /**
     * 新增款箱
     * 学习点：
     * 1. @PostMapping + @RequestBody：接收 JSON 请求体
     * 2. 参数校验：箱号必填、金额不能为负（可配合 @Valid + @NotBlank/@DecimalMin）
     * 3. 唯一索引冲突：box_no 重复时数据库抛异常，需全局异常处理转成友好提示
     * 4. MyBatis-Plus：service.save(entity) 一行完成 INSERT
     * 5. 自动填充：create_time/update_time 由 MetaObjectHandler 自动写入
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody CashBox cashBox) {

        // 简单校验（生产建议用 @Valid）
        if (cashBox.getBoxNo() == null || cashBox.getBoxNo().trim().isEmpty()) {
            return result(400, "箱号不能为空", null);
        }
        if (cashBox.getAmount() != null && cashBox.getAmount().doubleValue() < 0) {
            return result(400, "金额不能为负数", null);
        }
        boolean saved = cashBoxService.save(cashBox);
        return result(saved ? 200 : 500, saved ? "新增成功" : "新增失败", cashBox);
    }
    private Map<String, Object> result(int code, String msg, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", code);
        map.put("msg", msg);
        map.put("data", data);
        return map;
    }
    // ======================== 2. 删除 ========================
    /**
     * 根据 ID 删除（物理删除示例；若实体加 @TableLogic 则自动变逻辑删除）
     * 学习点：
     * 1. @DeleteMapping + @PathVariable：RESTful 风格，/delete/{id}
     * 2. MP deleteById：单表删除一行
     * 3. 删除前可先 selectById 判断是否存在，避免删不存在的数据还返回成功
     * 4. 金融系统建议用逻辑删除，保留审计痕迹
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        CashBox exist = cashBoxService.getById(id);
        if (exist == null) {
            return result(404, "款箱不存在", null);
        }
        boolean removed = cashBoxService.removeById(id);
        return result(removed ? 200 : 500, removed ? "删除成功" : "删除失败", null);
    }

    // ======================== 3. 修改 ========================
    /**
     * 根据 ID 修改款箱
     * 学习点：
     * 1. @PutMapping + @RequestBody：更新用 PUT
     * 2. MP updateById：只更新非 null 字段（默认字段策略 NOT_NULL）
     * 3. update_time 自动刷新（ON UPDATE CURRENT_TIMESTAMP 或 MetaObjectHandler）
     * 4. 状态流转校验：比如只允许 in→transit→out，不允许乱跳
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody CashBox cashBox) {
        if (cashBox.getId() == null) {
            return result(400, "ID不能为空", null);
        }
        CashBox old = cashBoxService.getById(cashBox.getId());
        if (old == null) {
            return result(404, "款箱不存在", null);
        }
        // 状态合法流转校验示例
        if (cashBox.getStatus() != null && !isValidStatusChange(old.getStatus(), cashBox.getStatus())) {
            return result(400, "非法状态流转：" + old.getStatus() + " -> " + cashBox.getStatus(), null);
        }
        boolean updated = cashBoxService.updateById(cashBox);
        return result(updated ? 200 : 500, updated ? "修改成功" : "修改失败", cashBox);
    }

    /** 简单状态机：in -> transit -> out，允许同状态不变 */
    private boolean isValidStatusChange(String from, String to) {
        if (from.equals(to)) return true;
        if ("in".equals(from) && "transit".equals(to)) return true;
        if ("transit".equals(from) && "out".equals(to)) return true;
        return false;
    }
//
//    // ======================== 4. 单条详情 ========================
//    /**
//     * 查询单条详情
//     * 学习点：
//     * 1. @GetMapping + @PathVariable：GET /detail/{id}
//     * 2. MP selectById：主键查询，走主键索引最快
//     * 3. 可在此接 Redis 缓存：先查缓存，没有再查库回填
//     */
//    @GetMapping("/detail/{id}")
//    public Map<String, Object> detail(@PathVariable Long id) {
//        CashBox box = cashBoxService.getById(id);
//        return result(box != null ? 200 : 404, box != null ? "查询成功" : "款箱不存在", box);
//    }
//
//    // ======================== 5. 分页 + 条件筛选 ========================
//    /**
//     * 分页 + 条件筛选
//     * 学习点：
//     * 1. 分页参数：pageNum/pageSize，MP 用 Page<T> 封装
//     * 2. 条件构造器：LambdaQueryWrapper 避免字段名硬编码
//     * 3. 动态条件：boxNo 模糊查、customer 精确查、status 精确查
//     * 4. 排序：orderByDesc(CashBox::getUpdateTime)
//     * 5. 分页插件必须配 PaginationInnerInterceptor，否则不生效
//     * 6. 返回 IPage<T>：包含 records、total、current、size、pages
//     */
//    @GetMapping("/page")
//    public Map<String, Object> page(
//            @RequestParam(defaultValue = "1") Integer pageNum,
//            @RequestParam(defaultValue = "10") Integer pageSize,
//            @RequestParam(required = false) String boxNo,
//            @RequestParam(required = false) String customer,
//            @RequestParam(required = false) String status) {
//
//        IPage<CashBox> page = cashBoxService.lambdaQuery()
//                .like(boxNo != null && !boxNo.isEmpty(), CashBox::getBoxNo, boxNo)
//                .eq(customer != null && !customer.isEmpty(), CashBox::getCustomer, customer)
//                .eq(status != null && !status.isEmpty(), CashBox::getStatus, status)
//                .orderByDesc(CashBox::getUpdateTime)
//                .page(new Page<>(pageNum, pageSize));
//
//        return result(200, "查询成功", page);
//    }
//
//    // ======================== 6. 状态统计（顶部卡片） ========================
//    /**
//     * 顶部统计卡片：总数、在库、押运中、已出库、总金额
//     * 学习点：
//     * 1. MP count()：COUNT(*) 聚合
//     * 2. 条件 count：按 status 分组统计
//     * 3. 可优化：用 selectMaps + GROUP BY 一次 SQL 查出各状态数量
//     * 4. 也可加 Redis 缓存统计结果，设置短 TTL
//     */
//    @GetMapping("/stats")
//    public Map<String, Object> stats() {
//        long total = cashBoxService.count();
//        long inCount = cashBoxService.lambdaQuery().eq(CashBox::getStatus, "in").count();
//        long transitCount = cashBoxService.lambdaQuery().eq(CashBox::getStatus, "transit").count();
//        long outCount = cashBoxService.lambdaQuery().eq(CashBox::getStatus, "out").count();
//
//        Map<String, Object> data = new HashMap<>();
//        data.put("total", total);
//        data.put("in", inCount);
//        data.put("transit", transitCount);
//        data.put("out", outCount);
//        return result(200, "统计成功", data);
//    }
//
//    // ======================== 统一返回工具 ========================
//    /**
//     * 学习点：统一返回结构 code/msg/data，前端好处理
//     * 生产项目建议封装 Result<T> 类，而不是每次 new HashMap
//     */
//    private Map<String, Object> result(int code, String msg, Object data) {
//        Map<String, Object> map = new HashMap<>();
//        map.put("code", code);
//        map.put("msg", msg);
//        map.put("data", data);
//        return map;
//    }

//    @Test
//    void test() {
//        CashBox cashBox = CashBoxMapper.selectById(1);
//        System.out.println(cashBox);
//    }

    @GetMapping("/page")
    public Map<String, Object> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String boxNo,
            @RequestParam(required = false) String customer,
            @RequestParam(required = false) String status) {

        IPage<CashBox> page = cashBoxService.lambdaQuery()
                .like(boxNo != null && !boxNo.isEmpty(), CashBox::getBoxNo, boxNo)
                .eq(customer != null && !customer.isEmpty(), CashBox::getCustomer, customer)
                .eq(status != null && !status.isEmpty(), CashBox::getStatus, status)
                .orderByDesc(CashBox::getUpdateTime)
                .page(new Page<>(pageNum, pageSize));

        return result(200, "查询成功", page);
    }

}