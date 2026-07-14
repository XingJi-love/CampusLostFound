package fun.xingji.campuslostfound.model;

import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

@Data
public class MatchResult {
    @Description("失物人联系手机号")
    private String phone;
    @Description("失物名称")
    private String lostName;
    @Description("失物和招领物品匹配度分数0-1之间，靠近是1最匹配。0是不匹配")
    private Double matchScore;
    @Description("失物和招领物品匹配度原因")
    private String matchReason;
    @Description("大模型返回输出内容")
    private String response;
    @Description("招领登记者联系手机号，即拾得者手机号")
    private String foundPhone;
    @Description("招领登记人姓名，即拾得者姓名")
    private String foundName;
}
