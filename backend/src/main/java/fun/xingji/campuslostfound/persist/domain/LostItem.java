package fun.xingji.campuslostfound.persist.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

// 对 lost_item 表
@Data
@TableName("lost_item")
public class LostItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String phone;
    private String lostName;
    private String lostDateTime;
    private String lostLocation;
    private String lostDescription;
    private Integer status; // 0-登记，1-已找到，2-已归还
}
