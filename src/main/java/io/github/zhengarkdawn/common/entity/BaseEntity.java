package io.github.zhengarkdawn.common.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 适用于自增主键、由数据库维护审计时间的表。
 * 只有支持逻辑删除的实体才声明 deleted 属性。
 */
@Getter
@Setter
public abstract class BaseEntity {

    @TableId
    private Integer id;

    /** 创建人用户 ID，更新记录时保留原创建人。 */
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Integer createBy;
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Date createTime;

    /** 最后修改人用户 ID，新增时与创建人一致。 */
    private Integer updateBy;
    // 避免将查询时的旧值写回，阻止数据库自动更新修改时间。
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Date updateTime;
}
