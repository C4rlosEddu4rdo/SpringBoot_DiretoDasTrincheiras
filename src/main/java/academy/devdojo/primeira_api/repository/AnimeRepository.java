package academy.devdojo.primeira_api.repository;

import academy.devdojo.primeira_api.data.AnimeData;
import academy.devdojo.primeira_api.domain.Anime;
import academy.devdojo.primeira_api.domain.Hero;
import academy.devdojo.primeira_api.domain.Producer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AnimeRepository {
    private final AnimeData animeData;

    public List<Anime> listAll() {
        return animeData.getAnimes();
    }

    public List<Anime> findByName(String name) {
        return animeData.getAnimes().stream().filter(anime -> anime.getName().equalsIgnoreCase(name)).toList();
    }

    public Optional<Anime> findById(Long id) {
        return animeData.getAnimes().stream().filter(anime -> anime.getId().equals(id)).findFirst();
    }

    public Anime save(Anime anime) {
        var animeId = animeData.getAnimes().stream().mapToLong(Anime::getId).max().orElse(0L) + 1;
        anime.setId(animeId);
        animeData.getAnimes().add(anime);
        return anime;
    }

    public void deleteById(Anime anime) {
        animeData.getAnimes().remove(anime);
    }

    public void update(Anime anime) {
        List<Anime> animes = animeData.getAnimes();
        animes.stream().filter(h -> h.getId().equals(anime.getId())).findFirst().ifPresent(animeExiting -> animes.set(animes.indexOf(animeExiting), anime));
    }
}
