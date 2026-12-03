package academy.devdojo.primeira_api.commons;

import academy.devdojo.primeira_api.domain.Anime;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AnimeUtils {
    private final List<Anime> animeList = new ArrayList<>();

    public List<Anime> newListAnimes() {
        return new ArrayList<>(List.of(new Anime(1L, "Naruto"), new Anime(2L, "Dragon Ball Z")));
    }

    public Anime newAnimeSave() {
        return Anime.builder().id(99L).name("New Anime").build();
    }
}
