package fun.xingji.campuslostfound.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Description("招领登记信息")
@Data
public class FoundRegisterDto {

    @Description("大模型对用户的输出")
    private String response;

    @Description("拾得人姓名")
    private String finderName;

    @Description("拾得人手机号")
    private String finderPhone;

    @Description("拾得物品名称")
    private String foundName;

    @Description("拾得时间")
    private String foundDateTime;

    @Description("拾得地点")
    private String foundLocation;

    @Description("物品特征描述")
    private String foundDescription;

    @Description("是否完成登记")
    private Boolean completed;
}