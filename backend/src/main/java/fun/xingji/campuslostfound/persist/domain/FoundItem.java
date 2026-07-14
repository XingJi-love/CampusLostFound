package fun.xingji.campuslostfound.persist.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("found_item")
public class FoundItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String finderName;
    private String finderPhone;
    private String foundName;
    private String foundDateTime;
    private String foundLocation;
    private String foundDescription;
    private Integer status; // 0-创建记录，1-已匹配，2-已归还
}
