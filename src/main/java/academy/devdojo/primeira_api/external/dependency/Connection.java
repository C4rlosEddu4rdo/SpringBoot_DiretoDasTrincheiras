package academy.devdojo.primeira_api.external.dependency;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@AllArgsConstructor
@Getter
public class Connection {
    private String host;
    private String username;
    private String password;
}
