package fun.xingji.campuslostfound.persist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import fun.xingji.campuslostfound.persist.domain.FoundItem;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface foundItemMapper extends BaseMapper<FoundItem> {

    // 使用向量， 或者 数据分页
    @Select("select * from found_item where status = 0 order by id")
    List<FoundItem> selectUnmatchedItems();

    // 动态更新招领记录（支持 status 等字段的部分更新）
    int updateFoundItem(FoundItem item);

    // 根据手机号查询已匹配（status=1）的招领记录
    @Select("select * from found_item where finder_phone = #{phone} and status = 1 order by id")
    List<FoundItem> selectMatchedByFinderPhone(String phone);

    // 根据物品名和状态查询招领记录（用于归还时按物品名反查配对记录）
    @Select("select * from found_item where status = #{status} and found_name like CONCAT('%',#{name},'%') order by id")
    List<FoundItem> selectMatchedByNameAndStatus(@Param("name") String name, @Param("status") Integer status);
}
