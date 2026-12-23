package com.example.demo_mpv.common;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
/***
 * 写填充处理器 `MetaObjectHandler`
 */
@Component // 交给Spring管理，这个注解不能少
public class MyMetaObjectHandler implements MetaObjectHandler{
    /**
     * 插入的时候触发（mapper.insert）
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // 字段名对应实体属性名，不是数据库列名
        this.strictInsertFill(metaObject, "createTime", LocalDateTime::now, LocalDateTime.class);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime::now, LocalDateTime.class);
    }

    /**
     * 更新的时候触发（mapper.updateById / update）
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime::now, LocalDateTime.class);
    }
}
