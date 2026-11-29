package academy.devdojo.primeira_api.data;

import academy.devdojo.primeira_api.domain.Anime;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AnimeData {
    private static final List<Anime> animes = new ArrayList<>();

    static {
        animes.addAll(List.of(new Anime(1L, "Naruto"), new Anime(2L, "Dragon Ball Z")));
    }

    public List<Anime> getAnimes() {
        return animes;
    }

}
