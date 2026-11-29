package academy.devdojo.primeira_api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HeroPutRequest {
    private Long id;
    private String name;
    private String descriptionUltPower;
}
