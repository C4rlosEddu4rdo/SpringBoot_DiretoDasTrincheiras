package academy.devdojo.primeira_api.repository;

import academy.devdojo.primeira_api.data.HeroData;
import academy.devdojo.primeira_api.domain.Hero;
import academy.devdojo.primeira_api.external.dependency.Connection;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Log4j2
public class HeroRepository {
    private final HeroData heroData;
    private final Connection connection;

    public List<Hero> listAll() {
        log.info("connection {}", connection);
        return heroData.getHeroes().stream().sorted(Comparator.comparing(Hero::getId)).toList();
    }

    public List<Hero> findByName(String name) {
        return heroData.getHeroes().stream().filter(h -> h.getName().equals(name)).toList();
    }

    public Optional<Hero> findById(Long id) {
        return heroData.getHeroes().stream().filter(h -> h.getId().equals(id)).findFirst();
    }

    public Hero save(Hero hero) {
        var heroId = heroData.getHeroes().stream().mapToLong(Hero::getId).max().orElse(0L) + 1;
        hero.setId(heroId);
        heroData.getHeroes().add(hero);
        return hero;
    }

    public void delete(Hero hero) {
        heroData.getHeroes().remove(hero);
    }

    public void update(Hero hero) {
        List<Hero> heroes = heroData.getHeroes();
        heroData.getHeroes().stream().filter(h -> h.getId().equals(hero.getId())).findFirst().ifPresent(existingHero -> heroes.set(heroes.indexOf(existingHero), hero));
    }


}
