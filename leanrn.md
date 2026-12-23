
**MP 是依赖，是 MyBatis 的增强工具，不是全新独立框架。**
先对齐定位：你说的 “美团” 项目，按外卖平台后台 / 商家后台这个方向给一套常用选型，区分**必加、推荐、可选**，全部适配 Spring Boot 技术栈，兼顾你正在学的 MyBatis‑Plus。

## 一、持久层（你已经在接触）

1. **MyBatis‑Plus（首选）**
自动 CRUD、分页、条件构造器，写商家、订单、菜品表非常省事；配合 MySQL。
   - 备选：JPA，查询灵活但复杂 SQL 不好写，外卖订单这类业务不优先。
2. **Druid 连接池**
监控 SQL、防慢查询、连接池管控，订单量大很有用。
3. **Redis（强烈建议加）**
用途：
   - 购物车、热点菜品缓存、商家营业状态、秒杀 / 优惠活动、分布式锁、验证码、token。

## 二、Web & 权限 & 安全

1. **Spring Security / Sa-Token（二选一）**
   - Sa-Token：上手简单，适合后台登录、区分用户端、商家端、管理员端权限；
   - Spring Security：功能强、自定义空间大，学习成本高一点。
2. **Spring Validation**
接口入参校验（手机号、价格、数量、地址），不用手写大量 `if` 判断。
3. **Knife4j / SpringDoc OpenAPI**
接口文档，前后端联调、给前端看菜单 / 订单接口。

## 三、消息、异步、削峰（外卖核心）

**RabbitMQ / RocketMQ**
外卖非常适合：订单超时取消、消息推送、订单状态流转、通知商家、配送派单。

> 
> 小项目起步：也可以先用 Spring 自带 `@Async` 临时异步，后期再上 MQ。

## 四、文件、图片

- **MinIO / 阿里云 OSS**：菜品图片、商家资质照片上传，不要存在本地磁盘。
- 简单起步：先本地存储，上线迁移到对象存储。

## 五、工具包（几乎每个项目必引）

- **Hutool**：工具合集，日期、加密、字符串、集合、文件处理，省很多重复工具类。
- **MapStruct**：DTO ↔ 实体转换，订单、VO 转换干净。
- **Lombok**：@Data、@Builder，减少 getter/setter。

## 六、监控、日志

- **SLF4J + Logback（SpringBoot 默认）**
- **Spring Boot Admin / Prometheus + Grafana**：后期看接口 QPS、异常、服务状态。
- **ELK（可选）**：日志集中收集，排查线上订单异常。

## 七、支付、地图这类业务组件（按需）

- 支付：对接第三方支付 SDK（微信支付、支付宝）；
- 地图：高德 / 百度地图 SDK，距离计算、配送范围；
- 分布式事务：Seata，如果订单、库存、支付强一致要求高。

## 起步优先级（推荐顺序）

1. 基础：`MyBatis-Plus + Druid + Redis + Hutool + Lombok`
2. 权限文档：`Sa-Token + SpringDoc`
3. 业务进阶：MQ + 对象存储
4. 高级：监控、分布式事务

如果你想要，我可以直接给一份适合外卖项目、可直接复制的 `pom.xml`。



先只加 MyBatis-Plus + Springdoc + Hutool 这三个，把项目跑通、写一个简单的 CRUD 接口验证一下。


第一优先级：工程规范（马上加，收益最大）
统一返回类 Result<T>
你现在每个接口都用 Map<String, Object> 拼 code/msg/data，重复且容易出错。抽一个泛型类：

java
@Data
public class Result<T> {
    private int code;
    private String msg;
    private T data;
    public static <T> Result<T> ok(T data) { ... }
    public static <T> Result<T> fail(int code, String msg) { ... }
}
这样 Swagger 文档里返回结构也清晰。

全局异常处理 @RestControllerAdvice
捕获 Exception、业务异常、参数校验异常，统一转成 Result，避免 500 裸异常直接抛给前端，也方便打日志。

参数校验 @Valid + @NotBlank / @DecimalMin
你 add 里手写 if 校验，可以换成注解，Controller 更干净：

java
public Result add(@Valid @RequestBody CashBox cashBox) { ... }
配合全局异常处理，校验失败自动返回友好提示。

分组校验（AddGroup / UpdateGroup）
新增时 id 为空，修改时 id 必填，用 @Validated(UpdateGroup.class) 区分。

第二优先级：数据与业务完善
逻辑删除 @TableLogic
金融款箱不能物理删。实体加 @TableLogic，removeById 自动变 UPDATE deleted=1，保留审计痕迹。你实体里已经有 deleted 字段，直接启用。

自动填充时间
你 JSON 里能看到 createTime、updateTime，建议用 MetaObjectHandler 自动写入，不让前端传：

java
@TableField(fill = FieldFill.INSERT)
private LocalDateTime createTime;
@TableField(fill = FieldFill.INSERT_UPDATE)
private LocalDateTime updateTime;
状态流转做成枚举 + 校验
你现在用字符串 in/transit/out 和 isValidStatusChange。建议抽成 enum CashBoxStatus，状态合法流转集中管理，避免散落魔法字符串。

乐观锁 @Version（并发修改）
多个押运员同时改同一个款箱时，加版本号字段防止覆盖。MyBatis-Plus 支持 @Version + OptimisticLockerInnerInterceptor。

分页上限
防止前端传 pageSize=100000 拖垮数据库，在 /page 里限制最大 100 或 500。

第三优先级：接口文档和调试
Swagger 注解完善
给 Controller 加 @Tag(name = "款箱管理")，方法加 @Operation(summary = "分页查询")，实体字段加 @Schema(description = "箱号")。文档会从“裸接口”变成可交付的接口说明。

环境配置分离
application-dev.properties、application-prod.properties，数据库密码不要写死在主配置里。

跨域配置 CORS
前端联调时大概率要跨域，加一个 WebMvcConfigurer 配 addCorsMappings。

第四优先级：安全与可观测
登录认证 + 权限
加 Spring Security 或 Sa-Token + JWT，款箱接口不能让匿名访问。注意：Spring Boot 2.7 用 javax.servlet，别引错 3.x 的包。

操作日志 / 审计
谁在什么时候改了哪个款箱，用 AOP 切面记录到表里，金融系统很看重。

SQL 日志
application.properties 加：

properties
mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl
方便你调试时看到真实 SQL。

接口限流 / 幂等
新增接口防止重复提交（幂等 token 或唯一索引），你 boxNo 有唯一索引，冲突时全局异常转 409/400 提示。

第五优先级：测试与部署
单元测试
用 @SpringBootTest 或 MockMvc 测 Controller，Service 用 Mockito 测业务逻辑。

Docker 部署
写 Dockerfile + docker-compose（MySQL + 应用），以后部署不依赖本机环境。

你现在最该先加哪几个
按你当前阶段，建议按这个顺序加，不要一次全塞：

Result<T> 统一返回

全局异常处理

@Valid 参数校验

@TableLogic 逻辑删除

Swagger 中文注解

SQL 日志

这 6 个加完，项目就有“规范工程”的样子了，且不会引入新框架兼容风险。

需要的话，我可以直接给你这几个类的完整代码（Result、GlobalExceptionHandler、MetaObjectHandler 等），你复制进去就能用。





##########
分布式事务：跨库/跨服务的一致性保障
先明确一点：你现在的 CashBoxController 只操作一个数据库，用 Spring 的 @Transactional（本地事务）就够了。分布式事务是“跨多个数据库/服务”时才需要的东西。

