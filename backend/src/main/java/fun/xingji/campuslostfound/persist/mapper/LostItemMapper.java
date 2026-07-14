package fun.xingji.campuslostfound.persist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import fun.xingji.campuslostfound.persist.domain.LostItem;
import org.apache.ibatis.annotations.Select;

import java.util.List;

// MybatisPlus的扫描器
public interface LostItemMapper extends BaseMapper<LostItem> {

    //更新， 可能更新一个，或多个字段。 动态SQL
    int updateLostItem(LostItem lostItem);

    @Select("""
                select id, username, phone, lost_name, lost_date_time, 
                       lost_description, status
                from lost_item
                where phone = #{phone} and status = 0 
                order by id 
            """)
    List<LostItem> selectByPhone(String phone);

    // 根据手机号查询已找到（status=1）的失物记录
    @Select("""
                select id, username, phone, lost_name, lost_date_time,
                       lost_description, status
                from lost_item
                where phone = #{phone} and status = 1 
                order by id 
            """)
    List<LostItem> selectMatchedByPhone(String phone);
}
