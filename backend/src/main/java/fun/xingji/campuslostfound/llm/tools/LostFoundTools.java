package fun.xingji.campuslostfound.llm.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import fun.xingji.campuslostfound.persist.domain.LostItem;
import fun.xingji.campuslostfound.persist.mapper.LostItemMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("lostFoundTools")
public class LostFoundTools {

    @Resource
    private LostItemMapper lostItemMapper;

    //根据手机号查询已经存在失物登记记录。
    @Tool(name = "queryByPhone", value = "根据失物人手机号查询所有登记的失物记录")
    public List<LostItem> queryByPhone(@P("失物人手机号") String phone){
        System.out.println("==========Tools queryByPhone===========");

        return lostItemMapper.selectByPhone(phone);
    }
}
