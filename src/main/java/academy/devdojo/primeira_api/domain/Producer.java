package academy.devdojo.primeira_api.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
public class Producer {
    private Long id;
    private String name;
    private LocalDateTime createdAt;

}
